import { Routes } from '@angular/router';
import { adminGuard } from './core/admin.guard';
import { authGuard } from './core/auth.guard';
import { AdminOrderPage } from './pages/admin-order-page/admin-order-page';
import { AdminOrdersPage } from './pages/admin-orders-page/admin-orders-page';
import { AccountOrderPage } from './pages/account-order-page/account-order-page';
import { AccountOrdersPage } from './pages/account-orders-page/account-orders-page';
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
  { path: 'conta/pedidos', component: AccountOrdersPage, canActivate: [authGuard] },
  { path: 'conta/pedidos/:numero', component: AccountOrderPage, canActivate: [authGuard] },
  { path: 'admin/pedidos', component: AdminOrdersPage, canActivate: [adminGuard] },
  { path: 'admin/pedidos/:id', component: AdminOrderPage, canActivate: [adminGuard] },
  { path: '**', redirectTo: '' },
];
