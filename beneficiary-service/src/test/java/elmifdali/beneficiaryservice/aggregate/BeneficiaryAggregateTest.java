package elmifdali.beneficiaryservice.aggregate;

import elmifdali.coreapi.beneficiary.BeneficiaryCommands.CreateBeneficiaryCommand;
import elmifdali.coreapi.beneficiary.BeneficiaryCommands.DeleteBeneficiaryCommand;
import elmifdali.coreapi.beneficiary.BeneficiaryCommands.UpdateBeneficiaryCommand;
import elmifdali.coreapi.beneficiary.BeneficiaryEvents.BeneficiaryCreatedEvent;
import elmifdali.coreapi.beneficiary.BeneficiaryEvents.BeneficiaryDeletedEvent;
import elmifdali.coreapi.beneficiary.BeneficiaryEvents.BeneficiaryUpdatedEvent;
import elmifdali.coreapi.beneficiary.BeneficiaryType;
import org.axonframework.test.aggregate.AggregateTestFixture;
import org.axonframework.test.aggregate.FixtureConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class BeneficiaryAggregateTest {

    private static final String RIB_VALIDE = "007780000123456789012396";
    private static final String RIB_VALIDE_2 = "230780000987654321098751";

    private FixtureConfiguration<BeneficiaryAggregate> fixture;

    @BeforeEach
    void setUp() {
        fixture = new AggregateTestFixture<>(BeneficiaryAggregate.class);
    }

    @Test
    void creationAvecRibValide() {
        fixture.givenNoPriorActivity()
                .when(new CreateBeneficiaryCommand("b1", "Alami", "Sara", RIB_VALIDE, BeneficiaryType.PHYSIQUE))
                .expectSuccessfulHandlerExecution()
                .expectEvents(new BeneficiaryCreatedEvent("b1", "Alami", "Sara", RIB_VALIDE, BeneficiaryType.PHYSIQUE));
    }

    @Test
    void ribAvecEspacesEstNormalise() {
        fixture.givenNoPriorActivity()
                .when(new CreateBeneficiaryCommand("b1", "OCP", null, "007 780 0001234567890123 96", BeneficiaryType.MORALE))
                .expectEvents(new BeneficiaryCreatedEvent("b1", "OCP", null, RIB_VALIDE, BeneficiaryType.MORALE));
    }

    @Test
    void creationRefuseeSiCleRibIncorrecte() {
        fixture.givenNoPriorActivity()
                .when(new CreateBeneficiaryCommand("b1", "Alami", "Sara", "007780000123456789012397", BeneficiaryType.PHYSIQUE))
                .expectException(BusinessException.class)
                .expectExceptionMessage("RIB invalide : 007780000123456789012397")
                .expectNoEvents();
    }

    @Test
    void creationRefuseeSiRibMalForme() {
        fixture.givenNoPriorActivity()
                .when(new CreateBeneficiaryCommand("b1", "Alami", "Sara", "12AB", BeneficiaryType.PHYSIQUE))
                .expectException(BusinessException.class)
                .expectNoEvents();
    }

    @Test
    void prenomObligatoirePourPersonnePhysique() {
        fixture.givenNoPriorActivity()
                .when(new CreateBeneficiaryCommand("b1", "Alami", "", RIB_VALIDE, BeneficiaryType.PHYSIQUE))
                .expectException(BusinessException.class)
                .expectExceptionMessage("Le prenom est obligatoire pour une personne physique");
    }

    @Test
    void nomEtTypeObligatoires() {
        fixture.givenNoPriorActivity()
                .when(new CreateBeneficiaryCommand("b1", " ", "Sara", RIB_VALIDE, BeneficiaryType.PHYSIQUE))
                .expectException(BusinessException.class);
        fixture.givenNoPriorActivity()
                .when(new CreateBeneficiaryCommand("b1", "Alami", "Sara", RIB_VALIDE, null))
                .expectException(BusinessException.class);
    }

    @Test
    void modificationDuBeneficiaire() {
        fixture.given(new BeneficiaryCreatedEvent("b1", "Alami", "Sara", RIB_VALIDE, BeneficiaryType.PHYSIQUE))
                .when(new UpdateBeneficiaryCommand("b1", "Alami", "Sara", RIB_VALIDE_2, BeneficiaryType.PHYSIQUE))
                .expectEvents(new BeneficiaryUpdatedEvent("b1", "Alami", "Sara", RIB_VALIDE_2, BeneficiaryType.PHYSIQUE));
    }

    @Test
    void modificationRefuseeSiRibInvalide() {
        fixture.given(new BeneficiaryCreatedEvent("b1", "Alami", "Sara", RIB_VALIDE, BeneficiaryType.PHYSIQUE))
                .when(new UpdateBeneficiaryCommand("b1", "Alami", "Sara", "111", BeneficiaryType.PHYSIQUE))
                .expectException(BusinessException.class)
                .expectNoEvents();
    }

    @Test
    void suppressionDuBeneficiaire() {
        fixture.given(new BeneficiaryCreatedEvent("b1", "Alami", "Sara", RIB_VALIDE, BeneficiaryType.PHYSIQUE))
                .when(new DeleteBeneficiaryCommand("b1"))
                .expectEvents(new BeneficiaryDeletedEvent("b1"))
                .expectMarkedDeleted();
    }
}
