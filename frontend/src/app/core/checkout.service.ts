import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Address, AddressPayload, CheckoutResult, ShippingQuote } from './checkout.models';

@Injectable({ providedIn: 'root' })
export class CheckoutApi {
  private readonly http = inject(HttpClient);

  quote(cep: string, city: string, state: string) {
    return this.http.post<ShippingQuote>('/api/shipping/quote', { cep, city, state });
  }

  saveAddress(payload: AddressPayload) {
    return this.http.post<Address>('/api/addresses', payload);
  }

  placeOrder(addressId: string) {
    return this.http.post<CheckoutResult>('/api/checkout', { addressId });
  }
}
