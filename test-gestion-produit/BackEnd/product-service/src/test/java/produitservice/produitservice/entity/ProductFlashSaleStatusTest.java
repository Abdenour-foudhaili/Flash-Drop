package produitservice.produitservice.entity;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

import produitservice.produitservice.entity.enums.FlashSaleStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

/**
 * Unit tests for Product Flash Sale Status logic
 * Validates the date/time comparison logic and timezone handling
 */
class ProductFlashSaleStatusTest {

    private Product createProductWithFlashSale(OffsetDateTime startDate, OffsetDateTime endDate, int stock) {
        Product product = new Product();
        product.setName("Test Product");
        product.setPrice(new BigDecimal("100.00"));
        product.setStock(stock);
        product.setCategory("Test");
        product.setDiscountPercentage(10);
        product.setFlashStartDate(startDate);
        product.setFlashEndDate(endDate);
        product.setLowStockThreshold(10);
        return product;
    }

    @Test
    @DisplayName("Should return ACTIVE when current date is between start and end dates (UTC)")
    void shouldReturnActiveWhenDateIsBetweenStartAndEnd_Utc() {
        // Given: Current date is April 12, 2026
        // Start: April 11, 2026 02:00 UTC
        // End: April 14, 2026 02:00 UTC
        OffsetDateTime startDate = OffsetDateTime.of(2026, 4, 11, 2, 0, 0, 0, ZoneOffset.UTC);
        OffsetDateTime endDate = OffsetDateTime.of(2026, 4, 14, 2, 0, 0, 0, ZoneOffset.UTC);

        Product product = createProductWithFlashSale(startDate, endDate, 1);

        // When: Simulating April 12, 2026 10:00 UTC (within the range)
        Instant simulatedNow = Instant.parse("2026-04-12T10:00:00Z");
        FlashSaleStatus status = product.checkFlashSaleStatus(simulatedNow);

        // Then
        assertEquals(FlashSaleStatus.ACTIVE, status,
            "Status should be ACTIVE when date is between start and end");
    }

    @Test
    @DisplayName("Should return ACTIVE with different timezone offsets")
    void shouldReturnActiveWithDifferentTimezoneOffsets() {
        // Given: Dates in UTC+2 (Paris time)
        OffsetDateTime startDate = OffsetDateTime.of(2026, 4, 11, 2, 0, 0, 0, ZoneOffset.ofHours(2));
        OffsetDateTime endDate = OffsetDateTime.of(2026, 4, 14, 2, 0, 0, 0, ZoneOffset.ofHours(2));

        Product product = createProductWithFlashSale(startDate, endDate, 1);

        // When: Checking at the same instant in UTC
        // April 12, 2026 10:00 UTC = April 12, 2026 12:00 UTC+2
        Instant simulatedNow = Instant.parse("2026-04-12T10:00:00Z");
        FlashSaleStatus status = product.checkFlashSaleStatus(simulatedNow);

        // Then
        assertEquals(FlashSaleStatus.ACTIVE, status,
            "Status should be ACTIVE regardless of original timezone offset");
    }

    @Test
    @DisplayName("Should return NOT_STARTED when current date is before start date")
    void shouldReturnNotStartedWhenDateIsBeforeStart() {
        // Given
        OffsetDateTime startDate = OffsetDateTime.of(2026, 4, 15, 2, 0, 0, 0, ZoneOffset.UTC);
        OffsetDateTime endDate = OffsetDateTime.of(2026, 4, 20, 2, 0, 0, 0, ZoneOffset.UTC);

        Product product = createProductWithFlashSale(startDate, endDate, 1);

        // When: April 12, 2026 (before start date of April 15)
        Instant simulatedNow = Instant.parse("2026-04-12T10:00:00Z");
        FlashSaleStatus status = product.checkFlashSaleStatus(simulatedNow);

        // Then
        assertEquals(FlashSaleStatus.NOT_STARTED, status);
    }

    @Test
    @DisplayName("Should return EXPIRED when current date is after end date")
    void shouldReturnExpiredWhenDateIsAfterEnd() {
        // Given
        OffsetDateTime startDate = OffsetDateTime.of(2026, 4, 1, 2, 0, 0, 0, ZoneOffset.UTC);
        OffsetDateTime endDate = OffsetDateTime.of(2026, 4, 10, 2, 0, 0, 0, ZoneOffset.UTC);

        Product product = createProductWithFlashSale(startDate, endDate, 1);

        // When: April 12, 2026 (after end date of April 10)
        Instant simulatedNow = Instant.parse("2026-04-12T10:00:00Z");
        FlashSaleStatus status = product.checkFlashSaleStatus(simulatedNow);

        // Then
        assertEquals(FlashSaleStatus.EXPIRED, status);
    }

