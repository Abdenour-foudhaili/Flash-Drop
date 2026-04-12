package stockservice.stockservice.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class StockRequestDTO {

    @NotBlank(message = "Le nom est requis")
    private String nom;

    @NotNull(message = "Le productId est requis")
    @Min(value = 1, message = "Le produit doit être sélectionné (id valide)")
    private Long productId;

    private String productName;

    @NotNull(message = "La quantité est requise")
    @Min(value = 0, message = "La quantité doit être >= 0")
    private Integer quantite;

    @Min(value = 0, message = "La quantité réservée doit être >= 0")
    private Integer quantiteReservee = 0;

    @Min(value = 0, message = "Le seuil d'alerte doit être >= 0")
    private Integer seuilAlerte = 10;

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public Long getProductId() { return productId; }
    public void setProductId(Long productId) { this.productId = productId; }
    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }
    public Integer getQuantite() { return quantite; }
    public void setQuantite(Integer quantite) { this.quantite = quantite; }
    public Integer getQuantiteReservee() { return quantiteReservee; }
    public void setQuantiteReservee(Integer quantiteReservee) { this.quantiteReservee = quantiteReservee; }
    public Integer getSeuilAlerte() { return seuilAlerte; }
    public void setSeuilAlerte(Integer seuilAlerte) { this.seuilAlerte = seuilAlerte; }
}
