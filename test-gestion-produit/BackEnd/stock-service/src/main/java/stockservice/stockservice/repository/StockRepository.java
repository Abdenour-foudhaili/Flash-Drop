package stockservice.stockservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import stockservice.stockservice.entity.Stock;

import java.util.List;
import java.util.Optional;

@Repository
public interface StockRepository extends JpaRepository<Stock, Long> {

    Optional<Stock> findByProductId(Long productId);

    List<Stock> findByProductIdIn(List<Long> productIds);

    @Query("SELECT s FROM Stock s WHERE (s.quantite - s.quantiteReservee) <= s.seuilAlerte AND (s.quantite - s.quantiteReservee) > 0")
    List<Stock> findLowStockItems();

    @Query("SELECT s FROM Stock s WHERE (s.quantite - s.quantiteReservee) <= 0")
    List<Stock> findOutOfStockItems();
}
