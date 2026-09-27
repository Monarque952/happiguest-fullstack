import type * as React from "react";
import { cn } from "@/lib/utils";

export function Input({ className, ...props }: React.ComponentProps<"input">) {
  return <input className={cn("h-11 w-full rounded-md border border-[var(--line)] bg-white px-3 text-sm text-[var(--foreground)] shadow-none placeholder:text-slate-400 focus:border-[var(--brand)] focus:outline-none", className)} {...props} />;
}
