package elmifdali.beneficiaryservice.controllers;

import elmifdali.coreapi.beneficiary.BeneficiaryQueries.BeneficiaryDTO;
import elmifdali.coreapi.beneficiary.BeneficiaryQueries.BeneficiaryList;
import elmifdali.coreapi.beneficiary.BeneficiaryQueries.GetAllBeneficiariesQuery;
import elmifdali.coreapi.beneficiary.BeneficiaryQueries.GetBeneficiaryByIdQuery;
import elmifdali.coreapi.beneficiary.BeneficiaryQueries.SearchBeneficiariesQuery;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/beneficiaries")
public class BeneficiaryQueryController {

    private final QueryGateway queryGateway;

    public BeneficiaryQueryController(QueryGateway queryGateway) {
        this.queryGateway = queryGateway;
    }

    @GetMapping
    public List<BeneficiaryDTO> all(@RequestParam(required = false) String keyword) {
        if (keyword != null && !keyword.isBlank()) {
            return queryGateway.query(new SearchBeneficiariesQuery(keyword),
                    ResponseTypes.instanceOf(BeneficiaryList.class)).join().items();
        }
        return queryGateway.query(new GetAllBeneficiariesQuery(),
                ResponseTypes.instanceOf(BeneficiaryList.class)).join().items();
    }

    @GetMapping("/{id}")
    public BeneficiaryDTO byId(@PathVariable String id) {
        return queryGateway.query(new GetBeneficiaryByIdQuery(id),
                ResponseTypes.instanceOf(BeneficiaryDTO.class)).join();
    }
}
