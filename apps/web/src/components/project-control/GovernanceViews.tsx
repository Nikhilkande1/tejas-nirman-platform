"use client";

import React, { useMemo, useState } from "react";
import {
  Activity,
  AlertOctagon,
  CalendarClock,
  CheckCircle2,
  Flag,
  FlaskConical,
  Plus,
  Rocket,
  Settings,
  ShieldAlert
} from "lucide-react";
import type {
  ImplTaskSummary,
  ProjectControlDashboardView,
  TaskPriority
} from "@tejas-nirman/contracts";
import { Alert, Badge, Button, Card, Input, Label, Select } from "@tejas-nirman/ui";
import { ApiClientError, apiRequest } from "@/lib/api-client";

export function TimelineMilestonesView({
  orgId,
  dashboard,
  tasks,
  canManage,
  onSelectTask,
  onRefresh
}: {
  orgId: string;
  dashboard: ProjectControlDashboardView;
  tasks: ImplTaskSummary[];
  canManage: boolean;
  onSelectTask: (taskId: string) => void;
  onRefresh: () => Promise<void>;
}) {
  const [showForm, setShowForm] = useState(false);
  const [phaseId, setPhaseId] = useState(dashboard.phases[0]?.id ?? "");
  const [title, setTitle] = useState("");
  const [description, setDescription] = useState("");
  const [dueDate, setDueDate] = useState("2026-12-20");
  const [ownerUserId, setOwnerUserId] = useState("");
  const [busy, setBusy] = useState(false);
  const [err, setErr] = useState<string | null>(null);
  const [msg, setMsg] = useState<string | null>(null);

  const scheduledTasks = useMemo(() => {
    return tasks
      .filter((t) => t.startDate || t.dueDate)
      .slice()
      .sort((a, b) => (a.dueDate ?? "").localeCompare(b.dueDate ?? ""))
      .slice(0, 24);
  }, [tasks]);

  async function handleCreateMilestone(e: React.FormEvent) {
    e.preventDefault();
    setBusy(true);
    setErr(null);
    setMsg(null);
    try {
      await apiRequest(`/orgs/${orgId}/project-control/milestones`, {
        method: "POST",
        body: JSON.stringify({
          phaseId: phaseId || dashboard.phases[0]?.id,
          title,
          description,
          dueDate,
          ownerUserId: ownerUserId || null
        })
      });
      setTitle("");
      setDescription("");
      setShowForm(false);
      setMsg("Milestone created.");
      await onRefresh();
    } catch (e) {
      setErr(e instanceof ApiClientError ? e.message : "Failed to create milestone.");
    } finally {
      setBusy(false);
    }
  }

  async function achieveMilestone(id: string) {
    setBusy(true);
    setErr(null);
    try {
      await apiRequest(`/orgs/${orgId}/project-control/milestones/${id}/achieve`, {
        method: "POST"
      });
      setMsg("Milestone marked achieved.");
      await onRefresh();
    } catch (e) {
      setErr(e instanceof ApiClientError ? e.message : "Failed to update milestone.");
    } finally {
      setBusy(false);
    }
  }

  return (
    <div className="space-y-6">
      {err && <Alert tone="error">{err}</Alert>}
      {msg && <Alert tone="success">{msg}</Alert>}

      <Card className="p-5 space-y-4">
        <div className="flex flex-wrap items-center justify-between gap-3">
          <div className="flex items-center gap-2">
            <Flag className="h-5 w-5 text-[#5278D8]" />
            <h3 className="font-display text-base font-semibold text-[#172033]">
              Program Milestones & Readiness
            </h3>
          </div>
          {canManage && (
            <Button size="sm" onClick={() => setShowForm((v) => !v)}>
              <Plus className="h-4 w-4 mr-1" />
              {showForm ? "Cancel" : "Add Milestone"}
            </Button>
          )}
        </div>

        {showForm && canManage && (
          <form onSubmit={handleCreateMilestone} className="grid gap-3 md:grid-cols-4 rounded-xl bg-[#F0F5FF] p-4">
            <Select value={phaseId} onChange={(e) => setPhaseId(e.target.value)}>
              {dashboard.phases.map((p) => (
                <option key={p.id} value={p.id}>
                  Phase {p.phaseNumber}: {p.name}
                </option>
              ))}
            </Select>
            <Input
              required
              placeholder="Milestone title"
              value={title}
              onChange={(e) => setTitle(e.target.value)}
            />
            <Input
              type="date"
              required
              value={dueDate}
              onChange={(e) => setDueDate(e.target.value)}
            />
            <Select value={ownerUserId} onChange={(e) => setOwnerUserId(e.target.value)}>
              <option value="">Owner (Optional)</option>
              {dashboard.assignableMembers.map((m) => (
                <option key={m.id} value={m.id}>
                  {m.fullName}
                </option>
              ))}
            </Select>
            <Input
              className="md:col-span-3"
              placeholder="Milestone criteria / scope note"
              value={description}
              onChange={(e) => setDescription(e.target.value)}
            />
            <Button type="submit" disabled={busy}>
              Save Milestone
            </Button>
          </form>
        )}

        <div className="grid gap-3 md:grid-cols-2 lg:grid-cols-3">
          {dashboard.milestones.map((ms) => {
            const achieved = ms.status === "ACHIEVED";
            return (
              <div
                key={ms.id}
                className={`rounded-2xl border p-4 space-y-2 ${
                  achieved
                    ? "border-emerald-200 bg-[#EAF6EE]/60"
                    : "border-slate-200 bg-white"
                }`}
              >
                <div className="flex items-center justify-between gap-2">
                  <Badge className="bg-white/90 text-slate-700">
                    Phase {ms.phaseNumber}
                  </Badge>
                  <Badge
                    className={
                      achieved
                        ? "bg-emerald-600 text-white"
                        : ms.status === "AT_RISK"
                          ? "bg-[#FCEEF2] text-rose-800"
                          : "bg-[#F0F5FF] text-[#3556B8]"
                    }
                  >
                    {ms.status}
                  </Badge>
                </div>
                <div className="font-display font-semibold text-[#172033]">{ms.title}</div>
                {ms.description && <p className="text-xs text-slate-600">{ms.description}</p>}
                <div className="flex items-center justify-between pt-2 text-xs text-slate-500">
                  <span>Due: {ms.dueDate}</span>
                  <span>Owner: {ms.ownerName}</span>
                </div>
                {canManage && !achieved && (
                  <Button
                    size="sm"
                    variant="secondary"
                    disabled={busy}
                    onClick={() => achieveMilestone(ms.id)}
                    className="w-full"
                  >
                    <CheckCircle2 className="h-3.5 w-3.5 mr-1" />
                    Mark Achieved
                  </Button>
                )}
              </div>
            );
          })}
        </div>
      </Card>

      {/* Gantt-style Timeline Schedule */}
      <Card className="p-5 space-y-4">
        <div className="flex items-center gap-2">
          <CalendarClock className="h-5 w-5 text-[#8668D5]" />
          <h3 className="font-display text-base font-semibold text-[#172033]">
            Phase & Task Delivery Timeline
          </h3>
        </div>
        <div className="space-y-3">
          {dashboard.phases.map((p) => (
            <div key={p.id} className="grid grid-cols-12 items-center gap-3">
              <div className="col-span-12 md:col-span-4 text-xs font-medium text-[#172033]">
                Phase {p.phaseNumber}: {p.name}
                <span className="ml-2 text-slate-400">
                  ({p.targetDate ?? "TBD"})
                </span>
              </div>
              <div className="col-span-12 md:col-span-6 h-3 rounded-full bg-slate-100 overflow-hidden">
                <div
                  className="h-full rounded-full bg-gradient-to-r from-[#5278D8] to-[#8668D5]"
                  style={{ width: `${Math.max(p.completionPercent, 4)}%` }}
                />
              </div>
              <div className="col-span-12 md:col-span-2 text-right text-xs font-semibold text-slate-700">
                {p.completedTasks}/{p.totalTasks} ({p.completionPercent}%)
              </div>
            </div>
          ))}
        </div>

        <div className="border-t border-slate-100 pt-4">
          <h4 className="text-xs font-semibold uppercase tracking-wider text-slate-500 mb-3">
            Scheduled Checklist Windows
          </h4>
          <div className="divide-y divide-slate-100">
            {scheduledTasks.map((t) => (
              <div key={t.id} className="py-2 flex flex-wrap items-center justify-between gap-2 text-xs">
                <button
                  type="button"
                  onClick={() => onSelectTask(t.id)}
                  className="font-medium text-[#172033] hover:text-[#5278D8] text-left"
                >
                  <span className="font-mono text-[#5278D8] mr-2">{t.taskCode}</span>
                  {t.title}
                </button>
                <div className="flex items-center gap-3 text-slate-500">
                  <span>
                    {t.startDate ?? "—"} → {t.dueDate ?? "—"}
                  </span>
                  <Badge className={t.overdue ? "bg-[#FCEEF2] text-rose-800" : "bg-slate-100 text-slate-700"}>
                    {t.overdue ? "OVERDUE" : t.status}
                  </Badge>
                </div>
              </div>
            ))}
          </div>
        </div>
      </Card>
    </div>
  );
}

