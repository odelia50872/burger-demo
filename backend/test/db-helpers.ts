import { randomUUID } from "node:crypto";
import type { FastifyInstance } from "fastify";
import mongoose from "mongoose";
import { afterAll, afterEach, beforeAll, beforeEach, inject } from "vitest";
import { buildApp, type AppOptions } from "../src/app.js";

export const useApp = () => {
  const apps: FastifyInstance[] = [];
  afterEach(() => Promise.all(apps.splice(0).map((app) => app.close())));

  return (options?: AppOptions) => {
    const app = buildApp(options);
    apps.push(app);
    return app;
  };
};

export const useTestDatabase = () => {
  beforeAll(async () => {
    await mongoose.connect(inject("mongoUri"), { dbName: randomUUID() });
  });

  beforeEach(async () => {
    await mongoose.connection.dropDatabase();
    await mongoose.syncIndexes();
  });

  afterAll(async () => {
    await mongoose.disconnect();
  });
};
