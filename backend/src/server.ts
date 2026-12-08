import { buildApp } from "./app.js";
import { connectDb } from "./db.js";
import { requireEnv } from "./env.js";
import { seedMenu } from "./menu/menu.service.js";
import { relabelReplacedBurgers } from "./orders/order.service.js";

const port = Number(process.env.PORT ?? 3000);

await connectDb(requireEnv("MONGODB_URI"));
await seedMenu();
await relabelReplacedBurgers();
const app = buildApp();
await app.listen({ port, host: "0.0.0.0" });
console.log(`API listening on http://localhost:${port}`);
