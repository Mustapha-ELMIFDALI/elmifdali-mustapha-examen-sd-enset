package elmifdali.coreapi.transfer;

import java.math.BigDecimal;
import java.time.Instant;

public final class TransferQueries {
    private TransferQueries() {
    }

    public record GetAllTransfersQuery() {
    }

    public record GetTransferByIdQuery(String id) {
    }

    public record GetTransfersByBeneficiaryQuery(String beneficiaryId) {
    }

    public record GetTransfersByStatusQuery(TransferStatus status) {
    }

    public record TransferList(java.util.List<TransferDTO> items) {
    }

    public record TransferDTO(String id, String beneficiaryId, String sourceRib, BigDecimal amount,
                              String description, Instant date, TransferType type, TransferStatus status,
                              String reason, Instant lastUpdate) {
    }
}
