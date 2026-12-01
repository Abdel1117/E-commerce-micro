import { createContext, useContext, useEffect, useMemo, useState, type ReactNode } from 'react';
import type { Product } from '../api/types';

export interface CartItem {
  productId: number;
  name: string;
  price: number;
  stock: number; // as last seen; the order-service re-checks the real stock
  quantity: number;
}

interface CartContextValue {
  items: CartItem[];
  totalQuantity: number;
  totalPrice: number;
  add: (product: Product) => void;
  setQuantity: (productId: number, quantity: number) => void;
  remove: (productId: number) => void;
  clear: () => void;
}

const STORAGE_KEY = 'cart';
const CartContext = createContext<CartContextValue | null>(null);

function loadCart(): CartItem[] {
  try {
    return JSON.parse(localStorage.getItem(STORAGE_KEY) ?? '[]') as CartItem[];
  } catch {
    return [];
  }
}

/** Cart state shared by all pages, kept in localStorage so a page reload doesn't empty it. */
export function CartProvider({ children }: { children: ReactNode }) {
  const [items, setItems] = useState<CartItem[]>(loadCart);

  useEffect(() => {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(items));
  }, [items]);

  const value = useMemo<CartContextValue>(() => {
    const setQuantity = (productId: number, quantity: number) =>
      setItems((current) =>
        quantity <= 0
          ? current.filter((i) => i.productId !== productId)
          : current.map((i) => (i.productId === productId ? { ...i, quantity } : i)),
      );

    return {
      items,
      totalQuantity: items.reduce((sum, i) => sum + i.quantity, 0),
      totalPrice: items.reduce((sum, i) => sum + i.price * i.quantity, 0),
      add: (product) =>
        setItems((current) => {
          const existing = current.find((i) => i.productId === product.id);
          if (existing) {
            return current.map((i) =>
              i.productId === product.id ? { ...i, quantity: i.quantity + 1, stock: product.stock } : i,
            );
          }
          return [
            ...current,
            { productId: product.id, name: product.name, price: product.price, stock: product.stock, quantity: 1 },
          ];
        }),
      setQuantity,
      remove: (productId) => setQuantity(productId, 0),
      clear: () => setItems([]),
    };
  }, [items]);

  return <CartContext.Provider value={value}>{children}</CartContext.Provider>;
}

export function useCart(): CartContextValue {
  const context = useContext(CartContext);
  if (!context) throw new Error('useCart must be used inside <CartProvider>');
  return context;
}
