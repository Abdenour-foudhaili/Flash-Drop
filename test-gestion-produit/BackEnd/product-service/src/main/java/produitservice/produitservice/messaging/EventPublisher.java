package produitservice.produitservice.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import produitservice.produitservice.config.RabbitMQConfig;
import produitservice.produitservice.dto.FlashSaleEventDTO;
import produitservice.produitservice.entity.Product;
import produitservice.produitservice.entity.enums.EventType;

@Component
public class EventPublisher {

    private static final Logger logger = LoggerFactory.getLogger(EventPublisher.class);
    private final RabbitTemplate rabbitTemplate;

    public EventPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publishProductCreated(Product product) {
        send(RabbitMQConfig.PRODUCT_EXCHANGE, RabbitMQConfig.PRODUCT_CREATED_KEY,
            build(product, EventType.PRODUCT_CREATED, "Product created successfully"));
        logger.info("Published PRODUCT_CREATED for product id: {}", product.getId());
    }

    public void publishProductUpdated(Product product) {
        send(RabbitMQConfig.PRODUCT_EXCHANGE, RabbitMQConfig.PRODUCT_UPDATED_KEY,
            build(product, EventType.PRODUCT_UPDATED, "Product updated successfully"));
        logger.info("Published PRODUCT_UPDATED for product id: {}", product.getId());
    }

    public void publishProductDeleted(Long productId, String productName) {
        FlashSaleEventDTO event = new FlashSaleEventDTO.Builder()
            .productId(productId).productName(productName)
            .eventType(EventType.PRODUCT_DELETED).message("Product deleted").build();
        send(RabbitMQConfig.PRODUCT_EXCHANGE, RabbitMQConfig.PRODUCT_DELETED_KEY, event);
        logger.info("Published PRODUCT_DELETED for product id: {}", productId);
    }

    public void publishFlashSaleStarted(Product product) {
        send(RabbitMQConfig.FLASH_SALE_EXCHANGE, RabbitMQConfig.FLASH_SALE_STARTED_KEY,
            build(product, EventType.FLASH_SALE_STARTED, "Flash sale started"));
    }

    public void publishFlashSaleEnded(Product product) {
        send(RabbitMQConfig.FLASH_SALE_EXCHANGE, RabbitMQConfig.FLASH_SALE_ENDED_KEY,
            build(product, EventType.FLASH_SALE_ENDED, "Flash sale ended"));
    }

    public void publishProductExpired(Product product) {
        send(RabbitMQConfig.PRODUCT_EXCHANGE, RabbitMQConfig.PRODUCT_EXPIRED_KEY,
            build(product, EventType.PRODUCT_EXPIRED, "Product flash sale expired"));
    }

    private void send(String exchange, String routingKey, FlashSaleEventDTO event) {
        rabbitTemplate.convertAndSend(exchange, routingKey, event);
    }

    private FlashSaleEventDTO build(Product product, EventType eventType, String message) {
        return new FlashSaleEventDTO.Builder()
            .productId(product.getId())
            .productName(product.getName())
            .eventType(eventType)
            .productStatus(product.getProductStatus())
            .originalPrice(product.getPrice())
            .finalPrice(product.getFinalPrice())
            .discountPercentage(product.getDiscountPercentage())
            .flashStartDate(product.getFlashStartDate())
            .flashEndDate(product.getFlashEndDate())
            .message(message)
            .build();
    }
}
