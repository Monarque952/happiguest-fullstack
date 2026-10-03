"use client";

import Image from "next/image";
import type { ReactNode } from "react";
import { appPath } from "@/lib/runtime";

interface LoginShellProps {
  eyebrow: string;
  title: string;
  description: string;
  children: ReactNode;
}

export function LoginShell({ eyebrow, title, description, children }: LoginShellProps) {
  return (
    <div
      data-testid="login-shell"
      className="grid min-h-[100dvh] w-full overflow-hidden bg-[var(--hg-surface)] text-[var(--hg-ink)] lg:grid-cols-2"
    >
      <section data-testid="login-brand-region" className="relative isolate hidden min-h-[290px] flex-col justify-between overflow-hidden bg-[var(--hg-ink)] px-6 py-8 text-white sm:px-10 sm:py-10 lg:flex lg:min-h-[100dvh] lg:px-12 lg:py-14 xl:px-20">
        <div className="pointer-events-none absolute -right-24 -top-24 -z-10 size-72 rounded-full bg-[var(--hg-violet)]/20 blur-3xl" />
        <div className="pointer-events-none absolute -bottom-32 -left-20 -z-10 size-80 rounded-full border border-white/10" />

        <div className="relative z-10 flex items-center gap-3">
          <Image src={appPath("/icon.svg")} alt="HappiGuest" width={44} height={44} className="size-11 rounded-full" />
          <div>
            <p className="text-base font-semibold tracking-tight">HappiGuest</p>
            <p className="text-[10px] font-medium uppercase tracking-[0.22em] text-white/55">
              Kolwezi · RDC
            </p>
          </div>
        </div>

        <div className="relative z-10 mt-12 max-w-xl lg:mt-0">
          <p className="mb-5 text-[11px] font-semibold uppercase tracking-[0.24em] text-[var(--hg-violet-soft)]">
            {eyebrow}
          </p>
          <h1 className="max-w-lg text-4xl font-semibold leading-[1.05] tracking-[-0.04em] sm:text-5xl xl:text-6xl">
            {title}
          </h1>
          <p className="mt-6 max-w-md text-base leading-7 text-white/68 sm:text-lg">
            {description}
          </p>
        </div>

        <p className="relative z-10 mt-12 max-w-sm text-xs leading-5 text-white/45 lg:mt-0">
          Un même fil d&apos;information pour préparer, accueillir et suivre chaque événement.
        </p>
      </section>

      <section
        data-testid="login-form-region"
        className="flex min-h-[100dvh] items-center bg-[var(--hg-surface)] px-5 py-10 sm:px-8 sm:py-12 lg:px-16 xl:px-24"
      >
        <div className="w-full max-w-lg">{children}</div>
      </section>
    </div>
  );
}
