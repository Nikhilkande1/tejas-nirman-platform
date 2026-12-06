"use client";

import React, { Suspense, useEffect, useState } from "react";
import { useSearchParams } from "next/navigation";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import type { ProjectExecutionOverview, ProjectView } from "@tejas-nirman/contracts";
import { Alert, Badge, Card, Label, Select, Skeleton } from "@tejas-nirman/ui";
import { EnterpriseShell } from "@/components/AppShell";
import {
  DailyLogsPanel,
  type ExecutionTabId,
  LandAndDrawingsPanel,
  QualityAndContractsPanel,
  RaBillingPanel,
  WbsSchedulePanel,
  WorkforceSafetyPanel
} from "@/components/construction/ExecutionTabPanels";
import { ApiClientError, apiRequest } from "@/lib/api-client";
import { useAuth } from "@/lib/auth-provider";

const TABS: { id: ExecutionTabId; label: string }[] = [
  { id: "wbs", label: "WBS & Schedule" },
  { id: "daily-logs", label: "Daily Logs & Consumption" },
  { id: "land-drawings", label: "Land & Engineering Drawings" },
  { id: "ra-bills", label: "Contractor MB & RA Bills" },
  { id: "workforce", label: "Workforce & Safety" },
  { id: "quality", label: "Quality Snags & Handover" },
  { id: "contracts", label: "Legal & Rate Contracts" }
];

