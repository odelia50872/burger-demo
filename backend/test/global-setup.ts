import { MongoMemoryServer } from "mongodb-memory-server";
import type { TestProject } from "vitest/node";

declare module "vitest" {
  export interface ProvidedContext {
    mongoUri: string;
  }
}

let mongod: MongoMemoryServer | undefined;

export const setup = async (project: TestProject) => {
  mongod = await MongoMemoryServer.create();
  project.provide("mongoUri", mongod.getUri());
};

export const teardown = async () => {
  await mongod?.stop();
};
