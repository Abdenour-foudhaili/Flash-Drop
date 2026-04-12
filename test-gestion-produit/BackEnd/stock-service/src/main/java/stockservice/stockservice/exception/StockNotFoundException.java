package stockservice.stockservice.exception;

public class StockNotFoundException extends RuntimeException {
    public StockNotFoundException(Long id) {
        super("Stock non trouvé avec l'id: " + id);
    }
    public StockNotFoundException(String message) {
        super(message);
    }
}