export function BlockersRisksView({
  orgId,
  dashboard,
  tasks,
  canManage,
  onSelectTask,
  onRefresh
}: {
  orgId: string;
  dashboard: ProjectControlDashboardView;
  tasks: ImplTaskSummary[];
  canManage: boolean;
  onSelectTask: (taskId: string) => void;
  onRefresh: () => Promise<void>;
}) {
  // Blocker form
  const [blockerTitle, setBlockerTitle] = useState("");
  const [blockerDesc, setBlockerDesc] = useState("");
  const [blockerSeverity, setBlockerSeverity] = useState<TaskPriority>("CRITICAL");
  const [blockerTaskId, setBlockerTaskId] = useState("");

  // Risk form
  const [riskTitle, setRiskTitle] = useState("");
  const [riskDesc, setRiskDesc] = useState("");
  const [riskLikelihood, setRiskLikelihood] = useState("MEDIUM");
  const [riskImpact, setRiskImpact] = useState("HIGH");
  const [riskMitigation, setRiskMitigation] = useState("");
  const [riskPhaseId, setRiskPhaseId] = useState("");

  const [busy, setBusy] = useState(false);
  const [err, setErr] = useState<string | null>(null);
  const [msg, setMsg] = useState<string | null>(null);

  async function handleReportBlocker(e: React.FormEvent) {
    e.preventDefault();
    setBusy(true);
    setErr(null);
    setMsg(null);
    try {
      await apiRequest(`/orgs/${orgId}/project-control/blockers`, {
        method: "POST",
        body: JSON.stringify({
          taskId: blockerTaskId || null,
          title: blockerTitle,
          description: blockerDesc,
          severity: blockerSeverity
        })
      });
      setBlockerTitle("");
      setBlockerDesc("");
      setBlockerTaskId("");
      setMsg("Blocker reported and linked.");
      await onRefresh();
    } catch (e) {
      setErr(e instanceof ApiClientError ? e.message : "Failed to report blocker.");
    } finally {
      setBusy(false);
    }
  }

  async function updateBlockerStatus(blockerId: string, status: "OPEN" | "MITIGATED" | "RESOLVED") {
    setBusy(true);
    setErr(null);
    try {
      await apiRequest(`/orgs/${orgId}/project-control/blockers/${blockerId}`, {
        method: "PATCH",
        body: JSON.stringify({ status })
      });
      setMsg(`Blocker marked ${status}.`);
      await onRefresh();
    } catch (e) {
      setErr(e instanceof ApiClientError ? e.message : "Failed to update blocker.");
    } finally {
      setBusy(false);
    }
  }

  async function handleLogRisk(e: React.FormEvent) {
    e.preventDefault();
    setBusy(true);
    setErr(null);
    setMsg(null);
    try {
      await apiRequest(`/orgs/${orgId}/project-control/risks`, {
        method: "POST",
        body: JSON.stringify({
          phaseId: riskPhaseId || null,
          title: riskTitle,
          description: riskDesc,
          likelihood: riskLikelihood,
          impact: riskImpact,
          mitigationPlan: riskMitigation
        })
      });
      setRiskTitle("");
      setRiskDesc("");
      setRiskMitigation("");
      setMsg("Risk registered.");
      await onRefresh();
    } catch (e) {
      setErr(e instanceof ApiClientError ? e.message : "Failed to log risk.");
    } finally {
      setBusy(false);
    }
  }

  return (
    <div className="grid gap-6 lg:grid-cols-2 items-start">
      {err && <Alert tone="error" className="lg:col-span-2">{err}</Alert>}
      {msg && <Alert tone="success" className="lg:col-span-2">{msg}</Alert>}

      {/* Blockers */}
      <Card className="p-5 space-y-4">
        <div className="flex items-center justify-between">
          <div className="flex items-center gap-2">
            <AlertOctagon className="h-5 w-5 text-rose-600" />
            <h3 className="font-display text-base font-semibold text-[#172033]">
              Active Blockers ({dashboard.openBlockersCount} open)
            </h3>
          </div>
        </div>

        {canManage && (
          <form onSubmit={handleReportBlocker} className="space-y-2.5 rounded-xl bg-[#FCEEF2]/60 p-4 border border-rose-100">
            <div className="text-xs font-semibold text-rose-900">Report Blocker</div>
            <Input
              required
              minLength={2}
              placeholder="Blocker summary"
              value={blockerTitle}
              onChange={(e) => setBlockerTitle(e.target.value)}
            />
            <textarea
              required
              minLength={3}
              rows={2}
              placeholder="Impact and root cause..."
              value={blockerDesc}
              onChange={(e) => setBlockerDesc(e.target.value)}
              className="w-full rounded-xl border border-rose-200 bg-white px-3 py-2 text-xs"
            />
            <div className="grid grid-cols-2 gap-2">
              <Select
                aria-label="Blocker severity"
                value={blockerSeverity}
                onChange={(e) => setBlockerSeverity(e.target.value as TaskPriority)}
              >
                <option value="CRITICAL">CRITICAL (notifies team)</option>
                <option value="HIGH">HIGH</option>
                <option value="MEDIUM">MEDIUM</option>
                <option value="LOW">LOW</option>
              </Select>
              <Select
                aria-label="Linked task"
                value={blockerTaskId}
                onChange={(e) => setBlockerTaskId(e.target.value)}
              >
                <option value="">Optional linked task...</option>
                {tasks.slice(0, 60).map((t) => (
                  <option key={t.id} value={t.id}>
                    {t.taskCode} — {t.title}
                  </option>
                ))}
              </Select>
            </div>
            <Button type="submit" size="sm" disabled={busy}>
              Log Blocker
            </Button>
          </form>
        )}

        <div className="space-y-2.5">
          {dashboard.blockers.map((b) => (
            <div key={b.id} className="rounded-xl border border-slate-200 bg-white p-3.5 space-y-2">
              <div className="flex items-center justify-between gap-2">
                <div className="flex items-center gap-2">
                  <Badge
                    className={
                      b.severity === "CRITICAL"
                        ? "bg-rose-600 text-white"
                        : "bg-[#FFF2E6] text-amber-800"
                    }
                  >
                    {b.severity}
                  </Badge>
                  <Badge className="bg-slate-100 text-slate-700">{b.status}</Badge>
                </div>
                {b.taskId && (
                  <button
                    type="button"
                    onClick={() => onSelectTask(b.taskId!)}
                    className="font-mono text-xs text-[#5278D8] hover:underline"
                  >
                    {b.taskCode}
                  </button>
                )}
              </div>
              <div className="font-medium text-sm text-[#172033]">{b.title}</div>
              <p className="text-xs text-slate-600">{b.description}</p>
              {canManage && b.status !== "RESOLVED" && (
                <div className="flex gap-2 pt-1">
                  <Button
                    size="sm"
                    variant="secondary"
                    disabled={busy}
                    onClick={() => updateBlockerStatus(b.id, "MITIGATED")}
                  >
                    Mitigate
                  </Button>
                  <Button
                    size="sm"
                    disabled={busy}
                    onClick={() => updateBlockerStatus(b.id, "RESOLVED")}
                  >
                    Resolve
                  </Button>
                </div>
              )}
            </div>
          ))}
        </div>
      </Card>

      {/* Risks Register */}
      <Card className="p-5 space-y-4">
        <div className="flex items-center gap-2">
          <ShieldAlert className="h-5 w-5 text-amber-600" />
          <h3 className="font-display text-base font-semibold text-[#172033]">
            Risk Register ({dashboard.risks.length})
          </h3>
        </div>

        {canManage && (
          <form onSubmit={handleLogRisk} className="space-y-2.5 rounded-xl bg-[#FFF2E6]/60 p-4 border border-amber-100">
            <div className="text-xs font-semibold text-amber-900">Register Program Risk</div>
            <Input
              required
              minLength={2}
              placeholder="Risk title"
              value={riskTitle}
              onChange={(e) => setRiskTitle(e.target.value)}
            />
            <textarea
              required
              minLength={3}
              rows={2}
              placeholder="Description..."
              value={riskDesc}
              onChange={(e) => setRiskDesc(e.target.value)}
              className="w-full rounded-xl border border-amber-200 bg-white px-3 py-2 text-xs"
            />
            <textarea
              required
              minLength={3}
              rows={2}
              placeholder="Mitigation plan..."
              value={riskMitigation}
              onChange={(e) => setRiskMitigation(e.target.value)}
              className="w-full rounded-xl border border-amber-200 bg-white px-3 py-2 text-xs"
            />
            <div className="grid grid-cols-3 gap-2">
              <Select value={riskLikelihood} onChange={(e) => setRiskLikelihood(e.target.value)}>
                <option value="HIGH">Likelihood: HIGH</option>
                <option value="MEDIUM">Likelihood: MEDIUM</option>
                <option value="LOW">Likelihood: LOW</option>
              </Select>
              <Select value={riskImpact} onChange={(e) => setRiskImpact(e.target.value)}>
                <option value="CRITICAL">Impact: CRITICAL</option>
                <option value="HIGH">Impact: HIGH</option>
                <option value="MEDIUM">Impact: MEDIUM</option>
                <option value="LOW">Impact: LOW</option>
              </Select>
              <Select value={riskPhaseId} onChange={(e) => setRiskPhaseId(e.target.value)}>
                <option value="">All Phases</option>
                {dashboard.phases.map((p) => (
                  <option key={p.id} value={p.id}>
                    Phase {p.phaseNumber}
                  </option>
                ))}
              </Select>
            </div>
            <Button type="submit" size="sm" disabled={busy}>
              Register Risk
            </Button>
          </form>
        )}

        <div className="space-y-2.5">
          {dashboard.risks.map((r) => (
            <div key={r.id} className="rounded-xl border border-slate-200 bg-white p-3.5 space-y-1.5">
              <div className="flex items-center justify-between gap-2 text-xs">
                <span className="font-medium text-slate-500">{r.phaseName}</span>
                <div className="flex gap-1.5">
                  <Badge className="bg-[#FFF2E6] text-amber-800">
                    L:{r.likelihood} / I:{r.impact}
                  </Badge>
                  <Badge className="bg-slate-100 text-slate-700">{r.status}</Badge>
                </div>
              </div>
              <div className="font-medium text-sm text-[#172033]">{r.title}</div>
              <p className="text-xs text-slate-600">{r.description}</p>
              <p className="text-xs text-emerald-800 bg-[#EAF6EE] rounded-lg px-2.5 py-1.5">
                Mitigation: {r.mitigationPlan}
              </p>
            </div>
          ))}
        </div>
      </Card>
    </div>
  );
}

