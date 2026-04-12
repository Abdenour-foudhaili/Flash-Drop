import { Component, OnInit } from '@angular/core';
import { Stock, StockHealth } from '../../core/models/stock.model';
import { FlashdropMockService } from '../../core/services/flashdrop-mock.service';

@Component({
  selector: 'app-stocks-page',
  templateUrl: './stocks-page.component.html',
  styleUrls: ['./stocks-page.component.scss'],
})
export class StocksPageComponent implements OnInit {
  stocks: Stock[] = [];

  constructor(private mock: FlashdropMockService) {}

  ngOnInit(): void {
    this.mock.getStocks().subscribe((s) => (this.stocks = s));
  }

  onPrimaryAction(): void {
    /* TODO: réception marchandise / ajustement stock */
  }

  healthLabel(h: StockHealth): string {
    const map: Record<StockHealth, string> = {
      ok: 'OK',
      low: 'Bas',
      critical: 'Critique',
    };
    return map[h];
  }

  healthClass(h: StockHealth): string {
    switch (h) {
      case 'ok':
        return 'badge-success';
      case 'low':
        return 'badge-warning';
      case 'critical':
        return 'badge-danger';
      default:
        return 'badge-light';
    }
  }
}
