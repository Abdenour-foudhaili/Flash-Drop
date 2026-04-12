package produitservice.produitservice.exception;

/**
 * Exception thrown when flash sale dates are invalid
 */
public class InvalidFlashSaleException extends RuntimeException {

    public InvalidFlashSaleException(String message) {
        super(message);
    }

    public InvalidFlashSaleException(String message, Throwable cause) {
        super(message, cause);
    }
}
