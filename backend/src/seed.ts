import { connectDb, disconnectDb } from "./db.js";
import { requireEnv } from "./env.js";
import { seedMenu } from "./menu/menu.service.js";
import { relabelReplacedBurgers } from "./orders/order.service.js";

await connectDb(requireEnv("MONGODB_URI"));
await seedMenu();
await relabelReplacedBurgers();
await disconnectDb();
console.log("Menu seeded");
