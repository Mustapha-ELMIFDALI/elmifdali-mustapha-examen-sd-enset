package elmifdali.beneficiaryservice.controllers;

import elmifdali.beneficiaryservice.dtos.BeneficiaryRequest;
import elmifdali.coreapi.beneficiary.BeneficiaryCommands.CreateBeneficiaryCommand;
import elmifdali.coreapi.beneficiary.BeneficiaryCommands.DeleteBeneficiaryCommand;
import elmifdali.coreapi.beneficiary.BeneficiaryCommands.UpdateBeneficiaryCommand;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.eventsourcing.eventstore.EventStore;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/beneficiaries")
public class BeneficiaryCommandController {

    private final CommandGateway commandGateway;
    private final EventStore eventStore;

    public BeneficiaryCommandController(CommandGateway commandGateway, EventStore eventStore) {
        this.commandGateway = commandGateway;
        this.eventStore = eventStore;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, String> create(@RequestBody BeneficiaryRequest request) {
        String id = UUID.randomUUID().toString();
        commandGateway.sendAndWait(new CreateBeneficiaryCommand(id, request.nom(), request.prenom(),
                request.rib(), request.type()));
        return Map.of("id", id);
    }

    @PutMapping("/{id}")
    public Map<String, String> update(@PathVariable String id, @RequestBody BeneficiaryRequest request) {
        commandGateway.sendAndWait(new UpdateBeneficiaryCommand(id, request.nom(), request.prenom(),
                request.rib(), request.type()));
        return Map.of("id", id);
    }

    @DeleteMapping("/{id}")
    public Map<String, String> delete(@PathVariable String id) {
        commandGateway.sendAndWait(new DeleteBeneficiaryCommand(id));
        return Map.of("id", id);
    }

    /** Historique des evenements de l'agregat (Event Store). */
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
