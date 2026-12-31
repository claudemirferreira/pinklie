import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

export interface StoreContact {
  whatsappNumber: string;
}

@Injectable({ providedIn: 'root' })
export class StoreService {
  private readonly http = inject(HttpClient);

  contact(): Observable<StoreContact> {
    return this.http.get<StoreContact>('/api/store/contact');
  }
}
