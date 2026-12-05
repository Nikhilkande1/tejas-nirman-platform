"use client";

import React from "react";
import {
  AlertOctagon,
  AlertTriangle,
  CalendarClock,
  CheckCircle2,
  Clock,
  Flag,
  Layers,
  ListChecks
} from "lucide-react";
import type {
  ImplTaskSummary,
  ProjectControlDashboardView
} from "@tejas-nirman/contracts";
import { Badge, Card } from "@tejas-nirman/ui";

const STATUS_BAR_COLORS: Record<string, { label: string; bar: string; badge: string }> = {
  COMPLETED: { label: "Completed", bar: "bg-emerald-500", badge: "bg-[#EAF6EE] text-emerald-800" },
  IN_PROGRESS: { label: "In Progress", bar: "bg-[#5278D8]", badge: "bg-[#F0F5FF] text-[#3556B8]" },
  IN_REVIEW: { label: "In Review", bar: "bg-[#8668D5]", badge: "bg-[#F2EDFF] text-[#5B3EB0]" },
  BLOCKED: { label: "Blocked", bar: "bg-rose-500", badge: "bg-[#FCEEF2] text-rose-800" },
  NOT_STARTED: { label: "Not Started", bar: "bg-slate-300", badge: "bg-slate-100 text-slate-700" }
};

