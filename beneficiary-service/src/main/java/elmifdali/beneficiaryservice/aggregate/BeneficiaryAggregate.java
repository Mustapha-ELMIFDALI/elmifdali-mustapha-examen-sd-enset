package elmifdali.beneficiaryservice.aggregate;

import elmifdali.coreapi.beneficiary.BeneficiaryCommands.CreateBeneficiaryCommand;
import elmifdali.coreapi.beneficiary.BeneficiaryCommands.DeleteBeneficiaryCommand;
import elmifdali.coreapi.beneficiary.BeneficiaryCommands.UpdateBeneficiaryCommand;
import elmifdali.coreapi.beneficiary.BeneficiaryEvents.BeneficiaryCreatedEvent;
import elmifdali.coreapi.beneficiary.BeneficiaryEvents.BeneficiaryDeletedEvent;
import elmifdali.coreapi.beneficiary.BeneficiaryEvents.BeneficiaryUpdatedEvent;
import elmifdali.coreapi.beneficiary.BeneficiaryType;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.spring.stereotype.Aggregate;

import java.math.BigInteger;

import static org.axonframework.modelling.command.AggregateLifecycle.apply;
import static org.axonframework.modelling.command.AggregateLifecycle.markDeleted;

@Aggregate
public class BeneficiaryAggregate {

    @AggregateIdentifier
    private String id;
    private String nom;
    private String prenom;
    private String rib;
    private BeneficiaryType type;

    protected BeneficiaryAggregate() {
        // requis par Axon
    }

    @CommandHandler
    public BeneficiaryAggregate(CreateBeneficiaryCommand command) {
        verifierRegles(command.nom(), command.prenom(), command.rib(), command.type());
        apply(new BeneficiaryCreatedEvent(command.id(), command.nom().trim(), clean(command.prenom()),
                normaliser(command.rib()), command.type()));
    }

    @CommandHandler
    public void handle(UpdateBeneficiaryCommand command) {
        verifierRegles(command.nom(), command.prenom(), command.rib(), command.type());
        apply(new BeneficiaryUpdatedEvent(id, command.nom().trim(), clean(command.prenom()),
                normaliser(command.rib()), command.type()));
    }

    @CommandHandler
    public void handle(DeleteBeneficiaryCommand command) {
        apply(new BeneficiaryDeletedEvent(id));
    }

    @EventSourcingHandler
    public void on(BeneficiaryCreatedEvent event) {
        this.id = event.id();
        this.nom = event.nom();
        this.prenom = event.prenom();
        this.rib = event.rib();
        this.type = event.type();
    }

    @EventSourcingHandler
    public void on(BeneficiaryUpdatedEvent event) {
        this.nom = event.nom();
        this.prenom = event.prenom();
        this.rib = event.rib();
        this.type = event.type();
    }

    @EventSourcingHandler
    public void on(BeneficiaryDeletedEvent event) {
        markDeleted();
    }

    private void verifierRegles(String nom, String prenom, String rib, BeneficiaryType type) {
        if (nom == null || nom.isBlank()) {
            throw new BusinessException("Le nom du beneficiaire est obligatoire");
        }
        if (type == null) {
            throw new BusinessException("Le type de personne (PHYSIQUE ou MORALE) est obligatoire");
        }
        if (type == BeneficiaryType.PHYSIQUE && (prenom == null || prenom.isBlank())) {
            throw new BusinessException("Le prenom est obligatoire pour une personne physique");
        }
        if (!simulerServiceValidationRib(normaliser(rib))) {
            throw new BusinessException("RIB invalide : " + rib);
        }
    }

    /**
     * Simule l'appel au service REST de validation des RIB.
     * Un RIB marocain contient 24 chiffres : banque (3) + ville (3) + compte (16) + cle (2).
     * La cle est valide si le nombre complet est divisible par 97.
     */
    private boolean simulerServiceValidationRib(String rib) {
        if (rib == null || !rib.matches("\\d{24}")) {
            return false;
        }
        return new BigInteger(rib).mod(BigInteger.valueOf(97)).intValue() == 0;
    }

    private static String normaliser(String rib) {
        return rib == null ? null : rib.replaceAll("\\s", "");
    }

    private static String clean(String value) {
        return value == null ? null : value.trim();
    }
}
