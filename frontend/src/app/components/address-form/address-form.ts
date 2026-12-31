import { Component, output } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { AddressPayload } from '../../core/checkout.models';

@Component({
  selector: 'app-address-form',
  imports: [FormsModule],
  templateUrl: './address-form.html',
  styleUrl: './address-form.scss',
})
export class AddressFormComponent {
  cep = '69000-000';
  street = '';
  number = '';
  neighborhood = '';
  city = 'Manaus';
  state = 'AM';
  readonly submitted = output<AddressPayload>();

  submit(): void {
    this.submitted.emit({
      cep: this.cep,
      street: this.street,
      number: this.number,
      neighborhood: this.neighborhood,
      city: this.city,
      state: this.state,
    });
  }
}
