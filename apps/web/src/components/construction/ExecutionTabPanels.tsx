"use client";

import React, { useState } from "react";
import type {
  ContractView,
  DailyLogView,
  DrawingView,
  LandRecordView,
  ProjectExecutionOverview,
  QualityInspectionView,
  RaBillView,
  WbsTaskView
} from "@tejas-nirman/contracts";
import { Badge, Button, Card, Input, Label, Select } from "@tejas-nirman/ui";

export type ExecutionTabId =
  | "wbs"
  | "daily-logs"
  | "land-drawings"
  | "ra-bills"
  | "workforce"
  | "quality"
  | "contracts";

interface PanelProps {
  overview: ProjectExecutionOverview;
  canManage: boolean;
  onPost: (path: string, body: unknown) => Promise<void>;
  isSubmitting: boolean;
}

export function WbsSchedulePanel({ overview, canManage, onPost, isSubmitting }: PanelProps) {
  const [wbsCode, setWbsCode] = useState("WBS-03");
  const [stageName, setStageName] = useState("First Floor Slab & Beams");
  const [title, setTitle] = useState("Centering, Reinforcement Binding & M25 Slab Pour");
  const [discipline, setDiscipline] = useState("RCC");
  const [plannedStartDate, setPlannedStartDate] = useState("2026-12-10");
  const [plannedEndDate, setPlannedEndDate] = useState("2026-12-28");
  const [contractor, setContractor] = useState("Sri Sai Civil Earthworks & RCC Contractors");

  const [progressDraft, setProgressDraft] = useState<Record<string, number>>({});
  const [delayDraft, setDelayDraft] = useState<Record<string, string>>({});

  return (
    <div className="grid gap-6 lg:grid-cols-12">
      <div className={canManage ? "lg:col-span-8 space-y-3" : "lg:col-span-12 space-y-3"}>
        {overview.wbsTasks.length === 0 ? (
          <Card className="p-6 text-sm text-[#64748B]">No WBS stages created for this project yet.</Card>
        ) : (
          overview.wbsTasks.map((t: WbsTaskView) => {
            const pct = progressDraft[t.id] ?? t.progressPercent;
            return (
              <Card key={t.id} className="p-4 space-y-2.5">
                <div className="flex flex-wrap items-center justify-between gap-2">
                  <div>
                    <span className="font-mono text-xs font-semibold text-[#5D7CE6]">{t.wbsCode}</span>
                    <span className="ml-2 text-xs text-[#64748B]">· {t.stageName} ({t.discipline})</span>
                    <h3 className="font-display text-base font-bold text-[#172033]">{t.title}</h3>
                  </div>
                  <Badge tone={t.status === "COMPLETED" ? "sage" : t.status === "DELAYED" ? "rose" : "sky"}>
                    {t.status} · {t.progressPercent}%
                  </Badge>
                </div>
                <div className="h-2 w-full rounded-full bg-slate-100 overflow-hidden">
                  <div className="h-full bg-[#5D7CE6] transition-all" style={{ width: `${t.progressPercent}%` }} />
                </div>
                <div className="flex flex-wrap gap-4 text-xs text-[#64748B]">
                  <span>Plan: {t.plannedStartDate} → {t.plannedEndDate}</span>
                  {t.assignedContractorName && <span>Contractor: <strong>{t.assignedContractorName}</strong></span>}
                  {t.delayReason && <span className="text-rose-600">Delay: {t.delayReason}</span>}
                </div>
                {canManage && (
                  <div className="flex flex-wrap items-center gap-2 pt-2 border-t border-slate-100">
                    <Input
                      type="number"
                      min={0}
                      max={100}
                      className="w-20 h-8 text-xs"
                      aria-label={`Progress % for ${t.wbsCode}`}
                      value={pct}
                      onChange={(e) => setProgressDraft((prev) => ({ ...prev, [t.id]: Number(e.target.value) }))}
                    />
                    <Input
                      placeholder="Delay note (optional)"
                      className="flex-1 min-w-[160px] h-8 text-xs"
                      value={delayDraft[t.id] ?? t.delayReason ?? ""}
                      onChange={(e) => setDelayDraft((prev) => ({ ...prev, [t.id]: e.target.value }))}
                    />
                    <Button
                      size="sm"
                      variant="outline"
                      disabled={isSubmitting}
                      onClick={() =>
                        void onPost(`/wbs-tasks/${t.id}/progress`, {
                          status: pct >= 100 ? "COMPLETED" : "IN_PROGRESS",
                          progressPercent: pct,
                          delayReason: delayDraft[t.id] ?? null
                        })
                      }
                    >
                      Save Progress
                    </Button>
                    <Button
                      size="sm"
                      variant="ghost"
                      disabled={isSubmitting}
                      onClick={() =>
                        void onPost(`/wbs-tasks/${t.id}/progress`, {
                          status: "DELAYED",
                          progressPercent: pct,
                          delayReason: delayDraft[t.id] || "Site dependency delay"
                        })
                      }
                    >
                      Flag Delay
                    </Button>
                  </div>
                )}
              </Card>
            );
          })
        )}
      </div>

      {canManage && (
        <Card tone="sky" className="lg:col-span-4 p-5 space-y-3 h-fit">
          <h3 className="font-display text-base font-bold text-[#172033]">Add Construction WBS Stage</h3>
          <div>
            <Label htmlFor="wbs-code">WBS Code</Label>
            <Input id="wbs-code" value={wbsCode} onChange={(e) => setWbsCode(e.target.value)} />
          </div>
          <div>
            <Label htmlFor="wbs-stage">Stage Name</Label>
            <Input id="wbs-stage" value={stageName} onChange={(e) => setStageName(e.target.value)} />
          </div>
          <div>
            <Label htmlFor="wbs-title">Activity Title</Label>
            <Input id="wbs-title" value={title} onChange={(e) => setTitle(e.target.value)} />
          </div>
          <div className="grid grid-cols-2 gap-2">
            <div>
              <Label htmlFor="wbs-disc">Discipline</Label>
              <Input id="wbs-disc" value={discipline} onChange={(e) => setDiscipline(e.target.value)} />
            </div>
            <div>
              <Label htmlFor="wbs-cont">Contractor</Label>
              <Input id="wbs-cont" value={contractor} onChange={(e) => setContractor(e.target.value)} />
            </div>
          </div>
          <div className="grid grid-cols-2 gap-2">
            <div>
              <Label htmlFor="wbs-start">Planned Start</Label>
              <Input id="wbs-start" type="date" value={plannedStartDate} onChange={(e) => setPlannedStartDate(e.target.value)} />
            </div>
            <div>
              <Label htmlFor="wbs-end">Planned End</Label>
              <Input id="wbs-end" type="date" value={plannedEndDate} onChange={(e) => setPlannedEndDate(e.target.value)} />
            </div>
          </div>
          <Button
            className="w-full"
            loading={isSubmitting}
            onClick={() =>
              void onPost("/wbs-tasks", {
                wbsCode,
                stageName,
                title,
                discipline,
                plannedStartDate,
                plannedEndDate,
                assignedContractorName: contractor,
                sortOrder: overview.wbsTasks.length + 1
              })
            }
          >
            Add WBS Stage
          </Button>
        </Card>
      )}
    </div>
  );
}

