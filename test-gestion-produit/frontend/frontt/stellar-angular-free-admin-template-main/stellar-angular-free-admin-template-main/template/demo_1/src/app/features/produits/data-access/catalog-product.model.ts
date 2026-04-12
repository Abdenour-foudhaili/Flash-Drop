export type ProductAvailability = 'In stock' | 'Out of stock';
export type ProductStatus = 'DRAFT' | 'ACTIVE' | 'FLASH_SALE' | 'OUT_OF_STOCK' | 'EXPIRED' | 'DISCONTINUED' | 'ARCHIVED';
/**
 * Flash Sale Status - Computed dynamically by backend
 * NOT_STARTED: current date < flashStartDate
 * ACTIVE: flashStartDate <= current date <= flashEndDate AND stock > 0
 * EXPIRED: current date > flashEndDate
 * OUT_OF_STOCK: stock == 0 (overrides all other statuses)
 */
export type FlashSaleStatus = 'NOT_STARTED' | 'ACTIVE' | 'EXPIRED' | 'OUT_OF_STOCK';

export interface CatalogProduct {
  id: number;
  name: string;
  description: string;
  price: number;
  finalPrice?: number;
  stock: number;
  category: string;
  availability: ProductAvailability;
  discountPercentage: number;
  flashStartDate?: string;
  flashEndDate?: string;
  images: string[];
  imageUrl?: string;
  productStatus?: ProductStatus;
  flashSaleStatus?: FlashSaleStatus;
  lowStockAlert?: boolean;
  flashSaleActive?: boolean;
  createdAt: string;
  updatedAt: string;
}

export interface CatalogProductUpsert {
  name: string;
  description: string;
  price: number;
  stock: number;
  category: string;
  discountPercentage: number;
  flashStartDate?: string;
  flashEndDate?: string;
  images: string[];
}

export interface CatalogProductFilter {
  search: string;
  category: string;
  availability: 'All' | ProductAvailability;
  minStock: number | null;
}

export interface CatalogProductPageResponse {
  content: CatalogProduct[];
  totalPages: number;
  totalElements: number;
  size: number;
  number: number;
}

export interface CatalogProductPageQuery {
  page: number;
  size: number;
  sortBy: string;
  direction: 'asc' | 'desc';
}
