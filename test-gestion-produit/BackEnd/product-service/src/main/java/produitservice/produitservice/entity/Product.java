package produitservice.produitservice.entity;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import produitservice.produitservice.StringListJsonConverter;
import produitservice.produitservice.entity.enums.FlashSaleStatus;
import produitservice.produitservice.entity.enums.ProductStatus;

/**
 * Product Entity
 * Represents a product in the e-commerce platform with flash sale management capabilities
 */
@Entity
@Table(name = "products")
public class Product {

    // Logger for debugging date/time issues
    private static final Logger logger = LoggerFactory.getLogger(Product.class);

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(columnDefinition = "LONGTEXT")
    private String description;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal price;

    @Column(nullable = false)
    private Integer stock;

    @Column(length = 120)
    private String category;

    @Column(name = "discount_percentage", nullable = false)
    private Integer discountPercentage;

    @Column(name = "flash_start_date")
    private OffsetDateTime flashStartDate;

    @Column(name = "flash_end_date")
    private OffsetDateTime flashEndDate;

    @Column(name = "created_at", updatable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at")
    private OffsetDateTime updatedAt;

    @Column(name = "image_url", columnDefinition = "LONGTEXT")
    private String imageUrl;

    @Convert(converter = StringListJsonConverter.class)
    @Column(name = "images", columnDefinition = "LONGTEXT")
    private List<String> images = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    @Column(name = "product_status", nullable = false, length = 30)
    private ProductStatus productStatus = ProductStatus.ACTIVE;

    @Enumerated(EnumType.STRING)
    @Column(name = "flash_sale_status", nullable = false, length = 20)
    private FlashSaleStatus flashSaleStatus = FlashSaleStatus.NOT_STARTED;

    @Column(name = "final_price", precision = 19, scale = 2)
    private BigDecimal finalPrice;

    @Column(name = "low_stock_threshold", nullable = false)
    private Integer lowStockThreshold = 10;

    public Product() {
        // for JPA
    }

    /**
     * Calculate final price with discount applied
     * @return discounted price or original price if no discount
     */
    public BigDecimal calculateFinalPrice() {
        if (discountPercentage == null || discountPercentage <= 0) {
            return price;
        }
        
        BigDecimal discountAmount = price
            .multiply(BigDecimal.valueOf(discountPercentage))
            .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        
        return price.subtract(discountAmount).setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Check and determine the dynamic flash sale status.
     * This method computes the status based on:
     * 1. Stock level (priority: if stock == 0 → OUT_OF_STOCK)
     * 2. Current date vs flash sale dates (compared in UTC to avoid timezone issues)
     *
     * Business Rules:
     * - If stock == 0 → OUT_OF_STOCK (overrides everything)
     * - If current date < flashStartDate → NOT_STARTED
     * - If current date > flashEndDate → EXPIRED
     * - If flashStartDate <= current date <= flashEndDate → ACTIVE
     *
     * TIMEZONE HANDLING:
     * All dates are converted to UTC (Instant) before comparison to ensure
     * consistent behavior regardless of how dates were stored or the system's timezone.
     *
     * @return computed FlashSaleStatus (not persisted, calculated in real-time)
     */
    public FlashSaleStatus checkFlashSaleStatus() {
        // Priority 1: Check stock - OUT_OF_STOCK overrides all other statuses
        if (stock == null || stock <= 0) {
            logger.debug("Product {} flash status: OUT_OF_STOCK (stock={})", this.id, this.stock);
            return FlashSaleStatus.OUT_OF_STOCK;
        }

        // If no flash sale dates defined, treat as NOT_STARTED
        if (flashStartDate == null || flashEndDate == null) {
            logger.debug("Product {} flash status: NOT_STARTED (dates not defined)", this.id);
            return FlashSaleStatus.NOT_STARTED;
        }

        // Get current time in UTC to avoid timezone issues
        Instant nowUtc = Instant.now();
        Instant startUtc = flashStartDate.toInstant();
        Instant endUtc = flashEndDate.toInstant();

        // Debug logging for troubleshooting date/time issues
        if (logger.isDebugEnabled()) {
            logger.debug("Flash Sale Status Check for Product {}:", this.id);
            logger.debug("  Now (UTC): {}", nowUtc);
            logger.debug("  Start (UTC): {}", startUtc);
            logger.debug("  End (UTC): {}", endUtc);
            logger.debug("  Start (Original): {}", flashStartDate);
            logger.debug("  End (Original): {}", flashEndDate);
            logger.debug("  Stock: {}", stock);
        }

        // Priority 2: Check date ranges using UTC instants
        if (nowUtc.isBefore(startUtc)) {
            logger.debug("Product {} flash status: NOT_STARTED (now={} < start={})",
                this.id, nowUtc, startUtc);
            return FlashSaleStatus.NOT_STARTED;
        } else if (nowUtc.isAfter(endUtc)) {
            logger.debug("Product {} flash status: EXPIRED (now={} > end={})",
                this.id, nowUtc, endUtc);
            return FlashSaleStatus.EXPIRED;
        } else {
            logger.debug("Product {} flash status: ACTIVE (start={} <= now={} <= end={})",
                this.id, startUtc, nowUtc, endUtc);
            return FlashSaleStatus.ACTIVE;
        }
    }

    /**
     * Alternative method that accepts a specific time for testing purposes.
     * Useful for unit tests and debugging specific date scenarios.
     *
     * @param referenceTime the time to use as "now" (in UTC)
     * @return computed FlashSaleStatus
     */
    public FlashSaleStatus checkFlashSaleStatus(Instant referenceTime) {
        // Priority 1: Check stock
        if (stock == null || stock <= 0) {
            return FlashSaleStatus.OUT_OF_STOCK;
        }

        // If no flash sale dates defined
        if (flashStartDate == null || flashEndDate == null) {
            return FlashSaleStatus.NOT_STARTED;
        }

        Instant startUtc = flashStartDate.toInstant();
        Instant endUtc = flashEndDate.toInstant();

        if (referenceTime.isBefore(startUtc)) {
            return FlashSaleStatus.NOT_STARTED;
        } else if (referenceTime.isAfter(endUtc)) {
            return FlashSaleStatus.EXPIRED;
        } else {
            return FlashSaleStatus.ACTIVE;
        }
    }

    /**
     * Update the stored flash sale status field (if needed for reference)
     * Uses checkFlashSaleStatus() for computation
     */
    public void updateFlashSaleStatus() {
        this.flashSaleStatus = checkFlashSaleStatus();
    }

    /**
     * Update product status based on stock and flash sale status
     */
    public void updateProductStatus() {
        // First check stock
        if (stock == null || stock <= 0) {
            this.productStatus = ProductStatus.OUT_OF_STOCK;
            return;
        }

        // Check flash sale status and update product status accordingly
        FlashSaleStatus currentFlashStatus = checkFlashSaleStatus();

        switch (currentFlashStatus) {
            case ACTIVE:
                this.productStatus = ProductStatus.FLASH_SALE;
                break;
            case EXPIRED:
                this.productStatus = ProductStatus.EXPIRED;
                break;
            case NOT_STARTED:
            case OUT_OF_STOCK:
            default:
                this.productStatus = ProductStatus.ACTIVE;
                break;
        }
    }

    /**
     * Check if stock is low (below threshold)
     */
    public boolean isLowStock() {
        return stock != null && stock > 0 && stock <= lowStockThreshold;
    }

    /**
     * Check if this is a flash sale product
     */
    public boolean isFlashSaleProduct() {
        return flashStartDate != null && flashEndDate != null;
    }

    @PrePersist
    void onCreate() {
        OffsetDateTime now = OffsetDateTime.now();
        this.createdAt = now;
        this.updatedAt = now;
        
        // Initialize default values
        if (this.stock == null) {
            this.stock = 0;
        }
        if (this.discountPercentage == null) {
            this.discountPercentage = 0;
        }
        if (this.images == null) {
            this.images = new ArrayList<>();
        }
        if (this.lowStockThreshold == null) {
            this.lowStockThreshold = 10;
        }
        
        // Update statuses
        updateProductStatus();
        
        // Calculate final price
        this.finalPrice = calculateFinalPrice();
        
        // Resolve image URL
        this.imageUrl = resolveImageUrl(this.images);
    }

    @PreUpdate
    void onUpdate() {
        this.updatedAt = OffsetDateTime.now();
        
        // Ensure non-null values
        if (this.stock == null) {
            this.stock = 0;
        }
        if (this.discountPercentage == null) {
            this.discountPercentage = 0;
        }
        if (this.images == null) {
            this.images = new ArrayList<>();
        }
        if (this.lowStockThreshold == null) {
            this.lowStockThreshold = 10;
        }
        
        // Update statuses
        updateProductStatus();
        
        // Recalculate final price
        this.finalPrice = calculateFinalPrice();
        
        // Update image URL
        this.imageUrl = resolveImageUrl(this.images);
    }

    private String resolveImageUrl(List<String> imageCandidates) {
        if (imageCandidates == null || imageCandidates.isEmpty()) {
            return null;
        }

        String firstImage = imageCandidates.get(0);
        if (firstImage == null) {
            return null;
        }

        String trimmed = firstImage.trim();
        if (trimmed.isEmpty()) {
            return null;
        }

        boolean isHttpUrl = trimmed.startsWith("http://") || trimmed.startsWith("https://");
        if (!isHttpUrl || trimmed.length() > 255) {
            return null;
        }

        return trimmed;
    }

    // Getters and Setters

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public Integer getStock() {
        return stock;
    }

    public void setStock(Integer stock) {
        this.stock = stock == null ? 0 : stock;
    }

    public String getCategory() {
        return category == null || category.isBlank() ? "Other" : category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public Integer getDiscountPercentage() {
        return discountPercentage;
    }

    public void setDiscountPercentage(Integer discountPercentage) {
        this.discountPercentage = discountPercentage == null ? 0 : discountPercentage;
    }

    public OffsetDateTime getFlashStartDate() {
        return flashStartDate;
    }

    public void setFlashStartDate(OffsetDateTime flashStartDate) {
        this.flashStartDate = flashStartDate;
    }

    public OffsetDateTime getFlashEndDate() {
        return flashEndDate;
    }

    public void setFlashEndDate(OffsetDateTime flashEndDate) {
        this.flashEndDate = flashEndDate;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }

    public OffsetDateTime getUpdatedAt() {
        return updatedAt;
    }

    public List<String> getImages() {
        if ((images == null || images.isEmpty()) && imageUrl != null && !imageUrl.isBlank()) {
            return List.of(imageUrl);
        }
        return images;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImages(List<String> images) {
        this.images = images == null ? new ArrayList<>() : images;
        this.imageUrl = resolveImageUrl(this.images);
    }

    public ProductStatus getProductStatus() {
        return productStatus;
    }

    public void setProductStatus(ProductStatus productStatus) {
        this.productStatus = productStatus;
    }

    public FlashSaleStatus getFlashSaleStatus() {
        return flashSaleStatus;
    }

    public void setFlashSaleStatus(FlashSaleStatus flashSaleStatus) {
        this.flashSaleStatus = flashSaleStatus;
    }

    public BigDecimal getFinalPrice() {
        return finalPrice;
    }

    public void setFinalPrice(BigDecimal finalPrice) {
        this.finalPrice = finalPrice;
    }

    public Integer getLowStockThreshold() {
        return lowStockThreshold;
    }

    public void setLowStockThreshold(Integer lowStockThreshold) {
        this.lowStockThreshold = lowStockThreshold == null ? 10 : lowStockThreshold;
    }

    public String getAvailability() {
        return stock != null && stock > 0 ? "In stock" : "Out of stock";
    }
}
