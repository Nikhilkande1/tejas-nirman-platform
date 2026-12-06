"use client";

import React, { useMemo, useState } from "react";
import { useQuery, useQueryClient } from "@tanstack/react-query";
import {
  Activity,
  AlertOctagon,
  CalendarClock,
  CheckSquare,
  FlaskConical,
  GanttChartSquare,
  Kanban,
  Layers,
  LayoutDashboard,
  Rocket,
  Settings,
  ShieldAlert,
  Users
} from "lucide-react";
import type {
  ImplTaskSummary,
  ProjectControlDashboardView
} from "@tejas-nirman/contracts";
import { Alert, Badge, Button, Card } from "@tejas-nirman/ui";
import { EnterpriseShell } from "@/components/AppShell";
import { useAuth } from "@/lib/auth-provider";
import {
  OverviewView,
  PhasesDashboardView
} from "@/components/project-control/OverviewAndPhasesView";
import {
  AssignmentsView,
  ChecklistFilterState,
  KanbanBoardView,
  MasterChecklistView
} from "@/components/project-control/ChecklistAndKanbanView";
import {
  ActivityHistoryView,
  BlockersRisksView,
  ProjectSettingsView,
  QaTestingView,
  ReleaseReadinessView,
  TimelineMilestonesView
} from "@/components/project-control/GovernanceViews";
import { TaskDetailDrawer } from "@/components/project-control/TaskDetailDrawer";
import { ApiClientError, apiRequest } from "@/lib/api-client";

type SubTabId =
  | "overview"
  | "checklist"
  | "phases"
  | "kanban"
  | "assignments"
  | "blockers"
  | "milestones"
  | "qa"
  | "release"
  | "activity"
  | "settings";

const SUB_TABS: Array<{ id: SubTabId; label: string; icon: React.ComponentType<{ className?: string }> }> = [
  { id: "overview", label: "Overview", icon: LayoutDashboard },
  { id: "checklist", label: "Master Checklist", icon: CheckSquare },
  { id: "phases", label: "Development Phases", icon: Layers },
  { id: "kanban", label: "Sprint Board", icon: Kanban },
  { id: "assignments", label: "Task Assignments", icon: Users },
  { id: "blockers", label: "Blockers & Risks", icon: AlertOctagon },
  { id: "milestones", label: "Milestones", icon: CalendarClock },
  { id: "qa", label: "Testing & QA", icon: FlaskConical },
  { id: "release", label: "Release Readiness", icon: Rocket },
  { id: "activity", label: "Activity History", icon: Activity },
  { id: "settings", label: "Project Settings", icon: Settings }
];

const INITIAL_FILTERS: ChecklistFilterState = {
  search: "",
  phaseId: "",
  moduleId: "",
  priority: "",
  status: "",
  assigneeId: "",
  dueDateFilter: ""
};

