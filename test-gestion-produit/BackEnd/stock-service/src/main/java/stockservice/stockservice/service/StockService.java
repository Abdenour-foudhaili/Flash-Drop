package stockservice.stockservice.service;

import stockservice.stockservice.dto.ProductCatalogItemDTO;
import stockservice.stockservice.dto.StockRequestDTO;
import stockservice.stockservice.dto.StockResponseDTO;

import java.util.List;

public interface StockService {
    StockResponseDTO createStock(StockRequestDTO dto);
    StockResponseDTO getById(Long id);
    StockResponseDTO getByProductId(Long productId);
    List<StockResponseDTO> getAll();
    StockResponseDTO update(Long id, StockRequestDTO dto);
    void delete(Long id);
    StockResponseDTO reserve(Long productId, Integer quantite);
    StockResponseDTO release(Long productId, Integer quantite);
    boolean checkDisponibilite(Long productId, Integer quantite);
    List<StockResponseDTO> getLowStock();
    List<StockResponseDTO> getOutOfStock();

    List<ProductCatalogItemDTO> listProductsForStockForm();
}
