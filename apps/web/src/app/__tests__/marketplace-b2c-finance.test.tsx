import React from "react";
import { beforeEach, describe, expect, it, vi } from "vitest";
import { fireEvent, render, screen, waitFor } from "@testing-library/react";
import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import ExploreHomesPage from "@/app/explore-homes/page";
import PropertiesPage from "@/app/properties/page";
import HomeLoansPage from "@/app/home-loans/page";
import { AuthProvider } from "@/lib/auth-provider";

vi.mock("next/navigation", () => ({
  useRouter: () => ({ push: vi.fn(), replace: vi.fn() }),
  usePathname: () => "/explore-homes",
  useSearchParams: () => new URLSearchParams()
}));

function wrap(ui: React.ReactNode) {
  const client = new QueryClient({ defaultOptions: { queries: { retry: false } } });
  return render(
    <QueryClientProvider client={client}>
      <AuthProvider>{ui}</AuthProvider>
    </QueryClientProvider>
  );
}

describe("Tejas Nirman B2C Marketplace, Properties & Home Loans UI", () => {
  beforeEach(() => {
    vi.restoreAllMocks();
  });

  it("renders Explore Homes with architectural styles and truthful 3D template distinction", async () => {
    vi.stubGlobal(
      "fetch",
      vi.fn(async (input: RequestInfo | URL) => {
        const url = String(input);
        if (url.endsWith("/auth/me")) {
          return new Response(JSON.stringify({ success: false }), { status: 401 });
        }
        if (url.includes("/marketplace/home-styles")) {
          return new Response(
            JSON.stringify({
              success: true,
              data: [
                {
                  id: "s1",
                  slug: "modern-contemporary",
                  name: "Modern Contemporary Homes",
                  description: "Clean lines",
                  characteristics: ["Glass"],
                  typicalPlotDimensions: "40x60 ft",
                  typicalBuiltupAreaSqft: 2800,
                  indicativeCostMinInr: 7000000,
                  indicativeCostMaxInr: 12000000,
                  heroImageUrl: "/images/hero/hero-luxury-residence.jpg",
                  sortOrder: 1,
                  demo: true
                }
              ]
            }),
            { status: 200, headers: { "Content-Type": "application/json" } }
          );
        }
        if (url.includes("/marketplace/home-designs")) {
          return new Response(
            JSON.stringify({
              success: true,
              data: [
                {
                  id: "d1",
                  styleId: "s1",
                  styleSlug: "modern-contemporary",
                  slug: "kokapet-cantilever",
                  title: "The Kokapet Cantilever Residence",
                  summary: "Cantilever villa",
                  architecturalStyle: "Modern Contemporary Homes",
                  floors: 2,
                  bedrooms: 4,
                  bathrooms: 4,
                  builtUpAreaSqft: 2850,
                  plotDimensions: "40x60 ft",
                  plotAreaSqYds: 267,
                  parkingInfo: "2 Cars",
                  gardenBalconyDetails: "Lawn",
                  estimatedCostMinInr: 7200000,
                  estimatedCostMaxInr: 12500000,
                  materialsOverview: "AAC",
                  customizationOptions: ["Facade"],
                  exteriorImageUrl: "/images/hero/hero-luxury-residence.jpg",
                  interiorImages: [],
                  cityId: null,
                  cityName: "Hyderabad",
                  hasParametric3dTemplate: true,
                  parametricTemplateCode: "MODERN_VILLA_4BHK",
                  demo: true
                },
                {
                  id: "d2",
                  styleId: "s1",
                  styleSlug: "modern-bungalows",
                  slug: "uppal-concept",
                  title: "Uppal Gallery Concept",
                  summary: "Concept only",
                  architecturalStyle: "Independent Houses",
                  floors: 1,
                  bedrooms: 3,
                  bathrooms: 3,
                  builtUpAreaSqft: 1750,
                  plotDimensions: "30x40 ft",
                  plotAreaSqYds: 133,
                  parkingInfo: "1 Car",
                  gardenBalconyDetails: "Porch",
                  estimatedCostMinInr: 4400000,
                  estimatedCostMaxInr: 7400000,
                  materialsOverview: "Clay brick",
                  customizationOptions: [],
                  exteriorImageUrl: "/images/homes/south-indian-contemporary-villa.jpg",
                  interiorImages: [],
                  cityId: null,
                  cityName: "Hyderabad",
                  hasParametric3dTemplate: false,
                  parametricTemplateCode: null,
                  demo: true
                }
              ]
            }),
            { status: 200, headers: { "Content-Type": "application/json" } }
          );
        }
        return new Response("{}", { status: 404 });
      })
    );

    wrap(<ExploreHomesPage />);

    expect(await screen.findByText(/The Kokapet Cantilever Residence/i)).toBeInTheDocument();
    expect(screen.getByText(/Uppal Gallery Concept/i)).toBeInTheDocument();
    expect(screen.getAllByText(/Customize in 3D/i)).toHaveLength(1);
    expect(screen.getByText(/Concept Gallery/i)).toBeInTheDocument();
  });

  it("submits a property enquiry from the Properties Marketplace modal", async () => {
    const fetchSpy = vi.fn(async (input: RequestInfo | URL, init?: RequestInit) => {
      const url = String(input);
      if (url.endsWith("/auth/me")) {
        return new Response(JSON.stringify({ success: false }), { status: 401 });
      }
      if (url.includes("/marketplace/properties/") && init?.method === "POST") {
        return new Response(
          JSON.stringify({
            success: true,
            data: { id: "pe-1", status: "SUBMITTED" }
          }),
          { status: 201, headers: { "Content-Type": "application/json" } }
        );
      }
      if (url.includes("/marketplace/properties")) {
        return new Response(
          JSON.stringify({
            success: true,
            data: [
              {
                id: "prop-kok-1",
                slug: "kokapet-sky-villa-01",
                title: "Neopolis Crest 4BHK Villa",
                listingMode: "BUY",
                propertyType: "VILLA",
                cityId: "111",
                cityName: "Hyderabad",
                locality: "Kokapet",
                addressSummary: "Kokapet Corridor",
                priceInr: 28500000,
                monthlyRentInr: null,
                areaSqft: 3450,
                plotAreaSqYds: 350,
                bedrooms: 4,
                bathrooms: 4,
                facing: "East",
                verificationStatus: "DEMO",
                primaryImageUrl: "/images/properties/gated-community-villas.jpg",
                galleryImages: [],
                highlights: "ORR Exit 1",
                demo: true,
                createdAt: "2026-12-05T10:00:00Z"
              }
            ]
          }),
          { status: 200, headers: { "Content-Type": "application/json" } }
        );
      }
      return new Response("{}", { status: 404 });
    });
    vi.stubGlobal("fetch", fetchSpy);

    wrap(<PropertiesPage />);

    expect(await screen.findByText(/Neopolis Crest 4BHK Villa/i)).toBeInTheDocument();
    fireEvent.click(screen.getByRole("button", { name: /Enquire Now/i }));

    fireEvent.change(screen.getByLabelText(/Your Full Name/i), { target: { value: "Rohan" } });
    fireEvent.change(screen.getByLabelText(/Email Address/i), { target: { value: "rohan@test.in" } });
    fireEvent.change(screen.getByLabelText(/Phone Number/i), { target: { value: "9849012345" } });
    fireEvent.change(screen.getByLabelText(/Message \/ Questions/i), {
      target: { value: "Schedule site tour on Sunday" }
    });
    fireEvent.click(screen.getByRole("button", { name: /Submit Enquiry/i }));

    await waitFor(() => {
      expect(fetchSpy).toHaveBeenCalledWith(
        expect.stringContaining("/marketplace/properties/prop-kok-1/enquiries"),
        expect.objectContaining({ method: "POST" })
      );
    });
    expect(await screen.findByText(/Enquiry submitted/i)).toBeInTheDocument();
  });

  it("calculates reducing-balance EMI accurately and enforces consent on loan enquiry submission", async () => {
    const fetchSpy = vi.fn(async (input: RequestInfo | URL, init?: RequestInit) => {
      const url = String(input);
      if (url.endsWith("/auth/me")) {
        return new Response(JSON.stringify({ success: false }), { status: 401 });
      }
      if (url.includes("/marketplace/finance-partners")) {
        return new Response(
          JSON.stringify({
            success: true,
            data: [
              {
                id: "fp-1",
                organizationId: "org-f1",
                partnerName: "Deccan Housing Finance (DEMO)",
                institutionCategory: "HFC",
                serviceableCities: "Hyderabad",
                regulatoryRegistrationRef: "DEMO-01",
                verificationStatus: "DEMO",
                supportEmail: "finance@deccanhfc.in",
                supportPhone: "9849000000",
                demo: true,
                products: []
              }
            ]
          }),
          { status: 200, headers: { "Content-Type": "application/json" } }
        );
      }
      if (url.includes("/marketplace/loan-enquiries") && init?.method === "POST") {
        return new Response(
          JSON.stringify({
            success: true,
            data: {
              id: "le-1",
              referenceCode: "LNQ-TEST01",
              financeCategory: "HOME_CONSTRUCTION",
              propertyLocation: "Kokapet, Hyderabad",
              estimatedPropertyValueInr: 14000000,
              constructionBudgetInr: 7500000,
              requestedLoanAmountInr: 8500000,
              employmentType: "SALARIED",
              monthlyIncomeRange: "2L-3.5L",
              existingEmiRange: "0-15K",
              creditScoreRange: "750+",
              indicativeEligibleMinInr: 9000000,
              indicativeEligibleMaxInr: 12000000,
              indicativeMonthlyEmiInr: 75000,
              applicantName: "Asha",
              applicantEmail: "asha@test.in",
              applicantPhone: "9849001122",
              assignedFinancePartnerId: "fp-1",
              assignedPartnerName: "Deccan Housing Finance (DEMO)",
              status: "SUBMITTED",
              requestedDocumentsNote: null,
              partnerFollowUpNotes: null,
              consentGranted: true,
              consentGrantedAt: "2026-12-05T10:00:00Z",
              demo: true,
              createdAt: "2026-12-05T10:00:00Z",
              updatedAt: "2026-12-05T10:00:00Z",
              history: []
            }
          }),
          { status: 201, headers: { "Content-Type": "application/json" } }
        );
      }
      return new Response("{}", { status: 404 });
    });
    vi.stubGlobal("fetch", fetchSpy);

    wrap(<HomeLoansPage />);

    // Verify compliance notice
    expect(screen.getByText(/not a bank, HFC, or NBFC lender/i)).toBeInTheDocument();

    // Update EMI inputs to ₹1,00,00,000 @ 9% for 20 yrs -> ~₹89,973
    fireEvent.change(screen.getByLabelText(/^Loan Amount \(INR\)$/i), {
      target: { value: "10000000" }
    });
    fireEvent.change(screen.getByLabelText(/Annual Interest Rate/i), {
      target: { value: "9" }
    });
    fireEvent.change(screen.getByLabelText(/Loan Tenure/i), {
      target: { value: "20" }
    });
    expect(screen.getByText(/₹89,973 \/ mo/)).toBeInTheDocument();

    // Submit button must be disabled until consent checkbox is checked
    const submitBtn = screen.getByRole("button", { name: /Submit Loan Assistance Enquiry/i });
    expect(submitBtn).toBeDisabled();

    fireEvent.change(screen.getByLabelText(/Applicant Full Name/i), { target: { value: "Asha" } });
    fireEvent.change(screen.getByLabelText(/^Email$/i), { target: { value: "asha@test.in" } });
    fireEvent.change(screen.getByLabelText(/Mobile Number/i), { target: { value: "9849001122" } });
    fireEvent.click(screen.getByRole("checkbox"));

    expect(submitBtn).not.toBeDisabled();
    fireEvent.click(submitBtn);

    await waitFor(() => {
      expect(fetchSpy).toHaveBeenCalledWith(
        expect.stringContaining("/marketplace/loan-enquiries"),
        expect.objectContaining({ method: "POST" })
      );
    });
    expect((await screen.findAllByText(/LNQ-TEST01/)).length).toBeGreaterThanOrEqual(1);
  });
});
