package produitservice.produitservice.entity;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.OffsetDateTime;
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
        // Null guard: return safe default for null price
        if (price == null) {
            logger.warn("Product {} has null price, returning ZERO", id);
            return BigDecimal.ZERO;
        }
        
        if (discountPercentage == null || discountPercentage <= 0) {
            return price;
        }
        
        BigDecimal discountAmount = price
            .multiply(BigDecimal.valueOf(discountPercentage))
            .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        
        return price.subtract(discountAmount).setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Check and determine the dynamic flash sale status based on dates only.
     */
    public FlashSaleStatus checkFlashSaleStatus() {
        if (flashStartDate == null || flashEndDate == null) {
            return FlashSaleStatus.NOT_STARTED;
        }
        Instant nowUtc = Instant.now();
        Instant startUtc = flashStartDate.toInstant();
        Instant endUtc = flashEndDate.toInstant();
        if (nowUtc.isBefore(startUtc)) return FlashSaleStatus.NOT_STARTED;
        else if (nowUtc.isAfter(endUtc)) return FlashSaleStatus.EXPIRED;
        else return FlashSaleStatus.ACTIVE;
    }

    public FlashSaleStatus checkFlashSaleStatus(Instant referenceTime) {
        if (flashStartDate == null || flashEndDate == null) {
            return FlashSaleStatus.NOT_STARTED;
        }
        Instant startUtc = flashStartDate.toInstant();
        Instant endUtc = flashEndDate.toInstant();
        if (referenceTime.isBefore(startUtc)) return FlashSaleStatus.NOT_STARTED;
        else if (referenceTime.isAfter(endUtc)) return FlashSaleStatus.EXPIRED;
        else return FlashSaleStatus.ACTIVE;
    }

    /**
     * Update the stored flash sale status field (if needed for reference)
     * Uses checkFlashSaleStatus() for computation
     */
    public void updateFlashSaleStatus() {
        this.flashSaleStatus = checkFlashSaleStatus();
    }

    public void updateProductStatus() {
        // Don't override ARCHIVED status
        if (this.productStatus == ProductStatus.ARCHIVED) {
            return;
        }
        
        FlashSaleStatus currentFlashStatus = checkFlashSaleStatus();
        switch (currentFlashStatus) {
            case ACTIVE:   this.productStatus = ProductStatus.FLASH_SALE; break;
            case EXPIRED:  this.productStatus = ProductStatus.EXPIRED; break;
            default:       this.productStatus = ProductStatus.ACTIVE; break;
        }
    }

    /**
     * Check if stock is low (below threshold)
     */
    public boolean isLowStock() {
        return false;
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
        if (this.discountPercentage == null) this.discountPercentage = 0;
        if (this.images == null) this.images = new ArrayList<>();
        if (this.lowStockThreshold == null) this.lowStockThreshold = 10;
        updateProductStatus();
        this.finalPrice = calculateFinalPrice();
        this.imageUrl = resolveImageUrl(this.images);
    }

    @PreUpdate
    void onUpdate() {
        this.updatedAt = OffsetDateTime.now();
        if (this.discountPercentage == null) this.discountPercentage = 0;
        if (this.images == null) this.images = new ArrayList<>();
        if (this.lowStockThreshold == null) this.lowStockThreshold = 10;
        updateProductStatus();
        this.finalPrice = calculateFinalPrice();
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
        return images == null ? new ArrayList<>() : images;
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
}
