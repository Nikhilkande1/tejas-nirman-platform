import React from "react";
import { beforeEach, describe, expect, it, vi } from "vitest";
import { render, screen, waitFor } from "@testing-library/react";
import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import SupplierCatalogInventoryPage from "@/app/supplier/catalog/page";
import PurchaseOrdersPage from "@/app/app/procurement/purchase-orders/page";
import AdminSupplierReviewPage from "@/app/admin/suppliers/page";
import { AuthProvider } from "@/lib/auth-provider";

vi.mock("next/navigation", () => ({
  useRouter: () => ({ push: vi.fn(), replace: vi.fn() }),
  usePathname: () => "/supplier/catalog",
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

describe("Supplier, Admin Review & Buyer Procurement UI portals", () => {
  beforeEach(() => {
    vi.restoreAllMocks();
  });

  it("blocks catalog management UI when backend returns SUPPLIER_NOT_APPROVED", async () => {
    const orgId = "11111111-1111-4111-8111-111111111111";
    vi.stubGlobal(
      "fetch",
      vi.fn(async (input: RequestInfo | URL) => {
        const url = String(input);
        if (url.endsWith("/auth/me")) {
          return new Response(
            JSON.stringify({
              success: true,
              data: {
                id: "u-sup",
                email: "sup@apex.in",
                fullName: "Apex Supplier",
                phone: null,
                preferredUnitSystem: "METRIC_MM",
                preferredLocale: "en-IN",
                activeOrganizationId: orgId,
                activeOrganization: {
                  organizationId: orgId,
                  organizationName: "Apex Cement",
                  organizationSlug: "apex-cement",
                  orgType: "SUPPLIER",
                  roleCode: "ORG_OWNER",
                  roleName: "Organization Owner",
                  permissions: ["org:read", "org:update"]
                },
                organizations: [
                  {
                    organizationId: orgId,
                    organizationName: "Apex Cement",
                    organizationSlug: "apex-cement",
                    orgType: "SUPPLIER",
                    roleCode: "ORG_OWNER",
                    roleName: "Organization Owner",
                    permissions: ["org:read", "org:update"]
                  }
                ],
                platformRoles: []
              },
              meta: null,
              error: null,
              traceId: "t1"
            }),
            { status: 200, headers: { "Content-Type": "application/json" } }
          );
        }
        if (url.includes("/supplier/catalog/products")) {
          return new Response(
            JSON.stringify({
              success: false,
              data: null,
              meta: null,
              error: {
                code: "SUPPLIER_NOT_APPROVED",
                message: "Supplier must be manually approved by platform administration",
                fieldErrors: []
              },
              traceId: "t2"
            }),
            { status: 403, headers: { "Content-Type": "application/json" } }
          );
        }
        return new Response(
          JSON.stringify({ success: true, data: [], meta: null, error: null, traceId: "t3" }),
          { status: 200, headers: { "Content-Type": "application/json" } }
        );
      })
    );

    renderWithProviders(<SupplierCatalogInventoryPage />);

    await waitFor(() => {
      expect(screen.getByText(/Manual Supplier Approval Required/i)).toBeInTheDocument();
    });
  });

  it("renders Buyer Purchase Orders and Admin Supplier Review Queue from real API payloads", async () => {
    const orgId = "22222222-2222-4222-8222-222222222222";
    vi.stubGlobal(
      "fetch",
      vi.fn(async (input: RequestInfo | URL) => {
        const url = String(input);
        if (url.endsWith("/auth/me")) {
          return new Response(
            JSON.stringify({
              success: true,
              data: {
                id: "u-buyer",
                email: "buyer@deccan.in",
                fullName: "Deccan Buyer",
                phone: null,
                preferredUnitSystem: "METRIC_MM",
                preferredLocale: "en-IN",
                activeOrganizationId: orgId,
                activeOrganization: {
                  organizationId: orgId,
                  organizationName: "Deccan Builders",
                  organizationSlug: "deccan",
                  orgType: "BUILDER_DEVELOPER",
                  roleCode: "ORG_OWNER",
                  roleName: "Organization Owner",
                  permissions: ["org:read", "procurement:read", "procurement:manage", "po:approve"]
                },
                organizations: [
                  {
                    organizationId: orgId,
                    organizationName: "Deccan Builders",
                    organizationSlug: "deccan",
                    orgType: "BUILDER_DEVELOPER",
                    roleCode: "ORG_OWNER",
                    roleName: "Organization Owner",
                    permissions: ["org:read", "procurement:read", "procurement:manage", "po:approve"]
                  }
                ],
                platformRoles: ["SUPPLIER_REVIEWER"]
              },
              meta: null,
              error: null,
              traceId: "t1"
            }),
            { status: 200, headers: { "Content-Type": "application/json" } }
          );
        }
        if (url.endsWith(`/orgs/${orgId}/purchase-orders`)) {
          return new Response(
            JSON.stringify({
              success: true,
              data: [
                {
                  id: "po-1",
                  organizationId: orgId,
                  projectId: "prj-1",
                  projectName: "Kokapet Tower",
                  quotationId: "qt-1",
                  supplierProfileId: "sup-1",
                  supplierLegalName: "Apex Cement Pvt Ltd",
                  poNumber: "PO-HYD-9001",
                  revisionNumber: 1,
                  approvalRequestId: null,
                  approvalStatus: null,
                  status: "DRAFT",
                  subtotalAmount: 80000,
                  taxAmount: 14400,
                  shippingAmount: 1600,
                  totalAmount: 96000,
                  issuedAt: null,
                  createdAt: "2026-12-04T12:00:00Z",
                  items: []
                }
              ],
              meta: null,
              error: null,
              traceId: "t2"
            }),
            { status: 200, headers: { "Content-Type": "application/json" } }
          );
        }
        if (url.endsWith("/admin/suppliers")) {
          return new Response(
            JSON.stringify({
              success: true,
              data: [
                {
                  id: "sup-1",
                  organizationId: "org-s1",
                  legalName: "Apex Cement Pvt Ltd",
                  tradeName: "Apex",
                  gstin: "36AAACA9999F1Z5",
                  pan: "AAACA9999F",
                  primaryCityId: "c1",
                  primaryCityName: "Hyderabad",
                  contactEmail: "sales@apex.in",
                  contactPhone: null,
                  description: null,
                  onboardingStatus: "SUBMITTED",
                  approvedAt: null,
                  updatedAt: "2026-12-04T12:00:00Z"
                }
              ],
              meta: null,
              error: null,
              traceId: "t3"
            }),
            { status: 200, headers: { "Content-Type": "application/json" } }
          );
        }
        return new Response(
          JSON.stringify({ success: true, data: [], meta: null, error: null, traceId: "t4" }),
          { status: 200, headers: { "Content-Type": "application/json" } }
        );
      })
    );

    renderWithProviders(<PurchaseOrdersPage />);
    expect(await screen.findByText("PO-HYD-9001")).toBeInTheDocument();
    expect(screen.getByRole("button", { name: "Submit for Approval" })).toBeInTheDocument();

    renderWithProviders(<AdminSupplierReviewPage />);
    expect(await screen.findByText("Apex Cement Pvt Ltd")).toBeInTheDocument();
    expect(screen.getByText("SUBMITTED")).toBeInTheDocument();
  });
});
