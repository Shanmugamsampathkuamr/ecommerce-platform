import { useState, useEffect } from 'react';
import { api } from '../../services/api';
import type { Inventory } from '../../types';
import toast from 'react-hot-toast';
import { Package, AlertTriangle, Plus, X } from 'lucide-react';

export default function AdminInventory() {
  const [inventory, setInventory] = useState<Inventory[]>([]);
  const [isLoading, setIsLoading] = useState(true);
  const [showAddStock, setShowAddStock] = useState(false);
  const [addStockForm, setAddStockForm] = useState({ productId: 0, quantity: 0 });

  useEffect(() => {
    fetchInventory();
  }, []);

  const fetchInventory = async () => {
    try {
      const data = await api.getInventory();
      setInventory(Array.isArray(data) ? data : []);
    } catch {
      toast.error('Failed to load inventory');
    } finally {
      setIsLoading(false);
    }
  };

  const handleAddStock = async (e: React.FormEvent) => {
    e.preventDefault();
    if (addStockForm.quantity <= 0) {
      toast.error('Quantity must be positive');
      return;
    }
    try {
      await api.addStock(addStockForm.productId, addStockForm.quantity);
      toast.success('Stock added!');
      setShowAddStock(false);
      setAddStockForm({ productId: 0, quantity: 0 });
      fetchInventory();
    } catch {
      toast.error('Failed to add stock');
    }
  };

  const lowStockItems = inventory.filter((item) => item.lowStock);

  return (
    <div className="mx-auto max-w-7xl px-4 sm:px-6 lg:px-8 py-8">
      <div className="flex items-center justify-between mb-8">
        <div>
          <h1 className="text-2xl font-bold text-gray-900">Inventory Management</h1>
          {lowStockItems.length > 0 && (
            <p className="text-sm text-red-600 mt-1 flex items-center gap-1">
              <AlertTriangle className="h-4 w-4" />
              {lowStockItems.length} item(s) low on stock
            </p>
          )}
        </div>
        <button onClick={() => setShowAddStock(true)} className="btn-primary">
          <Plus className="h-5 w-5 mr-2" />
          Add Stock
        </button>
      </div>

      {showAddStock && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/50 p-4">
          <div className="bg-white rounded-xl w-full max-w-md">
            <div className="p-6 border-b flex items-center justify-between">
              <h2 className="text-lg font-semibold">Add Stock</h2>
              <button onClick={() => setShowAddStock(false)}><X className="h-5 w-5 text-gray-500" /></button>
            </div>
            <form onSubmit={handleAddStock} className="p-6 space-y-4">
              <div>
                <label className="label">Product ID</label>
                <input type="number" className="input" value={addStockForm.productId || ''} onChange={(e) => setAddStockForm({ ...addStockForm, productId: Number(e.target.value) })} required />
              </div>
              <div>
                <label className="label">Quantity to Add</label>
                <input type="number" className="input" value={addStockForm.quantity || ''} onChange={(e) => setAddStockForm({ ...addStockForm, quantity: Number(e.target.value) })} required />
              </div>
              <div className="flex gap-3 pt-2">
                <button type="submit" className="btn-primary flex-1">Add Stock</button>
                <button type="button" onClick={() => setShowAddStock(false)} className="btn-outline flex-1">Cancel</button>
              </div>
            </form>
          </div>
        </div>
      )}

      {isLoading ? (
        <div className="space-y-4">
          {[...Array(5)].map((_, i) => (
            <div key={i} className="card animate-pulse p-4"><div className="h-6 bg-gray-200 rounded w-3/4" /></div>
          ))}
        </div>
      ) : (
        <div className="card overflow-hidden">
          <div className="overflow-x-auto">
            <table className="w-full">
              <thead>
                <tr className="bg-gray-50 text-left text-sm font-medium text-gray-500">
                  <th className="px-6 py-3">Product</th>
                  <th className="px-6 py-3">Available</th>
                  <th className="px-6 py-3">Reserved</th>
                  <th className="px-6 py-3">Total</th>
                  <th className="px-6 py-3">Reorder Level</th>
                  <th className="px-6 py-3">Status</th>
                  <th className="px-6 py-3">Location</th>
                </tr>
              </thead>
              <tbody className="divide-y">
                {inventory.map((item) => (
                  <tr key={item.id} className="hover:bg-gray-50">
                    <td className="px-6 py-4">
                      <div className="flex items-center gap-3">
                        <div className="h-10 w-10 rounded-lg bg-gray-100 flex items-center justify-center">
                          <Package className="h-5 w-5 text-gray-600" />
                        </div>
                        <div>
                          <p className="font-medium text-gray-900">{item.productName}</p>
                          <p className="text-sm text-gray-500">ID: {item.productId}</p>
                        </div>
                      </div>
                    </td>
                    <td className="px-6 py-4 font-medium text-green-600">{item.availableQuantity}</td>
                    <td className="px-6 py-4">{item.reservedQuantity}</td>
                    <td className="px-6 py-4 font-medium">{item.totalQuantity}</td>
                    <td className="px-6 py-4">{item.reorderLevel}</td>
                    <td className="px-6 py-4">
                      {item.lowStock ? (
                        <span className="badge-danger">Low Stock</span>
                      ) : (
                        <span className="badge-success">In Stock</span>
                      )}
                    </td>
                    <td className="px-6 py-4 text-sm text-gray-500">{item.warehouseLocation || 'N/A'}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}
    </div>
  );
}