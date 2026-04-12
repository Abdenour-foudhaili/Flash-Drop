export type ProductStatus = 'active' | 'draft' | 'archived' | 'out_of_stock';

export interface Product {
  id: string;
  sku: string;
  name: string;
  shortDescription: string;
  priceTtc: number;
  compareAtPriceTtc?: number;
  vatRate: number;
  currency: string;
  status: ProductStatus;
  flashEligible: boolean;
  category: string;
  brand: string;
  createdAt: string;
  updatedAt: string;
}
