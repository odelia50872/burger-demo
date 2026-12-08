import Fastify, { type FastifyInstance } from "fastify";
import { isDbReady } from "./db.js";
import { menuRoutes } from "./menu/menu.routes.js";
import { orderRoutes } from "./orders/order.routes.js";

export const API_PREFIX = "/api/v1";

export type ReadinessFn = () => boolean;

export interface AppOptions {
  isReady?: ReadinessFn;
}

export const buildApp = ({
  isReady = isDbReady,
}: AppOptions = {}): FastifyInstance => {
  const app = Fastify({
    logger: false,
    ajv: { customOptions: { coerceTypes: false } },
  });

  app.register(
    async (api) => {
      api.get("/health", async (_request, reply) =>
        isReady()
          ? { status: "ok" as const }
          : reply.code(503).send({ status: "error" as const }),
      );
      await api.register(menuRoutes);
      await api.register(orderRoutes);
    },
    { prefix: API_PREFIX },
  );

  return app;
};
