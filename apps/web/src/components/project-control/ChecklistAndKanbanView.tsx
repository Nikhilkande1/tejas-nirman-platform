"use client";

import React, { useMemo, useState } from "react";
import {
  AlertTriangle,
  CalendarClock,
  CheckCircle2,
  ChevronDown,
  ChevronRight,
  GitBranch,
  Paperclip,
  Plus,
  Search,
  UserPlus,
  Users
} from "lucide-react";
import type {
  ImplTaskSummary,
  ProjectControlDashboardView,
  TaskPriority,
  TaskStatus
} from "@tejas-nirman/contracts";
import { Alert, Badge, Button, Card, Input, Label, Select } from "@tejas-nirman/ui";
import { ApiClientError, apiRequest } from "@/lib/api-client";

export interface ChecklistFilterState {
  search: string;
  phaseId: string;
  moduleId: string;
  priority: string;
  status: string;
  assigneeId: string;
  dueDateFilter: string;
}

const PRIORITY_BADGE: Record<TaskPriority, string> = {
  CRITICAL: "bg-[#FCEEF2] text-rose-800 border border-rose-200",
  HIGH: "bg-[#FFF2E6] text-amber-800 border border-amber-200",
  MEDIUM: "bg-[#F0F5FF] text-[#3556B8] border border-[#DCE6FF]",
  LOW: "bg-slate-100 text-slate-700 border border-slate-200"
};

const STATUS_META: Record<TaskStatus, { label: string; tone: string; columnBg: string }> = {
  NOT_STARTED: {
    label: "Not Started",
    tone: "bg-slate-100 text-slate-700",
    columnBg: "bg-slate-50/80 border-slate-200"
  },
  IN_PROGRESS: {
    label: "In Progress",
    tone: "bg-[#F0F5FF] text-[#3556B8]",
    columnBg: "bg-[#F0F5FF]/60 border-[#DCE6FF]"
  },
  BLOCKED: {
    label: "Blocked",
    tone: "bg-[#FCEEF2] text-rose-800",
    columnBg: "bg-[#FCEEF2]/60 border-rose-200"
  },
  IN_REVIEW: {
    label: "In Review",
    tone: "bg-[#F2EDFF] text-[#5B3EB0]",
    columnBg: "bg-[#F2EDFF]/60 border-[#E2D9FF]"
  },
  COMPLETED: {
    label: "Completed",
    tone: "bg-[#EAF6EE] text-emerald-800",
    columnBg: "bg-[#EAF6EE]/60 border-emerald-200"
  }
};

const STATUS_ORDER: TaskStatus[] = [
  "NOT_STARTED",
  "IN_PROGRESS",
  "BLOCKED",
  "IN_REVIEW",
  "COMPLETED"
];

export function ChecklistFilterBar({
  dashboard,
  filters,
  onChange,
  onReset
}: {
  dashboard: ProjectControlDashboardView;
  filters: ChecklistFilterState;
  onChange: (next: ChecklistFilterState) => void;
  onReset: () => void;
}) {
  return (
    <Card className="p-4 space-y-3">
      <div className="grid gap-3 md:grid-cols-4 lg:grid-cols-7">
        <div className="md:col-span-2">
          <Label htmlFor="pc-filter-search" className="text-xs text-slate-500">
            Search Task Code or Title
          </Label>
          <div className="relative mt-1">
            <Search className="h-4 w-4 text-slate-400 absolute left-3 top-2.5" />
            <Input
              id="pc-filter-search"
              placeholder="e.g. TN-P1 or Flyway..."
              value={filters.search}
              onChange={(e) => onChange({ ...filters, search: e.target.value })}
              className="pl-9"
            />
          </div>
        </div>
        <div>
          <Label htmlFor="pc-filter-phase" className="text-xs text-slate-500">
            Phase
          </Label>
          <Select
            id="pc-filter-phase"
            value={filters.phaseId}
            onChange={(e) => onChange({ ...filters, phaseId: e.target.value })}
            className="mt-1"
          >
            <option value="">All Phases</option>
            {dashboard.phases.map((p) => (
              <option key={p.id} value={p.id}>
                Phase {p.phaseNumber}: {p.name}
              </option>
            ))}
          </Select>
        </div>
        <div>
          <Label htmlFor="pc-filter-module" className="text-xs text-slate-500">
            Module
          </Label>
          <Select
            id="pc-filter-module"
            value={filters.moduleId}
            onChange={(e) => onChange({ ...filters, moduleId: e.target.value })}
            className="mt-1"
          >
            <option value="">All Modules</option>
            {dashboard.modules.map((m) => (
              <option key={m.id} value={m.id}>
                {m.name}
              </option>
            ))}
          </Select>
        </div>
        <div>
          <Label htmlFor="pc-filter-priority" className="text-xs text-slate-500">
            Priority
          </Label>
          <Select
            id="pc-filter-priority"
            value={filters.priority}
            onChange={(e) => onChange({ ...filters, priority: e.target.value })}
            className="mt-1"
          >
            <option value="">All Priorities</option>
            <option value="CRITICAL">Critical</option>
            <option value="HIGH">High</option>
            <option value="MEDIUM">Medium</option>
            <option value="LOW">Low</option>
          </Select>
        </div>
        <div>
          <Label htmlFor="pc-filter-status" className="text-xs text-slate-500">
            Status
          </Label>
          <Select
            id="pc-filter-status"
            value={filters.status}
            onChange={(e) => onChange({ ...filters, status: e.target.value })}
            className="mt-1"
          >
            <option value="">All Statuses</option>
            {STATUS_ORDER.map((s) => (
              <option key={s} value={s}>
                {STATUS_META[s].label}
              </option>
            ))}
          </Select>
        </div>
        <div>
          <Label htmlFor="pc-filter-due" className="text-xs text-slate-500">
            Due & Assignee
          </Label>
          <div className="flex gap-1.5 mt-1">
            <Select
              aria-label="Filter by due date"
              value={filters.dueDateFilter}
              onChange={(e) => onChange({ ...filters, dueDateFilter: e.target.value })}
            >
              <option value="">Any Due</option>
              <option value="OVERDUE">Overdue</option>
              <option value="DUE_SOON">Next 14 Days</option>
            </Select>
            <Select
              aria-label="Filter by assignee"
              value={filters.assigneeId}
              onChange={(e) => onChange({ ...filters, assigneeId: e.target.value })}
            >
              <option value="">Any User</option>
              <option value="UNASSIGNED">Unassigned</option>
              {dashboard.assignableMembers.map((m) => (
                <option key={m.id} value={m.id}>
                  {m.fullName}
                </option>
              ))}
            </Select>
          </div>
        </div>
      </div>
      <div className="flex items-center justify-between text-xs text-slate-500">
        <span>Showing {dashboard.totalTasks} master implementation controls across {dashboard.phases.length} phases</span>
        <button
          type="button"
          onClick={onReset}
          className="text-[#5278D8] hover:underline font-medium"
        >
          Reset Filters
        </button>
      </div>
    </Card>
  );
}

