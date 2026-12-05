export interface FormulaVersionView {
  id: string;
  formulaCode: string;
  versionNumber: number;
  workCategory: string;
  displayName: string;
  expressionSpec: string;
  parametersJson: string;
  notes: string | null;
  createdAt: string;
}

export interface MaterialConsumptionRuleView {
  id: string;
  ruleCode: string;
  workCategory: string;
  materialName: string;
  specification: string;
  unitCode: string;
  consumptionFactor: number;
  wastagePercent: number;
  indicative: boolean;
  notes: string | null;
}

export interface MasonryUnitSpecView {
  id: string;
  specCode: string;
  materialType: string;
  manufacturerName: string;
  displayName: string;
  lengthMm: number;
  widthMm: number;
  heightMm: number;
  defaultJointMm: number;
  defaultMortarRatio: string;
  defaultWastagePercent: number;
  sampleData: boolean;
}

export interface ConcreteMixResult {
  formulaCode: string;
  formulaVersion: number;
  mixGrade: string;
  mixRatioLabel: string;
  indicativeOnly: boolean;
  engineeringNotice: string;
  wetVolumeCum: number;
  wetVolumeCft: number;
  dryVolumeCum: number;
  dryVolumeCft: number;
  cementVolumeCft: number;
  exactCementBags: number;
  purchaseCementBags50Kg: number;
  cementWeightKg: number;
  sandVolumeCum: number;
  sandVolumeCft: number;
  aggregateVolumeCum: number;
  aggregateVolumeCft: number;
}

export interface MasonryResult {
  formulaCode: string;
  formulaVersion: number;
  masonrySpecUsed: string;
  grossWallAreaSqM: number;
  grossWallAreaSqFt: number;
  openingDeductionAreaSqM: number;
  netWallAreaSqM: number;
  grossMasonryVolumeCum: number;
  deductionVolumeCum: number;
  netMasonryVolumeCum: number;
  bricksPerCubicMetre: number;
  exactBrickCount: number;
  purchaseBrickCount: number;
  wetMortarVolumeCum: number;
  dryMortarVolumeCum: number;
  mortarRatio: string;
  exactCementBags: number;
  purchaseCementBags50Kg: number;
  sandVolumeCum: number;
  sandVolumeCft: number;
}

export interface SteelDiameterBreakdown {
  diameterMm: number;
  totalBars: number;
  totalLengthM: number;
  netWeightKg: number;
  purchaseWeightKg: number;
}

export interface SteelBbsResult {
  formulaCode: string;
  formulaVersion: number;
  engineerApprovedBbs: boolean;
  engineeringNotice: string;
  totalNetWeightKg: number;
  totalPurchaseWeightKg: number;
  totalPurchaseWeightTon: number;
  bindingWireKg: number;
  breakdownByDiameter: SteelDiameterBreakdown[];
}

export interface ExcavationResult {
  formulaCode: string;
  formulaVersion: number;
  grossExcavationCum: number;
  grossExcavationCft: number;
  occupiedFoundationCum: number;
  netBackfillCum: number;
  netBackfillCft: number;
  surplusDisposalLooseCum: number;
}

export interface FinishingResult {
  plasterFormulaCode: string;
  grossAreaSqM: number;
  openingDeductionSqM: number;
  netAreaSqM: number;
  netAreaSqFt: number;
  plasterWetMortarCum: number;
  plasterCementBags50Kg: number;
  plasterSandCft: number;
  paintNetLitres: number;
  paintPurchaseLitres: number;
  tilePurchaseAreaSqM: number;
  tilePurchaseAreaSqFt: number;
  exactTileCount: number;
  purchaseTileCount: number;
}
