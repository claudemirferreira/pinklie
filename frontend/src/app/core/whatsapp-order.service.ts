import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { WhatsAppOrderRequest, WhatsAppOrderResponse } from './whatsapp-order.models';

@Injectable({ providedIn: 'root' })
export class WhatsAppOrderService {
  private readonly http = inject(HttpClient);

  send(payload: WhatsAppOrderRequest): Observable<WhatsAppOrderResponse> {
    return this.http.post<WhatsAppOrderResponse>('/api/orders/whatsapp', payload);
  }
}
