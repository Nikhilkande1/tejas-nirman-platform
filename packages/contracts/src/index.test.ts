import { describe, expect, it } from "vitest";
import { createOrganizationSchema, registerSchema } from "./index";

describe("contracts validation schemas", () => {
  it("accepts strong registration input with Indian phone", () => {
    const parsed = registerSchema.safeParse({
      fullName: "Aarav Reddy",
      email: "aarav@deccanbuilders.in",
      phone: "9876543210",
      password: "StrongPassword123"
    });
    expect(parsed.success).toBe(true);
  });

  it("rejects weak password in registration", () => {
    const parsed = registerSchema.safeParse({
      fullName: "Aarav Reddy",
      email: "aarav@deccanbuilders.in",
      password: "weak"
    });
    expect(parsed.success).toBe(false);
  });

  it("validates GSTIN and Indian pincode in organization onboarding", () => {
    const valid = createOrganizationSchema.safeParse({
      name: "Deccan Infra Projects Pvt Ltd",
      orgType: "BUILDER_DEVELOPER",
      primaryCityId: "11111111-1111-1111-1111-111111111111",
      gstin: "36AAACD1234F1Z5",
      pan: "AAACD1234F",
      hqBranchName: "Jubilee Hills HQ",
      addressLine1: "Road No 36, Jubilee Hills",
      pincode: "500033"
    });
    expect(valid.success).toBe(true);

    const invalidPin = createOrganizationSchema.safeParse({
      name: "Deccan Infra",
      orgType: "BUILDER_DEVELOPER",
      primaryCityId: "11111111-1111-1111-1111-111111111111",
      hqBranchName: "HQ",
      addressLine1: "Road No 36",
      pincode: "000123"
    });
    expect(invalidPin.success).toBe(false);
  });
});
