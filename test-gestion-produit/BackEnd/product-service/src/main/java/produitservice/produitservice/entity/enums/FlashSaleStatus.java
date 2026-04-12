package produitservice.produitservice.entity.enums;

/**
 * Flash Sale Status
 * Represents the computed dynamic state of a flash sale for a product.
 * This status is calculated in real-time and NOT persisted in database.
 */
public enum FlashSaleStatus {

    /**
     * Current date < flashStartDate
     * Flash sale is scheduled but has not started yet
     */
    NOT_STARTED,

    /**
     * Current date is between flashStartDate and flashEndDate
     * AND stock > 0
     * Flash sale is currently active and available for purchase
     */
    ACTIVE,

    /**
     * Current date > flashEndDate
     * Flash sale period has passed
     */
    EXPIRED,

    /**
     * Stock == 0 (this status overrides all other statuses)
     * Product is temporarily unavailable due to no inventory
     */
    OUT_OF_STOCK
}
