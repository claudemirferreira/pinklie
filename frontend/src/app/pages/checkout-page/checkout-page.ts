import { CurrencyPipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { AddressFormComponent } from '../../components/address-form/address-form';
import { ShippingOptionComponent } from '../../components/shipping-option/shipping-option';
import { AuthService } from '../../core/auth.service';
import { AddressPayload, ShippingQuote } from '../../core/checkout.models';
import { CheckoutApi } from '../../core/checkout.service';
import { CartService } from '../../core/cart.service';

@Component({
  selector: 'app-checkout-page',
  imports: [CurrencyPipe, RouterLink, AddressFormComponent, ShippingOptionComponent],
  templateUrl: './checkout-page.html',
  styleUrl: './checkout-page.scss',
})
export class CheckoutPage {
  private readonly auth = inject(AuthService);
  private readonly cartService = inject(CartService);
  private readonly checkoutApi = inject(CheckoutApi);
  private readonly router = inject(Router);

  readonly user = this.auth.user;
  readonly cart = this.cartService.cart;
  readonly quote = signal<ShippingQuote | null>(null);
  readonly address = signal<AddressPayload | null>(null);
  readonly message = signal('');
  readonly whatsappHint = signal(false);
  readonly submitting = signal(false);

  constructor() {
    this.cartService.load().subscribe({
      error: () => this.message.set('Não foi possível carregar a sacola.'),
    });
  }

  calculateShipping(address: AddressPayload): void {
    this.message.set('');
    this.whatsappHint.set(false);
    this.quote.set(null);
    this.checkoutApi.quote(address.cep, address.city, address.state).subscribe({
      next: (quote) => {
        this.address.set(address);
        this.quote.set(quote);
      },
      error: (error: HttpErrorResponse) => {
        if (error.status === 422) {
          this.whatsappHint.set(true);
          this.message.set(error.error?.message ?? 'No MVP a entrega é somente em Manaus.');
          return;
        }
        this.message.set(error.error?.message ?? 'Não foi possível calcular o frete.');
      },
    });
  }

  confirm(): void {
    const address = this.address();
    const quote = this.quote();
    if (!address || !quote || this.submitting()) {
      return;
    }
    this.submitting.set(true);
    this.message.set('');
    this.checkoutApi.saveAddress(address).subscribe({
      next: (saved) => {
        this.checkoutApi.placeOrder(saved.id).subscribe({
          next: (order) => {
            this.cartService.load().subscribe();
            void this.router.navigate(['/pedido', order.orderNumber, 'pagamento']);
          },
          error: (error: HttpErrorResponse) => {
            this.submitting.set(false);
            this.message.set(error.error?.message ?? 'Não foi possível criar o pedido.');
            this.cartService.load().subscribe();
          },
        });
      },
      error: (error: HttpErrorResponse) => {
        this.submitting.set(false);
        if (error.status === 422) {
          this.whatsappHint.set(true);
        }
        this.message.set(error.error?.message ?? 'Não foi possível salvar o endereço.');
      },
    });
  }
}