export function DailyLogsPanel({ overview, canManage, onPost, isSubmitting }: PanelProps) {
  const [logDate, setLogDate] = useState("2026-12-06");
  const [weatherCondition, setWeatherCondition] = useState("CLEAR");
  const [materialName, setMaterialName] = useState("Fe-550D TMT Steel 12mm");
  const [consumedQty, setConsumedQty] = useState("1.25");
  const [uom, setUom] = useState("TON");
  const [workDoneSummary, setWorkDoneSummary] = useState("Bound plinth & staircase starter bars across grids A2-D4.");
  const [delayHours, setDelayHours] = useState("0");

  return (
    <div className="grid gap-6 lg:grid-cols-12">
      <div className={canManage ? "lg:col-span-8 space-y-3" : "lg:col-span-12 space-y-3"}>
        {overview.dailyLogs.length === 0 ? (
          <Card className="p-6 text-sm text-[#64748B]">No daily progress or material consumption logs yet.</Card>
        ) : (
          overview.dailyLogs.map((log: DailyLogView) => (
            <Card key={log.id} className="p-4 space-y-1.5">
              <div className="flex items-center justify-between text-xs">
                <span className="font-mono font-semibold text-[#5D7CE6]">{log.logDate} · {log.weatherCondition}</span>
                <span className="text-[#64748B]">Logged by {log.loggedByName}</span>
              </div>
              <p className="text-sm font-medium text-[#172033]">{log.workDoneSummary}</p>
              <div className="flex flex-wrap gap-4 text-xs text-[#64748B]">
                {log.materialName && (
                  <span>Consumed: <strong>{log.consumedQty} {log.uom ?? ""}</strong> of {log.materialName}</span>
                )}
                {log.delayHours > 0 && <span className="text-rose-600">Delay: {log.delayHours} hrs</span>}
              </div>
            </Card>
          ))
        )}
      </div>
      {canManage && (
        <Card tone="sky" className="lg:col-span-4 p-5 space-y-3 h-fit">
          <h3 className="font-display text-base font-bold text-[#172033]">Log Daily Consumption &amp; Progress</h3>
          <div className="grid grid-cols-2 gap-2">
            <div>
              <Label htmlFor="dl-date">Date</Label>
              <Input id="dl-date" type="date" value={logDate} onChange={(e) => setLogDate(e.target.value)} />
            </div>
            <div>
              <Label htmlFor="dl-weather">Weather</Label>
              <Select id="dl-weather" value={weatherCondition} onChange={(e) => setWeatherCondition(e.target.value)}>
                <option value="CLEAR">Clear</option>
                <option value="CLOUDY">Cloudy</option>
                <option value="RAIN_DELAY">Rain Delay</option>
                <option value="HIGH_HEAT">High Heat</option>
              </Select>
            </div>
          </div>
          <div>
            <Label htmlFor="dl-mat">Material Consumed</Label>
            <Input id="dl-mat" value={materialName} onChange={(e) => setMaterialName(e.target.value)} />
          </div>
          <div className="grid grid-cols-3 gap-2">
            <div>
              <Label htmlFor="dl-qty">Qty</Label>
              <Input id="dl-qty" type="number" value={consumedQty} onChange={(e) => setConsumedQty(e.target.value)} />
            </div>
            <div>
              <Label htmlFor="dl-uom">UOM</Label>
              <Input id="dl-uom" value={uom} onChange={(e) => setUom(e.target.value)} />
            </div>
            <div>
              <Label htmlFor="dl-delay">Delay Hrs</Label>
              <Input id="dl-delay" type="number" value={delayHours} onChange={(e) => setDelayHours(e.target.value)} />
            </div>
          </div>
          <div>
            <Label htmlFor="dl-sum">Work Summary</Label>
            <Input id="dl-sum" value={workDoneSummary} onChange={(e) => setWorkDoneSummary(e.target.value)} />
          </div>
          <Button
            className="w-full"
            loading={isSubmitting}
            onClick={() =>
              void onPost("/daily-logs", {
                logDate,
                weatherCondition,
                materialName,
                consumedQty: Number(consumedQty),
                uom,
                workDoneSummary,
                delayHours: Number(delayHours)
              })
            }
          >
            Save Site Log
          </Button>
        </Card>
      )}
    </div>
  );
}

