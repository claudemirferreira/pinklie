import { CurrencyPipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { ProductGalleryComponent } from '../../components/product-gallery/product-gallery';
import { VariantPickerComponent } from '../../components/variant-picker/variant-picker';
import { CartService } from '../../core/cart.service';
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
  private readonly cart = inject(CartService);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);

  readonly product = signal<ProductDetail | null>(null);
  readonly notFound = signal(false);
  readonly loading = signal(true);
  readonly cartError = signal('');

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
    this.cartError.set('');
    this.cart.addItem(event.variant.id, event.quantity).subscribe({
      next: () => void this.router.navigate(['/sacola']),
      error: (error: HttpErrorResponse) => {
        this.cartError.set(error.error?.message ?? 'Não foi possível adicionar a peça.');
      },
    });
  }
}
