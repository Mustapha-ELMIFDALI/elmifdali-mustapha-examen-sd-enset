package elmifdali.beneficiaryservice.aggregate;

public class BusinessException extends RuntimeException {
    public BusinessException(String message) {
        super(message);
    }
}
