package stockservice.stockservice.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import stockservice.stockservice.repository.StockRepository;

// Listener désactivé temporairement - sera activé quand product.exchange sera disponible
@Component
public class ProductEventListener {

    private static final Logger logger = LoggerFactory.getLogger(ProductEventListener.class);
    private final StockRepository stockRepository;

    public ProductEventListener(StockRepository stockRepository) {
        this.stockRepository = stockRepository;
    }
}
