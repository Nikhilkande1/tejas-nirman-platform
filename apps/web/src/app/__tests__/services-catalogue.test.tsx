import React from "react";
import { beforeEach, describe, expect, it, vi } from "vitest";
import { render, screen } from "@testing-library/react";
import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import ServicesLandingPage from "@/app/services/page";
import ServiceDetailPage from "@/app/services/[slug]/page";
import { AuthProvider } from "@/lib/auth-provider";

vi.mock("next/navigation", () => ({
  useRouter: () => ({ push: vi.fn(), replace: vi.fn() }),
  usePathname: () => "/services",
  useParams: () => ({ slug: "outdoor-swimming-pools" }),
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

describe("24-Category Home Construction, Luxury & Vastu Services Catalogue UI", () => {
  beforeEach(() => {
    vi.restoreAllMocks();
  });

  it("renders 24-category catalogue landing with Vastu principles and search filters", async () => {
    vi.stubGlobal(
      "fetch",
      vi.fn(async (input: RequestInfo | URL) => {
        const url = String(input);
        if (url.endsWith("/auth/me")) {
          return new Response(JSON.stringify({ success: false }), { status: 401 });
        }
        if (url.endsWith("/services/categories")) {
          return new Response(
            JSON.stringify({
              success: true,
              data: [
                {
                  id: "cat-1",
                  code: "CAT-04",
                  slug: "swimming-pools-and-water-features",
                  name: "Swimming Pools and Water Features",
                  description: "Infinity, indoor, rooftop & plunge swimming pools.",
                  imageUrl: "/images/landscaping/courtyard-pool-solar.jpg",
                  iconKey: "Waves",
                  vastuZone: "North-East (Ishanya Water Element)",
                  vedicArcheologyNote: "Water features cool prevailing summer breezes entering North-East courtyards.",
                  costBucket: "LUXURY_FEATURES",
                  sortOrder: 4,
                  featured: true,
                  sampleData: true,
                  serviceCount: 26
                }
              ],
              meta: null,
              error: null,
              traceId: null
            }),
            { status: 200 }
          );
        }
        if (url.includes("/api/v1/services?")) {
          return new Response(
            JSON.stringify({
              success: true,
              data: [
                {
                  id: "svc-pool",
                  categoryId: "cat-1",
                  categoryCode: "CAT-04",
                  categorySlug: "swimming-pools-and-water-features",
                  categoryName: "Swimming Pools and Water Features",
                  costBucket: "LUXURY_FEATURES",
                  slug: "outdoor-swimming-pools",
                  name: "Outdoor swimming pools",
                  shortDescription: "Custom RCC swimming pool with crystalline waterproofing.",
                  imageUrl: "/images/landscaping/courtyard-pool-solar.jpg",
                  serviceTier: "LUXURY",
                  vastuGuidance: "North-East (Ishanya Water Element)",
                  installationAvailable: true,
                  estimatedDurationLabel: "4 - 8 Weeks",
                  indicativePriceMinInr: 1250000,
                  indicativePriceMaxInr: 4800000,
                  priceUnitLabel: "per pool turnkey (Sample)",
                  priceVisible: true,
                  featured: true,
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
        return new Response("{}", { status: 404 });
      })
    );

    renderWithProviders(<ServicesLandingPage />);

    expect(await screen.findByText(/Build a Home That Feels Like Paradise/i)).toBeInTheDocument();
    expect(await screen.findByRole("heading", { name: /Swimming Pools and Water Features/i })).toBeInTheDocument();
    expect(await screen.findByText(/Outdoor swimming pools/i)).toBeInTheDocument();
    expect(screen.getByPlaceholderText(/Search swimming pool/i)).toBeInTheDocument();
  });

  it("renders detailed service BOM breakdown, supplier comparison, and Vastu specs", async () => {
    vi.stubGlobal(
      "fetch",
      vi.fn(async (input: RequestInfo | URL) => {
        const url = String(input);
        if (url.endsWith("/auth/me")) {
          return new Response(JSON.stringify({ success: false }), { status: 401 });
        }
        if (url.endsWith("/services/outdoor-swimming-pools")) {
          return new Response(
            JSON.stringify({
              success: true,
              data: {
                service: {
                  id: "svc-pool",
                  categoryId: "cat-1",
                  categoryCode: "CAT-04",
                  categorySlug: "swimming-pools-and-water-features",
                  categoryName: "Swimming Pools and Water Features",
                  costBucket: "LUXURY_FEATURES",
                  slug: "outdoor-swimming-pools",
                  name: "Outdoor swimming pools",
                  shortDescription: "RCC outdoor infinity pool.",
                  imageUrl: "/images/landscaping/courtyard-pool-solar.jpg",
                  serviceTier: "LUXURY",
                  vastuGuidance: "North-East (Ishanya Water Element)",
                  installationAvailable: true,
                  estimatedDurationLabel: "4 - 8 Weeks",
                  indicativePriceMinInr: 1250000,
                  indicativePriceMaxInr: 4800000,
                  priceUnitLabel: "per pool turnkey (Sample)",
                  priceVisible: true,
                  featured: true,
                  sampleData: true
                },
                category: {
                  id: "cat-1",
                  code: "CAT-04",
                  slug: "swimming-pools-and-water-features",
                  name: "Swimming Pools and Water Features",
                  description: "Pools",
                  imageUrl: "/images/landscaping/courtyard-pool-solar.jpg",
                  iconKey: "Waves",
                  vastuZone: "North-East (Ishanya Water Element)",
                  vedicArcheologyNote: "Stepped Pushkarini courtyard inspiration",
                  costBucket: "LUXURY_FEATURES",
                  sortOrder: 4,
                  featured: true,
                  sampleData: true,
                  serviceCount: 26
                },
                detailedDescription: "Engineered watertight swimming pool.",
                vedicArcheologyFactor: "Ishanya water cooling principle.",
                warrantySummary: "5 Years Structural Warranty (Sample)",
                maintenanceRequirements: "Weekly pH check",
                galleryImages: ["/images/landscaping/courtyard-pool-solar.jpg"],
                variants: [],
                bomTemplates: [
                  {
                    id: "bom-1",
                    itemCode: "POOL-EXC",
                    materialName: "Earthwork Pool Pit Excavation",
                    workCategory: "EARTHWORK",
                    unitCode: "CUM",
                    formulaExpression: "Length * Width * Depth",
                    defaultQtyPerUnit: 36,
                    defaultWastagePercent: 0,
                    defaultMaterialRateInr: 280,
                    defaultLabourRateInr: 180,
                    defaultInstallationChargeInr: 0
                  }
                ],
                supplierOffers: [
                  {
                    id: "sup-1",
                    supplierProfileId: "s-1",
                    businessProfileId: null,
                    supplierDisplayName: "Telangana UltraBuild Supplies (Sample Offer)",
                    brandName: "Tejas Approved",
                    manufacturerName: "OEM",
                    serviceCity: "Hyderabad",
                    unitPriceInr: 1250000,
                    installationChargeInr: 150000,
                    deliveryChargeInr: 2500,
                    gstRate: 18,
                    estimatedLandedCostInr: 1654950,
                    leadTimeDays: 5,
                    warrantyYears: 2,
                    sampleData: true,
                    verified: true
                  }
                ],
                reviews: []
              },
              meta: null,
              error: null,
              traceId: null
            }),
            { status: 200 }
          );
        }
        return new Response("{}", { status: 404 });
      })
    );

    renderWithProviders(<ServiceDetailPage />);

    expect(await screen.findByText(/Earthwork Pool Pit Excavation/i)).toBeInTheDocument();
    expect(screen.getByText(/Telangana UltraBuild Supplies/i)).toBeInTheDocument();
    expect(screen.getByText(/Ishanya water cooling principle/i)).toBeInTheDocument();
  });
});
