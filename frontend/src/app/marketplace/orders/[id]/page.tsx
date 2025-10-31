'use client';

import { useEffect } from 'react';
import { useRouter, useParams } from 'next/navigation';
import Link from 'next/link';
import useSWR from 'swr';
import { useAuth } from '@/lib/auth-context';
import { apiFetch, API_ENDPOINTS } from '@/lib/api-client';
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';
import { Button } from '@/components/ui/button';
import { Dumbbell, CheckCircle, Package, MapPin, Phone, Mail } from 'lucide-react';

interface OrderItem {
  id: string;
  product: {
    id: string;
    name: string;
    imageUrl: string;
    category: string;
  };
  quantity: number;
  priceAtPurchase: number;
}

interface Order {
  id: string;
  userId: string;
  items: OrderItem[];
  subtotal: number;
  tax: number;
  total: number;
  status: string;
  paymentMethod: string;
  fullName: string;
  addressLine1: string;
  addressLine2?: string;
  city: string;
  state: string;
  zipCode: string;
  country: string;
  phoneNumber: string;
  notes?: string;
  createdAt: string;
}

const fetcher = <T,>(url: string): Promise<T> => apiFetch<T>(url);

export default function OrderDetailsPage() {
  const router = useRouter();
  const params = useParams();
  const { isLoading: authLoading, isAuthenticated } = useAuth();
  const orderId = params.id as string;

  useEffect(() => {
    if (!authLoading && !isAuthenticated) {
      router.push('/auth/login');
    }
  }, [authLoading, isAuthenticated, router]);

  const { data: order, error } = useSWR<Order>(
    isAuthenticated && orderId ? `${API_ENDPOINTS.marketplace}/orders/${orderId}` : null,
    fetcher
  );

  const formatPrice = (price: number) => {
    return new Intl.NumberFormat('en-US', {
      style: 'currency',
      currency: 'USD',
    }).format(price);
  };

  const formatDate = (dateString: string) => {
    return new Date(dateString).toLocaleDateString('en-US', {
      year: 'numeric',
      month: 'long',
      day: 'numeric',
      hour: '2-digit',
      minute: '2-digit',
    });
  };

  if (authLoading) {
    return <div className="min-h-screen flex items-center justify-center"><p>Loading...</p></div>;
  }

  if (!isAuthenticated) {
    return null;
  }

  return (
    <div className="min-h-screen bg-background">
      <header className="border-b bg-gradient-to-r from-purple-600 to-blue-600 shadow-lg">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-4 flex items-center justify-between">
          <div className="flex items-center space-x-4">
            <div className="bg-white/20 p-2 rounded-lg backdrop-blur-sm">
              <Dumbbell className="h-8 w-8 text-white" />
            </div>
            <div>
              <h1 className="text-2xl font-bold text-white">Pump Fiction</h1>
              <p className="text-sm text-white/80">Order Confirmation</p>
            </div>
          </div>
          <nav className="flex gap-2">
            <Link href="/dashboard"><Button variant="ghost" size="sm" className="text-white hover:bg-white/20">Dashboard</Button></Link>
            <Link href="/marketplace"><Button variant="ghost" size="sm" className="text-white hover:bg-white/20">Marketplace</Button></Link>
          </nav>
        </div>
      </header>

      <main className="max-w-5xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
        {error && (
          <Card className="p-8 text-center">
            <p className="text-red-600 mb-4">Failed to load order details</p>
            <Link href="/marketplace"><Button>Return to Marketplace</Button></Link>
          </Card>
        )}

        {!order && !error && (
          <div className="text-center py-12"><p className="text-muted-foreground">Loading order...</p></div>
        )}

        {order && (
          <div className="space-y-6">
            {/* Success Message */}
            <Card className="bg-green-50 border-green-200">
              <CardContent className="p-8 text-center">
                <CheckCircle className="h-16 w-16 text-green-600 mx-auto mb-4" />
                <h2 className="text-3xl font-bold text-green-900 mb-2">Order Placed Successfully!</h2>
                <p className="text-green-800 mb-4">Thank you for your order. We'll deliver it to you soon.</p>
                <p className="text-sm text-green-700">Order ID: {order.id}</p>
              </CardContent>
            </Card>

            {/* Order Status */}
            <Card>
              <CardHeader>
                <CardTitle className="flex items-center gap-2">
                  <Package className="h-5 w-5" />
                  Order Status
                </CardTitle>
              </CardHeader>
              <CardContent className="space-y-3">
                <div className="flex justify-between items-center">
                  <span className="text-muted-foreground">Status:</span>
                  <span className="inline-flex items-center px-3 py-1 rounded-full text-sm font-semibold bg-purple-100 text-purple-800">
                    {order.status}
                  </span>
                </div>
                <div className="flex justify-between items-center">
                  <span className="text-muted-foreground">Payment Method:</span>
                  <span className="font-medium">{order.paymentMethod}</span>
                </div>
                <div className="flex justify-between items-center">
                  <span className="text-muted-foreground">Order Date:</span>
                  <span className="font-medium">{formatDate(order.createdAt)}</span>
                </div>
              </CardContent>
            </Card>

            {/* Shipping Address */}
            <Card>
              <CardHeader>
                <CardTitle className="flex items-center gap-2">
                  <MapPin className="h-5 w-5" />
                  Delivery Address
                </CardTitle>
              </CardHeader>
              <CardContent>
                <div className="space-y-1">
                  <p className="font-semibold">{order.fullName}</p>
                  <p>{order.addressLine1}</p>
                  {order.addressLine2 && <p>{order.addressLine2}</p>}
                  <p>{order.city}, {order.state} {order.zipCode}</p>
                  <p>{order.country}</p>
                  <div className="flex items-center gap-2 mt-3 text-muted-foreground">
                    <Phone className="h-4 w-4" />
                    <span>{order.phoneNumber}</span>
                  </div>
                  {order.notes && (
                    <div className="mt-3 p-3 bg-muted/50 rounded">
                      <p className="text-sm"><strong>Delivery Notes:</strong> {order.notes}</p>
                    </div>
                  )}
                </div>
              </CardContent>
            </Card>

            {/* Order Items */}
            <Card>
              <CardHeader>
                <CardTitle>Order Items</CardTitle>
              </CardHeader>
              <CardContent>
                <div className="space-y-4">
                  {order.items.map((item) => (
                    <div key={item.id} className="flex gap-4 pb-4 border-b last:border-0">
                      <img src={item.product.imageUrl} alt={item.product.name} className="w-20 h-20 object-cover rounded" />
                      <div className="flex-1">
                        <h4 className="font-semibold">{item.product.name}</h4>
                        <p className="text-sm text-muted-foreground">Qty: {item.quantity}</p>
                      </div>
                      <div className="text-right">
                        <p className="font-semibold">{formatPrice(item.priceAtPurchase * item.quantity)}</p>
                        <p className="text-sm text-muted-foreground">{formatPrice(item.priceAtPurchase)} each</p>
                      </div>
                    </div>
                  ))}
                </div>

                <div className="mt-6 space-y-2 border-t pt-4">
                  <div className="flex justify-between text-sm">
                    <span>Subtotal:</span>
                    <span>{formatPrice(order.subtotal)}</span>
                  </div>
                  <div className="flex justify-between text-sm">
                    <span>Tax:</span>
                    <span>{formatPrice(order.tax)}</span>
                  </div>
                  <div className="flex justify-between text-lg font-bold border-t pt-2">
                    <span>Total:</span>
                    <span>{formatPrice(order.total)}</span>
                  </div>
                </div>
              </CardContent>
            </Card>

            {/* Actions */}
            <div className="flex gap-4">
              <Link href="/marketplace" className="flex-1">
                <Button variant="outline" className="w-full">Continue Shopping</Button>
              </Link>
              <Link href="/marketplace/orders" className="flex-1">
                <Button className="w-full">View All Orders</Button>
              </Link>
            </div>
          </div>
        )}
      </main>
    </div>
  );
}
