import { Component, inject, signal } from '@angular/core';
import { NavigationEnd, Router } from '@angular/router';
import { filter } from 'rxjs';
import { StoreService } from '../../core/store.service';

@Component({
  selector: 'app-whatsapp-fab',
  templateUrl: './whatsapp-fab.html',
  styleUrl: './whatsapp-fab.scss',
})
export class WhatsAppFabComponent {
  private readonly store = inject(StoreService);
  private readonly router = inject(Router);

  readonly href = signal('');
  readonly visible = signal(false);

  constructor() {
    this.store.contact().subscribe({
      next: (contact) => {
        const number = contact.whatsappNumber?.replace(/\D/g, '') ?? '';
        if (!number) {
          this.href.set('');
          this.syncVisibility();
          return;
        }
        const text = encodeURIComponent('Olá, quero tirar uma dúvida sobre o atacado Pinklie.');
        this.href.set(`https://wa.me/${number}?text=${text}`);
        this.syncVisibility();
      },
      error: () => {
        this.href.set('');
        this.syncVisibility();
      },
    });
    this.router.events.pipe(filter((event) => event instanceof NavigationEnd)).subscribe(() => this.syncVisibility());
  }

  private syncVisibility(): void {
    this.visible.set(!!this.href() && !this.router.url.startsWith('/admin'));
  }
}
