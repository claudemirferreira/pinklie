import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { AdminOrder } from './admin.models';

@Injectable({ providedIn: 'root' })
export class AdminService {
  private readonly http = inject(HttpClient);

  list(status?: string, channel?: string): Observable<AdminOrder[]> {
    const params: Record<string, string> = {};
    if (status) {
      params['status'] = status;
    }
    if (channel) {
      params['channel'] = channel;
    }
    return this.http.get<AdminOrder[]>('/api/admin/orders', { params });
  }

  get(id: string): Observable<AdminOrder> {
    return this.http.get<AdminOrder>(`/api/admin/orders/${id}`);
  }

  update(id: string, payload: { shipping?: number; paymentMethod?: string; items?: { id: string; quantity: number }[] }): Observable<AdminOrder> {
    return this.http.patch<AdminOrder>(`/api/admin/orders/${id}`, payload);
  }

  confirm(id: string, paymentAlreadyReceived: boolean, shipping: number): Observable<AdminOrder> {
    return this.http.post<AdminOrder>(`/api/admin/orders/${id}/confirm`, { paymentAlreadyReceived, shipping });
  }

  cancel(id: string): Observable<AdminOrder> {
    return this.http.post<AdminOrder>(`/api/admin/orders/${id}/cancel`, {});
  }
}
