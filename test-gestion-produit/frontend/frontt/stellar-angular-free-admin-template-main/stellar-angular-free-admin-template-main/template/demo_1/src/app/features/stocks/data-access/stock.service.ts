import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { ProductCatalogItem, Stock, StockRequest } from './stock.model';

@Injectable({ providedIn: 'root' })
export class StockService {

  private readonly apiUrl = '/api/stocks';

  constructor(private http: HttpClient) {}

  getAll(): Observable<Stock[]> {
    return this.http.get<Stock[]>(`${this.apiUrl}/all`);
  }

  /** Catalogue produits (inter-service : stock → product via Feign côté backend) */
  getProductsForStockForm(): Observable<ProductCatalogItem[]> {
    return this.http.get<ProductCatalogItem[]>(`${this.apiUrl}/form-products`);
  }

  getById(id: number): Observable<Stock> {
    return this.http.get<Stock>(`${this.apiUrl}/${id}`);
  }

  getByProductId(productId: number): Observable<Stock> {
    return this.http.get<Stock>(`${this.apiUrl}/product/${productId}`);
  }

  create(payload: StockRequest): Observable<Stock> {
    return this.http.post<Stock>(`${this.apiUrl}/create`, payload);
  }

  update(id: number, payload: StockRequest): Observable<Stock> {
    return this.http.put<Stock>(`${this.apiUrl}/update/${id}`, payload);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/delete/${id}`);
  }

  reserve(productId: number, quantite: number): Observable<Stock> {
    return this.http.post<Stock>(`${this.apiUrl}/reserve?productId=${productId}&quantite=${quantite}`, {});
  }

  release(productId: number, quantite: number): Observable<Stock> {
    return this.http.post<Stock>(`${this.apiUrl}/release?productId=${productId}&quantite=${quantite}`, {});
  }

  checkDisponibilite(productId: number, quantite: number): Observable<boolean> {
    return this.http.get<boolean>(`${this.apiUrl}/check/${productId}/${quantite}`);
  }

  getLowStock(): Observable<Stock[]> {
    return this.http.get<Stock[]>(`${this.apiUrl}/low-stock`);
  }

  getOutOfStock(): Observable<Stock[]> {
    return this.http.get<Stock[]>(`${this.apiUrl}/out-of-stock`);
  }
}
