import { CurrencyPipe, DatePipe } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { AdminCustomerDetail } from '../../core/admin.models';
import { AdminService } from '../../core/admin.service';

@Component({
  selector: 'app-admin-customer-page',
  imports: [CurrencyPipe, DatePipe, RouterLink],
  templateUrl: './admin-customer-page.html',
  styleUrl: './admin-customer-page.scss',
})
export class AdminCustomerPage {
  private readonly route = inject(ActivatedRoute);
  private readonly admin = inject(AdminService);

  readonly customer = signal<AdminCustomerDetail | null>(null);
  readonly message = signal('');

  constructor() {
    const id = this.route.snapshot.paramMap.get('id') ?? '';
    this.admin.customer(id).subscribe({
      next: (customer) => this.customer.set(customer),
      error: () => this.message.set('Cliente não encontrada.'),
    });
  }
}
