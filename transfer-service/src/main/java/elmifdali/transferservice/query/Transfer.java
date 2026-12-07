package elmifdali.transferservice.query;

import elmifdali.coreapi.transfer.TransferQueries.TransferDTO;
import elmifdali.coreapi.transfer.TransferStatus;
import elmifdali.coreapi.transfer.TransferType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
public class Transfer {
    @Id
    private String id;
    private String beneficiaryId;
    private String sourceRib;
    private BigDecimal amount;
    private String description;
    private Instant date;
    @Enumerated(EnumType.STRING)
    private TransferType type;
    @Enumerated(EnumType.STRING)
    private TransferStatus status;
    private String reason;
    private Instant lastUpdate;

    protected Transfer() {
    }

    public Transfer(String id, String beneficiaryId, String sourceRib, BigDecimal amount, String description,
                    Instant date, TransferType type, TransferStatus status) {
        this.id = id;
        this.beneficiaryId = beneficiaryId;
        this.sourceRib = sourceRib;
        this.amount = amount;
        this.description = description;
        this.date = date;
        this.type = type;
        this.status = status;
        this.lastUpdate = date;
    }

    public void changeStatus(TransferStatus status, String reason, Instant when) {
        this.status = status;
        this.reason = reason;
        this.lastUpdate = when;
    }

    public TransferDTO toDto() {
        return new TransferDTO(id, beneficiaryId, sourceRib, amount, description, date, type, status, reason,
                lastUpdate);
    }
}
