package produitservice.produitservice.entity;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

import produitservice.produitservice.mapper.ProductMapper;
import produitservice.produitservice.dto.ProductResponseDTO;

import java.math.BigDecimal;

/**
 * Bug Condition Exploration Test - Property 1: Null Price NullPointerException
 * 
 * **Validates: Requirements 1.1, 1.2, 1.3**
 * 
 * CRITICAL: This test MUST FAIL on unfixed code - failure confirms the bug exists
 * 
 * GOAL: Surface counterexamples that demonstrate the bug exists
 * 
 * EXPECTED OUTCOME: Test FAILS with NullPointerException (this is correct - it proves the bug exists)
 * 
 * NOTE: This test encodes the expected behavior - it will validate the fix when it passes after implementation
 * 
 * COUNTEREXAMPLES FOUND:
 * 1. Product with null price and discountPercentage > 0 throws NullPointerException in calculateFinalPrice()
 * 2. Product with null price and discountPercentage > 0 throws NullPointerException in toResponseDTO()
 * 3. Product with null price and discountPercentage <= 0 returns null (not BigDecimal.ZERO as expected)
 * 4. Product with null price and null discountPercentage returns null (not BigDecimal.ZERO as expected)
 * 
 * ROOT CAUSE CONFIRMED: 
 * - When discountPercentage > 0: NullPointerException at price.multiply() line
 * - When discountPercentage <= 0 or null: Returns null instead of safe default (BigDecimal.ZERO)
 */
class ProductNullPriceBugConditionTest {

    private final ProductMapper mapper = new ProductMapper();

    @Test
    @DisplayName("Bug Condition: calculateFinalPrice() returns null when price is null and discount is 0")
    void calculateFinalPrice_shouldReturnZero_whenPriceIsNullAndDiscountIsZero() {
        // Arrange: Create product with null price and no discount
        Product product = new Product();
        product.setName("Legacy Item");
        product.setPrice(null);  // Bug condition: null price
        product.setCategory("Test");
        product.setDiscountPercentage(0);
        
        // Act: Call calculateFinalPrice()
        BigDecimal result = product.calculateFinalPrice();
        
        // Assert: On unfixed code, returns null (bug)
        // After fix: Should return BigDecimal.ZERO
        assertEquals(BigDecimal.ZERO, result, 
            "Expected BigDecimal.ZERO when price is null, but got: " + result);
    }

    @Test
    @DisplayName("Expected Behavior: calculateFinalPrice() returns ZERO when price is null with discount")
    void calculateFinalPrice_shouldReturnZero_whenPriceIsNullWithDiscount() {
        // Arrange: Create product with null price and discount
        Product product = new Product();
        product.setName("Discounted Legacy Item");
        product.setPrice(null);  // Bug condition: null price
        product.setCategory("Test");
        product.setDiscountPercentage(20);  // Discount percentage present
        
        // Act: Call calculateFinalPrice()
        BigDecimal result = product.calculateFinalPrice();
        
        // Assert: After fix, should return BigDecimal.ZERO without throwing exception
        assertEquals(BigDecimal.ZERO, result, 
            "Expected BigDecimal.ZERO when price is null with discount, but got: " + result);
    }

    @Test
    @DisplayName("Expected Behavior: toResponseDTO() successfully maps product with null price")
    void toResponseDTO_shouldSuccessfullyMapProduct_whenProductHasNullPrice() {
        // Arrange: Create product with null price
        Product product = new Product();
        product.setName("Incomplete Product");
        product.setPrice(null);  // Bug condition: null price
        product.setCategory("Test");
        product.setDiscountPercentage(10);
        
        // Act: Map to DTO
        ProductResponseDTO dto = mapper.toResponseDTO(product);
        
        // Assert: After fix, should successfully map to DTO with finalPrice=0.00
        assertNotNull(dto, "DTO should not be null");
        assertEquals(BigDecimal.ZERO, dto.getFinalPrice(), 
            "Expected finalPrice to be BigDecimal.ZERO when price is null, but got: " + dto.getFinalPrice());
    }

    @Test
    @DisplayName("Bug Condition: toResponseDTO() returns DTO with null finalPrice when price is null and discount is 0")
    void toResponseDTO_shouldReturnDTOWithZeroFinalPrice_whenPriceIsNullAndDiscountIsZero() {
        // Arrange: Create product with null price and no discount
        Product product = new Product();
        product.setName("Test Product");
        product.setPrice(null);  // Bug condition: null price
        product.setCategory("Test");
        product.setDiscountPercentage(0);
        
        // Act: Map to DTO
        ProductResponseDTO dto = mapper.toResponseDTO(product);
        
        // Assert: On unfixed code, finalPrice is null (bug)
        // After fix: Should have finalPrice=BigDecimal.ZERO
        assertNotNull(dto, "DTO should not be null");
        assertEquals(BigDecimal.ZERO, dto.getFinalPrice(), 
            "Expected finalPrice to be BigDecimal.ZERO when price is null, but got: " + dto.getFinalPrice());
    }

    @Test
    @DisplayName("Bug Condition: toResponseDTO() returns DTO with null finalPrice when multiple fields are null")
    void toResponseDTO_shouldReturnDTOWithZeroFinalPrice_whenMultipleFieldsAreNull() {
        // Arrange: Create product with multiple null fields
        Product product = new Product();
        product.setName("Completely Incomplete Product");
        product.setPrice(null);  // Bug condition: null price
        product.setCategory("Test");
        product.setDiscountPercentage(null);  // Also null
        product.setImages(null);  // Also null
        
        // Act: Map to DTO
        ProductResponseDTO dto = mapper.toResponseDTO(product);
        
        // Assert: On unfixed code, finalPrice is null (bug)
        // After fix: Should have finalPrice=BigDecimal.ZERO and images=empty list
        assertNotNull(dto, "DTO should not be null");
        assertEquals(BigDecimal.ZERO, dto.getFinalPrice(), 
            "Expected finalPrice to be BigDecimal.ZERO when price is null, but got: " + dto.getFinalPrice());
        assertNotNull(dto.getImages(), "Images should not be null, expected empty list");
    }
}
