import { fireEvent, render, screen, waitFor, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { describe, expect, it } from "vitest";
import { App } from "./App";
import { imageUrl } from "./api/client";
import { formatPrice } from "./format";
import { errorResponse, recordedRequests, requestedPaths, stubFetch } from "./test/fetchStub";
import { menu, orders } from "./test/fixtures";

const MENU = "/api/v1/menu";
const ORDERS = "/api/v1/orders";
const POST_ORDERS = `POST ${ORDERS}`;
const created = { ...orders[0], total: 14200 };
const SENDING = "Sending…";

const menuWithoutImage = [menu[0], { ...menu[1], imagePath: undefined }];

const renderMenu = async (routes: Parameters<typeof stubFetch>[0] = {}, items = menu) => {
  const fetchMock = stubFetch({ [MENU]: [items], ...routes });
  const view = render(<App />);
  await screen.findByText("Classic Burger");
  return { fetchMock, ...view };
};

const burgerCard = (name: string) => screen.getByText(name).closest("li") as HTMLElement;
const button = (name: string) => screen.getByRole("button", { name }) as HTMLButtonElement;
const quantityOf = (name: string) => screen.getByLabelText(`${name} quantity`).textContent;
const pending = () => {
  let resolve: (response: Response) => void = () => {};
  const promise = new Promise<Response>((r) => {
    resolve = r;
  });
  return { promise, resolve };
};
const quantityButtons = (): HTMLButtonElement[] =>
  screen.getAllByRole("button").filter((b): b is HTMLButtonElement => /^(Add|Remove) one /.test(b.getAttribute("aria-label") ?? ""));

describe("imageUrl", () => {
  it("AC-V1: returns the same-origin path unchanged", () => {
    expect(imageUrl("/images/classic.jpg")).toBe("/images/classic.jpg");
  });
});

describe("burger images", () => {
  it("AC-V1, AC-V6: each burger with imagePath shows an img built from imagePath with alt = name", async () => {
    const { fetchMock } = await renderMenu();
    const classic = within(burgerCard("Classic Burger")).getByRole("img") as HTMLImageElement;
    const veggie = within(burgerCard("Veggie Burger")).getByRole("img") as HTMLImageElement;
    expect(classic.getAttribute("alt")).toBe("Classic Burger");
    expect(classic.getAttribute("src")).toBe("/images/classic.jpg");
    expect(veggie.getAttribute("alt")).toBe("Veggie Burger");
    expect(veggie.getAttribute("src")).toBe("/images/veggie.jpg");
    expect(requestedPaths(fetchMock)).toEqual([MENU]);
  });

  it("AC-V3: placeholder box is behind the image before load, after load and after error", async () => {
    const { container } = await renderMenu();
    const card = burgerCard("Classic Burger");
    const img = within(card).getByRole("img");
    expect(card.querySelector(".burger-image")).not.toBeNull();
    expect(img.classList.contains("is-loading")).toBe(true);
    fireEvent.load(img);
    expect(img.classList.contains("is-loading")).toBe(false);
    expect(card.querySelector(".burger-image")).not.toBeNull();
    const other = within(burgerCard("Veggie Burger")).getByRole("img");
    fireEvent.error(other);
    expect(other.classList.contains("is-loading")).toBe(true);
    expect(container.querySelectorAll(".burger-image")).toHaveLength(2);
  });

  it("AC-V3: after an image error name, description, price and controls show and work", async () => {
    await renderMenu();
    const card = burgerCard("Classic Burger");
    fireEvent.error(within(card).getByRole("img"));
    expect(within(card).getByText("Classic Burger")).toBeTruthy();
    expect(within(card).getByText("beef patty, lettuce, tomato")).toBeTruthy();
    expect(within(card).getByText("₪42")).toBeTruthy();
    await userEvent.click(button("Add one Classic Burger"));
    expect(quantityOf("Classic Burger")).toBe("1");
  });

  it("AC-V1, AC-V3, AC-V6: without imagePath there is a placeholder box named after the burger, no img and no image request", async () => {
    const { fetchMock } = await renderMenu({}, menuWithoutImage);
    const card = burgerCard("Veggie Burger");
    const box = card.querySelector(".burger-image");
    expect(box).not.toBeNull();
    expect(box?.getAttribute("role")).toBe("img");
    expect(box?.getAttribute("aria-label")).toBe("Veggie Burger");
    expect(card.querySelector("img")).toBeNull();
    expect(within(card).getByText("plant patty, avocado")).toBeTruthy();
    expect(within(card).getByText("₪38")).toBeTruthy();
    await userEvent.click(button("Add one Veggie Burger"));
    expect(quantityOf("Veggie Burger")).toBe("1");
    expect(requestedPaths(fetchMock)).toEqual([MENU]);
  });

  it("AC-B1, AC-B3: each card shows its price once, in the price badge next to the image box, also without imagePath", async () => {
    await renderMenu({}, menuWithoutImage);
    menuWithoutImage.forEach((item) => {
      const matches = within(burgerCard(item.name)).getAllByText(formatPrice(item.price));
      expect(matches).toHaveLength(1);
      expect(matches[0].classList.contains("price-badge")).toBe(true);
      const media = matches[0].closest(".burger-media");
      expect(media).not.toBeNull();
      expect(media?.querySelector(".burger-image")).not.toBeNull();
    });
  });

  it("AC-V5: My orders shows no images", async () => {
    const { container } = await renderMenu({ [ORDERS]: [orders] });
    await userEvent.click(button("My orders"));
    await screen.findByText("Classic Burger x 2");
    expect(container.querySelector("img, .burger-image")).toBeNull();
  });
});

describe("header, tabs and cards", () => {
  it("AC-S1: the header 'Burger Demo' shows on both screens", async () => {
    await renderMenu({ [ORDERS]: [orders] });
    expect(screen.getByRole("banner").textContent).toBe("Burger Demo");
    await userEvent.click(button("My orders"));
    await screen.findByText("Classic Burger x 2");
    expect(screen.getByRole("banner").textContent).toBe("Burger Demo");
  });

  it("AC-T1, AC-T2, AC-T3: tabs have different icons, exact labels, and switching works", async () => {
    await renderMenu({ [ORDERS]: [orders] });
    const menuTab = button("Menu");
    const ordersTab = button("My orders");
    expect(menuTab.textContent).toBe("Menu");
    expect(ordersTab.textContent).toBe("My orders");
    const menuIcon = menuTab.querySelector("svg[data-icon]");
    const ordersIcon = ordersTab.querySelector("svg[data-icon]");
    expect(menuIcon?.getAttribute("data-icon")).toBe("restaurant");
    expect(ordersIcon?.getAttribute("data-icon")).toBe("receipt");
    expect(menuIcon?.querySelector("path")?.getAttribute("d")).not.toBe(ordersIcon?.querySelector("path")?.getAttribute("d"));
    expect(menuIcon?.getAttribute("viewBox")).toBe("0 -960 960 960");
    expect(menuIcon?.getAttribute("aria-hidden")).toBe("true");
    await userEvent.click(ordersTab);
    expect(ordersTab.getAttribute("aria-current")).toBe("page");
    await screen.findByText("Classic Burger x 2");
    await userEvent.click(menuTab);
    expect(menuTab.getAttribute("aria-current")).toBe("page");
  });

  it("AC-S4: each burger and each order is a card", async () => {
    const { container } = await renderMenu({ [ORDERS]: [orders] });
    expect(container.querySelectorAll("li.card")).toHaveLength(2);
    await userEvent.click(button("My orders"));
    await screen.findByText("Classic Burger x 2");
    expect(container.querySelectorAll("li.card")).toHaveLength(orders.length);
  });

  it("AC-G1, AC-G13: the Menu list has class menu-grid and the My orders list does not", async () => {
    const { container } = await renderMenu({ [ORDERS]: [orders] });
    expect(burgerCard("Classic Burger").parentElement?.classList.contains("menu-grid")).toBe(true);
    await userEvent.click(button("My orders"));
    await screen.findByText("Classic Burger x 2");
    const ordersList = container.querySelector("li.card")?.parentElement;
    expect(ordersList?.classList.contains("card-list")).toBe(true);
    expect(ordersList?.classList.contains("menu-grid")).toBe(false);
  });
});

describe("disabled while sending", () => {
  const startSending = async () => {
    const reply = pending();
    const { fetchMock } = await renderMenu({ [POST_ORDERS]: [reply.promise] });
    fireEvent.click(button("Add one Classic Burger"));
    fireEvent.click(button("Add one Classic Burger"));
    fireEvent.click(button("Add one Veggie Burger"));
    fireEvent.click(button("Place order"));
    await screen.findByRole("button", { name: SENDING });
    return { fetchMock, reply };
  };

  it("AC-Q1, AC-Q3, AC-Q4, AC-Q6: while pending all +/- and Place order are disabled, clicks change nothing, label is 'Sending…', one request", async () => {
    const { fetchMock } = await startSending();
    const place = button(SENDING);
    expect(place.textContent).toBe("Sending…");
    expect(place.textContent).toHaveLength(8);
    expect(place.disabled).toBe(true);
    expect(quantityButtons()).toHaveLength(4);
    quantityButtons().forEach((b) => {
      expect(b.disabled).toBe(true);
      fireEvent.click(b);
    });
    fireEvent.click(place);
    expect(quantityOf("Classic Burger")).toBe("2");
    expect(quantityOf("Veggie Burger")).toBe("1");
    expect(recordedRequests(fetchMock).filter((r) => r.method === "POST")).toHaveLength(1);
  });

  it("AC-Q2, AC-Q3, AC-Q6: after success the label is 'Place order', quantities are cleared and the 0..10 rules apply", async () => {
    const { reply } = await startSending();
    reply.resolve(new Response(JSON.stringify(created), { status: 200 }));
    await screen.findByText("Order placed. Total: ₪142");
    expect(button("Place order").disabled).toBe(true);
    expect(quantityOf("Classic Burger")).toBe("0");
    expect(button("Remove one Classic Burger").disabled).toBe(true);
    expect(button("Add one Classic Burger").disabled).toBe(false);
    await userEvent.click(button("Add one Classic Burger"));
    expect(quantityOf("Classic Burger")).toBe("1");
  });

  it("AC-Q2, AC-Q3, AC-Q6: after failure the label is 'Place order', quantities are kept and controls are enabled again", async () => {
    const { reply } = await startSending();
    reply.resolve(errorResponse(500));
    await screen.findByText("Something went wrong");
    expect(button("Place order").disabled).toBe(false);
    expect(quantityOf("Classic Burger")).toBe("2");
    expect(quantityOf("Veggie Burger")).toBe("1");
    expect(button("Remove one Classic Burger").disabled).toBe(false);
    expect(button("Add one Classic Burger").disabled).toBe(false);
    await userEvent.click(button("Add one Classic Burger"));
    expect(quantityOf("Classic Burger")).toBe("3");
  });

  it("AC-Q1: a failed request via a rejected fetch also re-enables the controls", async () => {
    const reply = pending();
    await renderMenu({ [POST_ORDERS]: [reply.promise] });
    fireEvent.click(button("Add one Classic Burger"));
    fireEvent.click(button("Place order"));
    await screen.findByRole("button", { name: SENDING });
    reply.resolve(errorResponse(400));
    await waitFor(() => expect(button("Place order").disabled).toBe(false));
  });
});
