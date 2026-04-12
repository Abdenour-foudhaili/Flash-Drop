package produitservice.produitservice.entity.enums;

/**
 * Product Lifecycle Status
 * Represents the different states a product can be in during its lifecycle
 */
public enum ProductStatus {
    
    /**
     * Product is newly created, not yet active for sale
     */
    DRAFT,
    
    /**
     * Product is active and available for purchase
     */
    ACTIVE,
    
    /**
     * Product is part of an ongoing flash sale
     */
    FLASH_SALE,
    
    /**
     * Product is out of stock
     */
    OUT_OF_STOCK,
    
    /**
     * Product flash sale has expired
     */
    EXPIRED,
    
    /**
     * Product is temporarily discontinued
     */
    DISCONTINUED,
    
    /**
     * Product has been permanently deleted (soft delete)
     */
    ARCHIVED
}
