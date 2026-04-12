export type StockHealth = 'ok' | 'low' | 'critical';

export interface Stock {
  id: string;
  productId: string;
  sku: string;
  productName: string;
  warehouseCode: string;
  warehouseName: string;
  quantityAvailable: number;
  quantityReserved: number;
  reorderThreshold: number;
  health: StockHealth;
  lastInboundAt: string;
  lastOutboundAt: string;
}
