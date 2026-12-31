import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { CatalogFilterOptions, CatalogFilters, CatalogResponse, ProductDetail } from './catalog.models';

@Injectable({ providedIn: 'root' })
export class CatalogService {
  private readonly http = inject(HttpClient);

  search(filters: CatalogFilters): Observable<CatalogResponse> {
    let params = new HttpParams();
    (Object.entries(filters) as [keyof CatalogFilters, string][]).forEach(([key, value]) => {
      if (value?.trim()) {
        params = params.set(key, value.trim());
      }
    });
    return this.http.get<CatalogResponse>('/api/catalog/products', { params });
  }

  getBySlug(slug: string): Observable<ProductDetail> {
    return this.http.get<ProductDetail>(`/api/catalog/products/${slug}`);
  }

  filters(): Observable<CatalogFilterOptions> {
    return this.http.get<CatalogFilterOptions>('/api/catalog/filters');
  }
}
