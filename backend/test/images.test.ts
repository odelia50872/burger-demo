import { readdirSync, readFileSync, statSync } from "node:fs";
import { describe, expect, it } from "vitest";
import { Burger } from "../src/menu/burger.model.js";
import { seedMenu, toMenuItem } from "../src/menu/menu.service.js";
import { SEED_BURGERS } from "../src/menu/seed-data.js";
import { useApp, useTestDatabase } from "./db-helpers.js";

const IMAGES_DIR = new URL("../public/images/", import.meta.url);
const LICENSES = new URL("../../docs/assets/LICENSES.md", import.meta.url);
const MAX_BYTES = 200 * 1024;
const OWNER_LICENSE = "Owner's own work";
const IMAGE_LICENSES = ["CC0", "Unsplash License", "Pexels License", OWNER_LICENSE];

const imageFiles = () => readdirSync(IMAGES_DIR).sort();

const SIDE = 800;

const jpegSize = (file: string) => {
  const data = readFileSync(new URL(file, IMAGES_DIR));
  let offset = 2;
  while (offset + 9 < data.length) {
    const marker = data[offset + 1]!;
    if (marker === 0xc0 || marker === 0xc2) {
      return { height: data.readUInt16BE(offset + 5), width: data.readUInt16BE(offset + 7) };
    }
    offset += 2 + data.readUInt16BE(offset + 2);
  }
  throw new Error(`no SOF marker in ${file}`);
};

const licenseRows = () =>
  readFileSync(LICENSES, "utf8")
    .split("\n")
    .filter((line) => line.startsWith("|") && !line.startsWith("|---"))
    .map((line) => line.split("|").slice(1, -1).map((cell) => cell.trim()))
    .slice(1);

describe("burger images", () => {
  useTestDatabase();

  const createApp = useApp();

  it("AC-I1: every seeded menu item returns its imagePath", async () => {
    await seedMenu();

    const items = (await createApp().inject({ method: "GET", url: "/api/v1/menu" })).json();

    expect(items.map((item: { imagePath: string }) => item.imagePath)).toEqual(
      SEED_BURGERS.map((b) => `/images/${b._id}.jpg`),
    );
  });

  it("AC-I2: each imagePath is served as image/jpeg", async () => {
    await seedMenu();
    const app = createApp();
    const items = (await app.inject({ method: "GET", url: "/api/v1/menu" })).json();

    for (const item of items) {
      const response = await app.inject({ method: "GET", url: item.imagePath });
      expect(response.statusCode).toBe(200);
      expect(response.headers["content-type"]).toContain("image/jpeg");
    }
  });

  it("returns 404 in the Error shape for an unknown image", async () => {
    const response = await createApp().inject({ method: "GET", url: "/images/nope.jpg" });

    expect(response.statusCode).toBe(404);
    expect(response.json()).toMatchObject({ statusCode: 404, error: "Not Found" });
  });

  it("does not list the images directory", async () => {
    const response = await createApp().inject({ method: "GET", url: "/images/" });

    expect(response.statusCode).not.toBe(200);
    expect(response.body).not.toContain("classic.jpg");
  });

  it("AC-I3: seeding twice yields 5 burgers, each with imagePath", async () => {
    await seedMenu();
    await seedMenu();

    const burgers = await Burger.find().lean();
    expect(burgers).toHaveLength(5);
    for (const burger of burgers) expect(burger.imagePath).toBe(`/images/${burger._id}.jpg`);
  });

  it("AC-I3: seeding adds imagePath to existing burgers without one", async () => {
    await Burger.collection.insertMany(
      SEED_BURGERS.map(({ imagePath: _imagePath, ...fields }) => ({ ...fields })),
    );
    expect(await Burger.countDocuments({ imagePath: { $exists: true } })).toBe(0);

    await seedMenu();

    expect(await Burger.countDocuments()).toBe(5);
    expect(await Burger.countDocuments({ imagePath: { $exists: true } })).toBe(5);
  });

  it("toMenuItem omits imagePath for a document without it", () => {
    const { imagePath: _imagePath, ...fields } = SEED_BURGERS[0]!;

    const item = toMenuItem(fields);

    expect(item).not.toHaveProperty("imagePath");
  });
});

describe("image provenance", () => {
  it("AC-I7: exactly the 5 seed images exist as JPEG files of at most 200 KB", () => {
    expect(imageFiles()).toEqual(SEED_BURGERS.map((b) => `${b._id}.jpg`).sort());
    for (const file of imageFiles()) {
      expect(statSync(new URL(file, IMAGES_DIR)).size).toBeLessThanOrEqual(MAX_BYTES);
      expect(readFileSync(new URL(file, IMAGES_DIR)).subarray(0, 3).toString("hex")).toBe("ffd8ff");
    }
  });

  it("AC-I7: every image is exactly 800x800 (JPEG SOF0/SOF2)", () => {
    for (const file of imageFiles()) {
      expect(jpegSize(file), file).toEqual({ width: SIDE, height: SIDE });
    }
  });

  it("AC-I2: each seed imagePath points to an existing image file", () => {
    for (const { imagePath } of SEED_BURGERS) {
      expect(imageFiles()).toContain(imagePath.replace("/images/", ""));
    }
  });

  it("AC-I5, AC-I6: every image has a complete row with an allowed license", () => {
    const rows = licenseRows();

    for (const file of imageFiles()) {
      const row = rows.find(([name]) => name!.endsWith(`/${file}`));
      expect(row, file).toBeDefined();
      const [, source, author, license] = row!;
      expect(author).not.toBe("");
      expect(IMAGE_LICENSES).toContain(license);
      if (license === OWNER_LICENSE) {
        expect(source).toMatch(/^owner-created( \(|,)/);
        expect(source).toContain("incoming-images/");
        expect(author).toBe("Odelia Nakache");
      } else {
        expect(source).toMatch(/^https:\/\//);
      }
    }
  });

  it("AC-I5, AC-T4: every row has a non-empty source, author and license; icons and fonts are listed", () => {
    const rows = licenseRows();

    for (const row of rows) {
      expect(row).toHaveLength(4);
      for (const cell of row) expect(cell).not.toBe("");
    }
    for (const icon of ["restaurant", "receipt"]) {
      const row = rows.find(([name]) => name!.startsWith(`icon ${icon}`));
      expect(row?.[3]).toBe("Apache-2.0");
    }
    expect(rows.some(([name]) => name!.startsWith("fonts: system fonts only"))).toBe(true);
  });
});
