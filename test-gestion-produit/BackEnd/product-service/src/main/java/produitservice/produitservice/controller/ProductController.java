package produitservice.produitservice.controller;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import produitservice.produitservice.dto.ProductPageDTO;
import produitservice.produitservice.dto.ProductRequestDTO;
import produitservice.produitservice.dto.ProductResponseDTO;
import produitservice.produitservice.dto.StockUpdateDTO;
import produitservice.produitservice.entity.enums.ProductStatus;
import produitservice.produitservice.service.ProductService;

/**
 * Product Controller
 * REST API endpoints for product management and flash sales
 */
@RestController
@RequestMapping("/products")
@Validated
public class ProductController {

    private static final Logger logger = LoggerFactory.getLogger(ProductController.class);

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    /**
     * Create a new product
     * POST /products
     */
    @PostMapping
    public ResponseEntity<ProductResponseDTO> createProduct(
            @Valid @RequestBody ProductRequestDTO requestDTO) {
        logger.info("POST /products - Creating new product: {}", requestDTO.getName());
        ProductResponseDTO created = productService.createProduct(requestDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    /**
     * Get all products
     * GET /products
     */
    @GetMapping
    public ResponseEntity<List<ProductResponseDTO>> getAllProducts() {
        logger.info("GET /products - Retrieving all products");
        List<ProductResponseDTO> products = productService.getAllProducts();
        return ResponseEntity.ok(products);
    }

    /**
     * Get paginated products
     * GET /products/paged
     */
    @GetMapping("/paged")
    public ResponseEntity<ProductPageDTO> getProductsPage(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "name") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {
        logger.info("GET /products/paged - page: {}, size: {}", page, size);
        ProductPageDTO productPage = productService.getProductsPage(page, size, sortBy, direction);
        return ResponseEntity.ok(productPage);
    }

    /**
     * Get product by ID
     * GET /products/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<ProductResponseDTO> getProductById(@PathVariable Long id) {
        logger.info("GET /products/{} - Retrieving product", id);
        ProductResponseDTO product = productService.getProductById(id);
        return ResponseEntity.ok(product);
    }

    /**
     * Get products by status
     * GET /products/status/{status}
     */
    @GetMapping("/status/{status}")
    public ResponseEntity<List<ProductResponseDTO>> getProductsByStatus(
            @PathVariable ProductStatus status) {
        logger.info("GET /products/status/{} - Retrieving products by status", status);
        List<ProductResponseDTO> products = productService.getProductsByStatus(status);
        return ResponseEntity.ok(products);
    }

    /**
     * Get products by category
     * GET /products/category/{category}
     */
    @GetMapping("/category/{category}")
    public ResponseEntity<List<ProductResponseDTO>> getProductsByCategory(
            @PathVariable String category) {
        logger.info("GET /products/category/{} - Retrieving products by category", category);
        List<ProductResponseDTO> products = productService.getProductsByCategory(category);
        return ResponseEntity.ok(products);
    }

    /**
     * Search products by name
     * GET /products/search?term={searchTerm}
     */
    @GetMapping("/search")
    public ResponseEntity<List<ProductResponseDTO>> searchProducts(
            @RequestParam String term) {
        logger.info("GET /products/search?term={}", term);
        List<ProductResponseDTO> products = productService.searchProducts(term);
        return ResponseEntity.ok(products);
    }

    /**
     * Get products with low stock
     * GET /products/low-stock
     */
    @GetMapping("/low-stock")
    public ResponseEntity<List<ProductResponseDTO>> getLowStockProducts() {
        logger.info("GET /products/low-stock - Retrieving low stock products");
        List<ProductResponseDTO> products = productService.getLowStockProducts();
        return ResponseEntity.ok(products);
    }

    /**
     * Update a product
     * PUT /products/{id}
     */
    @PutMapping("/{id}")
    public ResponseEntity<ProductResponseDTO> updateProduct(
            @PathVariable Long id,
            @Valid @RequestBody ProductRequestDTO requestDTO) {
        logger.info("PUT /products/{} - Updating product", id);
        ProductResponseDTO updated = productService.updateProduct(id, requestDTO);
        return ResponseEntity.ok(updated);
    }

    /**
     * Delete a product (soft delete)
     * DELETE /products/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        logger.info("DELETE /products/{} - Deleting product", id);
        productService.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Update product stock
     * PATCH /products/{id}/stock
     */
    @PatchMapping("/{id}/stock")
    public ResponseEntity<ProductResponseDTO> updateStock(
            @PathVariable Long id,
            @Valid @RequestBody StockUpdateDTO stockUpdateDTO) {
        logger.info("PATCH /products/{}/stock - Updating stock to {}", id, stockUpdateDTO.getStock());
        ProductResponseDTO updated = productService.updateStock(id, stockUpdateDTO);
        return ResponseEntity.ok(updated);
    }

    /**
     * Check and update flash sale status for all products
     * POST /products/check-flash-sales
     */
    @PostMapping("/check-flash-sales")
    public ResponseEntity<String> checkAndUpdateFlashSaleStatus() {
        logger.info("POST /products/check-flash-sales - Checking flash sale statuses");
        productService.checkAndUpdateFlashSaleStatus();
        return ResponseEntity.ok("Flash sale status check completed");
    }

    /**
     * Reserve stock for an order
     * POST /products/{id}/reserve?quantity={quantity}
     */
    @PostMapping("/{id}/reserve")
    public ResponseEntity<String> reserveStock(
            @PathVariable Long id,
            @RequestParam Integer quantity) {
        logger.info("POST /products/{}/reserve?quantity={}", id, quantity);
        boolean reserved = productService.reserveStock(id, quantity);
        if (reserved) {
            return ResponseEntity.ok("Stock reserved successfully");
        }
        return ResponseEntity.status(HttpStatus.CONFLICT).body("Unable to reserve stock");
    }

    /**
     * Release reserved stock
     * POST /products/{id}/release?quantity={quantity}
     */
    @PostMapping("/{id}/release")
    public ResponseEntity<String> releaseStock(
            @PathVariable Long id,
            @RequestParam Integer quantity) {
        logger.info("POST /products/{}/release?quantity={}", id, quantity);
        boolean released = productService.releaseStock(id, quantity);
        if (released) {
            return ResponseEntity.ok("Stock released successfully");
        }
        return ResponseEntity.status(HttpStatus.CONFLICT).body("Unable to release stock");
    }

    /**
     * Confirm stock deduction after order
     * POST /products/{id}/confirm?quantity={quantity}
     */
    @PostMapping("/{id}/confirm")
    public ResponseEntity<String> confirmStockDeduction(
            @PathVariable Long id,
            @RequestParam Integer quantity) {
        logger.info("POST /products/{}/confirm?quantity={}", id, quantity);
        boolean confirmed = productService.confirmStockDeduction(id, quantity);
        if (confirmed) {
            return ResponseEntity.ok("Stock deduction confirmed");
        }
        return ResponseEntity.status(HttpStatus.CONFLICT).body("Unable to confirm stock deduction");
    }
}
