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

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    List<Product> findByProductStatus(ProductStatus status);
    
    List<Product> findByProductStatusNot(ProductStatus status);

    Page<Product> findByProductStatus(ProductStatus status, Pageable pageable);
    
    Page<Product> findByProductStatusNot(ProductStatus status, Pageable pageable);

    List<Product> findByFlashSaleStatus(FlashSaleStatus flashSaleStatus);

    @Query("SELECT p FROM Product p WHERE p.flashStartDate <= :now AND p.flashEndDate >= :now AND p.productStatus = 'FLASH_SALE'")
    List<Product> findActiveFlashSales(@Param("now") OffsetDateTime now);

    List<Product> findByCategoryIgnoreCase(String category);
    
    List<Product> findByCategoryIgnoreCaseAndProductStatusNot(String category, ProductStatus status);

    List<Product> findByNameContainingIgnoreCase(String name);
    
    List<Product> findByNameContainingIgnoreCaseAndProductStatusNot(String name, ProductStatus status);

    long countByProductStatus(ProductStatus status);
}
