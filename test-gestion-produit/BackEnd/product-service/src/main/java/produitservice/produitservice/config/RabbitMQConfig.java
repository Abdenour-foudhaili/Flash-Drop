package produitservice.produitservice.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * RabbitMQ Configuration
 * Sets up exchanges, queues and bindings for event-driven communication
 */
@Configuration
public class RabbitMQConfig {

    // Exchange names
    public static final String PRODUCT_EXCHANGE = "product.exchange";
    public static final String FLASH_SALE_EXCHANGE = "flashsale.exchange";
    public static final String STOCK_EXCHANGE = "stock.exchange";

    // Queue names
    public static final String PRODUCT_CREATED_QUEUE = "product.created.queue";
    public static final String PRODUCT_UPDATED_QUEUE = "product.updated.queue";
    public static final String PRODUCT_DELETED_QUEUE = "product.deleted.queue";
    public static final String FLASH_SALE_STARTED_QUEUE = "flashsale.started.queue";
    public static final String FLASH_SALE_ENDED_QUEUE = "flashsale.ended.queue";
    public static final String LOW_STOCK_QUEUE = "stock.low.queue";
    public static final String OUT_OF_STOCK_QUEUE = "stock.out.queue";
    public static final String STOCK_UPDATED_QUEUE = "stock.updated.queue";

    // Routing keys
    public static final String PRODUCT_CREATED_KEY = "product.created";
    public static final String PRODUCT_UPDATED_KEY = "product.updated";
    public static final String PRODUCT_DELETED_KEY = "product.deleted";
    public static final String FLASH_SALE_STARTED_KEY = "flashsale.started";
    public static final String FLASH_SALE_ENDED_KEY = "flashsale.ended";
    public static final String PRODUCT_EXPIRED_KEY = "product.expired";
    public static final String LOW_STOCK_KEY = "stock.low";
    public static final String OUT_OF_STOCK_KEY = "stock.out";
    public static final String STOCK_UPDATED_KEY = "stock.updated";

    @Value("${rabbitmq.exchange.product:product.exchange}")
    private String productExchange;

    @Value("${rabbitmq.exchange.flashsale:flashsale.exchange}")
    private String flashSaleExchange;

    /**
     * Message Converter
     * Uses Jackson2JsonMessageConverter for JSON serialization
     */
    @Bean
    public MessageConverter messageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    /**
     * Rabbit Template with message converter
     */
    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(messageConverter());
        return template;
    }

    /**
     * Product Exchange (Topic)
     */
    @Bean
    public TopicExchange productExchange() {
        return new TopicExchange(PRODUCT_EXCHANGE);
    }

    /**
     * Flash Sale Exchange (Topic)
     */
    @Bean
    public TopicExchange flashSaleExchange() {
        return new TopicExchange(FLASH_SALE_EXCHANGE);
    }

    /**
     * Stock Exchange (Direct)
     */
    @Bean
    public DirectExchange stockExchange() {
        return new DirectExchange(STOCK_EXCHANGE);
    }

    // Queues

    @Bean
    public Queue productCreatedQueue() {
        return new Queue(PRODUCT_CREATED_QUEUE, true);
    }

    @Bean
    public Queue productUpdatedQueue() {
        return new Queue(PRODUCT_UPDATED_QUEUE, true);
    }

    @Bean
    public Queue productDeletedQueue() {
        return new Queue(PRODUCT_DELETED_QUEUE, true);
    }

    @Bean
    public Queue flashSaleStartedQueue() {
        return new Queue(FLASH_SALE_STARTED_QUEUE, true);
    }

    @Bean
    public Queue flashSaleEndedQueue() {
        return new Queue(FLASH_SALE_ENDED_QUEUE, true);
    }

    @Bean
    public Queue lowStockQueue() {
        return new Queue(LOW_STOCK_QUEUE, true);
    }

    @Bean
    public Queue outOfStockQueue() {
        return new Queue(OUT_OF_STOCK_QUEUE, true);
    }

    @Bean
    public Queue stockUpdatedQueue() {
        return new Queue(STOCK_UPDATED_QUEUE, true);
    }

    // Bindings

    @Bean
    public Binding productCreatedBinding() {
        return BindingBuilder
            .bind(productCreatedQueue())
            .to(productExchange())
            .with(PRODUCT_CREATED_KEY);
    }

    @Bean
    public Binding productUpdatedBinding() {
        return BindingBuilder
            .bind(productUpdatedQueue())
            .to(productExchange())
            .with(PRODUCT_UPDATED_KEY);
    }

    @Bean
    public Binding productDeletedBinding() {
        return BindingBuilder
            .bind(productDeletedQueue())
            .to(productExchange())
            .with(PRODUCT_DELETED_KEY);
    }

    @Bean
    public Binding flashSaleStartedBinding() {
        return BindingBuilder
            .bind(flashSaleStartedQueue())
            .to(flashSaleExchange())
            .with(FLASH_SALE_STARTED_KEY);
    }

    @Bean
    public Binding flashSaleEndedBinding() {
        return BindingBuilder
            .bind(flashSaleEndedQueue())
            .to(flashSaleExchange())
            .with(FLASH_SALE_ENDED_KEY);
    }

    @Bean
    public Binding lowStockBinding() {
        return BindingBuilder
            .bind(lowStockQueue())
            .to(stockExchange())
            .with(LOW_STOCK_KEY);
    }

    @Bean
    public Binding outOfStockBinding() {
        return BindingBuilder
            .bind(outOfStockQueue())
            .to(stockExchange())
            .with(OUT_OF_STOCK_KEY);
    }

    @Bean
    public Binding stockUpdatedBinding() {
        return BindingBuilder
            .bind(stockUpdatedQueue())
            .to(stockExchange())
            .with(STOCK_UPDATED_KEY);
    }
}
