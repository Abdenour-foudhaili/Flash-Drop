package produitservice.produitservice.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import produitservice.produitservice.config.RabbitMQConfig;
import produitservice.produitservice.dto.FlashSaleEventDTO;
import produitservice.produitservice.entity.Product;
import produitservice.produitservice.entity.enums.EventType;

/**
 * Event Publisher
 * Publishes events to RabbitMQ for inter-service communication
 */
@Component
public class EventPublisher {

    private static final Logger logger = LoggerFactory.getLogger(EventPublisher.class);

    private final RabbitTemplate rabbitTemplate;

    public EventPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    /**
     * Publish product created event
     */
    public void publishProductCreated(Product product) {
        FlashSaleEventDTO event = buildEventDTO(product, EventType.PRODUCT_CREATED, 
            "Product created successfully");
        
        rabbitTemplate.convertAndSend(
            RabbitMQConfig.PRODUCT_EXCHANGE, 
            RabbitMQConfig.PRODUCT_CREATED_KEY, 
            event
        );
        logger.info("Published PRODUCT_CREATED event for product id: {}", product.getId());
    }

    /**
     * Publish product updated event
     */
    public void publishProductUpdated(Product product) {
        FlashSaleEventDTO event = buildEventDTO(product, EventType.PRODUCT_UPDATED, 
            "Product updated successfully");
        
        rabbitTemplate.convertAndSend(
            RabbitMQConfig.PRODUCT_EXCHANGE, 
            RabbitMQConfig.PRODUCT_UPDATED_KEY, 
            event
        );
        logger.info("Published PRODUCT_UPDATED event for product id: {}", product.getId());
    }

    /**
     * Publish product deleted event
     */
    public void publishProductDeleted(Long productId, String productName) {
        FlashSaleEventDTO event = new FlashSaleEventDTO.Builder()
            .productId(productId)
            .productName(productName)
            .eventType(EventType.PRODUCT_DELETED)
            .message("Product deleted")
            .build();
        
        rabbitTemplate.convertAndSend(
            RabbitMQConfig.PRODUCT_EXCHANGE, 
            RabbitMQConfig.PRODUCT_DELETED_KEY, 
            event
        );
        logger.info("Published PRODUCT_DELETED event for product id: {}", productId);
    }

    /**
     * Publish flash sale started event
     */
    public void publishFlashSaleStarted(Product product) {
        FlashSaleEventDTO event = buildEventDTO(product, EventType.FLASH_SALE_STARTED, 
            "Flash sale has started for product");
        
        rabbitTemplate.convertAndSend(
            RabbitMQConfig.FLASH_SALE_EXCHANGE, 
            RabbitMQConfig.FLASH_SALE_STARTED_KEY, 
            event
        );
        logger.info("Published FLASH_SALE_STARTED event for product id: {}", product.getId());
    }

    /**
     * Publish flash sale ended event
     */
    public void publishFlashSaleEnded(Product product) {
        FlashSaleEventDTO event = buildEventDTO(product, EventType.FLASH_SALE_ENDED, 
            "Flash sale has ended for product");
        
        rabbitTemplate.convertAndSend(
            RabbitMQConfig.FLASH_SALE_EXCHANGE, 
            RabbitMQConfig.FLASH_SALE_ENDED_KEY, 
            event
        );
        logger.info("Published FLASH_SALE_ENDED event for product id: {}", product.getId());
    }

    /**
     * Publish product expired event
     */
    public void publishProductExpired(Product product) {
        FlashSaleEventDTO event = buildEventDTO(product, EventType.PRODUCT_EXPIRED, 
            "Product flash sale has expired");
        
        rabbitTemplate.convertAndSend(
            RabbitMQConfig.PRODUCT_EXCHANGE, 
            RabbitMQConfig.PRODUCT_EXPIRED_KEY, 
            event
        );
        logger.info("Published PRODUCT_EXPIRED event for product id: {}", product.getId());
    }

    /**
     * Publish low stock alert event
     */
    public void publishLowStockAlert(Product product) {
        FlashSaleEventDTO event = buildEventDTO(product, EventType.LOW_STOCK_ALERT, 
            "Product stock is running low");
        
        rabbitTemplate.convertAndSend(
            RabbitMQConfig.STOCK_EXCHANGE, 
            RabbitMQConfig.LOW_STOCK_KEY, 
            event
        );
        logger.warn("Published LOW_STOCK_ALERT event for product id: {} (stock: {})", 
            product.getId(), product.getStock());
    }

    /**
     * Publish out of stock event
     */
    public void publishOutOfStock(Product product) {
        FlashSaleEventDTO event = buildEventDTO(product, EventType.OUT_OF_STOCK, 
            "Product is out of stock");
        
        rabbitTemplate.convertAndSend(
            RabbitMQConfig.STOCK_EXCHANGE, 
            RabbitMQConfig.OUT_OF_STOCK_KEY, 
            event
        );
        logger.warn("Published OUT_OF_STOCK event for product id: {}", product.getId());
    }

    /**
     * Publish stock updated event
     */
    public void publishStockUpdated(Product product) {
        FlashSaleEventDTO event = buildEventDTO(product, EventType.STOCK_UPDATED, 
            "Product stock has been updated");
        
        rabbitTemplate.convertAndSend(
            RabbitMQConfig.STOCK_EXCHANGE, 
            RabbitMQConfig.STOCK_UPDATED_KEY, 
            event
        );
        logger.info("Published STOCK_UPDATED event for product id: {} (new stock: {})", 
            product.getId(), product.getStock());
    }

    /**
     * Build event DTO from product
     */
    private FlashSaleEventDTO buildEventDTO(Product product, EventType eventType, String message) {
        return new FlashSaleEventDTO.Builder()
            .productId(product.getId())
            .productName(product.getName())
            .eventType(eventType)
            .productStatus(product.getProductStatus())
            .originalPrice(product.getPrice())
            .finalPrice(product.getFinalPrice())
            .discountPercentage(product.getDiscountPercentage())
            .stock(product.getStock())
            .flashStartDate(product.getFlashStartDate())
            .flashEndDate(product.getFlashEndDate())
            .message(message)
            .build();
    }
}
