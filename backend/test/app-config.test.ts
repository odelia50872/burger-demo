import { describe, expect, it } from "vitest";
import { useApp } from "./db-helpers.js";

describe("app configuration", () => {
  const createApp = useApp();

  it("does not coerce request body types (ADR 0006)", async () => {
    const app = createApp();
    app.post(
      "/probe",
      {
        schema: {
          body: {
            type: "object",
            properties: { quantity: { type: "integer" } },
            required: ["quantity"],
          },
        },
      },
      async () => ({ ok: true }),
    );

    const rejected = await app.inject({ method: "POST", url: "/probe", payload: { quantity: "3" } });
    const accepted = await app.inject({ method: "POST", url: "/probe", payload: { quantity: 3 } });

    expect(rejected.statusCode).toBe(400);
    expect(accepted.statusCode).toBe(200);
  });

  it("AC-X3: exposes no login, payment, admin, order status or delivery routes", async () => {
    const app = createApp();

    await app.ready();
    const routes = app.printRoutes({ commonPrefix: false });

    expect(routes).toContain("menu");
    expect(routes).toContain("health");
    expect(routes).toContain("orders");
    expect(routes).not.toMatch(/login|payment|admin|status|deliver|cancel/i);
    expect(app.hasRoute({ method: "PATCH", url: "/api/v1/orders/:id" })).toBe(false);
    expect(app.hasRoute({ method: "PUT", url: "/api/v1/orders/:id" })).toBe(false);
    expect(app.hasRoute({ method: "DELETE", url: "/api/v1/orders/:id" })).toBe(false);
  });
});
