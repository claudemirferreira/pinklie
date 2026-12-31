import { CurrencyPipe } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { AdminOrder } from '../../core/admin.models';
import { AdminService } from '../../core/admin.service';

@Component({
  selector: 'app-admin-orders-page',
  imports: [CurrencyPipe, FormsModule, RouterLink],
  templateUrl: './admin-orders-page.html',
  styleUrl: './admin-orders-page.scss',
})
export class AdminOrdersPage {
  private readonly admin = inject(AdminService);

  readonly orders = signal<AdminOrder[]>([]);
  readonly message = signal('');
  status = '';
  channel = '';
  payment = '';

  constructor() {
    this.load();
  }

  load(): void {
    this.message.set('');
    this.admin.list(this.status, this.channel, this.payment).subscribe({
      next: (orders) => this.orders.set(orders),
      error: () => this.message.set('Não foi possível carregar os pedidos.'),
    });
  }
}
