import { useEffect, useState, type FormEvent } from 'react';
import { api, ApiError } from '../api/client';
import type { Category, Page, Product } from '../api/types';
import { useCart } from '../cart/CartContext';
import { Alert, Button, fieldClass, PageTitle } from '../components/ui';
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
      <PageTitle>Products</PageTitle>

      <form className="mb-5 flex flex-wrap gap-2" onSubmit={onSearch}>
        <select
          aria-label="Category"
          className={fieldClass}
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
          className={`${fieldClass} min-w-48 flex-1`}
          value={searchInput}
          onChange={(e) => setSearchInput(e.target.value)}
        />
        <Button type="submit">Search</Button>
      </form>

      {error && <Alert tone="error">{error}</Alert>}
      {loading && !page && <p className="text-muted">Loading…</p>}
      {page && page.content.length === 0 && <p className="text-muted">No products match your filters.</p>}

      <div className="grid gap-4 sm:grid-cols-2 md:grid-cols-3 lg:grid-cols-4">
        {page?.content.map((product) => {
          const inCart = quantityInCart(product.id);
          const soldOut = product.stock === 0;
          const maxedOut = inCart >= product.stock;
          return (
            <article key={product.id} className="flex flex-col rounded-lg border border-line bg-surface p-4">
              <span className="self-start rounded-full bg-canvas px-2.5 py-0.5 text-xs text-muted">
                {product.categoryName}
              </span>
              <h2 className="my-1.5 font-semibold">{product.name}</h2>
              {product.description && <p className="mb-4 text-sm text-muted">{product.description}</p>}
              {/* mt-auto keeps the price row at the bottom, so cards in a row line up. */}
              <div className="mt-auto flex items-end justify-between gap-2">
                <div>
                  <strong>{formatPrice(product.price)}</strong>
                  <div className={`text-xs ${soldOut ? 'text-danger' : 'text-muted'}`}>
                    {soldOut ? 'Out of stock' : `${product.stock} in stock`}
                  </div>
                </div>
                <Button variant="primary" disabled={soldOut || maxedOut} onClick={() => cart.add(product)}>
                  {inCart > 0 ? `Add to cart (${inCart})` : 'Add to cart'}
                </Button>
              </div>
            </article>
          );
        })}
      </div>

      {page && page.totalPages > 1 && (
        <nav className="mt-6 flex items-center justify-center gap-4" aria-label="Pagination">
          <Button disabled={pageIndex === 0} onClick={() => setPageIndex((p) => p - 1)}>
            ← Previous
          </Button>
          <span>
            Page {page.page + 1} of {page.totalPages}
          </span>
          <Button disabled={pageIndex + 1 >= page.totalPages} onClick={() => setPageIndex((p) => p + 1)}>
            Next →
          </Button>
        </nav>
      )}
    </section>
  );
}
