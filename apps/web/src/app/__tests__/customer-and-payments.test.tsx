import React from "react";
import { beforeEach, describe, expect, it, vi } from "vitest";
import { fireEvent, render, screen, waitFor } from "@testing-library/react";
import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import CustomerPortalPage from "@/app/app/customer/page";
import PaymentsLedgerPage from "@/app/app/payments/page";
import { AuthProvider } from "@/lib/auth-provider";

const replaceMock = vi.fn();

vi.mock("next/navigation", () => ({
  useRouter: () => ({ push: vi.fn(), replace: replaceMock }),
  usePathname: () => "/app/customer",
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

describe("Customer Homeowner Portal & Payments Ledger UI", () => {
  beforeEach(() => {
    vi.restoreAllMocks();
    replaceMock.mockReset();
  });

  it("renders homeowner project budget & requirement tracking without forcing org onboarding", async () => {
    vi.stubGlobal(
      "fetch",
      vi.fn(async (input: RequestInfo | URL) => {
        const url = String(input);
        if (url.endsWith("/auth/me")) {
          return new Response(
            JSON.stringify({
              success: true,
              data: {
                id: "u-cust-1",
                email: "homeowner@gmail.com",
                fullName: "Lakshmi Narayana",
                phone: "9849088990",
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
        if (url.endsWith("/my/enquiries")) {
          return new Response(
            JSON.stringify({
              success: true,
              data: [
                {
                  id: "enq-1",
                  referenceCode: "ENQ-CUST01",
                  fullName: "Lakshmi Narayana",
                  companyName: null,
                  email: "homeowner@gmail.com",
                  phone: "9849088990",
                  cityName: "Hyderabad",
                  enquiryType: "CONSTRUCTION_EXECUTION",
                  plotSizeSqft: "2400 sq ft",
                  budgetRange: "INR 1.25 Cr",
                  requirementsText: "Build G+1 residence in Nallagandla.",
                  preferredContactWindow: null,
                  status: "IN_PROGRESS",
                  followUpNotes: "Accepted by Deccan Skyline Infra",
                  assignedOrganizationId: "org-1",
                  linkedProjectId: "prj-1",
                  createdAt: "2026-12-05T10:00:00Z",
                  updatedAt: "2026-12-05T11:00:00Z"
                }
              ],
              meta: null,
              error: null,
              traceId: null
            }),
            { status: 200 }
          );
        }
        if (url.endsWith("/my/projects")) {
          return new Response(
            JSON.stringify({
              success: true,
              data: [
                {
                  id: "prj-1",
                  organizationId: "org-1",
                  builderOrganizationName: "Deccan Skyline Infra Pvt Ltd",
                  code: "NAL-G1",
                  name: "Lakshmi G+1 Residence",
                  cityId: "city-hyd",
                  cityName: "Hyderabad",
                  siteAddress: "Plot 22, Nallagandla",
                  status: "ACTIVE",
                  totalBudget: 12500000,
                  actualSpend: 48000,
                  committedPoSpend: 48000,
                  purchaseOrderCount: 1,
                  deliveredOrderCount: 1,
                  sourceEnquiryId: "enq-1",
                  createdAt: "2026-12-05T11:00:00Z",
                  updatedAt: "2026-12-05T12:00:00Z"
                }
              ],
              meta: null,
              error: null,
              traceId: null
            }),
            { status: 200 }
          );
        }
        if (url.endsWith("/my/payments")) {
          return new Response(JSON.stringify({ success: true, data: [], meta: null, error: null, traceId: null }), {
            status: 200
          });
        }
        return new Response("{}", { status: 404 });
      })
    );

    renderWithProviders(<CustomerPortalPage />);

    expect(await screen.findByText(/Lakshmi G\+1 Residence/i)).toBeInTheDocument();
    expect(screen.getByText(/Deccan Skyline Infra Pvt Ltd/i)).toBeInTheDocument();
    expect(screen.getByText(/1 \/ 1 POs/i)).toBeInTheDocument();
    expect(screen.getByText(/ENQ-CUST01/i)).toBeInTheDocument();
    expect(replaceMock).not.toHaveBeenCalledWith("/app/onboarding");
  });

  it("displays explicit UNCONFIGURED payment gateway status and avoids fake settlement", async () => {
    const orgId = "org-builder-1";
    vi.stubGlobal(
      "fetch",
      vi.fn(async (input: RequestInfo | URL, init?: RequestInit) => {
        const url = String(input);
        if (url.endsWith("/auth/me")) {
          return new Response(
            JSON.stringify({
              success: true,
              data: {
                id: "u-builder",
                email: "builder@deccanhomes.in",
                fullName: "Vikram Rao",
                phone: "9849011223",
                status: "ACTIVE",
                preferredLocale: "en-IN",
                preferredUnitSystem: "METRIC_MM",
                activeOrganizationId: orgId,
                activeOrganization: {
                  organizationId: orgId,
                  organizationName: "Deccan Skyline Infra",
                  organizationSlug: "deccan-skyline",
                  orgType: "BUILDER_DEVELOPER",
                  roleCode: "ORG_OWNER",
                  roleName: "Organization Owner",
                  permissions: ["org:read", "procurement:read", "procurement:manage"]
                },
                organizations: [
                  {
                    organizationId: orgId,
                    organizationName: "Deccan Skyline Infra",
                    organizationSlug: "deccan-skyline",
                    orgType: "BUILDER_DEVELOPER",
                    roleCode: "ORG_OWNER",
                    roleName: "Organization Owner",
                    permissions: ["org:read", "procurement:read", "procurement:manage"]
                  }
                ],
                platformRoles: []
              },
              meta: null,
              error: null,
              traceId: null
            }),
            { status: 200 }
          );
        }
        if (url.endsWith("/payments/gateway-status")) {
          return new Response(
            JSON.stringify({
              success: true,
              data: {
                gatewayMode: "UNCONFIGURED",
                liveGatewayConfigured: false,
                webhookSigningConfigured: false,
                notice: "No external payment gateway credentials configured. Payment orders are logged as GATEWAY_UNAVAILABLE."
              },
              meta: null,
              error: null,
              traceId: null
            }),
            { status: 200 }
          );
        }
        if (url.endsWith(`/orgs/${orgId}/payments/orders`) && init?.method === "POST") {
          return new Response(
            JSON.stringify({
              success: true,
              data: {
                id: "po-ord-1",
                orderReference: "PAY-UNCFG01",
                organizationId: orgId,
                projectId: null,
                projectCode: null,
                invoiceId: null,
                invoiceNumber: null,
                customerUserId: null,
                gatewayMode: "UNCONFIGURED",
                gatewayOrderId: null,
                currency: "INR",
                amountInr: 50000,
                status: "GATEWAY_UNAVAILABLE",
                idempotencyKey: "pay_123",
                purpose: "Test milestone",
                failureReason: "External payment gateway is not configured on this server.",
                createdAt: "2026-12-05T12:00:00Z",
                updatedAt: "2026-12-05T12:00:00Z",
                transactions: []
              },
              meta: null,
              error: null,
              traceId: null
            }),
            { status: 201 }
          );
        }
        if (url.endsWith(`/orgs/${orgId}/payments`) || url.endsWith(`/orgs/${orgId}/invoices`) || url.endsWith(`/orgs/${orgId}/projects`)) {
          return new Response(JSON.stringify({ success: true, data: [], meta: null, error: null, traceId: null }), {
            status: 200
          });
        }
        return new Response("{}", { status: 404 });
      })
    );

    renderWithProviders(<PaymentsLedgerPage />);

    expect(await screen.findByText(/Gateway Mode \(UNCONFIGURED\)/i)).toBeInTheDocument();

    fireEvent.change(screen.getByLabelText(/Amount \(INR\)/i), { target: { value: "50000" } });
    fireEvent.click(screen.getByRole("button", { name: /Initialize Payment Order/i }));

    await waitFor(() => {
      expect(screen.getByText(/status GATEWAY_UNAVAILABLE/i)).toBeInTheDocument();
    });
  });
});
