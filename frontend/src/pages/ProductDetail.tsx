import { useEffect, useState } from 'react';
import { useParams, Link } from 'react-router-dom';
import { api } from '../services/api';
import { useCartStore } from '../stores/cartStore';
import type { Product, Inventory } from '../types';
import toast from 'react-hot-toast';
import { ShoppingCart, ArrowLeft, Minus, Plus, Package, Tag } from 'lucide-react';
import { formatPrice } from '../utils/format';

export default function ProductDetail() {
  const { id } = useParams<{ id: string }>();
  const { addItem } = useCartStore();
  const [product, setProduct] = useState<Product | null>(null);
  const [inventory, setInventory] = useState<Inventory | null>(null);
  const [quantity, setQuantity] = useState(1);
  const [isLoading, setIsLoading] = useState(true);

  useEffect(() => {
    const fetchData = async () => {
      if (!id) return;
      setIsLoading(true);
      try {
        const productData = await api.getProduct(Number(id));
        setProduct(productData);
        try {
          const inventoryData = await api.getInventoryByProduct(Number(id));
          setInventory(inventoryData);
        } catch {
          // Inventory might not exist for all products
        }
      } catch (error) {
        toast.error('Failed to load product');
      } finally {
        setIsLoading(false);
      }
    };
    fetchData();
  }, [id]);

  const handleAddToCart = () => {
    if (!product) return;
    addItem(product, quantity);
    toast.success(`${product.name} added to cart!`);
  };

  if (isLoading) {
    return (
      <div className="mx-auto max-w-7xl px-4 sm:px-6 lg:px-8 py-8">
        <div className="animate-pulse">
          <div className="h-8 w-32 bg-gray-200 rounded mb-8" />
          <div className="grid grid-cols-1 md:grid-cols-2 gap-8">
            <div className="aspect-square bg-gray-200 rounded-xl" />
            <div className="space-y-4">
              <div className="h-8 bg-gray-200 rounded w-3/4" />
              <div className="h-4 bg-gray-200 rounded w-1/4" />
              <div className="h-20 bg-gray-200 rounded" />
              <div className="h-10 bg-gray-200 rounded w-1/3" />
            </div>
          </div>
        </div>
      </div>
    );
  }

  if (!product) {
    return (
      <div className="mx-auto max-w-7xl px-4 sm:px-6 lg:px-8 py-20 text-center">
        <p className="text-gray-500 text-lg">Product not found</p>
        <Link to="/products" className="btn-primary mt-4 inline-flex">
          <ArrowLeft className="h-4 w-4 mr-2" />
          Back to Products
        </Link>
      </div>
    );
  }

  return (
    <div className="mx-auto max-w-7xl px-4 sm:px-6 lg:px-8 py-8">
      <Link to="/products" className="inline-flex items-center text-sm text-gray-500 hover:text-primary-600 mb-6">
        <ArrowLeft className="h-4 w-4 mr-1" />
        Back to Products
      </Link>

      <div className="grid grid-cols-1 md:grid-cols-2 gap-8 lg:gap-12">
        <div className="aspect-square rounded-xl bg-gradient-to-br from-gray-100 to-gray-200 flex items-center justify-center">
          <span className="text-8xl opacity-40">🛍️</span>
        </div>

        <div>
          <div className="flex items-center gap-2 mb-2">
            <Tag className="h-4 w-4 text-primary-600" />
            <span className="badge-gray">{product.category}</span>
          </div>

          <h1 className="text-2xl lg:text-3xl font-bold text-gray-900">{product.name}</h1>

          <p className="mt-4 text-3xl font-bold text-primary-600">{formatPrice(product.price)}</p>

          <div className="mt-6 space-y-3">
            <div className="flex items-center gap-2 text-sm text-gray-600">
              <Package className="h-4 w-4" />
              {inventory ? (
                inventory.availableQuantity > 0 ? (
                  <span className="badge-success">{inventory.availableQuantity} available</span>
                ) : (
                  <span className="badge-danger">Out of stock</span>
                )
              ) : (
                <span className={product.stockQuantity > 0 ? 'badge-success' : 'badge-danger'}>
                  {product.stockQuantity > 0 ? `${product.stockQuantity} in stock` : 'Out of stock'}
                </span>
              )}
            </div>
          </div>

          <p className="mt-6 text-gray-600 leading-relaxed">{product.description}</p>

          <div className="mt-8 space-y-4">
            <div className="flex items-center gap-4">
              <span className="text-sm font-medium text-gray-700">Quantity:</span>
              <div className="flex items-center gap-2">
                <button
                  onClick={() => setQuantity(Math.max(1, quantity - 1))}
                  className="btn-outline p-2"
                >
                  <Minus className="h-4 w-4" />
                </button>
                <span className="w-12 text-center font-medium">{quantity}</span>
                <button
                  onClick={() => setQuantity(quantity + 1)}
                  className="btn-outline p-2"
                >
                  <Plus className="h-4 w-4" />
                </button>
              </div>
            </div>

            <button onClick={handleAddToCart} className="btn-primary w-full py-3 text-lg">
              <ShoppingCart className="h-5 w-5 mr-2" />
              Add to Cart - {formatPrice(product.price * quantity)}
            </button>
          </div>

          <div className="mt-8 p-4 bg-gray-50 rounded-xl">
            <h3 className="font-medium text-gray-900 mb-2">Product Details</h3>
            <ul className="text-sm text-gray-600 space-y-1">
              <li>Product ID: {product.id}</li>
              <li>Category: {product.category}</li>
              <li>Created: {new Date(product.createdAt).toLocaleDateString()}</li>
            </ul>
          </div>
        </div>
      </div>
    </div>
  );
}