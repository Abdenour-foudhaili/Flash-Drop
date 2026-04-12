import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { CatalogProduct } from '../../data-access/catalog-product.model';
import { CatalogProductService } from '../../data-access/catalog-product.service';

@Component({
  selector: 'app-product-details',
  templateUrl: './product-details.component.html',
  styleUrls: ['./product-details.component.css'],
})
export class ProductDetailsComponent implements OnInit {
  product?: CatalogProduct;

  constructor(
    private readonly route: ActivatedRoute,
    private readonly router: Router,
    private readonly productService: CatalogProductService
  ) {}

  ngOnInit(): void {
    const id = Number(this.route.snapshot.paramMap.get('id'));
    this.productService.getProductById(id).subscribe({
      next: (product) => (this.product = product),
      error: () => (this.product = undefined),
    });
  }

  backToList(): void {
    this.router.navigate(['/produits']);
  }

  edit(): void {
    if (this.product) {
      this.router.navigate(['/produits', this.product.id, 'edit']);
    }
  }
}
