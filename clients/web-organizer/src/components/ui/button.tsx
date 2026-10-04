import { forwardRef } from "react";
import type * as React from "react";
import { cn } from "@/lib/utils";

const variants = { default: "bg-[var(--brand)] px-4 py-2.5 text-white hover:bg-[var(--brand-strong)]", secondary: "border border-[var(--line)] bg-white px-4 py-2.5 text-[var(--foreground)] hover:border-[var(--brand)] hover:text-[var(--brand)]", ghost: "px-3 py-2 text-[var(--muted)] hover:bg-[var(--hg-brand-soft)] hover:text-[var(--foreground)]", danger: "bg-[var(--danger)] px-4 py-2.5 text-white hover:brightness-95" } as const;
const sizes = { default: "", sm: "px-3 py-2 text-xs", lg: "px-5 py-3" } as const;

export interface ButtonProps extends React.ButtonHTMLAttributes<HTMLButtonElement> { variant?: keyof typeof variants; size?: keyof typeof sizes; }

export const Button = forwardRef<HTMLButtonElement, ButtonProps>(function Button({ className, variant = "default", size = "default", ...props }, ref) {
  return <button ref={ref} className={cn("inline-flex min-h-10 items-center justify-center gap-2 whitespace-nowrap rounded-xl text-sm font-semibold transition-colors disabled:pointer-events-none disabled:opacity-50", variants[variant], sizes[size], className)} {...props} />;
});
