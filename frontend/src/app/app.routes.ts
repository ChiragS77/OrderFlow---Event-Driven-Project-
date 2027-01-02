import { Routes } from '@angular/router';
import { authGuard, guestGuard } from './core/guard';

export const routes: Routes = [
    {
    path: '',
    pathMatch: 'full',
    loadComponent: () =>
      import('./features/products/product-list/product-list').then(m => m.ProductList)
  },
  {
    path: 'login',
    canActivate: [guestGuard],
    loadComponent: () =>
      import('./features/auth/login/login').then(m => m.Login)
  },
    {
    path: 'register',
    canActivate: [guestGuard],
    loadComponent: () =>
      import('./features/auth/register/register').then(m => m.Register)
  },
    {
    path: 'cart',
    loadComponent: () =>
      import('./features/cart/cart/cart').then(m => m.Cart)
  },

    {
    path: 'checkout',
    canActivate: [authGuard],
    loadComponent: () =>
      import('./features/checkout/checkout/checkout').then(m => m.Checkout)
  },
  {
    path: 'orders/:id',
    canActivate: [authGuard],
    loadComponent: () =>
      import('./features/orders/order-detail/order-detail').then(m => m.OrderDetail)
  },

    {
    path: 'orders',
    canActivate: [authGuard],
    loadComponent: () =>
      import('./features/orders/order-list/order-list').then(m => m.OrderList)
  },



  { path: '**', redirectTo: '' }
];
