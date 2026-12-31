import { CurrencyPipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { ProductGalleryComponent } from '../../components/product-gallery/product-gallery';
import { VariantPickerComponent } from '../../components/variant-picker/variant-picker';
import { ProductDetail, ProductVariant } from '../../core/catalog.models';
import { CatalogService } from '../../core/catalog.service';

@Component({
  selector: 'app-product-page',
  imports: [CurrencyPipe, RouterLink, ProductGalleryComponent, VariantPickerComponent],
  templateUrl: './product-page.html',
  styleUrl: './product-page.scss',
})
export class ProductPage {
  private readonly catalog = inject(CatalogService);
  private readonly route = inject(ActivatedRoute);

  readonly product = signal<ProductDetail | null>(null);
  readonly notFound = signal(false);
  readonly loading = signal(true);

  constructor() {
    this.route.paramMap.subscribe((params) => {
      const slug = params.get('slug') ?? '';
      this.loading.set(true);
      this.notFound.set(false);
      this.catalog.getBySlug(slug).subscribe({
        next: (product) => {
          this.product.set(product);
          this.loading.set(false);
        },
        error: (error: HttpErrorResponse) => {
          this.product.set(null);
          this.notFound.set(error.status === 404);
          this.loading.set(false);
        },
      });
    });
  }

  addToCart(event: { variant: ProductVariant; quantity: number }): void {
    const product = this.product();
    if (!product) {
      return;
    }
    const key = 'pinklie.cart';
    const current = JSON.parse(localStorage.getItem(key) ?? '[]') as Array<Record<string, unknown>>;
    current.push({
      productId: product.id,
      slug: product.slug,
      name: product.name,
      variantId: event.variant.id,
      sku: event.variant.sku,
      color: event.variant.color,
      size: event.variant.size,
      quantity: event.quantity,
      wholesalePrice: product.wholesalePrice,
    });
    localStorage.setItem(key, JSON.stringify(current));
  }
}
