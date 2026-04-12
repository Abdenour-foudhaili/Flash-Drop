/** Produit renvoyé par le stock-service (via OpenFeign → product-service) pour les formulaires */
export interface ProductCatalogItem {
  id: number;
  name: string;
}

export interface Stock {
  id: number;
  nom: string;
  productId: number;
  productName: string;
  quantite: number;
  quantiteReservee: number;
  quantiteDisponible: number;
  seuilAlerte: number;
  lowStock: boolean;
  outOfStock: boolean;
  statut: 'OK' | 'BAS' | 'RUPTURE';
  createdAt: string;
  updatedAt: string;
}

export interface StockRequest {
  nom: string;
  productId: number;
  productName?: string;
  quantite: number;
  quantiteReservee?: number;
  seuilAlerte?: number;
}
