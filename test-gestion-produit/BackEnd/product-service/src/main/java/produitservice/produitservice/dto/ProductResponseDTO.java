package produitservice.produitservice.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

import produitservice.produitservice.entity.enums.FlashSaleStatus;
import produitservice.produitservice.entity.enums.ProductStatus;

public class ProductResponseDTO {

    private Long id;
    private String name;
    private String description;
    private BigDecimal price;
    private String category;
    private Integer discountPercentage;
    private BigDecimal finalPrice;
    private OffsetDateTime flashStartDate;
    private OffsetDateTime flashEndDate;
    private ProductStatus productStatus;
    private FlashSaleStatus flashSaleStatus;
    private List<String> images;
    private String imageUrl;
    private boolean flashSaleActive;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;

    public ProductResponseDTO() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public Integer getDiscountPercentage() { return discountPercentage; }
    public void setDiscountPercentage(Integer discountPercentage) { this.discountPercentage = discountPercentage; }

    public BigDecimal getFinalPrice() { return finalPrice; }
    public void setFinalPrice(BigDecimal finalPrice) { this.finalPrice = finalPrice; }

    public OffsetDateTime getFlashStartDate() { return flashStartDate; }
    public void setFlashStartDate(OffsetDateTime flashStartDate) { this.flashStartDate = flashStartDate; }

    public OffsetDateTime getFlashEndDate() { return flashEndDate; }
    public void setFlashEndDate(OffsetDateTime flashEndDate) { this.flashEndDate = flashEndDate; }

    public ProductStatus getProductStatus() { return productStatus; }
    public void setProductStatus(ProductStatus productStatus) { this.productStatus = productStatus; }

    public FlashSaleStatus getFlashSaleStatus() { return flashSaleStatus; }
    public void setFlashSaleStatus(FlashSaleStatus flashSaleStatus) { this.flashSaleStatus = flashSaleStatus; }

    public List<String> getImages() { return images; }
    public void setImages(List<String> images) { this.images = images; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public boolean isFlashSaleActive() { return flashSaleActive; }
    public void setFlashSaleActive(boolean flashSaleActive) { this.flashSaleActive = flashSaleActive; }

    public OffsetDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(OffsetDateTime createdAt) { this.createdAt = createdAt; }

    public OffsetDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(OffsetDateTime updatedAt) { this.updatedAt = updatedAt; }
}
