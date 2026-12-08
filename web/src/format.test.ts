import { describe, expect, it } from "vitest";
import { formatPrice } from "./format";

describe("formatPrice", () => {
  it("AC-M7: shows ILS symbol before a whole number", () => {
    expect(formatPrice(4200)).toBe("₪42");
    expect(formatPrice(14200)).toBe("₪142");
  });
});
