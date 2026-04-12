package produitservice.produitservice.service;

import java.util.List;

import produitservice.produitservice.dto.ProductPageDTO;
import produitservice.produitservice.dto.ProductRequestDTO;
import produitservice.produitservice.dto.ProductResponseDTO;
import produitservice.produitservice.dto.StockUpdateDTO;
import produitservice.produitservice.entity.enums.ProductStatus;

/**
 * Product Service Interface
 * Defines business operations for product management and flash sales
 */
public interface ProductService {

    /**
     * Create a new product
     */
    ProductResponseDTO createProduct(ProductRequestDTO requestDTO);

    /**
     * Get product by ID
     */
    ProductResponseDTO getProductById(Long id);

    /**
     * Get all products
     */
    List<ProductResponseDTO> getAllProducts();

    /**
     * Get paginated products
     */
    ProductPageDTO getProductsPage(int page, int size, String sortBy, String direction);

    /**
     * Get products by status
     */
    List<ProductResponseDTO> getProductsByStatus(ProductStatus status);

    /**
     * Update an existing product
     */
    ProductResponseDTO updateProduct(Long id, ProductRequestDTO requestDTO);

    /**
     * Delete a product (soft delete)
     */
    void deleteProduct(Long id);

    /**
     * Get products by category
     */
    List<ProductResponseDTO> getProductsByCategory(String category);

    /**
     * Search products by name
     */
    List<ProductResponseDTO> searchProducts(String searchTerm);

    /**
     * Check and update flash sale status for all products
     */
    void checkAndUpdateFlashSaleStatus();
}