export function QaTestingView({
  orgId,
  dashboard,
  canManage,
  onRefresh
}: {
  orgId: string;
  dashboard: ProjectControlDashboardView;
  canManage: boolean;
  onRefresh: () => Promise<void>;
}) {
  const [suiteName, setSuiteName] = useState("");
  const [category, setCategory] = useState("INTEGRATION");
  const [totalCases, setTotalCases] = useState("10");
  const [passedCases, setPassedCases] = useState("10");
  const [failedCases, setFailedCases] = useState("0");
  const [pendingCases, setPendingCases] = useState("0");
  const [coveragePercent, setCoveragePercent] = useState("85");
  const [status, setStatus] = useState("PASSED");
  const [notes, setNotes] = useState("");
  const [busy, setBusy] = useState(false);
  const [err, setErr] = useState<string | null>(null);
  const [msg, setMsg] = useState<string | null>(null);

  const summary = useMemo(() => {
    const totals = dashboard.testResults.reduce(
      (acc, tr) => {
        acc.total += tr.totalCases;
        acc.passed += tr.passedCases;
        acc.failed += tr.failedCases;
        acc.pending += tr.pendingCases;
        acc.cov += tr.coveragePercent;
        return acc;
      },
      { total: 0, passed: 0, failed: 0, pending: 0, cov: 0 }
    );
    const avgCov =
      dashboard.testResults.length > 0
        ? Math.round((totals.cov / dashboard.testResults.length) * 10) / 10
        : 0;
    return { ...totals, avgCov };
  }, [dashboard.testResults]);

  async function handleRecordQa(e: React.FormEvent) {
    e.preventDefault();
    setBusy(true);
    setErr(null);
    setMsg(null);
    try {
      await apiRequest(`/orgs/${orgId}/project-control/test-results`, {
        method: "POST",
        body: JSON.stringify({
          suiteName,
          testCategory: category,
          totalCases: Number(totalCases),
          passedCases: Number(passedCases),
          failedCases: Number(failedCases),
          pendingCases: Number(pendingCases),
          coveragePercent: Number(coveragePercent),
          status,
          notes
        })
      });
      setSuiteName("");
      setNotes("");
      setMsg("QA suite execution recorded.");
      await onRefresh();
    } catch (e) {
      setErr(e instanceof ApiClientError ? e.message : "Failed to save QA result.");
    } finally {
      setBusy(false);
    }
  }

  return (
    <div className="space-y-6">
      {err && <Alert tone="error">{err}</Alert>}
      {msg && <Alert tone="success">{msg}</Alert>}

      <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
        <Card tone="sage" className="p-4">
          <div className="text-xs text-emerald-800">Passed Cases</div>
          <div className="font-display text-3xl font-bold text-[#172033]">{summary.passed}</div>
          <div className="text-xs text-slate-600">out of {summary.total} total executed</div>
        </Card>
        <Card tone="rose" className="p-4">
          <div className="text-xs text-rose-800">Failed Cases</div>
          <div className="font-display text-3xl font-bold text-[#172033]">{summary.failed}</div>
          <div className="text-xs text-slate-600">{summary.pending} pending execution</div>
        </Card>
        <Card tone="sky" className="p-4">
          <div className="text-xs text-[#3556B8]">Avg Suite Coverage</div>
          <div className="font-display text-3xl font-bold text-[#172033]">{summary.avgCov}%</div>
          <div className="text-xs text-slate-600">{dashboard.testResults.length} tracked suites</div>
        </Card>
        <Card tone="lavender" className="p-4">
          <div className="text-xs text-[#5B3EB0]">Security & Tenant Gates</div>
          <div className="font-display text-3xl font-bold text-[#172033]">
            {dashboard.testResults.filter((t) => t.status === "PASSED").length}/
            {dashboard.testResults.length}
          </div>
          <div className="text-xs text-slate-600">Verified suites green</div>
        </Card>
      </div>

      {canManage && (
        <Card className="p-5">
          <h3 className="font-display text-base font-semibold text-[#172033] mb-3">
            Record Test Execution Result
          </h3>
          <form onSubmit={handleRecordQa} className="grid gap-3 md:grid-cols-4">
            <Input
              required
              placeholder="Suite name (e.g. Playwright Procurement E2E)"
              value={suiteName}
              onChange={(e) => setSuiteName(e.target.value)}
            />
            <Select value={category} onChange={(e) => setCategory(e.target.value)}>
              <option value="UNIT">UNIT</option>
              <option value="INTEGRATION">INTEGRATION</option>
              <option value="SECURITY">SECURITY</option>
              <option value="UI">UI</option>
              <option value="E2E">E2E</option>
              <option value="PERFORMANCE">PERFORMANCE</option>
            </Select>
            <Select value={status} onChange={(e) => setStatus(e.target.value)}>
              <option value="PASSED">PASSED</option>
              <option value="FAILED">FAILED</option>
              <option value="PENDING">PENDING</option>
            </Select>
            <Input
              type="number"
              step="0.5"
              min="0"
              max="100"
              placeholder="Coverage %"
              value={coveragePercent}
              onChange={(e) => setCoveragePercent(e.target.value)}
            />
            <Input
              type="number"
              min="0"
              placeholder="Total"
              value={totalCases}
              onChange={(e) => setTotalCases(e.target.value)}
            />
            <Input
              type="number"
              min="0"
              placeholder="Passed"
              value={passedCases}
              onChange={(e) => setPassedCases(e.target.value)}
            />
            <Input
              type="number"
              min="0"
              placeholder="Failed"
              value={failedCases}
              onChange={(e) => setFailedCases(e.target.value)}
            />
            <Input
              type="number"
              min="0"
              placeholder="Pending"
              value={pendingCases}
              onChange={(e) => setPendingCases(e.target.value)}
            />
            <Input
              className="md:col-span-3"
              placeholder="Execution notes / build reference"
              value={notes}
              onChange={(e) => setNotes(e.target.value)}
            />
            <Button type="submit" disabled={busy}>
              Save QA Run
            </Button>
          </form>
        </Card>
      )}

      <Card className="p-5 space-y-3">
        <div className="flex items-center gap-2">
          <FlaskConical className="h-5 w-5 text-[#5278D8]" />
          <h3 className="font-display text-base font-semibold text-[#172033]">
            Test Suites & Coverage Matrix
          </h3>
        </div>
        <div className="divide-y divide-slate-100">
          {dashboard.testResults.map((tr) => (
            <div key={tr.id} className="py-3 flex flex-wrap items-center justify-between gap-3">
              <div>
                <div className="font-medium text-sm text-[#172033]">{tr.suiteName}</div>
                <div className="text-xs text-slate-500">
                  {tr.testCategory} · {tr.phaseName} · {tr.notes || "Verified build run"}
                </div>
              </div>
              <div className="flex items-center gap-3 text-xs">
                <span>
                  {tr.passedCases}/{tr.totalCases} passed
                </span>
                <span className="font-semibold text-[#172033]">{tr.coveragePercent}% cov</span>
                <Badge
                  className={
                    tr.status === "PASSED"
                      ? "bg-[#EAF6EE] text-emerald-800"
                      : tr.status === "FAILED"
                        ? "bg-[#FCEEF2] text-rose-800"
                        : "bg-slate-100 text-slate-700"
                  }
                >
                  {tr.status}
                </Badge>
              </div>
            </div>
          ))}
        </div>
      </Card>
    </div>
  );
}

