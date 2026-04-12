package produitservice.produitservice.entity;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

import produitservice.produitservice.entity.enums.FlashSaleStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

class ProductFlashSaleStatusTest {

    private Product createProductWithFlashSale(OffsetDateTime startDate, OffsetDateTime endDate) {
        Product product = new Product();
        product.setName("Test Product");
        product.setPrice(new BigDecimal("100.00"));
        product.setCategory("Test");
        product.setDiscountPercentage(10);
        product.setFlashStartDate(startDate);
        product.setFlashEndDate(endDate);
        return product;
    }

    @Test
    @DisplayName("Should return ACTIVE when current date is between start and end dates")
    void shouldReturnActiveWhenDateIsBetweenStartAndEnd() {
        OffsetDateTime startDate = OffsetDateTime.of(2026, 4, 11, 2, 0, 0, 0, ZoneOffset.UTC);
        OffsetDateTime endDate = OffsetDateTime.of(2026, 4, 14, 2, 0, 0, 0, ZoneOffset.UTC);
        Product product = createProductWithFlashSale(startDate, endDate);
        Instant simulatedNow = Instant.parse("2026-04-12T10:00:00Z");
        assertEquals(FlashSaleStatus.ACTIVE, product.checkFlashSaleStatus(simulatedNow));
    }

    @Test
    @DisplayName("Should return ACTIVE with different timezone offsets")
    void shouldReturnActiveWithDifferentTimezoneOffsets() {
        OffsetDateTime startDate = OffsetDateTime.of(2026, 4, 11, 2, 0, 0, 0, ZoneOffset.ofHours(2));
        OffsetDateTime endDate = OffsetDateTime.of(2026, 4, 14, 2, 0, 0, 0, ZoneOffset.ofHours(2));
        Product product = createProductWithFlashSale(startDate, endDate);
        Instant simulatedNow = Instant.parse("2026-04-12T10:00:00Z");
        assertEquals(FlashSaleStatus.ACTIVE, product.checkFlashSaleStatus(simulatedNow));
    }

    @Test
    @DisplayName("Should return NOT_STARTED when current date is before start date")
    void shouldReturnNotStartedWhenDateIsBeforeStart() {
        OffsetDateTime startDate = OffsetDateTime.of(2026, 4, 15, 2, 0, 0, 0, ZoneOffset.UTC);
        OffsetDateTime endDate = OffsetDateTime.of(2026, 4, 20, 2, 0, 0, 0, ZoneOffset.UTC);
        Product product = createProductWithFlashSale(startDate, endDate);
        Instant simulatedNow = Instant.parse("2026-04-12T10:00:00Z");
        assertEquals(FlashSaleStatus.NOT_STARTED, product.checkFlashSaleStatus(simulatedNow));
    }

    @Test
    @DisplayName("Should return EXPIRED when current date is after end date")
    void shouldReturnExpiredWhenDateIsAfterEnd() {
        OffsetDateTime startDate = OffsetDateTime.of(2026, 4, 1, 2, 0, 0, 0, ZoneOffset.UTC);
        OffsetDateTime endDate = OffsetDateTime.of(2026, 4, 10, 2, 0, 0, 0, ZoneOffset.UTC);
        Product product = createProductWithFlashSale(startDate, endDate);
        Instant simulatedNow = Instant.parse("2026-04-12T10:00:00Z");
        assertEquals(FlashSaleStatus.EXPIRED, product.checkFlashSaleStatus(simulatedNow));
    }

    @Test
    @DisplayName("Should return NOT_STARTED when dates are null")
    void shouldReturnNotStartedWhenDatesAreNull() {
        Product product = new Product();
        product.setFlashStartDate(null);
        product.setFlashEndDate(null);
        assertEquals(FlashSaleStatus.NOT_STARTED, product.checkFlashSaleStatus());
    }

    @Test
    @DisplayName("Should return ACTIVE exactly at start date")
    void shouldReturnActiveExactlyAtStartDate() {
        OffsetDateTime startDate = OffsetDateTime.of(2026, 4, 12, 10, 0, 0, 0, ZoneOffset.UTC);
        OffsetDateTime endDate = OffsetDateTime.of(2026, 4, 20, 2, 0, 0, 0, ZoneOffset.UTC);
        Product product = createProductWithFlashSale(startDate, endDate);
        Instant simulatedNow = Instant.parse("2026-04-12T10:00:00Z");
        assertEquals(FlashSaleStatus.ACTIVE, product.checkFlashSaleStatus(simulatedNow));
    }
}
