import { CurrencyPipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { AdminOrder } from '../../core/admin.models';
import { AdminService } from '../../core/admin.service';

@Component({
  selector: 'app-admin-order-page',
  imports: [CurrencyPipe, FormsModule, RouterLink],
  templateUrl: './admin-order-page.html',
  styleUrl: './admin-order-page.scss',
})
export class AdminOrderPage {
  private readonly route = inject(ActivatedRoute);
  private readonly admin = inject(AdminService);

  readonly orderId = this.route.snapshot.paramMap.get('id') ?? '';
  readonly order = signal<AdminOrder | null>(null);
  readonly message = signal('');
  shipping = 0;
  paymentMethod = 'PIX';
  paymentAlreadyReceived = true;
  quantities: Record<string, number> = {};

  constructor() {
    this.reload();
  }

  save(): void {
    const current = this.order();
    if (!current) {
      return;
    }
    this.message.set('');
    this.admin.update(this.orderId, {
      shipping: this.shipping,
      paymentMethod: this.paymentMethod,
      items: current.items.map((item) => ({ id: item.id, quantity: this.quantities[item.id] ?? item.quantity })),
    }).subscribe({
      next: (order) => this.apply(order),
      error: (error: HttpErrorResponse) => this.message.set(error.error?.message ?? 'Não foi possível ajustar o pedido.'),
    });
  }

  confirm(): void {
    this.message.set('');
    this.admin.confirm(this.orderId, this.paymentAlreadyReceived, this.shipping).subscribe({
      next: (order) => this.apply(order),
      error: (error: HttpErrorResponse) => this.message.set(error.error?.message ?? 'Não foi possível confirmar o pedido.'),
    });
  }

  cancel(): void {
    this.message.set('');
    this.admin.cancel(this.orderId).subscribe({
      next: (order) => this.apply(order),
      error: (error: HttpErrorResponse) => this.message.set(error.error?.message ?? 'Não foi possível cancelar o pedido.'),
    });
  }

  changeStatus(status: string): void {
    this.message.set('');
    this.admin.changeStatus(this.orderId, status).subscribe({
      next: (order) => this.apply(order),
      error: (error: HttpErrorResponse) => this.message.set(error.error?.message ?? 'Não foi possível atualizar o status.'),
    });
  }

  private reload(): void {
    this.admin.get(this.orderId).subscribe({
      next: (order) => this.apply(order),
      error: () => this.message.set('Não foi possível carregar o pedido.'),
    });
  }

  private apply(order: AdminOrder): void {
    this.order.set(order);
    this.shipping = order.shipping;
    this.paymentMethod = order.paymentMethod ?? 'PIX';
    this.quantities = Object.fromEntries(order.items.map((item) => [item.id, item.quantity]));
  }
}
