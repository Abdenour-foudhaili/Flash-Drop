import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { BehaviorSubject, Observable } from 'rxjs';
import { map, tap } from 'rxjs/operators';
import { environment } from '../../../../environments/environment';
import {
  CatalogProduct,
  CatalogProductPageQuery,
  CatalogProductPageResponse,
  CatalogProductUpsert,
  ProductAvailability,
} from './catalog-product.model';

@Injectable({
  providedIn: 'root',
})
export class CatalogProductService {
  private readonly apiUrl = `${environment.apiGatewayBaseUrl}/products`;
  private readonly productsSubject = new BehaviorSubject<CatalogProduct[]>([]);

  readonly products$: Observable<CatalogProduct[]> = this.productsSubject.asObservable();

  constructor(private readonly http: HttpClient) {
    // Don't auto-load to avoid caching empty array when proxy isn't ready
  }

  refreshProducts(): void {
    this.http.get<CatalogProduct[]>(this.apiUrl).subscribe({
      next: (products) => this.productsSubject.next(this.normalizeProducts(products)),
      error: () => this.productsSubject.next([]),
    });
  }

  getProductsSnapshot(): CatalogProduct[] {
    return this.productsSubject.value;
  }

  getProductsPage(query: CatalogProductPageQuery): Observable<CatalogProductPageResponse> {
    const params = new HttpParams()
      .set('page', String(query.page))
      .set('size', String(query.size))
      .set('sortBy', query.sortBy)
      .set('direction', query.direction);

    return this.http.get<CatalogProductPageResponse>(`${this.apiUrl}/paged`, { params }).pipe(
      map((response) => ({
        ...response,
        content: this.normalizeProducts(response.content || []),
      }))
    );
  }

  getProductById(id: number): Observable<CatalogProduct> {
    return this.http
      .get<CatalogProduct>(`${this.apiUrl}/${id}`)
      .pipe(map((product) => this.normalizeProduct(product)));
  }

  createProduct(payload: CatalogProductUpsert): Observable<CatalogProduct> {
    const requestPayload: any = {
      name: payload.name,
      description: payload.description,
      price: payload.price,
      stock: payload.stock,
      category: payload.category,
      discountPercentage: payload.discountPercentage || 0,
      images: payload.images && payload.images.length > 0 ? payload.images : ['http://example.com/default.jpg'],
    };
    if (payload.flashStartDate) requestPayload.flashStartDate = payload.flashStartDate;
    if (payload.flashEndDate)   requestPayload.flashEndDate   = payload.flashEndDate;

    return this.http.post<CatalogProduct>(this.apiUrl, requestPayload).pipe(
      map((product) => this.normalizeProduct(product)),
      tap(() => this.refreshProducts())
    );
  }

  updateProduct(id: number, payload: CatalogProductUpsert): Observable<CatalogProduct> {
    const requestPayload: any = {
      name: payload.name,
      description: payload.description,
      price: payload.price,
      stock: payload.stock,
      category: payload.category,
      discountPercentage: payload.discountPercentage || 0,
      images: payload.images && payload.images.length > 0 ? payload.images : ['http://example.com/default.jpg'],
    };
    if (payload.flashStartDate) requestPayload.flashStartDate = payload.flashStartDate;
    if (payload.flashEndDate)   requestPayload.flashEndDate   = payload.flashEndDate;

    return this.http.put<CatalogProduct>(`${this.apiUrl}/${id}`, requestPayload).pipe(
      map((product) => this.normalizeProduct(product)),
      tap(() => this.refreshProducts())
    );
  }

  deleteProduct(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`).pipe(tap(() => this.refreshProducts()));
  }

  updateStock(id: number, stock: number): Observable<CatalogProduct> {
    return this.http
      .patch<CatalogProduct>(`${this.apiUrl}/${id}/stock`, { stock })
      .pipe(
        map((product) => this.normalizeProduct(product)),
        tap(() => this.refreshProducts())
      );
  }

  private normalizeProducts(products: CatalogProduct[]): CatalogProduct[] {
    return (products || []).map((product) => this.normalizeProduct(product));
  }

  private normalizeProduct(product: CatalogProduct): CatalogProduct {
    const images = Array.isArray(product.images)
      ? product.images.filter((image) => typeof image === 'string' && image.trim().length > 0)
      : [];

    var normalizedImages: string[] = [];
    if (images.length > 0) {
      normalizedImages = images;
    } else if (product.imageUrl && product.imageUrl.trim().length > 0) {
      normalizedImages = [product.imageUrl];
    }

    const category = product.category && product.category.trim().length > 0 ? product.category : 'Other';

    const stock = Number((product as any).stock || 0);
    const discountPercentage = Number((product as any).discountPercentage || 0);
    const finalPrice = product.finalPrice ? Number(product.finalPrice) : undefined;
    const availability: ProductAvailability = stock > 0 ? 'In stock' : 'Out of stock';

    return {
      ...product,
      category,
      images: normalizedImages,
      stock,
      discountPercentage,
      finalPrice,
      availability,
      // Preserve backend status fields
      productStatus: product.productStatus,
      flashSaleStatus: product.flashSaleStatus,
      lowStockAlert: product.lowStockAlert,
      flashSaleActive: product.flashSaleActive,
    };
  }
}
