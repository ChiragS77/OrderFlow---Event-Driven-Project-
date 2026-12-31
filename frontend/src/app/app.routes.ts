import { Routes } from '@angular/router';
import { guestGuard } from './core/guard';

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
  { path: '**', redirectTo: '' }
];
