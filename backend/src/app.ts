import { fileURLToPath } from "node:url";
import fastifyStatic from "@fastify/static";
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

  app.register(fastifyStatic, {
    prefix: "/images/",
    root: fileURLToPath(new URL("../public/images", import.meta.url)),
    decorateReply: false,
    index: false,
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
