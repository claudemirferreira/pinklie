import { Component, inject } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';

@Component({
  selector: 'app-payment-page',
  imports: [RouterLink],
  templateUrl: './payment-page.html',
})
export class PaymentPage {
  private readonly route = inject(ActivatedRoute);
  readonly orderNumber = this.route.snapshot.paramMap.get('numero') ?? '';
}
