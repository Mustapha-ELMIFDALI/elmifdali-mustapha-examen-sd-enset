package elmifdali.coreapi.beneficiary;

public final class BeneficiaryQueries {
    private BeneficiaryQueries() {
    }

    public record GetAllBeneficiariesQuery() {
    }

    public record GetBeneficiaryByIdQuery(String id) {
    }

    public record SearchBeneficiariesQuery(String keyword) {
    }

    public record BeneficiaryDTO(String id, String nom, String prenom, String rib, BeneficiaryType type) {
    }
}
