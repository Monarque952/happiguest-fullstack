// @vitest-environment jsdom
import { act, renderHook } from "@testing-library/react";
import { afterEach, describe, expect, it, vi } from "vitest";
import { useVisibleRefresh } from "./use-visible-refresh";

describe("useVisibleRefresh", () => {
  afterEach(() => vi.useRealTimers());

  it("refreshes immediately and at the interval while visible", () => {
    vi.useFakeTimers();
    Object.defineProperty(document, "visibilityState", { configurable: true, value: "visible" });
    const refresh = vi.fn();

    renderHook(() => useVisibleRefresh(refresh, { intervalMs: 1000 }));
    expect(refresh).toHaveBeenCalledTimes(1);

    act(() => vi.advanceTimersByTime(3000));
    expect(refresh).toHaveBeenCalledTimes(4);
  });

  it("waits while hidden and refreshes when visibility returns", () => {
    vi.useFakeTimers();
    Object.defineProperty(document, "visibilityState", { configurable: true, value: "hidden" });
    const refresh = vi.fn();

    renderHook(() => useVisibleRefresh(refresh, { intervalMs: 1000 }));
    act(() => vi.advanceTimersByTime(3000));
    expect(refresh).not.toHaveBeenCalled();

    Object.defineProperty(document, "visibilityState", { configurable: true, value: "visible" });
    act(() => document.dispatchEvent(new Event("visibilitychange")));
    expect(refresh).toHaveBeenCalledTimes(1);
  });
});
