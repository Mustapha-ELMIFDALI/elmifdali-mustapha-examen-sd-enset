package elmifdali.coreapi.beneficiary;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

public final class BeneficiaryCommands {
    private BeneficiaryCommands() {
    }

    public record CreateBeneficiaryCommand(@TargetAggregateIdentifier String id,
                                           String nom, String prenom, String rib, BeneficiaryType type) {
    }

    public record UpdateBeneficiaryCommand(@TargetAggregateIdentifier String id,
                                           String nom, String prenom, String rib, BeneficiaryType type) {
    }

    public record DeleteBeneficiaryCommand(@TargetAggregateIdentifier String id) {
    }
}
