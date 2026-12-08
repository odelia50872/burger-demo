import mongoose, { type InferSchemaType } from "mongoose";

const burgerSchema = new mongoose.Schema(
  {
    _id: { type: String, required: true },
    name: { type: String, required: true },
    description: { type: String, required: true },
    price: {
      type: Number,
      required: true,
      min: 0,
      validate: Number.isInteger,
    },
    position: { type: Number, required: true, unique: true },
    imagePath: { type: String },
  },
  { versionKey: false },
);

export type BurgerDoc = InferSchemaType<typeof burgerSchema> & { _id: string };

export const Burger = mongoose.model("Burger", burgerSchema);
