import { useEffect, useState } from 'react';
import { useParams, Link } from 'react-router-dom';
import { api } from '../services/api';
import { useOrderStore } from '../stores/orderStore';
import type { Order, Payment } from '../types';
import toast from 'react-hot-toast';
import { Package, CreditCard, MapPin, User, Calendar, ArrowLeft, XCircle } from 'lucide-react';
import { formatPrice } from '../utils/format';

const STATUS_COLORS: Record<string, string> = {
  PENDING: 'badge-warning',
  CONFIRMED: 'badge-info',
  SHIPPED: 'badge-info',
  DELIVERED: 'badge-success',
  CANCELLED: 'badge-danger',
};

export default function OrderDetail() {
  const { id } = useParams<{ id: string }>();
  const { cancelOrder } = useOrderStore();
  const [order, setOrder] = useState<Order | null>(null);
  const [payment, setPayment] = useState<Payment | null>(null);
  const [isLoading, setIsLoading] = useState(true);
  const [isCancelling, setIsCancelling] = useState(false);

  useEffect(() => {
    const fetchData = async () => {
      if (!id) return;
      setIsLoading(true);
      try {
        const orderData = await api.getOrder(id);
        setOrder(orderData);
        try {
          const paymentData = await api.getPaymentByOrderId(id);
          setPayment(paymentData);
        } catch {
          // Payment may not exist yet
        }
      } catch {
        toast.error('Failed to load order');
      } finally {
        setIsLoading(false);
      }
    };
    fetchData();
  }, [id]);

  const handleCancel = async () => {
    if (!order) return;
    setIsCancelling(true);
    try {
      const updatedOrder = await cancelOrder(order.orderId);
      setOrder(updatedOrder);
      toast.success('Order cancelled successfully');
    } catch {
      toast.error('Failed to cancel order');
    } finally {
      setIsCancelling(false);
    }
  };

  if (isLoading) {
    return (
      <div className="mx-auto max-w-4xl px-4 sm:px-6 lg:px-8 py-8">
        <div className="animate-pulse space-y-6">
          <div className="h-8 bg-gray-200 rounded w-1/3" />
          <div className="h-40 bg-gray-200 rounded-xl" />
          <div className="h-60 bg-gray-200 rounded-xl" />
        </div>
      </div>
    );
  }

  if (!order) {
    return (
      <div className="mx-auto max-w-4xl px-4 sm:px-6 lg:px-8 py-20 text-center">
        <p className="text-gray-500 text-lg">Order not found</p>
        <Link to="/orders" className="btn-primary mt-4 inline-flex">
          <ArrowLeft className="h-4 w-4 mr-2" />
          Back to Orders
        </Link>
      </div>
    );
  }

  return (
    <div className="mx-auto max-w-4xl px-4 sm:px-6 lg:px-8 py-8">
      <Link to="/orders" className="inline-flex items-center text-sm text-gray-500 hover:text-primary-600 mb-6">
        <ArrowLeft className="h-4 w-4 mr-1" />
        Back to Orders
      </Link>

      <div className="flex items-center justify-between mb-8">
        <div>
          <h1 className="text-2xl font-bold text-gray-900">Order #{order.orderId}</h1>
          <div className="flex items-center gap-2 mt-1 text-sm text-gray-500">
            <Calendar className="h-4 w-4" />
            {new Date(order.createdAt).toLocaleDateString('en-US', {
              year: 'numeric', month: 'long', day: 'numeric', hour: '2-digit', minute: '2-digit',
            })}
          </div>
        </div>
        {order.status === 'PENDING' && (
          <button onClick={handleCancel} className="btn-danger" disabled={isCancelling}>
            <XCircle className="h-4 w-4 mr-2" />
            {isCancelling ? 'Cancelling...' : 'Cancel Order'}
          </button>
        )}
      </div>

      <div className="space-y-6">
        <div className="card p-6">
          <h2 className="text-lg font-semibold text-gray-900 mb-4">Order Status</h2>
          <div className="flex items-center gap-3">
            <span className={STATUS_COLORS[order.status]}>{order.status}</span>
            <span className="text-2xl font-bold text-gray-900">{formatPrice(order.totalAmount)}</span>
          </div>
        </div>

        <div className="grid grid-cols-1 sm:grid-cols-3 gap-4">
          <div className="card p-4">
            <div className="flex items-center gap-2 text-sm text-gray-500 mb-2">
              <User className="h-4 w-4" />
              Customer
            </div>
            <p className="font-medium text-gray-900">{order.customerName}</p>
            <p className="text-sm text-gray-500">{order.customerEmail}</p>
          </div>
          <div className="card p-4">
            <div className="flex items-center gap-2 text-sm text-gray-500 mb-2">
              <MapPin className="h-4 w-4" />
              Delivery
            </div>
            <p className="font-medium text-gray-900">{order.deliveryAddress}</p>
          </div>
          <div className="card p-4">
            <div className="flex items-center gap-2 text-sm text-gray-500 mb-2">
              <CreditCard className="h-4 w-4" />
              Payment
            </div>
            {payment ? (
              <>
                <p className="font-medium text-gray-900">{payment.paymentMethod}</p>
                <span className={payment.status === 'SUCCESS' ? 'badge-success' : 'badge-warning'}>
                  {payment.status}
                </span>
              </>
            ) : (
              <p className="text-sm text-gray-500">Payment pending</p>
            )}
          </div>
        </div>

        <div className="card overflow-hidden">
          <div className="p-6">
            <h2 className="text-lg font-semibold text-gray-900 mb-4">
              Order Items ({order.items.length})
            </h2>
          </div>
          <div className="divide-y">
            {order.items.map((item) => (
              <div key={item.id} className="px-6 py-4 flex items-center justify-between">
                <div className="flex items-center gap-4">
                  <div className="h-10 w-10 rounded-lg bg-gray-100 flex items-center justify-center">
                    <Package className="h-5 w-5 text-gray-600" />
                  </div>
                  <div>
                    <p className="font-medium text-gray-900">{item.productName}</p>
                    <p className="text-sm text-gray-500">Qty: {item.quantity}</p>
                  </div>
                </div>
                <p className="font-medium text-gray-900">{formatPrice(item.totalPrice)}</p>
              </div>
            ))}
          </div>
          <div className="px-6 py-4 bg-gray-50 flex items-center justify-between">
            <span className="font-semibold text-gray-900">Total</span>
            <span className="text-lg font-bold text-primary-600">{formatPrice(order.totalAmount)}</span>
          </div>
        </div>
      </div>
    </div>
  );
}