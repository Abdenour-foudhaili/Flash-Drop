export type PaymentMethod = 'card' | 'paypal' | 'apple_pay' | 'google_pay' | 'bank_transfer';

export type PaymentStatus = 'pending' | 'authorized' | 'captured' | 'failed' | 'refunded';

export interface Payment {
  id: string;
  orderId: string;
  orderReference: string;
  amount: number;
  currency: string;
  method: PaymentMethod;
  providerTransactionId?: string;
  status: PaymentStatus;
  cardLast4?: string;
  createdAt: string;
  completedAt?: string;
}
