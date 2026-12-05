"use client";

import React, { useEffect, useState } from "react";
import {
  AlertTriangle,
  CheckSquare,
  Download,
  GitBranch,
  MessageSquare,
  Paperclip,
  Plus,
  ShieldAlert,
  Trash2,
  X
} from "lucide-react";
import type {
  DocumentSummary,
  ImplTaskDetail,
  ImplTaskSummary,
  ImplUserRef,
  TaskPriority,
  TaskStatus
} from "@tejas-nirman/contracts";
import { Alert, Badge, Button, Input, Label, Select } from "@tejas-nirman/ui";
import { ApiClientError, apiRequest, uploadMultipart } from "@/lib/api-client";

interface TaskDetailDrawerProps {
  orgId: string;
  taskId: string | null;
  canManage: boolean;
  canOverride: boolean;
  allTasks: ImplTaskSummary[];
  members: ImplUserRef[];
  onClose: () => void;
  onChanged: () => Promise<void>;
}

export function TaskDetailDrawer({
  orgId,
  taskId,
  canManage,
  canOverride,
  allTasks,
  members,
  onClose,
  onChanged
}: TaskDetailDrawerProps) {
  const [detail, setDetail] = useState<ImplTaskDetail | null>(null);
  const [loading, setLoading] = useState(false);
  const [err, setErr] = useState<string | null>(null);
  const [msg, setMsg] = useState<string | null>(null);

  const [title, setTitle] = useState("");
  const [description, setDescription] = useState("");
  const [priority, setPriority] = useState<TaskPriority>("MEDIUM");
  const [status, setStatus] = useState<TaskStatus>("NOT_STARTED");
  const [dueDate, setDueDate] = useState("");
  const [actualHours, setActualHours] = useState("0");
  const [completionNotes, setCompletionNotes] = useState("");
  const [overrideReason, setOverrideReason] = useState("");
  const [assigneeId, setAssigneeId] = useState("");
  const [commentBody, setCommentBody] = useState("");
  const [newCriterion, setNewCriterion] = useState("");
  const [depTaskId, setDepTaskId] = useState("");
  const [busy, setBusy] = useState(false);

  const loadDetail = async (id: string) => {
    setLoading(true);
    setErr(null);
    try {
      const res = await apiRequest<ImplTaskDetail>(`/orgs/${orgId}/project-control/tasks/${id}`);
      const d = res.data;
      setDetail(d);
      setTitle(d.task.title);
      setDescription(d.task.description);
      setPriority(d.task.priority);
      setStatus(d.task.status);
      setDueDate(d.task.dueDate ?? "");
      setActualHours(String(d.task.actualHours ?? 0));
      setCompletionNotes(d.task.completionNotes ?? "");
      setOverrideReason(d.task.overrideReason ?? "");
      setAssigneeId(d.task.assignees[0]?.id ?? "");
    } catch (e) {
      setErr(e instanceof ApiClientError ? e.message : "Failed to load task details.");
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    if (taskId) {
      setMsg(null);
      void loadDetail(taskId);
    } else {
      setDetail(null);
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [taskId]);

  if (!taskId) return null;

  const handleSaveTask = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!canManage) return;
    setBusy(true);
    setErr(null);
    setMsg(null);
    try {
      const res = await apiRequest<ImplTaskDetail>(`/orgs/${orgId}/project-control/tasks/${taskId}`, {
        method: "PATCH",
        body: JSON.stringify({
          title,
          description,
          priority,
          status,
          dueDate: dueDate || null,
          actualHours: Number(actualHours) || 0,
          completionNotes,
          overrideReason: overrideReason.trim() || null,
          assigneeUserIds: assigneeId ? [assigneeId] : []
        })
      });
      setDetail(res.data);
      setMsg("Task saved to PostgreSQL.");
      await onChanged();
    } catch (e) {
      setErr(e instanceof ApiClientError ? e.message : "Failed to save task update.");
    } finally {
      setBusy(false);
    }
  };

  const handleAddComment = async () => {
    if (!commentBody.trim() || !canManage) return;
    setBusy(true);
    setErr(null);
    try {
      const res = await apiRequest<ImplTaskDetail>(`/orgs/${orgId}/project-control/tasks/${taskId}/comments`, {
        method: "POST",
        body: JSON.stringify({ body: commentBody })
      });
      setDetail(res.data);
      setCommentBody("");
      await onChanged();
    } catch (e) {
      setErr(e instanceof ApiClientError ? e.message : "Unable to add comment.");
    } finally {
      setBusy(false);
    }
  };

  const handleToggleCriterion = async (criterionId: string, nextCompleted: boolean) => {
    if (!canManage) return;
    setErr(null);
    try {
      const res = await apiRequest<ImplTaskDetail>(
        `/orgs/${orgId}/project-control/tasks/${taskId}/checklist/${criterionId}`,
        { method: "PATCH", body: JSON.stringify({ completed: nextCompleted }) }
      );
      setDetail(res.data);
      await onChanged();
    } catch (e) {
      setErr(e instanceof ApiClientError ? e.message : "Failed to update criterion.");
    }
  };

  const handleAddCriterion = async () => {
    if (newCriterion.trim().length < 2 || !canManage) return;
    setErr(null);
    try {
      const res = await apiRequest<ImplTaskDetail>(
        `/orgs/${orgId}/project-control/tasks/${taskId}/checklist`,
        { method: "POST", body: JSON.stringify({ label: newCriterion }) }
      );
      setDetail(res.data);
      setNewCriterion("");
      await onChanged();
    } catch (e) {
      setErr(e instanceof ApiClientError ? e.message : "Failed to add criterion.");
    }
  };

  const handleAddDependency = async () => {
    if (!depTaskId || !canManage) return;
    setErr(null);
    try {
      const res = await apiRequest<ImplTaskDetail>(
        `/orgs/${orgId}/project-control/tasks/${taskId}/dependencies`,
        { method: "POST", body: JSON.stringify({ dependsOnTaskId: depTaskId }) }
      );
      setDetail(res.data);
      setDepTaskId("");
      await onChanged();
    } catch (e) {
      setErr(e instanceof ApiClientError ? e.message : "Failed to add dependency.");
    }
  };

  const handleRemoveDependency = async (dependsOnTaskId: string) => {
    if (!canManage) return;
    setErr(null);
    try {
      const res = await apiRequest<ImplTaskDetail>(
        `/orgs/${orgId}/project-control/tasks/${taskId}/dependencies/${dependsOnTaskId}`,
        { method: "DELETE" }
      );
      setDetail(res.data);
      await onChanged();
    } catch (e) {
      setErr(e instanceof ApiClientError ? e.message : "Failed to remove dependency.");
    }
  };

  const handleUploadEvidence = async (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (!file || !canManage) return;
    setBusy(true);
    setErr(null);
    try {
      const form = new FormData();
      form.append("file", file);
      form.append("organizationId", orgId);
      form.append("visibility", "ORG");
      const docRes = await uploadMultipart<DocumentSummary>("/documents", form);
      const attRes = await apiRequest<ImplTaskDetail>(
        `/orgs/${orgId}/project-control/tasks/${taskId}/attachments`,
        {
          method: "POST",
          body: JSON.stringify({ fileId: docRes.data.id, caption: file.name })
        }
      );
      setDetail(attRes.data);
      setMsg(`Attached ${file.name}.`);
      await onChanged();
    } catch (ex) {
      setErr(ex instanceof ApiClientError ? ex.message : "Evidence upload failed (PDF/PNG/JPEG <= 10MB).");
    } finally {
      setBusy(false);
    }
  };

  return (
    <div className="fixed inset-0 z-50 flex justify-end bg-slate-900/35 backdrop-blur-xs">
      <div className="flex h-full w-full max-w-2xl flex-col bg-white shadow-2xl">
        <div className="flex items-center justify-between border-b border-slate-200 px-6 py-4">
          <div>
            <div className="flex items-center gap-2">
              <span className="font-mono text-xs font-bold text-[#5278D8]">
                {detail?.task.taskCode ?? "Loading..."}
              </span>
              {detail && <Badge tone="lavender">{detail.task.moduleName}</Badge>}
              {detail?.task.overdue && <Badge tone="rose">OVERDUE</Badge>}
            </div>
            <h2 className="font-display text-lg font-bold text-[#172033] mt-0.5">
              {detail?.task.title ?? "Task Inspector"}
            </h2>
          </div>
          <button
            type="button"
            aria-label="Close drawer"
            onClick={onClose}
            className="rounded-lg p-1.5 text-[#64748B] hover:bg-slate-100"
          >
            <X className="h-5 w-5" />
          </button>
        </div>

        <div className="flex-1 overflow-y-auto p-6 space-y-6">
          {err && <Alert tone="error">{err}</Alert>}
          {msg && <Alert tone="success">{msg}</Alert>}
          {loading || !detail ? (
            <div className="text-sm text-[#64748B]">Loading task details from PostgreSQL...</div>
          ) : (
            <>
              <form onSubmit={handleSaveTask} className="space-y-4">
                <div>
                  <Label htmlFor="drawer-title">Task Title</Label>
                  <Input
                    id="drawer-title"
                    value={title}
                    disabled={!canManage}
                    onChange={(e) => setTitle(e.target.value)}
                    required
                  />
                </div>
                <div>
                  <Label htmlFor="drawer-desc">Description</Label>
                  <textarea
                    id="drawer-desc"
                    rows={3}
                    disabled={!canManage}
                    value={description}
                    onChange={(e) => setDescription(e.target.value)}
                    className="w-full rounded-xl border border-slate-200 px-3 py-2 text-sm text-[#172033]"
                  />
                </div>
                <div className="grid grid-cols-2 sm:grid-cols-4 gap-3">
                  <div>
                    <Label htmlFor="drawer-status">Status</Label>
                    <Select
                      id="drawer-status"
                      disabled={!canManage}
                      value={status}
                      onChange={(e) => setStatus(e.target.value as TaskStatus)}
                    >
                      <option value="NOT_STARTED">Not Started</option>
                      <option value="IN_PROGRESS">In Progress</option>
                      <option value="BLOCKED">Blocked</option>
                      <option value="IN_REVIEW">In Review</option>
                      <option value="COMPLETED">Completed</option>
                    </Select>
                  </div>
                  <div>
                    <Label htmlFor="drawer-priority">Priority</Label>
                    <Select
                      id="drawer-priority"
                      disabled={!canManage}
                      value={priority}
                      onChange={(e) => setPriority(e.target.value as TaskPriority)}
                    >
                      <option value="CRITICAL">Critical</option>
                      <option value="HIGH">High</option>
                      <option value="MEDIUM">Medium</option>
                      <option value="LOW">Low</option>
                    </Select>
                  </div>
                  <div>
                    <Label htmlFor="drawer-due">Due Date</Label>
                    <Input
                      id="drawer-due"
                      type="date"
                      disabled={!canManage}
                      value={dueDate}
                      onChange={(e) => setDueDate(e.target.value)}
                    />
                  </div>
                  <div>
                    <Label htmlFor="drawer-hours">Actual Hrs</Label>
                    <Input
                      id="drawer-hours"
                      type="number"
                      step="0.5"
                      disabled={!canManage}
                      value={actualHours}
                      onChange={(e) => setActualHours(e.target.value)}
                    />
                  </div>
                </div>

                <div>
                  <Label htmlFor="drawer-assignee">Assigned Owner</Label>
                  <Select
                    id="drawer-assignee"
                    disabled={!canManage}
                    value={assigneeId}
                    onChange={(e) => setAssigneeId(e.target.value)}
                  >
                    <option value="">-- Unassigned --</option>
                    {members.map((m) => (
                      <option key={m.id} value={m.id}>
                        {m.fullName} ({m.email})
                      </option>
                    ))}
                  </Select>
                </div>

                <div>
                  <Label htmlFor="drawer-notes">Completion / Progress Notes</Label>
                  <textarea
                    id="drawer-notes"
                    rows={2}
                    disabled={!canManage}
                    value={completionNotes}
                    onChange={(e) => setCompletionNotes(e.target.value)}
                    placeholder="Record verification summary, commit link, or review notes..."
                    className="w-full rounded-xl border border-slate-200 px-3 py-2 text-sm text-[#172033]"
                  />
                </div>

                {(detail.task.hasIncompleteDependencies ||
                  detail.checklistItems.some((c) => !c.completed) ||
                  detail.task.evidenceRequired) && (
                  <div className="rounded-xl border border-amber-200 bg-[#FFF2E6] p-3 space-y-2 text-xs text-amber-900">
                    <div className="flex items-center gap-1.5 font-semibold">
                      <ShieldAlert className="h-4 w-4" />
                      Completion Gate Checks Active
                    </div>
                    <p>
                      Complete all dependencies and acceptance criteria before marking COMPLETED
                      {canOverride
                        ? ", or enter an explicit Founder/Owner override justification below."
                        : "."}
                    </p>
                    {canOverride && (
                      <Input
                        aria-label="Owner Override Reason"
                        value={overrideReason}
                        onChange={(e) => setOverrideReason(e.target.value)}
                        placeholder="Explicit owner override reason (optional)..."
                      />
                    )}
                  </div>
                )}

                {canManage && (
                  <Button type="submit" loading={busy}>
                    Save Task Changes
                  </Button>
                )}
              </form>

              {/* Acceptance Criteria Checklist */}
              <div className="border-t border-slate-100 pt-4 space-y-2.5">
                <div className="flex items-center gap-1.5 text-sm font-bold text-[#172033]">
                  <CheckSquare className="h-4 w-4 text-[#5278D8]" />
                  Acceptance Criteria ({detail.checklistItems.filter((i) => i.completed).length}/
                  {detail.checklistItems.length})
                </div>
                <div className="space-y-1.5">
                  {detail.checklistItems.map((c) => (
                    <label
                      key={c.id}
                      className="flex items-center gap-2 rounded-lg border border-slate-100 bg-[#F8FAFC] px-3 py-2 text-xs"
                    >
                      <input
                        type="checkbox"
                        disabled={!canManage}
                        checked={c.completed}
                        onChange={(e) => void handleToggleCriterion(c.id, e.target.checked)}
                      />
                      <span className={c.completed ? "line-through text-[#64748B]" : "text-[#172033]"}>
                        {c.label}
                      </span>
                    </label>
                  ))}
                </div>
                {canManage && (
                  <div className="flex gap-2">
                    <Input
                      value={newCriterion}
                      onChange={(e) => setNewCriterion(e.target.value)}
                      placeholder="Add acceptance criterion..."
                    />
                    <Button type="button" size="sm" variant="outline" onClick={() => void handleAddCriterion()}>
                      <Plus className="h-3.5 w-3.5" /> Add
                    </Button>
                  </div>
                )}
              </div>

              {/* Dependencies */}
              <div className="border-t border-slate-100 pt-4 space-y-2.5">
                <div className="flex items-center gap-1.5 text-sm font-bold text-[#172033]">
                  <GitBranch className="h-4 w-4 text-[#8668D5]" />
                  Task Dependencies ({detail.dependencies.length})
                </div>
                {detail.dependencies.map((d) => (
                  <div
                    key={d.id}
                    className="flex items-center justify-between rounded-lg border border-slate-200 bg-[#F8FAFC] px-3 py-2 text-xs"
                  >
                    <div>
                      <span className="font-mono font-semibold text-[#5278D8]">{d.taskCode}</span>{" "}
                      <span>{d.title}</span>{" "}
                      <Badge tone={d.status === "COMPLETED" ? "sage" : "peach"}>{d.status}</Badge>
                    </div>
                    {canManage && (
                      <button
                        type="button"
                        onClick={() => void handleRemoveDependency(d.dependsOnTaskId)}
                        className="text-rose-600 hover:text-rose-800"
                      >
                        <Trash2 className="h-3.5 w-3.5" />
                      </button>
                    )}
                  </div>
                ))}
                {canManage && (
                  <div className="flex gap-2">
                    <Select value={depTaskId} onChange={(e) => setDepTaskId(e.target.value)}>
                      <option value="">-- Link upstream dependency task --</option>
                      {allTasks
                        .filter((t) => t.id !== detail.task.id)
                        .slice(0, 60)
                        .map((t) => (
                          <option key={t.id} value={t.id}>
                            {t.taskCode} — {t.title}
                          </option>
                        ))}
                    </Select>
                    <Button type="button" size="sm" variant="outline" onClick={() => void handleAddDependency()}>
                      Link
                    </Button>
                  </div>
                )}
              </div>

              {/* Evidence Attachments */}
              <div className="border-t border-slate-100 pt-4 space-y-2.5">
                <div className="flex items-center justify-between">
                  <span className="flex items-center gap-1.5 text-sm font-bold text-[#172033]">
                    <Paperclip className="h-4 w-4 text-[#5278D8]" />
                    Evidence & Documents ({detail.attachments.length})
                  </span>
                  {canManage && (
                    <label className="cursor-pointer rounded-lg border border-[#5278D8] px-2.5 py-1 text-xs font-medium text-[#5278D8] hover:bg-[#F0F5FF]">
                      Upload PDF / Image
                      <input type="file" accept=".pdf,.png,.jpg,.jpeg,.webp" className="hidden" onChange={handleUploadEvidence} />
                    </label>
                  )}
                </div>
                {detail.attachments.map((att) => (
                  <div
                    key={att.id}
                    className="flex items-center justify-between rounded-lg border border-slate-200 px-3 py-2 text-xs"
                  >
                    <span>
                      {att.filename} ({Math.max(1, Math.round(att.byteSize / 1024))} KB)
                    </span>
                    <a
                      href={`/api/v1/documents/${att.fileId}/download`}
                      className="inline-flex items-center gap-1 font-medium text-[#5278D8] hover:underline"
                    >
                      <Download className="h-3.5 w-3.5" /> Download
                    </a>
                  </div>
                ))}
              </div>

              {/* Comments */}
              <div className="border-t border-slate-100 pt-4 space-y-2.5">
                <div className="flex items-center gap-1.5 text-sm font-bold text-[#172033]">
                  <MessageSquare className="h-4 w-4 text-[#5278D8]" />
                  Task Comments ({detail.comments.length})
                </div>
                {canManage && (
                  <div className="flex gap-2">
                    <Input
                      value={commentBody}
                      onChange={(e) => setCommentBody(e.target.value)}
                      placeholder="Post update, review comment, or blocker note..."
                    />
                    <Button type="button" size="sm" onClick={() => void handleAddComment()}>
                      Post
                    </Button>
                  </div>
                )}
                <div className="space-y-2">
                  {detail.comments.map((cm) => (
                    <div key={cm.id} className="rounded-xl bg-[#F8FAFC] p-3 text-xs">
                      <div className="flex justify-between font-medium text-[#172033]">
                        <span>{cm.authorName}</span>
                        <span className="text-[10px] text-[#64748B]">
                          {new Date(cm.createdAt).toLocaleString()}
                        </span>
                      </div>
                      <p className="mt-1 text-[#475569]">{cm.body}</p>
                    </div>
                  ))}
                </div>
              </div>

              {detail.task.completedAt && (
                <div className="flex items-center gap-2 rounded-xl bg-[#EAF6EE] px-3 py-2 text-xs text-emerald-900">
                  <AlertTriangle className="h-4 w-4 shrink-0" />
                  Completed at {new Date(detail.task.completedAt).toLocaleString()}
                  {detail.task.overrideReason ? ` (Override: ${detail.task.overrideReason})` : ""}
                </div>
              )}
            </>
          )}
        </div>
      </div>
    </div>
  );
}
