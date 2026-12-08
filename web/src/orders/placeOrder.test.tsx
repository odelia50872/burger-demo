import { fireEvent, render, screen, waitFor } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { describe, expect, it } from "vitest";
import { App } from "../App";
import { createOrder } from "../api/client";
import { errorResponse, recordedRequests, stubFetch } from "../test/fetchStub";
import { menu, orders } from "../test/fixtures";

const MENU = "/api/v1/menu";
const ORDERS = "/api/v1/orders";
const POST_ORDERS = `POST ${ORDERS}`;
const created = { ...orders[0], total: 14200 };

const never = () => new Promise<Response>(() => {});

const renderMenu = async (routes: Parameters<typeof stubFetch>[0] = {}) => {
  const fetchMock = stubFetch({ [MENU]: [menu], ...routes });
  render(<App />);
  await screen.findByText("Classic Burger");
  return fetchMock;
};

const add = (name: string, times = 1) => {
  const button = screen.getByRole("button", { name: `Add one ${name}` });
  for (let i = 0; i < times; i += 1) fireEvent.click(button);
};

const quantityOf = (name: string) => screen.getByLabelText(`${name} quantity`).textContent;
const placeButton = () => screen.getByRole("button", { name: "Place order" }) as HTMLButtonElement;
const posts = (fetchMock: ReturnType<typeof stubFetch>) =>
  recordedRequests(fetchMock).filter((r) => r.method === "POST");

describe("order composition", () => {
  it("AC-O1: sets a quantity per burger on the menu screen, starting at 0, minus and plus", async () => {
    await renderMenu();
    expect(quantityOf("Classic Burger")).toBe("0");
    expect(quantityOf("Veggie Burger")).toBe("0");
    add("Classic Burger", 3);
    add("Veggie Burger");
    await userEvent.click(screen.getByRole("button", { name: "Remove one Classic Burger" }));
    expect(quantityOf("Classic Burger")).toBe("2");
    expect(quantityOf("Veggie Burger")).toBe("1");
  });

  it("AC-O1: a burger with quantity 0 is not part of the order", async () => {
    const fetchMock = await renderMenu({ [POST_ORDERS]: [created] });
    add("Veggie Burger", 2);
    add("Classic Burger");
    await userEvent.click(screen.getByRole("button", { name: "Remove one Classic Burger" }));
    await userEvent.click(placeButton());
    await screen.findByText(/Order placed/);
    expect(posts(fetchMock)[0].body).toEqual({ items: [{ burgerId: "veggie", quantity: 2 }] });
  });

  it("AC-O2: plus is disabled at 10 and minus at 0, so no quantity above 10 or below 0", async () => {
    await renderMenu();
    const minus = screen.getByRole("button", { name: "Remove one Classic Burger" }) as HTMLButtonElement;
    const plus = screen.getByRole("button", { name: "Add one Classic Burger" }) as HTMLButtonElement;
    expect(minus.disabled).toBe(true);
    add("Classic Burger", 10);
    expect(quantityOf("Classic Burger")).toBe("10");
    expect(plus.disabled).toBe(true);
    await userEvent.click(plus);
    expect(quantityOf("Classic Burger")).toBe("10");
    await userEvent.click(minus);
    expect(plus.disabled).toBe(false);
  });

  it("AC-O3, AC-O13: 'Place order' is disabled when every quantity is 0 and sends nothing", async () => {
    const fetchMock = await renderMenu();
    expect(placeButton().disabled).toBe(true);
    await userEvent.click(placeButton());
    add("Classic Burger");
    expect(placeButton().disabled).toBe(false);
    await userEvent.click(screen.getByRole("button", { name: "Remove one Classic Burger" }));
    expect(placeButton().disabled).toBe(true);
    expect(posts(fetchMock)).toEqual([]);
  });

  it("AC-O7: no total is shown while composing", async () => {
    await renderMenu();
    add("Classic Burger", 2);
    expect(screen.queryByText(/total/i)).toBeNull();
  });

  it("composition survives switching tabs", async () => {
    await renderMenu({ [ORDERS]: [orders] });
    add("Classic Burger", 2);
    await userEvent.click(screen.getByRole("button", { name: "My orders" }));
    await screen.findByText("Classic Burger x 2");
    await userEvent.click(screen.getByRole("button", { name: "Menu" }));
    expect(quantityOf("Classic Burger")).toBe("2");
  });
});

