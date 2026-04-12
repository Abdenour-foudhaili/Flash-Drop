import { Injectable } from '@angular/core';
import { Observable, of } from 'rxjs';
import { ActivityItem, DashboardKpi } from '../models/dashboard.model';
import { FlashSale } from '../models/flash-sale.model';
import { Order } from '../models/order.model';
import { Payment } from '../models/payment.model';
import { Product } from '../models/product.model';
import { Stock } from '../models/stock.model';
import {
  MOCK_ACTIVITY_FEED,
  MOCK_DASHBOARD_KPIS,
  MOCK_FLASH_SALES,
  MOCK_NOTIFICATIONS,
  MOCK_ORDER_VOLUME_WEEK,
  MOCK_ORDERS,
  MOCK_PAYMENTS,
  MOCK_PRODUCTS,
  MOCK_STOCKS,
  MOCK_USERS,
} from '../../mock';
import { BackOfficeUser } from '../../mock/users.mock';
import { NotificationRecord } from '../../mock/notifications.mock';

@Injectable({
  providedIn: 'root',
})
export class FlashdropMockService {
  getDashboardKpis(): Observable<DashboardKpi[]> {
    return of([...MOCK_DASHBOARD_KPIS]);
  }

  getOrderVolumeChart(): Observable<{ labels: string[]; data: number[] }> {
    return of({
      labels: [...MOCK_ORDER_VOLUME_WEEK.labels],
      data: [...MOCK_ORDER_VOLUME_WEEK.data],
    });
  }

  getRecentActivity(): Observable<ActivityItem[]> {
    return of([...MOCK_ACTIVITY_FEED]);
  }

  /** Aperçu dashboard : 3 premières ventes flash */
  getFlashSalesPreview(): Observable<FlashSale[]> {
    return of(MOCK_FLASH_SALES.slice(0, 3));
  }

  getProducts(): Observable<Product[]> {
    return of([...MOCK_PRODUCTS]);
  }

  getStocks(): Observable<Stock[]> {
    return of([...MOCK_STOCKS]);
  }

  getOrders(): Observable<Order[]> {
    return of([...MOCK_ORDERS]);
  }

  getPayments(): Observable<Payment[]> {
    return of([...MOCK_PAYMENTS]);
  }

  getNotifications(): Observable<NotificationRecord[]> {
    return of([...MOCK_NOTIFICATIONS]);
  }

  getUsers(): Observable<BackOfficeUser[]> {
    return of([...MOCK_USERS]);
  }

  getFlashSales(): Observable<FlashSale[]> {
    return of([...MOCK_FLASH_SALES]);
  }
}
