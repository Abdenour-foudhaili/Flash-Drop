package produitservice.produitservice.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

import produitservice.produitservice.entity.enums.EventType;
import produitservice.produitservice.entity.enums.ProductStatus;

/**
 * Flash Sale Event DTO
 * Used for publishing events to RabbitMQ
 */
public class FlashSaleEventDTO {

    private Long productId;
    private String productName;
    private EventType eventType;
    private ProductStatus productStatus;
    private BigDecimal originalPrice;
    private BigDecimal finalPrice;
    private Integer discountPercentage;
    private Integer stock;
    private OffsetDateTime flashStartDate;
    private OffsetDateTime flashEndDate;
    private OffsetDateTime eventTimestamp;
    private String message;

    // Default constructor
    public FlashSaleEventDTO() {
        this.eventTimestamp = OffsetDateTime.now();
    }

    // Builder pattern constructor
    private FlashSaleEventDTO(Builder builder) {
        this.productId = builder.productId;
        this.productName = builder.productName;
        this.eventType = builder.eventType;
        this.productStatus = builder.productStatus;
        this.originalPrice = builder.originalPrice;
        this.finalPrice = builder.finalPrice;
        this.discountPercentage = builder.discountPercentage;
        this.stock = builder.stock;
        this.flashStartDate = builder.flashStartDate;
        this.flashEndDate = builder.flashEndDate;
        this.eventTimestamp = OffsetDateTime.now();
        this.message = builder.message;
    }

    // Builder class
    public static class Builder {
        private Long productId;
        private String productName;
        private EventType eventType;
        private ProductStatus productStatus;
        private BigDecimal originalPrice;
        private BigDecimal finalPrice;
        private Integer discountPercentage;
        private Integer stock;
        private OffsetDateTime flashStartDate;
        private OffsetDateTime flashEndDate;
        private String message;

        public Builder productId(Long productId) {
            this.productId = productId;
            return this;
        }

        public Builder productName(String productName) {
            this.productName = productName;
            return this;
        }

        public Builder eventType(EventType eventType) {
            this.eventType = eventType;
            return this;
        }

        public Builder productStatus(ProductStatus productStatus) {
            this.productStatus = productStatus;
            return this;
        }

        public Builder originalPrice(BigDecimal originalPrice) {
            this.originalPrice = originalPrice;
            return this;
        }

        public Builder finalPrice(BigDecimal finalPrice) {
            this.finalPrice = finalPrice;
            return this;
        }

        public Builder discountPercentage(Integer discountPercentage) {
            this.discountPercentage = discountPercentage;
            return this;
        }

        public Builder stock(Integer stock) {
            this.stock = stock;
            return this;
        }

        public Builder flashStartDate(OffsetDateTime flashStartDate) {
            this.flashStartDate = flashStartDate;
            return this;
        }

        public Builder flashEndDate(OffsetDateTime flashEndDate) {
            this.flashEndDate = flashEndDate;
            return this;
        }

        public Builder message(String message) {
            this.message = message;
            return this;
        }

        public FlashSaleEventDTO build() {
            return new FlashSaleEventDTO(this);
        }
    }

    // Getters and Setters

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public EventType getEventType() {
        return eventType;
    }

    public void setEventType(EventType eventType) {
        this.eventType = eventType;
    }

    public ProductStatus getProductStatus() {
        return productStatus;
    }

    public void setProductStatus(ProductStatus productStatus) {
        this.productStatus = productStatus;
    }

    public BigDecimal getOriginalPrice() {
        return originalPrice;
    }

    public void setOriginalPrice(BigDecimal originalPrice) {
        this.originalPrice = originalPrice;
    }

    public BigDecimal getFinalPrice() {
        return finalPrice;
    }

    public void setFinalPrice(BigDecimal finalPrice) {
        this.finalPrice = finalPrice;
    }

    public Integer getDiscountPercentage() {
        return discountPercentage;
    }

    public void setDiscountPercentage(Integer discountPercentage) {
        this.discountPercentage = discountPercentage;
    }

    public Integer getStock() {
        return stock;
    }

    public void setStock(Integer stock) {
        this.stock = stock;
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

    public OffsetDateTime getEventTimestamp() {
        return eventTimestamp;
    }

    public void setEventTimestamp(OffsetDateTime eventTimestamp) {
        this.eventTimestamp = eventTimestamp;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
