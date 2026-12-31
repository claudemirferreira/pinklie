import { CurrencyPipe } from '@angular/common';
import { Component, input } from '@angular/core';

@Component({
  selector: 'app-min-order-banner',
  imports: [CurrencyPipe],
  templateUrl: './min-order-banner.html',
  styleUrl: './min-order-banner.scss',
})
export class MinOrderBannerComponent {
  readonly missing = input.required<number>();
  readonly reached = input.required<boolean>();
  readonly minOrder = input.required<number>();
}
