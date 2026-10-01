"use client";

import { useEffect, useRef } from "react";

export const DEFAULT_VISIBLE_REFRESH_INTERVAL_MS = 15_000;

type VisibleRefreshOptions = {
  enabled?: boolean;
  intervalMs?: number;
};

export function useVisibleRefresh(
  refresh: () => void | Promise<unknown>,
  { enabled = true, intervalMs = DEFAULT_VISIBLE_REFRESH_INTERVAL_MS }: VisibleRefreshOptions = {},
) {
  const refreshRef = useRef(refresh);
  useEffect(() => {
    refreshRef.current = refresh;
  }, [refresh]);

  useEffect(() => {
    if (!enabled) return;

    const runIfVisible = () => {
      if (document.visibilityState === "visible") void refreshRef.current();
    };
    const onVisibilityChange = () => runIfVisible();

    runIfVisible();
    document.addEventListener("visibilitychange", onVisibilityChange);
    const timer = window.setInterval(runIfVisible, intervalMs);
    return () => {
      document.removeEventListener("visibilitychange", onVisibilityChange);
      window.clearInterval(timer);
    };
  }, [enabled, intervalMs]);
}
