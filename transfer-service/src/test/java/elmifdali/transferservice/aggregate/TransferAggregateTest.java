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
import org.axonframework.test.aggregate.AggregateTestFixture;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;

class TransferAggregateTest {

    private static final String RIB = "007780000123456789012396";
    private static final String RIB_SOLDE_FAIBLE = "007780000123456789012300";

    private AggregateTestFixture<TransferAggregate> fixture;

    @BeforeEach
    void setUp() {
        fixture = new AggregateTestFixture<>(TransferAggregate.class);
    }

    private TransferCreatedEvent created(TransferType type) {
        return new TransferCreatedEvent("t1", "b1", RIB, new BigDecimal("1500"), "loyer",
                fixture.currentTime(), type, TransferStatus.PENDING);
    }

    @Test
    void creationVirementNormalEnAttente() {
        fixture.givenNoPriorActivity()
                .when(new CreateTransferCommand("t1", "b1", RIB, new BigDecimal("1500"), "loyer", TransferType.NORMAL))
                .expectSuccessfulHandlerExecution()
                .expectEvents(created(TransferType.NORMAL));
    }

    @Test
    void virementInstantaneExecuteImmediatement() {
        Instant now = fixture.currentTime();
        fixture.givenNoPriorActivity()
                .when(new CreateTransferCommand("t1", "b1", RIB, new BigDecimal("1500"), "loyer", TransferType.INSTANTANE))
                .expectEvents(created(TransferType.INSTANTANE), new TransferExecutedEvent("t1", now));
    }

    @Test
    void montantDoitEtreStrictementSuperieurA100() {
        fixture.givenNoPriorActivity()
                .when(new CreateTransferCommand("t1", "b1", RIB, new BigDecimal("100"), "test", TransferType.NORMAL))
                .expectException(BusinessException.class)
                .expectExceptionMessage("Le montant doit etre strictement superieur a 100 DH")
                .expectNoEvents();
    }

    @Test
    void montant100Virgule01Accepte() {
        fixture.givenNoPriorActivity()
                .when(new CreateTransferCommand("t1", "b1", RIB, new BigDecimal("100.01"), "test", TransferType.NORMAL))
                .expectSuccessfulHandlerExecution();
    }

    @Test
    void soldeInsuffisant() {
        fixture.givenNoPriorActivity()
                .when(new CreateTransferCommand("t1", "b1", RIB_SOLDE_FAIBLE, new BigDecimal("800"), "test", TransferType.NORMAL))
                .expectException(BusinessException.class)
                .expectExceptionMessage("Solde insuffisant : solde disponible 500.00 DH, montant demande 800 DH")
                .expectNoEvents();
    }

    @Test
    void ribSourceEtBeneficiaireObligatoires() {
        fixture.givenNoPriorActivity()
                .when(new CreateTransferCommand("t1", "b1", "123", new BigDecimal("800"), "test", TransferType.NORMAL))
                .expectException(BusinessException.class);
        fixture.givenNoPriorActivity()
                .when(new CreateTransferCommand("t1", "", RIB, new BigDecimal("800"), "test", TransferType.NORMAL))
                .expectException(BusinessException.class);
    }

    @Test
    void pendingVersExecuted() {
        fixture.given(created(TransferType.NORMAL))
                .when(new ExecuteTransferCommand("t1"))
                .expectEvents(new TransferExecutedEvent("t1", fixture.currentTime()));
    }

    @Test
    void pendingVersRejectedAvecMotif() {
        fixture.given(created(TransferType.NORMAL))
                .when(new RejectTransferCommand("t1", "compte cloture"))
                .expectEvents(new TransferRejectedEvent("t1", "compte cloture", fixture.currentTime()));
    }

    @Test
    void rejetSansMotifRefuse() {
        fixture.given(created(TransferType.NORMAL))
                .when(new RejectTransferCommand("t1", " "))
                .expectException(BusinessException.class)
                .expectNoEvents();
    }

    @Test
    void pendingVersCanceled() {
        fixture.given(created(TransferType.NORMAL))
                .when(new CancelTransferCommand("t1"))
                .expectEvents(new TransferCanceledEvent("t1", fixture.currentTime()));
    }

    @Test
    void executedEstUnEtatFinal() {
        fixture.given(created(TransferType.NORMAL), new TransferExecutedEvent("t1", fixture.currentTime()))
                .when(new CancelTransferCommand("t1"))
                .expectException(BusinessException.class)
                .expectExceptionMessage("Transition interdite : EXECUTED -> CANCELED")
                .expectNoEvents();
    }

    @Test
    void virementInstantaneNePeutPasEtreAnnule() {
        fixture.given(created(TransferType.INSTANTANE), new TransferExecutedEvent("t1", fixture.currentTime()))
                .when(new CancelTransferCommand("t1"))
                .expectException(BusinessException.class);
    }

    @Test
    void canceledNePeutPasEtreExecute() {
        fixture.given(created(TransferType.NORMAL), new TransferCanceledEvent("t1", fixture.currentTime()))
                .when(new ExecuteTransferCommand("t1"))
                .expectException(BusinessException.class)
                .expectExceptionMessage("Transition interdite : CANCELED -> EXECUTED");
    }

    @Test
    void rejectedNePeutPasEtreExecute() {
        fixture.given(created(TransferType.NORMAL), new TransferRejectedEvent("t1", "x", fixture.currentTime()))
                .when(new ExecuteTransferCommand("t1"))
                .expectException(BusinessException.class)
                .expectExceptionMessage("Transition interdite : REJECTED -> EXECUTED");
    }
}
