export function Skeleton({ className = "" }: { className?: string }) { return <div className={`animate-pulse rounded-xl bg-[var(--hg-brand-soft)] ${className}`} aria-hidden="true" />; }
