import { Component, effect, input, output } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { CatalogFilterOptions, CatalogFilters } from '../../core/catalog.models';

@Component({
  selector: 'app-catalog-filters',
  imports: [FormsModule],
  templateUrl: './catalog-filters.html',
  styleUrl: './catalog-filters.scss',
})
export class CatalogFiltersComponent {
  readonly options = input.required<CatalogFilterOptions>();
  readonly filters = input.required<CatalogFilters>();
  readonly apply = output<CatalogFilters>();
  readonly clear = output<void>();

  draft: CatalogFilters = {
    q: '',
    categoria: '',
    tamanho: '',
    cor: '',
    precoMin: '',
    precoMax: '',
  };

  constructor() {
    effect(() => {
      this.draft = { ...this.filters() };
    });
  }

  submit(): void {
    this.apply.emit({
      q: String(this.draft.q ?? ''),
      categoria: String(this.draft.categoria ?? ''),
      tamanho: String(this.draft.tamanho ?? ''),
      cor: String(this.draft.cor ?? ''),
      precoMin: String(this.draft.precoMin ?? ''),
      precoMax: String(this.draft.precoMax ?? ''),
    });
  }

  reset(): void {
    this.clear.emit();
  }
}
