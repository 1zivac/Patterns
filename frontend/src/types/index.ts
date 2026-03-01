export interface User {
  id: number;
  name: string;
  email: string;
  phone: string;
  address: string;
  createdAt: string;
  role?: 'ADMIN' | 'CUSTOMER';
}

export type UserRole = 'ADMIN' | 'CUSTOMER';

export interface Product {
  id: number;
  name: string;
  description: string;
  price: number;
  stockQuantity: number;
  category: string;
  createdAt: string;
  imageUrl?: string;
}

export interface OrderItem {
  id: number;
  orderId: number;
  productId: number;
  quantity: number;
  unitPrice: number;
  isBundle: boolean;
  bundleName: string;
}

export interface Order {
  id: number;
  userId: number;
  status: 'NEW' | 'PAID' | 'SHIPPED' | 'DELIVERED' | 'CANCELLED';
  totalAmount: number;
  deliveryType: string;
  deliveryAddress: string;
  deliveryCost: number;
  hasInsurance: boolean;
  hasGiftWrap: boolean;
  notes: string;
  createdAt: string;
  items: OrderItem[];
}

export interface Payment {
  id: number;
  orderId: number;
  paymentType: string;
  amount: number;
  status: string;
  transactionId: string;
  paidAt: string;
  createdAt: string;
}

export type OrderStatus = 'NEW' | 'PAID' | 'SHIPPED' | 'DELIVERED' | 'CANCELLED';

export interface CreateOrderRequest {
  userId: number;
  deliveryType: string;
  deliveryAddress: string;
  hasInsurance: boolean;
  hasGiftWrap: boolean;
  notes: string;
  items: {
    productId: number;
    quantity: number;
    unitPrice: number;
  }[];
}

export interface CreateProductRequest {
  name: string;
  description: string;
  price: number;
  stockQuantity: number;
  category: string;
}

export interface CreateUserRequest {
  name: string;
  email: string;
  phone: string;
  address: string;
}

export interface ProcessPaymentRequest {
  orderId: number;
  paymentType: string;
  amount: number;
}

export interface OrderStatusHistory {
  id: number;
  orderId: number;
  oldStatus: string;
  newStatus: string;
  changedAt: string;
  comment: string;
}
