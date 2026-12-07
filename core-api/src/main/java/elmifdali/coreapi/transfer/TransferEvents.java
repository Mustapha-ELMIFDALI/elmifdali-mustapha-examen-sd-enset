package elmifdali.coreapi.transfer;

import java.math.BigDecimal;
import java.time.Instant;

public final class TransferEvents {
    private TransferEvents() {
    }

    public record TransferCreatedEvent(String id, String beneficiaryId, String sourceRib, BigDecimal amount,
                                       String description, Instant date, TransferType type,
                                       TransferStatus status) {
    }

    public record TransferExecutedEvent(String id, Instant date) {
    }

    public record TransferRejectedEvent(String id, String reason, Instant date) {
    }

    public record TransferCanceledEvent(String id, Instant date) {
    }
}
