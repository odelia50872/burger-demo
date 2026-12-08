import { describe, expect, it } from "vitest";
import { errorResponse, requestedPaths, stubFetch } from "../test/fetchStub";
import { menu, orders } from "../test/fixtures";
import { ApiError, listMenu, listOrders } from "./client";

describe("api client", () => {
  it("AC-X1: listMenu calls GET /api/v1/menu", async () => {
    const fetchMock = stubFetch({ "/api/v1/menu": [menu] });
    await expect(listMenu()).resolves.toEqual(menu);
    expect(requestedPaths(fetchMock)).toEqual(["/api/v1/menu"]);
    expect(fetchMock.mock.calls[0][1]).toBeUndefined();
  });

  it("AC-X1: listOrders calls GET /api/v1/orders", async () => {
    const fetchMock = stubFetch({ "/api/v1/orders": [orders] });
    await expect(listOrders()).resolves.toEqual(orders);
    expect(requestedPaths(fetchMock)).toEqual(["/api/v1/orders"]);
  });

  it("AC-E1: error status, network failure and bad JSON all become ApiError", async () => {
    stubFetch({ "/api/v1/menu": [errorResponse(500)] });
    await expect(listMenu()).rejects.toBeInstanceOf(ApiError);
    stubFetch({ "/api/v1/menu": [new TypeError("network")] });
    await expect(listMenu()).rejects.toBeInstanceOf(ApiError);
    stubFetch({ "/api/v1/menu": [new Response("not json", { status: 200 })] });
    await expect(listMenu()).rejects.toBeInstanceOf(ApiError);
  });
});
