import { Component, OnInit } from '@angular/core';
import { FlashSale, FlashSaleStatus } from '../../core/models/flash-sale.model';
import { FlashdropMockService } from '../../core/services/flashdrop-mock.service';

@Component({
  selector: 'app-ventes-flash-page',
  templateUrl: './ventes-flash-page.component.html',
  styleUrls: ['./ventes-flash-page.component.scss'],
})
export class VentesFlashPageComponent implements OnInit {
  sales: FlashSale[] = [];

  constructor(private mock: FlashdropMockService) {}

  ngOnInit(): void {
    this.mock.getFlashSales().subscribe((s) => (this.sales = s));
  }

  onPrimaryAction(): void {
    /* TODO: assistant création campagne flash */
  }

  unitsRemaining(s: FlashSale): number {
    return Math.max(0, s.maxUnits - s.unitsSold);
  }

  statusLabel(st: FlashSaleStatus): string {
    const map: Record<FlashSaleStatus, string> = {
      scheduled: 'Planifiée',
      live: 'En cours',
      paused: 'En pause',
      ended: 'Terminée',
    };
    return map[st];
  }

  statusClass(st: FlashSaleStatus): string {
    switch (st) {
      case 'live':
        return 'badge-success';
      case 'scheduled':
        return 'badge-info';
      case 'paused':
        return 'badge-warning';
      case 'ended':
        return 'badge-secondary';
      default:
        return 'badge-light';
    }
  }
}
