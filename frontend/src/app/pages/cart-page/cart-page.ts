import { CurrencyPipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { MinOrderBannerComponent } from '../../components/min-order-banner/min-order-banner';
import { AuthService } from '../../core/auth.service';
import { Cart, CartItem } from '../../core/cart.models';
import { CartService } from '../../core/cart.service';
import { WhatsAppOrderService } from '../../core/whatsapp-order.service';

@Component({
  selector: 'app-cart-page',
  imports: [CurrencyPipe, FormsModule, RouterLink, MinOrderBannerComponent],
  templateUrl: './cart-page.html',
  styleUrl: './cart-page.scss',
})
export class CartPage {
  private readonly cartService = inject(CartService);
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);
  private readonly whatsappOrders = inject(WhatsAppOrderService);

  readonly cart = this.cartService.cart;
  readonly loading = signal(true);
  readonly sending = signal(false);
  readonly message = signal('');
  readonly whatsappUrl = signal('');
  customerName = '';
  whatsapp = '';
  cep = '';
  street = '';
  number = '';
  district = '';
  city = 'Manaus';
  state = 'AM';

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
    if (!cart.minOrderReached || this.sending()) {
      return;
    }
    this.message.set('');
    this.whatsappUrl.set('');
    this.sending.set(true);
    const hasAddress = !!(this.cep || this.street || this.number || this.district);
    this.whatsappOrders.send({
      customerName: this.customerName || undefined,
      whatsapp: this.whatsapp || undefined,
      address: hasAddress
        ? {
            cep: this.cep,
            street: this.street,
            number: this.number,
            district: this.district,
            city: this.city,
            state: this.state,
          }
        : undefined,
    }).subscribe({
      next: (order) => {
        this.sending.set(false);
        this.whatsappUrl.set(order.whatsappUrl);
        this.cartService.load().subscribe();
        window.open(order.whatsappUrl, '_blank', 'noopener');
      },
      error: (error: HttpErrorResponse) => {
        this.sending.set(false);
        this.message.set(error.error?.message ?? 'Não foi possível enviar o pedido pelo WhatsApp.');
      },
    });
  }
}
