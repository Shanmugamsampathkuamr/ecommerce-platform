import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { api } from '../../services/api';
import type { Product, Inventory } from '../../types';
import { Package, Box, AlertTriangle, DollarSign } from 'lucide-react';
import { formatPrice } from '../../utils/format';

export default function AdminDashboard() {
  const [products, setProducts] = useState<Product[]>([]);
  const [inventory, setInventory] = useState<Inventory[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const fetchData = async () => {
      try {
        const [productsData, inventoryData] = await Promise.all([
          api.getProducts(),
          api.getInventory(),
        ]);
        setProducts(Array.isArray(productsData) ? productsData : productsData.content || []);
        setInventory(Array.isArray(inventoryData) ? inventoryData : []);
      } catch (error) {
        console.error('Failed to load admin data:', error);
      } finally {
        setLoading(false);
      }
    };
    fetchData();
  }, []);

  const lowStockItems = inventory.filter((item) => item.lowStock);
  const totalValue = products.reduce((sum, p) => sum + p.price * (p.stockQuantity || 0), 0);

  const stats = [
    {
      label: 'Total Products',
      value: products.length,
      icon: Package,
      color: 'bg-blue-500',
      link: '/admin/products',
    },
    {
      label: 'Inventory Items',
      value: inventory.length,
      icon: Box,
      color: 'bg-purple-500',
      link: '/admin/inventory',
    },
    {
      label: 'Low Stock Alerts',
      value: lowStockItems.length,
      icon: AlertTriangle,
      color: 'bg-red-500',
      link: '/admin/inventory',
    },
    {
      label: 'Total Inventory Value',
      value: formatPrice(totalValue),
      icon: DollarSign,
      color: 'bg-green-500',
      link: '/admin/products',
    },
  ];

  if (loading) {
    return (
      <div className="mx-auto max-w-7xl px-4 sm:px-6 lg:px-8 py-8">
        <h1 className="text-2xl font-bold text-gray-900 mb-8">Admin Dashboard</h1>
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-6">
          {[...Array(4)].map((_, i) => (
            <div key={i} className="card animate-pulse p-6">
              <div className="h-12 w-12 bg-gray-200 rounded-xl mb-4" />
              <div className="h-4 bg-gray-200 rounded w-1/2 mb-2" />
              <div className="h-8 bg-gray-200 rounded w-3/4" />
            </div>
          ))}
        </div>
      </div>
    );
  }

  return (
    <div className="mx-auto max-w-7xl px-4 sm:px-6 lg:px-8 py-8">
      <h1 className="text-2xl font-bold text-gray-900 mb-8">Admin Dashboard</h1>

      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-6 mb-8">
        {stats.map((stat) => (
          <Link key={stat.label} to={stat.link} className="card p-6 hover:shadow-md transition-shadow">
            <div className={`h-12 w-12 ${stat.color} rounded-xl flex items-center justify-center mb-4`}>
              <stat.icon className="h-6 w-6 text-white" />
            </div>
            <p className="text-sm text-gray-500">{stat.label}</p>
            <p className="text-2xl font-bold text-gray-900 mt-1">{stat.value}</p>
          </Link>
        ))}
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        <div className="card">
          <div className="p-6 border-b">
            <h2 className="text-lg font-semibold text-gray-900">Low Stock Items</h2>
          </div>
          <div className="divide-y">
            {lowStockItems.length === 0 ? (
              <div className="p-6 text-center text-gray-500">No low stock items</div>
            ) : (
              lowStockItems.slice(0, 5).map((item) => (
                <div key={item.id} className="px-6 py-4 flex items-center justify-between">
                  <div>
                    <p className="font-medium text-gray-900">{item.productName}</p>
                    <p className="text-sm text-gray-500">Product ID: {item.productId}</p>
                  </div>
                  <span className="badge-danger">{item.availableQuantity} left</span>
                </div>
              ))
            )}
          </div>
        </div>

        <div className="card">
          <div className="p-6 border-b">
            <h2 className="text-lg font-semibold text-gray-900">Quick Actions</h2>
          </div>
          <div className="p-6 space-y-3">
            <Link to="/admin/products" className="btn-primary w-full justify-center">Manage Products</Link>
            <Link to="/admin/inventory" className="btn-outline w-full justify-center">Manage Inventory</Link>
          </div>
        </div>
      </div>
    </div>
  );
}