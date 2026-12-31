import { Component, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { AuthService } from '../../core/auth.service';
import { CartService } from '../../core/cart.service';

@Component({
  selector: 'app-checkout-page',
  imports: [RouterLink],
  templateUrl: './checkout-page.html',
})
export class CheckoutPage {
  private readonly auth = inject(AuthService);
  private readonly cartService = inject(CartService);

  readonly user = this.auth.user;
  readonly cart = this.cartService.cart;
  readonly allowed = signal(false);
  readonly message = signal('');

  constructor() {
    this.cartService.load().subscribe({
      next: () => {
        this.cartService.checkout().subscribe({
          next: () => this.allowed.set(true),
          error: () => this.message.set('Ainda não é possível avançar no checkout.'),
        });
      },
    });
  }
}
