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

import produitservice.produitservice.dto.ProductPageDTO;
import produitservice.produitservice.dto.ProductRequestDTO;
import produitservice.produitservice.dto.ProductResponseDTO;
import produitservice.produitservice.entity.Product;
import produitservice.produitservice.entity.enums.FlashSaleStatus;
import produitservice.produitservice.entity.enums.ProductStatus;
import produitservice.produitservice.exception.InvalidFlashSaleException;
import produitservice.produitservice.exception.ProductNotFoundException;
import produitservice.produitservice.mapper.ProductMapper;
import produitservice.produitservice.messaging.EventPublisher;
import produitservice.produitservice.repository.ProductRepository;
import produitservice.produitservice.service.ProductService;

@Service
@Transactional
public class ProductServiceImpl implements ProductService {

    private static final Logger logger = LoggerFactory.getLogger(ProductServiceImpl.class);

    private final ProductRepository productRepository;
    private final ProductMapper productMapper;
    private final EventPublisher eventPublisher;

    public ProductServiceImpl(ProductRepository productRepository,
                              ProductMapper productMapper,
                              EventPublisher eventPublisher) {
        this.productRepository = productRepository;
        this.productMapper = productMapper;
        this.eventPublisher = eventPublisher;
    }

    @Override
    public ProductResponseDTO createProduct(ProductRequestDTO requestDTO) {
        logger.info("Creating new product: {}", requestDTO.getName());
        validateFlashSaleDates(requestDTO.getFlashStartDate(), requestDTO.getFlashEndDate());
        Product product = productMapper.toEntity(requestDTO);
        Product savedProduct = productRepository.save(product);
        logger.info("Product created with id: {}", savedProduct.getId());
        eventPublisher.publishProductCreated(savedProduct);
        return productMapper.toResponseDTO(savedProduct);
    }

    @Override
    @Transactional(readOnly = true)
    public ProductResponseDTO getProductById(Long id) {
        Product product = productRepository.findById(id)
            .orElseThrow(() -> new ProductNotFoundException(id));
        
        // Don't return archived products
        if (product.getProductStatus() == ProductStatus.ARCHIVED) {
            throw new ProductNotFoundException(id);
        }
        
        product.updateProductStatus();
        return productMapper.toResponseDTO(product);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductResponseDTO> getAllProducts() {
        return productRepository.findByProductStatusNot(ProductStatus.ARCHIVED).stream()
            .map(p -> { p.updateProductStatus(); return productMapper.toResponseDTO(p); })
            .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public ProductPageDTO getProductsPage(int page, int size, String sortBy, String direction) {
        Sort.Direction sortDirection = "desc".equalsIgnoreCase(direction) ? Sort.Direction.DESC : Sort.Direction.ASC;
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 100),
            Sort.by(sortDirection, normalizeSortBy(sortBy)));
        Page<Product> productPage = productRepository.findByProductStatusNot(ProductStatus.ARCHIVED, pageable);
        List<ProductResponseDTO> content = productPage.getContent().stream()
            .map(p -> { p.updateProductStatus(); return productMapper.toResponseDTO(p); })
            .collect(Collectors.toList());
        return new ProductPageDTO(content, productPage.getNumber(), productPage.getSize(),
            productPage.getTotalElements(), productPage.getTotalPages(),
            productPage.isFirst(), productPage.isLast(), productPage.hasNext(), productPage.hasPrevious());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductResponseDTO> getProductsByStatus(ProductStatus status) {
        return productRepository.findByProductStatus(status).stream()
            .map(productMapper::toResponseDTO).collect(Collectors.toList());
    }

    @Override
    public ProductResponseDTO updateProduct(Long id, ProductRequestDTO requestDTO) {
        logger.info("Updating product with id: {}", id);
        Product existingProduct = productRepository.findById(id)
            .orElseThrow(() -> new ProductNotFoundException(id));
        validateFlashSaleDates(requestDTO.getFlashStartDate(), requestDTO.getFlashEndDate());
        productMapper.updateEntityFromDTO(requestDTO, existingProduct);
        Product updatedProduct = productRepository.save(existingProduct);
        logger.info("Product updated: {}", updatedProduct.getId());
        eventPublisher.publishProductUpdated(updatedProduct);
        return productMapper.toResponseDTO(updatedProduct);
    }

    @Override
    public void deleteProduct(Long id) {
        logger.info("Deleting product with id: {}", id);
        Product product = productRepository.findById(id)
            .orElseThrow(() -> new ProductNotFoundException(id));
        product.setProductStatus(ProductStatus.ARCHIVED);
        productRepository.save(product);
        eventPublisher.publishProductDeleted(id, product.getName());
        logger.info("Product soft deleted: {}", id);
    }

    @Override
    public void checkAndUpdateFlashSaleStatus() {
        logger.info("Checking and updating flash sale statuses");
        OffsetDateTime now = OffsetDateTime.now();

        productRepository.findAll().stream()
            .filter(p -> p.checkFlashSaleStatus() == FlashSaleStatus.NOT_STARTED)
            .filter(p -> p.getFlashStartDate() != null && p.getFlashStartDate().isBefore(now))
            .filter(p -> p.getFlashEndDate() != null && p.getFlashEndDate().isAfter(now))
            .forEach(p -> {
                if (p.checkFlashSaleStatus() == FlashSaleStatus.ACTIVE) {
                    p.updateProductStatus();
                    productRepository.save(p);
                    eventPublisher.publishFlashSaleStarted(p);
                }
            });

        productRepository.findAll().stream()
            .filter(p -> p.getFlashEndDate() != null && p.getFlashEndDate().isBefore(now))
            .forEach(p -> {
                FlashSaleStatus oldStatus = p.getFlashSaleStatus();
                if (oldStatus == FlashSaleStatus.ACTIVE && p.checkFlashSaleStatus() == FlashSaleStatus.EXPIRED) {
                    p.updateProductStatus();
                    productRepository.save(p);
                    eventPublisher.publishFlashSaleEnded(p);
                    eventPublisher.publishProductExpired(p);
                }
            });

        logger.info("Flash sale status check completed");
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductResponseDTO> getProductsByCategory(String category) {
        return productRepository.findByCategoryIgnoreCaseAndProductStatusNot(category, ProductStatus.ARCHIVED).stream()
            .map(p -> { p.updateProductStatus(); return productMapper.toResponseDTO(p); })
            .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductResponseDTO> searchProducts(String searchTerm) {
        return productRepository.findByNameContainingIgnoreCaseAndProductStatusNot(searchTerm, ProductStatus.ARCHIVED).stream()
            .map(p -> { p.updateProductStatus(); return productMapper.toResponseDTO(p); })
            .collect(Collectors.toList());
    }

    private void validateFlashSaleDates(OffsetDateTime startDate, OffsetDateTime endDate) {
        if (startDate != null && endDate != null) {
            if (startDate.isAfter(endDate))
                throw new InvalidFlashSaleException("Flash start date must be before or equal to flash end date");
            if (endDate.isBefore(OffsetDateTime.now()))
                throw new InvalidFlashSaleException("Flash end date cannot be in the past");
        }
    }

    private String normalizeSortBy(String sortBy) {
        Set<String> allowed = Set.of("id", "name", "category", "price", "discountPercentage", "createdAt", "updatedAt", "productStatus");
        return allowed.contains(sortBy) ? sortBy : "name";
    }
}
