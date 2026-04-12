package stockservice.stockservice.mapper;

import org.springframework.stereotype.Component;
import stockservice.stockservice.dto.StockRequestDTO;
import stockservice.stockservice.dto.StockResponseDTO;
import stockservice.stockservice.entity.Stock;

@Component
public class StockMapper {

    public Stock toEntity(StockRequestDTO dto) {
        Stock stock = new Stock();
        stock.setNom(dto.getNom());
        stock.setProductId(dto.getProductId());
        stock.setProductName(dto.getProductName());
        stock.setQuantite(dto.getQuantite());
        stock.setQuantiteReservee(dto.getQuantiteReservee() != null ? dto.getQuantiteReservee() : 0);
        stock.setSeuilAlerte(dto.getSeuilAlerte() != null ? dto.getSeuilAlerte() : 10);
        return stock;
    }

    public StockResponseDTO toDTO(Stock stock) {
        StockResponseDTO dto = new StockResponseDTO();
        dto.setId(stock.getId());
        dto.setNom(stock.getNom());
        dto.setProductId(stock.getProductId());
        dto.setProductName(stock.getProductName());
        dto.setQuantite(stock.getQuantite());
        dto.setQuantiteReservee(stock.getQuantiteReservee());
        dto.setQuantiteDisponible(stock.getQuantiteDisponible());
        dto.setSeuilAlerte(stock.getSeuilAlerte());
        dto.setLowStock(stock.isLowStock());
        dto.setOutOfStock(stock.isOutOfStock());
        dto.setStatut(resolveStatut(stock));
        dto.setCreatedAt(stock.getCreatedAt());
        dto.setUpdatedAt(stock.getUpdatedAt());
        return dto;
    }

    private String resolveStatut(Stock stock) {
        if (stock.isOutOfStock()) return "RUPTURE";
        if (stock.isLowStock()) return "BAS";
        return "OK";
    }
}
