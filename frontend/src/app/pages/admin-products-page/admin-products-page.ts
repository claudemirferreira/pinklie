import { CurrencyPipe } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { AdminProduct } from '../../core/admin.models';
import { AdminService } from '../../core/admin.service';

@Component({
  selector: 'app-admin-products-page',
  imports: [CurrencyPipe, RouterLink],
  templateUrl: './admin-products-page.html',
  styleUrl: './admin-products-page.scss',
})
export class AdminProductsPage {
  private readonly admin = inject(AdminService);

  readonly products = signal<AdminProduct[]>([]);
  readonly message = signal('');

  constructor() {
    this.admin.products().subscribe({
      next: (products) => this.products.set(products),
      error: () => this.message.set('Não foi possível carregar os produtos.'),
    });
  }
}
