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
import { ArrowLeft, Plus, Minus } from 'lucide-react';
import type { Product } from '@/lib/types';
import TopBar from '@/components/TopBar';

const fetcher = <T,>(url: string): Promise<T> => apiFetch<T>(url);

export default function ProductDetailPage({ params }: { params: Promise<{ id: string }> | { id: string } }) {
  const router = useRouter();
  const { user, isLoading, isAuthenticated } = useAuth();
  const { addToCart, cart } = useCart();
  const [quantity, setQuantity] = useState(1);
  const [showAddedNotification, setShowAddedNotification] = useState(false);
  const [productId, setProductId] = useState<string | null>(null);

  // Handle async params in Next.js 15+
  useEffect(() => {
    const getParams = async () => {
      const resolvedParams = await Promise.resolve(params);
      setProductId(resolvedParams.id);
    };
    getParams();
  }, [params]);

  useEffect(() => {
    if (!isLoading && !isAuthenticated) {
      router.push('/auth/login');
    }
  }, [isLoading, isAuthenticated, router]);

  // Fetch product details
  const { data: product, error: productError, isLoading: productLoading } = useSWR<Product>(
    isAuthenticated && productId ? `${API_ENDPOINTS.marketplace}/${productId}` : null,
    fetcher,
    {
      revalidateOnFocus: false,
      shouldRetryOnError: false,
    }
  );

  // Debug logging
  useEffect(() => {
    console.log('Product Detail Page Debug:', {
      isAuthenticated,
      productId,
      product,
      productError,
      productLoading,
      url: isAuthenticated && productId ? `${API_ENDPOINTS.marketplace}/${productId}` : 'no url'
    });
  }, [isAuthenticated, productId, product, productError, productLoading]);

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
    <div className="min-h-screen bg-background">
      <TopBar
        title="Product Details"
        subtitle="Marketplace"
        showBack={true}
        showCart={true}
        onBackClick={() => router.push('/marketplace')}
      />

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
