package stockservice.stockservice.service.impl;

import feign.FeignException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import stockservice.stockservice.client.ProductServiceClient;
import stockservice.stockservice.dto.ProductCatalogItemDTO;
import stockservice.stockservice.dto.StockRequestDTO;
import stockservice.stockservice.dto.StockResponseDTO;
import stockservice.stockservice.entity.Stock;
import stockservice.stockservice.exception.StockNotFoundException;
import stockservice.stockservice.mapper.StockMapper;
import stockservice.stockservice.messaging.StockEventPublisher;
import stockservice.stockservice.repository.StockRepository;
import stockservice.stockservice.service.StockService;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class StockServiceImpl implements StockService {

    private static final Logger logger = LoggerFactory.getLogger(StockServiceImpl.class);

    private final StockRepository stockRepository;
    private final StockMapper stockMapper;
    private final StockEventPublisher eventPublisher;
    private final ProductServiceClient productServiceClient;

    public StockServiceImpl(
            StockRepository stockRepository,
            StockMapper stockMapper,
            StockEventPublisher eventPublisher,
            ProductServiceClient productServiceClient) {
        this.stockRepository = stockRepository;
        this.stockMapper = stockMapper;
        this.eventPublisher = eventPublisher;
        this.productServiceClient = productServiceClient;
    }

    @Override
    public StockResponseDTO createStock(StockRequestDTO dto) {
        logger.info("Creating stock for productId: {}", dto.getProductId());
        ProductCatalogItemDTO product = fetchProductOrThrow(dto.getProductId());
        if (stockRepository.findByProductId(dto.getProductId()).isPresent()) {
            throw new IllegalArgumentException("Un stock existe déjà pour le produit: " + dto.getProductId());
        }
        Stock stock = stockMapper.toEntity(dto);
        stock.setProductName(product.getName());
        Stock saved = stockRepository.save(stock);
        eventPublisher.publishStockCreated(saved);
        return stockMapper.toDTO(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public StockResponseDTO getById(Long id) {
        return stockMapper.toDTO(stockRepository.findById(id)
            .orElseThrow(() -> new StockNotFoundException(id)));
    }

    @Override
    @Transactional(readOnly = true)
    public StockResponseDTO getByProductId(Long productId) {
        return stockMapper.toDTO(stockRepository.findByProductId(productId)
            .orElseThrow(() -> new StockNotFoundException("Stock non trouvé pour le produit: " + productId)));
    }

    @Override
    @Transactional(readOnly = true)
    public List<StockResponseDTO> getAll() {
        return stockRepository.findAll().stream()
            .map(stockMapper::toDTO).collect(Collectors.toList());
    }

    @Override
    public StockResponseDTO update(Long id, StockRequestDTO dto) {
        Stock stock = stockRepository.findById(id)
            .orElseThrow(() -> new StockNotFoundException(id));
        Long targetProductId = dto.getProductId() != null ? dto.getProductId() : stock.getProductId();
        stockRepository.findByProductId(targetProductId).ifPresent(other -> {
            if (!other.getId().equals(id)) {
                throw new IllegalArgumentException("Un stock existe déjà pour le produit: " + targetProductId);
            }
        });
        ProductCatalogItemDTO product = fetchProductOrThrow(targetProductId);
        stock.setProductId(targetProductId);
        stock.setProductName(product.getName());
        stock.setNom(dto.getNom());
        stock.setQuantite(dto.getQuantite());
        stock.setQuantiteReservee(dto.getQuantiteReservee() != null ? dto.getQuantiteReservee() : 0);
        stock.setSeuilAlerte(dto.getSeuilAlerte() != null ? dto.getSeuilAlerte() : 10);
        Stock updated = stockRepository.save(stock);
        eventPublisher.publishStockUpdated(updated);
        return stockMapper.toDTO(updated);
    }

    @Override
    public void delete(Long id) {
        if (!stockRepository.existsById(id)) throw new StockNotFoundException(id);
        stockRepository.deleteById(id);
        logger.info("Stock deleted: {}", id);
    }

    @Override
    public StockResponseDTO reserve(Long productId, Integer quantite) {
        Stock stock = stockRepository.findByProductId(productId)
            .orElseThrow(() -> new StockNotFoundException("Stock non trouvé pour le produit: " + productId));
        if (stock.getQuantiteDisponible() < quantite) {
            throw new IllegalArgumentException("Stock insuffisant. Disponible: " + stock.getQuantiteDisponible() + ", Demandé: " + quantite);
        }
        stock.setQuantiteReservee(stock.getQuantiteReservee() + quantite);
        Stock updated = stockRepository.save(stock);
        eventPublisher.publishStockReserved(updated, quantite);
        if (updated.isLowStock()) eventPublisher.publishLowStockAlert(updated);
        if (updated.isOutOfStock()) eventPublisher.publishOutOfStock(updated);
        logger.info("Reserved {} units for product {}", quantite, productId);
        return stockMapper.toDTO(updated);
    }

    @Override
    public StockResponseDTO release(Long productId, Integer quantite) {
        Stock stock = stockRepository.findByProductId(productId)
            .orElseThrow(() -> new StockNotFoundException("Stock non trouvé pour le produit: " + productId));
        int newReserved = Math.max(0, stock.getQuantiteReservee() - quantite);
        stock.setQuantiteReservee(newReserved);
        Stock updated = stockRepository.save(stock);
        eventPublisher.publishStockReleased(updated, quantite);
        logger.info("Released {} units for product {}", quantite, productId);
        return stockMapper.toDTO(updated);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean checkDisponibilite(Long productId, Integer quantite) {
        return stockRepository.findByProductId(productId)
            .map(s -> s.getQuantiteDisponible() >= quantite)
            .orElse(false);
    }

    @Override
    @Transactional(readOnly = true)
    public List<StockResponseDTO> getLowStock() {
        return stockRepository.findLowStockItems().stream()
            .map(stockMapper::toDTO).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<StockResponseDTO> getOutOfStock() {
        return stockRepository.findOutOfStockItems().stream()
            .map(stockMapper::toDTO).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductCatalogItemDTO> listProductsForStockForm() {
        return productServiceClient.getAllProducts();
    }

    private ProductCatalogItemDTO fetchProductOrThrow(Long productId) {
        try {
            return productServiceClient.getProductById(productId);
        } catch (FeignException e) {
            if (e.status() == 404) {
                throw new IllegalArgumentException("Produit introuvable (service produit): " + productId);
            }
            throw e;
        }
    }
}
