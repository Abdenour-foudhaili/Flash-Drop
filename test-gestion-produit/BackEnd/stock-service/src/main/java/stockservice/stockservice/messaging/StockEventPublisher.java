package stockservice.stockservice.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;
import stockservice.stockservice.config.RabbitMQConfig;
import stockservice.stockservice.entity.Stock;

import java.time.OffsetDateTime;
import java.util.HashMap;
import java.util.Map;

@Component
public class StockEventPublisher {

    private static final Logger logger = LoggerFactory.getLogger(StockEventPublisher.class);
    private final RabbitTemplate rabbitTemplate;

    public StockEventPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publishStockCreated(Stock stock) {
        send(RabbitMQConfig.STOCK_EXCHANGE, RabbitMQConfig.STOCK_CREATED_KEY, buildEvent(stock, "STOCK_CREATED", null));
        logger.info("Published STOCK_CREATED for productId: {}", stock.getProductId());
    }

    public void publishStockUpdated(Stock stock) {
        send(RabbitMQConfig.STOCK_EXCHANGE, RabbitMQConfig.STOCK_UPDATED_KEY, buildEvent(stock, "STOCK_UPDATED", null));
        logger.info("Published STOCK_UPDATED for productId: {}", stock.getProductId());
    }

    public void publishStockReserved(Stock stock, Integer quantite) {
        send(RabbitMQConfig.STOCK_EXCHANGE, RabbitMQConfig.STOCK_UPDATED_KEY, buildEvent(stock, "STOCK_RESERVED", quantite));
    }

    public void publishStockReleased(Stock stock, Integer quantite) {
        send(RabbitMQConfig.STOCK_EXCHANGE, RabbitMQConfig.STOCK_UPDATED_KEY, buildEvent(stock, "STOCK_RELEASED", quantite));
    }

    public void publishLowStockAlert(Stock stock) {
        send(RabbitMQConfig.STOCK_EXCHANGE, RabbitMQConfig.STOCK_LOW_KEY, buildEvent(stock, "LOW_STOCK_ALERT", null));
        logger.warn("Published LOW_STOCK_ALERT for productId: {} (dispo: {})", stock.getProductId(), stock.getQuantiteDisponible());
    }

    public void publishOutOfStock(Stock stock) {
        send(RabbitMQConfig.STOCK_EXCHANGE, RabbitMQConfig.STOCK_OUT_KEY, buildEvent(stock, "OUT_OF_STOCK", null));
        logger.warn("Published OUT_OF_STOCK for productId: {}", stock.getProductId());
    }

    private void send(String exchange, String routingKey, Map<String, Object> event) {
        rabbitTemplate.convertAndSend(exchange, routingKey, event);
    }

    private Map<String, Object> buildEvent(Stock stock, String eventType, Integer quantite) {
        Map<String, Object> event = new HashMap<>();
        event.put("eventType", eventType);
        event.put("stockId", stock.getId());
        event.put("productId", stock.getProductId());
        event.put("productName", stock.getProductName());
        event.put("quantite", stock.getQuantite());
        event.put("quantiteReservee", stock.getQuantiteReservee());
        event.put("quantiteDisponible", stock.getQuantiteDisponible());
        event.put("seuilAlerte", stock.getSeuilAlerte());
        if (quantite != null) event.put("quantiteOperation", quantite);
        event.put("timestamp", OffsetDateTime.now().toString());
        return event;
    }
}