export function ReleaseReadinessView({
  orgId,
  dashboard,
  canManage,
  onRefresh
}: {
  orgId: string;
  dashboard: ProjectControlDashboardView;
  canManage: boolean;
  onRefresh: () => Promise<void>;
}) {
  const [busyId, setBusyId] = useState<string | null>(null);
  const [err, setErr] = useState<string | null>(null);
  const [msg, setMsg] = useState<string | null>(null);

  const approvedCount = dashboard.releaseGates.filter((g) => g.status === "APPROVED").length;
  const readinessScore =
    dashboard.releaseGates.length > 0
      ? Math.round((approvedCount / dashboard.releaseGates.length) * 100)
      : 0;

  async function updateGate(gateId: string, status: "APPROVED" | "REJECTED" | "PENDING") {
    setBusyId(gateId);
    setErr(null);
    setMsg(null);
    try {
      await apiRequest(`/orgs/${orgId}/project-control/release-gates/${gateId}`, {
        method: "PATCH",
        body: JSON.stringify({ status, notes: `Updated via Release Readiness UI (${status})` })
      });
      setMsg(`Release gate updated to ${status}.`);
      await onRefresh();
    } catch (e) {
      setErr(e instanceof ApiClientError ? e.message : "Failed to update release gate.");
    } finally {
      setBusyId(null);
    }
  }

  return (
    <div className="space-y-6">
      {err && <Alert tone="error">{err}</Alert>}
      {msg && <Alert tone="success">{msg}</Alert>}

      <div className="grid gap-4 md:grid-cols-3">
        <Card tone="sky" className="p-5">
          <div className="text-xs text-[#3556B8]">Gate Approval Progress</div>
          <div className="font-display text-3xl font-bold text-[#172033]">
            {approvedCount}/{dashboard.releaseGates.length} ({readinessScore}%)
          </div>
          <div className="text-xs text-slate-600 mt-1">
            Mandatory production gates verified
          </div>
        </Card>
        <Card tone="sage" className="p-5">
          <div className="text-xs text-emerald-800">Checklist Readiness</div>
          <div className="font-display text-3xl font-bold text-[#172033]">
            {dashboard.overallCompletionPercent}%
          </div>
          <div className="text-xs text-slate-600 mt-1">
            {dashboard.completedTasks} of {dashboard.totalTasks} tasks closed
          </div>
        </Card>
        <Card tone="peach" className="p-5">
          <div className="text-xs text-amber-800">Release Target</div>
          <div className="font-display text-2xl font-bold text-[#172033]">
            {dashboard.project.targetReleaseDate ?? "TBD"}
          </div>
          <div className="text-xs text-slate-600 mt-1">
            Open blockers: {dashboard.openBlockersCount}
          </div>
        </Card>
      </div>

      <Card className="p-5 space-y-3">
        <div className="flex items-center gap-2">
          <Rocket className="h-5 w-5 text-[#5278D8]" />
          <h3 className="font-display text-base font-semibold text-[#172033]">
            Production Release Sign-Off Gates
          </h3>
        </div>
        <div className="divide-y divide-slate-100">
          {dashboard.releaseGates.map((gate) => (
            <div key={gate.id} className="py-3.5 flex flex-wrap items-center justify-between gap-3">
              <div>
                <div className="flex items-center gap-2">
                  <span className="font-mono text-xs font-semibold text-[#5278D8]">
                    {gate.gateCode}
                  </span>
                  <span className="font-medium text-sm text-[#172033]">{gate.title}</span>
                  <Badge className="bg-slate-100 text-slate-700">{gate.category}</Badge>
                </div>
                <div className="text-xs text-slate-500 mt-1">
                  {gate.notes || "Awaiting sign-off verification"}
                  {gate.approvedByName && ` · Signed by ${gate.approvedByName}`}
                </div>
              </div>
              <div className="flex items-center gap-2">
                <Badge
                  className={
                    gate.status === "APPROVED"
                      ? "bg-[#EAF6EE] text-emerald-800"
                      : gate.status === "REJECTED"
                        ? "bg-[#FCEEF2] text-rose-800"
                        : "bg-[#FFF2E6] text-amber-800"
                  }
                >
                  {gate.status}
                </Badge>
                {canManage && (
                  <>
                    <Button
                      size="sm"
                      disabled={busyId === gate.id || gate.status === "APPROVED"}
                      onClick={() => updateGate(gate.id, "APPROVED")}
                    >
                      Approve
                    </Button>
                    <Button
                      size="sm"
                      variant="secondary"
                      disabled={busyId === gate.id || gate.status === "REJECTED"}
                      onClick={() => updateGate(gate.id, "REJECTED")}
                    >
                      Reject
                    </Button>
                  </>
                )}
              </div>
            </div>
          ))}
        </div>
      </Card>
    </div>
  );
}

