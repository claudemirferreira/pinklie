import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../core/auth.service';

@Component({
  selector: 'app-login-page',
  imports: [FormsModule, RouterLink],
  templateUrl: './login-page.html',
  styleUrl: '../register-page/register-page.scss',
})
export class LoginPage {
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);

  email = '';
  password = '';
  readonly error = signal('');

  submit(): void {
    this.error.set('');
    this.auth.login(this.email, this.password).subscribe({
      next: () => void this.router.navigate(['/sacola']),
      error: () => this.error.set('E-mail ou senha inválidos.'),
    });
  }
}
