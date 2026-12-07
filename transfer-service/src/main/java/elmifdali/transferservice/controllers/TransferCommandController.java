package elmifdali.transferservice.controllers;

import elmifdali.coreapi.beneficiary.BeneficiaryQueries.BeneficiaryDTO;
import elmifdali.coreapi.beneficiary.BeneficiaryQueries.GetBeneficiaryByIdQuery;
import elmifdali.coreapi.transfer.TransferCommands.CancelTransferCommand;
import elmifdali.coreapi.transfer.TransferCommands.CreateTransferCommand;
import elmifdali.coreapi.transfer.TransferCommands.ExecuteTransferCommand;
import elmifdali.coreapi.transfer.TransferCommands.RejectTransferCommand;
import elmifdali.transferservice.dtos.RejectRequest;
import elmifdali.transferservice.dtos.TransferRequest;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.eventsourcing.eventstore.EventStore;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/transfers")
public class TransferCommandController {

    private final CommandGateway commandGateway;
    private final QueryGateway queryGateway;
    private final EventStore eventStore;

    public TransferCommandController(CommandGateway commandGateway, QueryGateway queryGateway,
                                     EventStore eventStore) {
        this.commandGateway = commandGateway;
        this.queryGateway = queryGateway;
        this.eventStore = eventStore;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, String> create(@RequestBody TransferRequest request) {
        // le beneficiaire doit exister : requete envoyee au beneficiary-service via Axon Server
        if (request.beneficiaryId() != null && !request.beneficiaryId().isBlank()) {
            queryGateway.query(new GetBeneficiaryByIdQuery(request.beneficiaryId()),
                    ResponseTypes.instanceOf(BeneficiaryDTO.class)).join();
        }
        String id = UUID.randomUUID().toString();
        commandGateway.sendAndWait(new CreateTransferCommand(id, request.beneficiaryId(), request.sourceRib(),
                request.amount(), request.description(), request.type()));
        return Map.of("id", id);
    }

    @PutMapping("/{id}/execute")
    public Map<String, String> execute(@PathVariable String id) {
        commandGateway.sendAndWait(new ExecuteTransferCommand(id));
        return Map.of("id", id, "status", "EXECUTED");
    }

    @PutMapping("/{id}/reject")
    public Map<String, String> reject(@PathVariable String id, @RequestBody RejectRequest request) {
        commandGateway.sendAndWait(new RejectTransferCommand(id, request.reason()));
        return Map.of("id", id, "status", "REJECTED");
    }

    @PutMapping("/{id}/cancel")
    public Map<String, String> cancel(@PathVariable String id) {
        commandGateway.sendAndWait(new CancelTransferCommand(id));
        return Map.of("id", id, "status", "CANCELED");
    }

    @GetMapping("/{id}/events")
    public List<Map<String, Object>> events(@PathVariable String id) {
        return eventStore.readEvents(id).asStream()
                .map(e -> Map.<String, Object>of(
                        "sequence", e.getSequenceNumber(),
                        "type", e.getPayloadType().getSimpleName(),
                        "timestamp", e.getTimestamp().toString(),
                        "payload", e.getPayload()))
                .toList();
    }
}
