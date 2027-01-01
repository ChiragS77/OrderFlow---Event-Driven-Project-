import { CurrencyPipe } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { ProductService } from '../product.service';
import { Product } from '../../../core/model';
import { CartService } from '../../cart/cart.service';

@Component({
  selector: 'app-product-list',
  imports: [CurrencyPipe],
  templateUrl: './product-list.html',
  styleUrl: './product-list.css'
})
export class ProductList implements OnInit {
  private productService = inject(ProductService);

  cart = inject(CartService);

  products = signal<Product[]>([]);
  loading = signal(true);
  error = signal<string | null>(null);

  ngOnInit() {
    this.productService.list().subscribe({
      next: items => {
        this.products.set(items);
        this.loading.set(false);
      },
      error: err => {
        this.error.set(
          err.status === 0
            ? 'Cannot reach the server. Is the gateway running?'
            : 'Could not load products. Please try again.'
        );
        this.loading.set(false);
      }
    });
  }
}