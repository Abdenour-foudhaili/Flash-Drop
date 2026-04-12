package produitservice.produitservice.scheduler;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import produitservice.produitservice.service.ProductService;

/**
 * Flash Sale Scheduler
 * Scheduled tasks for managing flash sale lifecycle
 */
@Component
public class FlashSaleScheduler {

    private static final Logger logger = LoggerFactory.getLogger(FlashSaleScheduler.class);

    private final ProductService productService;

    public FlashSaleScheduler(ProductService productService) {
        this.productService = productService;
    }

    /**
     * Check and update flash sale status every minute
     * This ensures products transition from SCHEDULED to ACTIVE to ENDED
     */
    @Scheduled(fixedRate = 60000) // Every minute
    public void checkFlashSaleStatus() {
        logger.debug("Running scheduled flash sale status check");
        try {
            productService.checkAndUpdateFlashSaleStatus();
        } catch (Exception e) {
            logger.error("Error during flash sale status check: {}", e.getMessage(), e);
        }
    }

    /**
     * Log flash sale statistics every 5 minutes
     */
    @Scheduled(fixedRate = 300000) // Every 5 minutes
    public void logFlashSaleStatistics() {
        logger.info("FlashDrop Product Service - Flash Sale Scheduler Active");
    }
}
