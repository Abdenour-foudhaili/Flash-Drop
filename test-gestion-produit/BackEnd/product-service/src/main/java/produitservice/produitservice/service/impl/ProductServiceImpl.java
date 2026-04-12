package produitservice.produitservice.service.impl;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import produitservice.produitservice.client.StockServiceClient;
import produitservice.produitservice.dto.ProductPageDTO;
import produitservice.produitservice.dto.ProductRequestDTO;
import produitservice.produitservice.dto.ProductResponseDTO;
import produitservice.produitservice.dto.StockUpdateDTO;
import produitservice.produitservice.entity.Product;
import produitservice.produitservice.entity.enums.FlashSaleStatus;
import produitservice.produitservice.entity.enums.ProductStatus;
import produitservice.produitservice.exception.InsufficientStockException;
import produitservice.produitservice.exception.InvalidFlashSaleException;
import produitservice.produitservice.exception.ProductNotFoundException;
import produitservice.produitservice.mapper.ProductMapper;
import produitservice.produitservice.messaging.EventPublisher;
import produitservice.produitservice.repository.ProductRepository;
import produitservice.produitservice.service.ProductService;

/**
 * Product Service Implementation
 * Contains all business logic for product management and flash sales
 */
@Service
@Transactional
public class ProductServiceImpl implements ProductService {

    private static final Logger logger = LoggerFactory.getLogger(ProductServiceImpl.class);

    private final ProductRepository productRepository;
    private final ProductMapper productMapper;
    private final EventPublisher eventPublisher;
    private final StockServiceClient stockServiceClient;

    public ProductServiceImpl(ProductRepository productRepository, 
                              ProductMapper productMapper,
                              EventPublisher eventPublisher,
                              StockServiceClient stockServiceClient) {
        this.productRepository = productRepository;
        this.productMapper = productMapper;
        this.eventPublisher = eventPublisher;
        this.stockServiceClient = stockServiceClient;
    }

    @Override
    public ProductResponseDTO createProduct(ProductRequestDTO requestDTO) {
        logger.info("Creating new product: {}", requestDTO.getName());

        // Validate flash sale dates
        validateFlashSaleDates(requestDTO.getFlashStartDate(), requestDTO.getFlashEndDate());

        // Convert DTO to entity
        Product product = productMapper.toEntity(requestDTO);

        // Save product
        Product savedProduct = productRepository.save(product);
        logger.info("Product created with id: {}", savedProduct.getId());

        // Publish event
        eventPublisher.publishProductCreated(savedProduct);

        // Check for low stock
        if (savedProduct.isLowStock()) {
            eventPublisher.publishLowStockAlert(savedProduct);
        }

        return productMapper.toResponseDTO(savedProduct);
    }