export function MasterChecklistView({
  orgId,
  dashboard,
  tasks,
  canManage,
  canOverride,
  filters,
  onFilterChange,
  onResetFilters,
  onSelectTask,
  onRefresh
}: {
  orgId: string;
  dashboard: ProjectControlDashboardView;
  tasks: ImplTaskSummary[];
  canManage: boolean;
  canOverride: boolean;
  filters: ChecklistFilterState;
  onFilterChange: (next: ChecklistFilterState) => void;
  onResetFilters: () => void;
  onSelectTask: (taskId: string) => void;
  onRefresh: () => Promise<void>;
}) {
  const [expandedPhases, setExpandedPhases] = useState<Record<string, boolean>>({});
  const [selectedIds, setSelectedIds] = useState<string[]>([]);
  const [showCreateForm, setShowCreateForm] = useState(false);

  // Create task state
  const [newPhaseId, setNewPhaseId] = useState(dashboard.phases[0]?.id ?? "");
  const [newModuleId, setNewModuleId] = useState(dashboard.modules[0]?.id ?? "");
  const [newTitle, setNewTitle] = useState("");
  const [newDesc, setNewDesc] = useState("");
  const [newPriority, setNewPriority] = useState<TaskPriority>("HIGH");
  const [newDueDate, setNewDueDate] = useState("");
  const [newHours, setNewHours] = useState("6");
  const [newEvidenceReq, setNewEvidenceReq] = useState(false);
  const [newAssigneeId, setNewAssigneeId] = useState("");
  const [newCriteriaText, setNewCriteriaText] = useState(
    "Automated verification passes\nDatabase persistence confirmed"
  );

  // Bulk update state
  const [bulkStatus, setBulkStatus] = useState<string>("");
  const [bulkPriority, setBulkPriority] = useState<string>("");
  const [bulkAssignUserId, setBulkAssignUserId] = useState<string>("");
  const [bulkOverrideReason, setBulkOverrideReason] = useState("");

  const [busy, setBusy] = useState(false);
  const [err, setErr] = useState<string | null>(null);
  const [msg, setMsg] = useState<string | null>(null);

  const tasksByPhase = useMemo(() => {
    const map = new Map<string, ImplTaskSummary[]>();
    for (const p of dashboard.phases) {
      map.set(p.id, []);
    }
    for (const t of tasks) {
      const bucket = map.get(t.phaseId) ?? [];
      bucket.push(t);
      map.set(t.phaseId, bucket);
    }
    return map;
  }, [dashboard.phases, tasks]);

  function isPhaseExpanded(phaseId: string): boolean {
    if (phaseId in expandedPhases) {
      return Boolean(expandedPhases[phaseId]);
    }
    // Expand first phase or filtered phases by default so view isn't empty
    if (filters.phaseId || filters.search || filters.status || filters.priority || filters.moduleId) {
      return true;
    }
    return dashboard.phases[0]?.id === phaseId;
  }

  function togglePhase(phaseId: string) {
    setExpandedPhases((prev) => ({
      ...prev,
      [phaseId]: !isPhaseExpanded(phaseId)
    }));
  }

  function toggleSelectTask(taskId: string) {
    setSelectedIds((prev) =>
      prev.includes(taskId) ? prev.filter((id) => id !== taskId) : [...prev, taskId]
    );
  }

  async function quickToggleTask(task: ImplTaskSummary) {
    if (!canManage) return;
    setBusy(true);
    setErr(null);
    setMsg(null);
    const nextStatus: TaskStatus = task.status === "COMPLETED" ? "IN_PROGRESS" : "COMPLETED";
    try {
      await apiRequest(`/orgs/${orgId}/project-control/tasks/${task.id}`, {
        method: "PATCH",
        body: JSON.stringify({ status: nextStatus })
      });
      setMsg(
        nextStatus === "COMPLETED"
          ? `Marked ${task.taskCode} completed.`
          : `Reopened ${task.taskCode} to In Progress.`
      );
      await onRefresh();
    } catch (e) {
      if (e instanceof ApiClientError) {
        setErr(
          `${e.message} Open the task drawer to satisfy criteria/dependencies or provide an override.`
        );
      } else {
        setErr("Failed to update checklist status.");
      }
    } finally {
      setBusy(false);
    }
  }

  async function handleCreateTask(e: React.FormEvent) {
    e.preventDefault();
    setBusy(true);
    setErr(null);
    setMsg(null);
    const criteria = newCriteriaText
      .split("\n")
      .map((line) => line.trim())
      .filter((line) => line.length >= 2);
    try {
      await apiRequest(`/orgs/${orgId}/project-control/tasks`, {
        method: "POST",
        body: JSON.stringify({
          phaseId: newPhaseId || dashboard.phases[0]?.id,
          moduleId: newModuleId || dashboard.modules[0]?.id,
          title: newTitle,
          description: newDesc,
          priority: newPriority,
          dueDate: newDueDate || null,
          estimatedHours: Number(newHours || 4),
          evidenceRequired: newEvidenceReq,
          assigneeUserIds: newAssigneeId ? [newAssigneeId] : [],
          acceptanceCriteria: criteria
        })
      });
      setNewTitle("");
      setNewDesc("");
      setShowCreateForm(false);
      setMsg("Created implementation checklist task.");
      await onRefresh();
    } catch (e) {
      setErr(e instanceof ApiClientError ? e.message : "Failed to create task.");
    } finally {
      setBusy(false);
    }
  }

  async function handleBulkApply() {
    if (selectedIds.length === 0) return;
    setBusy(true);
    setErr(null);
    setMsg(null);
    try {
      await apiRequest(`/orgs/${orgId}/project-control/tasks/bulk`, {
        method: "POST",
        body: JSON.stringify({
          taskIds: selectedIds,
          status: bulkStatus || null,
          priority: bulkPriority || null,
          assignUserId: bulkAssignUserId || null,
          overrideReason: bulkOverrideReason || null
        })
      });
      setMsg(`Bulk updated ${selectedIds.length} tasks.`);
      setSelectedIds([]);
      setBulkStatus("");
      setBulkPriority("");
      setBulkAssignUserId("");
      setBulkOverrideReason("");
      await onRefresh();
    } catch (e) {
      setErr(e instanceof ApiClientError ? e.message : "Bulk update failed.");
    } finally {
      setBusy(false);
    }
  }

  return (
    <div className="space-y-4">
      <ChecklistFilterBar
        dashboard={dashboard}
        filters={filters}
        onChange={onFilterChange}
        onReset={onResetFilters}
      />

      {err && <Alert tone="error">{err}</Alert>}
      {msg && <Alert tone="success">{msg}</Alert>}

      {/* Action Toolbar */}
      <div className="flex flex-wrap items-center justify-between gap-3">
        <div className="text-sm text-slate-600">
          Showing <span className="font-semibold text-[#172033]">{tasks.length}</span> tasks
        </div>
        {canManage && (
          <div className="flex items-center gap-2">
            <Button
              variant="secondary"
              size="sm"
              onClick={() => {
                const allExpanded: Record<string, boolean> = {};
                dashboard.phases.forEach((p) => {
                  allExpanded[p.id] = true;
                });
                setExpandedPhases(allExpanded);
              }}
            >
              Expand All Phases
            </Button>
            <Button size="sm" onClick={() => setShowCreateForm((v) => !v)}>
              <Plus className="h-4 w-4 mr-1" />
              {showCreateForm ? "Close Form" : "New Checklist Task"}
            </Button>
          </div>
        )}
      </div>

      {/* Create Task Form */}
      {showCreateForm && canManage && (
        <Card tone="sky" className="p-5">
          <h3 className="font-display text-base font-semibold text-[#172033] mb-3">
            Add Implementation Task
          </h3>
          <form onSubmit={handleCreateTask} className="grid gap-3 md:grid-cols-3">
            <div>
              <Label>Phase</Label>
              <Select value={newPhaseId} onChange={(e) => setNewPhaseId(e.target.value)}>
                {dashboard.phases.map((p) => (
                  <option key={p.id} value={p.id}>
                    Phase {p.phaseNumber}: {p.name}
                  </option>
                ))}
              </Select>
            </div>
            <div>
              <Label>Module</Label>
              <Select value={newModuleId} onChange={(e) => setNewModuleId(e.target.value)}>
                {dashboard.modules.map((m) => (
                  <option key={m.id} value={m.id}>
                    {m.name}
                  </option>
                ))}
              </Select>
            </div>
            <div>
              <Label>Priority</Label>
              <Select
                value={newPriority}
                onChange={(e) => setNewPriority(e.target.value as TaskPriority)}
              >
                <option value="CRITICAL">CRITICAL</option>
                <option value="HIGH">HIGH</option>
                <option value="MEDIUM">MEDIUM</option>
                <option value="LOW">LOW</option>
              </Select>
            </div>
            <div className="md:col-span-2">
              <Label>Task Title</Label>
              <Input
                required
                minLength={2}
                placeholder="e.g. Configure multi-city tax rule validation"
                value={newTitle}
                onChange={(e) => setNewTitle(e.target.value)}
              />
            </div>
            <div>
              <Label>Assignee</Label>
              <Select value={newAssigneeId} onChange={(e) => setNewAssigneeId(e.target.value)}>
                <option value="">Unassigned</option>
                {dashboard.assignableMembers.map((m) => (
                  <option key={m.id} value={m.id}>
                    {m.fullName}
                  </option>
                ))}
              </Select>
            </div>
            <div className="md:col-span-2">
              <Label>Detailed Description</Label>
              <textarea
                required
                minLength={3}
                rows={2}
                value={newDesc}
                onChange={(e) => setNewDesc(e.target.value)}
                className="w-full rounded-xl border border-slate-200 bg-white px-3 py-2 text-sm text-[#172033]"
                placeholder="Technical implementation scope and verification expectations..."
              />
            </div>
            <div>
              <Label>Due Date & Est. Hours</Label>
              <div className="grid grid-cols-2 gap-2">
                <Input
                  type="date"
                  value={newDueDate}
                  onChange={(e) => setNewDueDate(e.target.value)}
                />
                <Input
                  type="number"
                  step="0.5"
                  min="0.5"
                  value={newHours}
                  onChange={(e) => setNewHours(e.target.value)}
                />
              </div>
              <label className="mt-2 flex items-center gap-2 text-xs text-slate-700">
                <input
                  type="checkbox"
                  checked={newEvidenceReq}
                  onChange={(e) => setNewEvidenceReq(e.target.checked)}
                />
                Require proof attachment before completion
              </label>
            </div>
            <div className="md:col-span-3">
              <Label>Acceptance Criteria (one per line)</Label>
              <textarea
                rows={2}
                value={newCriteriaText}
                onChange={(e) => setNewCriteriaText(e.target.value)}
                className="w-full rounded-xl border border-slate-200 bg-white px-3 py-2 text-xs text-[#172033]"
              />
            </div>
            <div className="md:col-span-3 flex justify-end gap-2">
              <Button type="button" variant="secondary" onClick={() => setShowCreateForm(false)}>
                Cancel
              </Button>
              <Button type="submit" disabled={busy}>
                Create Checklist Task
              </Button>
            </div>
          </form>
        </Card>
      )}

      {/* Bulk Action Bar */}
      {canManage && selectedIds.length > 0 && (
        <Card tone="lavender" className="p-3 flex flex-wrap items-center gap-2">
          <span className="text-xs font-semibold text-[#5B3EB0] mr-2">
            {selectedIds.length} selected
          </span>
          <Select
            aria-label="Bulk status"
            value={bulkStatus}
            onChange={(e) => setBulkStatus(e.target.value)}
            className="max-w-[160px]"
          >
            <option value="">Set Status...</option>
            {STATUS_ORDER.map((s) => (
              <option key={s} value={s}>
                {STATUS_META[s].label}
              </option>
            ))}
          </Select>
          <Select
            aria-label="Bulk priority"
            value={bulkPriority}
            onChange={(e) => setBulkPriority(e.target.value)}
            className="max-w-[150px]"
          >
            <option value="">Set Priority...</option>
            <option value="CRITICAL">Critical</option>
            <option value="HIGH">High</option>
            <option value="MEDIUM">Medium</option>
            <option value="LOW">Low</option>
          </Select>
          <Select
            aria-label="Bulk assign"
            value={bulkAssignUserId}
            onChange={(e) => setBulkAssignUserId(e.target.value)}
            className="max-w-[190px]"
          >
            <option value="">Assign Member...</option>
            {dashboard.assignableMembers.map((m) => (
              <option key={m.id} value={m.id}>
                {m.fullName}
              </option>
            ))}
          </Select>
          {canOverride && bulkStatus === "COMPLETED" && (
            <Input
              placeholder="Override reason (optional)"
              value={bulkOverrideReason}
              onChange={(e) => setBulkOverrideReason(e.target.value)}
              className="max-w-[200px]"
            />
          )}
          <Button size="sm" onClick={handleBulkApply} disabled={busy}>
            Apply Bulk Update
          </Button>
          <Button size="sm" variant="ghost" onClick={() => setSelectedIds([])}>
            Clear
          </Button>
        </Card>
      )}

      {/* Phase Accordions */}
      <div className="space-y-3">
        {dashboard.phases.map((phase) => {
          const phaseTasks = tasksByPhase.get(phase.id) ?? [];
          if (
            (filters.phaseId && filters.phaseId !== phase.id) ||
            ((filters.search || filters.moduleId || filters.priority || filters.status || filters.assigneeId || filters.dueDateFilter) &&
              phaseTasks.length === 0)
          ) {
            return null;
          }
          const expanded = isPhaseExpanded(phase.id);

          return (
            <Card key={phase.id} className="overflow-hidden">
              <button
                type="button"
                onClick={() => togglePhase(phase.id)}
                className="w-full px-5 py-4 flex flex-wrap items-center justify-between gap-3 bg-white hover:bg-slate-50/70 transition text-left"
              >
                <div className="flex items-center gap-3">
                  {expanded ? (
                    <ChevronDown className="h-4 w-4 text-slate-500" />
                  ) : (
                    <ChevronRight className="h-4 w-4 text-slate-500" />
                  )}
                  <div>
                    <div className="font-display font-semibold text-[#172033]">
                      Phase {phase.phaseNumber} — {phase.name}
                    </div>
                    <div className="text-xs text-slate-500">
                      {phase.completedTasks} of {phase.totalTasks} completed · Showing{" "}
                      {phaseTasks.length} matching tasks
                    </div>
                  </div>
                </div>
                <div className="flex items-center gap-4">
                  {phase.blockedTasks > 0 && (
                    <Badge className="bg-[#FCEEF2] text-rose-800">
                      {phase.blockedTasks} blocked
                    </Badge>
                  )}
                  <div className="w-36 flex items-center gap-2">
                    <div className="h-2 flex-1 rounded-full bg-slate-100 overflow-hidden">
                      <div
                        className="h-full rounded-full bg-[#5278D8]"
                        style={{ width: `${phase.completionPercent}%` }}
                      />
                    </div>
                    <span className="text-xs font-semibold text-[#172033] w-9 text-right">
                      {phase.completionPercent}%
                    </span>
                  </div>
                </div>
              </button>

              {expanded && (
                <div className="border-t border-slate-100 divide-y divide-slate-100">
                  {phaseTasks.length === 0 ? (
                    <div className="px-5 py-4 text-xs text-slate-500">
                      No tasks in this phase match active filters.
                    </div>
                  ) : (
                    phaseTasks.map((task) => {
                      const statusMeta = STATUS_META[task.status];
                      return (
                        <div
                          key={task.id}
                          className="px-5 py-3 flex flex-wrap items-center justify-between gap-3 hover:bg-[#F8FAFC] transition"
                        >
                          <div className="flex items-start gap-3 min-w-[260px] flex-1">
                            {canManage && (
                              <input
                                type="checkbox"
                                aria-label={`Select ${task.taskCode}`}
                                checked={selectedIds.includes(task.id)}
                                onChange={() => toggleSelectTask(task.id)}
                                className="mt-1 h-4 w-4 rounded border-slate-300"
                              />
                            )}
                            <button
                              type="button"
                              disabled={!canManage || busy}
                              onClick={() => quickToggleTask(task)}
                              title={
                                task.status === "COMPLETED"
                                  ? "Click to reopen"
                                  : "Click to mark completed"
                              }
                              className={`mt-0.5 h-5 w-5 rounded-md border flex items-center justify-center transition ${
                                task.status === "COMPLETED"
                                  ? "bg-emerald-500 border-emerald-500 text-white"
                                  : "border-slate-300 bg-white text-transparent hover:border-[#5278D8]"
                              }`}
                            >
                              <CheckCircle2 className="h-3.5 w-3.5" />
                            </button>
                            <div className="min-w-0 flex-1">
                              <button
                                type="button"
                                onClick={() => onSelectTask(task.id)}
                                className="text-left group"
                              >
                                <span className="font-mono text-xs font-semibold text-[#5278D8] mr-2">
                                  {task.taskCode}
                                </span>
                                <span
                                  className={`text-sm font-medium group-hover:underline ${
                                    task.status === "COMPLETED"
                                      ? "line-through text-slate-400"
                                      : "text-[#172033]"
                                  }`}
                                >
                                  {task.title}
                                </span>
                              </button>
                              <div className="mt-1 flex flex-wrap items-center gap-2 text-[11px] text-slate-500">
                                <span className="rounded bg-slate-100 px-1.5 py-0.5">
                                  {task.moduleName}
                                </span>
                                <span>
                                  Criteria: {task.criteriaCompleted}/{task.criteriaTotal}
                                </span>
                                {task.attachmentCount > 0 && (
                                  <span className="inline-flex items-center gap-1">
                                    <Paperclip className="h-3 w-3" />
                                    {task.attachmentCount}
                                  </span>
                                )}
                                {task.hasIncompleteDependencies && (
                                  <span className="inline-flex items-center gap-1 text-amber-700 font-medium">
                                    <GitBranch className="h-3 w-3" />
                                    Waiting on dependency
                                  </span>
                                )}
                              </div>
                            </div>
                          </div>

                          <div className="flex flex-wrap items-center gap-2">
                            <span
                              className={`rounded-full px-2 py-0.5 text-[11px] font-medium ${PRIORITY_BADGE[task.priority]}`}
                            >
                              {task.priority}
                            </span>
                            <span
                              className={`rounded-full px-2.5 py-0.5 text-[11px] font-medium ${statusMeta.tone}`}
                            >
                              {statusMeta.label}
                            </span>
                            {task.dueDate && (
                              <span
                                className={`inline-flex items-center gap-1 text-xs px-2 py-0.5 rounded-full ${
                                  task.overdue
                                    ? "bg-[#FCEEF2] text-rose-700 font-semibold"
                                    : "bg-slate-100 text-slate-600"
                                }`}
                              >
                                <CalendarClock className="h-3 w-3" />
                                {task.dueDate}
                              </span>
                            )}
                            <span className="text-xs text-slate-600 min-w-[90px] text-right">
                              {task.assignees.length > 0
                                ? task.assignees.map((a) => a.fullName.split(" ")[0]).join(", ")
                                : "Unassigned"}
                            </span>
                            <Button
                              size="sm"
                              variant="secondary"
                              onClick={() => onSelectTask(task.id)}
                            >
                              Details
                            </Button>
                          </div>
                        </div>
                      );
                    })
                  )}
                </div>
              )}
            </Card>
          );
        })}
      </div>
    </div>
  );
}

