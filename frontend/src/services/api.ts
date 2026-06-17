import axios, { AxiosError, AxiosInstance, InternalAxiosRequestConfig } from 'axios';
import type { ApiError } from '../types';

const API_BASE_URL = import.meta.env.VITE_API_URL || '/api';

class ApiClient {
  private client: AxiosInstance;
  private token: string | null = null;

  constructor() {
    this.client = axios.create({
      baseURL: API_BASE_URL,
      headers: {
        'Content-Type': 'application/json',
      },
      timeout: 10000,
    });

    this.client.interceptors.request.use(
      (config: InternalAxiosRequestConfig) => {
        if (this.token) {
          config.headers.Authorization = `Bearer ${this.token}`;
          config.headers['X-Username'] = this.getEmailFromToken();
        }
        return config;
      },
      (error) => Promise.reject(error)
    );

    this.client.interceptors.response.use(
      (response) => response,
      (error: AxiosError<ApiError>) => {
        if (error.response?.status === 401) {
          this.clearToken();
          window.location.href = '/login';
        }
        return Promise.reject(error);
      }
    );
  }

  private getEmailFromToken(): string {
    if (!this.token) return '';
    try {
      const payload = JSON.parse(atob(this.token.split('.')[1]));
      return payload.sub || payload.email || '';
    } catch {
      return '';
    }
  }

  setToken(token: string | null) {
    this.token = token;
    if (token) {
      localStorage.setItem('auth_token', token);
    } else {
      localStorage.removeItem('auth_token');
    }
  }

  getToken(): string | null {
    if (!this.token) {
      this.token = localStorage.getItem('auth_token');
    }
    return this.token;
  }

  clearToken() {
    this.token = null;
    localStorage.removeItem('auth_token');
  }

  isAuthenticated(): boolean {
    return !!this.getToken();
  }

  async register(data: { name: string; email: string; password: string }) {
    const response = await this.client.post('/auth/register', data);
    return response.data;
  }

  async login(data: { email: string; password: string }) {
    const response = await this.client.post('/auth/login', data);
    return response.data;
  }

  async getProducts(params?: {
    category?: string;
    name?: string;
    minPrice?: number;
    maxPrice?: number;
    page?: number;
    size?: number;
  }) {
    const response = await this.client.get('/products', { params });
    return response.data;
  }

  async getProduct(id: number) {
    const response = await this.client.get(`/products/${id}`);
    return response.data;
  }

  async getCategories() {
    const response = await this.client.get('/products/categories');
    return response.data;
  }

  async searchProducts(name: string) {
    const response = await this.client.get('/products/search', { params: { name } });
    return response.data;
  }

  async getProductsByPriceRange(minPrice: number, maxPrice: number) {
    const response = await this.client.get('/products/price-range', { params: { minPrice, maxPrice } });
    return response.data;
  }

  async createProduct(data: {
    name: string;
    description?: string;
    price: number;
    category: string;
    stockQuantity: number;
    imageUrl?: string;
  }) {
    const response = await this.client.post('/products', data);
    return response.data;
  }

  async updateProduct(id: number, data: {
    name: string;
    description?: string;
    price: number;
    category: string;
    stockQuantity: number;
    imageUrl?: string;
  }) {
    const response = await this.client.put(`/products/${id}`, data);
    return response.data;
  }

  async deleteProduct(id: number) {
    const response = await this.client.delete(`/products/${id}`);
    return response.data;
  }

  async getInventory() {
    const response = await this.client.get('/inventory');
    return response.data;
  }

  async getInventoryByProduct(productId: number) {
    const response = await this.client.get(`/inventory/${productId}`);
    return response.data;
  }

  async getLowStock() {
    const response = await this.client.get('/inventory/low-stock');
    return response.data;
  }

  async addStock(productId: number, quantity: number) {
    const response = await this.client.put(`/inventory/${productId}/add-stock`, null, {
      params: { quantity },
    });
    return response.data;
  }

  async placeOrder(data: {
    customerName: string;
    deliveryAddress: string;
    items: { productId: number; quantity: number }[];
  }) {
    const response = await this.client.post('/orders/place', data);
    return response.data;
  }

  async getOrder(orderId: string) {
    const response = await this.client.get(`/orders/${orderId}`);
    return response.data;
  }

  async getMyOrders() {
    const response = await this.client.get('/orders/my-orders');
    return response.data;
  }

  async cancelOrder(orderId: string) {
    const response = await this.client.put(`/orders/${orderId}/cancel`);
    return response.data;
  }

  async processPayment(data: {
    orderId: string;
    customerEmail: string;
    amount: number;
    paymentMethod: string;
  }) {
    const response = await this.client.post('/payments/process', data);
    return response.data;
  }

  async getPaymentByOrderId(orderId: string) {
    const response = await this.client.get(`/payments/order/${orderId}`);
    return response.data;
  }

  async refundPayment(paymentId: string) {
    const response = await this.client.post(`/payments/${paymentId}/refund`);
    return response.data;
  }
}

export const api = new ApiClient();