import { Link, NavLink, Route, Routes } from 'react-router';
import { useCart } from './cart/CartContext';
import { TextLink } from './components/ui';
import CartPage from './pages/CartPage';
import ProductsPage from './pages/ProductsPage';

// NavLink sets aria-current="page" on the link of the current route.
const navLinkClass = 'font-medium text-muted hover:text-ink aria-[current=page]:text-accent';

export default function App() {
  const { totalQuantity } = useCart();

  return (
    <>
      <header className="flex items-center justify-between border-b border-line bg-surface px-6 py-3">
        <Link to="/" className="text-lg font-bold text-ink">
          Mini Shop
        </Link>
        <nav className="flex gap-5">
          <NavLink to="/" end className={navLinkClass}>
            Products
          </NavLink>
          <NavLink to="/cart" className={navLinkClass}>
            Cart
            {totalQuantity > 0 && (
              <span className="ml-1.5 inline-block min-w-5 rounded-full bg-accent px-1.5 text-center text-xs text-white">
                {totalQuantity}
              </span>
            )}
          </NavLink>
        </nav>
      </header>

      <main className="mx-auto max-w-6xl px-4 pt-6 pb-12">
        {/* Client-side routes. nginx's SPA fallback serves index.html for /cart on a hard reload. */}
        <Routes>
          <Route path="/" element={<ProductsPage />} />
          <Route path="/cart" element={<CartPage />} />
          <Route
            path="*"
            element={
              <p>
                Page not found. <TextLink to="/">Go to products</TextLink>
              </p>
            }
          />
        </Routes>
      </main>
    </>
  );
}