    @Override
    @Transactional(readOnly = true)
    public ProductResponseDTO getProductById(Long id) {
        Product product = productRepository.findById(id)
            .orElseThrow(() -> new ProductNotFoundException(id));
        
        // Update status before returning (in case flash sale status changed)
        product.updateProductStatus();
        
        return productMapper.toResponseDTO(product);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductResponseDTO> getAllProducts() {
        return productRepository.findAll().stream()
            .map(product -> {
                product.updateProductStatus();
                return productMapper.toResponseDTO(product);
            })
            .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public ProductPageDTO getProductsPage(int page, int size, String sortBy, String direction) {
        Sort.Direction sortDirection = "desc".equalsIgnoreCase(direction) 
            ? Sort.Direction.DESC 
            : Sort.Direction.ASC;

        String normalizedSortBy = normalizeSortBy(sortBy);
        Pageable pageable = PageRequest.of(
            Math.max(page, 0),
            Math.min(Math.max(size, 1), 100),
            Sort.by(sortDirection, normalizedSortBy)
        );

        Page<Product> productPage = productRepository.findAll(pageable);

        List<ProductResponseDTO> content = productPage.getContent().stream()
            .map(product -> {
                product.updateProductStatus();
                return productMapper.toResponseDTO(product);
            })
            .collect(Collectors.toList());

        return new ProductPageDTO(
            content,
            productPage.getNumber(),
            productPage.getSize(),
            productPage.getTotalElements(),
            productPage.getTotalPages(),
            productPage.isFirst(),
            productPage.isLast(),
            productPage.hasNext(),
            productPage.hasPrevious()
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductResponseDTO> getProductsByStatus(ProductStatus status) {
        return productRepository.findByProductStatus(status).stream()
            .map(productMapper::toResponseDTO)
            .collect(Collectors.toList());
    }

    @Override
    public ProductResponseDTO updateProduct(Long id, ProductRequestDTO requestDTO) {
        logger.info("Updating product with id: {}", id);

        Product existingProduct = productRepository.findById(id)
            .orElseThrow(() -> new ProductNotFoundException(id));

        // Validate flash sale dates
        validateFlashSaleDates(requestDTO.getFlashStartDate(), requestDTO.getFlashEndDate());

        // Update entity
        productMapper.updateEntityFromDTO(requestDTO, existingProduct);

        // Save
        Product updatedProduct = productRepository.save(existingProduct);
        logger.info("Product updated: {}", updatedProduct.getId());

        // Publish event
        eventPublisher.publishProductUpdated(updatedProduct);

        return productMapper.toResponseDTO(updatedProduct);
    }

    @Override
    public void deleteProduct(Long id) {
        logger.info("Deleting product with id: {}", id);

        Product product = productRepository.findById(id)
            .orElseThrow(() -> new ProductNotFoundException(id));

        String productName = product.getName();

        // Soft delete - change status to ARCHIVED
        product.setProductStatus(ProductStatus.ARCHIVED);
        productRepository.save(product);

        // Publish event
        eventPublisher.publishProductDeleted(id, productName);

        logger.info("Product soft deleted: {}", id);
    }

    @Override
    public ProductResponseDTO updateStock(Long id, StockUpdateDTO stockUpdateDTO) {
        logger.info("Updating stock for product id: {} to {}", id, stockUpdateDTO.getStock());

        Product product = productRepository.findById(id)
            .orElseThrow(() -> new ProductNotFoundException(id));

        Integer oldStock = product.getStock();
        Integer newStock = stockUpdateDTO.getStock();

        product.setStock(newStock);
        
        // Update product status based on new stock
        product.updateProductStatus();
        
        Product updatedProduct = productRepository.save(product);

        // Publish stock updated event
        eventPublisher.publishStockUpdated(updatedProduct);

        // Check for low stock alert (only when transitioning to low stock)
        if (updatedProduct.isLowStock() && !isLowStock(oldStock, product.getLowStockThreshold())) {
            eventPublisher.publishLowStockAlert(updatedProduct);
        }

        // Check for out of stock
        if (newStock <= 0 && oldStock > 0) {
            eventPublisher.publishOutOfStock(updatedProduct);
        }

        return productMapper.toResponseDTO(updatedProduct);
    }

    @Override
    public void checkAndUpdateFlashSaleStatus() {
        logger.info("Checking and updating flash sale statuses");
        
        OffsetDateTime now = OffsetDateTime.now();

        // Find flash sales that should become active (NOT_STARTED → ACTIVE)
        List<Product> notStartedProducts = productRepository.findAll().stream()
            .filter(p -> p.checkFlashSaleStatus() == FlashSaleStatus.NOT_STARTED)
            .filter(p -> p.getFlashStartDate() != null && p.getFlashStartDate().isBefore(now))
            .filter(p -> p.getFlashEndDate() != null && p.getFlashEndDate().isAfter(now))
            .collect(Collectors.toList());

        for (Product product : notStartedProducts) {
            FlashSaleStatus newStatus = product.checkFlashSaleStatus();
            if (newStatus == FlashSaleStatus.ACTIVE) {
                product.updateProductStatus();
                productRepository.save(product);
                eventPublisher.publishFlashSaleStarted(product);
                logger.info("Flash sale started for product: {}", product.getId());
            }
        }

        // Find expired flash sales (ACTIVE → EXPIRED)
        List<Product> expiredProducts = productRepository.findAll().stream()
            .filter(p -> p.getFlashEndDate() != null && p.getFlashEndDate().isBefore(now))
            .collect(Collectors.toList());

        for (Product product : expiredProducts) {
            FlashSaleStatus oldStatus = product.getFlashSaleStatus();
            FlashSaleStatus newStatus = product.checkFlashSaleStatus();

            if (oldStatus == FlashSaleStatus.ACTIVE && newStatus == FlashSaleStatus.EXPIRED) {
                product.updateProductStatus();
                productRepository.save(product);
                eventPublisher.publishFlashSaleEnded(product);
                eventPublisher.publishProductExpired(product);
                logger.info("Flash sale expired for product: {}", product.getId());
            }
        }

        logger.info("Flash sale status check completed");
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductResponseDTO> getLowStockProducts() {
        return productRepository.findLowStockProducts().stream()
            .map(productMapper::toResponseDTO)
            .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductResponseDTO> getProductsByCategory(String category) {
        return productRepository.findByCategoryIgnoreCase(category).stream()
            .map(product -> {
                product.updateProductStatus();
                return productMapper.toResponseDTO(product);
            })
            .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductResponseDTO> searchProducts(String searchTerm) {
        return productRepository.findByNameContainingIgnoreCase(searchTerm).stream()
            .map(product -> {
                product.updateProductStatus();
                return productMapper.toResponseDTO(product);
            })
            .collect(Collectors.toList());
    }

    @Override
    public boolean reserveStock(Long productId, Integer quantity) {
        logger.info("Reserving stock for product {}: quantity {}", productId, quantity);

        Product product = productRepository.findById(productId)
            .orElseThrow(() -> new ProductNotFoundException(productId));

        if (product.getStock() < quantity) {
            throw new InsufficientStockException(productId, quantity, product.getStock());
        }

        // Try to reserve via Stock Service
        Boolean reserved = stockServiceClient.reserveStock(productId, quantity);
        
        if (Boolean.TRUE.equals(reserved)) {
            logger.info("Stock reserved successfully for product {}", productId);
            return true;
        }

        // Fallback: reserve locally
        product.setStock(product.getStock() - quantity);
        product.updateProductStatus();
        productRepository.save(product);
        
        eventPublisher.publishStockUpdated(product);
        
        return true;
    }

    @Override
    public boolean releaseStock(Long productId, Integer quantity) {
        logger.info("Releasing stock for product {}: quantity {}", productId, quantity);

        // Try to release via Stock Service
        Boolean released = stockServiceClient.releaseStock(productId, quantity);
        
        if (Boolean.TRUE.equals(released)) {
            logger.info("Stock released successfully via Stock Service for product {}", productId);
            return true;
        }

        // Fallback: release locally
        Product product = productRepository.findById(productId)
            .orElseThrow(() -> new ProductNotFoundException(productId));

        product.setStock(product.getStock() + quantity);
        product.updateProductStatus();
        productRepository.save(product);
        
        eventPublisher.publishStockUpdated(product);
        
        return true;
    }

    @Override
    public boolean confirmStockDeduction(Long productId, Integer quantity) {
        logger.info("Confirming stock deduction for product {}: quantity {}", productId, quantity);

        // Try to confirm via Stock Service
        Boolean confirmed = stockServiceClient.confirmStockDeduction(productId, quantity);
        
        if (Boolean.TRUE.equals(confirmed)) {
            logger.info("Stock deduction confirmed via Stock Service for product {}", productId);
            
            // Check for low stock
            Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ProductNotFoundException(productId));
            
            if (product.isLowStock()) {
                eventPublisher.publishLowStockAlert(product);
            }
            
            return true;
        }

        // If Stock Service unavailable, already deducted during reserve
        return true;
    }

    // Helper methods

    private void validateFlashSaleDates(OffsetDateTime startDate, OffsetDateTime endDate) {
        if (startDate != null && endDate != null) {
            if (startDate.isAfter(endDate)) {
                throw new InvalidFlashSaleException("Flash start date must be before or equal to flash end date");
            }
            if (endDate.isBefore(OffsetDateTime.now())) {
                throw new InvalidFlashSaleException("Flash end date cannot be in the past");
            }
        }
    }

    private String normalizeSortBy(String sortBy) {
        Set<String> allowedFields = Set.of(
            "id", "name", "category", "price", "stock", 
            "discountPercentage", "createdAt", "updatedAt", "productStatus"
        );
        return allowedFields.contains(sortBy) ? sortBy : "name";
    }

    private boolean isLowStock(Integer stock, Integer threshold) {
        return stock != null && stock > 0 && stock <= threshold;
    }
}
