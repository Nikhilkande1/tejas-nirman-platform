export interface CostVarianceSummary {
  projectId: string;
  projectCode: string;
  projectName: string;
  totalBudget: number;
  estimatedBoqValue: number;
  committedPoValue: number;
  approvedRaBillsNet: number;
  totalWagesIncurred: number;
  actualSpend: number;
  budgetVariance: number;
  overallWbsProgressPercent: number;
  openQualitySnagsCount: number;
  openSafetyCount: number;
  approvedDrawingsCount: number;
}

export interface LandRecordView {
  id: string;
  projectId: string;
  surveyNumber: string;
  plotAreaSqYards: number;
  facing: string;
  zoningType: string;
  fsiAllowed: number;
  setbackFrontM: number;
  setbackSidesM: number;
  roadWidthFt: number;
  borewellDepthFt: number | null;
  waterSourceStatus: string;
  powerConnectionStatus: string;
  drainageStatus: string;
  floodZoneStatus: string;
  soilType: string;
  bearingCapacityKpa: number;
  vastuComplianceNotes: string | null;
  legalTitleStatus: "PENDING" | "VERIFIED" | "FLAGGED";
  permitAuthority: string;
  permitNumber: string | null;
  permitStatus: "DRAFT" | "SUBMITTED" | "APPROVED" | "EXPIRED";
  createdAt: string;
  updatedAt: string;
}

export interface DrawingView {
  id: string;
  projectId: string;
  drawingNumber: string;
  discipline: "ARCHITECTURAL" | "STRUCTURAL" | "MEP" | "HVAC" | "FIRE_SAFETY" | "PLUMBING" | "LANDSCAPE";
  title: string;
  revisionCode: string;
  status: "DRAFT" | "ISSUED_FOR_REVIEW" | "APPROVED_FOR_CONSTRUCTION" | "SUPERSEDED";
  scaleSpec: string;
  engineerName: string;
  engineerLicenseNo: string | null;
  fileReference: string | null;
  reviewNotes: string | null;
  approvedByUserId: string | null;
  approvedAt: string | null;
  createdAt: string;
  updatedAt: string;
}

export interface WbsTaskView {
  id: string;
  projectId: string;
  wbsCode: string;
  stageName: string;
  title: string;
  discipline: string;
  status: "NOT_STARTED" | "IN_PROGRESS" | "DELAYED" | "COMPLETED" | "ON_HOLD";
  plannedStartDate: string;
  plannedEndDate: string;
  actualStartDate: string | null;
  actualEndDate: string | null;
  progressPercent: number;
  assignedContractorName: string | null;
  delayReason: string | null;
  sortOrder: number;
}

export interface DailyLogView {
  id: string;
  projectId: string;
  wbsTaskId: string | null;
  logDate: string;
  weatherCondition: string;
  materialName: string | null;
  consumedQty: number;
  uom: string | null;
  workDoneSummary: string;
  delayHours: number;
  delayCause: string | null;
  loggedByName: string;
  createdAt: string;
}

export interface RaBillView {
  id: string;
  projectId: string;
  billNumber: string;
  mbBookRef: string;
  contractorName: string;
  workPackage: string;
  periodFrom: string;
  periodTo: string;
  measuredQty: number;
  uom: string;
  unitRate: number;
  grossAmount: number;
  retentionPct: number;
  retentionAmount: number;
  tdsPct: number;
  tdsAmount: number;
  netPayableAmount: number;
  status: "DRAFT" | "CERTIFIED_BY_QS" | "APPROVED_FOR_PAYMENT" | "PAID" | "REJECTED";
  certifiedByName: string | null;
  remarks: string | null;
  createdAt: string;
}

export interface WorkforceLogView {
  id: string;
  projectId: string;
  logDate: string;
  tradeRole: "MASON" | "BAR_BENDER" | "CARPENTER" | "ELECTRICIAN" | "PLUMBER" | "PAINTER" | "HELPER" | "SUPERVISOR";
  workerCount: number;
  shiftHours: number;
  dailyWageRate: number;
  totalWageCost: number;
  contractorName: string;
  ppeComplianceOk: boolean;
}

export interface SafetyRecordView {
  id: string;
  projectId: string;
  recordType: "TOOLBOX_TALK" | "PPE_AUDIT" | "EQUIPMENT_INSPECTION" | "INCIDENT_REPORT";
  title: string;
  severity: "LOW" | "MEDIUM" | "HIGH" | "CRITICAL";
  status: "OPEN" | "MITIGATED" | "CLOSED";
  checklistScore: number;
  emergencyContact: string | null;
  reportedByName: string;
  recordedAt: string;
}

export interface QualityInspectionView {
  id: string;
  projectId: string;
  inspectionType: "SLAB_CHECK" | "CUBE_TEST" | "PLUMBING_PRESSURE" | "ELECTRICAL_MEGGER" | "SNAG_LIST" | "FINAL_HANDOVER";
  locationZone: string;
  title: string;
  status: "OPEN" | "IN_RECTIFICATION" | "PASSED" | "FAILED";
  defectSeverity: "MINOR" | "MAJOR" | "CRITICAL";
  inspectorName: string;
  notes: string | null;
  rectifiedAt: string | null;
  createdAt: string;
}

export interface ContractView {
  id: string;
  projectId: string;
  contractNumber: string;
  contractType: "BUILDER_AGREEMENT" | "CONTRACTOR_WORK_ORDER" | "SUPPLIER_RATE_CONTRACT" | "ARCHITECT_ENGAGEMENT" | "LAND_OWNERSHIP_DEED";
  counterpartyName: string;
  contractValue: number;
  creditDays: number;
  startDate: string;
  endDate: string;
  esignStatus: "PENDING" | "SENT_FOR_SIGN" | "SIGNED";
  status: "ACTIVE" | "EXPIRING_SOON" | "EXPIRED" | "TERMINATED";
  documentSummary: string | null;
  createdAt: string;
}

export interface ProjectExecutionOverview {
  summary: CostVarianceSummary;
  landRecords: LandRecordView[];
  drawings: DrawingView[];
  wbsTasks: WbsTaskView[];
  dailyLogs: DailyLogView[];
  raBills: RaBillView[];
  workforceLogs: WorkforceLogView[];
  safetyRecords: SafetyRecordView[];
  qualityInspections: QualityInspectionView[];
  contracts: ContractView[];
}
