import { Component, OnInit } from '@angular/core';
import { ProductCatalogItem, Stock, StockRequest } from './data-access/stock.model';
import { StockService } from './data-access/stock.service';

@Component({
  selector: 'app-stocks-page',
  templateUrl: './stocks-page.component.html',
  styleUrls: ['./stocks-page.component.scss'],
})
export class StocksPageComponent implements OnInit {

  stocks: Stock[] = [];
  loading = false;
  error = '';

  showForm = false;
  editingStock: Stock | null = null;
  form: StockRequest = { nom: '', productId: 0, quantite: 0, seuilAlerte: 10 };
  productsForSelect: ProductCatalogItem[] = [];
  loadingProducts = false;

  constructor(private stockService: StockService) {}

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.loading = true;
    this.error = '';
    this.stockService.getAll().subscribe({
      next: (data) => { this.stocks = data; this.loading = false; },
      error: () => { this.error = 'Erreur lors du chargement des stocks.'; this.loading = false; }
    });
  }

  openCreate(): void {
    this.editingStock = null;
    this.form = { nom: '', productId: 0, quantite: 0, seuilAlerte: 10 };
    this.showForm = true;
    this.loadProductOptions();
  }

  openEdit(stock: Stock): void {
    this.editingStock = stock;
    this.form = { nom: stock.nom, productId: stock.productId, productName: stock.productName, quantite: stock.quantite, quantiteReservee: stock.quantiteReservee, seuilAlerte: stock.seuilAlerte };
    this.showForm = true;
    this.loadProductOptions();
  }

  loadProductOptions(): void {
    this.loadingProducts = true;
    this.stockService.getProductsForStockForm().subscribe({
      next: (data) => {
        this.productsForSelect = data || [];
        this.loadingProducts = false;
      },
      error: (err) => {
        this.productsForSelect = [];
        this.loadingProducts = false;
        const msg = err?.error?.message || err?.message;
        this.error = msg
          ? `Produits: ${msg}`
          : 'Impossible de charger la liste des produits (vérifiez que product-service tourne sur le port 8082 et la gateway sur 8081).';
      },
    });
  }

  onProductSelected(productId: number): void {
    const p = this.productsForSelect.find((x) => x.id === productId);
    this.form.productName = p ? p.name : '';
  }

  save(): void {
    if (!this.editingStock && (!this.form.productId || this.form.productId <= 0)) {
      this.error = 'Veuillez sélectionner un produit.';
      return;
    }
    if (this.editingStock) {
      this.stockService.update(this.editingStock.id, this.form).subscribe({ next: () => { this.showForm = false; this.load(); }, error: (e) => this.error = e?.error?.message || 'Erreur mise à jour.' });
    } else {
      this.stockService.create(this.form).subscribe({ next: () => { this.showForm = false; this.load(); }, error: (e) => this.error = e?.error?.message || 'Erreur création.' });
    }
  }

  delete(id: number): void {
    if (!confirm('Supprimer ce stock ?')) return;
    this.stockService.delete(id).subscribe({ next: () => this.load(), error: () => this.error = 'Erreur suppression.' });
  }

  reserve(stock: Stock): void {
    const qty = Number(prompt(`Réserver (dispo: ${stock.quantiteDisponible})`));
    if (!qty || qty <= 0) return;
    this.stockService.reserve(stock.productId, qty).subscribe({ next: () => this.load(), error: (e) => this.error = e?.error?.message || 'Erreur réservation.' });
  }

  release(stock: Stock): void {
    const qty = Number(prompt(`Libérer (réservé: ${stock.quantiteReservee})`));
    if (!qty || qty <= 0) return;
    this.stockService.release(stock.productId, qty).subscribe({ next: () => this.load(), error: (e) => this.error = e?.error?.message || 'Erreur libération.' });
  }

  statutClass(statut: string): string {
    switch (statut) {
      case 'OK': return 'badge-success';
      case 'BAS': return 'badge-warning';
      case 'RUPTURE': return 'badge-danger';
      default: return 'badge-light';
    }
  }

  cancel(): void { this.showForm = false; this.error = ''; }
}
