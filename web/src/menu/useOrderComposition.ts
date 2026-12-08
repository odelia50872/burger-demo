import { useCallback, useMemo, useRef, useState } from "react";
import { createOrder } from "../api/client";

export const MAX_QUANTITY = 10;

type Phase =
  | { status: "idle" }
  | { status: "sending" }
  | { status: "error" }
  | { status: "placed"; total: number };

const clamp = (value: number) => Math.min(MAX_QUANTITY, Math.max(0, value));

export const useOrderComposition = () => {
  const [quantities, setQuantities] = useState<Record<string, number>>({});
  const [phase, setPhase] = useState<Phase>({ status: "idle" });
  const inFlight = useRef(false);

  const change = useCallback((burgerId: string, delta: number) => {
    setQuantities((current) => ({
      ...current,
      [burgerId]: clamp((current[burgerId] ?? 0) + delta),
    }));
    setPhase((current) => (current.status === "sending" ? current : { status: "idle" }));
  }, []);

  const items = useMemo(
    () =>
      Object.entries(quantities)
        .filter(([, quantity]) => quantity > 0)
        .map(([burgerId, quantity]) => ({ burgerId, quantity })),
    [quantities],
  );

  const place = useCallback(async () => {
    if (inFlight.current || items.length === 0) return;
    inFlight.current = true;
    setPhase({ status: "sending" });
    try {
      const order = await createOrder(items);
      setQuantities({});
      setPhase({ status: "placed", total: order.total });
    } catch {
      setPhase({ status: "error" });
    } finally {
      inFlight.current = false;
    }
  }, [items]);

  return { quantities, phase, canPlace: items.length > 0 && phase.status !== "sending", change, place };
};

export type OrderComposition = ReturnType<typeof useOrderComposition>;
