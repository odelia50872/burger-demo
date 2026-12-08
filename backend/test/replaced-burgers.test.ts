import { describe, expect, it } from "vitest";
import { Burger } from "../src/menu/burger.model.js";
import { seedMenu } from "../src/menu/menu.service.js";
import { Order } from "../src/orders/order.model.js";
import { relabelReplacedBurgers } from "../src/orders/order.service.js";
import { useApp, useTestDatabase } from "./db-helpers.js";

const DINER = {
  _id: "diner",
  name: "Diner Burger",
  description: "beef patty, cheddar, tomato relish, lettuce",
  price: 5000,
  position: 4,
  imagePath: "/images/diner.jpg",
};

describe("Diner Burger replaces the Mushroom Burger", () => {
  useTestDatabase();
  const createApp = useApp();

  const createMushroomOrder = () =>
    Order.create({
      items: [
        { burgerId: "classic", name: "Classic Burger", quantity: 2, unitPrice: 4200 },
        { burgerId: "mushroom", name: "Mushroom Burger", quantity: 3, unitPrice: 5000 },
      ],
      total: 23400,
    });

  it("AC-I3, AC-I10: seeding a database holding mushroom at position 4 gives 5 burgers with diner at position 4", async () => {
    await seedMenu();
    await Burger.deleteOne({ _id: "diner" });
    await Burger.create({
      _id: "mushroom",
      name: "Mushroom Burger",
      description: "beef patty, sautéed mushrooms, onion",
      price: 5000,
      position: 4,
      imagePath: "/images/mushroom.jpg",
    });

    await seedMenu();

    expect(await Burger.countDocuments()).toBe(5);
    expect(await Burger.exists({ _id: "mushroom" })).toBeNull();
    expect(await Burger.findOne({ position: 4 }).lean()).toMatchObject(DINER);
  });

  it("AC-I10: relabel changes burgerId and name of the mushroom line only and keeps everything else", async () => {
    const before = (await createMushroomOrder()).toObject();

    await relabelReplacedBurgers();

    const after = (await Order.findById(before._id).lean())!;
    expect(after.items).toEqual([
      { burgerId: "classic", name: "Classic Burger", quantity: 2, unitPrice: 4200 },
      { burgerId: "diner", name: "Diner Burger", quantity: 3, unitPrice: 5000 },
    ]);
    expect(after.total).toBe(before.total);
    expect(after.status).toBe(before.status);
    expect(after.createdAt).toEqual(before.createdAt);
  });

  it("AC-I10: a second relabel changes nothing", async () => {
    await createMushroomOrder();

    expect(await relabelReplacedBurgers()).toBe(1);
    const afterFirst = await Order.find().lean();
    expect(await relabelReplacedBurgers()).toBe(0);

    expect(await Order.find().lean()).toEqual(afterFirst);
  });

  it("AC-I10: GET /orders shows Diner Burger and never Mushroom Burger after relabelling", async () => {
    await seedMenu();
    await createMushroomOrder();
    await relabelReplacedBurgers();

    const response = await createApp().inject({ method: "GET", url: "/api/v1/orders" });

    expect(response.statusCode).toBe(200);
    expect(response.body).toContain("Diner Burger");
    expect(response.body).not.toContain("Mushroom Burger");
    expect(response.json()[0].total).toBe(23400);
  });
});
