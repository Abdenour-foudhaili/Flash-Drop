package produitservice.produitservice.entity;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Preservation Property Test - Property 2: Valid Price Calculation and Mapping
 * 
 * **Validates: Requirements 3.1, 3.2, 3.3, 3.4**
 * 
 * GOAL: Verify that products with valid non-null prices continue to calculate
 * final prices correctly after the null-safety fix was implemented.
 * 
 * EXPECTED OUTCOME: All tests PASS (confirms no regressions in price calculation)
 */
class ProductPriceCalculationPreservationTest {

    @Test
    @DisplayName("Preservation: calculateFinalPrice() with valid price and no discount")
    void calculateFinalPrice_shouldReturnOriginalPrice_whenDiscountIsZero() {
        // Arrange: Product with valid price and no discount
        Product product = new Product();
        product.setName("Regular Product");
        product.setPrice(new BigDecimal("100.00"));
        product.setCategory("Test");
        product.setDiscountPercentage(0);
        
        // Act
        BigDecimal result = product.calculateFinalPrice();
        
        // Assert: Should return original price
        assertEquals(new BigDecimal("100.00"), result);
    }

    @Test
    @DisplayName("Preservation: calculateFinalPrice() with valid price and 10% discount")
    void calculateFinalPrice_shouldApplyDiscount_whenDiscountIs10Percent() {
        // Arrange: Product with valid price and 10% discount
        Product product = new Product();
        product.setName("Discounted Product");
        product.setPrice(new BigDecimal("100.00"));
        product.setCategory("Test");
        product.setDiscountPercentage(10);
        
        // Act
        BigDecimal result = product.calculateFinalPrice();
        
        // Assert: Should return 90.00 (100 - 10%)
        BigDecimal expected = new BigDecimal("100.00")
            .multiply(BigDecimal.valueOf(10))
            .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        expected = new BigDecimal("100.00").subtract(expected).setScale(2, RoundingMode.HALF_UP);
        assertEquals(expected, result);
        assertEquals(new BigDecimal("90.00"), result);
    }

    @Test
    @DisplayName("Preservation: calculateFinalPrice() with valid price and 25% discount")
    void calculateFinalPrice_shouldApplyDiscount_whenDiscountIs25Percent() {
        // Arrange: Product with valid price and 25% discount
        Product product = new Product();
        product.setName("Flash Sale Product");
        product.setPrice(new BigDecimal("200.00"));
        product.setCategory("Test");
        product.setDiscountPercentage(25);
        
        // Act
        BigDecimal result = product.calculateFinalPrice();
        
        // Assert: Should return 150.00 (200 - 25%)
        assertEquals(new BigDecimal("150.00"), result);
    }

    @Test
    @DisplayName("Preservation: calculateFinalPrice() with valid price and 50% discount")
    void calculateFinalPrice_shouldApplyDiscount_whenDiscountIs50Percent() {
        // Arrange: Product with valid price and 50% discount
        Product product = new Product();
        product.setName("Half Price Product");
        product.setPrice(new BigDecimal("80.00"));
        product.setCategory("Test");
        product.setDiscountPercentage(50);
        
        // Act
        BigDecimal result = product.calculateFinalPrice();
        
        // Assert: Should return 40.00 (80 - 50%)
        assertEquals(new BigDecimal("40.00"), result);
    }

    @Test
    @DisplayName("Preservation: calculateFinalPrice() with decimal price and discount")
    void calculateFinalPrice_shouldHandleDecimalPrices_correctly() {
        // Arrange: Product with decimal price
        Product product = new Product();
        product.setName("Decimal Price Product");
        product.setPrice(new BigDecimal("99.99"));
        product.setCategory("Test");
        product.setDiscountPercentage(15);
        
        // Act
        BigDecimal result = product.calculateFinalPrice();
        
        // Assert: Should calculate correctly with proper rounding
        BigDecimal discountAmount = new BigDecimal("99.99")
            .multiply(BigDecimal.valueOf(15))
            .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        BigDecimal expected = new BigDecimal("99.99")
            .subtract(discountAmount)
            .setScale(2, RoundingMode.HALF_UP);
        assertEquals(expected, result);
    }

    @Test
    @DisplayName("Preservation: calculateFinalPrice() with null discount percentage defaults to 0")
    void calculateFinalPrice_shouldReturnOriginalPrice_whenDiscountIsNull() {
        // Arrange: Product with valid price but null discount
        Product product = new Product();
        product.setName("No Discount Product");
        product.setPrice(new BigDecimal("50.00"));
        product.setCategory("Test");
        product.setDiscountPercentage(null);
        
        // Act
        BigDecimal result = product.calculateFinalPrice();
        
        // Assert: Should return original price (null discount treated as 0)
        assertEquals(new BigDecimal("50.00"), result);
    }

    @Test
    @DisplayName("Preservation: getImages() returns empty list when images is null")
    void getImages_shouldReturnEmptyList_whenImagesIsNull() {
        // Arrange: Product with null images
        Product product = new Product();
        product.setImages(null);
        
        // Act
        var result = product.getImages();
        
        // Assert: Should return empty list, not null
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }
}
