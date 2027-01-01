export interface User {
  userId: number;
  name: string;
  email: string;
  role: 'CUSTOMER' | 'ADMIN';
}

export interface LoginRequest {
  email: string;
  password: string;
}

export interface RegisterRequest {
  name: string;
  email: string;
  password: string;
}



export interface Product {
  id: number;
  name: string;
  description: string;
  price: number;
  stock: number;
  imageUrl?: string | null;
}

export interface CartItem {
  productId: number;
  name: string;
  price: number;
  imageUrl?: string | null;
  quantity: number;
  stock: number;      // the most the customer can buy
}

export type OrderStatus = 'PENDING' | 'STOCK_RESERVED' | 'CONFIRMED' | 'FAILED' | 'CANCELLED';

export interface OrderItem {
  productId: number;
  quantity: number;
  price: number;
}

export interface Order {
  id: number;
  userId: number;
  status: OrderStatus;
  totalAmount: number;
  failureReason?: string | null;
  createdAt?: string;
  items?: OrderItem[];
}

export interface OrderRequest {
  items: { productId: number; quantity: number }[];
}

export type PaymentStatus = 'CREATED' | 'SUCCESS' | 'FAILED';

export interface PaymentInfo {
  orderId: number;
  razorpayOrderId: string;
  razorpayKeyId: string;
  amountInPaise: number;
  currency: string;
  status: PaymentStatus;
}

export interface VerifyPaymentRequest {
  razorpayOrderId: string;
  razorpayPaymentId: string;
  razorpaySignature: string;
}

export interface PaymentFailureRequest {
  razorpayOrderId: string;
  reason?: string;
}

export interface PaymentResult {
  orderId: number;
  status: PaymentStatus;
}