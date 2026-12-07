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

    /** enveloppe typee : Jackson perd le type des elements d une List transportee par Axon Server */
    public record BeneficiaryList(java.util.List<BeneficiaryDTO> items) {
    }

    public record BeneficiaryDTO(String id, String nom, String prenom, String rib, BeneficiaryType type) {
    }
}
