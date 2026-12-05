import React from "react";
import { beforeEach, describe, expect, it, vi } from "vitest";
import { fireEvent, render, screen, waitFor } from "@testing-library/react";
import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import BoqCalculatorPage from "@/app/app/boq-calculator/page";
import { AuthProvider } from "@/lib/auth-provider";

vi.mock("next/navigation", () => ({
  useRouter: () => ({ push: vi.fn(), replace: vi.fn() }),
  usePathname: () => "/app/boq-calculator",
  useSearchParams: () => new URLSearchParams()
}));

function renderWithProviders(ui: React.ReactNode) {
  const client = new QueryClient({
    defaultOptions: { queries: { retry: false } }
  });
  return render(
    <QueryClientProvider client={client}>
      <AuthProvider>{ui}</AuthProvider>
    </QueryClientProvider>
  );
}

describe("Phase 2 BOQ Measurement & Material Calculator UI", () => {
  beforeEach(() => {
    vi.restoreAllMocks();
  });

  it("renders masonry calculator, loads specs, and displays API-computed brick & mortar output", async () => {
    vi.stubGlobal(
      "fetch",
      vi.fn(async (input: RequestInfo | URL, init?: RequestInit) => {
        const url = String(input);
        if (url.endsWith("/auth/me")) {
          return new Response(
            JSON.stringify({
              success: true,
              data: {
                id: "u-cust",
                email: "homeowner@tejasnirman.in",
                fullName: "Aarav Homeowner",
                phone: "9849011223",
                status: "ACTIVE",
                preferredLocale: "en-IN",
                preferredUnitSystem: "METRIC_MM",
                activeOrganizationId: null,
                activeOrganization: null,
                organizations: [],
                platformRoles: []
              },
              meta: null,
              error: null,
              traceId: null
            }),
            { status: 200 }
          );
        }
        if (url.endsWith("/boq/masonry-specs")) {
          return new Response(
            JSON.stringify({
              success: true,
              data: [
                {
                  id: "spec-1",
                  specCode: "MODULAR_CLAY_190",
                  materialType: "MODULAR_RED_BRICK",
                  manufacturerName: "Standard IS 1077 Sample",
                  displayName: "Modular Clay Brick (190 x 90 x 90 mm)",
                  lengthMm: 190,
                  widthMm: 90,
                  heightMm: 90,
                  defaultJointMm: 10,
                  defaultMortarRatio: "1:6",
                  defaultWastagePercent: 5,
                  sampleData: true
                }
              ],
              meta: null,
              error: null,
              traceId: null
            }),
            { status: 200 }
          );
        }
        if (url.endsWith("/calculations/masonry") && init?.method === "POST") {
          return new Response(
            JSON.stringify({
              success: true,
              data: {
                formulaCode: "MASONRY_BRICK_MORTAR",
                formulaVersion: 1,
                masonrySpecUsed: "Modular Clay Brick (190 x 90 x 90 mm)",
                grossWallAreaSqM: 30,
                grossWallAreaSqFt: 322.92,
                openingDeductionAreaSqM: 2.1,
                netWallAreaSqM: 27.9,
                grossMasonryVolumeCum: 6,
                deductionVolumeCum: 0.42,
                netMasonryVolumeCum: 5.58,
                bricksPerCubicMetre: 500,
                exactBrickCount: 2790,
                purchaseBrickCount: 2930,
                wetMortarVolumeCum: 1.287,
                dryMortarVolumeCum: 1.7117,
                mortarRatio: "1:6",
                exactCementBags: 7.05,
                purchaseCementBags50Kg: 8,
                sandVolumeCum: 1.467,
                sandVolumeCft: 51.81
              },
              meta: null,
              error: null,
              traceId: null
            }),
            { status: 201 }
          );
        }
        return new Response(JSON.stringify({ success: true, data: [], meta: null, error: null, traceId: null }), {
          status: 200
        });
      })
    );

    renderWithProviders(<BoqCalculatorPage />);

    expect(await screen.findByText(/BOQ Measurement & Material Quantity Calculator/i)).toBeInTheDocument();
    fireEvent.click(screen.getByRole("button", { name: /Calculate Bricks & Mortar/i }));

    await waitFor(() => {
      expect(screen.getByText(/2,930/i)).toBeInTheDocument();
      expect(screen.getByText(/8 Bags Cement/i)).toBeInTheDocument();
    });
  });
});
