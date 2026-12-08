import type { FastifyPluginAsync } from "fastify";
import { createOrder, listOrders, type CreateOrderItemInput } from "./order.service.js";

const createOrderSchema = {
  body: {
    type: "object",
    required: ["items"],
    properties: {
      items: {
        type: "array",
        minItems: 1,
        items: {
          type: "object",
          required: ["burgerId", "quantity"],
          properties: {
            burgerId: { type: "string" },
            quantity: { type: "integer", minimum: 1, maximum: 10 },
          },
        },
      },
    },
  },
} as const;

export const orderRoutes: FastifyPluginAsync = async (api) => {
  api.post<{ Body: { items: CreateOrderItemInput[] } }>(
    "/orders",
    { schema: createOrderSchema },
    async (request, reply) => {
      const order = await createOrder(request.body.items);
      return reply.code(201).send(order);
    },
  );

  api.get("/orders", async () => listOrders());
};
