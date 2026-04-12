export type OrderStatus =
  | 'pending_payment'
  | 'paid'
  | 'processing'
  | 'shipped'
  | 'delivered'
  | 'cancelled'
  | 'refunded';

export interface OrderLine {
  productId: string;
  sku: string;
  label: string;
  quantity: number;
  unitPriceTtc: number;
  lineTotalTtc: number;
}

export interface Order {
  id: string;
  reference: string;
  customerId: string;
  customerName: string;
  customerEmail: string;
  status: OrderStatus;
  totalTtc: number;
  currency: string;
  itemCount: number;
  shippingCity: string;
  lines: OrderLine[];
  createdAt: string;
  updatedAt: string;
}
