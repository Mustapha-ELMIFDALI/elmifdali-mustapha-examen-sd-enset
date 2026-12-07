package elmifdali.transferservice.mcp;

import elmifdali.coreapi.transfer.TransferQueries.*;
import elmifdali.coreapi.transfer.TransferStatus;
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
public class TransferMcpTools {

    private final QueryGateway queryGateway;

    public TransferMcpTools(QueryGateway queryGateway) {
        this.queryGateway = queryGateway;
    }

    @Tool(description = "Liste tous les virements (id, beneficiaire, RIB debite, montant en DH, description, date, type, etat)")
    public List<TransferDTO> listerVirements() {
        return list(new GetAllTransfersQuery());
    }

    @Tool(description = "Retourne un virement a partir de son identifiant")
    public TransferDTO chercherVirement(@ToolParam(description = "identifiant du virement") String id) {
        return queryGateway.query(new GetTransferByIdQuery(id), ResponseTypes.instanceOf(TransferDTO.class)).join();
    }

    @Tool(description = "Liste les virements envoyes a un beneficiaire donne")
    public List<TransferDTO> virementsDuBeneficiaire(@ToolParam(description = "identifiant du beneficiaire") String beneficiaryId) {
        return list(new GetTransfersByBeneficiaryQuery(beneficiaryId));
    }

    @Tool(description = "Liste les virements dans un etat donne : PENDING, EXECUTED, REJECTED ou CANCELED")
    public List<TransferDTO> virementsParEtat(@ToolParam(description = "etat du virement") TransferStatus etat) {
        return list(new GetTransfersByStatusQuery(etat));
    }

    private List<TransferDTO> list(Object query) {
        return queryGateway.query(query, ResponseTypes.instanceOf(TransferList.class)).join().items();
    }
}
