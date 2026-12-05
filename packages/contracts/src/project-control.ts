export type TaskPriority = "CRITICAL" | "HIGH" | "MEDIUM" | "LOW";
export type TaskStatus = "NOT_STARTED" | "IN_PROGRESS" | "BLOCKED" | "IN_REVIEW" | "COMPLETED";

export interface ImplUserRef {
  id: string;
  fullName: string;
  email: string;
}

export interface ImplPhaseSummary {
  id: string;
  phaseNumber: number;
  code: string;
  name: string;
  description: string | null;
  ownerUserId: string | null;
  ownerName: string;
  targetDate: string | null;
  totalTasks: number;
  completedTasks: number;
  blockedTasks: number;
  criticalTasks: number;
  completionPercent: number;
}

export interface ImplModuleSummary {
  id: string;
  code: string;
  name: string;
  description: string | null;
}

export interface ImplTaskSummary {
  id: string;
  phaseId: string;
  phaseNumber: number;
  phaseName: string;
  moduleId: string;
  moduleCode: string;
  moduleName: string;
  taskCode: string;
  title: string;
  description: string;
  priority: TaskPriority;
  status: TaskStatus;
  startDate: string | null;
  dueDate: string | null;
  estimatedHours: number;
  actualHours: number;
  evidenceRequired: boolean;
  overdue: boolean;
  hasIncompleteDependencies: boolean;
  criteriaTotal: number;
  criteriaCompleted: number;
  attachmentCount: number;
  completionNotes: string | null;
  overrideReason: string | null;
  completedAt: string | null;
  createdBy: string;
  updatedBy: string;
  updatedAt: string;
  assignees: ImplUserRef[];
  dependsOnTaskIds: string[];
  sprintIds: string[];
}

export interface ImplChecklistCriterion {
  id: string;
  label: string;
  completed: boolean;
  completedBy: string | null;
  completedAt: string | null;
  sortOrder: number;
}

export interface ImplDependencyRef {
  id: string;
  dependsOnTaskId: string;
  taskCode: string;
  title: string;
  status: string;
}

export interface ImplTaskComment {
  id: string;
  authorUserId: string;
  authorName: string;
  authorEmail: string;
  body: string;
  createdAt: string;
}

export interface ImplTaskAttachment {
  id: string;
  fileId: string;
  filename: string;
  contentType: string;
  byteSize: number;
  caption: string | null;
  uploadedBy: string;
  createdAt: string;
}

export interface ImplTaskDetail {
  task: ImplTaskSummary;
  checklistItems: ImplChecklistCriterion[];
  dependencies: ImplDependencyRef[];
  comments: ImplTaskComment[];
  attachments: ImplTaskAttachment[];
}

export interface ImplMilestone {
  id: string;
  phaseId: string;
  phaseNumber: number;
  phaseName: string;
  title: string;
  description: string | null;
  dueDate: string;
  status: string;
  ownerUserId: string | null;
  ownerName: string;
  achievedAt: string | null;
}

export interface ImplBlocker {
  id: string;
  taskId: string | null;
  taskCode: string | null;
  taskTitle: string | null;
  title: string;
  description: string;
  severity: TaskPriority;
  status: string;
  ownerUserId: string | null;
  ownerName: string;
  resolvedAt: string | null;
  createdAt: string;
}

export interface ImplRisk {
  id: string;
  phaseId: string | null;
  phaseName: string;
  title: string;
  description: string;
  likelihood: string;
  impact: string;
  mitigationPlan: string;
  status: string;
  ownerUserId: string | null;
  ownerName: string;
  createdAt: string;
}

export interface ImplSprint {
  id: string;
  name: string;
  goal: string | null;
  startDate: string;
  endDate: string;
  status: string;
  taskIds: string[];
}

export interface ImplTestResult {
  id: string;
  phaseId: string | null;
  phaseName: string;
  suiteName: string;
  testCategory: string;
  totalCases: number;
  passedCases: number;
  failedCases: number;
  pendingCases: number;
  coveragePercent: number;
  status: string;
  executedAt: string;
  notes: string | null;
}

export interface ImplReleaseGate {
  id: string;
  gateCode: string;
  title: string;
  category: string;
  status: string;
  approvedBy: string | null;
  approvedByName: string | null;
  approvedAt: string | null;
  notes: string | null;
  updatedAt: string;
}

export interface ImplActivityEvent {
  id: string;
  taskId: string | null;
  actorUserId: string;
  actorEmail: string;
  action: string;
  summary: string;
  createdAt: string;
}

export interface ImplProjectSummary {
  id: string;
  code: string;
  title: string;
  description: string | null;
  status: string;
  targetReleaseDate: string | null;
  ownerUserId: string;
  ownerName: string;
}

export interface ProjectControlDashboardView {
  project: ImplProjectSummary;
  overallCompletionPercent: number;
  totalTasks: number;
  completedTasks: number;
  inProgressTasks: number;
  notStartedTasks: number;
  blockedTasks: number;
  inReviewTasks: number;
  overdueTasks: number;
  criticalTasks: number;
  openBlockersCount: number;
  currentPhaseName: string;
  nextMilestone: ImplMilestone | null;
  statusDistribution: Record<string, number>;
  phases: ImplPhaseSummary[];
  modules: ImplModuleSummary[];
  assignableMembers: ImplUserRef[];
  milestones: ImplMilestone[];
  blockers: ImplBlocker[];
  risks: ImplRisk[];
  sprints: ImplSprint[];
  testResults: ImplTestResult[];
  releaseGates: ImplReleaseGate[];
  recentActivity: ImplActivityEvent[];
}
