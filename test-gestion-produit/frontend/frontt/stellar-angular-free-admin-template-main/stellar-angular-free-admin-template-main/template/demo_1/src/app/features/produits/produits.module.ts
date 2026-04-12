import { CommonModule } from '@angular/common';
import { NgModule } from '@angular/core';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';

import { ProduitsRoutingModule } from './produits-routing.module';
import { ProductDetailsComponent } from './pages/product-details/product-details.component';
import { ProductFormComponent } from './pages/product-form/product-form.component';
import { ProductListComponent } from './pages/product-list/product-list.component';

@NgModule({
  declarations: [ProductListComponent, ProductDetailsComponent, ProductFormComponent],
  imports: [CommonModule, FormsModule, ReactiveFormsModule, ProduitsRoutingModule],
})
export class ProduitsModule {}
