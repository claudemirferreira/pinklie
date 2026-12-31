import { Component, input, signal } from '@angular/core';

@Component({
  selector: 'app-product-gallery',
  templateUrl: './product-gallery.html',
  styleUrl: './product-gallery.scss',
})
export class ProductGalleryComponent {
  readonly images = input.required<string[]>();
  readonly name = input.required<string>();
  readonly selected = signal(0);

  select(index: number): void {
    this.selected.set(index);
  }
}
