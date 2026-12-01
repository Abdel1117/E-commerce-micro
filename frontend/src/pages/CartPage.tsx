import { useState } from 'react';
import { Link } from 'react-router';
import { api, ApiError } from '../api/client';
import type { Order, ProblemDetail } from '../api/types';
import { useCart } from '../cart/CartContext';
import { formatPrice } from '../format';

export default function CartPage() {
  const cart = useCart();
  const [placing, setPlacing] = useState(false);
  const [order, setOrder] = useState<Order | null>(null);
  const [problem, setProblem] = useState<ProblemDetail | null>(null);

  const placeOrder = async () => {
    setPlacing(true);
    setProblem(null);
    try {
      const created = await api.createOrder(
        cart.items.map((i) => ({ productId: i.productId, quantity: i.quantity })),
      );
      setOrder(created);
      cart.clear();
    } catch (e) {
      setProblem(
        e instanceof ApiError
          ? (e.problem ?? { title: 'Error', detail: e.message })
          : { title: 'Error', detail: 'Unexpected error' },
      );
    } finally {
      setPlacing(false);
    }
  };

  if (order) {
    return (
      <section>
        <h1>Order placed</h1>
        <div className="alert success">
          Order <strong>#{order.id}</strong> is <strong>{order.status}</strong>. Total:{' '}
          <strong>{formatPrice(order.totalAmount)}</strong>
        </div>
        <table>
          <thead>
            <tr>
              <th>Product</th>
              <th className="num">Unit price</th>
              <th className="num">Qty</th>
              <th className="num">Line total</th>
            </tr>
          </thead>
          <tbody>
            {order.items.map((item) => (
              <tr key={item.productId}>
                <td>{item.productName}</td>
                <td className="num">{formatPrice(item.unitPrice)}</td>
                <td className="num">{item.quantity}</td>
                <td className="num">{formatPrice(item.lineTotal)}</td>
              </tr>
            ))}
          </tbody>
        </table>
        <p>
          <Link to="/">← Continue shopping</Link>
        </p>
      </section>
    );
  }

  if (cart.items.length === 0) {
    return (
      <section>
        <h1>Cart</h1>
        <p className="muted">
          Your cart is empty. <Link to="/">Browse products</Link>
        </p>
      </section>
    );
  }

  return (
    <section>
      <h1>Cart</h1>
      <table>
        <thead>
          <tr>
            <th>Product</th>
            <th className="num">Price</th>
            <th className="num">Quantity</th>
            <th className="num">Subtotal</th>
            <th />
          </tr>
        </thead>
        <tbody>
          {cart.items.map((item) => (
            <tr key={item.productId}>
              <td>{item.name}</td>
              <td className="num">{formatPrice(item.price)}</td>
              <td className="num">
                <input
                  className="qty"
                  type="number"
                  min={1}
                  aria-label={`Quantity of ${item.name}`}
                  value={item.quantity}
                  onChange={(e) => cart.setQuantity(item.productId, Math.max(1, Number(e.target.value) || 1))}
                />
              </td>
              <td className="num">{formatPrice(item.price * item.quantity)}</td>
              <td className="num">
                <button className="link" onClick={() => cart.remove(item.productId)}>
                  Remove
                </button>
              </td>
            </tr>
          ))}
        </tbody>
        <tfoot>
          <tr>
            <td colSpan={3}>
              <strong>Total</strong>
            </td>
            <td className="num">
              <strong>{formatPrice(cart.totalPrice)}</strong>
            </td>
            <td />
          </tr>
        </tfoot>
      </table>

      {problem && (
        <div className="alert error" role="alert">
          <strong>{problem.title ?? 'Error'}</strong>
          {problem.detail && <div>{problem.detail}</div>}
          {problem.errors && (
            <ul>
              {Object.entries(problem.errors).map(([field, message]) => (
                <li key={field}>
                  {field}: {message}
                </li>
              ))}
            </ul>
          )}
        </div>
      )}

      <div className="actions">
        <button className="primary" onClick={placeOrder} disabled={placing}>
          {placing ? 'Placing order…' : 'Place order'}
        </button>
      </div>
    </section>
  );
}
