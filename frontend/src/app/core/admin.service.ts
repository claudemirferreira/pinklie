import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import {
  AdminCategory,
  AdminCustomerDetail,
  AdminCustomerSummary,
  AdminOrder,
  AdminProduct,
  AdminProductPayload,
  StoreSettings,
} from './admin.models';

@Injectable({ providedIn: 'root' })
export class AdminService {
  private readonly http = inject(HttpClient);

  list(status?: string, channel?: string, payment?: string): Observable<AdminOrder[]> {
    const params: Record<string, string> = {};
    if (status) {
      params['status'] = status;
    }
    if (channel) {
      params['channel'] = channel;
    }
    if (payment) {
      params['payment'] = payment;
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

  changeStatus(id: string, status: string): Observable<AdminOrder> {
    return this.http.patch<AdminOrder>(`/api/admin/orders/${id}/status`, { status });
  }

  products(): Observable<AdminProduct[]> {
    return this.http.get<AdminProduct[]>('/api/admin/products');
  }

  product(id: string): Observable<AdminProduct> {
    return this.http.get<AdminProduct>(`/api/admin/products/${id}`);
  }

  categories(): Observable<AdminCategory[]> {
    return this.http.get<AdminCategory[]>('/api/admin/categories');
  }

  createProduct(payload: AdminProductPayload): Observable<AdminProduct> {
    return this.http.post<AdminProduct>('/api/admin/products', payload);
  }

  updateProduct(id: string, payload: AdminProductPayload): Observable<AdminProduct> {
    return this.http.put<AdminProduct>(`/api/admin/products/${id}`, payload);
  }

  setActivation(id: string, active: boolean): Observable<AdminProduct> {
    return this.http.patch<AdminProduct>(`/api/admin/products/${id}/activation`, { active });
  }

  uploadImage(id: string, file: File): Observable<AdminProduct> {
    const body = new FormData();
    body.append('file', file);
    return this.http.post<AdminProduct>(`/api/admin/products/${id}/images`, body);
  }

  settings(): Observable<StoreSettings> {
    return this.http.get<StoreSettings>('/api/admin/settings');
  }

  saveSettings(payload: StoreSettings): Observable<StoreSettings> {
    return this.http.put<StoreSettings>('/api/admin/settings', payload);
  }

  customers(q: string): Observable<AdminCustomerSummary[]> {
    return this.http.get<AdminCustomerSummary[]>('/api/admin/customers', { params: q ? { q } : {} });
  }

  customer(id: string): Observable<AdminCustomerDetail> {
    return this.http.get<AdminCustomerDetail>(`/api/admin/customers/${id}`);
  }
}
