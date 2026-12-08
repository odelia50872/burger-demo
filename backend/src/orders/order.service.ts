import { Burger } from "../menu/burger.model.js";
import { REPLACED_BURGERS, SEED_BURGERS } from "../menu/seed-data.js";
import { Order, type OrderDoc } from "./order.model.js";

export interface CreateOrderItemInput {
  burgerId: string;
  quantity: number;
}

export interface OrderView {
  id: string;
  items: { burgerId: string; name: string; quantity: number; unitPrice: number }[];
  total: number;
  status: string;
  createdAt: string;
}

export const toOrder = (order: OrderDoc): OrderView => ({
  id: order._id.toHexString(),
  items: order.items.map(({ burgerId, name, quantity, unitPrice }) => ({
    burgerId,
    name,
    quantity,
    unitPrice,
  })),
  total: order.total,
  status: order.status,
  createdAt: order.createdAt.toISOString(),
});

const badRequest = (message: string): Error =>
  Object.assign(new Error(message), { statusCode: 400 });

const assertNoDuplicates = (items: CreateOrderItemInput[]): void => {
  const seen = new Set<string>();
  for (const { burgerId } of items) {
    if (seen.has(burgerId)) throw badRequest(`Duplicate burger id: ${burgerId}`);
    seen.add(burgerId);
  }
};

export const createOrder = async (items: CreateOrderItemInput[]): Promise<OrderView> => {
  assertNoDuplicates(items);
  const burgers = await Burger.find({ _id: { $in: items.map((i) => i.burgerId) } }).lean();
  const byId = new Map(burgers.map((b) => [b._id, b]));

  const lines = items.map(({ burgerId, quantity }) => {
    const burger = byId.get(burgerId);
    if (!burger) throw badRequest(`Unknown burger id: ${burgerId}`);
    return { burgerId, name: burger.name, quantity, unitPrice: burger.price };
  });
  const total = lines.reduce((sum, line) => sum + line.unitPrice * line.quantity, 0);

  const order = await Order.create({ items: lines, total });
  return toOrder(order.toObject() as OrderDoc);
};

export const listOrders = async (): Promise<OrderView[]> => {
  const orders = await Order.find().sort({ createdAt: -1, _id: -1 }).lean();
  return orders.map((order) => toOrder(order as OrderDoc));
};

export const relabelReplacedBurgers = async (): Promise<number> => {
  let modified = 0;
  for (const { from, to } of REPLACED_BURGERS) {
    const name = SEED_BURGERS.find((burger) => burger._id === to)?.name;
    if (!name) throw new Error(`Replacement burger not in seed: ${to}`);
    const result = await Order.updateMany(
      { "items.burgerId": from },
      { $set: { "items.$[line].burgerId": to, "items.$[line].name": name } },
      { arrayFilters: [{ "line.burgerId": from }] },
    );
    modified += result.modifiedCount;
  }
  return modified;
};
