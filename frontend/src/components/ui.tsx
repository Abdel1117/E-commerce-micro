import type { ButtonHTMLAttributes, HTMLAttributes, ReactNode, TdHTMLAttributes } from 'react';
import { Link, type LinkProps } from 'react-router';

// Small styled building blocks shared by the pages, so the Tailwind classes live in one place.

/** Shared look of <input> and <select>. */
export const fieldClass = 'rounded-lg border border-line bg-surface px-2.5 py-1.5';

const buttonVariants = {
  default: 'border-line bg-surface text-ink enabled:hover:border-accent',
  primary: 'border-accent bg-accent text-white enabled:hover:bg-accent-hover',
};

interface ButtonProps extends ButtonHTMLAttributes<HTMLButtonElement> {
  variant?: keyof typeof buttonVariants | 'link';
}

export function Button({ variant = 'default', className = '', ...props }: ButtonProps) {
  const look =
    variant === 'link'
      ? 'text-danger enabled:hover:underline'
      : `rounded-lg border px-3.5 py-1.5 ${buttonVariants[variant]}`;
  return (
    <button
      className={`cursor-pointer disabled:cursor-not-allowed disabled:opacity-50 ${look} ${className}`}
      {...props}
    />
  );
}

/** An underlined link inside running text. */
export function TextLink({ className = '', ...props }: LinkProps) {
  return <Link className={`text-accent underline hover:text-accent-hover ${className}`} {...props} />;
}

export function PageTitle({ children }: { children: ReactNode }) {
  return <h1 className="mb-4 text-2xl font-bold">{children}</h1>;
}

const alertTones = {
  error: 'border-danger-line bg-danger-soft text-danger',
  success: 'border-success-line bg-success-soft text-success',
};

interface AlertProps extends HTMLAttributes<HTMLDivElement> {
  tone: keyof typeof alertTones;
}

export function Alert({ tone, className = '', ...props }: AlertProps) {
  return <div className={`my-4 rounded-lg border px-4 py-3 ${alertTones[tone]} ${className}`} {...props} />;
}

export function Table({ children }: { children: ReactNode }) {
  return <table className="w-full border-collapse border border-line bg-surface">{children}</table>;
}

const cellClass = 'border-b border-line px-3 py-2.5';

export function Th({ numeric = false, children }: { numeric?: boolean; children?: ReactNode }) {
  return (
    <th className={`${cellClass} text-sm font-semibold text-muted ${numeric ? 'text-right' : 'text-left'}`}>
      {children}
    </th>
  );
}

interface TdProps extends TdHTMLAttributes<HTMLTableCellElement> {
  numeric?: boolean;
}

export function Td({ numeric = false, className = '', ...props }: TdProps) {
  return <td className={`${cellClass} ${numeric ? 'text-right' : 'text-left'} ${className}`} {...props} />;
}
