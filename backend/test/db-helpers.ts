import { randomUUID } from "node:crypto";
import mongoose from "mongoose";
import { afterAll, beforeAll, beforeEach, inject } from "vitest";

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
