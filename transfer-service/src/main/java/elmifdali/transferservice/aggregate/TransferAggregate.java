package elmifdali.transferservice.aggregate;

import elmifdali.coreapi.transfer.TransferCommands.CancelTransferCommand;
import elmifdali.coreapi.transfer.TransferCommands.CreateTransferCommand;
import elmifdali.coreapi.transfer.TransferCommands.ExecuteTransferCommand;
import elmifdali.coreapi.transfer.TransferCommands.RejectTransferCommand;
import elmifdali.coreapi.transfer.TransferEvents.TransferCanceledEvent;
import elmifdali.coreapi.transfer.TransferEvents.TransferCreatedEvent;
import elmifdali.coreapi.transfer.TransferEvents.TransferExecutedEvent;
import elmifdali.coreapi.transfer.TransferEvents.TransferRejectedEvent;
import elmifdali.coreapi.transfer.TransferStatus;
import elmifdali.coreapi.transfer.TransferType;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventhandling.GenericEventMessage;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.spring.stereotype.Aggregate;

import java.math.BigDecimal;
import java.time.Instant;

import static org.axonframework.modelling.command.AggregateLifecycle.apply;

@Aggregate
public class TransferAggregate {

    public static final BigDecimal MONTANT_MINIMUM = new BigDecimal("100");

    @AggregateIdentifier
    private String id;
    private String sourceRib;
    private BigDecimal amount;
    private TransferType type;
    private TransferStatus status;

    protected TransferAggregate() {
        // requis par Axon
    }

    @CommandHandler
    public TransferAggregate(CreateTransferCommand command) {
        if (command.beneficiaryId() == null || command.beneficiaryId().isBlank()) {
            throw new BusinessException("Le beneficiaire est obligatoire");
        }
        if (command.sourceRib() == null || !command.sourceRib().matches("\\d{24}")) {
            throw new BusinessException("Le RIB du compte debite doit contenir 24 chiffres");
        }
        if (command.type() == null) {
            throw new BusinessException("Le type de virement (NORMAL ou INSTANTANE) est obligatoire");
        }
        if (command.amount() == null || command.amount().compareTo(MONTANT_MINIMUM) <= 0) {
            throw new BusinessException("Le montant doit etre strictement superieur a 100 DH");
        }
        BigDecimal solde = simulerVerificationSolde(command.sourceRib());
        if (solde.compareTo(command.amount()) < 0) {
            throw new BusinessException("Solde insuffisant : solde disponible " + solde + " DH, montant demande "
                    + command.amount() + " DH");
        }
        Instant now = GenericEventMessage.clock.instant();
        apply(new TransferCreatedEvent(command.id(), command.beneficiaryId(), command.sourceRib(),
                command.amount(), command.description(), now, command.type(), TransferStatus.PENDING));
        // un virement instantane est execute immediatement
        if (command.type() == TransferType.INSTANTANE) {
            apply(new TransferExecutedEvent(command.id(), now));
        }
    }

    @CommandHandler
    public void handle(ExecuteTransferCommand command) {
        verifierTransition(TransferStatus.EXECUTED);
        apply(new TransferExecutedEvent(id, GenericEventMessage.clock.instant()));
    }

    @CommandHandler
    public void handle(RejectTransferCommand command) {
        verifierTransition(TransferStatus.REJECTED);
        if (command.reason() == null || command.reason().isBlank()) {
            throw new BusinessException("Le motif du rejet est obligatoire");
        }
        apply(new TransferRejectedEvent(id, command.reason(), GenericEventMessage.clock.instant()));
    }

    @CommandHandler
    public void handle(CancelTransferCommand command) {
        verifierTransition(TransferStatus.CANCELED);
        apply(new TransferCanceledEvent(id, GenericEventMessage.clock.instant()));
    }

    @EventSourcingHandler
    public void on(TransferCreatedEvent event) {
        this.id = event.id();
        this.sourceRib = event.sourceRib();
        this.amount = event.amount();
        this.type = event.type();
        this.status = event.status();
    }

    @EventSourcingHandler
    public void on(TransferExecutedEvent event) {
        this.status = TransferStatus.EXECUTED;
    }

    @EventSourcingHandler
    public void on(TransferRejectedEvent event) {
        this.status = TransferStatus.REJECTED;
    }

    @EventSourcingHandler
    public void on(TransferCanceledEvent event) {
        this.status = TransferStatus.CANCELED;
    }

    private void verifierTransition(TransferStatus cible) {
        if (!status.canMoveTo(cible)) {
            throw new BusinessException("Transition interdite : " + status + " -> " + cible);
        }
    }

    /**
     * Simule l'appel au service de gestion des comptes qui retourne le solde du compte debite.
     * Pour le POC : les RIB se terminant par "00" ont un solde de 500 DH, les autres 50 000 DH.
     */
    private BigDecimal simulerVerificationSolde(String rib) {
        return rib.endsWith("00") ? new BigDecimal("500.00") : new BigDecimal("50000.00");
    }
}
