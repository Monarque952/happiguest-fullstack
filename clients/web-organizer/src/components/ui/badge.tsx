import { cn } from "@/lib/utils";

export function Badge({ children, className }: { children: React.ReactNode; className?: string }) {
  return <span className={cn("inline-flex items-center rounded-full bg-[var(--hg-brand-soft)] px-2.5 py-1 text-xs font-semibold text-[var(--brand-strong)]", className)}>{children}</span>;
}
