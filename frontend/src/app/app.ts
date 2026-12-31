import { Component, inject } from '@angular/core';
import { Router, RouterLink, RouterOutlet } from '@angular/router';
import { WhatsAppFabComponent } from './components/whatsapp-fab/whatsapp-fab';
import { AuthService } from './core/auth.service';

@Component({
  imports: [RouterOutlet, RouterLink, WhatsAppFabComponent],
  selector: 'app-root',
  styleUrl: './app.scss',
  templateUrl: './app.html',
})
export class App {
  readonly auth = inject(AuthService);
  private readonly router = inject(Router);

  logout(): void {
    this.auth.logout();
    void this.router.navigate(['/']);
  }
}
