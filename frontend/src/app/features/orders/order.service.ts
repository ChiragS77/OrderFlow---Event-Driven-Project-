import { Injectable, inject } from '@angular/core';
import { ApiService } from '../../core/api.service';
import { Order, OrderRequest } from '../../core/model';

@Injectable({ providedIn: 'root' })
export class OrderService {
  private api = inject(ApiService);

  place(request: OrderRequest) {
    return this.api.post<Order>('/orders', request);
  }

  get(id: number) {
    return this.api.get<Order>(`/orders/${id}`);
  }

  mine() {
    return this.api.get<Order[]>('/orders');
  }
}