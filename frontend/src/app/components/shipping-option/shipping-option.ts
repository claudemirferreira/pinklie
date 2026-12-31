import { CurrencyPipe } from '@angular/common';
import { Component, input } from '@angular/core';
import { ShippingQuote } from '../../core/checkout.models';

@Component({
  selector: 'app-shipping-option',
  imports: [CurrencyPipe],
  templateUrl: './shipping-option.html',
  styleUrl: './shipping-option.scss',
})
export class ShippingOptionComponent {
  readonly quote = input.required<ShippingQuote>();
}
