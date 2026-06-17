import { useEffect, useState } from 'react';
import { Link, useSearchParams } from 'react-router-dom';
import { useProductStore } from '../stores/productStore';
import { Search, SlidersHorizontal, X, ChevronLeft, ChevronRight } from 'lucide-react';
import { formatPrice } from '../utils/format';

const PRICE_RANGES = [
  { label: 'Under ₹2,000', min: 0, max: 2000 },
  { label: '₹2,000 - ₹5,000', min: 2000, max: 5000 },
  { label: '₹5,000 - ₹10,000', min: 5000, max: 10000 },
  { label: '₹10,000 - ₹20,000', min: 10000, max: 20000 },
  { label: 'Over ₹20,000', min: 20000, max: 9999999 },
];

export default function Products() {
  const [searchParams, setSearchParams] = useSearchParams();
  const { products, categories, isLoading, fetchProducts, fetchCategories, filterByCategory, clearFilters } = useProductStore();
  const [searchQuery, setSearchQuery] = useState(searchParams.get('q') || '');
  const [selectedCategory, setSelectedCategory] = useState<string | null>(searchParams.get('category') || null);
  const [selectedPriceRange, setSelectedPriceRange] = useState<{ min: number; max: number } | null>(null);
  const [showFilters, setShowFilters] = useState(false);

  useEffect(() => {
    fetchCategories();
    fetchProducts();
  }, []);

  const handleSearch = (e: React.FormEvent) => {
    e.preventDefault();
    const params = new URLSearchParams();
    if (searchQuery) params.set('q', searchQuery);
    if (selectedCategory) params.set('category', selectedCategory);
    setSearchParams(params);
    fetchProducts();
  };

  const handleCategoryFilter = (category: string | null) => {
    setSelectedCategory(category);
    filterByCategory(category);
    const params = new URLSearchParams(searchParams);
    if (category) params.set('category', category);
    else params.delete('category');
    setSearchParams(params);
  };

  const handlePriceFilter = (range: { min: number; max: number }) => {
    setSelectedPriceRange(range);
    const params = new URLSearchParams(searchParams);
    params.set('minPrice', String(range.min));
    params.set('maxPrice', String(range.max));
    setSearchParams(params);
    fetchProducts();
  };

  const handleClearFilters = () => {
    setSearchQuery('');
    setSelectedCategory(null);
    setSelectedPriceRange(null);
    setSearchParams({});
    clearFilters();
  };

  const hasActiveFilters = selectedCategory || selectedPriceRange || searchQuery;

  return (
    <div className="mx-auto max-w-7xl px-4 sm:px-6 lg:px-8 py-8">
      <div className="flex items-center justify-between mb-6">
        <h1 className="text-2xl font-bold text-gray-900">Products</h1>
        <button
          className="btn-outline lg:hidden"
          onClick={() => setShowFilters(!showFilters)}
        >
          <SlidersHorizontal className="h-5 w-5 mr-2" />
          Filters
        </button>
      </div>

      <form onSubmit={handleSearch} className="mb-8">
        <div className="flex gap-2">
          <div className="relative flex-1">
            <Search className="absolute left-3 top-1/2 -translate-y-1/2 h-5 w-5 text-gray-400" />
            <input
              type="text"
              className="input pl-10"
              placeholder="Search products..."
              value={searchQuery}
              onChange={(e) => setSearchQuery(e.target.value)}
            />
          </div>
          <button type="submit" className="btn-primary">Search</button>
        </div>
      </form>

      <div className="flex gap-8">
        <aside className={`${showFilters ? 'block' : 'hidden'} lg:block w-full lg:w-64 flex-shrink-0`}>
          <div className="space-y-6">
            <div>
              <div className="flex items-center justify-between mb-3">
                <h3 className="font-medium text-gray-900">Categories</h3>
                {selectedCategory && (
                  <button onClick={() => handleCategoryFilter(null)} className="text-sm text-primary-600 hover:text-primary-700">
                    Clear
                  </button>
                )}
              </div>
              <div className="space-y-1">
                <button
                  onClick={() => handleCategoryFilter(null)}
                  className={`block w-full text-left px-3 py-2 rounded-lg text-sm ${
                    !selectedCategory ? 'bg-primary-50 text-primary-600 font-medium' : 'text-gray-600 hover:bg-gray-50'
                  }`}
                >
                  All Categories
                </button>
                {categories.map((category) => (
                  <button
                    key={category}
                    onClick={() => handleCategoryFilter(category)}
                    className={`block w-full text-left px-3 py-2 rounded-lg text-sm ${
                      selectedCategory === category ? 'bg-primary-50 text-primary-600 font-medium' : 'text-gray-600 hover:bg-gray-50'
                    }`}
                  >
                    {category}
                  </button>
                ))}
              </div>
            </div>

            <div>
              <div className="flex items-center justify-between mb-3">
                <h3 className="font-medium text-gray-900">Price Range</h3>
                {selectedPriceRange && (
                  <button onClick={() => { setSelectedPriceRange(null); fetchProducts(); }} className="text-sm text-primary-600 hover:text-primary-700">
                    Clear
                  </button>
                )}
              </div>
              <div className="space-y-1">
                {PRICE_RANGES.map((range) => (
                  <button
                    key={range.label}
                    onClick={() => handlePriceFilter(range)}
                    className={`block w-full text-left px-3 py-2 rounded-lg text-sm ${
                      selectedPriceRange?.min === range.min && selectedPriceRange?.max === range.max
                        ? 'bg-primary-50 text-primary-600 font-medium'
                        : 'text-gray-600 hover:bg-gray-50'
                    }`}
                  >
                    {range.label}
                  </button>
                ))}
              </div>
            </div>
          </div>
        </aside>

        <div className="flex-1">
          {isLoading ? (
            <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-6">
              {[...Array(6)].map((_, i) => (
                <div key={i} className="card animate-pulse">
                  <div className="aspect-square bg-gray-200" />
                  <div className="p-4 space-y-3">
                    <div className="h-4 bg-gray-200 rounded w-3/4" />
                    <div className="h-3 bg-gray-200 rounded w-1/2" />
                    <div className="h-5 bg-gray-200 rounded w-1/4" />
                  </div>
                </div>
              ))}
            </div>
          ) : products.length === 0 ? (
            <div className="text-center py-20">
              <p className="text-gray-500 text-lg mb-4">No products found</p>
              {hasActiveFilters && (
                <button onClick={handleClearFilters} className="btn-primary">
                  <X className="h-4 w-4 mr-2" />
                  Clear Filters
                </button>
              )}
            </div>
          ) : (
            <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-6">
              {products.map((product) => (
                <Link key={product.id} to={`/products/${product.id}`} className="card group">
                  <div className="aspect-square bg-gradient-to-br from-gray-100 to-gray-200 flex items-center justify-center">
                    <span className="text-6xl opacity-50">🛍️</span>
                  </div>
                  <div className="p-4">
                    <span className="badge-gray">{product.category}</span>
                    <h3 className="mt-2 font-medium text-gray-900 group-hover:text-primary-600 transition-colors line-clamp-2">
                      {product.name}
                    </h3>
                    <p className="mt-1 text-sm text-gray-500 line-clamp-1">{product.description}</p>
                    <div className="mt-3 flex items-center justify-between">
                      <span className="text-lg font-bold text-gray-900">{formatPrice(product.price)}</span>
                      {product.stockQuantity > 0 ? (
                        <span className="badge-success">In Stock</span>
                      ) : (
                        <span className="badge-danger">Out of Stock</span>
                      )}
                    </div>
                  </div>
                </Link>
              ))}
            </div>
          )}

          <div className="mt-8 flex items-center justify-center gap-2">
            <button className="btn-outline" disabled>
              <ChevronLeft className="h-4 w-4" />
            </button>
            <button className="btn-primary">1</button>
            <button className="btn-outline">2</button>
            <button className="btn-outline">3</button>
            <button className="btn-outline">
              <ChevronRight className="h-4 w-4" />
            </button>
          </div>
        </div>
      </div>
    </div>
  );
}