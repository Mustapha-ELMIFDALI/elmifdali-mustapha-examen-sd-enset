package elmifdali.beneficiaryservice.mcp;

import elmifdali.coreapi.beneficiary.BeneficiaryQueries.BeneficiaryDTO;
import elmifdali.coreapi.beneficiary.BeneficiaryQueries.BeneficiaryList;
import elmifdali.coreapi.beneficiary.BeneficiaryQueries.GetAllBeneficiariesQuery;
import elmifdali.coreapi.beneficiary.BeneficiaryQueries.GetBeneficiaryByIdQuery;
import elmifdali.coreapi.beneficiary.BeneficiaryQueries.SearchBeneficiariesQuery;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Outils MCP exposes au chatbot : uniquement la partie lecture (Query side).
 */
@Component
public class BeneficiaryMcpTools {

    private final QueryGateway queryGateway;

    public BeneficiaryMcpTools(QueryGateway queryGateway) {
        this.queryGateway = queryGateway;
    }

    @Tool(description = "Liste tous les beneficiaires de la banque (id, nom, prenom, RIB, type de personne)")
    public List<BeneficiaryDTO> listerBeneficiaires() {
        return queryGateway.query(new GetAllBeneficiariesQuery(),
                ResponseTypes.instanceOf(BeneficiaryList.class)).join().items();
    }

    @Tool(description = "Retourne un beneficiaire a partir de son identifiant")
    public BeneficiaryDTO chercherBeneficiaire(@ToolParam(description = "identifiant du beneficiaire") String id) {
        return queryGateway.query(new GetBeneficiaryByIdQuery(id),
                ResponseTypes.instanceOf(BeneficiaryDTO.class)).join();
    }

    @Tool(description = "Recherche les beneficiaires dont le nom ou le prenom contient le mot cle")
    public List<BeneficiaryDTO> rechercherBeneficiaires(@ToolParam(description = "mot cle (nom ou prenom)") String motCle) {
        return queryGateway.query(new SearchBeneficiariesQuery(motCle),
                ResponseTypes.instanceOf(BeneficiaryList.class)).join().items();
    }
}
