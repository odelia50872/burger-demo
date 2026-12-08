import mongoose, { type InferSchemaType } from "mongoose";

export const ORDER_STATUS_RECEIVED = "received";

const orderItemSchema = new mongoose.Schema(
  {
    burgerId: { type: String, required: true },
    name: { type: String, required: true },
    quantity: { type: Number, required: true, min: 1, max: 10, validate: Number.isInteger },
    unitPrice: { type: Number, required: true, min: 0, validate: Number.isInteger },
  },
  { _id: false },
);

const orderSchema = new mongoose.Schema(
  {
    items: { type: [orderItemSchema], required: true },
    total: { type: Number, required: true, min: 0, validate: Number.isInteger },
    status: { type: String, enum: [ORDER_STATUS_RECEIVED], default: ORDER_STATUS_RECEIVED, required: true },
  },
  { versionKey: false, timestamps: { createdAt: true, updatedAt: false } },
);

orderSchema.index({ createdAt: -1, _id: -1 });

export type OrderDoc = InferSchemaType<typeof orderSchema> & {
  _id: mongoose.Types.ObjectId;
  createdAt: Date;
};

export const Order = mongoose.model("Order", orderSchema);
