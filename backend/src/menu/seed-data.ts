export interface SeedBurger {
  _id: string;
  name: string;
  description: string;
  price: number;
  position: number;
  imagePath: string;
}

export const SEED_BURGERS: readonly SeedBurger[] = [
  {
    _id: "classic",
    name: "Classic Burger",
    description: "beef patty, lettuce, tomato, house sauce",
    price: 4200,
    position: 1,
    imagePath: "/images/classic.jpg",
  },
  {
    _id: "double",
    name: "Double Burger",
    description: "two beef patties, pickles, onion",
    price: 5800,
    position: 2,
    imagePath: "/images/double.jpg",
  },
  {
    _id: "spicy",
    name: "Spicy Burger",
    description: "beef patty, jalapeños, spicy mayo",
    price: 4800,
    position: 3,
    imagePath: "/images/spicy.jpg",
  },
  {
    _id: "mushroom",
    name: "Mushroom Burger",
    description: "beef patty, sautéed mushrooms, onion",
    price: 5000,
    position: 4,
    imagePath: "/images/mushroom.jpg",
  },
  {
    _id: "veggie",
    name: "Veggie Burger",
    description: "plant-based patty, lettuce, tomato",
    price: 4400,
    position: 5,
    imagePath: "/images/veggie.jpg",
  },
];
