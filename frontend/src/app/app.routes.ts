import { Routes } from '@angular/router';
import { CartPage } from './pages/cart-page/cart-page';
import { CatalogPage } from './pages/catalog-page/catalog-page';
import { ProductPage } from './pages/product-page/product-page';

export const routes: Routes = [
  { path: '', component: CatalogPage },
  { path: 'catalogo', component: CatalogPage },
  { path: 'produto/:slug', component: ProductPage },
  { path: 'sacola', component: CartPage },
  { path: '**', redirectTo: '' },
];
