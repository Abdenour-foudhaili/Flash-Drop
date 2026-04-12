import { Component, OnDestroy, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { HttpClient } from '@angular/common/http';
import { Subscription } from 'rxjs';
import { CatalogProduct, CatalogProductFilter, FlashSaleStatus } from '../../data-access/catalog-product.model';
import { CatalogProductService } from '../../data-access/catalog-product.service';

@Component({
  selector: 'app-product-list',
  templateUrl: './product-list.component.html',
  styleUrls: ['./product-list.component.css'],
})
export class ProductListComponent implements OnInit, OnDestroy {
  products: CatalogProduct[] = [];
  filteredProducts: CatalogProduct[] = [];
  pagedProducts: CatalogProduct[] = [];
  categories: string[] = [];
  pageSizeOptions = [5, 10, 20];

  currentPage = 1;
  pageSize = 5;
  totalPages = 1;

  sortField: 'name' | 'category' | 'price' | 'discountPercentage' | 'stock' = 'name';
  sortDirection: 'asc' | 'desc' = 'asc';

  filter: CatalogProductFilter = {
    search: '',
    category: 'All',
    availability: 'All',
    minStock: null,
  };

  private subscription?: Subscription;
  private initializedFromUrl = false;

  constructor(
    private readonly productService: CatalogProductService,
    private readonly route: ActivatedRoute,
    private readonly router: Router,
    private readonly http: HttpClient
  ) {}

  ngOnInit(): void {
    this.restoreStateFromQueryParams();

    // Direct HTTP call to bypass BehaviorSubject caching
    this.http.get<CatalogProduct[]>('/products').subscribe({
      next: (products) => {
        this.products = products;
        this.categories = ['All'].concat(Array.from(new Set(products.map((item) => item.category))));

        if (this.categories.indexOf(this.filter.category) === -1) {
          this.filter.category = 'All';
        }

        this.applyFilters(!this.initializedFromUrl);
        this.initializedFromUrl = true;
      },
      error: (err) => {
        console.error('Failed to load products:', err);
        this.products = [];
      }
    });
  }

  ngOnDestroy(): void {
    if (this.subscription) {
      this.subscription.unsubscribe();
    }
  }

  applyFilters(resetPage = true): void {
    const search = this.filter.search.trim().toLowerCase();

    const filteredProducts = this.products.filter((product) => {
      const matchesSearch =
        !search ||
        [product.name || '', product.description || '', product.category || ''].some((field) =>
          String(field).toLowerCase().includes(search)
        );

      const matchesCategory = this.filter.category === 'All' || product.category === this.filter.category;

      const matchesAvailability =
        this.filter.availability === 'All' || product.availability === this.filter.availability;

      const matchesMinStock = this.filter.minStock === null || product.stock >= this.filter.minStock;

      return matchesSearch && matchesCategory && matchesAvailability && matchesMinStock;
    });

    this.filteredProducts = this.sortProducts(filteredProducts);

    if (resetPage) {
      this.currentPage = 1;
    }

    this.updatePagedProducts();
  }

  setSort(field: 'name' | 'category' | 'price' | 'discountPercentage' | 'stock'): void {
    if (this.sortField === field) {
      this.sortDirection = this.sortDirection === 'asc' ? 'desc' : 'asc';
    } else {
      this.sortField = field;
      this.sortDirection = 'asc';
    }

    this.filteredProducts = this.sortProducts(this.filteredProducts);
    this.updatePagedProducts();
  }

  previousPage(): void {
    if (this.currentPage <= 1) {
      return;
    }

    this.currentPage -= 1;
    this.updatePagedProducts();
  }

  nextPage(): void {
    if (this.currentPage >= this.totalPages) {
      return;
    }

    this.currentPage += 1;
    this.updatePagedProducts();
  }

  goToPage(page: number): void {
    if (page < 1 || page > this.totalPages) {
      return;
    }

    this.currentPage = page;
    this.updatePagedProducts();
  }

  onPageSizeChange(): void {
    this.currentPage = 1;
    this.updatePagedProducts();
  }

  get pageNumbers(): number[] {
    return Array.from({ length: this.totalPages }, (_, index) => index + 1);
  }

  getSortIndicator(field: 'name' | 'category' | 'price' | 'discountPercentage' | 'stock'): string {
    if (this.sortField !== field) {
      return '↕';
    }

    return this.sortDirection === 'asc' ? '↑' : '↓';
  }

  getProductStatusClass(status?: string): string {
    switch (status) {
      case 'ACTIVE': return 'status-active';
      case 'FLASH_SALE': return 'status-flash';
      case 'OUT_OF_STOCK': return 'status-out';
      case 'EXPIRED': return 'status-expired';
      case 'DRAFT': return 'status-draft';
      case 'ARCHIVED': return 'status-archived';
      default: return 'status-active';
    }
  }

  /**
   * Get CSS class for flash sale status badge
   * Business Rules:
   * - NOT_STARTED: gray badge
   * - ACTIVE: green badge
   * - EXPIRED: red badge
   * - OUT_OF_STOCK: orange badge
   */
  /**
   * Compute flash sale status dynamically from dates and stock
   * Mirrors backend logic in Product.checkFlashSaleStatus()
   */
  computeFlashStatus(product: CatalogProduct): FlashSaleStatus {
    if (!product.stock || product.stock <= 0) return 'OUT_OF_STOCK';
    if (!product.flashStartDate || !product.flashEndDate) return 'N/A' as any;

    const now = new Date();
    const start = new Date(product.flashStartDate);
    const end = new Date(product.flashEndDate);

    if (now < start) return 'NOT_STARTED';
    if (now > end) return 'EXPIRED';
    return 'ACTIVE';
  }

  /**
   * Get CSS class for flash sale status badge
   */
  getFlashStatusClass(status?: string): string {
    switch (status) {
      case 'NOT_STARTED': return 'flash-status-not-started';
      case 'ACTIVE': return 'flash-status-active';
      case 'EXPIRED': return 'flash-status-expired';
      case 'OUT_OF_STOCK': return 'flash-status-out';
      default: return 'flash-status-none';
    }
  }

  /**
   * Format flash status for display
   */
  formatFlashStatus(status?: string): string {
    if (!status || status === 'N/A') return '-';
    return status.replace(/_/g, ' ');
  }

  createProduct(): void {
    this.router.navigate(['/produits/new']);
  }

  viewDetails(productId: number): void {
    this.router.navigate(['/produits', productId]);
  }

  editProduct(productId: number): void {
    this.router.navigate(['/produits', productId, 'edit']);
  }

  deleteProduct(productId: number): void {
    var shouldDelete = window.confirm('Delete this product? This action cannot be undone.');

    if (shouldDelete) {
      this.productService.deleteProduct(productId).subscribe();
    }
  }

  decreaseStock(product: CatalogProduct): void {
    if (product.stock <= 1) {
      return;
    }

    this.productService.updateStock(product.id, product.stock - 1).subscribe();
  }

  increaseStock(product: CatalogProduct): void {
    this.productService.updateStock(product.id, product.stock + 1).subscribe();
  }

  resetFilters(): void {
    this.filter = {
      search: '',
      category: 'All',
      availability: 'All',
      minStock: null,
    };
    this.sortField = 'name';
    this.sortDirection = 'asc';
    this.currentPage = 1;
    this.pageSize = this.pageSizeOptions[0];
    this.applyFilters(false);
  }

  private sortProducts(products: CatalogProduct[]): CatalogProduct[] {
    const direction = this.sortDirection === 'asc' ? 1 : -1;

    return products.slice().sort((left, right) => {
      const leftValue = this.getSortValue(left, this.sortField);
      const rightValue = this.getSortValue(right, this.sortField);

      if (leftValue < rightValue) {
        return -1 * direction;
      }

      if (leftValue > rightValue) {
        return 1 * direction;
      }

      return 0;
    });
  }

  private getSortValue(
    product: CatalogProduct,
    field: 'name' | 'category' | 'price' | 'discountPercentage' | 'stock'
  ): string | number {
    switch (field) {
      case 'price':
        return Number(product.price || 0);
      case 'discountPercentage':
        return Number(product.discountPercentage || 0);
      case 'stock':
        return Number(product.stock || 0);
      case 'category':
        return String(product.category || '').toLowerCase();
      case 'name':
      default:
        return String(product.name || '').toLowerCase();
    }
  }

  private updatePagedProducts(): void {
    this.totalPages = Math.max(1, Math.ceil(this.filteredProducts.length / this.pageSize));

    if (this.currentPage > this.totalPages) {
      this.currentPage = this.totalPages;
    }

    const start = (this.currentPage - 1) * this.pageSize;
    const end = start + this.pageSize;
    this.pagedProducts = this.filteredProducts.slice(start, end);

    if (this.initializedFromUrl) {
      this.syncQueryParams();
    }
  }

  private restoreStateFromQueryParams(): void {
    const queryParams = this.route.snapshot.queryParamMap;

    this.filter.search = queryParams.get('search') || '';
    this.filter.category = queryParams.get('category') || 'All';

    const availability = queryParams.get('availability');
    this.filter.availability =
      availability === 'In stock' || availability === 'Out of stock' || availability === 'All'
        ? availability
        : 'All';

    const minStockRaw = queryParams.get('minStock');
    this.filter.minStock =
      minStockRaw !== null && minStockRaw !== '' && !Number.isNaN(Number(minStockRaw))
        ? Number(minStockRaw)
        : null;

    const sort = queryParams.get('sort');
    if (
      sort === 'name' ||
      sort === 'category' ||
      sort === 'price' ||
      sort === 'discountPercentage' ||
      sort === 'stock'
    ) {
      this.sortField = sort;
    }

    const direction = queryParams.get('direction');
    if (direction === 'asc' || direction === 'desc') {
      this.sortDirection = direction;
    }

    const pageRaw = Number(queryParams.get('page'));
    this.currentPage = Number.isInteger(pageRaw) && pageRaw > 0 ? pageRaw : 1;

    const pageSizeRaw = Number(queryParams.get('size'));
    this.pageSize = this.pageSizeOptions.indexOf(pageSizeRaw) >= 0 ? pageSizeRaw : this.pageSizeOptions[0];
  }

  private syncQueryParams(): void {
    this.router.navigate([], {
      relativeTo: this.route,
      replaceUrl: true,
      queryParams: {
        search: this.filter.search || null,
        category: this.filter.category !== 'All' ? this.filter.category : null,
        availability: this.filter.availability !== 'All' ? this.filter.availability : null,
        minStock: this.filter.minStock,
        sort: this.sortField !== 'name' ? this.sortField : null,
        direction: this.sortDirection !== 'asc' ? this.sortDirection : null,
        page: this.currentPage !== 1 ? this.currentPage : null,
        size: this.pageSize !== this.pageSizeOptions[0] ? this.pageSize : null,
      },
    });
  }
}