export function ActivityHistoryView({
  dashboard,
  onSelectTask
}: {
  dashboard: ProjectControlDashboardView;
  onSelectTask: (taskId: string) => void;
}) {
  return (
    <Card className="p-5 space-y-4">
      <div className="flex items-center gap-2">
        <Activity className="h-5 w-5 text-[#5278D8]" />
        <h3 className="font-display text-base font-semibold text-[#172033]">
          Implementation Audit & Activity History
        </h3>
      </div>
      {dashboard.recentActivity.length === 0 ? (
        <p className="text-sm text-slate-500">No project control activity recorded yet.</p>
      ) : (
        <div className="divide-y divide-slate-100">
          {dashboard.recentActivity.map((ev) => (
            <div key={ev.id} className="py-3 flex flex-wrap items-center justify-between gap-2">
              <div>
                <div className="text-sm font-medium text-[#172033]">{ev.summary}</div>
                <div className="text-xs text-slate-500">
                  {ev.action} · by {ev.actorEmail}
                </div>
              </div>
              <div className="flex items-center gap-2">
                {ev.taskId && (
                  <Button
                    size="sm"
                    variant="secondary"
                    onClick={() => onSelectTask(ev.taskId!)}
                  >
                    View Task
                  </Button>
                )}
                <span className="text-xs text-slate-400">
                  {new Date(ev.createdAt).toLocaleString()}
                </span>
              </div>
            </div>
          ))}
        </div>
      )}
    </Card>
  );
}