export function LandAndDrawingsPanel({ overview, canManage, onPost, isSubmitting }: PanelProps) {
  const [surveyNumber, setSurveyNumber] = useState("Sy. No. 214/A, Tellapur");
  const [plotArea, setPlotArea] = useState("360");
  const [soilType, setSoilType] = useState("Hard Murrum Rock");
  const [sbc, setSbc] = useState("240");

  const [dwgNo, setDwgNo] = useState("DWG-ARC-FF-03");
  const [dwgDiscipline, setDwgDiscipline] = useState("ARCHITECTURAL");
  const [dwgTitle, setDwgTitle] = useState("First Floor Wall Dimension & Window Schedule");
  const [engineerName, setEngineerName] = useState("Ar. Meenakshi Rao (COA/2018/9124)");

  return (
    <div className="space-y-6">
      <div className="grid gap-6 lg:grid-cols-12">
        <div className={canManage ? "lg:col-span-7 space-y-3" : "lg:col-span-12 space-y-3"}>
          <h3 className="font-display text-base font-bold text-[#172033]">Land, Soil SBC, Utilities &amp; Statutory Permits</h3>
          {overview.landRecords.map((lr: LandRecordView) => (
            <Card key={lr.id} className="p-4 space-y-2">
              <div className="flex flex-wrap items-center justify-between gap-2">
                <div>
                  <span className="font-mono text-xs font-semibold text-[#5D7CE6]">{lr.surveyNumber}</span>
                  <h4 className="font-display text-sm font-bold text-[#172033]">
                    {lr.plotAreaSqYards} Sq Yards · {lr.facing} Facing · {lr.zoningType}
                  </h4>
                </div>
                <div className="flex gap-1.5">
                  <Badge tone={lr.legalTitleStatus === "VERIFIED" ? "sage" : "peach"}>Title: {lr.legalTitleStatus}</Badge>
                  <Badge tone={lr.permitStatus === "APPROVED" ? "sage" : "sky"}>Permit: {lr.permitStatus}</Badge>
                </div>
              </div>
              <div className="grid sm:grid-cols-2 gap-1.5 text-xs text-[#64748B]">
                <span>Soil: {lr.soilType} (SBC {lr.bearingCapacityKpa} kPa)</span>
                <span>FSI {lr.fsiAllowed} · Setbacks {lr.setbackFrontM}m F / {lr.setbackSidesM}m S · {lr.roadWidthFt}ft road</span>
                <span>Utilities: {lr.waterSourceStatus} · {lr.powerConnectionStatus}</span>
                <span>Drainage: {lr.drainageStatus} · Flood: {lr.floodZoneStatus}</span>
              </div>
              {lr.vastuComplianceNotes && (
                <p className="text-xs text-[#334155] bg-[#F8FAFC] rounded-lg px-2.5 py-1.5">Vastu: {lr.vastuComplianceNotes}</p>
              )}
              {canManage && lr.legalTitleStatus !== "VERIFIED" && (
                <Button
                  size="sm"
                  variant="outline"
                  disabled={isSubmitting}
                  onClick={() =>
                    void onPost(`/land-records/${lr.id}/verify`, {
                      legalTitleStatus: "VERIFIED",
                      permitStatus: "APPROVED",
                      permitNumber: lr.permitNumber ?? "GHMC-BP-VERIFIED-2026"
                    })
                  }
                >
                  Verify Title &amp; Approve Permit
                </Button>
              )}
            </Card>
          ))}
        </div>

        {canManage && (
          <Card tone="sky" className="lg:col-span-5 p-5 space-y-3 h-fit">
            <h3 className="font-display text-base font-bold text-[#172033]">Register Plot &amp; Feasibility Check</h3>
            <div>
              <Label htmlFor="lr-survey">Survey / Plot No.</Label>
              <Input id="lr-survey" value={surveyNumber} onChange={(e) => setSurveyNumber(e.target.value)} />
            </div>
            <div className="grid grid-cols-2 gap-2">
              <div>
                <Label htmlFor="lr-area">Area (Sq Yards)</Label>
                <Input id="lr-area" type="number" value={plotArea} onChange={(e) => setPlotArea(e.target.value)} />
              </div>
              <div>
                <Label htmlFor="lr-sbc">Soil SBC (kPa)</Label>
                <Input id="lr-sbc" type="number" value={sbc} onChange={(e) => setSbc(e.target.value)} />
              </div>
            </div>
            <div>
              <Label htmlFor="lr-soil">Soil Strata Description</Label>
              <Input id="lr-soil" value={soilType} onChange={(e) => setSoilType(e.target.value)} />
            </div>
            <Button
              className="w-full"
              loading={isSubmitting}
              onClick={() =>
                void onPost("/land-records", {
                  surveyNumber,
                  plotAreaSqYards: Number(plotArea),
                  facing: "EAST",
                  zoningType: "R1 Residential",
                  fsiAllowed: 2.0,
                  setbackFrontM: 3.0,
                  setbackSidesM: 1.5,
                  roadWidthFt: 40,
                  waterSourceStatus: "Borewell Feasible",
                  powerConnectionStatus: "TSSPDCL Grid Adjacent",
                  drainageStatus: "Municipal Storm Drain",
                  floodZoneStatus: "LOW_RISK",
                  soilType,
                  bearingCapacityKpa: Number(sbc),
                  vastuComplianceNotes: "North-East entrance alignment verified."
                })
              }
            >
              Save Feasibility Record
            </Button>
          </Card>
        )}
      </div>

      <div className="grid gap-6 lg:grid-cols-12 pt-4 border-t border-slate-200">
        <div className={canManage ? "lg:col-span-7 space-y-3" : "lg:col-span-12 space-y-3"}>
          <h3 className="font-display text-base font-bold text-[#172033]">Engineering Drawing Register &amp; GFC Sign-Offs</h3>
          {overview.drawings.map((d: DrawingView) => (
            <Card key={d.id} className="p-4 flex flex-wrap items-center justify-between gap-3">
              <div className="space-y-1">
                <div className="flex items-center gap-2">
                  <span className="font-mono text-xs font-semibold text-[#5D7CE6]">{d.drawingNumber} ({d.revisionCode})</span>
                  <Badge tone="sky">{d.discipline}</Badge>
                </div>
                <h4 className="font-display text-sm font-bold text-[#172033]">{d.title}</h4>
                <p className="text-xs text-[#64748B]">Engineer: {d.engineerName} · Scale {d.scaleSpec}</p>
              </div>
              <div className="flex items-center gap-2">
                <Badge tone={d.status === "APPROVED_FOR_CONSTRUCTION" ? "sage" : "peach"}>{d.status}</Badge>
                {canManage && d.status !== "APPROVED_FOR_CONSTRUCTION" && (
                  <Button
                    size="sm"
                    variant="outline"
                    disabled={isSubmitting}
                    onClick={() =>
                      void onPost(`/drawings/${d.id}/status`, {
                        status: "APPROVED_FOR_CONSTRUCTION",
                        reviewNotes: "Cleared Good For Construction (GFC) sign-off."
                      })
                    }
                  >
                    Approve GFC
                  </Button>
                )}
              </div>
            </Card>
          ))}
        </div>

        {canManage && (
          <Card tone="sky" className="lg:col-span-5 p-5 space-y-3 h-fit">
            <h3 className="font-display text-base font-bold text-[#172033]">Upload / Register Drawing Revision</h3>
            <div className="grid grid-cols-2 gap-2">
              <div>
                <Label htmlFor="dwg-no">Drawing No.</Label>
                <Input id="dwg-no" value={dwgNo} onChange={(e) => setDwgNo(e.target.value)} />
              </div>
              <div>
                <Label htmlFor="dwg-disc">Discipline</Label>
                <Select id="dwg-disc" value={dwgDiscipline} onChange={(e) => setDwgDiscipline(e.target.value)}>
                  <option value="ARCHITECTURAL">Architectural</option>
                  <option value="STRUCTURAL">Structural</option>
                  <option value="MEP">MEP</option>
                  <option value="HVAC">HVAC</option>
                  <option value="FIRE_SAFETY">Fire Safety</option>
                  <option value="PLUMBING">Plumbing</option>
                </Select>
              </div>
            </div>
            <div>
              <Label htmlFor="dwg-title">Drawing Title</Label>
              <Input id="dwg-title" value={dwgTitle} onChange={(e) => setDwgTitle(e.target.value)} />
            </div>
            <div>
              <Label htmlFor="dwg-eng">Licensed Engineer / Architect</Label>
              <Input id="dwg-eng" value={engineerName} onChange={(e) => setEngineerName(e.target.value)} />
            </div>
            <Button
              className="w-full"
              loading={isSubmitting}
              onClick={() =>
                void onPost("/drawings", {
                  drawingNumber: dwgNo,
                  discipline: dwgDiscipline,
                  title: dwgTitle,
                  revisionCode: "R0",
                  scaleSpec: "1:100",
                  engineerName
                })
              }
            >
              Register Drawing (For Review)
            </Button>
          </Card>
        )}
      </div>
    </div>
  );
}

