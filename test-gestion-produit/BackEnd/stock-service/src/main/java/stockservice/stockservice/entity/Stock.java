package stockservice.stockservice.entity;

import jakarta.persistence.*;
import java.time.OffsetDateTime;

@Entity
@Table(name = "stocks")
public class Stock {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nom;

    @Column(name = "product_id", nullable = false)
    private Long productId;

    @Column(name = "product_name")
    private String productName;

    @Column(nullable = false)
    private Integer quantite = 0;

    @Column(name = "quantite_reservee", nullable = false)
    private Integer quantiteReservee = 0;

    @Column(name = "seuil_alerte", nullable = false)
    private Integer seuilAlerte = 10;

    @Column(name = "created_at", updatable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at")
    private OffsetDateTime updatedAt;

    @PrePersist
    void onCreate() {
        this.createdAt = OffsetDateTime.now();
        this.updatedAt = OffsetDateTime.now();
        if (this.quantite == null) this.quantite = 0;
        if (this.quantiteReservee == null) this.quantiteReservee = 0;
        if (this.seuilAlerte == null) this.seuilAlerte = 10;
    }

    @PreUpdate
    void onUpdate() {
        this.updatedAt = OffsetDateTime.now();
    }

    public Integer getQuantiteDisponible() {
        return Math.max(0, quantite - quantiteReservee);
    }

    public boolean isLowStock() {
        return getQuantiteDisponible() <= seuilAlerte && getQuantiteDisponible() > 0;
    }

    public boolean isOutOfStock() {
        return getQuantiteDisponible() <= 0;
    }

    // Getters & Setters
    public Long getId() { return id; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public Long getProductId() { return productId; }
    public void setProductId(Long productId) { this.productId = productId; }
    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }
    public Integer getQuantite() { return quantite; }
    public void setQuantite(Integer quantite) { this.quantite = quantite == null ? 0 : quantite; }
    public Integer getQuantiteReservee() { return quantiteReservee; }
    public void setQuantiteReservee(Integer quantiteReservee) { this.quantiteReservee = quantiteReservee == null ? 0 : quantiteReservee; }
    public Integer getSeuilAlerte() { return seuilAlerte; }
    public void setSeuilAlerte(Integer seuilAlerte) { this.seuilAlerte = seuilAlerte == null ? 10 : seuilAlerte; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
    public OffsetDateTime getUpdatedAt() { return updatedAt; }
}
