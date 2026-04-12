import { Component, OnInit } from '@angular/core';
import { Product, ProductStatus } from '../../core/models/product.model';
import { FlashdropMockService } from '../../core/services/flashdrop-mock.service';

@Component({
  selector: 'app-produits-page',
  templateUrl: './produits-page.component.html',
  styleUrls: ['./produits-page.component.scss'],
})
export class ProduitsPageComponent implements OnInit {
  products: Product[] = [];

  constructor(private mock: FlashdropMockService) {}

  ngOnInit(): void {
    this.mock.getProducts().subscribe((p) => (this.products = p));
  }

  onPrimaryAction(): void {
    /* TODO: ouvrir formulaire création produit (API Produit) */
  }

  statusLabel(s: ProductStatus): string {
    const map: Record<ProductStatus, string> = {
      active: 'Actif',
      draft: 'Brouillon',
      archived: 'Archivé',
      out_of_stock: 'Rupture',
    };
    return map[s];
  }

  statusClass(s: ProductStatus): string {
    switch (s) {
      case 'active':
        return 'badge-success';
      case 'draft':
        return 'badge-secondary';
      case 'archived':
        return 'badge-light text-dark';
      case 'out_of_stock':
        return 'badge-warning';
      default:
        return 'badge-light';
    }
  }
}
