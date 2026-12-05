"use client";

import React, { useState } from "react";
import { useMutation, useQuery } from "@tanstack/react-query";
import type {
  ConcreteMixResult,
  ExcavationResult,
  FinishingResult,
  FormulaVersionView,
  MasonryResult,
  MasonryUnitSpecView,
  MaterialConsumptionRuleView,
  SteelBbsResult
} from "@tejas-nirman/contracts";
import {
  Alert,
  Badge,
  Button,
  Card,
  Input,
  Label,
  Select,
  Skeleton
} from "@tejas-nirman/ui";
import { Calculator, Layers, Ruler } from "lucide-react";
import { EnterpriseShell } from "@/components/AppShell";
import { ApiClientError, apiRequest } from "@/lib/api-client";

export default function BoqCalculatorPage() {
  const [activeTab, setActiveTab] = useState<"masonry" | "concrete" | "steel" | "finishing" | "formulas">("masonry");
  const [err, setErr] = useState<string | null>(null);

  // Masonry inputs
  const [wallLength, setWallLength] = useState("10");
  const [wallHeight, setWallHeight] = useState("3");
  const [wallThickness, setWallThickness] = useState("0.20");
  const [wallUnit, setWallUnit] = useState("M");
  const [specCode, setSpecCode] = useState("MODULAR_CLAY_190");
  const [jointMm, setJointMm] = useState("10");
  const [doorWidthM, setDoorWidthM] = useState("1.0");
  const [doorHeightM, setDoorHeightM] = useState("2.1");
  const [doorCount, setDoorCount] = useState("1");
  const [masonryResult, setMasonryResult] = useState<MasonryResult | null>(null);

  // Concrete inputs
  const [concWetVol, setConcWetVol] = useState("10");
  const [concUnit, setConcUnit] = useState("CUM");
  const [concGrade, setConcGrade] = useState("M20");
  const [concResult, setConcResult] = useState<ConcreteMixResult | null>(null);

  // Steel BBS inputs
  const [bbsDia, setBbsDia] = useState("12");
  const [bbsLenM, setBbsLenM] = useState("10");
  const [bbsCount, setBbsCount] = useState("40");
  const [bbsResult, setBbsResult] = useState<SteelBbsResult | null>(null);

  // Finishing + Excavation inputs
  const [finArea, setFinArea] = useState("1500");
  const [finUnit, setFinUnit] = useState("SQFT");
  const [tileSizeMm, setTileSizeMm] = useState("600");
  const [finResult, setFinResult] = useState<FinishingResult | null>(null);
  const [excResult, setExcResult] = useState<ExcavationResult | null>(null);

  const formulasQuery = useQuery({
    queryKey: ["boq", "formulas"],
    queryFn: async () => (await apiRequest<FormulaVersionView[]>("/boq/formulas")).data
  });

  const rulesQuery = useQuery({
    queryKey: ["boq", "material-consumption"],
    queryFn: async () => (await apiRequest<MaterialConsumptionRuleView[]>("/boq/material-consumption")).data
  });

  const specsQuery = useQuery({
    queryKey: ["boq", "masonry-specs"],
    queryFn: async () => (await apiRequest<MasonryUnitSpecView[]>("/boq/masonry-specs")).data
  });

  const masonryMutation = useMutation({
    mutationFn: async () =>
      (
        await apiRequest<MasonryResult>("/calculations/masonry", {
          method: "POST",
          body: JSON.stringify({
            wallLength: Number(wallLength),
            wallHeight: Number(wallHeight),
            wallThickness: Number(wallThickness),
            dimensionUnit: wallUnit,
            masonrySpecCode: specCode,
            jointThicknessMm: Number(jointMm),
            openings:
              Number(doorCount) > 0
                ? [
                    {
                      label: "Main Openings",
                      width: Number(doorWidthM),
                      height: Number(doorHeightM),
                      dimensionUnit: "M",
                      count: Number(doorCount)
                    }
                  ]
                : []
          })
        })
      ).data,
    onSuccess: (res) => {
      setErr(null);
      setMasonryResult(res);
    },
    onError: (e) => setErr(e instanceof ApiClientError ? e.message : "Masonry calculation failed.")
  });

  const concreteMutation = useMutation({
    mutationFn: async () =>
      (
        await apiRequest<ConcreteMixResult>("/calculations/concrete-mix", {
          method: "POST",
          body: JSON.stringify({
            wetVolume: Number(concWetVol),
            volumeUnit: concUnit,
            mixGrade: concGrade,
            engineerApprovedDesignMix: false
          })
        })
      ).data,
    onSuccess: (res) => {
      setErr(null);
      setConcResult(res);
    },
    onError: (e) => setErr(e instanceof ApiClientError ? e.message : "Concrete calculation failed.")
  });

  const steelMutation = useMutation({
    mutationFn: async () =>
      (
        await apiRequest<SteelBbsResult>("/calculations/steel-bbs", {
          method: "POST",
          body: JSON.stringify({
            engineerApprovedBbs: false,
            bindingWirePercent: 1.0,
            bars: [
              {
                barMark: "BM-01",
                elementName: "Primary Slab / Beam Bars",
                diameterMm: Number(bbsDia),
                cuttingLengthM: Number(bbsLenM),
                barCount: Number(bbsCount),
                wastagePercent: 3.0
              }
            ]
          })
        })
      ).data,
    onSuccess: (res) => {
      setErr(null);
      setSteelResultState(res);
    },
    onError: (e) => setErr(e instanceof ApiClientError ? e.message : "Steel BBS calculation failed.")
  });

  function setSteelResultState(res: SteelBbsResult) {
    setBbsResult(res);
  }

  const finishingAndEarthworkMutation = useMutation({
    mutationFn: async () => {
      const fin = (
        await apiRequest<FinishingResult>("/calculations/finishing", {
          method: "POST",
          body: JSON.stringify({
            grossArea: Number(finArea),
            areaUnit: finUnit,
            plasterThicknessMm: 12,
            plasterMortarRatio: "1:5",
            paintCoverageSqMPerLitre: 11.15,
            paintCoats: 2,
            tileWidthMm: Number(tileSizeMm),
            tileHeightMm: Number(tileSizeMm),
            tileWastagePercent: 7.0
          })
        })
      ).data;
      const exc = (
        await apiRequest<ExcavationResult>("/calculations/excavation", {
          method: "POST",
          body: JSON.stringify({
            length: 1.5,
            width: 1.5,
            depth: 1.8,
            dimensionUnit: "M",
            count: 12,
            permanentOccupiedVolumeCum: 10.5,
            soilBulkingPercent: 20.0
          })
        })
      ).data;
      return { fin, exc };
    },
    onSuccess: ({ fin, exc }) => {
      setErr(null);
      setFinResult(fin);
      setExcResult(exc);
    },
    onError: (e) => setErr(e instanceof ApiClientError ? e.message : "Finishing/Earthwork calculation failed.")
  });

  return (
    <EnterpriseShell requireOrg={false}>
      <div className="space-y-8">
        <div className="flex flex-wrap items-center justify-between gap-4">
          <div>
            <Badge tone="sky">Phase 2 Engineering Engine</Badge>
            <h1 className="font-display text-3xl font-bold text-[#172033] mt-1">
              BOQ Measurement & Material Quantity Calculator
            </h1>
            <p className="text-sm text-[#64748B] mt-1">
              Versioned BigDecimal engineering formulas supporting FT, INCH, M, CM, MM, SQFT, SQM, CUM, and CFT.
            </p>
          </div>
          <div className="flex flex-wrap gap-2">
            {(
              [
                ["masonry", "Masonry & Mortar"],
                ["concrete", "Concrete Mix"],
                ["steel", "Steel BBS"],
                ["finishing", "Finishing & Earthwork"],
                ["formulas", "Versioned Formulas"]
              ] as const
            ).map(([key, label]) => (
              <Button
                key={key}
                size="sm"
                variant={activeTab === key ? "primary" : "outline"}
                onClick={() => setActiveTab(key)}
              >
                {label}
              </Button>
            ))}
          </div>
        </div>

        <Alert tone="info">
          Engineering notice: Nominal mix, block counts, plaster/paint coverage, and unapproved BBS figures are{" "}
          <strong>indicative calculations only</strong> until verified against engineer-approved structural drawings and vendor technical datasheets.
        </Alert>

        {err && <Alert tone="error">{err}</Alert>}

        {activeTab === "masonry" && (
          <div className="grid gap-6 lg:grid-cols-12">
            <Card tone="sky" className="lg:col-span-5 p-6 space-y-4">
              <div className="flex items-center gap-2">
                <Ruler className="h-5 w-5 text-[#5D7CE6]" />
                <h2 className="font-display text-lg font-bold text-[#172033]">Wall Dimensions & Brick Spec</h2>
              </div>
              <div className="grid grid-cols-2 gap-3">
                <div>
                  <Label htmlFor="m-len" required>Wall Length</Label>
                  <Input id="m-len" type="number" step="0.01" value={wallLength} onChange={(e) => setWallLength(e.target.value)} />
                </div>
                <div>
                  <Label htmlFor="m-ht" required>Wall Height</Label>
                  <Input id="m-ht" type="number" step="0.01" value={wallHeight} onChange={(e) => setWallHeight(e.target.value)} />
                </div>
                <div>
                  <Label htmlFor="m-thk" required>Thickness</Label>
                  <Input id="m-thk" type="number" step="0.01" value={wallThickness} onChange={(e) => setWallThickness(e.target.value)} />
                </div>
                <div>
                  <Label htmlFor="m-unit" required>Dimension Unit</Label>
                  <Select id="m-unit" value={wallUnit} onChange={(e) => setWallUnit(e.target.value)}>
                    <option value="M">Metres (M)</option>
                    <option value="FT">Feet (FT)</option>
                    <option value="CM">Centimetres (CM)</option>
                    <option value="MM">Millimetres (MM)</option>
                  </Select>
                </div>
              </div>

              <div>
                <Label htmlFor="m-spec" required>Brick / Block Specification (Sample Manufacturer Specs)</Label>
                <Select id="m-spec" value={specCode} onChange={(e) => setSpecCode(e.target.value)}>
                  {(specsQuery.data ?? []).map((s) => (
                    <option key={s.specCode} value={s.specCode}>
                      {s.displayName} ({s.defaultMortarRatio})
                    </option>
                  ))}
                  {!specsQuery.data && <option value="MODULAR_CLAY_190">Modular Clay Brick (190 x 90 x 90 mm)</option>}
                </Select>
              </div>

              <div className="grid grid-cols-3 gap-2">
                <div>
                  <Label htmlFor="m-jnt">Joint (mm)</Label>
                  <Input id="m-jnt" type="number" value={jointMm} onChange={(e) => setJointMm(e.target.value)} />
                </div>
                <div>
                  <Label htmlFor="m-dw">Opening W (m)</Label>
                  <Input id="m-dw" type="number" step="0.1" value={doorWidthM} onChange={(e) => setDoorWidthM(e.target.value)} />
                </div>
                <div>
                  <Label htmlFor="m-dh">Opening H (m)</Label>
                  <Input id="m-dh" type="number" step="0.1" value={doorHeightM} onChange={(e) => setDoorHeightM(e.target.value)} />
                </div>
              </div>
              <div>
                <Label htmlFor="m-dc">Number of Openings to Deduct</Label>
                <Input id="m-dc" type="number" min="0" value={doorCount} onChange={(e) => setDoorCount(e.target.value)} />
              </div>

              <Button className="w-full" loading={masonryMutation.isPending} onClick={() => masonryMutation.mutate()}>
                <Calculator className="h-4 w-4" />
                Calculate Bricks & Mortar
              </Button>
            </Card>

            <Card className="lg:col-span-7 p-6 space-y-4">
              <h2 className="font-display text-lg font-bold text-[#172033]">Measured Masonry Output</h2>
              {!masonryResult ? (
                <p className="text-sm text-[#64748B]">
                  Enter wall measurements and click Calculate to compute net masonry volume, exact brick count, wastage purchase quantity, cement bags, and sand CFT.
                </p>
              ) : (
                <div className="grid gap-4 sm:grid-cols-3 text-sm">
                  <div className="rounded-xl bg-[#F5F8FF] p-3.5">
                    <span className="text-xs text-[#64748B]">Net Wall Area / Volume</span>
                    <p className="font-bold text-[#172033]">{masonryResult.netWallAreaSqM} m²</p>
                    <p className="text-xs text-[#64748B]">{masonryResult.netMasonryVolumeCum} m³ (deducted {masonryResult.openingDeductionAreaSqM} m²)</p>
                  </div>
                  <div className="rounded-xl bg-[#EDFDF3] p-3.5">
                    <span className="text-xs text-[#1D6B42]">Purchase Bricks / Blocks</span>
                    <p className="font-display text-xl font-bold text-[#172033]">{masonryResult.purchaseBrickCount.toLocaleString()}</p>
                    <p className="text-xs text-[#64748B]">Net: {masonryResult.exactBrickCount} ({masonryResult.bricksPerCubicMetre}/m³)</p>
                  </div>
                  <div className="rounded-xl bg-[#FFF8EB] p-3.5">
                    <span className="text-xs text-[#9A5B13]">Mortar ({masonryResult.mortarRatio})</span>
                    <p className="font-bold text-[#172033]">{masonryResult.purchaseCementBags50Kg} Bags Cement</p>
                    <p className="text-xs text-[#64748B]">Sand: {masonryResult.sandVolumeCft} CFT ({masonryResult.wetMortarVolumeCum} m³ wet)</p>
                  </div>
                </div>
              )}
            </Card>
          </div>
        )}

        {activeTab === "concrete" && (
          <div className="grid gap-6 lg:grid-cols-12">
            <Card tone="sky" className="lg:col-span-5 p-6 space-y-4">
              <h2 className="font-display text-lg font-bold text-[#172033]">Concrete Mix Ingredients</h2>
              <div>
                <Label htmlFor="c-vol" required>Wet Concrete Volume</Label>
                <Input id="c-vol" type="number" step="0.1" value={concWetVol} onChange={(e) => setConcWetVol(e.target.value)} />
              </div>
              <div className="grid grid-cols-2 gap-3">
                <div>
                  <Label htmlFor="c-unit" required>Volume Unit</Label>
                  <Select id="c-unit" value={concUnit} onChange={(e) => setConcUnit(e.target.value)}>
                    <option value="CUM">Cubic Metres (CUM)</option>
                    <option value="CFT">Cubic Feet (CFT)</option>
                  </Select>
                </div>
                <div>
                  <Label htmlFor="c-grade" required>Nominal Grade</Label>
                  <Select id="c-grade" value={concGrade} onChange={(e) => setConcGrade(e.target.value)}>
                    <option value="M10">M10 (1:3:6 PCC)</option>
                    <option value="M15">M15 (1:2:4)</option>
                    <option value="M20">M20 (1:1.5:3 Nominal)</option>
                  </Select>
                </div>
              </div>
              <Button className="w-full" loading={concreteMutation.isPending} onClick={() => concreteMutation.mutate()}>
                Calculate Mix Ingredients
              </Button>
            </Card>
            <Card className="lg:col-span-7 p-6 space-y-4">
              <h2 className="font-display text-lg font-bold text-[#172033]">Concrete Breakdown (Dry Bulking 1.54)</h2>
              {concResult ? (
                <div className="space-y-3">
                  <Alert tone="info">{concResult.engineeringNotice}</Alert>
                  <div className="grid gap-3 sm:grid-cols-3 text-sm">
                    <div className="rounded-xl bg-[#EDFDF3] p-3.5">
                      <span className="text-xs text-[#1D6B42]">Cement (50 kg bags)</span>
                      <p className="font-display text-xl font-bold text-[#172033]">{concResult.purchaseCementBags50Kg} bags</p>
                      <p className="text-xs text-[#64748B]">Exact: {concResult.exactCementBags} ({concResult.cementWeightKg} kg)</p>
                    </div>
                    <div className="rounded-xl bg-[#F5F8FF] p-3.5">
                      <span className="text-xs text-[#64748B]">Fine Aggregate (Sand)</span>
                      <p className="font-bold text-[#172033]">{concResult.sandVolumeCum} m³</p>
                      <p className="text-xs text-[#64748B]">{concResult.sandVolumeCft} CFT</p>
                    </div>
                    <div className="rounded-xl bg-[#FFF8EB] p-3.5">
                      <span className="text-xs text-[#9A5B13]">Coarse Aggregate</span>
                      <p className="font-bold text-[#172033]">{concResult.aggregateVolumeCum} m³</p>
                      <p className="text-xs text-[#64748B]">{concResult.aggregateVolumeCft} CFT</p>
                    </div>
                  </div>
                </div>
              ) : (
                <p className="text-sm text-[#64748B]">Run calculation to inspect cement bags, sand CFT, and coarse aggregate CFT.</p>
              )}
            </Card>
          </div>
        )}

        {activeTab === "steel" && (
          <div className="grid gap-6 lg:grid-cols-12">
            <Card tone="sky" className="lg:col-span-5 p-6 space-y-4">
              <h2 className="font-display text-lg font-bold text-[#172033]">Reinforcement BBS (D² / 162)</h2>
              <div>
                <Label htmlFor="s-dia" required>Bar Diameter (mm)</Label>
                <Select id="s-dia" value={bbsDia} onChange={(e) => setBbsDia(e.target.value)}>
                  {["6", "8", "10", "12", "16", "20", "25"].map((d) => (
                    <option key={d} value={d}>{d} mm TMT Bar</option>
                  ))}
                </Select>
              </div>
              <div className="grid grid-cols-2 gap-3">
                <div>
                  <Label htmlFor="s-len" required>Cutting Length (m)</Label>
                  <Input id="s-len" type="number" step="0.1" value={bbsLenM} onChange={(e) => setBbsLenM(e.target.value)} />
                </div>
                <div>
                  <Label htmlFor="s-cnt" required>Bar Count</Label>
                  <Input id="s-cnt" type="number" min="1" value={bbsCount} onChange={(e) => setBbsCount(e.target.value)} />
                </div>
              </div>
              <Button className="w-full" loading={steelMutation.isPending} onClick={() => steelMutation.mutate()}>
                Calculate BBS Steel Weight
              </Button>
            </Card>
            <Card className="lg:col-span-7 p-6 space-y-4">
              <h2 className="font-display text-lg font-bold text-[#172033]">Steel Summary & Binding Wire</h2>
              {bbsResult ? (
                <div className="space-y-3">
                  <Alert tone="info">{bbsResult.engineeringNotice}</Alert>
                  <div className="grid gap-3 sm:grid-cols-3 text-sm">
                    <div className="rounded-xl bg-[#F5F8FF] p-3.5">
                      <span className="text-xs text-[#64748B]">Net BBS Steel</span>
                      <p className="font-display text-xl font-bold text-[#172033]">{bbsResult.totalNetWeightKg} kg</p>
                    </div>
                    <div className="rounded-xl bg-[#EDFDF3] p-3.5">
                      <span className="text-xs text-[#1D6B42]">Purchase (incl. 3% wastage)</span>
                      <p className="font-display text-xl font-bold text-[#172033]">{bbsResult.totalPurchaseWeightTon} TON</p>
                      <p className="text-xs text-[#64748B]">{bbsResult.totalPurchaseWeightKg} kg</p>
                    </div>
                    <div className="rounded-xl bg-[#FFF8EB] p-3.5">
                      <span className="text-xs text-[#9A5B13]">Binding Wire (1%)</span>
                      <p className="font-display text-xl font-bold text-[#172033]">{bbsResult.bindingWireKg} kg</p>
                    </div>
                  </div>
                </div>
              ) : (
                <p className="text-sm text-[#64748B]">Calculate reinforcement bar weight in kg & metric tons by diameter.</p>
              )}
            </Card>
          </div>
        )}

        {activeTab === "finishing" && (
          <div className="grid gap-6 lg:grid-cols-12">
            <Card tone="sky" className="lg:col-span-5 p-6 space-y-4">
              <h2 className="font-display text-lg font-bold text-[#172033]">Finishing & 12-Pit Earthwork Sample</h2>
              <div className="grid grid-cols-2 gap-3">
                <div>
                  <Label htmlFor="f-area" required>Floor / Wall Area</Label>
                  <Input id="f-area" type="number" value={finArea} onChange={(e) => setFinArea(e.target.value)} />
                </div>
                <div>
                  <Label htmlFor="f-unit" required>Area Unit</Label>
                  <Select id="f-unit" value={finUnit} onChange={(e) => setFinUnit(e.target.value)}>
                    <option value="SQFT">Square Feet (SQFT)</option>
                    <option value="SQM">Square Metres (SQM)</option>
                  </Select>
                </div>
              </div>
              <div>
                <Label htmlFor="f-tile">Tile Dimension (Square mm)</Label>
                <Select id="f-tile" value={tileSizeMm} onChange={(e) => setTileSizeMm(e.target.value)}>
                  <option value="300">300 x 300 mm</option>
                  <option value="600">600 x 600 mm</option>
                  <option value="800">800 x 800 mm</option>
                  <option value="1200">1200 x 1200 mm</option>
                </Select>
              </div>
              <Button
                className="w-full"
                loading={finishingAndEarthworkMutation.isPending}
                onClick={() => finishingAndEarthworkMutation.mutate()}
              >
                Calculate Finishing & Footing Earthwork
              </Button>
            </Card>
            <Card className="lg:col-span-7 p-6 space-y-4">
              <h2 className="font-display text-lg font-bold text-[#172033]">Plaster, Paint, Tiles & Earthwork</h2>
              {finResult && excResult ? (
                <div className="grid gap-3 sm:grid-cols-2 text-sm">
                  <div className="rounded-xl bg-[#F5F8FF] p-3.5">
                    <span className="text-xs text-[#64748B]">Tiles (7% wastage included)</span>
                    <p className="font-bold text-[#172033]">{finResult.purchaseTileCount} tiles ({finResult.tilePurchaseAreaSqFt} sq ft)</p>
                    <p className="text-xs text-[#64748B]">Paint (2 coats): {finResult.paintPurchaseLitres} L • Plaster cement: {finResult.plasterCementBags50Kg} bags</p>
                  </div>
                  <div className="rounded-xl bg-[#EDFDF3] p-3.5">
                    <span className="text-xs text-[#1D6B42]">12 Column Pits Excavation</span>
                    <p className="font-bold text-[#172033]">{excResult.grossExcavationCum} m³ ({excResult.grossExcavationCft} CFT)</p>
                    <p className="text-xs text-[#64748B]">Net Backfill: {excResult.netBackfillCum} m³ • Disposal loose: {excResult.surplusDisposalLooseCum} m³</p>
                  </div>
                </div>
              ) : (
                <p className="text-sm text-[#64748B]">Calculate finishing material counts and pit earthwork backfill balance.</p>
              )}
            </Card>
          </div>
        )}

        {activeTab === "formulas" && (
          <div className="grid gap-6 lg:grid-cols-2">
            <Card className="p-6 space-y-3">
              <div className="flex items-center gap-2">
                <Layers className="h-5 w-5 text-[#5D7CE6]" />
                <h2 className="font-display text-lg font-bold text-[#172033]">Versioned Calculation Formulas</h2>
              </div>
              {formulasQuery.isLoading ? (
                <Skeleton className="h-40 w-full" />
              ) : (
                <div className="space-y-2.5">
                  {(formulasQuery.data ?? []).map((f) => (
                    <div key={f.id} className="rounded-xl border border-slate-100 bg-white/80 p-3 text-xs space-y-1">
                      <div className="flex items-center justify-between">
                        <strong className="text-[#172033]">{f.displayName}</strong>
                        <Badge tone="lavender">{f.formulaCode} v{f.versionNumber}</Badge>
                      </div>
                      <p className="font-mono text-[11px] text-[#4967D6]">{f.expressionSpec}</p>
                      {f.notes && <p className="text-[#64748B]">{f.notes}</p>}
                    </div>
                  ))}
                </div>
              )}
            </Card>
            <Card className="p-6 space-y-3">
              <h2 className="font-display text-lg font-bold text-[#172033]">Material Consumption Rules</h2>
              {rulesQuery.isLoading ? (
                <Skeleton className="h-40 w-full" />
              ) : (
                <div className="space-y-2.5">
                  {(rulesQuery.data ?? []).map((r) => (
                    <div key={r.id} className="rounded-xl border border-slate-100 bg-white/80 p-3 text-xs space-y-1">
                      <div className="flex items-center justify-between">
                        <strong className="text-[#172033]">{r.materialName}</strong>
                        <Badge tone={r.indicative ? "peach" : "sage"}>
                          {r.consumptionFactor} {r.unitCode} (+{r.wastagePercent}%)
                        </Badge>
                      </div>
                      <p className="text-[#64748B]">{r.specification}</p>
                    </div>
                  ))}
                </div>
              )}
            </Card>
          </div>
        )}
      </div>
    </EnterpriseShell>
  );
}
