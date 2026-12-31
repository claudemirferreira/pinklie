import { HttpErrorResponse } from '@angular/common/http';
import { ChangeDetectorRef, Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { StoreSettings } from '../../core/admin.models';
import { AdminService } from '../../core/admin.service';

@Component({
  selector: 'app-admin-settings-page',
  imports: [FormsModule],
  templateUrl: './admin-settings-page.html',
  styleUrl: './admin-settings-page.scss',
})
export class AdminSettingsPage {
  private readonly admin = inject(AdminService);
  private readonly cdr = inject(ChangeDetectorRef);

  readonly message = signal('');
  settings: StoreSettings = {
    minOrder: 500,
    manausShipping: 25,
    manausDeadlineDays: 2,
    whatsappNumber: '',
    pixEnabled: true,
    cardEnabled: true,
    boletoEnabled: true,
  };

  constructor() {
    this.admin.settings().subscribe({
      next: (settings) => {
        this.settings = settings;
        this.cdr.detectChanges();
      },
      error: () => this.message.set('Não foi possível carregar as configurações.'),
    });
  }

  save(): void {
    this.message.set('');
    this.admin.saveSettings(this.settings).subscribe({
      next: (settings) => {
        this.settings = settings;
        this.message.set('Configurações salvas.');
        this.cdr.detectChanges();
      },
      error: (error: HttpErrorResponse) => this.message.set(error.error?.message ?? 'Não foi possível salvar as configurações.'),
    });
  }
}
