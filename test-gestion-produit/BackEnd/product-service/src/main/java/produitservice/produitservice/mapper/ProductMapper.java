package produitservice.produitservice.mapper;

import org.springframework.stereotype.Component;

import produitservice.produitservice.dto.ProductRequestDTO;
import produitservice.produitservice.dto.ProductResponseDTO;
import produitservice.produitservice.entity.Product;
import produitservice.produitservice.entity.enums.FlashSaleStatus;

@Component
public class ProductMapper {

    public Product toEntity(ProductRequestDTO dto) {
        if (dto == null) return null;
        Product product = new Product();
        product.setName(dto.getName());
        product.setDescription(dto.getDescription());
        product.setPrice(dto.getPrice());
        product.setCategory(dto.getCategory());
        product.setDiscountPercentage(dto.getDiscountPercentage());
        product.setFlashStartDate(dto.getFlashStartDate());
        product.setFlashEndDate(dto.getFlashEndDate());
        product.setImages(dto.getImages());
        product.setLowStockThreshold(dto.getLowStockThreshold());
        return product;
    }

    public ProductResponseDTO toResponseDTO(Product product) {
        if (product == null) return null;
        ProductResponseDTO dto = new ProductResponseDTO();
        dto.setId(product.getId());
        dto.setName(product.getName());
        dto.setDescription(product.getDescription());
        dto.setPrice(product.getPrice());
        dto.setCategory(product.getCategory());
        dto.setDiscountPercentage(product.getDiscountPercentage());
        dto.setFinalPrice(product.calculateFinalPrice());
        dto.setFlashStartDate(product.getFlashStartDate());
        dto.setFlashEndDate(product.getFlashEndDate());
        dto.setProductStatus(product.getProductStatus());
        dto.setFlashSaleStatus(product.checkFlashSaleStatus());
        dto.setImages(product.getImages());
        dto.setImageUrl(product.getImageUrl());
        dto.setFlashSaleActive(product.checkFlashSaleStatus() == FlashSaleStatus.ACTIVE);
        dto.setCreatedAt(product.getCreatedAt());
        dto.setUpdatedAt(product.getUpdatedAt());
        return dto;
    }

    public void updateEntityFromDTO(ProductRequestDTO dto, Product product) {
        if (dto == null || product == null) return;
        product.setName(dto.getName());
        product.setDescription(dto.getDescription());
        product.setPrice(dto.getPrice());
        product.setCategory(dto.getCategory());
        product.setDiscountPercentage(dto.getDiscountPercentage());
        product.setFlashStartDate(dto.getFlashStartDate());
        product.setFlashEndDate(dto.getFlashEndDate());
        product.setImages(dto.getImages());
        product.setLowStockThreshold(dto.getLowStockThreshold());
    }
}
