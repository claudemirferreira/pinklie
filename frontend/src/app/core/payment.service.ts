import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { OrderPaymentView, Payment } from './payment.models';

@Injectable({ providedIn: 'root' })
export class PaymentService {
  private readonly http = inject(HttpClient);

  getOrder(orderNumber: string) {
    return this.http.get<OrderPaymentView>(`/api/orders/${orderNumber}`);
  }

  pay(orderNumber: string, method: string, cardToken?: string, paymentMethodId?: string) {
    return this.http.post<Payment>('/api/payments', {
      orderNumber,
      method,
      cardToken,
      paymentMethodId,
      installments: 1,
    });
  }
}