export function RaBillingPanel({ overview, canManage, onPost, isSubmitting }: PanelProps) {
  const [billNumber, setBillNumber] = useState("RA-HYD101-02");
  const [mbBookRef, setMbBookRef] = useState("MB-02/P15-22");
  const [contractorName, setContractorName] = useState("Sri Sai Civil Earthworks & RCC Contractors");
  const [workPackage, setWorkPackage] = useState("Plinth Beam & Ground Column Concreting");
  const [measuredQty, setMeasuredQty] = useState("1400");
  const [uom, setUom] = useState("SQFT");
  const [unitRate, setUnitRate] = useState("310");
  const [retentionPct, setRetentionPct] = useState("5");
  const [tdsPct, setTdsPct] = useState("2");

  const previewGross = Number(measuredQty || 0) * Number(unitRate || 0);
  const previewNet = previewGross * (1 - Number(retentionPct || 0) / 100 - Number(tdsPct || 0) / 100);

  return (
    <div className="grid gap-6 lg:grid-cols-12">
      <div className={canManage ? "lg:col-span-8 space-y-3" : "lg:col-span-12 space-y-3"}>
        {overview.raBills.map((b: RaBillView) => (
          <Card key={b.id} className="p-4 space-y-2.5">
            <div className="flex flex-wrap items-center justify-between gap-2">
              <div>
                <span className="font-mono text-xs font-semibold text-[#5D7CE6]">{b.billNumber} · {b.mbBookRef}</span>
                <h3 className="font-display text-base font-bold text-[#172033]">{b.workPackage}</h3>
                <p className="text-xs text-[#64748B]">{b.contractorName} · {b.periodFrom} to {b.periodTo}</p>
              </div>
              <Badge tone={b.status === "PAID" ? "sage" : b.status === "DRAFT" ? "peach" : "sky"}>{b.status}</Badge>
            </div>
            <div className="grid grid-cols-2 sm:grid-cols-4 gap-2 rounded-xl bg-slate-50 p-3 text-xs">
              <div>Measured: <strong>{b.measuredQty} {b.uom} @ ₹{b.unitRate}</strong></div>
              <div>Gross: <strong>₹{b.grossAmount.toLocaleString()}</strong></div>
              <div>Retention ({b.retentionPct}%) + TDS ({b.tdsPct}%): <strong>-₹{(b.retentionAmount + b.tdsAmount).toLocaleString()}</strong></div>
              <div className="text-[#172033]">Net Payable: <strong>₹{b.netPayableAmount.toLocaleString()}</strong></div>
            </div>
            {canManage && b.status !== "PAID" && b.status !== "REJECTED" && (
              <div className="flex flex-wrap gap-2">
                {b.status === "DRAFT" && (
                  <Button
                    size="sm"
                    variant="outline"
                    disabled={isSubmitting}
                    onClick={() => void onPost(`/ra-bills/${b.id}/status`, { status: "CERTIFIED_BY_QS" })}
                  >
                    Certify Measurement (QS)
                  </Button>
                )}
                {b.status === "CERTIFIED_BY_QS" && (
                  <Button
                    size="sm"
                    disabled={isSubmitting}
                    onClick={() => void onPost(`/ra-bills/${b.id}/status`, { status: "APPROVED_FOR_PAYMENT" })}
                  >
                    Approve RA Bill
                  </Button>
                )}
                {b.status === "APPROVED_FOR_PAYMENT" && (
                  <Button
                    size="sm"
                    disabled={isSubmitting}
                    onClick={() => void onPost(`/ra-bills/${b.id}/status`, { status: "PAID" })}
                  >
                    Record Payout (Mark Paid)
                  </Button>
                )}
              </div>
            )}
          </Card>
        ))}
      </div>

      {canManage && (
        <Card tone="sky" className="lg:col-span-4 p-5 space-y-3 h-fit">
          <h3 className="font-display text-base font-bold text-[#172033]">Create MB / Contractor RA Bill</h3>
          <div className="grid grid-cols-2 gap-2">
            <div>
              <Label htmlFor="ra-no">RA Bill No.</Label>
              <Input id="ra-no" value={billNumber} onChange={(e) => setBillNumber(e.target.value)} />
            </div>
            <div>
              <Label htmlFor="ra-mb">MB Book Ref</Label>
              <Input id="ra-mb" value={mbBookRef} onChange={(e) => setMbBookRef(e.target.value)} />
            </div>
          </div>
          <div>
            <Label htmlFor="ra-cont">Contractor</Label>
            <Input id="ra-cont" value={contractorName} onChange={(e) => setContractorName(e.target.value)} />
          </div>
          <div>
            <Label htmlFor="ra-pkg">Work Package</Label>
            <Input id="ra-pkg" value={workPackage} onChange={(e) => setWorkPackage(e.target.value)} />
          </div>
          <div className="grid grid-cols-3 gap-2">
            <div>
              <Label htmlFor="ra-qty">Measured Qty</Label>
              <Input id="ra-qty" type="number" value={measuredQty} onChange={(e) => setMeasuredQty(e.target.value)} />
            </div>
            <div>
              <Label htmlFor="ra-uom">UOM</Label>
              <Input id="ra-uom" value={uom} onChange={(e) => setUom(e.target.value)} />
            </div>
            <div>
              <Label htmlFor="ra-rate">Rate (₹)</Label>
              <Input id="ra-rate" type="number" value={unitRate} onChange={(e) => setUnitRate(e.target.value)} />
            </div>
          </div>
          <div className="grid grid-cols-2 gap-2">
            <div>
              <Label htmlFor="ra-ret">Retention %</Label>
              <Input id="ra-ret" type="number" value={retentionPct} onChange={(e) => setRetentionPct(e.target.value)} />
            </div>
            <div>
              <Label htmlFor="ra-tds">TDS %</Label>
              <Input id="ra-tds" type="number" value={tdsPct} onChange={(e) => setTdsPct(e.target.value)} />
            </div>
          </div>
          <div className="rounded-xl bg-white/80 p-2.5 text-xs text-[#172033]">
            Preview Net Payable: <strong>₹{Math.max(0, Math.round(previewNet)).toLocaleString()}</strong>
          </div>
          <Button
            className="w-full"
            loading={isSubmitting}
            onClick={() =>
              void onPost("/ra-bills", {
                billNumber,
                mbBookRef,
                contractorName,
                workPackage,
                periodFrom: "2026-11-20",
                periodTo: "2026-12-06",
                measuredQty: Number(measuredQty),
                uom,
                unitRate: Number(unitRate),
                retentionPct: Number(retentionPct),
                tdsPct: Number(tdsPct)
              })
            }
          >
            Submit Draft RA Bill
          </Button>
        </Card>
      )}
    </div>
  );
}

