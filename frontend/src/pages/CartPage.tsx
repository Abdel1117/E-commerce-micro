import { useState } from 'react';
import { api, ApiError } from '../api/client';
import type { Order, ProblemDetail } from '../api/types';
import { useCart } from '../cart/CartContext';
import { Alert, Button, fieldClass, PageTitle, Table, Td, TextLink, Th } from '../components/ui';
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
        <PageTitle>Order placed</PageTitle>
        <Alert tone="success">
          Order <strong>#{order.id}</strong> is <strong>{order.status}</strong>. Total:{' '}
          <strong>{formatPrice(order.totalAmount)}</strong>
        </Alert>
        <Table>
          <thead>
            <tr>
              <Th>Product</Th>
              <Th numeric>Unit price</Th>
              <Th numeric>Qty</Th>
              <Th numeric>Line total</Th>
            </tr>
          </thead>
          <tbody>
            {order.items.map((item) => (
              <tr key={item.productId}>
                <Td>{item.productName}</Td>
                <Td numeric>{formatPrice(item.unitPrice)}</Td>
                <Td numeric>{item.quantity}</Td>
                <Td numeric>{formatPrice(item.lineTotal)}</Td>
              </tr>
            ))}
          </tbody>
        </Table>
        <p className="mt-4">
          <TextLink to="/">← Continue shopping</TextLink>
        </p>
      </section>
    );
  }

  if (cart.items.length === 0) {
    return (
      <section>
        <PageTitle>Cart</PageTitle>
        <p className="text-muted">
          Your cart is empty. <TextLink to="/">Browse products</TextLink>
        </p>
      </section>
    );
  }

  return (
    <section>
      <PageTitle>Cart</PageTitle>
      <Table>
        <thead>
          <tr>
            <Th>Product</Th>
            <Th numeric>Price</Th>
            <Th numeric>Quantity</Th>
            <Th numeric>Subtotal</Th>
            <Th />
          </tr>
        </thead>
        <tbody>
          {cart.items.map((item) => (
            <tr key={item.productId}>
              <Td>{item.name}</Td>
              <Td numeric>{formatPrice(item.price)}</Td>
              <Td numeric>
                <input
                  className={`${fieldClass} w-18 text-right`}
                  type="number"
                  min={1}
                  aria-label={`Quantity of ${item.name}`}
                  value={item.quantity}
                  onChange={(e) => cart.setQuantity(item.productId, Math.max(1, Number(e.target.value) || 1))}
                />
              </Td>
              <Td numeric>{formatPrice(item.price * item.quantity)}</Td>
              <Td numeric>
                <Button variant="link" onClick={() => cart.remove(item.productId)}>
                  Remove
                </Button>
              </Td>
            </tr>
          ))}
        </tbody>
        <tfoot>
          <tr>
            <Td colSpan={3}>
              <strong>Total</strong>
            </Td>
            <Td numeric>
              <strong>{formatPrice(cart.totalPrice)}</strong>
            </Td>
            <Td />
          </tr>
        </tfoot>
      </Table>

      {problem && (
        <Alert tone="error" role="alert">
          <strong>{problem.title ?? 'Error'}</strong>
          {problem.detail && <div>{problem.detail}</div>}
          {problem.errors && (
            <ul className="mt-1.5 list-disc pl-5">
              {Object.entries(problem.errors).map(([field, message]) => (
                <li key={field}>
                  {field}: {message}
                </li>
              ))}
            </ul>
          )}
        </Alert>
      )}

      <div className="mt-4 flex justify-end">
        <Button variant="primary" onClick={placeOrder} disabled={placing}>
          {placing ? 'Placing order…' : 'Place order'}
        </Button>
      </div>
    </section>
  );
}
