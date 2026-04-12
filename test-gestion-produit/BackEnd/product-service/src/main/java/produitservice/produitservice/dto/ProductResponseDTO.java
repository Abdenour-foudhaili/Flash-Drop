package produitservice.produitservice.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

import produitservice.produitservice.entity.enums.FlashSaleStatus;
import produitservice.produitservice.entity.enums.ProductStatus;

/**
 * Product Response DTO
 * Used for returning product data to clients
 */
public class ProductResponseDTO {

    private Long id;
    private String name;
    private String description;
    private BigDecimal price;
    private Integer stock;
    private String category;
    private Integer discountPercentage;
    private BigDecimal finalPrice;
    private OffsetDateTime flashStartDate;
    private OffsetDateTime flashEndDate;
    private ProductStatus productStatus;
    private FlashSaleStatus flashSaleStatus;
    private List<String> images;
    private String imageUrl;
    private String availability;
    private boolean lowStockAlert;
    private boolean flashSaleActive;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;

    // Default constructor
    public ProductResponseDTO() {
    }

    // All-args constructor
    public ProductResponseDTO(Long id, String name, String description, BigDecimal price, Integer stock,
                              String category, Integer discountPercentage, BigDecimal finalPrice,
                              OffsetDateTime flashStartDate, OffsetDateTime flashEndDate,
                              ProductStatus productStatus, FlashSaleStatus flashSaleStatus,
                              List<String> images, String imageUrl, String availability,
                              boolean lowStockAlert, boolean flashSaleActive,
                              OffsetDateTime createdAt, OffsetDateTime updatedAt) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.price = price;
        this.stock = stock;
        this.category = category;
        this.discountPercentage = discountPercentage;
        this.finalPrice = finalPrice;
        this.flashStartDate = flashStartDate;
        this.flashEndDate = flashEndDate;
        this.productStatus = productStatus;
        this.flashSaleStatus = flashSaleStatus;
        this.images = images;
        this.imageUrl = imageUrl;
        this.availability = availability;
        this.lowStockAlert = lowStockAlert;
        this.flashSaleActive = flashSaleActive;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    // Getters and Setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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
        this.stock = stock;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public Integer getDiscountPercentage() {
        return discountPercentage;
    }

    public void setDiscountPercentage(Integer discountPercentage) {
        this.discountPercentage = discountPercentage;
    }

    public BigDecimal getFinalPrice() {
        return finalPrice;
    }

    public void setFinalPrice(BigDecimal finalPrice) {
        this.finalPrice = finalPrice;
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

    public List<String> getImages() {
        return images;
    }

    public void setImages(List<String> images) {
        this.images = images;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getAvailability() {
        return availability;
    }

    public void setAvailability(String availability) {
        this.availability = availability;
    }

    public boolean isLowStockAlert() {
        return lowStockAlert;
    }

    public void setLowStockAlert(boolean lowStockAlert) {
        this.lowStockAlert = lowStockAlert;
    }

    public boolean isFlashSaleActive() {
        return flashSaleActive;
    }

    public void setFlashSaleActive(boolean flashSaleActive) {
        this.flashSaleActive = flashSaleActive;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(OffsetDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public OffsetDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(OffsetDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
