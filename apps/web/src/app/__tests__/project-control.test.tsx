import React from "react";
import { beforeEach, describe, expect, it, vi } from "vitest";
import { fireEvent, render, screen, waitFor } from "@testing-library/react";
import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import ProjectControlCenterPage from "@/app/app/project-control/page";
import { AuthProvider } from "@/lib/auth-provider";

vi.mock("next/navigation", () => ({
  useRouter: () => ({ push: vi.fn(), replace: vi.fn() }),
  usePathname: () => "/app/project-control",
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

const ORG_ID = "91000000-0000-4000-8000-000000000001";
const OWNER_ID = "81000000-0000-4000-8000-000000000001";

function buildDashboardPayload() {
  return {
    project: {
      id: "proj-1",
      code: "TN-REBUILD-V1",
      title: "Tejas Nirman Enterprise Rebuild",
      description: "Master implementation governance",
      status: "ACTIVE",
      targetReleaseDate: "2026-12-31",
      ownerUserId: OWNER_ID,
      ownerName: "Vikramaditya Rao"
    },
    overallCompletionPercent: 34,
    totalTasks: 3,
    completedTasks: 1,
    inProgressTasks: 1,
    notStartedTasks: 0,
    blockedTasks: 1,
    inReviewTasks: 0,
    overdueTasks: 1,
    criticalTasks: 2,
    openBlockersCount: 1,
    currentPhaseName: "Phase 0 — Repository & Foundation",
    nextMilestone: {
      id: "ms-1",
      phaseId: "phase-0",
      phaseNumber: 0,
      phaseName: "Repository & Foundation",
      title: "Foundation Lock",
      description: "Core repo + Postgres ready",
      dueDate: "2026-12-15",
      status: "PENDING",
      ownerUserId: OWNER_ID,
      ownerName: "Vikramaditya Rao",
      achievedAt: null
    },
    statusDistribution: {
      COMPLETED: 1,
      IN_PROGRESS: 1,
      BLOCKED: 1,
      IN_REVIEW: 0,
      NOT_STARTED: 0
    },
    phases: [
      {
        id: "phase-0",
        phaseNumber: 0,
        code: "PHASE-0",
        name: "Repository & Foundation",
        description: "Baseline inspection and infra",
        ownerUserId: OWNER_ID,
        ownerName: "Vikramaditya Rao",
        targetDate: "2026-12-10",
        totalTasks: 2,
        completedTasks: 1,
        blockedTasks: 0,
        criticalTasks: 1,
        completionPercent: 50
      },
      {
        id: "phase-1",
        phaseNumber: 1,
        code: "PHASE-1",
        name: "Identity & Enterprise Foundation",
        description: "Auth, RBAC, Tenant isolation",
        ownerUserId: OWNER_ID,
        ownerName: "Vikramaditya Rao",
        targetDate: "2026-12-20",
        totalTasks: 1,
        completedTasks: 0,
        blockedTasks: 1,
        criticalTasks: 1,
        completionPercent: 0
      }
    ],
    modules: [
      {
        id: "mod-infra",
        code: "INFRA",
        name: "Platform & Infra",
        description: "Flyway & DevOps"
      }
    ],
    assignableMembers: [
      {
        id: OWNER_ID,
        fullName: "Vikramaditya Rao",
        email: "vikram@deccanbuilders.in"
      }
    ],
    milestones: [
      {
        id: "ms-1",
        phaseId: "phase-0",
        phaseNumber: 0,
        phaseName: "Repository & Foundation",
        title: "Foundation Lock",
        description: "Core repo + Postgres ready",
        dueDate: "2026-12-15",
        status: "PENDING",
        ownerUserId: OWNER_ID,
        ownerName: "Vikramaditya Rao",
        achievedAt: null
      }
    ],
    blockers: [
      {
        id: "blk-1",
        taskId: "task-2",
        taskCode: "TN-P1-01",
        taskTitle: "Tenant isolation policy hardening",
        title: "Staging TLS certificate renewal pending",
        description: "Awaiting DNS TXT verification",
        severity: "CRITICAL",
        status: "OPEN",
        ownerUserId: OWNER_ID,
        ownerName: "Vikramaditya Rao",
        resolvedAt: null,
        createdAt: "2026-12-05T06:00:00Z"
      }
    ],
    risks: [
      {
        id: "rsk-1",
        phaseId: "phase-1",
        phaseName: "Identity & Enterprise Foundation",
        title: "GSTIN verification API rate limit",
        description: "Third-party verification spike during supplier drive",
        likelihood: "MEDIUM",
        impact: "HIGH",
        mitigationPlan: "Manual reviewer checklist fallback enabled",
        status: "ACTIVE",
        ownerUserId: OWNER_ID,
        ownerName: "Vikramaditya Rao",
        createdAt: "2026-12-05T06:00:00Z"
      }
    ],
    sprints: [
      {
        id: "spr-1",
        name: "Sprint 1 — Core Governance",
        goal: "Deliver V10 schema and Project Control UI",
        startDate: "2026-12-01",
        endDate: "2026-12-14",
        status: "ACTIVE",
        taskIds: ["task-1", "task-2"]
      }
    ],
    testResults: [
      {
        id: "qa-1",
        phaseId: "phase-0",
        phaseName: "Repository & Foundation",
        suiteName: "ProjectControlWorkflowIntegrationTest",
        testCategory: "INTEGRATION",
        totalCases: 12,
        passedCases: 12,
        failedCases: 0,
        pendingCases: 0,
        coveragePercent: 91.5,
        status: "PASSED",
        executedAt: "2026-12-05T07:00:00Z",
        notes: "Green on PostgreSQL 14.15"
      }
    ],
    releaseGates: [
      {
        id: "gate-1",
        gateCode: "GATE-SEC-01",
        title: "Multi-tenant authorization & RBAC audit",
        category: "SECURITY",
        status: "PENDING",
        approvedBy: null,
        approvedByName: null,
        approvedAt: null,
        notes: "Pending final review",
        updatedAt: "2026-12-05T06:00:00Z"
      }
    ],
    recentActivity: [
      {
        id: "act-1",
        taskId: "task-1",
        actorUserId: OWNER_ID,
        actorEmail: "vikram@deccanbuilders.in",
        action: "TASK_UPDATED",
        summary: "Marked TN-P0-01 completed after repo audit",
        createdAt: "2026-12-05T06:30:00Z"
      }
    ]
  };
}

function buildTasksPayload() {
  return [
    {
      id: "task-1",
      phaseId: "phase-0",
      phaseNumber: 0,
      phaseName: "Repository & Foundation",
      moduleId: "mod-infra",
      moduleCode: "INFRA",
      moduleName: "Platform & Infra",
      taskCode: "TN-P0-01",
      title: "Inspect existing housing-platform repository",
      description: "Catalog legacy modules and dependencies",
      priority: "HIGH",
      status: "COMPLETED",
      startDate: "2026-12-01",
      dueDate: "2026-12-03",
      estimatedHours: 4,
      actualHours: 4,
      evidenceRequired: false,
      overdue: false,
      hasIncompleteDependencies: false,
      criteriaTotal: 2,
      criteriaCompleted: 2,
      attachmentCount: 0,
      completionNotes: "Completed",
      overrideReason: null,
      completedAt: "2026-12-03T10:00:00Z",
      createdBy: OWNER_ID,
      updatedBy: OWNER_ID,
      updatedAt: "2026-12-03T10:00:00Z",
      assignees: [{ id: OWNER_ID, fullName: "Vikramaditya Rao", email: "vikram@deccanbuilders.in" }],
      dependsOnTaskIds: [],
      sprintIds: ["spr-1"]
    },
    {
      id: "task-2",
      phaseId: "phase-1",
      phaseNumber: 1,
      phaseName: "Identity & Enterprise Foundation",
      moduleId: "mod-infra",
      moduleCode: "INFRA",
      moduleName: "Platform & Infra",
      taskCode: "TN-P1-01",
      title: "Tenant isolation policy hardening",
      description: "Enforce org boundaries on all endpoints",
      priority: "CRITICAL",
      status: "BLOCKED",
      startDate: "2026-12-02",
      dueDate: "2026-12-04",
      estimatedHours: 8,
      actualHours: 2,
      evidenceRequired: true,
      overdue: true,
      hasIncompleteDependencies: false,
      criteriaTotal: 2,
      criteriaCompleted: 1,
      attachmentCount: 0,
      completionNotes: null,
      overrideReason: null,
      completedAt: null,
      createdBy: OWNER_ID,
      updatedBy: OWNER_ID,
      updatedAt: "2026-12-04T10:00:00Z",
      assignees: [{ id: OWNER_ID, fullName: "Vikramaditya Rao", email: "vikram@deccanbuilders.in" }],
      dependsOnTaskIds: [],
      sprintIds: ["spr-1"]
    },
    {
      id: "task-3",
      phaseId: "phase-0",
      phaseNumber: 0,
      phaseName: "Repository & Foundation",
      moduleId: "mod-infra",
      moduleCode: "INFRA",
      moduleName: "Platform & Infra",
      taskCode: "TN-P0-02",
      title: "Configure Flyway PostgreSQL migrations",
      description: "Validate V1..V10 migrations cleanly",
      priority: "CRITICAL",
      status: "IN_PROGRESS",
      startDate: "2026-12-02",
      dueDate: "2026-12-12",
      estimatedHours: 6,
      actualHours: 3,
      evidenceRequired: false,
      overdue: false,
      hasIncompleteDependencies: false,
      criteriaTotal: 1,
      criteriaCompleted: 1,
      attachmentCount: 0,
      completionNotes: null,
      overrideReason: null,
      completedAt: null,
      createdBy: OWNER_ID,
      updatedBy: OWNER_ID,
      updatedAt: "2026-12-05T08:00:00Z",
      assignees: [],
      dependsOnTaskIds: [],
      sprintIds: []
    }
  ];
}

function mockAuthResponse(permissions: string[], roleCode = "ORG_OWNER") {
  return new Response(
    JSON.stringify({
      success: true,
      data: {
        id: OWNER_ID,
        email: "vikram@deccanbuilders.in",
        fullName: "Vikramaditya Rao",
        phone: "9876543210",
        preferredUnitSystem: "METRIC_MM",
        preferredLocale: "en-IN",
        activeOrganizationId: ORG_ID,
        activeOrganization: {
          organizationId: ORG_ID,
          organizationName: "Deccan Skyline Infra",
          organizationSlug: "deccan-skyline",
          orgType: "BUILDER_DEVELOPER",
          roleCode,
          roleName: roleCode,
          permissions
        },
        organizations: [
          {
            organizationId: ORG_ID,
            organizationName: "Deccan Skyline Infra",
            organizationSlug: "deccan-skyline",
            orgType: "BUILDER_DEVELOPER",
            roleCode,
            roleName: roleCode,
            permissions
          }
        ],
        platformRoles: []
      },
      meta: null,
      error: null,
      traceId: "pc-auth"
    }),
    { status: 200, headers: { "Content-Type": "application/json" } }
  );
}

describe("Tejas Nirman Implementation Checklist & Project Control Center", () => {
  beforeEach(() => {
    vi.restoreAllMocks();
  });

  it("denies access gracefully when user lacks project_control:read permission", async () => {
    vi.stubGlobal(
      "fetch",
      vi.fn(async (input: RequestInfo | URL) => {
        if (String(input).endsWith("/auth/me")) {
          return mockAuthResponse(["org:read"], "VIEWER");
        }
        return new Response("{}", { status: 404 });
      })
    );

    renderWithProviders(<ProjectControlCenterPage />);

    expect(
      await screen.findByText(/Restricted Founder \/ Project Governance Module/i)
    ).toBeInTheDocument();
  });

  it("renders dynamic KPIs, Master Checklist filtering, Kanban updates, Blockers, QA & Release Gates", async () => {
    const fetchSpy = vi.fn(async (input: RequestInfo | URL, init?: RequestInit) => {
      const url = String(input);
      if (url.endsWith("/auth/me")) {
        return mockAuthResponse([
          "org:read",
          "project_control:read",
          "project_control:manage"
        ]);
      }
      if (url.endsWith(`/orgs/${ORG_ID}/project-control/overview`)) {
        return new Response(
          JSON.stringify({
            success: true,
            data: buildDashboardPayload(),
            meta: null,
            error: null,
            traceId: "pc-ov"
          }),
          { status: 200, headers: { "Content-Type": "application/json" } }
        );
      }
      if (url.endsWith(`/orgs/${ORG_ID}/project-control/tasks`) && !init?.method) {
        return new Response(
          JSON.stringify({
            success: true,
            data: buildTasksPayload(),
            meta: null,
            error: null,
            traceId: "pc-tasks"
          }),
          { status: 200, headers: { "Content-Type": "application/json" } }
        );
      }
      if (url.includes("/project-control/tasks/") && init?.method === "PATCH") {
        return new Response(
          JSON.stringify({
            success: true,
            data: { task: buildTasksPayload()[2], checklistItems: [], dependencies: [], comments: [], attachments: [] },
            meta: null,
            error: null,
            traceId: "pc-patch"
          }),
          { status: 200, headers: { "Content-Type": "application/json" } }
        );
      }
      if (url.endsWith(`/orgs/${ORG_ID}/project-control/release-gates/gate-1`) && init?.method === "PATCH") {
        return new Response(
          JSON.stringify({
            success: true,
            data: { id: "gate-1", status: "APPROVED" },
            meta: null,
            error: null,
            traceId: "pc-gate"
          }),
          { status: 200, headers: { "Content-Type": "application/json" } }
        );
      }
      return new Response(JSON.stringify({ success: true, data: {} }), {
        status: 200,
        headers: { "Content-Type": "application/json" }
      });
    });

    vi.stubGlobal("fetch", fetchSpy);

    renderWithProviders(<ProjectControlCenterPage />);

    // Overview KPIs
    expect((await screen.findAllByText(/34%/)).length).toBeGreaterThanOrEqual(1);
    expect(screen.getAllByText(/Staging TLS certificate renewal pending/i).length).toBeGreaterThanOrEqual(1);
    expect(screen.getAllByText(/Foundation Lock/i).length).toBeGreaterThanOrEqual(1);

    // Switch to Master Checklist and verify filtering + completion
    fireEvent.click(screen.getByRole("button", { name: /Master Checklist/i }));
    expect(await screen.findByText(/Configure Flyway PostgreSQL migrations/i)).toBeInTheDocument();

    fireEvent.change(screen.getByPlaceholderText(/e.g. TN-P1 or Flyway/i), {
      target: { value: "Flyway" }
    });
    expect(screen.queryByText(/Tenant isolation policy hardening/i)).not.toBeInTheDocument();
    expect(screen.getByText(/Configure Flyway PostgreSQL migrations/i)).toBeInTheDocument();

    // Switch to Sprint Board and move status
    fireEvent.click(screen.getByRole("button", { name: /Sprint Board/i }));
    const moveSelect = await screen.findByLabelText("Move TN-P0-02 status");
    fireEvent.change(moveSelect, { target: { value: "COMPLETED" } });

    await waitFor(() => {
      expect(fetchSpy).toHaveBeenCalledWith(
        expect.stringContaining("/project-control/tasks/task-3"),
        expect.objectContaining({ method: "PATCH" })
      );
    });

    // Switch to Release Readiness and approve gate
    fireEvent.click(screen.getByRole("button", { name: /Release Readiness/i }));
    expect(await screen.findByText(/Multi-tenant authorization & RBAC audit/i)).toBeInTheDocument();
    fireEvent.click(screen.getByRole("button", { name: /^Approve$/i }));

    await waitFor(() => {
      expect(fetchSpy).toHaveBeenCalledWith(
        expect.stringContaining("/project-control/release-gates/gate-1"),
        expect.objectContaining({ method: "PATCH" })
      );
    });
  });
});
