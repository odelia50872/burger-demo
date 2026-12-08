import { Burger, type BurgerDoc } from "./burger.model.js";
import { SEED_BURGERS } from "./seed-data.js";

export interface MenuItem {
  id: string;
  name: string;
  description: string;
  price: number;
  imagePath?: string;
}

export const toMenuItem = (burger: BurgerDoc): MenuItem => ({
  id: burger._id,
  name: burger.name,
  description: burger.description,
  price: burger.price,
  ...(burger.imagePath ? { imagePath: burger.imagePath } : {}),
});

export const seedMenu = async (): Promise<void> => {
  await Burger.bulkWrite(
    SEED_BURGERS.map(({ _id, ...fields }) => ({
      updateOne: { filter: { _id }, update: { $set: fields }, upsert: true },
    })),
  );
  await Burger.deleteMany({ _id: { $nin: SEED_BURGERS.map((b) => b._id) } });
};

export const listMenu = async (): Promise<MenuItem[]> => {
  const burgers = await Burger.find().sort({ position: 1 }).lean();
  return burgers.map(toMenuItem);
};
