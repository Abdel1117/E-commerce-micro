const currency = new Intl.NumberFormat('en-US', { style: 'currency', currency: 'EUR' });

export function formatPrice(value: number): string {
  return currency.format(value);
}
