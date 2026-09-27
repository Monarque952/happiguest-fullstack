import type { ReactNode } from "react";
import { cn } from "@/lib/utils";

export function Alert({ children, tone = "neutral", className }: { children: ReactNode; tone?: "neutral" | "danger" | "success"; className?: string }) {
  return <div className={cn("border-l-4 px-4 py-3 text-sm", tone === "danger" ? "border-[var(--danger)] bg-red-50 text-red-900" : tone === "success" ? "border-[var(--success)] bg-green-50 text-green-900" : "border-[var(--brand)] bg-blue-50 text-blue-950", className)} role="alert">{children}</div>;
}
