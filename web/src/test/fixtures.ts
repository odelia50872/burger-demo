import type { MenuItem, Order } from "../api/types";

export const menu: MenuItem[] = [
  { id: "classic", name: "Classic Burger", description: "beef patty, lettuce, tomato", price: 4200, imagePath: "/images/classic.jpg" },
  { id: "veggie", name: "Veggie Burger", description: "plant patty, avocado", price: 3800, imagePath: "/images/veggie.jpg" },
];

export const orders: Order[] = [
  {
    id: "6750a1b2c3d4e5f6a7b8c9d0",
    items: [
      { burgerId: "classic", name: "Classic Burger", quantity: 2, unitPrice: 4200 },
      { burgerId: "veggie", name: "Veggie Burger", quantity: 1, unitPrice: 3800 },
    ],
    total: 12200,
    status: "received",
    createdAt: "2026-12-07T12:00:00.000Z",
  },
];
