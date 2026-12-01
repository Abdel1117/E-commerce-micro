import type { Category, Order, Page, ProblemDetail, Product } from './types';

/** Thrown for any non-2xx response; carries the ProblemDetail body when there is one. */
export class ApiError extends Error {
  readonly status: number;
  readonly problem: ProblemDetail | null;

  constructor(status: number, problem: ProblemDetail | null) {
    super(problem?.detail ?? problem?.title ?? `Request failed with status ${status}`);
    this.status = status;
    this.problem = problem;
  }
}

/** Every call goes to a relative /api/... URL (nginx in Docker, the Vite proxy in dev). */
async function request<T>(path: string, init: RequestInit = {}): Promise<T> {
  const headers: Record<string, string> = { Accept: 'application/json' };
  if (init.body) headers['Content-Type'] = 'application/json';

  let response: Response;
  try {
    response = await fetch(`/api${path}`, { ...init, headers });
  } catch {
    throw new ApiError(0, { title: 'Network error', detail: 'Could not reach the server.' });
  }

  if (!response.ok) {
    let problem: ProblemDetail | null = null;
    try {
      problem = (await response.json()) as ProblemDetail;
    } catch {
      // Body wasn't JSON (e.g. nginx's HTML 502 page while a service restarts).
    }
    throw new ApiError(response.status, problem);
  }

  if (response.status === 204) return undefined as T;
  return (await response.json()) as T;
}

export interface ProductQuery {
  categoryId?: number;
  search?: string;
  page?: number;
  size?: number;
}

export const api = {
  listProducts(query: ProductQuery = {}): Promise<Page<Product>> {
    const params = new URLSearchParams();
    if (query.categoryId) params.set('categoryId', String(query.categoryId));
    if (query.search) params.set('search', query.search);
    params.set('page', String(query.page ?? 0));
    params.set('size', String(query.size ?? 12));
    return request(`/products?${params}`);
  },

  listCategories(): Promise<Category[]> {
    return request('/categories');
  },

  createOrder(items: { productId: number; quantity: number }[]): Promise<Order> {
    return request('/orders', { method: 'POST', body: JSON.stringify({ items }) });
  },
};
