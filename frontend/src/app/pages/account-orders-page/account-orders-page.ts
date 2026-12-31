import { CurrencyPipe, DatePipe } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { AccountOrderSummary } from '../../core/account.models';
import { AccountService } from '../../core/account.service';

@Component({
  selector: 'app-account-orders-page',
  imports: [CurrencyPipe, DatePipe, RouterLink],
  templateUrl: './account-orders-page.html',
  styleUrl: './account-orders-page.scss',
})
export class AccountOrdersPage {
  private readonly account = inject(AccountService);

  readonly orders = signal<AccountOrderSummary[]>([]);
  readonly message = signal('');
  readonly loaded = signal(false);

  constructor() {
    this.account.list().subscribe({
      next: (orders) => {
        this.orders.set(orders);
        this.loaded.set(true);
      },
      error: () => this.message.set('Não foi possível carregar seus pedidos.'),
    });
  }

  statusLabel(status: string): string {
    return ORDER_STATUS[status] ?? status;
  }

  channelLabel(channel: string): string {
    return channel === 'WHATSAPP' ? 'WhatsApp' : 'Site';
  }
}

const ORDER_STATUS: Record<string, string> = {
  WHATSAPP_PENDING: 'Aguardando a loja',
  AWAITING_PAYMENT: 'Aguardando pagamento',
  PAID: 'Pago',
  SEPARATING: 'Em separação',
  OUT_FOR_DELIVERY: 'Saiu para entrega',
  DELIVERED: 'Entregue',
  CANCELLED: 'Cancelado',
};
