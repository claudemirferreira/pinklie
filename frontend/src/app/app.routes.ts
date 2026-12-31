import { Routes } from '@angular/router';
import { authGuard } from './core/auth.guard';
import { CartPage } from './pages/cart-page/cart-page';
import { CatalogPage } from './pages/catalog-page/catalog-page';
import { CheckoutPage } from './pages/checkout-page/checkout-page';
import { LoginPage } from './pages/login-page/login-page';
import { PaymentPage } from './pages/payment-page/payment-page';
import { ProductPage } from './pages/product-page/product-page';
import { RegisterPage } from './pages/register-page/register-page';

export const routes: Routes = [
  { path: '', component: CatalogPage },
  { path: 'catalogo', component: CatalogPage },
  { path: 'produto/:slug', component: ProductPage },
  { path: 'sacola', component: CartPage },
  { path: 'cadastro', component: RegisterPage },
  { path: 'entrar', component: LoginPage },
  { path: 'checkout', component: CheckoutPage, canActivate: [authGuard] },
  { path: 'pedido/:numero/pagamento', component: PaymentPage, canActivate: [authGuard] },
  { path: '**', redirectTo: '' },
];
