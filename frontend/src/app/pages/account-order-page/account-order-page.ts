import { CurrencyPipe, DatePipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { AccountOrderDetail } from '../../core/account.models';
import { AccountService } from '../../core/account.service';

@Component({
  selector: 'app-account-order-page',
  imports: [CurrencyPipe, DatePipe, RouterLink],
  templateUrl: './account-order-page.html',
  styleUrl: './account-order-page.scss',
})
export class AccountOrderPage {
  private readonly route = inject(ActivatedRoute);
  private readonly account = inject(AccountService);

  readonly orderNumber = this.route.snapshot.paramMap.get('numero') ?? '';
  readonly order = signal<AccountOrderDetail | null>(null);
  readonly message = signal('');

  constructor() {
    this.account.get(this.orderNumber).subscribe({
      next: (order) => this.order.set(order),
      error: (error: HttpErrorResponse) => {
        this.message.set(error.status === 404 ? 'Pedido não encontrado.' : 'Não foi possível abrir o pedido.');
      },
    });
  }

  statusLabel(status: string): string {
    return ORDER_STATUS[status] ?? status;
  }

  channelLabel(channel: string): string {
    return channel === 'WHATSAPP' ? 'WhatsApp' : 'Site';
  }

  paymentLabel(order: AccountOrderDetail): string {
    if (order.paymentMethod && order.paymentStatus) {
      return `${PAYMENT_METHOD[order.paymentMethod] ?? order.paymentMethod} · ${PAYMENT_STATUS[order.paymentStatus] ?? order.paymentStatus}`;
    }
    if (order.paymentMethod) {
      return PAYMENT_METHOD[order.paymentMethod] ?? order.paymentMethod;
    }
    if (order.status === 'AWAITING_PAYMENT') {
      return 'Aguardando pagamento';
    }
    if (order.status === 'WHATSAPP_PENDING') {
      return 'A loja confirma a forma de pagamento';
    }
    return 'Sem pagamento registrado';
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

const PAYMENT_METHOD: Record<string, string> = {
  PIX: 'PIX',
  CARD: 'Cartão',
  BOLETO: 'Boleto',
};

const PAYMENT_STATUS: Record<string, string> = {
  PENDING: 'Pendente',
  APPROVED: 'Aprovado',
  REJECTED: 'Recusado',
};
