import { Component, computed, input, output, signal } from '@angular/core';
import { ProductVariant } from '../../core/catalog.models';

@Component({
  selector: 'app-variant-picker',
  templateUrl: './variant-picker.html',
  styleUrl: './variant-picker.scss',
})
export class VariantPickerComponent {
  readonly variants = input.required<ProductVariant[]>();
  readonly add = output<{ variant: ProductVariant; quantity: number }>();

  readonly color = signal('');
  readonly size = signal('');
  readonly quantity = signal(1);
  readonly message = signal('');

  readonly colors = computed(() => [...new Set(this.variants().map((variant) => variant.color))]);
  readonly sizes = computed(() => [...new Set(this.variants().map((variant) => variant.size))]);
  readonly selected = computed(() =>
    this.variants().find((variant) => variant.color === this.color() && variant.size === this.size()) ?? null,
  );

  chooseColor(color: string): void {
    this.color.set(color);
    this.message.set('');
    this.clampQuantity();
  }

  chooseSize(size: string): void {
    this.size.set(size);
    this.message.set('');
    this.clampQuantity();
  }

  variantFor(color: string, size: string): ProductVariant | undefined {
    return this.variants().find((variant) => variant.color === color && variant.size === size);
  }

  sizeDisabled(size: string): boolean {
    if (!this.color()) {
      return !this.variants().some((variant) => variant.size === size && variant.available);
    }
    const variant = this.variantFor(this.color(), size);
    return !variant || !variant.available;
  }

  colorDisabled(color: string): boolean {
    return !this.variants().some((variant) => variant.color === color && variant.available);
  }

  changeQuantity(value: number): void {
    this.quantity.set(value);
    this.clampQuantity();
  }

  submit(): void {
    const variant = this.selected();
    if (!variant) {
      this.message.set('Escolha cor e tamanho.');
      return;
    }
    if (!variant.available) {
      this.message.set('Essa combinação está esgotada.');
      return;
    }
    if (this.quantity() > variant.stock) {
      this.message.set(`Estoque disponível: ${variant.stock}.`);
      this.quantity.set(variant.stock);
      return;
    }
    this.add.emit({ variant, quantity: this.quantity() });
    this.message.set('Peça adicionada à sacola.');
  }

  private clampQuantity(): void {
    const stock = this.selected()?.stock ?? 1;
    if (this.quantity() < 1) {
      this.quantity.set(1);
    }
    if (stock > 0 && this.quantity() > stock) {
      this.quantity.set(stock);
      this.message.set(`Estoque disponível: ${stock}.`);
    }
  }
}
