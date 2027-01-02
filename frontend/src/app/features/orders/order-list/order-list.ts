import { CurrencyPipe, DatePipe } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { StatusBadge } from '../../../shared/status-badge/status-badge';
import { OrderService } from '../order.service';
import { Order } from '../../../core/model';

@Component({
  selector: 'app-order-list',
  imports: [CurrencyPipe, DatePipe, RouterLink, StatusBadge],
  templateUrl: './order-list.html',
  styleUrl: './order-list.css'
})
export class OrderList implements OnInit {
  private orderService = inject(OrderService);

  orders = signal<Order[]>([]);
  loading = signal(true);
  error = signal<string | null>(null);

  ngOnInit() {
    this.orderService.mine().subscribe({
      next: orders => {
        // newest first
        this.orders.set([...orders].sort((a, b) => b.id - a.id));
        this.loading.set(false);
      },
      error: () => {
        this.error.set('Could not load your orders. Please try again.');
        this.loading.set(false);
      }
    });
  }
}