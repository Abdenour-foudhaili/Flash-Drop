package produitservice.produitservice.client;

import org.springframework.stereotype.Component;

/**
 * Stock Service Client Fallback
 * Fallback implementation when Stock Service is unavailable
 */
@Component
public class StockServiceClientFallback implements StockServiceClient {

    @Override
    public Integer getAvailableStock(Long productId) {
        // Return null to indicate service unavailable, fallback to local stock
        return null;
    }

    @Override
    public Boolean reserveStock(Long productId, Integer quantity) {
        // Return false when service unavailable
        return false;
    }

    @Override
    public Boolean releaseStock(Long productId, Integer quantity) {
        // Return false when service unavailable
        return false;
    }

    @Override
    public Boolean confirmStockDeduction(Long productId, Integer quantity) {
        // Return false when service unavailable
        return false;
    }
}
