import { CurrencyPipe } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { CartService } from '../../cart/cart.service';
import { OrderService } from '../../orders/order.service';

@Component({
  selector: 'app-checkout',
  imports: [CurrencyPipe, RouterLink],
  templateUrl: './checkout.html',
  styleUrl: './checkout.css'
})
export class Checkout {
  cart = inject(CartService);
  private orders = inject(OrderService);
  private router = inject(Router);

  placing = signal(false);
  error = signal<string | null>(null);

  placeOrder() {
    if (this.cart.items().length === 0 || this.placing()) return;

    this.placing.set(true);
    this.error.set(null);

    const request = {
      items: this.cart.items().map(i => ({ productId: i.productId, quantity: i.quantity }))
    };

    this.orders.place(request).subscribe({
      next: order => {
        this.cart.clear();
        this.router.navigate(['/orders', order.id]);
      },
      error: err => {
        this.error.set(
          err.status === 0
            ? 'Cannot reach the server. Is the gateway running?'
            : err.error?.message ?? 'Could not place the order. Please try again.'
        );
        this.placing.set(false);
      }
    });
  }
}