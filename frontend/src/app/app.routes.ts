import { Routes } from '@angular/router';
import { adminGuard } from './core/admin.guard';
import { authGuard } from './core/auth.guard';
import { AdminCustomerPage } from './pages/admin-customer-page/admin-customer-page';
import { AdminCustomersPage } from './pages/admin-customers-page/admin-customers-page';
import { AdminOrderPage } from './pages/admin-order-page/admin-order-page';
import { AdminOrdersPage } from './pages/admin-orders-page/admin-orders-page';
import { AdminProductFormPage } from './pages/admin-product-form-page/admin-product-form-page';
import { AdminProductsPage } from './pages/admin-products-page/admin-products-page';
import { AdminSettingsPage } from './pages/admin-settings-page/admin-settings-page';
import { AccountOrderPage } from './pages/account-order-page/account-order-page';
import { AccountOrdersPage } from './pages/account-orders-page/account-orders-page';
import { CartPage } from './pages/cart-page/cart-page';
import { CatalogPage } from './pages/catalog-page/catalog-page';
import { CheckoutPage } from './pages/checkout-page/checkout-page';
import { HowToBuyPage } from './pages/how-to-buy-page/how-to-buy-page';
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
  { path: 'como-comprar', component: HowToBuyPage },
  { path: 'pedido/:numero/pagamento', component: PaymentPage, canActivate: [authGuard] },
  { path: 'conta/pedidos', component: AccountOrdersPage, canActivate: [authGuard] },
  { path: 'conta/pedidos/:numero', component: AccountOrderPage, canActivate: [authGuard] },
  { path: 'admin/pedidos', component: AdminOrdersPage, canActivate: [adminGuard] },
  { path: 'admin/pedidos/:id', component: AdminOrderPage, canActivate: [adminGuard] },
  { path: 'admin/produtos', component: AdminProductsPage, canActivate: [adminGuard] },
  { path: 'admin/produtos/novo', component: AdminProductFormPage, canActivate: [adminGuard] },
  { path: 'admin/produtos/:id', component: AdminProductFormPage, canActivate: [adminGuard] },
  { path: 'admin/configuracoes', component: AdminSettingsPage, canActivate: [adminGuard] },
  { path: 'admin/clientes', component: AdminCustomersPage, canActivate: [adminGuard] },
  { path: 'admin/clientes/:id', component: AdminCustomerPage, canActivate: [adminGuard] },
  { path: '**', redirectTo: '' },
];
