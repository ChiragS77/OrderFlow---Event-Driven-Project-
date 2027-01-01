import { Injectable, computed, signal } from '@angular/core';
import { CartItem, Product } from '../../core/model';

const STORAGE_KEY = 'orderflow_cart';

@Injectable({ providedIn: 'root' })
export class CartService {
  private readonly _items = signal<CartItem[]>(this.load());

  readonly items = this._items.asReadonly();
  readonly count = computed(() => this._items().reduce((n, i) => n + i.quantity, 0));
  readonly total = computed(() => this._items().reduce((sum, i) => sum + i.price * i.quantity, 0));

  quantityOf(productId: number): number {
    return this._items().find(i => i.productId === productId)?.quantity ?? 0;
  }

  add(product: Product, quantity = 1) {
    if (product.stock <= 0) return;

    const items = [...this._items()];
    const existing = items.find(i => i.productId === product.id);

    if (existing) {
      existing.quantity = Math.min(existing.quantity + quantity, product.stock);
      existing.stock = product.stock;
    } else {
      items.push({
        productId: product.id,
        name: product.name,
        price: product.price,
        imageUrl: product.imageUrl,
        quantity: Math.min(quantity, product.stock),
        stock: product.stock
      });
    }
    this.set(items);
  }

  setQuantity(productId: number, quantity: number) {
    if (quantity <= 0) {
      this.remove(productId);
      return;
    }
    this.set(
      this._items().map(i =>
        i.productId === productId ? { ...i, quantity: Math.min(quantity, i.stock) } : i
      )
    );
  }

  remove(productId: number) {
    this.set(this._items().filter(i => i.productId !== productId));
  }

  clear() {
    this.set([]);
  }

  private set(items: CartItem[]) {
    this._items.set(items);
    try {
      localStorage.setItem(STORAGE_KEY, JSON.stringify(items));
    } catch {
      // storage can be unavailable; the cart still works for this visit
    }
  }

  private load(): CartItem[] {
    try {
      const raw = localStorage.getItem(STORAGE_KEY);
      return raw ? JSON.parse(raw) : [];
    } catch {
      return [];
    }
  }
}