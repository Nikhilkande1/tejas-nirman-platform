import React from "react";
import { describe, expect, it, vi, beforeEach } from "vitest";
import { render, screen, waitFor } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import LoginPage from "@/app/login/page";
import RegisterPage from "@/app/register/page";
import EnterpriseDashboardPage from "@/app/app/dashboard/page";
import { AuthProvider } from "@/lib/auth-provider";

const pushMock = vi.fn();
const replaceMock = vi.fn();

vi.mock("next/navigation", () => ({
  useRouter: () => ({ push: pushMock, replace: replaceMock }),
  usePathname: () => "/app/dashboard",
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

describe("Tejas Nirman web auth & enterprise screens", () => {
  beforeEach(() => {
    vi.restoreAllMocks();
    pushMock.mockReset();
    replaceMock.mockReset();
  });

  it("validates login form and surfaces server error without mock login fallback", async () => {
    const fetchMock = vi.fn(async (input: RequestInfo | URL) => {
      const url = String(input);
      if (url.endsWith("/auth/me")) {
        return new Response(
          JSON.stringify({
            success: false,
            data: null,
            meta: null,
            error: { code: "AUTHENTICATION_REQUIRED", message: "Unauthenticated", fieldErrors: [] },
            traceId: "t1"
          }),
          { status: 401, headers: { "Content-Type": "application/json" } }
        );
      }
      if (url.endsWith("/auth/login")) {
        return new Response(
          JSON.stringify({
            success: false,
            data: null,
            meta: null,
            error: { code: "INVALID_CREDENTIALS", message: "Invalid email or password", fieldErrors: [] },
            traceId: "t2"
          }),
          { status: 401, headers: { "Content-Type": "application/json" } }
        );
      }
      return new Response("{}", { status: 404 });
    });
    vi.stubGlobal("fetch", fetchMock);

    const user = userEvent.setup();
    renderWithProviders(<LoginPage />);

    const signInButtons = screen.getAllByRole("button", { name: "Sign In" });
    const submitBtn = signInButtons[signInButtons.length - 1]!;
    await user.click(submitBtn);
    expect(await screen.findByText("Enter a valid email address")).toBeInTheDocument();

    await user.type(screen.getByLabelText(/Work Email/i), "buyer@deccan.in");
    await user.type(screen.getByLabelText(/Password/i), "WrongPassword1");
    await user.click(submitBtn);

    expect(await screen.findByRole("alert")).toHaveTextContent("Invalid email or password");
    expect(pushMock).not.toHaveBeenCalled();
  });

  it("enforces strong password validation in registration form", async () => {
    vi.stubGlobal(
      "fetch",
      vi.fn(async () =>
        new Response(
          JSON.stringify({
            success: false,
            data: null,
            meta: null,
            error: { code: "AUTHENTICATION_REQUIRED", message: "Unauthenticated", fieldErrors: [] },
            traceId: "t1"
          }),
          { status: 401, headers: { "Content-Type": "application/json" } }
        )
      )
    );

    const user = userEvent.setup();
    renderWithProviders(<RegisterPage />);

    await user.type(screen.getByLabelText(/Full Name/i), "Aarav Reddy");
    await user.type(screen.getByLabelText(/Work Email/i), "aarav@deccan.in");
    await user.type(screen.getByLabelText(/Password/i), "weak");
    await user.click(screen.getByRole("button", { name: /Create Account/i }));

    expect(await screen.findByText(/Password must be at least 10 characters/i)).toBeInTheDocument();
  });

  it("renders enterprise dashboard metrics and audit activity from real API payload", async () => {
    const orgId = "aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaaa";
    const fetchMock = vi.fn(async (input: RequestInfo | URL) => {
      const url = String(input);
      if (url.endsWith("/auth/me")) {
        return new Response(
          JSON.stringify({
            success: true,
            data: {
              id: "u1",
              email: "owner@deccan.in",
              fullName: "Ananya Reddy",
              phone: "9876543210",
              preferredUnitSystem: "METRIC_MM",
              preferredLocale: "en-IN",
              activeOrganizationId: orgId,
              activeOrganization: {
                organizationId: orgId,
                organizationName: "Deccan Infra Pvt Ltd",
                organizationSlug: "deccan-infra",
                orgType: "BUILDER_DEVELOPER",
                roleCode: "ORG_OWNER",
                roleName: "Organization Owner",
                permissions: ["org:read", "member:invite", "team:manage", "audit:read"]
              },
              organizations: [
                {
                  organizationId: orgId,
                  organizationName: "Deccan Infra Pvt Ltd",
                  organizationSlug: "deccan-infra",
                  orgType: "BUILDER_DEVELOPER",
                  roleCode: "ORG_OWNER",
                  roleName: "Organization Owner",
                  permissions: ["org:read", "member:invite", "team:manage", "audit:read"]
                }
              ]
            },
            meta: null,
            error: null,
            traceId: "t1"
          }),
          { status: 200, headers: { "Content-Type": "application/json" } }
        );
      }
      if (url.endsWith(`/orgs/${orgId}/dashboard`)) {
        return new Response(
          JSON.stringify({
            success: true,
            data: {
              organizationId: orgId,
              organizationName: "Deccan Infra Pvt Ltd",
              memberCount: 4,
              pendingInvitationCount: 1,
              teamCount: 2,
              branchCount: 2,
              recentAuditEvents: [
                {
                  id: "ev1",
                  organizationId: orgId,
                  actorUserId: "u1",
                  actorEmail: "owner@deccan.in",
                  action: "ORGANIZATION_CREATED",
                  resourceType: "ORGANIZATION",
                  resourceId: orgId,
                  ipAddress: "127.0.0.1",
                  traceId: "tn-123",
                  createdAt: "2026-12-04T12:00:00Z",
                  metadataJson: null
                }
              ]
            },
            meta: null,
            error: null,
            traceId: "t2"
          }),
          { status: 200, headers: { "Content-Type": "application/json" } }
        );
      }
      return new Response("{}", { status: 404 });
    });
    vi.stubGlobal("fetch", fetchMock);

    renderWithProviders(<EnterpriseDashboardPage />);

    await waitFor(() => {
      expect(screen.getByRole("heading", { name: "Deccan Infra Pvt Ltd" })).toBeInTheDocument();
    });
    expect(await screen.findByText("ORGANIZATION_CREATED")).toBeInTheDocument();
    expect(screen.getByText("4")).toBeInTheDocument();
  });
});
