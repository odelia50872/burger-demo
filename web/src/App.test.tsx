import { render, screen, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { describe, expect, it } from "vitest";
import { App } from "./App";
import { errorResponse, requestedPaths, stubFetch } from "./test/fetchStub";
import { menu, orders } from "./test/fixtures";

const MENU = "/api/v1/menu";
const ORDERS = "/api/v1/orders";

const never = () => new Promise<Response>(() => {});

describe("Menu screen", () => {
  it("AC-M6, AC-M7, AC-X1: shows one entry per burger in server order, text only, with prices", async () => {
    const fetchMock = stubFetch({ [MENU]: [menu] });
    render(<App />);
    const entries = await screen.findAllByRole("listitem");
    expect(entries).toHaveLength(2);
    expect(within(entries[0]).getByText("Classic Burger")).toBeTruthy();
    expect(within(entries[0]).getByText("beef patty, lettuce, tomato")).toBeTruthy();
    expect(within(entries[0]).getByText("₪42")).toBeTruthy();
    expect(within(entries[1]).getByText("Veggie Burger")).toBeTruthy();
    expect(within(entries[1]).getByText("₪38")).toBeTruthy();
    for (const [index, burger] of menu.entries()) {
      expect(entries[index].querySelector("img")?.getAttribute("src")).toBe(burger.imagePath);
    }
    expect(requestedPaths(fetchMock)).toEqual([MENU]);
  });

  it("AC-M8: shows a loading indicator while loading", async () => {
    stubFetch({ [MENU]: [never()] });
    render(<App />);
    expect(screen.getByRole("status").textContent).toMatch(/loading/i);
  });

  it("AC-M9, AC-E1: shows the general error with Retry, no automatic retry, retry shows the menu", async () => {
    const fetchMock = stubFetch({ [MENU]: [errorResponse(500), menu] });
    render(<App />);
    expect(await screen.findByText("Something went wrong")).toBeTruthy();
    expect(requestedPaths(fetchMock)).toEqual([MENU]);
    await userEvent.click(screen.getByRole("button", { name: "Retry" }));
    expect(await screen.findByText("Classic Burger")).toBeTruthy();
    expect(screen.queryByText("Something went wrong")).toBeNull();
    expect(requestedPaths(fetchMock)).toEqual([MENU, MENU]);
  });

  it("AC-M9: shows the error when the server is unreachable", async () => {
    stubFetch({ [MENU]: [new TypeError("network")] });
    render(<App />);
    expect(await screen.findByText("Something went wrong")).toBeTruthy();
  });

  it("AC-M10: shows 'Menu is unavailable' and no call to action for an empty menu", async () => {
    stubFetch({ [MENU]: [[]] });
    render(<App />);
    expect(await screen.findByText("Menu is unavailable")).toBeTruthy();
    expect(screen.queryByRole("button", { name: "Retry" })).toBeNull();
    expect(screen.getAllByRole("button").map((b) => b.textContent)).toEqual(["Menu", "My orders"]);
  });
});

describe("My orders screen", () => {
  it("AC-R2, AC-R8: shows items as '<name> x <quantity>', total and status, no date or id", async () => {
    stubFetch({ [MENU]: [menu], [ORDERS]: [orders] });
    const { container } = render(<App />);
    await userEvent.click(screen.getByRole("button", { name: "My orders" }));
    expect(await screen.findByText("Classic Burger x 2")).toBeTruthy();
    expect(screen.getByText("Veggie Burger x 1")).toBeTruthy();
    expect(screen.getByText("Total: ₪122")).toBeTruthy();
    expect(screen.getByText("Status: received")).toBeTruthy();
    const text = container.textContent ?? "";
    expect(text).not.toContain("6750a1b2c3d4e5f6a7b8c9d0");
    expect(text).not.toContain("2026");
  });

  it("AC-R4: shows 'No orders yet' and no call to action", async () => {
    stubFetch({ [MENU]: [menu], [ORDERS]: [[]] });
    render(<App />);
    await userEvent.click(screen.getByRole("button", { name: "My orders" }));
    expect(await screen.findByText("No orders yet")).toBeTruthy();
    expect(screen.getAllByRole("button").map((b) => b.textContent)).toEqual(["Menu", "My orders"]);
  });

  it("AC-R5: shows a loading indicator while loading", async () => {
    stubFetch({ [MENU]: [menu], [ORDERS]: [never()] });
    render(<App />);
    await userEvent.click(screen.getByRole("button", { name: "My orders" }));
    expect(screen.getByRole("status").textContent).toMatch(/loading/i);
  });

  it("AC-R5, AC-E1: shows the general error with Retry and retry loads the orders", async () => {
    const fetchMock = stubFetch({ [MENU]: [menu], [ORDERS]: [errorResponse(500), orders] });
    render(<App />);
    await userEvent.click(screen.getByRole("button", { name: "My orders" }));
    expect(await screen.findByText("Something went wrong")).toBeTruthy();
    expect(requestedPaths(fetchMock).filter((p) => p === ORDERS)).toHaveLength(1);
    await userEvent.click(screen.getByRole("button", { name: "Retry" }));
    expect(await screen.findByText("Classic Burger x 2")).toBeTruthy();
    expect(requestedPaths(fetchMock).filter((p) => p === ORDERS)).toHaveLength(2);
  });

  it("AC-R7: loads on every open, has no refresh control and no automatic updating", async () => {
    const fetchMock = stubFetch({ [MENU]: [menu], [ORDERS]: [[], orders] });
    render(<App />);
    await userEvent.click(screen.getByRole("button", { name: "My orders" }));
    expect(await screen.findByText("No orders yet")).toBeTruthy();
    expect(screen.getAllByRole("button").map((b) => b.textContent)).toEqual(["Menu", "My orders"]);
    await userEvent.click(screen.getByRole("button", { name: "Menu" }));
    await userEvent.click(screen.getByRole("button", { name: "My orders" }));
    expect(await screen.findByText("Classic Burger x 2")).toBeTruthy();
    expect(requestedPaths(fetchMock).filter((p) => p === ORDERS)).toHaveLength(2);
  });
});

describe("Navigation", () => {
  it("AC-N1, AC-N2: two buttons 'Menu' and 'My orders', Menu is the start tab, user can switch back and forth", async () => {
    const fetchMock = stubFetch({ [MENU]: [menu], [ORDERS]: [orders] });
    render(<App />);
    const nav = screen.getByRole("navigation");
    const buttons = within(nav).getAllByRole("button");
    expect(buttons.map((b) => b.textContent)).toEqual(["Menu", "My orders"]);
    expect(buttons[0].getAttribute("aria-current")).toBe("page");
    expect(buttons[1].hasAttribute("aria-current")).toBe(false);
    expect(await screen.findByText("Classic Burger")).toBeTruthy();

    await userEvent.click(buttons[1]);
    expect(buttons[1].getAttribute("aria-current")).toBe("page");
    expect(buttons[0].hasAttribute("aria-current")).toBe(false);
    expect(await screen.findByText("Classic Burger x 2")).toBeTruthy();

    await userEvent.click(buttons[0]);
    expect(buttons[0].getAttribute("aria-current")).toBe("page");
    expect(screen.getByText("beef patty, lettuce, tomato")).toBeTruthy();
    expect(requestedPaths(fetchMock).filter((p) => p === MENU)).toHaveLength(1);
  });

  it("AC-X3: no login, payment, admin, status change or delivery controls", async () => {
    stubFetch({ [MENU]: [menu] });
    render(<App />);
    await screen.findByText("Classic Burger");
    const names = screen.getAllByRole("button").map((b) => b.getAttribute("aria-label") ?? b.textContent);
    expect(names.filter((n) => /log ?in|pay|admin|status|deliver/i.test(n ?? ""))).toEqual([]);
    expect(screen.queryByRole("textbox")).toBeNull();
  });
});
