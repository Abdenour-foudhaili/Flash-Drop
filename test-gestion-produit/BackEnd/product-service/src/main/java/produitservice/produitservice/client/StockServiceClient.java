package produitservice.produitservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Stock Service Client
 * Feign client for communicating with the Stock Service
 */
@FeignClient(name = "STOCK-SERVICE", fallback = StockServiceClientFallback.class)
public interface StockServiceClient {

    /**
     * Get available stock for a product
     */
    @GetMapping("/api/stock/{productId}/available")
    Integer getAvailableStock(@PathVariable("productId") Long productId);

    /**
     * Reserve stock for an order
     */
    @PutMapping("/api/stock/{productId}/reserve")
    Boolean reserveStock(@PathVariable("productId") Long productId, @RequestParam("quantity") Integer quantity);

    /**
     * Release reserved stock
     */
    @PutMapping("/api/stock/{productId}/release")
    Boolean releaseStock(@PathVariable("productId") Long productId, @RequestParam("quantity") Integer quantity);

    /**
     * Confirm stock deduction (after successful order)
     */
    @PutMapping("/api/stock/{productId}/confirm")
    Boolean confirmStockDeduction(@PathVariable("productId") Long productId, @RequestParam("quantity") Integer quantity);
}
