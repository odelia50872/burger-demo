import { afterEach, describe, expect, it } from "vitest";
import { buildApp } from "../src/app.js";
import { Burger } from "../src/menu/burger.model.js";
import { seedMenu } from "../src/menu/menu.service.js";
import { SEED_BURGERS } from "../src/menu/seed-data.js";
import { useTestDatabase } from "./db-helpers.js";

describe("menu", () => {
  useTestDatabase();

  const apps: ReturnType<typeof buildApp>[] = [];
  afterEach(() => Promise.all(apps.splice(0).map((app) => app.close())));

  const getMenu = () => {
    const app = buildApp();
    apps.push(app);
    return app.inject({ method: "GET", url: "/api/v1/menu" });
  };

  it("AC-M1: returns exactly 5 burgers on a freshly seeded database", async () => {
    await seedMenu();

    const response = await getMenu();

    expect(response.statusCode).toBe(200);
    expect(response.json()).toHaveLength(5);
  });

  it("AC-M2: each item has id, name, description and an integer price only", async () => {
    await seedMenu();

    const items = (await getMenu()).json();

    for (const item of items) {
      expect(Object.keys(item).sort()).toEqual(["description", "id", "name", "price"]);
      expect(typeof item.id).toBe("string");
      expect(typeof item.name).toBe("string");
      expect(typeof item.description).toBe("string");
      expect(Number.isInteger(item.price)).toBe(true);
    }
  });

  it("AC-M3: seeding twice does not create duplicates", async () => {
    await seedMenu();
    await seedMenu();

    expect(await Burger.countDocuments()).toBe(5);
    expect((await getMenu()).json()).toHaveLength(5);
  });

  it("seeding removes burgers that are not in the seed", async () => {
    await seedMenu();
    await Burger.create({
      _id: "stale",
      name: "Stale",
      description: "stale",
      price: 1,
      position: 99,
    });

    await seedMenu();

    expect(await Burger.countDocuments()).toBe(5);
    expect(await Burger.exists({ _id: "stale" })).toBeNull();
  });

  it("AC-M4: returns the seed order, identical on consecutive calls", async () => {
    await seedMenu();

    const first = (await getMenu()).json();
    const second = (await getMenu()).json();

    expect(first.map((item: { name: string }) => item.name)).toEqual([
      "Classic Burger",
      "Double Burger",
      "Spicy Burger",
      "Mushroom Burger",
      "Veggie Burger",
    ]);
    expect(second).toEqual(first);
  });

  it("AC-M5: seeded burgers match the spec seed data exactly", async () => {
    await seedMenu();

    expect((await getMenu()).json()).toEqual([
      { id: "classic", name: "Classic Burger", description: "beef patty, lettuce, tomato, house sauce", price: 4200 },
      { id: "double", name: "Double Burger", description: "two beef patties, pickles, onion", price: 5800 },
      { id: "spicy", name: "Spicy Burger", description: "beef patty, jalapeños, spicy mayo", price: 4800 },
      { id: "mushroom", name: "Mushroom Burger", description: "beef patty, sautéed mushrooms, onion", price: 5000 },
      { id: "veggie", name: "Veggie Burger", description: "plant-based patty, lettuce, tomato", price: 4400 },
    ]);
    expect(SEED_BURGERS.map((b) => b.position)).toEqual([1, 2, 3, 4, 5]);
  });

  it("returns 500 in the Error shape when the database fails", async () => {
    const app = buildApp();
    apps.push(app);
    const original = Burger.find;
    Burger.find = (() => {
      throw new Error("boom");
    }) as typeof Burger.find;

    try {
      const response = await app.inject({ method: "GET", url: "/api/v1/menu" });

      expect(response.statusCode).toBe(500);
      expect(response.json()).toMatchObject({
        statusCode: 500,
        error: "Internal Server Error",
        message: "boom",
      });
    } finally {
      Burger.find = original;
    }
  });
});
