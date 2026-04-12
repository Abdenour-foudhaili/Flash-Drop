package produitservice.produitservice.mapper;

import java.time.OffsetDateTime;

import org.springframework.stereotype.Component;

import produitservice.produitservice.dto.ProductRequestDTO;
import produitservice.produitservice.dto.ProductResponseDTO;
import produitservice.produitservice.entity.Product;

/**
 * Product Mapper
 * Converts between Product entity and DTOs
 */
@Component
public class ProductMapper {

    /**
     * Convert ProductRequestDTO to Product entity
     */
    public Product toEntity(ProductRequestDTO dto) {
        if (dto == null) {
            return null;
        }

        Product product = new Product();
        product.setName(dto.getName());
        product.setDescription(dto.getDescription());
        product.setPrice(dto.getPrice());
        product.setStock(dto.getStock());
        product.setCategory(dto.getCategory());
        product.setDiscountPercentage(dto.getDiscountPercentage());
        product.setFlashStartDate(dto.getFlashStartDate());
        product.setFlashEndDate(dto.getFlashEndDate());
        product.setImages(dto.getImages());
        product.setLowStockThreshold(dto.getLowStockThreshold());

        return product;
    }

    /**
     * Convert Product entity to ProductResponseDTO
     * Flash sale status is computed dynamically (not persisted)
     */
    public ProductResponseDTO toResponseDTO(Product product) {
        if (product == null) {
            return null;
        }

        ProductResponseDTO dto = new ProductResponseDTO();
        dto.setId(product.getId());
        dto.setName(product.getName());
        dto.setDescription(product.getDescription());
        dto.setPrice(product.getPrice());
        dto.setStock(product.getStock());
        dto.setCategory(product.getCategory());
        dto.setDiscountPercentage(product.getDiscountPercentage());

        // Calculate final price dynamically
        dto.setFinalPrice(product.calculateFinalPrice());

        dto.setFlashStartDate(product.getFlashStartDate());
        dto.setFlashEndDate(product.getFlashEndDate());
        dto.setProductStatus(product.getProductStatus());

        // Compute flash sale status dynamically (not persisted)
        dto.setFlashSaleStatus(product.checkFlashSaleStatus());

        dto.setImages(product.getImages());
        dto.setImageUrl(product.getImageUrl());
        dto.setAvailability(product.getAvailability());
        dto.setLowStockAlert(product.isLowStock());

        // Flash sale is active only when status is ACTIVE
        dto.setFlashSaleActive(product.checkFlashSaleStatus() ==
                               produitservice.produitservice.entity.enums.FlashSaleStatus.ACTIVE);

        dto.setCreatedAt(product.getCreatedAt());
        dto.setUpdatedAt(product.getUpdatedAt());

        return dto;
    }

    /**
     * Update existing Product entity with DTO data
     */
    public void updateEntityFromDTO(ProductRequestDTO dto, Product product) {
        if (dto == null || product == null) {
            return;
        }

        product.setName(dto.getName());
        product.setDescription(dto.getDescription());
        product.setPrice(dto.getPrice());
        product.setStock(dto.getStock());
        product.setCategory(dto.getCategory());
        product.setDiscountPercentage(dto.getDiscountPercentage());
        product.setFlashStartDate(dto.getFlashStartDate());
        product.setFlashEndDate(dto.getFlashEndDate());
        product.setImages(dto.getImages());
        product.setLowStockThreshold(dto.getLowStockThreshold());
    }
}