export function OverviewView({
  dashboard,
  tasks,
  onSelectTask,
  onJumpToTab
}: {
  dashboard: ProjectControlDashboardView;
  tasks: ImplTaskSummary[];
  onSelectTask: (taskId: string) => void;
  onJumpToTab: (tab: string) => void;
}) {
  const upcomingDeadlines = tasks
    .filter((t) => t.status !== "COMPLETED" && t.dueDate)
    .sort((a, b) => (a.dueDate ?? "").localeCompare(b.dueDate ?? ""))
    .slice(0, 6);

  const openBlockers = dashboard.blockers.filter((b) => b.status !== "RESOLVED");

  return (
    <div className="space-y-6">
      {/* KPI Cards Grid */}
      <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
        <Card tone="sky" className="p-4 space-y-2">
          <div className="flex items-center justify-between text-xs font-medium text-[#3556B8]">
            <span>Overall Completion</span>
            <ListChecks className="h-4 w-4" />
          </div>
          <div className="font-display text-3xl font-bold text-[#172033]">
            {dashboard.overallCompletionPercent}%
          </div>
          <div className="h-2 w-full rounded-full bg-white/80 overflow-hidden">
            <div
              className="h-full rounded-full bg-[#5278D8] transition-all"
              style={{ width: `${dashboard.overallCompletionPercent}%` }}
            />
          </div>
          <p className="text-xs text-[#64748B]">
            {dashboard.completedTasks} of {dashboard.totalTasks} checklist tasks done
          </p>
        </Card>

        <Card tone="lavender" className="p-4 space-y-1.5">
          <div className="flex items-center justify-between text-xs font-medium text-[#5B3EB0]">
            <span>Active Workflow & Phase</span>
            <Layers className="h-4 w-4" />
          </div>
          <div className="font-display text-sm font-bold text-[#172033] line-clamp-1">
            {dashboard.currentPhaseName}
          </div>
          <div className="grid grid-cols-3 gap-2 pt-1 text-center text-xs">
            <div className="rounded-lg bg-white/80 p-1.5">
              <div className="font-bold text-[#172033]">{dashboard.inProgressTasks}</div>
              <div className="text-[10px] text-[#64748B]">In Progress</div>
            </div>
            <div className="rounded-lg bg-white/80 p-1.5">
              <div className="font-bold text-[#172033]">{dashboard.inReviewTasks}</div>
              <div className="text-[10px] text-[#64748B]">In Review</div>
            </div>
            <div className="rounded-lg bg-white/80 p-1.5">
              <div className="font-bold text-[#172033]">{dashboard.notStartedTasks}</div>
              <div className="text-[10px] text-[#64748B]">Not Started</div>
            </div>
          </div>
        </Card>

        <Card tone="rose" className="p-4 space-y-1.5">
          <div className="flex items-center justify-between text-xs font-medium text-rose-800">
            <span>Blocked & Overdue Alerts</span>
            <AlertOctagon className="h-4 w-4" />
          </div>
          <div className="flex items-baseline gap-4 pt-1">
            <div>
              <span className="font-display text-2xl font-bold text-rose-800">
                {dashboard.blockedTasks}
              </span>
              <span className="ml-1 text-xs text-rose-700">Blocked</span>
            </div>
            <div>
              <span className="font-display text-2xl font-bold text-amber-800">
                {dashboard.overdueTasks}
              </span>
              <span className="ml-1 text-xs text-amber-700">Overdue</span>
            </div>
          </div>
          <p className="text-xs text-[#64748B]">
            {dashboard.openBlockersCount} open blocker(s) · {dashboard.criticalTasks} critical remaining
          </p>
        </Card>

        <Card tone="sage" className="p-4 space-y-1.5">
          <div className="flex items-center justify-between text-xs font-medium text-emerald-800">
            <span>Next Milestone</span>
            <Flag className="h-4 w-4" />
          </div>
          {dashboard.nextMilestone ? (
            <>
              <div className="font-display text-sm font-bold text-[#172033] line-clamp-2">
                {dashboard.nextMilestone.title}
              </div>
              <div className="flex items-center justify-between text-xs text-[#64748B] pt-1">
                <span>Due {dashboard.nextMilestone.dueDate}</span>
                <Badge tone="sage">{dashboard.nextMilestone.status}</Badge>
              </div>
            </>
          ) : (
            <p className="text-xs text-[#64748B]">All milestones achieved</p>
          )}
        </Card>
      </div>

      {/* Charts Row: Phase-Wise Completion + Task Status Distribution */}
      <div className="grid gap-6 lg:grid-cols-12">
        <Card tone="white" className="lg:col-span-7 p-5 space-y-4">
          <div className="flex items-center justify-between">
            <div>
              <h2 className="font-display text-base font-bold text-[#172033]">
                Phase-Wise Completion Progress
              </h2>
              <p className="text-xs text-[#64748B]">
                Calculated dynamically from persisted tasks in PostgreSQL
              </p>
            </div>
            <button
              type="button"
              onClick={() => onJumpToTab("phases")}
              className="text-xs font-medium text-[#5278D8] hover:underline"
            >
              View Phases →
            </button>
          </div>
          <div className="space-y-3">
            {dashboard.phases.map((phase) => (
              <div key={phase.id} className="space-y-1">
                <div className="flex items-center justify-between text-xs">
                  <span className="font-medium text-[#172033] truncate pr-2">{phase.name}</span>
                  <span className="font-mono text-[#475569] shrink-0">
                    {phase.completedTasks}/{phase.totalTasks} ({phase.completionPercent}%)
                  </span>
                </div>
                <div className="h-2.5 w-full rounded-full bg-[#F1F5F9] overflow-hidden">
                  <div
                    className={`h-full rounded-full transition-all ${
                      phase.completionPercent === 100
                        ? "bg-emerald-500"
                        : phase.blockedTasks > 0
                          ? "bg-[#8668D5]"
                          : "bg-[#5278D8]"
                    }`}
                    style={{ width: `${phase.completionPercent}%` }}
                  />
                </div>
              </div>
            ))}
          </div>
        </Card>

        <Card tone="white" className="lg:col-span-5 p-5 space-y-4">
          <div>
            <h2 className="font-display text-base font-bold text-[#172033]">
              Task Status Distribution
            </h2>
            <p className="text-xs text-[#64748B]">Live breakdown across {dashboard.totalTasks} tasks</p>
          </div>
          <div className="space-y-3">
            {(["COMPLETED", "IN_PROGRESS", "IN_REVIEW", "BLOCKED", "NOT_STARTED"] as const).map((key) => {
              const count = dashboard.statusDistribution[key] ?? 0;
              const pct = dashboard.totalTasks > 0 ? Math.round((count * 100) / dashboard.totalTasks) : 0;
              const style = STATUS_BAR_COLORS[key]!;
              return (
                <div key={key} className="space-y-1">
                  <div className="flex items-center justify-between text-xs">
                    <span className={`rounded px-2 py-0.5 text-[11px] font-medium ${style.badge}`}>
                      {style.label}
                    </span>
                    <span className="font-mono text-[#475569]">
                      {count} ({pct}%)
                    </span>
                  </div>
                  <div className="h-2 w-full rounded-full bg-[#F1F5F9] overflow-hidden">
                    <div className={`h-full rounded-full ${style.bar}`} style={{ width: `${pct}%` }} />
                  </div>
                </div>
              );
            })}
          </div>
        </Card>
      </div>

      {/* Bottom Operational Lists: Open Blockers, Upcoming Deadlines, Recent Activity */}
      <div className="grid gap-6 lg:grid-cols-3">
        <Card tone="white" className="p-5 space-y-3">
          <div className="flex items-center justify-between">
            <h3 className="font-display text-sm font-bold text-[#172033]">Open Blockers</h3>
            <button
              type="button"
              onClick={() => onJumpToTab("blockers")}
              className="text-xs text-[#5278D8] hover:underline"
            >
              Manage
            </button>
          </div>
          {openBlockers.length === 0 ? (
            <p className="text-xs text-emerald-700">No active blockers.</p>
          ) : (
            <div className="space-y-2.5">
              {openBlockers.slice(0, 5).map((b) => (
                <div key={b.id} className="rounded-xl bg-[#FCEEF2]/60 p-3 text-xs space-y-1">
                  <div className="flex items-center justify-between gap-2">
                    <span className="font-semibold text-[#172033]">{b.title}</span>
                    <Badge tone="rose">{b.severity}</Badge>
                  </div>
                  <p className="text-[#64748B] line-clamp-2">{b.description}</p>
                </div>
              ))}
            </div>
          )}
        </Card>

        <Card tone="white" className="p-5 space-y-3">
          <div className="flex items-center justify-between">
            <h3 className="font-display text-sm font-bold text-[#172033]">Upcoming & Overdue Deadlines</h3>
            <CalendarClock className="h-4 w-4 text-[#5278D8]" />
          </div>
          <div className="space-y-2">
            {upcomingDeadlines.map((t) => (
              <button
                key={t.id}
                type="button"
                onClick={() => onSelectTask(t.id)}
                className="w-full rounded-xl border border-slate-100 bg-[#F8FAFC] p-2.5 text-left text-xs hover:border-[#5278D8]"
              >
                <div className="flex items-center justify-between gap-2">
                  <span className="font-mono font-semibold text-[#5278D8]">{t.taskCode}</span>
                  <span className={t.overdue ? "font-semibold text-rose-700" : "text-[#64748B]"}>
                    {t.overdue ? "OVERDUE · " : ""}
                    {t.dueDate}
                  </span>
                </div>
                <div className="font-medium text-[#172033] truncate mt-0.5">{t.title}</div>
              </button>
            ))}
          </div>
        </Card>

        <Card tone="white" className="p-5 space-y-3">
          <div className="flex items-center justify-between">
            <h3 className="font-display text-sm font-bold text-[#172033]">Recent Activity</h3>
            <button
              type="button"
              onClick={() => onJumpToTab("activity")}
              className="text-xs text-[#5278D8] hover:underline"
            >
              Full Log
            </button>
          </div>
          <div className="space-y-2 text-xs">
            {dashboard.recentActivity.slice(0, 6).map((act) => (
              <div key={act.id} className="border-b border-slate-100 pb-2 last:border-none">
                <div className="font-medium text-[#172033]">{act.summary}</div>
                <div className="flex justify-between text-[11px] text-[#64748B] mt-0.5">
                  <span>{act.actorEmail}</span>
                  <span>{new Date(act.createdAt).toLocaleTimeString([], { hour: "2-digit", minute: "2-digit" })}</span>
                </div>
              </div>
            ))}
          </div>
        </Card>
      </div>
    </div>
  );
}

