import type { CreateOrderItem, MenuItem, Order } from "./types";

const BASE_PATH = "/api/v1";

export class ApiError extends Error {
  constructor() {
    super("API request failed");
    this.name = "ApiError";
  }
}

const requestJson = async <T>(path: string, init?: RequestInit): Promise<T> => {
  try {
    const response = await fetch(`${BASE_PATH}${path}`, init);
    if (!response.ok) throw new ApiError();
    return (await response.json()) as T;
  } catch {
    throw new ApiError();
  }
};

export const imageUrl = (imagePath: string) => imagePath;

export const listMenu = () => requestJson<MenuItem[]>("/menu");

export const listOrders = () => requestJson<Order[]>("/orders");

export const createOrder = (items: CreateOrderItem[]) =>
  requestJson<Order>("/orders", {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({ items }),
  });
