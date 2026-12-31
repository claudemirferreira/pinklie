import { Component, inject, signal } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { CatalogFiltersComponent } from '../../components/catalog-filters/catalog-filters';
import { ProductCardComponent } from '../../components/product-card/product-card';
import { CatalogFilterOptions, CatalogFilters, ProductCard } from '../../core/catalog.models';
import { CatalogService } from '../../core/catalog.service';

const EMPTY_FILTERS: CatalogFilters = {
  q: '',
  categoria: '',
  tamanho: '',
  cor: '',
  precoMin: '',
  precoMax: '',
};

@Component({
  selector: 'app-catalog-page',
  imports: [CatalogFiltersComponent, ProductCardComponent],
  templateUrl: './catalog-page.html',
  styleUrl: './catalog-page.scss',
})
export class CatalogPage {
  private readonly catalog = inject(CatalogService);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);

  readonly products = signal<ProductCard[]>([]);
  readonly filters = signal<CatalogFilters>({ ...EMPTY_FILTERS });
  readonly options = signal<CatalogFilterOptions>({ categories: [], sizes: [], colors: [] });
  readonly loading = signal(true);
  readonly hasActiveFilters = signal(false);

  constructor() {
    this.catalog.filters().subscribe((options) => this.options.set(options));
    this.route.queryParamMap.subscribe((params) => {
      const next: CatalogFilters = {
        q: params.get('q') ?? '',
        categoria: params.get('categoria') ?? '',
        tamanho: params.get('tamanho') ?? '',
        cor: params.get('cor') ?? '',
        precoMin: params.get('precoMin') ?? '',
        precoMax: params.get('precoMax') ?? '',
      };
      this.filters.set(next);
      this.hasActiveFilters.set(Object.values(next).some((value) => value.trim() !== ''));
      this.loading.set(true);
      this.catalog.search(next).subscribe({
        next: (response) => {
          this.products.set(response.items);
          this.loading.set(false);
        },
        error: () => {
          this.products.set([]);
          this.loading.set(false);
        },
      });
    });
  }

  apply(filters: CatalogFilters): void {
    void this.router.navigate([], {
      relativeTo: this.route,
      queryParams: {
        q: filters.q || null,
        categoria: filters.categoria || null,
        tamanho: filters.tamanho || null,
        cor: filters.cor || null,
        precoMin: filters.precoMin || null,
        precoMax: filters.precoMax || null,
      },
    });
  }

  clear(): void {
    void this.router.navigate([], { relativeTo: this.route, queryParams: {} });
  }
}
