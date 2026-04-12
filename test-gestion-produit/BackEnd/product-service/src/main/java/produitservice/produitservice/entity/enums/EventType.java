package produitservice.produitservice.entity.enums;

/**
 * Event Types for RabbitMQ messaging
 * Defines all possible event types that can be published
 */
public enum EventType {
    
    /**
     * Product has been created
     */
    PRODUCT_CREATED,
    
    /**
     * Product has been updated
     */
    PRODUCT_UPDATED,
    
    /**
     * Product has been deleted
     */
    PRODUCT_DELETED,
    
    /**
     * Flash sale has started
     */
    FLASH_SALE_STARTED,
    
    /**
     * Flash sale has ended
     */
    FLASH_SALE_ENDED,
    
    /**
     * Product flash sale has expired
     */
    PRODUCT_EXPIRED,
    
    /**
     * Product stock is running low (threshold reached)
     */
    LOW_STOCK_ALERT,
    
    /**
     * Product is out of stock
     */
    OUT_OF_STOCK,
    
    /**
     * Product stock has been updated
     */
    STOCK_UPDATED,
    
    /**
     * Product price has been updated
     */
    PRICE_UPDATED
}
