'use client';

import { useRouter } from 'next/navigation';
import { ShoppingCart, ArrowLeft, Menu } from 'lucide-react';
import { useCart } from '@/lib/cart-context';

interface TopBarProps {
  title?: string;
  subtitle?: string;
  showBack?: boolean;
  showCart?: boolean;
  showMenu?: boolean;
  onBackClick?: () => void;
  onMenuClick?: () => void;
  gradientFrom?: string;
  gradientTo?: string;
}

export default function TopBar({
  title = 'PumpFiction',
  subtitle,
  showBack = false,
  showCart = false,
  showMenu = false,
  onBackClick,
  onMenuClick,
  gradientFrom = 'purple-600',
  gradientTo = 'blue-600',
}: TopBarProps) {
  const router = useRouter();
  const { getCartCount } = useCart();
  const cartCount = getCartCount();

  const handleBackClick = () => {
    if (onBackClick) {
      onBackClick();
    } else {
      router.back();
    }
  };

  const handleCartClick = () => {
    router.push('/marketplace/cart');
  };

  const handleMenuClick = () => {
    if (onMenuClick) {
      onMenuClick();
    }
  };

  return (
    <header
      className={`border-b border-border bg-gradient-to-r from-${gradientFrom} to-${gradientTo} shadow-lg`}
      style={{
        background: `linear-gradient(to right, rgb(147, 51, 234), rgb(37, 99, 235))`,
      }}
    >
      <div className="container mx-auto px-4">
        <div className="flex items-center justify-between h-16">
          {/* Left Section */}
          <div className="flex items-center space-x-3">
            {showBack && (
              <button
                onClick={handleBackClick}
                className="text-white hover:text-purple-100 transition-colors p-2"
                aria-label="Go back"
              >
                <ArrowLeft className="w-6 h-6" />
              </button>
            )}
            
            {showMenu && (
              <button
                onClick={handleMenuClick}
                className="text-white hover:text-purple-100 transition-colors p-2"
                aria-label="Open menu"
              >
                <Menu className="w-6 h-6" />
              </button>
            )}

            <div>
              <h1 className="text-xl font-bold text-white">{title}</h1>
              {subtitle && <p className="text-xs text-purple-100">{subtitle}</p>}
            </div>
          </div>

          {/* Right Section */}
          <div className="flex items-center space-x-4">
            {showCart && (
              <button
                onClick={handleCartClick}
                className="relative text-white hover:text-purple-100 transition-colors p-2"
                aria-label="Shopping cart"
              >
                <ShoppingCart className="w-6 h-6" />
                {cartCount > 0 && (
                  <span className="absolute -top-1 -right-1 bg-red-500 text-white text-xs font-bold rounded-full w-5 h-5 flex items-center justify-center">
                    {cartCount}
                  </span>
                )}
              </button>
            )}
          </div>
        </div>
      </div>
    </header>
  );
}