export function WorkforceSafetyPanel({ overview, canManage, onPost, isSubmitting }: PanelProps) {
  const [tradeRole, setTradeRole] = useState("MASON");
  const [workerCount, setWorkerCount] = useState("10");
  const [dailyWageRate, setDailyWageRate] = useState("900");
  const [safetyTitle, setSafetyTitle] = useState("Electrical Earthing & Scaffolding Guardrail Inspection");

  return (
    <div className="grid gap-6 lg:grid-cols-12">
      <div className="lg:col-span-7 space-y-4">
        <h3 className="font-display text-base font-bold text-[#172033]">Daily Workforce Muster &amp; Wage Register</h3>
        {overview.workforceLogs.map((w) => (
          <Card key={w.id} className="p-4 flex flex-wrap items-center justify-between gap-2 text-xs">
            <div>
              <strong className="text-sm text-[#172033]">{w.tradeRole} × {w.workerCount} workers</strong>
              <p className="text-[#64748B]">{w.logDate} · {w.contractorName} · {w.shiftHours}h @ ₹{w.dailyWageRate}/day</p>
            </div>
            <div className="text-right">
              <div className="text-sm font-bold text-[#172033]">₹{w.totalWageCost.toLocaleString()}</div>
              <Badge tone={w.ppeComplianceOk ? "sage" : "rose"}>{w.ppeComplianceOk ? "PPE Compliant" : "PPE Gap"}</Badge>
            </div>
          </Card>
        ))}

        <h3 className="font-display text-base font-bold text-[#172033] pt-2">Site Safety, Equipment &amp; Incident Logs</h3>
        {overview.safetyRecords.map((s) => (
          <Card key={s.id} className="p-4 flex flex-wrap items-center justify-between gap-2 text-xs">
            <div>
              <span className="font-mono font-semibold text-[#5D7CE6]">{s.recordType}</span>
              <h4 className="font-display text-sm font-bold text-[#172033]">{s.title}</h4>
              <p className="text-[#64748B]">Score {s.checklistScore}/100 · {s.reportedByName}</p>
            </div>
            <Badge tone={s.severity === "CRITICAL" ? "rose" : "sage"}>{s.severity} · {s.status}</Badge>
          </Card>
        ))}
      </div>

      {canManage && (
        <div className="lg:col-span-5 space-y-4">
          <Card tone="sky" className="p-5 space-y-3">
            <h3 className="font-display text-base font-bold text-[#172033]">Record Workforce Shift</h3>
            <div className="grid grid-cols-3 gap-2">
              <div>
                <Label htmlFor="wf-trade">Trade</Label>
                <Select id="wf-trade" value={tradeRole} onChange={(e) => setTradeRole(e.target.value)}>
                  <option value="MASON">Mason</option>
                  <option value="BAR_BENDER">Bar Bender</option>
                  <option value="CARPENTER">Carpenter</option>
                  <option value="ELECTRICIAN">Electrician</option>
                  <option value="PLUMBER">Plumber</option>
                  <option value="HELPER">Helper</option>
                </Select>
              </div>
              <div>
                <Label htmlFor="wf-count">Count</Label>
                <Input id="wf-count" type="number" value={workerCount} onChange={(e) => setWorkerCount(e.target.value)} />
              </div>
              <div>
                <Label htmlFor="wf-wage">Rate ₹</Label>
                <Input id="wf-wage" type="number" value={dailyWageRate} onChange={(e) => setDailyWageRate(e.target.value)} />
              </div>
            </div>
            <Button
              className="w-full"
              loading={isSubmitting}
              onClick={() =>
                void onPost("/workforce-logs", {
                  logDate: "2026-12-06",
                  tradeRole,
                  workerCount: Number(workerCount),
                  shiftHours: 8,
                  dailyWageRate: Number(dailyWageRate),
                  contractorName: "Deccan Skyline Direct RCC Crew",
                  ppeComplianceOk: true
                })
              }
            >
              Log Attendance &amp; Wages
            </Button>
          </Card>

          <Card className="p-5 space-y-3">
            <h3 className="font-display text-base font-bold text-[#172033]">Add Safety / PPE Audit</h3>
            <Input value={safetyTitle} onChange={(e) => setSafetyTitle(e.target.value)} aria-label="Safety record title" />
            <Button
              className="w-full"
              variant="outline"
              loading={isSubmitting}
              onClick={() =>
                void onPost("/safety-records", {
                  recordType: "PPE_AUDIT",
                  title: safetyTitle,
                  severity: "LOW",
                  status: "CLOSED",
                  checklistScore: 95,
                  emergencyContact: "Apollo ER +91-40-23607777"
                })
              }
            >
              Record Safety Check
            </Button>
          </Card>
        </div>
      )}
    </div>
  );
}

