import { connectDb, disconnectDb } from "./db.js";
import { requireEnv } from "./env.js";
import { seedMenu } from "./menu/menu.service.js";

await connectDb(requireEnv("MONGODB_URI"));
await seedMenu();
await disconnectDb();
console.log("Menu seeded");
