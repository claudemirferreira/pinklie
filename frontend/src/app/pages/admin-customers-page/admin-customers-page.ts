import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { AdminCustomerSummary } from '../../core/admin.models';
import { AdminService } from '../../core/admin.service';

@Component({
  selector: 'app-admin-customers-page',
  imports: [FormsModule, RouterLink],
  templateUrl: './admin-customers-page.html',
  styleUrl: './admin-customers-page.scss',
})
export class AdminCustomersPage {
  private readonly admin = inject(AdminService);

  readonly customers = signal<AdminCustomerSummary[]>([]);
  readonly message = signal('');
  query = '';

  constructor() {
    this.search();
  }

  search(): void {
    this.message.set('');
    this.admin.customers(this.query).subscribe({
      next: (customers) => this.customers.set(customers),
      error: () => this.message.set('Não foi possível buscar clientes.'),
    });
  }
}
