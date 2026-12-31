import { CurrencyPipe } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { StoreRules, StoreService } from '../../core/store.service';

const PAYMENT_LABELS: Record<string, string> = {
  PIX: 'PIX',
  CARD: 'Cartão',
  BOLETO: 'Boleto',
};

@Component({
  selector: 'app-how-to-buy-page',
  imports: [CurrencyPipe, RouterLink],
  templateUrl: './how-to-buy-page.html',
  styleUrl: './how-to-buy-page.scss',
})
export class HowToBuyPage {
  private readonly store = inject(StoreService);

  readonly rules = signal<StoreRules | null>(null);
  readonly message = signal('');

  constructor() {
    this.store.rules().subscribe({
      next: (rules) => this.rules.set(rules),
      error: () => this.message.set('Não foi possível carregar as regras da loja.'),
    });
  }

  paymentSummary(methods: string[]): string {
    const labels = methods.map((method) => PAYMENT_LABELS[method] ?? method);
    if (labels.length <= 1) {
      return labels[0] ?? '';
    }
    return `${labels.slice(0, -1).join(', ')} e ${labels[labels.length - 1]}`;
  }
}
