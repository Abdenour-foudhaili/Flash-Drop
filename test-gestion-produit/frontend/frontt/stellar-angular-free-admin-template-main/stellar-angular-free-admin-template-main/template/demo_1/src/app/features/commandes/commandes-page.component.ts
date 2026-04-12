import { Component, OnInit } from '@angular/core';
import { Order, OrderStatus } from '../../core/models/order.model';
import { FlashdropMockService } from '../../core/services/flashdrop-mock.service';

@Component({
  selector: 'app-commandes-page',
  templateUrl: './commandes-page.component.html',
  styleUrls: ['./commandes-page.component.scss'],
})
export class CommandesPageComponent implements OnInit {
  orders: Order[] = [];

  constructor(private mock: FlashdropMockService) {}

  ngOnInit(): void {
    this.mock.getOrders().subscribe((o) => (this.orders = o));
  }

  onPrimaryAction(): void {
    /* TODO: création commande manuelle / import */
  }

  statusLabel(s: OrderStatus): string {
    const map: Record<OrderStatus, string> = {
      pending_payment: 'Paiement en attente',
      paid: 'Payée',
      processing: 'Préparation',
      shipped: 'Expédiée',
      delivered: 'Livrée',
      cancelled: 'Annulée',
      refunded: 'Remboursée',
    };
    return map[s];
  }

  statusClass(s: OrderStatus): string {
    switch (s) {
      case 'delivered':
      case 'paid':
        return 'badge-success';
      case 'shipped':
        return 'badge-info';
      case 'processing':
        return 'badge-primary';
      case 'pending_payment':
        return 'badge-warning';
      case 'cancelled':
      case 'refunded':
        return 'badge-secondary';
      default:
        return 'badge-light';
    }
  }
}
