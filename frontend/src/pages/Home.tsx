import { Link } from 'react-router-dom';
import { ShoppingCart, Truck, Shield, RotateCcw, ArrowRight } from 'lucide-react';

export default function Home() {
  const features = [
    {
      icon: ShoppingCart,
      title: 'Wide Selection',
      description: 'Browse thousands of products across multiple categories with real-time inventory updates.',
    },
    {
      icon: Truck,
      title: 'Fast Delivery',
      description: 'Enjoy quick and reliable shipping with order tracking from warehouse to your doorstep.',
    },
    {
      icon: Shield,
      title: 'Secure Payments',
      description: 'Multiple payment options with enterprise-grade encryption and fraud protection.',
    },
    {
      icon: RotateCcw,
      title: 'Easy Returns',
      description: 'Hassle-free 30-day return policy with instant refunds to your original payment method.',
    },
  ];

  const categories = [
    { name: 'Electronics', count: 150, icon: '📱' },
    { name: 'Clothing', count: 200, icon: '👕' },
    { name: 'Home & Garden', count: 120, icon: '🏠' },
    { name: 'Sports', count: 80, icon: '⚽' },
    { name: 'Books', count: 300, icon: '📚' },
    { name: 'Beauty', count: 90, icon: '💄' },
  ];

  return (
    <div className="flex flex-col">
      <section className="relative overflow-hidden bg-gradient-to-b from-primary-50 to-white py-20 sm:py-32">
        <div className="mx-auto max-w-7xl px-4 sm:px-6 lg:px-8">
          <div className="text-center">
            <h1 className="text-4xl sm:text-5xl lg:text-6xl font-bold tracking-tight text-gray-900">
              Discover Amazing Products
              <span className="block text-primary-600">At Great Prices</span>
            </h1>
            <p className="mt-6 text-lg sm:text-xl text-gray-600 max-w-2xl mx-auto">
              Shop from thousands of quality products across electronics, fashion, home goods, and more.
              Fast shipping, secure payments, and easy returns.
            </p>
            <div className="mt-10 flex flex-col sm:flex-row items-center justify-center gap-4">
              <Link to="/products" className="btn-primary text-lg px-8 py-3">
                Shop Now
                <ArrowRight className="ml-2 h-5 w-5" />
              </Link>
              <Link to="/products" className="btn-outline text-lg px-8 py-3">
                Browse Categories
              </Link>
            </div>
          </div>
        </div>
      </section>

      <section className="py-16 sm:py-24 bg-white">
        <div className="mx-auto max-w-7xl px-4 sm:px-6 lg:px-8">
          <div className="text-center mb-16">
            <h2 className="text-3xl sm:text-4xl font-bold text-gray-900">Why Choose Us</h2>
            <p className="mt-4 text-lg text-gray-600">We&apos;re committed to providing the best shopping experience</p>
          </div>
          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-8">
            {features.map((feature, index) => (
              <div key={index} className="text-center p-6">
                <div className="mx-auto mb-4 flex h-14 w-14 items-center justify-center rounded-xl bg-primary-100 text-primary-600">
                  <feature.icon className="h-7 w-7" />
                </div>
                <h3 className="text-lg font-semibold text-gray-900">{feature.title}</h3>
                <p className="mt-2 text-gray-600">{feature.description}</p>
              </div>
            ))}
          </div>
        </div>
      </section>

      <section className="py-16 sm:py-24 bg-gray-50">
        <div className="mx-auto max-w-7xl px-4 sm:px-6 lg:px-8">
          <div className="flex items-center justify-between mb-12">
            <div>
              <h2 className="text-3xl sm:text-4xl font-bold text-gray-900">Shop by Category</h2>
              <p className="mt-2 text-gray-600">Explore our most popular categories</p>
            </div>
            <Link to="/products" className="btn-outline">
              View All
              <ArrowRight className="ml-2 h-4 w-4" />
            </Link>
          </div>
          <div className="grid grid-cols-2 md:grid-cols-3 lg:grid-cols-6 gap-4">
            {categories.map((category, index) => (
              <Link
                key={index}
                to={`/products?category=${encodeURIComponent(category.name)}`}
                className="group card p-6 text-center hover:shadow-lg"
              >
                <div className="text-4xl mb-3">{category.icon}</div>
                <h3 className="font-medium text-gray-900 group-hover:text-primary-600 transition-colors">
                  {category.name}
                </h3>
                <p className="mt-1 text-sm text-gray-500">{category.count} products</p>
              </Link>
            ))}
          </div>
        </div>
      </section>

      <section className="py-16 sm:py-24 bg-primary-600">
        <div className="mx-auto max-w-7xl px-4 sm:px-6 lg:px-8 text-center">
          <h2 className="text-3xl sm:text-4xl font-bold text-white">Ready to Start Shopping?</h2>
          <p className="mt-4 text-lg text-primary-100 max-w-2xl mx-auto">
            Join thousands of satisfied customers and discover your next favorite product today.
          </p>
          <div className="mt-10 flex flex-col sm:flex-row items-center justify-center gap-4">
            <Link to="/register" className="btn bg-white text-primary-600 hover:bg-primary-50 text-lg px-8 py-3">
              Create Free Account
            </Link>
            <Link to="/products" className="btn border-2 border-white text-white hover:bg-primary-700 text-lg px-8 py-3">
              Browse Products
            </Link>
          </div>
        </div>
      </section>
    </div>
  );
}