export function ProjectSettingsView({
  orgId,
  dashboard,
  canManage,
  onRefresh
}: {
  orgId: string;
  dashboard: ProjectControlDashboardView;
  canManage: boolean;
  onRefresh: () => Promise<void>;
}) {
  const [title, setTitle] = useState(dashboard.project.title);
  const [description, setDescription] = useState(dashboard.project.description ?? "");
  const [status, setStatus] = useState(dashboard.project.status);
  const [targetReleaseDate, setTargetReleaseDate] = useState(
    dashboard.project.targetReleaseDate ?? ""
  );
  const [ownerUserId, setOwnerUserId] = useState(dashboard.project.ownerUserId);
  const [busy, setBusy] = useState(false);
  const [err, setErr] = useState<string | null>(null);
  const [msg, setMsg] = useState<string | null>(null);

  async function handleSave(e: React.FormEvent) {
    e.preventDefault();
    setBusy(true);
    setErr(null);
    setMsg(null);
    try {
      await apiRequest(`/orgs/${orgId}/project-control/settings`, {
        method: "PUT",
        body: JSON.stringify({
          title,
          description,
          status,
          targetReleaseDate: targetReleaseDate || null,
          ownerUserId
        })
      });
      setMsg("Project settings updated.");
      await onRefresh();
    } catch (e) {
      setErr(e instanceof ApiClientError ? e.message : "Failed to save settings.");
    } finally {
      setBusy(false);
    }
  }

  return (
    <Card className="p-6 max-w-2xl space-y-4">
      <div className="flex items-center gap-2">
        <Settings className="h-5 w-5 text-[#5278D8]" />
        <h3 className="font-display text-base font-semibold text-[#172033]">
          Program Control Settings ({dashboard.project.code})
        </h3>
      </div>
      {err && <Alert tone="error">{err}</Alert>}
      {msg && <Alert tone="success">{msg}</Alert>}
      <form onSubmit={handleSave} className="space-y-3">
        <div>
          <Label>Project Title</Label>
          <Input
            required
            disabled={!canManage}
            value={title}
            onChange={(e) => setTitle(e.target.value)}
          />
        </div>
        <div>
          <Label>Description</Label>
          <textarea
            rows={3}
            disabled={!canManage}
            value={description}
            onChange={(e) => setDescription(e.target.value)}
            className="w-full rounded-xl border border-slate-200 bg-white px-3 py-2 text-sm text-[#172033]"
          />
        </div>
        <div className="grid gap-3 md:grid-cols-3">
          <div>
            <Label>Program Status</Label>
            <Select
              disabled={!canManage}
              value={status}
              onChange={(e) => setStatus(e.target.value)}
            >
              <option value="PLANNING">PLANNING</option>
              <option value="ACTIVE">ACTIVE</option>
              <option value="ON_HOLD">ON_HOLD</option>
              <option value="COMPLETED">COMPLETED</option>
            </Select>
          </div>
          <div>
            <Label>Target Release Date</Label>
            <Input
              type="date"
              disabled={!canManage}
              value={targetReleaseDate}
              onChange={(e) => setTargetReleaseDate(e.target.value)}
            />
          </div>
          <div>
            <Label>Program Owner</Label>
            <Select
              disabled={!canManage}
              value={ownerUserId}
              onChange={(e) => setOwnerUserId(e.target.value)}
            >
              {dashboard.assignableMembers.map((m) => (
                <option key={m.id} value={m.id}>
                  {m.fullName}
                </option>
              ))}
            </Select>
          </div>
        </div>
        {canManage && (
          <Button type="submit" disabled={busy}>
            Save Project Settings
          </Button>
        )}
      </form>
    </Card>
  );
}
