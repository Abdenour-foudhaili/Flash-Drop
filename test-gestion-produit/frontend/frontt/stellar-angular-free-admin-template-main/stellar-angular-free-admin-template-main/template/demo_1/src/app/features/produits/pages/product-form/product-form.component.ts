import { Component, OnInit } from '@angular/core';
import {
  AbstractControl,
  FormBuilder,
  ValidationErrors,
  ValidatorFn,
  Validators,
} from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { CatalogProduct, CatalogProductUpsert, FlashSaleStatus } from '../../data-access/catalog-product.model';
import { CatalogProductService } from '../../data-access/catalog-product.service';

@Component({
  selector: 'app-product-form',
  templateUrl: './product-form.component.html',
  styleUrls: ['./product-form.component.css'],
})
export class ProductFormComponent implements OnInit {
  readonly categories = ['Electronics', 'Fashion', 'Home', 'Beauty', 'Sports', 'Other'];
  readonly maxImages = 8;
  readonly maxImageSizeMb = 5;

  imagePreviews: string[] = [];
  isEditMode = false;
  editingProduct?: CatalogProduct;
  imageError = '';
  apiError = '';
  submitted = false;
  flashStatus: FlashSaleStatus | 'N/A' = 'N/A';

  readonly productForm;

  constructor(
    private readonly fb: FormBuilder,
    private readonly route: ActivatedRoute,
    private readonly router: Router,
    private readonly productService: CatalogProductService
  ) {
    this.productForm = this.fb.group(
      {
        name: ['', [Validators.required, Validators.minLength(2), Validators.maxLength(120)]],
        description: [
          '',
          [Validators.required, Validators.minLength(5), Validators.maxLength(1500)],
        ],
        price: [0, [Validators.required, Validators.min(0.01)]],
        stock: [1, [Validators.required, Validators.min(1)]],
        category: ['Other', [Validators.required]],
        discountPercentage: [0, [Validators.required, Validators.min(0), Validators.max(100)]],
        startDate: ['', [Validators.required]],
        endDate: ['', [Validators.required]],
      },
      { validators: this.dateRangeValidator() }
    );
  }

  ngOnInit(): void {
    const idParam = this.route.snapshot.paramMap.get('id');

    // Recalculate flash status on every form change
    this.productForm.valueChanges.subscribe(() => this.updateFlashStatus());

    if (idParam) {
      this.isEditMode = true;
      this.productService.getProductById(Number(idParam)).subscribe({
        next: (product) => {
          this.editingProduct = product;
          this.imagePreviews = (product.images || []).slice();
          this.productForm.patchValue({
            name: product.name,
            description: product.description,
            price: product.price,
            stock: product.stock,
            category: product.category,
            discountPercentage: product.discountPercentage,
            startDate: this.toInputDate(product.flashStartDate || ''),
            endDate: this.toInputDate(product.flashEndDate || ''),
          });
        },
        error: () => this.router.navigate(['/produits']),
      });
    }
  }

  updateFlashStatus(): void {
    const stock = Number(this.productForm.get('stock')?.value);
    const startDate = this.productForm.get('startDate')?.value;
    const endDate = this.productForm.get('endDate')?.value;

    if (!startDate || !endDate) {
      this.flashStatus = 'N/A';
      return;
    }

    if (stock <= 0) {
      this.flashStatus = 'OUT_OF_STOCK';
      return;
    }

    const now = new Date();
    const start = new Date(startDate);
    const end = new Date(endDate);

    if (now < start) {
      this.flashStatus = 'NOT_STARTED';
    } else if (now > end) {
      this.flashStatus = 'EXPIRED';
    } else {
      this.flashStatus = 'ACTIVE';
    }
  }

  getFlashStatusClass(): string {
    switch (this.flashStatus) {
      case 'ACTIVE':      return 'flash-badge active';
      case 'NOT_STARTED': return 'flash-badge not-started';
      case 'EXPIRED':     return 'flash-badge expired';
      case 'OUT_OF_STOCK':return 'flash-badge out-of-stock';
      default:            return 'flash-badge none';
    }
  }

  getFlashStatusLabel(): string {
    if (this.flashStatus === 'N/A') return '—';
    return this.flashStatus.replace(/_/g, ' ');
  }

