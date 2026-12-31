import { CurrencyPipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { MinOrderBannerComponent } from '../../components/min-order-banner/min-order-banner';
import { AuthService } from '../../core/auth.service';
import { Cart, CartItem } from '../../core/cart.models';
import { CartService } from '../../core/cart.service';

@Component({
  selector: 'app-cart-page',
  imports: [CurrencyPipe, RouterLink, MinOrderBannerComponent],
  templateUrl: './cart-page.html',
  styleUrl: './cart-page.scss',
})
export class CartPage {
  private readonly cartService = inject(CartService);
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);

  readonly cart = this.cartService.cart;
  readonly loading = signal(true);
  readonly message = signal('');

  constructor() {
    this.cartService.load().subscribe({
      next: () => this.loading.set(false),
      error: () => {
        this.loading.set(false);
        this.message.set('Não foi possível carregar a sacola.');
      },
    });
  }

  changeQuantity(item: CartItem, quantity: number): void {
    this.message.set('');
    this.cartService.updateItem(item.id, quantity).subscribe({
      error: (error: HttpErrorResponse) => {
        this.message.set(error.error?.message ?? 'Não foi possível atualizar a quantidade.');
        this.cartService.load().subscribe();
      },
    });
  }

  remove(item: CartItem): void {
    this.message.set('');
    this.cartService.removeItem(item.id).subscribe({
      error: () => this.message.set('Não foi possível remover o item.'),
    });
  }

  closeOnSite(cart: Cart): void {
    if (!cart.minOrderReached) {
      return;
    }
    if (!this.auth.isLoggedIn()) {
      void this.router.navigate(['/entrar']);
      return;
    }
    void this.router.navigate(['/checkout']);
  }

  closeOnWhatsApp(cart: Cart): void {
    if (!cart.minOrderReached) {
      return;
    }
    this.message.set('O envio pelo WhatsApp entra na próxima etapa do pedido.');
  }
}
