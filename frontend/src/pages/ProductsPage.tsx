import { useEffect, useState, type FormEvent } from 'react';
import { api, ApiError } from '../api/client';
import type { Category, Page, Product } from '../api/types';
import { useCart } from '../cart/CartContext';
import { formatPrice } from '../format';

export default function ProductsPage() {
  const cart = useCart();
  const [categories, setCategories] = useState<Category[]>([]);
  const [categoryId, setCategoryId] = useState<number | undefined>();
  const [searchInput, setSearchInput] = useState('');
  const [search, setSearch] = useState('');
  const [pageIndex, setPageIndex] = useState(0);
  const [page, setPage] = useState<Page<Product> | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    api.listCategories().then(setCategories).catch(() => setCategories([]));
  }, []);

  useEffect(() => {
    let cancelled = false; // ignore responses that arrive after the filters changed again
    setLoading(true);
    setError(null);
    api
      .listProducts({ categoryId, search, page: pageIndex })
      .then((result) => !cancelled && setPage(result))
      .catch((e: unknown) => !cancelled && setError(e instanceof ApiError ? e.message : 'Failed to load products'))
      .finally(() => !cancelled && setLoading(false));
    return () => {
      cancelled = true;
    };
  }, [categoryId, search, pageIndex]);

  const onSearch = (event: FormEvent) => {
    event.preventDefault();
    setPageIndex(0);
    setSearch(searchInput.trim());
  };

  const quantityInCart = (productId: number) =>
    cart.items.find((i) => i.productId === productId)?.quantity ?? 0;

  return (
    <section>
      <h1>Products</h1>

      <form className="filters" onSubmit={onSearch}>
        <select
          aria-label="Category"
          value={categoryId ?? ''}
          onChange={(e) => {
            setPageIndex(0);
            setCategoryId(e.target.value ? Number(e.target.value) : undefined);
          }}
        >
          <option value="">All categories</option>
          {categories.map((c) => (
            <option key={c.id} value={c.id}>
              {c.name}
            </option>
          ))}
        </select>
        <input
          type="search"
          placeholder="Search products…"
          aria-label="Search products"
          value={searchInput}
          onChange={(e) => setSearchInput(e.target.value)}
        />
        <button type="submit">Search</button>
      </form>

      {error && <p className="alert error">{error}</p>}
      {loading && !page && <p className="muted">Loading…</p>}
      {page && page.content.length === 0 && <p className="muted">No products match your filters.</p>}

      <div className="grid">
        {page?.content.map((product) => {
          const inCart = quantityInCart(product.id);
          const soldOut = product.stock === 0;
          const maxedOut = inCart >= product.stock;
          return (
            <article key={product.id} className="card">
              <span className="tag">{product.categoryName}</span>
              <h2>{product.name}</h2>
              {product.description && <p className="muted">{product.description}</p>}
              <div className="card-footer">
                <div>
                  <strong>{formatPrice(product.price)}</strong>
                  <div className={soldOut ? 'stock out' : 'stock'}>
                    {soldOut ? 'Out of stock' : `${product.stock} in stock`}
                  </div>
                </div>
                <button disabled={soldOut || maxedOut} onClick={() => cart.add(product)}>
                  {inCart > 0 ? `Add to cart (${inCart})` : 'Add to cart'}
                </button>
              </div>
            </article>
          );
        })}
      </div>

      {page && page.totalPages > 1 && (
        <nav className="pagination" aria-label="Pagination">
          <button disabled={pageIndex === 0} onClick={() => setPageIndex((p) => p - 1)}>
            ← Previous
          </button>
          <span>
            Page {page.page + 1} of {page.totalPages}
          </span>
          <button disabled={pageIndex + 1 >= page.totalPages} onClick={() => setPageIndex((p) => p + 1)}>
            Next →
          </button>
        </nav>
      )}
    </section>
  );
}