  onImagesSelected(event: Event): void {
    this.imageError = '';
    const input = event.target as HTMLInputElement;

    if (!input.files || !input.files.length) {
      return;
    }

    const files = Array.prototype.slice.call(input.files) as File[];

    if (this.imagePreviews.length + files.length > this.maxImages) {
      this.imageError = `Maximum ${this.maxImages} images allowed.`;
      return;
    }

    const invalidType = files.find((file) => !file.type.startsWith('image/'));
    if (invalidType) {
      this.imageError = 'Only image files are allowed.';
      return;
    }

    const invalidSize = files.find((file) => file.size > this.maxImageSizeMb * 1024 * 1024);
    if (invalidSize) {
      this.imageError = `Each image must be <= ${this.maxImageSizeMb}MB.`;
      return;
    }

    var pending = files.length;
    const base64Images: string[] = [];

    files.forEach((file) => {
      this.readFileAsDataUrl(file)
        .then((value) => {
          base64Images.push(value);
        })
        .catch(() => {
          this.imageError = 'Failed to read one of the image files.';
        })
        .finally(() => {
          pending -= 1;
          if (pending === 0) {
            this.imagePreviews = this.imagePreviews.concat(base64Images);
            input.value = '';
          }
        });
    });
  }

  removeImage(index: number): void {
    this.imagePreviews = this.imagePreviews.filter((_, i) => i !== index);
    this.validateImages();
  }

  save(): void {
    this.submitted = true;
    this.apiError = '';

    this.productForm
      .get('name')
      ?.setValue(String(this.productForm.get('name')?.value || '').trim());
    this.productForm
      .get('description')
      ?.setValue(String(this.productForm.get('description')?.value || '').trim());

    if (this.productForm.invalid) {
      this.productForm.markAllAsTouched();
      return;
    }

    if (!this.validateImages()) {
      return;
    }

    const value = this.productForm.getRawValue();

    const payload: CatalogProductUpsert = {
      name: value.name || '',
      description: value.description || '',
      price: Number(value.price || 0),
      stock: Number(value.stock || 0),
      category: value.category || 'Other',
      discountPercentage: Number(value.discountPercentage || 0),
      flashStartDate: value.startDate ? this.toIsoDate(value.startDate) : undefined,
      flashEndDate: value.endDate ? this.toIsoDate(value.endDate) : undefined,
      images: this.imagePreviews,
    };

    if (this.isEditMode && this.editingProduct) {
      this.productService.updateProduct(this.editingProduct.id, payload).subscribe({
        next: () => this.router.navigate(['/produits']),
        error: (error) => (this.apiError = this.extractApiError(error)),
      });
    } else {
      this.productService.createProduct(payload).subscribe({
        next: () => this.router.navigate(['/produits']),
        error: (error) => (this.apiError = this.extractApiError(error)),
      });
    }
  }

  cancel(): void {
    this.router.navigate(['/produits']);
  }

  private readFileAsDataUrl(file: File): Promise<string> {
    return new Promise((resolve, reject) => {
      const reader = new FileReader();
      reader.onload = () => resolve(String(reader.result));
      reader.onerror = () => reject(new Error('Failed to read file.'));
      reader.readAsDataURL(file);
    });
  }

  private toInputDate(isoDate: string): string {
    return isoDate ? isoDate.slice(0, 10) : '';
  }

  private toIsoDate(value: string): string {
    return value ? new Date(value).toISOString() : new Date().toISOString();
  }

  private validateImages(): boolean {
    if (!this.imagePreviews.length) {
      this.imageError = 'At least one image is required.';
      return false;
    }

    if (this.imagePreviews.length > this.maxImages) {
      this.imageError = `Maximum ${this.maxImages} images allowed.`;
      return false;
    }

    this.imageError = '';
    return true;
  }

  private dateRangeValidator(): ValidatorFn {
    return (control: AbstractControl): ValidationErrors | null => {
      const startDate = control.get('startDate')?.value;
      const endDate = control.get('endDate')?.value;

      if (!startDate || !endDate) {
        return null;
      }

      return new Date(startDate) <= new Date(endDate) ? null : { dateRange: true };
    };
  }

  private extractApiError(error: any): string {
    const fieldErrors = error && error.error && error.error.fieldErrors;
    if (fieldErrors && typeof fieldErrors === 'object') {
      const messages = Object.values(fieldErrors).map((value) => String(value));
      if (messages.length) {
        return messages.join(' | ');
      }
    }

    if (error && error.error && error.error.message) {
      return String(error.error.message);
    }

    return 'Unable to save product. Please verify all fields.';
  }
}
