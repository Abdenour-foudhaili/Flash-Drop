export type FlashSaleStatus = 'scheduled' | 'live' | 'paused' | 'ended';

export interface FlashSale {
  id: string;
  slug: string;
  title: string;
  productId: string;
  productName: string;
  sku: string;
  flashPriceTtc: number;
  regularPriceTtc: number;
  currency: string;
  maxUnits: number;
  unitsSold: number;
  startsAt: string;
  endsAt: string;
  status: FlashSaleStatus;
}