    @Test
    @DisplayName("Should return OUT_OF_STOCK when stock is zero (overrides all)")
    void shouldReturnOutOfStockWhenStockIsZero() {
        // Given: Active flash sale period
        OffsetDateTime startDate = OffsetDateTime.of(2026, 4, 1, 2, 0, 0, 0, ZoneOffset.UTC);
        OffsetDateTime endDate = OffsetDateTime.of(2026, 4, 30, 2, 0, 0, 0, ZoneOffset.UTC);

        Product product = createProductWithFlashSale(startDate, endDate, 0); // Stock = 0

        // When
        Instant simulatedNow = Instant.parse("2026-04-12T10:00:00Z");
        FlashSaleStatus status = product.checkFlashSaleStatus(simulatedNow);

        // Then: OUT_OF_STOCK overrides ACTIVE
        assertEquals(FlashSaleStatus.OUT_OF_STOCK, status,
            "OUT_OF_STOCK should override ACTIVE when stock is zero");
    }

    @Test
    @DisplayName("Should return NOT_STARTED when dates are null")
    void shouldReturnNotStartedWhenDatesAreNull() {
        // Given
        Product product = new Product();
        product.setStock(10);
        product.setFlashStartDate(null);
        product.setFlashEndDate(null);

        // When
        FlashSaleStatus status = product.checkFlashSaleStatus();

        // Then
        assertEquals(FlashSaleStatus.NOT_STARTED, status);
    }

    @Test
    @DisplayName("Should handle edge case: exactly at start date")
    void shouldReturnActiveExactlyAtStartDate() {
        // Given
        OffsetDateTime startDate = OffsetDateTime.of(2026, 4, 12, 10, 0, 0, 0, ZoneOffset.UTC);
        OffsetDateTime endDate = OffsetDateTime.of(2026, 4, 20, 2, 0, 0, 0, ZoneOffset.UTC);

        Product product = createProductWithFlashSale(startDate, endDate, 1);

        // When: Exactly at start date
        Instant simulatedNow = Instant.parse("2026-04-12T10:00:00Z");
        FlashSaleStatus status = product.checkFlashSaleStatus(simulatedNow);

        // Then: Should be ACTIVE (now is not before start, and not after end)
        assertEquals(FlashSaleStatus.ACTIVE, status,
            "Status should be ACTIVE when exactly at start date (inclusive)");
    }

    @Test
    @DisplayName("Should handle edge case: exactly at end date")
    void shouldReturnActiveExactlyAtEndDate() {
        // Given
        OffsetDateTime startDate = OffsetDateTime.of(2026, 4, 1, 2, 0, 0, 0, ZoneOffset.UTC);
        OffsetDateTime endDate = OffsetDateTime.of(2026, 4, 12, 10, 0, 0, 0, ZoneOffset.UTC);

        Product product = createProductWithFlashSale(startDate, endDate, 1);

        // When: Exactly at end date
        Instant simulatedNow = Instant.parse("2026-04-12T10:00:00Z");
        FlashSaleStatus status = product.checkFlashSaleStatus(simulatedNow);

        // Then: Should be ACTIVE (now is not after end)
        assertEquals(FlashSaleStatus.ACTIVE, status,
            "Status should be ACTIVE when exactly at end date (inclusive)");
    }

    @Test
    @DisplayName("Should handle user's reported bug scenario")
    void shouldHandleReportedBugScenario() {
        // Reproducing the exact scenario from the bug report:
        // flashStartDate: Apr 11, 2026, 02:00:00 AM
        // flashEndDate: Apr 14, 2026, 02:00:00 AM
        // currentDate: Apr 12, 2026
        // stock: 1
        // Expected: ACTIVE

        OffsetDateTime startDate = OffsetDateTime.of(2026, 4, 11, 2, 0, 0, 0, ZoneOffset.UTC);
        OffsetDateTime endDate = OffsetDateTime.of(2026, 4, 14, 2, 0, 0, 0, ZoneOffset.UTC);

        Product product = createProductWithFlashSale(startDate, endDate, 1);

        // When: April 12, 2026 12:00 PM (noon)
        Instant simulatedNow = Instant.parse("2026-04-12T12:00:00Z");
        FlashSaleStatus status = product.checkFlashSaleStatus(simulatedNow);

        // Then: Should be ACTIVE, NOT NOT_STARTED
        assertEquals(FlashSaleStatus.ACTIVE, status,
            "Bug fix verification: Product with dates Apr 11-14, checked on Apr 12, should be ACTIVE");
    }
}
