import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { AccountOrderDetail, AccountOrderSummary } from './account.models';

@Injectable({ providedIn: 'root' })
export class AccountService {
  private readonly http = inject(HttpClient);

  list() {
    return this.http.get<AccountOrderSummary[]>('/api/account/orders');
  }

  get(orderNumber: string) {
    return this.http.get<AccountOrderDetail>(`/api/account/orders/${orderNumber}`);
  }
}
