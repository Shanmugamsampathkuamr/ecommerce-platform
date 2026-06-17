import { create } from 'zustand';
import type { Order, OrderRequest } from '../types';
import { api } from '../services/api';

interface OrderState {
  orders: Order[];
  currentOrder: Order | null;
  isLoading: boolean;
  error: string | null;
  fetchMyOrders: () => Promise<void>;
  fetchOrder: (orderId: string) => Promise<void>;
  placeOrder: (data: OrderRequest) => Promise<Order>;
  cancelOrder: (orderId: string) => Promise<void>;
  clearCurrentOrder: () => void;
}

export const useOrderStore = create<OrderState>((set, get) => ({
  orders: [],
  currentOrder: null,
  isLoading: false,
  error: null,

  fetchMyOrders: async () => {
    set({ isLoading: true, error: null });
    try {
      const response = await api.getMyOrders();
      set({ orders: response, isLoading: false });
    } catch (error) {
      set({ error: 'Failed to fetch orders', isLoading: false });
    }
  },

  fetchOrder: async (orderId: string) => {
    set({ isLoading: true, error: null });
    try {
      const response = await api.getOrder(orderId);
      set({ currentOrder: response, isLoading: false });
    } catch (error) {
      set({ error: 'Failed to fetch order', isLoading: false });
    }
  },

  placeOrder: async (data: OrderRequest) => {
    set({ isLoading: true, error: null });
    try {
      const response = await api.placeOrder(data);
      set((state) => ({ orders: [response, ...state.orders], isLoading: false }));
      return response;
    } catch (error) {
      set({ error: 'Failed to place order', isLoading: false });
      throw error;
    }
  },

  cancelOrder: async (orderId: string) => {
    set({ isLoading: true, error: null });
    try {
      const response = await api.cancelOrder(orderId);
      set((state) => ({
        orders: state.orders.map((o) => (o.orderId === orderId ? response : o)),
        currentOrder: state.currentOrder?.orderId === orderId ? response : state.currentOrder,
        isLoading: false,
      }));
    } catch (error) {
      set({ error: 'Failed to cancel order', isLoading: false });
      throw error;
    }
  },

  clearCurrentOrder: () => set({ currentOrder: null }),
}));