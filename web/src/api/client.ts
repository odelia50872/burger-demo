import type { MenuItem, Order } from "./types";

const BASE_PATH = "/api/v1";

export class ApiError extends Error {
  constructor() {
    super("API request failed");
    this.name = "ApiError";
  }
}

const getJson = async <T>(path: string): Promise<T> => {
  try {
    const response = await fetch(`${BASE_PATH}${path}`);
    if (!response.ok) throw new ApiError();
    return (await response.json()) as T;
  } catch {
    throw new ApiError();
  }
};

export const listMenu = () => getJson<MenuItem[]>("/menu");

export const listOrders = () => getJson<Order[]>("/orders");
