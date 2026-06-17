export interface Product {
  id: number;
  name: string;
  description: string;
  price: number;
  category: string;
  stockQuantity: number;
  imageUrl?: string;
  active: boolean;
  createdAt: string;
}

export interface ProductRequest {
  name: string;
  description?: string;
  price: number;
  category: string;
  stockQuantity: number;
  imageUrl?: string;
}

export interface Inventory {
  id: number;
  productId: number;
  productName: string;
  availableQuantity: number;
  reservedQuantity: number;
  totalQuantity: number;
  reorderLevel: number;
  lowStock: boolean;
  warehouseLocation?: string;
  updatedAt: string;
}

export interface OrderItem {
  productId: number;
  quantity: number;
}

export interface OrderItemResponse {
  id: number;
  productId: number;
  productName: string;
  quantity: number;
  price: number;
  totalPrice: number;
}

export interface Order {
  id: number;
  orderId: string;
  customerEmail: string;
  customerName: string;
  totalAmount: number;
  status: 'PENDING' | 'CONFIRMED' | 'SHIPPED' | 'DELIVERED' | 'CANCELLED';
  deliveryAddress: string;
  paymentId?: string;
  items: OrderItemResponse[];
  createdAt: string;
}

export interface OrderRequest {
  customerName: string;
  deliveryAddress: string;
  items: OrderItem[];
}

export interface Payment {
  paymentId: string;
  orderId: string;
  customerEmail: string;
  amount: number;
  paymentMethod: string;
  status: 'SUCCESS' | 'FAILED' | 'PENDING' | 'REFUNDED';
  message: string;
  transactionId?: string;
  createdAt: string;
}

export interface PaymentRequest {
  orderId: string;
  customerEmail: string;
  amount: number;
  paymentMethod: string;
}

export interface AuthResponse {
  token: string;
  name: string;
  email: string;
  role: string;
  message: string;
}

export interface RegisterRequest {
  name: string;
  email: string;
  password: string;
}

export interface LoginRequest {
  email: string;
  password: string;
}

export interface User {
  name: string;
  email: string;
  role: string;
  token: string;
}

export interface CartItem {
  product: Product;
  quantity: number;
}

export interface Category {
  name: string;
  count: number;
}

export interface ApiError {
  message: string;
  status: number;
}