export default function ProjectControlCenterPage() {
  const { user, isLoading: authLoading, hasPermission } = useAuth();
  const queryClient = useQueryClient();

  const [activeTab, setActiveTab] = useState<SubTabId>("overview");
  const [filters, setFilters] = useState<ChecklistFilterState>(INITIAL_FILTERS);
  const [selectedTaskId, setSelectedTaskId] = useState<string | null>(null);

  const orgId = user?.activeOrganizationId ?? "";
  const isPlatformAdmin = user?.platformRoles?.includes("PLATFORM_ADMIN") ?? false;
  const canRead = isPlatformAdmin || hasPermission("project_control:read");
  const canManage = isPlatformAdmin || hasPermission("project_control:manage");
  const roleCode = user?.activeOrganization?.roleCode ?? "";
  const canOverride =
    isPlatformAdmin || roleCode === "ORG_OWNER" || roleCode === "PROJECT_DIRECTOR";

  const dashboardQuery = useQuery<ProjectControlDashboardView>({
    queryKey: ["project-control", "overview", orgId],
    enabled: Boolean(orgId && canRead),
    queryFn: async () =>
      (
        await apiRequest<ProjectControlDashboardView>(
          `/orgs/${orgId}/project-control/overview`
        )
      ).data
  });

  const tasksQuery = useQuery<ImplTaskSummary[]>({
    queryKey: ["project-control", "tasks", orgId],
    enabled: Boolean(orgId && canRead),
    queryFn: async () =>
      (
        await apiRequest<ImplTaskSummary[]>(
          `/orgs/${orgId}/project-control/tasks`
        )
      ).data
  });

  async function refreshAll() {
    await Promise.all([
      queryClient.invalidateQueries({ queryKey: ["project-control", "overview", orgId] }),
      queryClient.invalidateQueries({ queryKey: ["project-control", "tasks", orgId] })
    ]);
  }

  const allTasks = useMemo(() => tasksQuery.data ?? [], [tasksQuery.data]);

  const filteredTasks = useMemo(() => {
    const q = filters.search.trim().toLowerCase();
    const today = new Date();
    const in14Days = new Date(today.getTime() + 14 * 86400 * 1000).toISOString().slice(0, 10);

    return allTasks.filter((t) => {
      if (q) {
        const hay = `${t.taskCode} ${t.title} ${t.description} ${t.moduleName}`.toLowerCase();
        if (!hay.includes(q)) return false;
      }
      if (filters.phaseId && t.phaseId !== filters.phaseId) return false;
      if (filters.moduleId && t.moduleId !== filters.moduleId) return false;
      if (filters.priority && t.priority !== filters.priority) return false;
      if (filters.status && t.status !== filters.status) return false;
      if (filters.assigneeId === "UNASSIGNED" && t.assignees.length > 0) return false;
      if (
        filters.assigneeId &&
        filters.assigneeId !== "UNASSIGNED" &&
        !t.assignees.some((a) => a.id === filters.assigneeId)
      ) {
        return false;
      }
      if (filters.dueDateFilter === "OVERDUE" && !t.overdue) return false;
      if (
        filters.dueDateFilter === "DUE_SOON" &&
        (!t.dueDate || t.dueDate > in14Days || t.status === "COMPLETED")
      ) {
        return false;
      }
      return true;
    });
  }, [allTasks, filters]);

  function handleFilterByPhase(phaseId: string) {
    setFilters({ ...INITIAL_FILTERS, phaseId });
    setActiveTab("checklist");
  }

  function handleJumpToTab(tab: string) {
    if (SUB_TABS.some((s) => s.id === tab)) {
      setActiveTab(tab as SubTabId);
    }
  }

  const dashboard = dashboardQuery.data;

  return (
    <EnterpriseShell>
      <div className="mb-6">
        <h1 className="font-display text-2xl font-bold text-[#172033]">
          Project Control Center
        </h1>
        <p className="text-sm text-slate-600 mt-1">
          Master implementation governance, {allTasks.length || 309}-control rebuild checklist, dependencies, QA verification, and release sign-off
        </p>
      </div>
      {authLoading ? (
        <Card className="p-8 text-sm text-slate-500">
          Loading organization workspace & governance permissions...
        </Card>
      ) : !orgId ? (
        <Alert tone="error">
          Select or create an organization first to access the Project Control Center.
        </Alert>
      ) : !canRead ? (
        <Card tone="rose" className="p-8 space-y-3 max-w-2xl">
          <div className="flex items-center gap-2 text-rose-800 font-display font-semibold text-lg">
            <ShieldAlert className="h-5 w-5" />
            Restricted Founder / Project Governance Module
          </div>
          <p className="text-sm text-slate-700">
            Access to Project Control Center requires Platform Admin privileges or the{" "}
            <code className="rounded bg-white/80 px-1.5 py-0.5 text-xs">
              project_control:read
            </code>{" "}
            organization permission (Organization Owner / Project Director).
          </p>
        </Card>
      ) : dashboardQuery.isLoading || tasksQuery.isLoading ? (
        <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
          {[1, 2, 3, 4].map((n) => (
            <Card key={n} className="p-6 h-28 animate-pulse bg-slate-100/70">
              <span className="sr-only">Loading KPI card</span>
            </Card>
          ))}
        </div>
      ) : dashboardQuery.isError || tasksQuery.isError || !dashboard ? (
        <Alert tone="error">
          {dashboardQuery.error instanceof ApiClientError
            ? dashboardQuery.error.message
            : "Unable to load Project Control Center data from PostgreSQL."}
        </Alert>
      ) : (
        <div className="space-y-6">
          {/* Top Header Strip */}
          <Card tone="sky" className="p-5 flex flex-wrap items-center justify-between gap-4">
            <div className="flex items-start gap-3">
              <div className="rounded-2xl bg-white/90 p-2.5 text-[#6685F0] shadow-xs">
                <GanttChartSquare className="h-6 w-6" />
              </div>
              <div>
                <div className="flex flex-wrap items-center gap-2">
                  <span className="font-mono text-xs font-semibold text-[#3556B8]">
                    {dashboard.project.code}
                  </span>
                  <h2 className="font-display text-lg font-bold text-[#172033]">
                    {dashboard.project.title}
                  </h2>
                  <Badge className="bg-white text-[#3556B8]">
                    {dashboard.project.status}
                  </Badge>
                </div>
                <p className="text-xs text-slate-600 mt-1">
                  Owner: {dashboard.project.ownerName} · Active Phase:{" "}
                  <span className="font-semibold text-[#172033]">
                    {dashboard.currentPhaseName}
                  </span>{" "}
                  · Target Release: {dashboard.project.targetReleaseDate ?? "TBD"}
                </p>
              </div>
            </div>

            <div className="flex items-center gap-3">
              <div className="text-right">
                <div className="text-xs text-slate-500">Dynamic Completion</div>
                <div className="font-display text-2xl font-bold text-[#172033]">
                  {dashboard.overallCompletionPercent}%{" "}
                  <span className="text-xs font-normal text-slate-500">
                    ({dashboard.completedTasks}/{dashboard.totalTasks})
                  </span>
                </div>
              </div>
              <Button variant="secondary" size="sm" onClick={() => refreshAll()}>
                Sync Data
              </Button>
            </div>
          </Card>

          {/* 11-Tab Sub-Navigation */}
          <nav
            aria-label="Project Control sections"
            className="flex flex-wrap gap-1.5 rounded-2xl border border-slate-200 bg-white p-1.5 shadow-xs"
          >
            {SUB_TABS.map((tab) => {
              const Icon = tab.icon;
              const active = activeTab === tab.id;
              return (
                <button
                  key={tab.id}
                  type="button"
                  onClick={() => setActiveTab(tab.id)}
                  className={`inline-flex items-center gap-1.5 rounded-xl px-3 py-2 text-xs font-medium transition ${
                    active
                      ? "bg-[#F0F5FF] text-[#3556B8] shadow-xs"
                      : "text-slate-600 hover:bg-slate-50 hover:text-[#172033]"
                  }`}
                >
                  <Icon className="h-3.5 w-3.5" />
                  {tab.label}
                </button>
              );
            })}
          </nav>

          {/* Active Sub-View */}
          {activeTab === "overview" && (
            <OverviewView
              dashboard={dashboard}
              tasks={allTasks}
              onSelectTask={setSelectedTaskId}
              onJumpToTab={handleJumpToTab}
            />
          )}

          {activeTab === "checklist" && (
            <MasterChecklistView
              orgId={orgId}
              dashboard={dashboard}
              tasks={filteredTasks}
              canManage={canManage}
              canOverride={canOverride}
              filters={filters}
              onFilterChange={setFilters}
              onResetFilters={() => setFilters(INITIAL_FILTERS)}
              onSelectTask={setSelectedTaskId}
              onRefresh={refreshAll}
            />
          )}

          {activeTab === "phases" && (
            <PhasesDashboardView
              dashboard={dashboard}
              onFilterByPhase={handleFilterByPhase}
            />
          )}

          {activeTab === "kanban" && (
            <KanbanBoardView
              orgId={orgId}
              dashboard={dashboard}
              tasks={allTasks}
              canManage={canManage}
              onSelectTask={setSelectedTaskId}
              onRefresh={refreshAll}
            />
          )}

          {activeTab === "assignments" && (
            <AssignmentsView
              orgId={orgId}
              dashboard={dashboard}
              tasks={allTasks}
              canManage={canManage}
              onSelectTask={setSelectedTaskId}
              onRefresh={refreshAll}
            />
          )}

          {activeTab === "blockers" && (
            <BlockersRisksView
              orgId={orgId}
              dashboard={dashboard}
              tasks={allTasks}
              canManage={canManage}
              onSelectTask={setSelectedTaskId}
              onRefresh={refreshAll}
            />
          )}

          {activeTab === "milestones" && (
            <TimelineMilestonesView
              orgId={orgId}
              dashboard={dashboard}
              tasks={allTasks}
              canManage={canManage}
              onSelectTask={setSelectedTaskId}
              onRefresh={refreshAll}
            />
          )}

          {activeTab === "qa" && (
            <QaTestingView
              orgId={orgId}
              dashboard={dashboard}
              canManage={canManage}
              onRefresh={refreshAll}
            />
          )}

          {activeTab === "release" && (
            <ReleaseReadinessView
              orgId={orgId}
              dashboard={dashboard}
              canManage={canManage}
              onRefresh={refreshAll}
            />
          )}

          {activeTab === "activity" && (
            <ActivityHistoryView
              dashboard={dashboard}
              onSelectTask={setSelectedTaskId}
            />
          )}

          {activeTab === "settings" && (
            <ProjectSettingsView
              orgId={orgId}
              dashboard={dashboard}
              canManage={canManage}
              onRefresh={refreshAll}
            />
          )}
        </div>
      )}

      {orgId && selectedTaskId && (
        <TaskDetailDrawer
          orgId={orgId}
          taskId={selectedTaskId}
          canManage={canManage}
          canOverride={canOverride}
          allTasks={allTasks}
          members={dashboard?.assignableMembers ?? []}
          onClose={() => setSelectedTaskId(null)}
          onChanged={refreshAll}
        />
      )}
    </EnterpriseShell>
  );
}
