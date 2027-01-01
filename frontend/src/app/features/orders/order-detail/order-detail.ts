import { CurrencyPipe } from '@angular/common';
import { Component, DestroyRef, OnInit, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { switchMap, takeWhile, timer } from 'rxjs';
import { PaymentService } from '../../payments/payment.service';
import { OrderService } from '../order.service';
import { Order, OrderStatus, PaymentInfo } from '../../../core/model';

declare const Razorpay: any;

const FINISHED: OrderStatus[] = ['CONFIRMED', 'FAILED', 'CANCELLED'];

@Component({
  selector: 'app-order-detail',
  imports: [CurrencyPipe, RouterLink],
  templateUrl: './order-detail.html',
  styleUrl: './order-detail.css'
})
export class OrderDetail implements OnInit {
  private route = inject(ActivatedRoute);
  private orders = inject(OrderService);
  private payments = inject(PaymentService);
  private destroyRef = inject(DestroyRef);

  order = signal<Order | null>(null);
  error = signal<string | null>(null);

  preparing = signal(false);   // fetching payment info
  verifying = signal(false);   // confirming a successful payment
  payError = signal<string | null>(null);

  ngOnInit() {
    const id = Number(this.route.snapshot.paramMap.get('id'));

    timer(0, 1500)
      .pipe(
        switchMap(() => this.orders.get(id)),
        takeWhile(order => !FINISHED.includes(order.status), true),
        takeUntilDestroyed(this.destroyRef)
      )
      .subscribe({
        next: order => this.order.set(order),
        error: err =>
          this.error.set(err.status === 404 ? 'Order not found.' : 'Could not load the order.')
      });
  }

  pay() {
    const order = this.order();
    if (!order) return;

    this.payError.set(null);
    this.preparing.set(true);

    this.payments.info(order.id).subscribe({
      next: info => {
        this.preparing.set(false);
        this.openCheckout(order.id, info);
      },
      error: err => {
        this.preparing.set(false);
        this.payError.set(
          err.status === 404
            ? 'Payment is still being prepared. Please try again in a moment.'
            : 'Could not start the payment. Please try again.'
        );
      }
    });
  }

  cancel() {
    const order = this.order();
    if (!order) return;

    this.payError.set(null);
    this.payments
      .info(order.id)
      .pipe(
        switchMap(info =>
          this.payments.fail({
            razorpayOrderId: info.razorpayOrderId,
            reason: 'Cancelled by customer'
          })
        )
      )
      .subscribe({
        error: () => this.payError.set('Could not cancel the order. Please try again.')
      });
  }

  private openCheckout(orderId: number, info: PaymentInfo) {
    const rzp = new Razorpay({
      key: info.razorpayKeyId,
      amount: info.amountInPaise,
      currency: info.currency,
      name: 'OrderFlow',
      description: `Order #${orderId}`,
      order_id: info.razorpayOrderId,
      handler: (response: any) => {
        this.verifying.set(true);
        this.payments
          .verify({
            razorpayOrderId: response.razorpay_order_id,
            razorpayPaymentId: response.razorpay_payment_id,
            razorpaySignature: response.razorpay_signature
          })
          .subscribe({
            next: () => this.verifying.set(false),   // the order page updates by itself
            error: () => {
              this.verifying.set(false);
              this.payError.set(
                'We could not verify the payment. Refresh this page to see the latest status.'
              );
            }
          });
      }
    });

    // a failed attempt: the customer can retry inside the popup, so we only show a message
    rzp.on('payment.failed', (response: any) => {
      this.payError.set(
        `Payment failed: ${response?.error?.description ?? 'please try again.'}`
      );
    });

    rzp.open();
  }
}