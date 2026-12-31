import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../core/auth.service';

@Component({
  selector: 'app-register-page',
  imports: [FormsModule, RouterLink],
  templateUrl: './register-page.html',
  styleUrl: './register-page.scss',
})
export class RegisterPage {
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);

  name = '';
  email = '';
  password = '';
  whatsapp = '';
  documentType: 'CPF' | 'CNPJ' = 'CPF';
  document = '';
  readonly error = signal('');

  submit(): void {
    this.error.set('');
    this.auth.register({
      name: this.name,
      email: this.email,
      password: this.password,
      whatsapp: this.whatsapp,
      documentType: this.documentType,
      document: this.document,
    }).subscribe({
      next: () => void this.router.navigate(['/sacola']),
      error: (response: HttpErrorResponse) => {
        const fields = response.error?.fields as Record<string, string> | undefined;
        this.error.set(fields ? Object.values(fields).join(' ') : 'Não foi possível criar a conta.');
      },
    });
  }
}
