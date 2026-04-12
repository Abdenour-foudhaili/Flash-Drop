package produitservice.produitservice.repository;

import java.time.OffsetDateTime;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import produitservice.produitservice.entity.Product;
import produitservice.produitservice.entity.enums.FlashSaleStatus;
import produitservice.produitservice.entity.enums.ProductStatus;

/**
 * Product Repository
 * Provides database access for Product entities with custom query methods
 */
@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    /**
     * Find products by status
     */
    List<Product> findByProductStatus(ProductStatus status);

    /**
     * Find products by status with pagination
     */
    Page<Product> findByProductStatus(ProductStatus status, Pageable pageable);

    /**
     * Find products by flash sale status
     */
    List<Product> findByFlashSaleStatus(FlashSaleStatus flashSaleStatus);

    /**
     * Find active flash sales (current date between start and end)
     */
    @Query("SELECT p FROM Product p WHERE p.flashStartDate <= :now AND p.flashEndDate >= :now AND p.productStatus = 'FLASH_SALE'")
    List<Product> findActiveFlashSales(@Param("now") OffsetDateTime now);

    /**
     * Find products by category
     */
    List<Product> findByCategoryIgnoreCase(String category);

    /**
     * Find products with low stock
     */
    @Query("SELECT p FROM Product p WHERE p.stock > 0 AND p.stock <= p.lowStockThreshold")
    List<Product> findLowStockProducts();

    /**
     * Find out of stock products
     */
    List<Product> findByStockLessThanEqual(Integer stock);

    /**
     * Find products by name containing search term (case insensitive)
     */
    List<Product> findByNameContainingIgnoreCase(String name);

    /**
     * Count products by status
     */
    long countByProductStatus(ProductStatus status);

    /**
     * Find expired flash sales
     */
    @Query("SELECT p FROM Product p WHERE p.flashEndDate < :now AND p.flashSaleStatus = 'ENDED'")
    List<Product> findExpiredFlashSales(@Param("now") OffsetDateTime now);

    /**
     * Find scheduled flash sales that should start now
     */
    @Query("SELECT p FROM Product p WHERE p.flashStartDate <= :now AND p.flashSaleStatus = 'SCHEDULED'")
    List<Product> findScheduledFlashSalesToStart(@Param("now") OffsetDateTime now);
}
