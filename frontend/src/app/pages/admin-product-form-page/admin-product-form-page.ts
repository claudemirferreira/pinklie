import { HttpErrorResponse } from '@angular/common/http';
import { ChangeDetectorRef, Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { AdminCategory, AdminProductVariant } from '../../core/admin.models';
import { AdminService } from '../../core/admin.service';

@Component({
  selector: 'app-admin-product-form-page',
  imports: [FormsModule, RouterLink],
  templateUrl: './admin-product-form-page.html',
  styleUrl: './admin-product-form-page.scss',
})
export class AdminProductFormPage {
  private readonly admin = inject(AdminService);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly cdr = inject(ChangeDetectorRef);

  readonly productId = this.route.snapshot.paramMap.get('id');
  readonly categories = signal<AdminCategory[]>([]);
  readonly images = signal<string[]>([]);
  readonly message = signal('');
  name = '';
  code = '';
  slug = '';
  description = '';
  categoryId = '';
  wholesalePrice = 0;
  active = true;
  variants: AdminProductVariant[] = [{ sku: '', color: '', size: '', stock: 0 }];
  file: File | null = null;

  constructor() {
    this.admin.categories().subscribe({
      next: (categories) => {
        this.categories.set(categories);
        if (!this.categoryId && categories[0]) {
          this.categoryId = categories[0].id;
        }
        this.cdr.detectChanges();
      },
    });
    if (this.productId) {
      this.admin.product(this.productId).subscribe({
        next: (product) => {
          this.name = product.name;
          this.code = product.code;
          this.slug = product.slug;
          this.description = product.description;
          this.categoryId = product.categoryId;
          this.wholesalePrice = product.wholesalePrice;
          this.active = product.active;
          this.variants = product.variants.map((variant) => ({ ...variant }));
          this.images.set(product.images);
          this.cdr.detectChanges();
        },
        error: () => this.message.set('Não foi possível carregar o produto.'),
      });
    }
  }

  addVariant(): void {
    this.variants = [...this.variants, { sku: '', color: '', size: '', stock: 0 }];
  }

  chooseFile(event: Event): void {
    const input = event.target as HTMLInputElement;
    this.file = input.files?.[0] ?? null;
  }

  save(): void {
    this.message.set('');
    const payload = {
      categoryId: this.categoryId,
      name: this.name,
      slug: this.slug,
      code: this.code,
      description: this.description,
      wholesalePrice: Number(this.wholesalePrice),
      active: this.active,
      variants: this.variants,
    };
    const request = this.productId
      ? this.admin.updateProduct(this.productId, payload)
      : this.admin.createProduct(payload);
    request.subscribe({
      next: (product) => {
        if (this.file) {
          this.admin.uploadImage(product.id, this.file).subscribe({
            next: () => void this.router.navigate(['/admin/produtos', product.id]),
            error: (error: HttpErrorResponse) => this.message.set(error.error?.message ?? 'Produto salvo, mas a foto falhou.'),
          });
          return;
        }
        void this.router.navigate(['/admin/produtos', product.id]);
      },
      error: (error: HttpErrorResponse) => this.message.set(error.error?.message ?? 'Não foi possível salvar o produto.'),
    });
  }

  toggleActive(): void {
    if (!this.productId) {
      return;
    }
    this.admin.setActivation(this.productId, !this.active).subscribe({
      next: (product) => {
        this.active = product.active;
        this.cdr.detectChanges();
      },
      error: (error: HttpErrorResponse) => this.message.set(error.error?.message ?? 'Não foi possível alterar a publicação.'),
    });
  }
}
