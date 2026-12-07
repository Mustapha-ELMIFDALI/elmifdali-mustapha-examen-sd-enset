package elmifdali.transferservice.controllers;

import elmifdali.coreapi.transfer.TransferQueries.*;
import elmifdali.coreapi.transfer.TransferStatus;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/transfers")
public class TransferQueryController {

    private final QueryGateway queryGateway;

    public TransferQueryController(QueryGateway queryGateway) {
        this.queryGateway = queryGateway;
    }

    @GetMapping
    public List<TransferDTO> all(@RequestParam(required = false) TransferStatus status,
                                 @RequestParam(required = false) String beneficiaryId) {
        Object query;
        if (status != null) {
            query = new GetTransfersByStatusQuery(status);
        } else if (beneficiaryId != null && !beneficiaryId.isBlank()) {
            query = new GetTransfersByBeneficiaryQuery(beneficiaryId);
        } else {
            query = new GetAllTransfersQuery();
        }
        return queryGateway.query(query, ResponseTypes.instanceOf(TransferList.class)).join().items();
    }

    @GetMapping("/{id}")
    public TransferDTO byId(@PathVariable String id) {
        return queryGateway.query(new GetTransferByIdQuery(id), ResponseTypes.instanceOf(TransferDTO.class)).join();
    }
}
