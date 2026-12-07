package elmifdali.coreapi.beneficiary;

public final class BeneficiaryEvents {
    private BeneficiaryEvents() {
    }

    public record BeneficiaryCreatedEvent(String id, String nom, String prenom, String rib, BeneficiaryType type) {
    }

    public record BeneficiaryUpdatedEvent(String id, String nom, String prenom, String rib, BeneficiaryType type) {
    }

    public record BeneficiaryDeletedEvent(String id) {
    }
}
