import { create } from 'zustand';
import type { Product } from '../types';
import { api } from '../services/api';

interface ProductState {
  products: Product[];
  categories: string[];
  selectedCategory: string | null;
  searchQuery: string;
  priceRange: { min: number; max: number } | null;
  isLoading: boolean;
  error: string | null;
  currentPage: number;
  totalPages: number;
  totalElements: number;
  fetchProducts: (page?: number) => Promise<void>;
  fetchCategories: () => Promise<void>;
  searchProducts: (query: string) => Promise<void>;
  filterByCategory: (category: string | null) => Promise<void>;
  filterByPriceRange: (min: number, max: number) => Promise<void>;
  clearFilters: () => Promise<void>;
  createProduct: (product: Omit<Product, 'id' | 'createdAt' | 'active'>) => Promise<Product>;
  updateProduct: (id: number, product: Partial<Product>) => Promise<Product>;
  deleteProduct: (id: number) => Promise<void>;
}

export const useProductStore = create<ProductState>((set, get) => ({
  products: [],
  categories: [],
  selectedCategory: null,
  searchQuery: '',
  priceRange: null,
  isLoading: false,
  error: null,
  currentPage: 0,
  totalPages: 0,
  totalElements: 0,

  fetchProducts: async (page = 0) => {
    set({ isLoading: true, error: null });
    try {
      const { selectedCategory, searchQuery, priceRange } = get();
      const params: Record<string, string | number> = { page, size: 12 };

      if (selectedCategory) params.category = selectedCategory;
      if (searchQuery) params.name = searchQuery;
      if (priceRange) {
        params.minPrice = priceRange.min;
        params.maxPrice = priceRange.max;
      }

      const response = await api.getProducts(params);
      set({
        products: response.content || response,
        currentPage: response.number || page,
        totalPages: response.totalPages || 1,
        totalElements: response.totalElements || response.length,
        isLoading: false,
      });
    } catch (error) {
      set({ error: 'Failed to fetch products', isLoading: false });
    }
  },

  fetchCategories: async () => {
    try {
      const response = await api.getCategories();
      set({ categories: response });
    } catch (error) {
      console.error('Failed to fetch categories:', error);
    }
  },

  searchProducts: async (query: string) => {
    set({ searchQuery: query, currentPage: 0 });
    await get().fetchProducts(0);
  },

  filterByCategory: async (category: string | null) => {
    set({ selectedCategory: category, currentPage: 0 });
    await get().fetchProducts(0);
  },

  filterByPriceRange: async (min: number, max: number) => {
    set({ priceRange: { min, max }, currentPage: 0 });
    await get().fetchProducts(0);
  },

  clearFilters: async () => {
    set({ selectedCategory: null, searchQuery: '', priceRange: null, currentPage: 0 });
    await get().fetchProducts(0);
  },

  createProduct: async (productData) => {
    const response = await api.createProduct(productData);
    set((state) => ({ products: [response, ...state.products] }));
    return response;
  },

  updateProduct: async (id, productData) => {
    const response = await api.updateProduct(id, productData);
    set((state) => ({
      products: state.products.map((p) => (p.id === id ? response : p)),
    }));
    return response;
  },

  deleteProduct: async (id) => {
    await api.deleteProduct(id);
    set((state) => ({ products: state.products.filter((p) => p.id !== id) }));
  },
}));