package stockservice.stockservice.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    // Exchanges
    public static final String STOCK_EXCHANGE = "stock.exchange";
    public static final String PRODUCT_EXCHANGE = "product.exchange";

    // Stock queues & routing keys
    public static final String STOCK_CREATED_QUEUE  = "stock.created.queue";
    public static final String STOCK_UPDATED_QUEUE  = "stock.updated.queue";
    public static final String STOCK_LOW_QUEUE      = "stock.low.queue";
    public static final String STOCK_OUT_QUEUE      = "stock.out.queue";
    public static final String STOCK_CREATED_KEY    = "stock.created";
    public static final String STOCK_UPDATED_KEY    = "stock.updated";
    public static final String STOCK_LOW_KEY        = "stock.low";
    public static final String STOCK_OUT_KEY        = "stock.out";

    // Listen to product events
    public static final String PRODUCT_DELETED_QUEUE_STOCK = "stock.product.deleted.queue";

    @Bean
    public MessageConverter messageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(messageConverter());
        return template;
    }

    // Stock exchange (Direct) — owned by stock-service
    @Bean
    public DirectExchange stockExchange() {
        return new DirectExchange(STOCK_EXCHANGE, true, false);
    }

    // Product exchange (Topic) — declared passively, already exists from product-service
    @Bean
    public TopicExchange productExchange() {
        return new TopicExchange(PRODUCT_EXCHANGE, true, false);
    }

    // Stock queues
    @Bean public Queue stockCreatedQueue() { return QueueBuilder.durable(STOCK_CREATED_QUEUE).build(); }
    @Bean public Queue stockUpdatedQueue() { return QueueBuilder.durable(STOCK_UPDATED_QUEUE).build(); }
    @Bean public Queue stockLowQueue()     { return QueueBuilder.durable(STOCK_LOW_QUEUE).build(); }
    @Bean public Queue stockOutQueue()     { return QueueBuilder.durable(STOCK_OUT_QUEUE).build(); }

    // Bindings for stock exchange
    @Bean public Binding stockCreatedBinding() { return BindingBuilder.bind(stockCreatedQueue()).to(stockExchange()).with(STOCK_CREATED_KEY); }
    @Bean public Binding stockUpdatedBinding() { return BindingBuilder.bind(stockUpdatedQueue()).to(stockExchange()).with(STOCK_UPDATED_KEY); }
    @Bean public Binding stockLowBinding()     { return BindingBuilder.bind(stockLowQueue()).to(stockExchange()).with(STOCK_LOW_KEY); }
    @Bean public Binding stockOutBinding()     { return BindingBuilder.bind(stockOutQueue()).to(stockExchange()).with(STOCK_OUT_KEY); }
}
