import { Link, NavLink, Route, Routes } from 'react-router';
import { useCart } from './cart/CartContext';
import CartPage from './pages/CartPage';
import ProductsPage from './pages/ProductsPage';

export default function App() {
  const { totalQuantity } = useCart();

  return (
    <>
      <header className="topbar">
        <Link to="/" className="brand">
          Mini Shop
        </Link>
        <nav>
          <NavLink to="/" end>
            Products
          </NavLink>
          <NavLink to="/cart">Cart{totalQuantity > 0 && <span className="badge">{totalQuantity}</span>}</NavLink>
        </nav>
      </header>

      <main className="container">
        {/* Client-side routes. nginx's SPA fallback serves index.html for /cart on a hard reload. */}
        <Routes>
          <Route path="/" element={<ProductsPage />} />
          <Route path="/cart" element={<CartPage />} />
          <Route
            path="*"
            element={
              <p>
                Page not found. <Link to="/">Go to products</Link>
              </p>
            }
          />
        </Routes>
      </main>
    </>
  );
}
