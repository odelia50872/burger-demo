import { afterEach, describe, expect, it } from "vitest";
import { buildApp } from "../src/app.js";

describe("app configuration", () => {
  const apps: ReturnType<typeof buildApp>[] = [];
  afterEach(() => Promise.all(apps.splice(0).map((app) => app.close())));

  it("does not coerce request body types (ADR 0006)", async () => {
    const app = buildApp();
    apps.push(app);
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

  it("AC-X3: exposes no login, payment, admin or order routes", async () => {
    const app = buildApp();
    apps.push(app);

    await app.ready();
    const routes = app.printRoutes({ commonPrefix: false });

    expect(routes).toContain("menu");
    expect(routes).toContain("health");
    expect(routes).not.toMatch(/login|payment|admin|orders|status|deliver/i);
  });
});