describe("placing an order", () => {
  it("AC-O4, AC-X1: POSTs /api/v1/orders with only burgerId and quantity", async () => {
    const fetchMock = await renderMenu({ [POST_ORDERS]: [created] });
    add("Classic Burger", 2);
    add("Veggie Burger");
    await userEvent.click(placeButton());
    await screen.findByText(/Order placed/);
    expect(posts(fetchMock)).toEqual([
      {
        method: "POST",
        url: ORDERS,
        body: {
          items: [
            { burgerId: "classic", quantity: 2 },
            { burgerId: "veggie", quantity: 1 },
          ],
        },
      },
    ]);
    const init = fetchMock.mock.calls.find(([, i]) => i?.method === "POST")?.[1];
    expect((init?.headers as Record<string, string>)["Content-Type"]).toBe("application/json");
  });

  it("AC-O9, AC-O14, AC-O7: stays on Menu, shows 'Order placed. Total: ₪142' from the server, resets quantities", async () => {
    await renderMenu({ [POST_ORDERS]: [created] });
    add("Classic Burger", 2);
    await userEvent.click(placeButton());
    expect(await screen.findByText("Order placed. Total: ₪142")).toBeTruthy();
    expect(screen.getByRole("button", { name: "Menu" }).getAttribute("aria-current")).toBe("page");
    expect(quantityOf("Classic Burger")).toBe("0");
    expect(quantityOf("Veggie Burger")).toBe("0");
    expect(placeButton().disabled).toBe(true);
  });

  it("AC-O11: cannot be triggered a second time while the request is in flight", async () => {
    const fetchMock = await renderMenu({ [POST_ORDERS]: [never()] });
    add("Classic Burger");
    await userEvent.click(placeButton());
    const sending = () => screen.getByRole("button", { name: "Sending…" }) as HTMLButtonElement;
    await waitFor(() => expect(sending().disabled).toBe(true));
    await userEvent.click(sending());
    expect(posts(fetchMock)).toHaveLength(1);
  });

  it("AC-O11: further orders can be placed in a row", async () => {
    const fetchMock = await renderMenu({ [POST_ORDERS]: [created, { ...created, total: 3800 }] });
    add("Classic Burger");
    await userEvent.click(placeButton());
    await screen.findByText("Order placed. Total: ₪142");
    add("Veggie Burger");
    await userEvent.click(placeButton());
    await screen.findByText("Order placed. Total: ₪38");
    expect(posts(fetchMock).map((r) => r.body)).toEqual([
      { items: [{ burgerId: "classic", quantity: 1 }] },
      { items: [{ burgerId: "veggie", quantity: 1 }] },
    ]);
  });

  it("AC-R3: the new order is at the top of My orders when opened", async () => {
    const older = orders[0];
    const newer = { ...created, id: "newer", items: [{ burgerId: "classic", name: "Classic Burger", quantity: 5, unitPrice: 4200 }] };
    const fetchMock = await renderMenu({ [POST_ORDERS]: [newer], [ORDERS]: [[newer, older]] });
    add("Classic Burger", 5);
    await userEvent.click(placeButton());
    await screen.findByText(/Order placed/);
    await userEvent.click(screen.getByRole("button", { name: "My orders" }));
    const first = (await screen.findAllByText(/Classic Burger x/))[0];
    expect(first.textContent).toBe("Classic Burger x 5");
    expect(recordedRequests(fetchMock).map((r) => `${r.method} ${r.url}`)).toEqual([
      `GET ${MENU}`,
      `POST ${ORDERS}`,
      `GET ${ORDERS}`,
    ]);
  });
});

describe("order placement failures", () => {
  it.each([
    ["5xx", errorResponse(500)],
    ["4xx", errorResponse(400)],
    ["unreachable", new TypeError("network")],
  ])("AC-O10, AC-E1: %s shows 'Something went wrong' with Retry, keeps the composition, no automatic retry", async (_name, failure) => {
    const fetchMock = await renderMenu({ [POST_ORDERS]: [failure, created] });
    add("Classic Burger", 2);
    await userEvent.click(placeButton());
    expect(await screen.findByText("Something went wrong")).toBeTruthy();
    expect(quantityOf("Classic Burger")).toBe("2");
    expect(posts(fetchMock)).toHaveLength(1);

    await userEvent.click(screen.getByRole("button", { name: "Retry" }));
    expect(await screen.findByText("Order placed. Total: ₪142")).toBeTruthy();
    expect(screen.queryByText("Something went wrong")).toBeNull();
    const bodies = posts(fetchMock).map((r) => r.body);
    expect(bodies).toEqual([
      { items: [{ burgerId: "classic", quantity: 2 }] },
      { items: [{ burgerId: "classic", quantity: 2 }] },
    ]);
  });

  it("AC-O10: Retry sends once per click", async () => {
    const fetchMock = await renderMenu({ [POST_ORDERS]: [errorResponse(500), never()] });
    add("Classic Burger");
    await userEvent.click(placeButton());
    await screen.findByText("Something went wrong");
    await userEvent.click(screen.getByRole("button", { name: "Retry" }));
    expect(posts(fetchMock)).toHaveLength(2);
  });
});

describe("AC-X1, AC-X2, AC-X3 for createOrder", () => {
  it("AC-X1: createOrder calls POST /api/v1/orders and returns the created order", async () => {
    const fetchMock = stubFetch({ [POST_ORDERS]: [created] });
    await expect(createOrder([{ burgerId: "classic", quantity: 1 }])).resolves.toEqual(created);
    expect(recordedRequests(fetchMock)).toEqual([
      { method: "POST", url: ORDERS, body: { items: [{ burgerId: "classic", quantity: 1 }] } },
    ]);
  });

  it("AC-X2, AC-X3: ordering UI text is English and has no payment, login or delivery controls", async () => {
    await renderMenu();
    const text = document.body.textContent ?? "";
    expect(text).not.toMatch(/[֐-׿]/);
    expect(screen.queryByText(/pay|log ?in|deliver|cancel/i)).toBeNull();
  });
});