export function QualityAndContractsPanel({
  mode,
  overview,
  canManage,
  onPost,
  isSubmitting
}: PanelProps & { mode: "quality" | "contracts" }) {
  const [qZone, setQZone] = useState("Ground Floor Kitchen & Utility");
  const [qTitle, setQTitle] = useState("CPVC Concealed Plumbing Hydro-Pressure Test (6 Bar / 2 Hr)");
  const [cNo, setCNo] = useState("CNT-JUB101-MEP");
  const [cParty, setCParty] = useState("Deccan MEP Turnkey Engineers");
  const [cVal, setCVal] = useState("1850000");

  if (mode === "quality") {
    return (
      <div className="grid gap-6 lg:grid-cols-12">
        <div className={canManage ? "lg:col-span-8 space-y-3" : "lg:col-span-12 space-y-3"}>
          {overview.qualityInspections.map((q: QualityInspectionView) => (
            <Card key={q.id} className="p-4 flex flex-wrap items-center justify-between gap-3">
              <div className="space-y-1">
                <div className="flex items-center gap-2">
                  <Badge tone="sky">{q.inspectionType}</Badge>
                  <span className="text-xs text-[#64748B]">{q.locationZone}</span>
                </div>
                <h4 className="font-display text-sm font-bold text-[#172033]">{q.title}</h4>
                <p className="text-xs text-[#64748B]">Inspector: {q.inspectorName} · Severity {q.defectSeverity}</p>
              </div>
              <div className="flex items-center gap-2">
                <Badge tone={q.status === "PASSED" ? "sage" : "peach"}>{q.status}</Badge>
                {canManage && q.status !== "PASSED" && (
                  <Button
                    size="sm"
                    variant="outline"
                    disabled={isSubmitting}
                    onClick={() =>
                      void onPost(`/quality-inspections/${q.id}/status`, {
                        status: "PASSED",
                        notes: "Rectification verified & closed."
                      })
                    }
                  >
                    Mark Passed
                  </Button>
                )}
              </div>
            </Card>
          ))}
        </div>
        {canManage && (
          <Card tone="sky" className="lg:col-span-4 p-5 space-y-3 h-fit">
            <h3 className="font-display text-base font-bold text-[#172033]">Log Quality Check / Snag</h3>
            <div>
              <Label htmlFor="q-zone">Location Zone</Label>
              <Input id="q-zone" value={qZone} onChange={(e) => setQZone(e.target.value)} />
            </div>
            <div>
              <Label htmlFor="q-title">Checklist / Snag Item</Label>
              <Input id="q-title" value={qTitle} onChange={(e) => setQTitle(e.target.value)} />
            </div>
            <Button
              className="w-full"
              loading={isSubmitting}
              onClick={() =>
                void onPost("/quality-inspections", {
                  inspectionType: "SNAG_LIST",
                  locationZone: qZone,
                  title: qTitle,
                  defectSeverity: "MAJOR",
                  inspectorName: "Site QA Engineer"
                })
              }
            >
              Add Quality Inspection
            </Button>
          </Card>
        )}
      </div>
    );
  }

  return (
    <div className="grid gap-6 lg:grid-cols-12">
      <div className={canManage ? "lg:col-span-8 space-y-3" : "lg:col-span-12 space-y-3"}>
        {overview.contracts.map((c: ContractView) => (
          <Card key={c.id} className="p-4 space-y-1.5">
            <div className="flex flex-wrap items-center justify-between gap-2">
              <div>
                <span className="font-mono text-xs font-semibold text-[#5D7CE6]">{c.contractNumber} · {c.contractType}</span>
                <h4 className="font-display text-base font-bold text-[#172033]">{c.counterpartyName}</h4>
              </div>
              <div className="flex gap-1.5">
                <Badge tone="sky">E-Sign: {c.esignStatus}</Badge>
                <Badge tone={c.status === "ACTIVE" ? "sage" : "peach"}>{c.status}</Badge>
              </div>
            </div>
            <p className="text-xs text-[#64748B]">
              Value: <strong>₹{c.contractValue.toLocaleString()}</strong> · Credit {c.creditDays} days · {c.startDate} → {c.endDate}
            </p>
            {c.documentSummary && <p className="text-xs text-[#334155]">{c.documentSummary}</p>}
          </Card>
        ))}
      </div>
      {canManage && (
        <Card tone="sky" className="lg:col-span-4 p-5 space-y-3 h-fit">
          <h3 className="font-display text-base font-bold text-[#172033]">Register Legal / Rate Contract</h3>
          <div>
            <Label htmlFor="c-no">Contract No.</Label>
            <Input id="c-no" value={cNo} onChange={(e) => setCNo(e.target.value)} />
          </div>
          <div>
            <Label htmlFor="c-party">Counterparty</Label>
            <Input id="c-party" value={cParty} onChange={(e) => setCParty(e.target.value)} />
          </div>
          <div>
            <Label htmlFor="c-val">Value (INR)</Label>
            <Input id="c-val" type="number" value={cVal} onChange={(e) => setCVal(e.target.value)} />
          </div>
          <Button
            className="w-full"
            loading={isSubmitting}
            onClick={() =>
              void onPost("/contracts", {
                contractNumber: cNo,
                contractType: "CONTRACTOR_WORK_ORDER",
                counterpartyName: cParty,
                contractValue: Number(cVal),
                creditDays: 30,
                startDate: "2026-12-01",
                endDate: "2027-06-30",
                esignStatus: "SIGNED",
                documentSummary: "Item-rate MEP turnkey agreement with SLA milestones."
              })
            }
          >
            Save Contract Record
          </Button>
        </Card>
      )}
    </div>
  );
}
