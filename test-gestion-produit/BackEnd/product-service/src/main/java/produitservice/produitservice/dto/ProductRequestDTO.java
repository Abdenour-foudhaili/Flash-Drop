package produitservice.produitservice.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Product Request DTO
 * Used for creating and updating products
 */
public class ProductRequestDTO {

    @NotBlank(message = "Product name is required")
    @Size(max = 120, message = "Name must contain at most 120 characters")
    private String name;

    @NotBlank(message = "Product description is required")
    @Size(max = 1500, message = "Description must contain at most 1500 characters")
    private String description;

    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.0", inclusive = true, message = "Price must be greater than or equal to 0")
    private BigDecimal price;

    @NotNull(message = "Stock quantity is required")
    @Min(value = 0, message = "Stock must be greater than or equal to 0")
    private Integer stock;

    @NotBlank(message = "Category is required")
    @Size(max = 120, message = "Category must contain at most 120 characters")
    private String category;

    @NotNull(message = "Discount percentage is required")
    @Min(value = 0, message = "Discount percentage must be greater than or equal to 0")
    @Max(value = 100, message = "Discount percentage must be less than or equal to 100")
    private Integer discountPercentage;

    private OffsetDateTime flashStartDate;

    private OffsetDateTime flashEndDate;

    @NotEmpty(message = "At least one product image is required")
    @Size(max = 8, message = "At most 8 images are allowed")
    private List<@NotBlank(message = "Image URL cannot be empty") String> images;

    @Min(value = 1, message = "Low stock threshold must be greater than 0")
    private Integer lowStockThreshold = 10;

    // Default constructor
    public ProductRequestDTO() {
    }

    // All-args constructor
    public ProductRequestDTO(String name, String description, BigDecimal price, Integer stock,
                             String category, Integer discountPercentage, OffsetDateTime flashStartDate,
                             OffsetDateTime flashEndDate, List<String> images, Integer lowStockThreshold) {
        this.name = name;
        this.description = description;
        this.price = price;
        this.stock = stock;
        this.category = category;
        this.discountPercentage = discountPercentage;
        this.flashStartDate = flashStartDate;
        this.flashEndDate = flashEndDate;
        this.images = images;
        this.lowStockThreshold = lowStockThreshold;
    }

    // Getters and Setters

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

    public List<String> getImages() {
        return images;
    }

    public void setImages(List<String> images) {
        this.images = images;
    }

    public Integer getLowStockThreshold() {
        return lowStockThreshold;
    }

    public void setLowStockThreshold(Integer lowStockThreshold) {
        this.lowStockThreshold = lowStockThreshold;
    }
}
