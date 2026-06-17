import { useEffect } from 'react';
import { Link } from 'react-router-dom';
import { useOrderStore } from '../stores/orderStore';
import { Package, ArrowRight, Clock } from 'lucide-react';
import { formatPrice } from '../utils/format';

const STATUS_COLORS: Record<string, string> = {
  PENDING: 'badge-warning',
  CONFIRMED: 'badge-info',
  SHIPPED: 'badge-info',
  DELIVERED: 'badge-success',
  CANCELLED: 'badge-danger',
};

export default function Orders() {
  const { orders, isLoading, fetchMyOrders } = useOrderStore();

  useEffect(() => {
    fetchMyOrders();
  }, []);

  return (
    <div className="mx-auto max-w-7xl px-4 sm:px-6 lg:px-8 py-8">
      <h1 className="text-2xl font-bold text-gray-900 mb-8">My Orders</h1>

      {isLoading ? (
        <div className="space-y-4">
          {[...Array(3)].map((_, i) => (
            <div key={i} className="card animate-pulse p-6">
              <div className="h-5 bg-gray-200 rounded w-1/3 mb-3" />
              <div className="h-4 bg-gray-200 rounded w-1/4" />
            </div>
          ))}
        </div>
      ) : orders.length === 0 ? (
        <div className="text-center py-20">
          <div className="mx-auto mb-6 flex h-20 w-20 items-center justify-center rounded-full bg-gray-100">
            <Package className="h-10 w-10 text-gray-400" />
          </div>
          <h2 className="text-xl font-semibold text-gray-900 mb-2">No orders yet</h2>
          <p className="text-gray-500 mb-8">Start shopping to see your orders here</p>
          <Link to="/products" className="btn-primary inline-flex">
            Browse Products
          </Link>
        </div>
      ) : (
        <div className="space-y-4">
          {orders.map((order) => (
            <Link key={order.orderId} to={`/orders/${order.orderId}`} className="card block p-6 hover:shadow-md transition-shadow">
              <div className="flex items-center justify-between flex-wrap gap-4">
                <div className="flex items-center gap-4">
                  <div className="h-12 w-12 rounded-lg bg-primary-50 flex items-center justify-center">
                    <Package className="h-6 w-6 text-primary-600" />
                  </div>
                  <div>
                    <p className="font-medium text-gray-900">Order #{order.orderId}</p>
                    <div className="flex items-center gap-2 mt-1 text-sm text-gray-500">
                      <Clock className="h-4 w-4" />
                      {new Date(order.createdAt).toLocaleDateString()}
                    </div>
                  </div>
                </div>
                <div className="flex items-center gap-4">
                  <span className={STATUS_COLORS[order.status] || 'badge-gray'}>{order.status}</span>
                  <span className="text-lg font-bold text-gray-900">{formatPrice(order.totalAmount)}</span>
                  <ArrowRight className="h-5 w-5 text-gray-400" />
                </div>
              </div>
              <div className="mt-3 text-sm text-gray-500">
                {order.items.length} item(s) &middot; {order.deliveryAddress}
              </div>
            </Link>
          ))}
        </div>
      )}
    </div>
  );
}