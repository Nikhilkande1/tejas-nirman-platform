import React from "react";
import { beforeEach, describe, expect, it, vi } from "vitest";
import { fireEvent, render, screen, waitFor } from "@testing-library/react";
import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import ConstructionExecutionPage from "@/app/app/construction/page";
import { AuthProvider } from "@/lib/auth-provider";

const pushMock = vi.fn();
const replaceMock = vi.fn();

vi.mock("next/navigation", () => ({
  useRouter: () => ({ push: pushMock, replace: replaceMock }),
  usePathname: () => "/app/construction",
  useSearchParams: () => new URLSearchParams()
}));

const ORG_ID = "91000000-0000-4000-8000-000000000001";
const PRJ_ID = "97000000-0000-4000-8000-000000000001";

function renderPage() {
  const client = new QueryClient({ defaultOptions: { queries: { retry: false } } });
  return render(
    <QueryClientProvider client={client}>
      <AuthProvider>
        <ConstructionExecutionPage />
      </AuthProvider>
    </QueryClientProvider>
  );
}

describe("Phase 4 Site Execution, Engineering Drawings & Contractor RA Billing UI", () => {
  beforeEach(() => {
    vi.restoreAllMocks();
    pushMock.mockReset();
    replaceMock.mockReset();
  });

  it("renders cost-variance summary, WBS tasks, engineering drawings, and RA bill QS certification", async () => {
    const fetchMock = vi.fn(async (input: RequestInfo | URL, init?: RequestInit) => {
      const url = String(input);
      const method = init?.method ?? "GET";
      if (url.endsWith("/auth/me")) {
        const orgMembership = {
          organizationId: ORG_ID,
          organizationName: "Deccan Skyline Infra Pvt Ltd",
          organizationSlug: "deccan-skyline",
          orgType: "BUILDER_DEVELOPER",
          roleCode: "OWNER",
          roleName: "Organization Owner",
          permissions: ["org:read", "project:read", "project:manage", "project_control:read"]
        };
        return new Response(
          JSON.stringify({
            success: true,
            data: {
              userId: "90000000-0000-4000-8000-000000000001",
              email: "builder@deccanhomes.in",
              fullName: "Vikram Aditya Rao",
              status: "ACTIVE",
              activeOrganizationId: ORG_ID,
              activeOrganization: orgMembership,
              organizations: [orgMembership],
              platformRoles: []
            },
            meta: null,
            error: null,
            traceId: "exec-auth"
          }),
          { status: 200, headers: { "Content-Type": "application/json" } }
        );
      }
      if (url.endsWith(`/orgs/${ORG_ID}/projects`)) {
        return new Response(
          JSON.stringify({
            success: true,
            data: [
              {
                id: PRJ_ID,
                organizationId: ORG_ID,
                code: "HYD-JUB-101",
                name: "Jubilee Ridge G+1 Villa",
                cityId: "11111111-1111-4111-8111-111111111001",
                cityName: "Hyderabad",
                siteAddress: "Jubilee Hills",
                status: "ACTIVE",
                totalBudget: 24000000,
                actualSpend: 1850000
              }
            ]
          }),
          { status: 200 }
        );
      }
      if (url.endsWith("/execution/overview")) {
        return new Response(
          JSON.stringify({
            success: true,
            data: {
              summary: {
                projectId: PRJ_ID,
                projectCode: "HYD-JUB-101",
                projectName: "Jubilee Ridge G+1 Villa",
                totalBudget: 24000000,
                estimatedBoqValue: 11200000,
                committedPoValue: 3200000,
                approvedRaBillsNet: 507547.5,
                totalWagesIncurred: 7600,
                actualSpend: 1850000,
                budgetVariance: 22150000,
                overallWbsProgressPercent: 83,
                openQualitySnagsCount: 0,
                openSafetyCount: 0,
                approvedDrawingsCount: 1
              },
              landRecords: [
                {
                  id: "land-1",
                  projectId: PRJ_ID,
                  surveyNumber: "Sy. No. 403/P",
                  plotAreaSqYards: 480,
                  facing: "EAST",
                  zoningType: "R1",
                  fsiAllowed: 2.25,
                  setbackFrontM: 3.5,
                  setbackSidesM: 2.0,
                  roadWidthFt: 40,
                  borewellDepthFt: 420,
                  waterSourceStatus: "Borewell Active",
                  powerConnectionStatus: "3-Phase",
                  drainageStatus: "GHMC Sewer",
                  floodZoneStatus: "LOW_RISK",
                  soilType: "Granitic Rock",
                  bearingCapacityKpa: 265,
                  vastuComplianceNotes: "NE Borewell verified",
                  legalTitleStatus: "VERIFIED",
                  permitAuthority: "GHMC / HMDA",
                  permitNumber: "GHMC-BP-HYD-2026",
                  permitStatus: "APPROVED",
                  createdAt: "2026-12-06T00:00:00Z",
                  updatedAt: "2026-12-06T00:00:00Z"
                }
              ],
              drawings: [],
              wbsTasks: [
                {
                  id: "wbs-1",
                  projectId: PRJ_ID,
                  wbsCode: "WBS-01",
                  stageName: "Substructure",
                  title: "Footing Excavation & PCC",
                  discipline: "CIVIL",
                  status: "COMPLETED",
                  plannedStartDate: "2026-11-01",
                  plannedEndDate: "2026-11-20",
                  actualStartDate: "2026-11-01",
                  actualEndDate: "2026-11-19",
                  progressPercent: 100,
                  assignedContractorName: "Sri Sai Civil",
                  delayReason: null,
                  sortOrder: 1
                }
              ],
              dailyLogs: [],
              raBills: [
                {
                  id: "ra-draft-1",
                  projectId: PRJ_ID,
                  billNumber: "RA-HYD101-02",
                  mbBookRef: "MB-02",
                  contractorName: "Sri Sai Civil",
                  workPackage: "Plinth Beam RCC",
                  periodFrom: "2026-11-21",
                  periodTo: "2026-12-05",
                  measuredQty: 1400,
                  uom: "SQFT",
                  unitRate: 300,
                  grossAmount: 420000,
                  retentionPct: 5,
                  retentionAmount: 21000,
                  tdsPct: 2,
                  tdsAmount: 8400,
                  netPayableAmount: 390600,
                  status: "DRAFT",
                  certifiedByName: null,
                  remarks: null,
                  createdAt: "2026-12-06T00:00:00Z"
                }
              ],
              workforceLogs: [],
              safetyRecords: [],
              qualityInspections: [],
              contracts: []
            }
          }),
          { status: 200 }
        );
      }
      if (method === "POST" && url.includes("/ra-bills/ra-draft-1/status")) {
        return new Response(
          JSON.stringify({ success: true, data: { id: "ra-draft-1", status: "CERTIFIED_BY_QS" } }),
          { status: 200 }
        );
      }
      return new Response(JSON.stringify({ success: true, data: {} }), { status: 200 });
    });

    vi.stubGlobal("fetch", fetchMock);
    renderPage();

    expect(await screen.findByText(/Footing Excavation & PCC/i)).toBeInTheDocument();
    expect(screen.getByText("83%")).toBeInTheDocument();

    fireEvent.click(screen.getByRole("tab", { name: /Contractor MB & RA Bills/i }));
    expect(await screen.findByText(/RA-HYD101-02/i)).toBeInTheDocument();

    fireEvent.click(screen.getByRole("button", { name: /Certify Measurement \(QS\)/i }));
    await waitFor(() => {
      expect(fetchMock).toHaveBeenCalledWith(
        expect.stringContaining("/execution/ra-bills/ra-draft-1/status"),
        expect.objectContaining({ method: "POST" })
      );
    });
  });
});
