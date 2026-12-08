import { describe, expect, it } from "vitest";
import { seedMenu } from "../src/menu/menu.service.js";
import { Order } from "../src/orders/order.model.js";
import { useApp, useTestDatabase } from "./db-helpers.js";

describe("orders", () => {
  useTestDatabase();
  const createApp = useApp();

  const post = (payload: unknown) =>
    createApp().inject({ method: "POST", url: "/api/v1/orders", payload: payload as object });
  const list = () => createApp().inject({ method: "GET", url: "/api/v1/orders" });

  const validOrder = {
    items: [
      { burgerId: "classic", quantity: 2 },
      { burgerId: "double", quantity: 1 },
    ],
  };

  const expectRejected = async (payload: unknown, message?: string) => {
    await seedMenu();
    const response = await post(payload);

    expect(response.statusCode).toBe(400);
    expect(response.json()).toMatchObject({ statusCode: 400, error: "Bad Request" });
    if (message) expect(response.json().message).toBe(message);
    expect(await Order.countDocuments()).toBe(0);
  };

  it("AC-O5: creates an order and returns it with id, items, total, status and createdAt", async () => {
    await seedMenu();

    const response = await post(validOrder);

    expect(response.statusCode).toBe(201);
    const order = response.json();
    expect(Object.keys(order).sort()).toEqual(["createdAt", "id", "items", "status", "total"]);
    expect(order.id).toMatch(/^[0-9a-f]{24}$/);
    expect(order.status).toBe("received");
    expect(new Date(order.createdAt).toISOString()).toBe(order.createdAt);
    expect(order.items).toEqual([
      { burgerId: "classic", name: "Classic Burger", quantity: 2, unitPrice: 4200 },
      { burgerId: "double", name: "Double Burger", quantity: 1, unitPrice: 5800 },
    ]);
    expect(await Order.countDocuments()).toBe(1);
  });

  it("AC-O6: total is the sum of unitPrice x quantity (2 x classic + 1 x double = 14200)", async () => {
    await seedMenu();

    const response = await post(validOrder);

    expect(response.json().total).toBe(14200);
  });

  it("AC-O4/AC-O6: ignores client supplied price and total fields", async () => {
    await seedMenu();

    const response = await post({
      total: 1,
      price: 1,
      items: [
        { burgerId: "classic", quantity: 2, price: 1, unitPrice: 1, name: "Free" },
        { burgerId: "double", quantity: 1, price: 1 },
      ],
    });

    expect(response.statusCode).toBe(201);
    expect(response.json().total).toBe(14200);
    expect(response.json().items[0]).toEqual({
      burgerId: "classic",
      name: "Classic Burger",
      quantity: 2,
      unitPrice: 4200,
    });
  });

  it("AC-O8: rejects a missing items field", () => expectRejected({}));
  it("AC-O8: rejects an empty items list", () => expectRejected({ items: [] }));
  it("AC-O8: rejects an unknown burger id", () =>
    expectRejected({ items: [{ burgerId: "xyz", quantity: 1 }] }, "Unknown burger id: xyz"));
  it("AC-O8: rejects an unknown burger id mixed with valid ones", () =>
    expectRejected(
      {
        items: [
          { burgerId: "classic", quantity: 1 },
          { burgerId: "xyz", quantity: 1 },
        ],
      },
      "Unknown burger id: xyz",
    ));

  it.each([
    ["0", 0],
    ["11", 11],
    ["1.5", 1.5],
    ['"3"', "3"],
  ])("AC-O8: rejects quantity %s", (_label, quantity) =>
    expectRejected({ items: [{ burgerId: "classic", quantity }] }),
  );

  it("AC-O8: accepts the boundary quantities 1 and 10", async () => {
    await seedMenu();

    const response = await post({
      items: [
        { burgerId: "classic", quantity: 1 },
        { burgerId: "double", quantity: 10 },
      ],
    });

    expect(response.statusCode).toBe(201);
    expect(response.json().total).toBe(4200 + 58000);
  });

  it("AC-O12: rejects the same burger id more than once", () =>
    expectRejected(
      {
        items: [
          { burgerId: "classic", quantity: 1 },
          { burgerId: "classic", quantity: 2 },
        ],
      },
      "Duplicate burger id: classic",
    ));

  it("AC-R1: lists all orders newest first as a bare array", async () => {
    await seedMenu();
    const first = (await post({ items: [{ burgerId: "classic", quantity: 1 }] })).json();
    const second = (await post({ items: [{ burgerId: "double", quantity: 1 }] })).json();
    const third = (await post({ items: [{ burgerId: "spicy", quantity: 3 }] })).json();

    const response = await list();

    expect(response.statusCode).toBe(200);
    expect(response.json()).toEqual([third, second, first]);
  });

  it("AC-R1: orders created in the same millisecond are ordered by id descending", async () => {
    await seedMenu();
    const createdAt = new Date("2026-12-07T12:00:00.000Z");
    const docs = await Order.insertMany(
      [1, 2, 3].map(() => ({
        items: [{ burgerId: "classic", name: "Classic Burger", quantity: 1, unitPrice: 4200 }],
        total: 4200,
        createdAt,
      })),
    );

    const ids = (await list()).json().map((o: { id: string }) => o.id);

    expect(ids).toEqual(docs.map((d) => d._id.toHexString()).reverse());
  });

  it("AC-R1: returns an empty array when there are no orders", async () => {
    const response = await list();

    expect(response.statusCode).toBe(200);
    expect(response.json()).toEqual([]);
  });
});