export function KanbanBoardView({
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
  const [selectedSprintId, setSelectedSprintId] = useState<string>("");
  const [phaseFilter, setPhaseFilter] = useState<string>("");
  const [showSprintForm, setShowSprintForm] = useState(false);
  const [sprintName, setSprintName] = useState("");
  const [sprintGoal, setSprintGoal] = useState("");
  const [sprintStart, setSprintStart] = useState("2026-12-07");
  const [sprintEnd, setSprintEnd] = useState("2026-12-21");
  const [busy, setBusy] = useState(false);
  const [err, setErr] = useState<string | null>(null);

  const visibleTasks = useMemo(() => {
    return tasks.filter((t) => {
      if (selectedSprintId && !t.sprintIds.includes(selectedSprintId)) return false;
      if (phaseFilter && t.phaseId !== phaseFilter) return false;
      return true;
    });
  }, [tasks, selectedSprintId, phaseFilter]);

  async function moveTaskStatus(taskId: string, nextStatus: TaskStatus) {
    setBusy(true);
    setErr(null);
    try {
      await apiRequest(`/orgs/${orgId}/project-control/tasks/${taskId}`, {
        method: "PATCH",
        body: JSON.stringify({ status: nextStatus })
      });
      await onRefresh();
    } catch (e) {
      setErr(e instanceof ApiClientError ? e.message : "Could not move task.");
    } finally {
      setBusy(false);
    }
  }

  async function handleCreateSprint(e: React.FormEvent) {
    e.preventDefault();
    setBusy(true);
    setErr(null);
    try {
      const created = await apiRequest<{ id: string }>(
        `/orgs/${orgId}/project-control/sprints`,
        {
          method: "POST",
          body: JSON.stringify({
            name: sprintName,
            goal: sprintGoal,
            startDate: sprintStart,
            endDate: sprintEnd,
            taskIds: visibleTasks
              .filter((t) => t.status !== "COMPLETED")
              .slice(0, 8)
              .map((t) => t.id)
          })
        }
      );
      setSprintName("");
      setSprintGoal("");
      setShowSprintForm(false);
      setSelectedSprintId(created.data.id);
      await onRefresh();
    } catch (e) {
      setErr(e instanceof ApiClientError ? e.message : "Failed to create sprint.");
    } finally {
      setBusy(false);
    }
  }

  return (
    <div className="space-y-4">
      <Card className="p-4 flex flex-wrap items-center justify-between gap-3">
        <div className="flex flex-wrap items-center gap-3">
          <div>
            <Label className="text-xs text-slate-500">Sprint Filter</Label>
            <Select
              aria-label="Filter Kanban by Sprint"
              value={selectedSprintId}
              onChange={(e) => setSelectedSprintId(e.target.value)}
            >
              <option value="">All Tasks ({tasks.length})</option>
              {dashboard.sprints.map((s) => (
                <option key={s.id} value={s.id}>
                  {s.name} ({s.taskIds.length} tasks)
                </option>
              ))}
            </Select>
          </div>
          <div>
            <Label className="text-xs text-slate-500">Phase Scope</Label>
            <Select
              aria-label="Filter Kanban by Phase"
              value={phaseFilter}
              onChange={(e) => setPhaseFilter(e.target.value)}
            >
              <option value="">All Phases</option>
              {dashboard.phases.map((p) => (
                <option key={p.id} value={p.id}>
                  Phase {p.phaseNumber}: {p.name}
                </option>
              ))}
            </Select>
          </div>
        </div>
        {canManage && (
          <Button size="sm" onClick={() => setShowSprintForm((v) => !v)}>
            <Plus className="h-4 w-4 mr-1" />
            {showSprintForm ? "Close Sprint Form" : "Create Sprint"}
          </Button>
        )}
      </Card>

      {err && <Alert tone="error">{err}</Alert>}

      {showSprintForm && canManage && (
        <Card tone="lavender" className="p-4">
          <form onSubmit={handleCreateSprint} className="grid gap-3 md:grid-cols-4">
            <Input
              required
              placeholder="Sprint name (e.g. Sprint 3 — QA Hardening)"
              value={sprintName}
              onChange={(e) => setSprintName(e.target.value)}
            />
            <Input
              placeholder="Sprint goal"
              value={sprintGoal}
              onChange={(e) => setSprintGoal(e.target.value)}
            />
            <Input
              type="date"
              required
              value={sprintStart}
              onChange={(e) => setSprintStart(e.target.value)}
            />
            <div className="flex gap-2">
              <Input
                type="date"
                required
                value={sprintEnd}
                onChange={(e) => setSprintEnd(e.target.value)}
              />
              <Button type="submit" disabled={busy}>
                Save
              </Button>
            </div>
          </form>
        </Card>
      )}

      {/* 5-column Kanban */}
      <div className="grid gap-4 lg:grid-cols-5 items-start">
        {STATUS_ORDER.map((status) => {
          const meta = STATUS_META[status];
          const colTasks = visibleTasks.filter((t) => t.status === status);
          return (
            <div
              key={status}
              className={`rounded-2xl border p-3 space-y-3 min-h-[380px] ${meta.columnBg}`}
            >
              <div className="flex items-center justify-between px-1">
                <span className="font-display text-sm font-semibold text-[#172033]">
                  {meta.label}
                </span>
                <Badge className="bg-white text-slate-700">{colTasks.length}</Badge>
              </div>
              <div className="space-y-2.5 max-h-[650px] overflow-y-auto pr-0.5">
                {colTasks.slice(0, 35).map((task) => (
                  <div
                    key={task.id}
                    className="rounded-xl border border-white/80 bg-white p-3 shadow-xs space-y-2"
                  >
                    <div className="flex items-center justify-between gap-2">
                      <span className="font-mono text-[11px] font-semibold text-[#5278D8]">
                        {task.taskCode}
                      </span>
                      <span
                        className={`rounded-full px-1.5 py-0.5 text-[10px] font-medium ${PRIORITY_BADGE[task.priority]}`}
                      >
                        {task.priority}
                      </span>
                    </div>
                    <button
                      type="button"
                      onClick={() => onSelectTask(task.id)}
                      className="text-left text-xs font-semibold text-[#172033] hover:text-[#5278D8] line-clamp-2"
                    >
                      {task.title}
                    </button>
                    <div className="flex items-center justify-between text-[11px] text-slate-500">
                      <span>P{task.phaseNumber}</span>
                      <span>
                        {task.assignees.length > 0
                          ? task.assignees[0]?.fullName.split(" ")[0] ?? "Unassigned"
                          : "Unassigned"}
                      </span>
                    </div>
                    {task.overdue && (
                      <div className="flex items-center gap-1 text-[10px] font-semibold text-rose-700">
                        <AlertTriangle className="h-3 w-3" />
                        Overdue ({task.dueDate})
                      </div>
                    )}
                    {canManage && (
                      <Select
                        aria-label={`Move ${task.taskCode} status`}
                        value={task.status}
                        disabled={busy}
                        onChange={(e) =>
                          moveTaskStatus(task.id, e.target.value as TaskStatus)
                        }
                        className="text-[11px] py-1"
                      >
                        {STATUS_ORDER.map((s) => (
                          <option key={s} value={s}>
                            {STATUS_META[s].label}
                          </option>
                        ))}
                      </Select>
                    )}
                  </div>
                ))}
                {colTasks.length > 35 && (
                  <p className="text-[11px] text-center text-slate-500">
                    +{colTasks.length - 35} more tasks (filter by Phase/Sprint)
                  </p>
                )}
              </div>
            </div>
          );
        })}
      </div>
    </div>
  );
}

export function AssignmentsView({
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
  const [busyTaskId, setBusyTaskId] = useState<string | null>(null);
  const [err, setErr] = useState<string | null>(null);

  async function reassignTask(taskId: string, userId: string) {
    setBusyTaskId(taskId);
    setErr(null);
    try {
      await apiRequest(`/orgs/${orgId}/project-control/tasks/${taskId}`, {
        method: "PATCH",
        body: JSON.stringify({ assigneeUserIds: userId ? [userId] : [] })
      });
      await onRefresh();
    } catch (e) {
      setErr(e instanceof ApiClientError ? e.message : "Failed to reassign task.");
    } finally {
      setBusyTaskId(null);
    }
  }

  const unassignedTasks = tasks.filter((t) => t.assignees.length === 0 && t.status !== "COMPLETED");

  return (
    <div className="space-y-6">
      {err && <Alert tone="error">{err}</Alert>}

      <div className="grid gap-4 md:grid-cols-2 lg:grid-cols-3">
        {dashboard.assignableMembers.map((member) => {
          const memberTasks = tasks.filter((t) =>
            t.assignees.some((a) => a.id === member.id)
          );
          const openCount = memberTasks.filter((t) => t.status !== "COMPLETED").length;
          const completedCount = memberTasks.filter((t) => t.status === "COMPLETED").length;
          const overdueCount = memberTasks.filter((t) => t.overdue).length;
          const estHours = memberTasks.reduce((acc, t) => acc + t.estimatedHours, 0);

          return (
            <Card key={member.id} className="p-5 space-y-3">
              <div className="flex items-start justify-between">
                <div>
                  <h3 className="font-display font-semibold text-[#172033]">
                    {member.fullName}
                  </h3>
                  <p className="text-xs text-slate-500">{member.email}</p>
                </div>
                <Users className="h-4 w-4 text-[#5278D8]" />
              </div>
              <div className="grid grid-cols-3 gap-2 text-center rounded-xl bg-[#F8FAFC] p-2.5">
                <div>
                  <div className="font-semibold text-[#172033]">{openCount}</div>
                  <div className="text-[11px] text-slate-500">Open</div>
                </div>
                <div>
                  <div className="font-semibold text-emerald-700">{completedCount}</div>
                  <div className="text-[11px] text-slate-500">Done</div>
                </div>
                <div>
                  <div className="font-semibold text-slate-700">{estHours}h</div>
                  <div className="text-[11px] text-slate-500">Planned</div>
                </div>
              </div>
              {overdueCount > 0 && (
                <Badge className="bg-[#FCEEF2] text-rose-800">
                  {overdueCount} overdue tasks
                </Badge>
              )}
              <div className="space-y-1.5 max-h-48 overflow-y-auto">
                {memberTasks.slice(0, 8).map((t) => (
                  <button
                    key={t.id}
                    type="button"
                    onClick={() => onSelectTask(t.id)}
                    className="w-full text-left rounded-lg border border-slate-100 px-2.5 py-1.5 text-xs hover:bg-slate-50 flex items-center justify-between gap-2"
                  >
                    <span className="truncate">
                      <span className="font-mono text-[#5278D8] mr-1.5">{t.taskCode}</span>
                      {t.title}
                    </span>
                    <span className="text-[10px] text-slate-500 shrink-0">
                      {STATUS_META[t.status].label}
                    </span>
                  </button>
                ))}
                {memberTasks.length === 0 && (
                  <p className="text-xs text-slate-400">No assigned checklist tasks yet.</p>
                )}
              </div>
            </Card>
          );
        })}
      </div>

      {/* Unassigned Queue */}
      <Card className="p-5 space-y-3">
        <div className="flex items-center justify-between">
          <div className="flex items-center gap-2">
            <UserPlus className="h-4 w-4 text-[#8668D5]" />
            <h3 className="font-display text-base font-semibold text-[#172033]">
              Unassigned Active Queue ({unassignedTasks.length})
            </h3>
          </div>
          <span className="text-xs text-slate-500">
            Showing top 20 open unassigned controls
          </span>
        </div>
        <div className="divide-y divide-slate-100">
          {unassignedTasks.slice(0, 20).map((task) => (
            <div
              key={task.id}
              className="py-2.5 flex flex-wrap items-center justify-between gap-3"
            >
              <button
                type="button"
                onClick={() => onSelectTask(task.id)}
                className="text-left text-sm hover:text-[#5278D8]"
              >
                <span className="font-mono text-xs font-semibold text-[#5278D8] mr-2">
                  {task.taskCode}
                </span>
                <span className="font-medium text-[#172033]">{task.title}</span>
                <span className="ml-2 text-xs text-slate-500">
                  (Phase {task.phaseNumber})
                </span>
              </button>
              {canManage && (
                <Select
                  aria-label={`Assign ${task.taskCode}`}
                  disabled={busyTaskId === task.id}
                  value=""
                  onChange={(e) => reassignTask(task.id, e.target.value)}
                  className="max-w-[210px] text-xs"
                >
                  <option value="">Assign owner...</option>
                  {dashboard.assignableMembers.map((m) => (
                    <option key={m.id} value={m.id}>
                      {m.fullName}
                    </option>
                  ))}
                </Select>
              )}
            </div>
          ))}
        </div>
      </Card>
    </div>
  );
}
