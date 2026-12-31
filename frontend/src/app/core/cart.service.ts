import { HttpClient } from '@angular/common/http';
import { Injectable, inject, signal } from '@angular/core';
import { Observable, tap } from 'rxjs';
import { Cart } from './cart.models';

@Injectable({ providedIn: 'root' })
export class CartService {
  private readonly http = inject(HttpClient);
  readonly cart = signal<Cart | null>(null);

  load(): Observable<Cart> {
    return this.http.get<Cart>('/api/cart').pipe(tap((cart) => this.cart.set(cart)));
  }

  addItem(variantId: string, quantity: number): Observable<Cart> {
    return this.http.post<Cart>('/api/cart/items', { variantId, quantity })
      .pipe(tap((cart) => this.cart.set(cart)));
  }

  updateItem(itemId: string, quantity: number): Observable<Cart> {
    return this.http.patch<Cart>(`/api/cart/items/${itemId}`, { quantity })
      .pipe(tap((cart) => this.cart.set(cart)));
  }

  removeItem(itemId: string): Observable<Cart> {
    return this.http.delete<Cart>(`/api/cart/items/${itemId}`)
      .pipe(tap((cart) => this.cart.set(cart)));
  }

  checkout(): Observable<unknown> {
    return this.http.post('/api/checkout', {});
  }

  sendWhatsApp(): Observable<unknown> {
    return this.http.post('/api/orders/whatsapp', {});
  }
}
