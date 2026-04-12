package stockservice.stockservice.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import stockservice.stockservice.dto.ProductCatalogItemDTO;
import stockservice.stockservice.dto.StockRequestDTO;
import stockservice.stockservice.dto.StockResponseDTO;
import stockservice.stockservice.service.StockService;

import java.util.List;

@RestController
@RequestMapping("/api/stocks")
public class StockController {

    private final StockService stockService;

    public StockController(StockService stockService) {
        this.stockService = stockService;
    }

    @PostMapping("/create")
    public ResponseEntity<StockResponseDTO> create(@Valid @RequestBody StockRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(stockService.createStock(dto));
    }

    @GetMapping("/all")
    public ResponseEntity<List<StockResponseDTO>> getAll() {
        return ResponseEntity.ok(stockService.getAll());
    }

    @GetMapping("/form-products")
    public ResponseEntity<List<ProductCatalogItemDTO>> productsForStockForm() {
        return ResponseEntity.ok(stockService.listProductsForStockForm());
    }

    @GetMapping("/{id}")
    public ResponseEntity<StockResponseDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(stockService.getById(id));
    }

    @GetMapping("/product/{productId}")
    public ResponseEntity<StockResponseDTO> getByProductId(@PathVariable Long productId) {
        return ResponseEntity.ok(stockService.getByProductId(productId));
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<StockResponseDTO> update(@PathVariable Long id, @Valid @RequestBody StockRequestDTO dto) {
        return ResponseEntity.ok(stockService.update(id, dto));
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        stockService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/reserve")
    public ResponseEntity<StockResponseDTO> reserve(@RequestParam Long productId, @RequestParam Integer quantite) {
        return ResponseEntity.ok(stockService.reserve(productId, quantite));
    }

    @PostMapping("/release")
    public ResponseEntity<StockResponseDTO> release(@RequestParam Long productId, @RequestParam Integer quantite) {
        return ResponseEntity.ok(stockService.release(productId, quantite));
    }

    @GetMapping("/check/{productId}/{quantite}")
    public ResponseEntity<Boolean> check(@PathVariable Long productId, @PathVariable Integer quantite) {
        return ResponseEntity.ok(stockService.checkDisponibilite(productId, quantite));
    }

    @GetMapping("/low-stock")
    public ResponseEntity<List<StockResponseDTO>> getLowStock() {
        return ResponseEntity.ok(stockService.getLowStock());
    }

    @GetMapping("/out-of-stock")
    public ResponseEntity<List<StockResponseDTO>> getOutOfStock() {
        return ResponseEntity.ok(stockService.getOutOfStock());
    }
}