function ConstructionExecutionContent() {
  const { user, hasPermission } = useAuth();
  const orgId = user?.activeOrganizationId;
  const searchParams = useSearchParams();
  const queryClient = useQueryClient();
  const canManage = hasPermission("project:manage");

  const [projectId, setProjectId] = useState(searchParams.get("projectId") ?? "");
  const [activeTab, setActiveTab] = useState<ExecutionTabId>("wbs");
  const [actionError, setActionError] = useState<string | null>(null);
  const [actionSuccess, setActionSuccess] = useState<string | null>(null);

  const projectsQuery = useQuery({
    queryKey: ["org", orgId, "projects"],
    enabled: Boolean(orgId),
    queryFn: async () => (await apiRequest<ProjectView[]>(`/orgs/${orgId}/projects`)).data
  });

  useEffect(() => {
    if (projectsQuery.data?.length && !projectId) {
      setProjectId(projectsQuery.data[0]?.id ?? "");
    }
  }, [projectsQuery.data, projectId]);

  const overviewQuery = useQuery({
    queryKey: ["org", orgId, "projects", projectId, "execution"],
    enabled: Boolean(orgId && projectId),
    queryFn: async () =>
      (await apiRequest<ProjectExecutionOverview>(`/orgs/${orgId}/projects/${projectId}/execution/overview`)).data
  });

  const actionMutation = useMutation({
    mutationFn: async ({ path, body }: { path: string; body: unknown }) =>
      (await apiRequest(`/orgs/${orgId}/projects/${projectId}/execution${path}`, {
        method: "POST",
        body: JSON.stringify(body)
      })).data,
    onSuccess: async () => {
      setActionError(null);
      setActionSuccess("Site execution record updated.");
      await queryClient.invalidateQueries({ queryKey: ["org", orgId, "projects", projectId, "execution"] });
    },
    onError: (e) => {
      setActionSuccess(null);
      setActionError(e instanceof ApiClientError ? e.message : "Failed to update site execution record.");
    }
  });

  async function handlePost(path: string, body: unknown) {
    await actionMutation.mutateAsync({ path, body });
  }

  const overview = overviewQuery.data;

  return (
    <EnterpriseShell>
      <div className="space-y-6">
        <div className="flex flex-wrap items-end justify-between gap-4">
          <div>
            <Badge tone="peach">Phase 4 Construction Operations</Badge>
            <h1 className="font-display text-3xl font-bold text-[#172033] mt-1">
              Site Execution, Engineering &amp; Contractor RA Billing
            </h1>
            <p className="text-sm text-[#64748B]">
              Manage land due diligence, GFC drawings, WBS progress, daily consumption, MB/RA bills, workforce wages, quality snags, and legal contracts.
            </p>
          </div>
          <div className="w-full sm:w-80">
            <Label htmlFor="exec-project-select">Active Construction Project</Label>
            <Select id="exec-project-select" value={projectId} onChange={(e) => setProjectId(e.target.value)}>
              {projectsQuery.data?.map((p) => (
                <option key={p.id} value={p.id}>
                  {p.code} — {p.name}
                </option>
              ))}
            </Select>
          </div>
        </div>

        {actionError && <Alert tone="error">{actionError}</Alert>}
        {actionSuccess && <Alert tone="success">{actionSuccess}</Alert>}

        {overviewQuery.isLoading || !overview ? (
          <Skeleton className="h-64 w-full" />
        ) : (
          <>
            <div className="grid gap-3 sm:grid-cols-2 lg:grid-cols-6">
              <Card className="p-4">
                <p className="text-[11px] uppercase tracking-wider text-[#64748B]">Budget vs Spend</p>
                <p className="font-display text-lg font-bold text-[#172033]">
                  ₹{(overview.summary.totalBudget / 100000).toFixed(1)}L
                </p>
                <p className="text-xs text-[#64748B]">Spent ₹{overview.summary.actualSpend.toLocaleString()}</p>
              </Card>
              <Card className="p-4">
                <p className="text-[11px] uppercase tracking-wider text-[#64748B]">Estimated BOQ / POs</p>
                <p className="font-display text-lg font-bold text-[#172033]">
                  ₹{overview.summary.estimatedBoqValue.toLocaleString()}
                </p>
                <p className="text-xs text-[#64748B]">Committed POs ₹{overview.summary.committedPoValue.toLocaleString()}</p>
              </Card>
              <Card className="p-4">
                <p className="text-[11px] uppercase tracking-wider text-[#64748B]">Certified RA Bills</p>
                <p className="font-display text-lg font-bold text-[#172033]">
                  ₹{overview.summary.approvedRaBillsNet.toLocaleString()}
                </p>
                <p className="text-xs text-[#64748B]">{overview.raBills.length} bill(s) recorded</p>
              </Card>
              <Card className="p-4">
                <p className="text-[11px] uppercase tracking-wider text-[#64748B]">Workforce Wages</p>
                <p className="font-display text-lg font-bold text-[#172033]">
                  ₹{overview.summary.totalWagesIncurred.toLocaleString()}
                </p>
                <p className="text-xs text-[#64748B]">{overview.workforceLogs.length} shift muster(s)</p>
              </Card>
              <Card className="p-4">
                <p className="text-[11px] uppercase tracking-wider text-[#64748B]">WBS Progress</p>
                <p className="font-display text-lg font-bold text-[#5D7CE6]">
                  {overview.summary.overallWbsProgressPercent}%
                </p>
                <p className="text-xs text-[#64748B]">{overview.summary.approvedDrawingsCount} GFC drawing(s)</p>
              </Card>
              <Card className="p-4">
                <p className="text-[11px] uppercase tracking-wider text-[#64748B]">QA Snags / Safety</p>
                <p className="font-display text-lg font-bold text-[#172033]">
                  {overview.summary.openQualitySnagsCount} open
                </p>
                <p className="text-xs text-[#64748B]">{overview.summary.openSafetyCount} open safety item(s)</p>
              </Card>
            </div>

            <div className="flex flex-wrap gap-2 border-b border-slate-200 pb-3" role="tablist">
              {TABS.map((tab) => (
                <button
                  key={tab.id}
                  role="tab"
                  aria-selected={activeTab === tab.id}
                  onClick={() => setActiveTab(tab.id)}
                  className={`rounded-full px-4 py-2 text-xs font-semibold transition-all ${
                    activeTab === tab.id
                      ? "bg-[#5D7CE6] text-white shadow-sm"
                      : "bg-white text-[#64748B] border border-slate-200 hover:border-[#5D7CE6]/40"
                  }`}
                >
                  {tab.label}
                </button>
              ))}
            </div>

            {activeTab === "wbs" && (
              <WbsSchedulePanel overview={overview} canManage={canManage} onPost={handlePost} isSubmitting={actionMutation.isPending} />
            )}
            {activeTab === "daily-logs" && (
              <DailyLogsPanel overview={overview} canManage={canManage} onPost={handlePost} isSubmitting={actionMutation.isPending} />
            )}
            {activeTab === "land-drawings" && (
              <LandAndDrawingsPanel overview={overview} canManage={canManage} onPost={handlePost} isSubmitting={actionMutation.isPending} />
            )}
            {activeTab === "ra-bills" && (
              <RaBillingPanel overview={overview} canManage={canManage} onPost={handlePost} isSubmitting={actionMutation.isPending} />
            )}
            {activeTab === "workforce" && (
              <WorkforceSafetyPanel overview={overview} canManage={canManage} onPost={handlePost} isSubmitting={actionMutation.isPending} />
            )}
            {(activeTab === "quality" || activeTab === "contracts") && (
              <QualityAndContractsPanel
                mode={activeTab}
                overview={overview}
                canManage={canManage}
                onPost={handlePost}
                isSubmitting={actionMutation.isPending}
              />
            )}
          </>
        )}
      </div>
    </EnterpriseShell>
  );
}

export default function ConstructionExecutionPage() {
  return (
    <Suspense fallback={<div className="p-8 text-sm text-[#64748B]">Loading construction execution workspace...</div>}>
      <ConstructionExecutionContent />
    </Suspense>
  );
}