export function PhasesDashboardView({
  dashboard,
  onFilterByPhase
}: {
  dashboard: ProjectControlDashboardView;
  onFilterByPhase: (phaseId: string) => void;
}) {
  return (
    <div className="grid gap-4 md:grid-cols-2">
      {dashboard.phases.map((p) => (
        <Card key={p.id} tone="white" className="p-5 space-y-3">
          <div className="flex items-start justify-between gap-2">
            <div>
              <div className="flex items-center gap-2">
                <Badge tone={p.completionPercent === 100 ? "sage" : "lavender"}>{p.code}</Badge>
                <h3 className="font-display text-base font-bold text-[#172033]">{p.name}</h3>
              </div>
              {p.description && <p className="text-xs text-[#64748B] mt-1">{p.description}</p>}
            </div>
            <span className="font-display text-xl font-bold text-[#5278D8]">
              {p.completionPercent}%
            </span>
          </div>

          <div className="h-2.5 w-full rounded-full bg-[#F1F5F9] overflow-hidden">
            <div
              className={`h-full rounded-full ${p.completionPercent === 100 ? "bg-emerald-500" : "bg-[#5278D8]"}`}
              style={{ width: `${p.completionPercent}%` }}
            />
          </div>

          <div className="grid grid-cols-4 gap-2 text-center text-xs">
            <div className="rounded-lg bg-[#F8FAFC] p-2">
              <div className="font-bold text-[#172033]">{p.totalTasks}</div>
              <div className="text-[10px] text-[#64748B]">Tasks</div>
            </div>
            <div className="rounded-lg bg-[#EAF6EE]/70 p-2">
              <div className="font-bold text-emerald-800">{p.completedTasks}</div>
              <div className="text-[10px] text-emerald-700">Done</div>
            </div>
            <div className="rounded-lg bg-[#FCEEF2]/70 p-2">
              <div className="font-bold text-rose-800">{p.blockedTasks}</div>
              <div className="text-[10px] text-rose-700">Blocked</div>
            </div>
            <div className="rounded-lg bg-[#FFF2E6]/70 p-2">
              <div className="font-bold text-amber-800">{p.criticalTasks}</div>
              <div className="text-[10px] text-amber-700">Critical</div>
            </div>
          </div>

          <div className="flex items-center justify-between pt-1 text-xs text-[#64748B]">
            <div className="flex items-center gap-3">
              <span className="inline-flex items-center gap-1">
                <CheckCircle2 className="h-3.5 w-3.5 text-[#5278D8]" /> Owner: {p.ownerName}
              </span>
              <span className="inline-flex items-center gap-1">
                <Clock className="h-3.5 w-3.5 text-[#8668D5]" /> Target: {p.targetDate ?? "TBD"}
              </span>
            </div>
            <button
              type="button"
              onClick={() => onFilterByPhase(p.id)}
              className="font-medium text-[#5278D8] hover:underline"
            >
              Open Checklist →
            </button>
          </div>
          {p.blockedTasks > 0 && (
            <div className="flex items-center gap-1.5 text-[11px] text-rose-700">
              <AlertTriangle className="h-3.5 w-3.5" />
              {p.blockedTasks} blocked task(s) requiring attention
            </div>
          )}
        </Card>
      ))}
    </div>
  );
}
