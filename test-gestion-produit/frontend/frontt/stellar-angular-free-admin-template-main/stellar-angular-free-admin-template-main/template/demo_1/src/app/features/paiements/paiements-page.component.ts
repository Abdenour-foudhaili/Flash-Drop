import { Component, OnInit } from '@angular/core';
import { Payment, PaymentMethod, PaymentStatus } from '../../core/models/payment.model';
import { FlashdropMockService } from '../../core/services/flashdrop-mock.service';

@Component({
  selector: 'app-paiements-page',
  templateUrl: './paiements-page.component.html',
  styleUrls: ['./paiements-page.component.scss'],
})
export class PaiementsPageComponent implements OnInit {
  payments: Payment[] = [];

  constructor(private mock: FlashdropMockService) {}

  ngOnInit(): void {
    this.mock.getPayments().subscribe((p) => (this.payments = p));
  }

  onPrimaryAction(): void {
    /* TODO: remboursement / capture manuelle */
  }

  methodLabel(m: PaymentMethod): string {
    const map: Record<PaymentMethod, string> = {
      card: 'Carte',
      paypal: 'PayPal',
      apple_pay: 'Apple Pay',
      google_pay: 'Google Pay',
      bank_transfer: 'Virement',
    };
    return map[m];
  }

  statusLabel(s: PaymentStatus): string {
    const map: Record<PaymentStatus, string> = {
      pending: 'En attente',
      authorized: 'Autorisé',
      captured: 'Capturé',
      failed: 'Échoué',
      refunded: 'Remboursé',
    };
    return map[s];
  }

  statusClass(s: PaymentStatus): string {
    switch (s) {
      case 'captured':
        return 'badge-success';
      case 'authorized':
        return 'badge-info';
      case 'pending':
        return 'badge-warning';
      case 'failed':
        return 'badge-danger';
      case 'refunded':
        return 'badge-secondary';
      default:
        return 'badge-light';
    }
  }
}
