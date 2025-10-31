'use client';

import { useEffect, useState } from 'react';
import { useRouter } from 'next/navigation';
import Link from 'next/link';
import useSWR from 'swr';
import { useAuth } from '@/lib/auth-context';
import { useCart } from '@/lib/cart-context';
import { apiFetch, API_ENDPOINTS } from '@/lib/api-client';
import { Card, CardContent } from '@/components/ui/card';
import { Button } from '@/components/ui/button';
import { Badge } from '@/components/ui/badge';
import { ArrowLeft, ShoppingCart, Dumbbell, Plus, Minus } from 'lucide-react';
import type { Product } from '@/lib/types';

const fetcher = (url: string) => apiFetch(url);

export default function ProductDetailPage({ params }: { params: { id: string } }) {
  const router = useRouter();
  const { user, isLoading, isAuthenticated } = useAuth();
  const { addToCart, cart } = useCart();
  const [quantity, setQuantity] = useState(1);
  const [showAddedNotification, setShowAddedNotification] = useState(false);
  const productId = params.id;

  useEffect(() => {
    if (!isLoading && !isAuthenticated) {
      router.push('/auth/login');
    }
  }, [isLoading, isAuthenticated, router]);

  // Fetch product details
  const { data: product, error: productError } = useSWR<Product>(
    isAuthenticated && productId ? `${API_ENDPOINTS.marketplace}/${productId}` : null,
    fetcher
  );

  const formatPrice = (price: number) => {
    return new Intl.NumberFormat('en-US', {
      style: 'currency',
      currency: 'USD',
    }).format(price);
  };

  const formatCategoryName = (category: string) => {
    return category
      .split('-')
      .map(word => word.charAt(0).toUpperCase() + word.slice(1))
      .join(' ');
  };

  const formatDate = (dateString: string) => {
    return new Date(dateString).toLocaleDateString('en-US', {
      year: 'numeric',
      month: 'long',
      day: 'numeric',
    });
  };

  const handleAddToCart = () => {
    if (product) {
      for (let i = 0; i < quantity; i++) {
        addToCart({
          productId: product.id,
          name: product.name,
          price: product.price,
          imageUrl: product.imageUrl,
          category: product.category,
        });
      }
      setShowAddedNotification(true);
      setTimeout(() => setShowAddedNotification(false), 3000);
    }
  };

  const cartItemCount = cart.find(item => item.productId === productId)?.quantity || 0;

  if (isLoading) {
    return (
      <div className="min-h-screen flex items-center justify-center">
        <p>Loading...</p>
      </div>
    );
  }

  if (!isAuthenticated) {
    return null;
  }

  return (
    <div className="min-h-screen bg-[hsl(var(--background))]">
      {/* Header */}
      <header className="border-b border-[hsl(var(--border))] bg-gradient-to-r from-purple-600 to-blue-600 shadow-lg">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-4 flex items-center justify-between">
          <div className="flex items-center space-x-4">
            <div className="bg-white/20 p-2 rounded-lg backdrop-blur-sm">
              <Dumbbell className="h-8 w-8 text-white" />
            </div>
            <div>
              <h1 className="text-2xl font-bold text-white">Pump Fiction</h1>
              <p className="text-sm text-white/80">Marketplace</p>
            </div>
          </div>
          <nav className="flex gap-2 items-center">
            <Link href="/dashboard">
              <Button variant="ghost" size="sm" className="text-white hover:bg-white/20">Dashboard</Button>
            </Link>
            <Link href="/workouts">
              <Button variant="ghost" size="sm" className="text-white hover:bg-white/20">Workouts</Button>
            </Link>
            <Link href="/marketplace">
              <Button variant="ghost" size="sm" className="text-white hover:bg-white/20">Marketplace</Button>
            </Link>
            <Link href="/progress">
              <Button variant="ghost" size="sm" className="text-white hover:bg-white/20">Progress</Button>
            </Link>
            <Link href="/profile">
              <Button variant="ghost" size="sm" className="text-white hover:bg-white/20">Profile</Button>
            </Link>
            <Link href="/marketplace/cart">
              <Button variant="ghost" size="sm" className="text-white hover:bg-white/20 relative">
                <ShoppingCart className="h-4 w-4 mr-1" />
                Cart
                {cart.length > 0 && (
                  <span className="absolute -top-1 -right-1 bg-red-500 text-white text-xs rounded-full h-5 w-5 flex items-center justify-center">
                    {cart.reduce((sum, item) => sum + item.quantity, 0)}
                  </span>
                )}
              </Button>
            </Link>
          </nav>
        </div>
      </header>

      {/* Main Content */}
      <main className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
        {/* Back Button */}
        <Link href="/marketplace">
          <Button variant="ghost" size="sm" className="mb-6">
            <ArrowLeft className="h-4 w-4 mr-2" />
            Back to Marketplace
          </Button>
        </Link>

        {/* Error State */}
        {productError && (
          <Card className="p-8 text-center">
            <p className="text-red-600 mb-4">Failed to load product details</p>
            <Link href="/marketplace">
              <Button>Return to Marketplace</Button>
            </Link>
          </Card>
        )}

        {/* Loading State */}
        {!product && !productError && (
          <div className="text-center py-12">
            <p className="text-muted-foreground">Loading product details...</p>
          </div>
        )}

        {/* Product Details */}
        {product && (
          <div className="grid grid-cols-1 lg:grid-cols-2 gap-8">
            {/* Product Image */}
            <div className="relative">
              <Card className="overflow-hidden">
                <div className="relative h-96 lg:h-[600px] w-full">
                  <img
                    src={product.imageUrl}
                    alt={product.name}
                    className="w-full h-full object-cover"
                  />
                  {!product.available && (
                    <div className="absolute inset-0 bg-black/50 flex items-center justify-center">
                      <span className="text-white text-2xl font-semibold">Out of Stock</span>
                    </div>
                  )}
                </div>
              </Card>
            </div>

            {/* Product Info */}
            <div className="space-y-6">
              <div>
                <span className="inline-block px-3 py-1 text-sm font-semibold text-purple-600 bg-purple-100 rounded mb-4">
                  {formatCategoryName(product.category)}
                </span>
                <h1 className="text-4xl font-bold mb-4">
                  {product.name}
                </h1>
                <p className="text-5xl font-bold text-purple-600 mb-6">
                  {formatPrice(product.price)}
                </p>
              </div>

              <Card>
                <CardContent className="p-6">
                  <h2 className="text-xl font-semibold mb-3">
                    Description
                  </h2>
                  <p className="text-muted-foreground leading-relaxed">
                    {product.description}
                  </p>
                </CardContent>
              </Card>

              <Card>
                <CardContent className="p-6">
                  <h2 className="text-xl font-semibold mb-3">
                    Product Details
                  </h2>
                  <div className="space-y-2">
                    <div className="flex justify-between py-2 border-b">
                      <span className="font-medium">Category:</span>
                      <span>{formatCategoryName(product.category)}</span>
                    </div>
                    <div className="flex justify-between py-2 border-b">
                      <span className="font-medium">Availability:</span>
                      <span className={product.available ? 'text-green-600' : 'text-red-600'}>
                        {product.available ? 'In Stock' : 'Out of Stock'}
                      </span>
                    </div>
                    <div className="flex justify-between py-2 border-b">
                      <span className="font-medium">Product ID:</span>
                      <span className="text-sm font-mono">{product.id.slice(0, 8)}...</span>
                    </div>
                    <div className="flex justify-between py-2">
                      <span className="font-medium">Added:</span>
                      <span>{formatDate(product.createdAt)}</span>
                    </div>
                  </div>
                </CardContent>
              </Card>

              {/* Quantity Selector */}
              <Card>
                <CardContent className="p-6">
                  <h2 className="text-xl font-semibold mb-4">Quantity</h2>
                  <div className="flex items-center gap-4 mb-6">
                    <Button
                      variant="outline"
                      size="icon"
                      onClick={() => setQuantity(Math.max(1, quantity - 1))}
                    >
                      <Minus className="h-4 w-4" />
                    </Button>
                    <span className="text-2xl font-semibold w-16 text-center">
                      {quantity}
                    </span>
                    <Button
                      variant="outline"
                      size="icon"
                      onClick={() => setQuantity(quantity + 1)}
                    >
                      <Plus className="h-4 w-4" />
                    </Button>
                  </div>

                  <Button 
                    size="lg" 
                    className="w-full mb-4"
                    disabled={!product.available}
                    onClick={handleAddToCart}
                  >
                    <ShoppingCart className="h-5 w-5 mr-2" />
                    {product.available ? 'Add to Cart' : 'Out of Stock'}
                  </Button>

                  <Link href="/marketplace/cart">
                    <Button size="lg" variant="outline" className="w-full">
                      View Cart {cart.length > 0 && `(${cart.reduce((sum, item) => sum + item.quantity, 0)})`}
                    </Button>
                  </Link>

                  {cartItemCount > 0 && (
                    <p className="text-sm text-muted-foreground text-center mt-4">
                      {cartItemCount} {cartItemCount === 1 ? 'item' : 'items'} already in cart
                    </p>
                  )}

                  <p className="text-sm text-muted-foreground text-center mt-4">
                    🚚 Cash on Delivery Available
                  </p>
                </CardContent>
              </Card>
            </div>
          </div>
        )}

        {/* Added to Cart Notification */}
        {showAddedNotification && (
          <div className="fixed top-4 right-4 bg-green-500 text-white px-6 py-3 rounded-lg shadow-lg z-50">
            ✓ Added to cart!
          </div>
        )}
      </main>
    </div>
  );
}
