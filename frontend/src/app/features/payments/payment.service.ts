import { Injectable, inject } from '@angular/core';
import { ApiService } from '../../core/api.service';
import { PaymentFailureRequest, PaymentInfo, PaymentResult, VerifyPaymentRequest } from '../../core/model';


@Injectable({ providedIn: 'root' })
export class PaymentService {
  private api = inject(ApiService);

  info(orderId: number) {
    return this.api.get<PaymentInfo>(`/payments/order/${orderId}`);
  }

  verify(request: VerifyPaymentRequest) {
    return this.api.post<PaymentResult>('/payments/verify', request);
  }

  fail(request: PaymentFailureRequest) {
    return this.api.post<PaymentResult>('/payments/fail', request);
  }
}