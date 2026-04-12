package produitservice.produitservice.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * Stock Update DTO
 * Used for updating product stock quantity
 */
public class StockUpdateDTO {

    @NotNull(message = "Stock quantity is required")
    @Min(value = 0, message = "Stock must be greater than or equal to 0")
    private Integer stock;

    // Default constructor
    public StockUpdateDTO() {
    }

    public StockUpdateDTO(Integer stock) {
        this.stock = stock;
    }

    public Integer getStock() {
        return stock;
    }

    public void setStock(Integer stock) {
        this.stock = stock;
    }
}
