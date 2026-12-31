import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

export interface StoreContact {
  whatsappNumber: string;
}

export interface StoreRules {
  publicWholesalePrice: boolean;
  acceptsCpf: boolean;
  acceptsCnpj: boolean;
  immediatePurchase: boolean;
  minOrder: number;
  deliveryCity: string;
  paymentMethods: string[];
  orderChannels: string[];
}

@Injectable({ providedIn: 'root' })
export class StoreService {
  private readonly http = inject(HttpClient);

  contact(): Observable<StoreContact> {
    return this.http.get<StoreContact>('/api/store/contact');
  }

  rules(): Observable<StoreRules> {
    return this.http.get<StoreRules>('/api/store/rules');
  }
}
