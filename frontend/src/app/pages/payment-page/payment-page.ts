import { CurrencyPipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';
import QRCode from 'qrcode';
import { OrderPaymentView, Payment } from '../../core/payment.models';
import { PaymentService } from '../../core/payment.service';

@Component({
  selector: 'app-payment-page',
  imports: [CurrencyPipe, FormsModule, RouterLink],
  templateUrl: './payment-page.html',
  styleUrl: './payment-page.scss',
})
export class PaymentPage {
  private readonly route = inject(ActivatedRoute);
  private readonly payments = inject(PaymentService);

  readonly orderNumber = this.route.snapshot.paramMap.get('numero') ?? '';
  readonly order = signal<OrderPaymentView | null>(null);
  readonly payment = signal<Payment | null>(null);
  readonly qrImage = signal<string | null>(null);
  readonly method = signal<'PIX' | 'CARD' | 'BOLETO'>('PIX');
  readonly message = signal('');
  readonly cardNumber = '';
  cardToken = '';
  paymentMethodId = 'visa';

  constructor() {
    this.reload();
  }

  choose(method: 'PIX' | 'CARD' | 'BOLETO'): void {
    this.method.set(method);
    this.message.set('');
  }

  pay(): void {
    const current = this.order();
    if (!current || current.status !== 'AWAITING_PAYMENT') {
      return;
    }
    this.message.set('');
    const token = this.method() === 'CARD'
      ? (current.sandbox ? (this.cardToken || 'tok_sandbox_approved') : this.cardToken)
      : undefined;
    this.payments.pay(this.orderNumber, this.method(), token, this.paymentMethodId).subscribe({
      next: (payment) => {
        this.payment.set(payment);
        this.reload();
      },
      error: (error: HttpErrorResponse) => {
        this.message.set(error.error?.message ?? 'Não foi possível criar o pagamento.');
        this.reload();
      },
    });
  }

  reload(): void {
    this.payments.getOrder(this.orderNumber).subscribe({
      next: (order) => {
        this.order.set(order);
        this.payment.set(order.payment);
        void this.renderQr(order.payment);
        if (!order.pixEnabled && order.cardEnabled) {
          this.method.set('CARD');
        } else if (!order.pixEnabled && order.boletoEnabled) {
          this.method.set('BOLETO');
        }
      },
      error: () => this.message.set('Não foi possível carregar o pedido.'),
    });
  }

  private async renderQr(payment: Payment | null): Promise<void> {
    if (!payment || payment.method !== 'PIX') {
      this.qrImage.set(null);
      return;
    }
    if (payment.qrCodeBase64?.startsWith('iVBOR')) {
      this.qrImage.set(`data:image/png;base64,${payment.qrCodeBase64}`);
      return;
    }
    if (!payment.qrCode) {
      this.qrImage.set(null);
      return;
    }
    this.qrImage.set(await QRCode.toDataURL(payment.qrCode, { width: 220, margin: 1 }));
  }
}
