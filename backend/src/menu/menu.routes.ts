import type { FastifyPluginAsync } from "fastify";
import { listMenu } from "./menu.service.js";

export const menuRoutes: FastifyPluginAsync = async (api) => {
  api.get("/menu", async () => listMenu());
};
