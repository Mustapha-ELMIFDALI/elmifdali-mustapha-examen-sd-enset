package elmifdali.beneficiaryservice.query;

public class BeneficiaryNotFoundException extends RuntimeException {
    public BeneficiaryNotFoundException(String id) {
        super("Beneficiaire introuvable : " + id);
    }
}
