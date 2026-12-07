package elmifdali.transferservice.aggregate;

public class BusinessException extends RuntimeException {
    public BusinessException(String message) {
        super(message);
    }
}
