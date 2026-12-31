import { Injectable, inject } from '@angular/core';
import { ApiService } from '../../core/api.service';
import { Product } from '../../core/model';

@Injectable({ providedIn: 'root' })
export class ProductService {
  private api = inject(ApiService);

  list() {
    return this.api.get<Product[]>('/products');
  }

  get(id: number) {
    return this.api.get<Product>(`/products/${id}`);
  }
}