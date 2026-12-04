export type DisplayUnit = "mm" | "cm" | "m" | "ft";

export const LAYER_KEYS = [
  "plot_boundary",
  "terrain",
  "foundation",
  "plinth",
  "columns",
  "beams",
  "slabs",
  "floors",
  "external_walls",
  "internal_partitions",
  "rooms",
  "doors",
  "windows",
  "stairs",
  "elevator_shaft",
  "roof",
  "terrace",
  "electrical",
  "plumbing",
  "interior_elements",
  "furniture",
  "facade",
  "compound_wall",
  "gate",
  "garden",
  "swimming_pool",
  "parking",
  "driveway",
  "solar",
  "landscaping",
  "lighting"
] as const;

export type LayerKey = (typeof LAYER_KEYS)[number];

export const COMPONENT_TYPES = [
  "WALL",
  "PARTITION_WALL",
  "SLAB",
  "COLUMN",
  "BEAM",
  "DOOR",
  "WINDOW",
  "STAIR",
  "ROOF",
  "FURNITURE",
  "SOLAR_PANEL",
  "POOL",
  "COMPOUND_WALL",
  "GATE",
  "FIXTURE"
] as const;

export type ComponentType = (typeof COMPONENT_TYPES)[number];

export interface Vec3Mm {
  x: number;
  y: number;
  z: number;
}

export interface Vec3Deg {
  x: number;
  y: number;
  z: number;
}

export interface DimensionsMm {
  width: number;
  height: number;
  depth: number;
}

export interface ComponentConstraints {
  hostWallId?: string | null;
  offsetAlongWallMm?: number | null;
  sillHeightMm?: number | null;
  snapToGridMm?: number | null;
  attachedToFloorElevation?: boolean;
}

export interface ComponentQuantityMetadata {
  wastagePercent: number;
  mappedCatalogCategorySlug?: string | null;
  mappedCatalogProductId?: string | null;
  mappedCatalogProductName?: string | null;
  mappedBoqItemId?: string | null;
  mappedBoqItemCode?: string | null;
  unitOverride?: string | null;
}

export interface DesignFloor {
  id: string;
  name: string;
  levelIndex: number;
  elevationMm: number;
  floorToFloorHeightMm: number;
  slabThicknessMm: number;
}

export interface DesignLayer {
  id: string;
  layerKey: LayerKey;
  name: string;
  parentLayerKey: LayerKey | null;
  sortOrder: number;
  visible: boolean;
  locked: boolean;
}

export interface DesignComponent {
  id: string;
  name: string;
  componentType: ComponentType;
  layerKey: LayerKey;
  floorId: string;
  positionMm: Vec3Mm;
  rotationDeg: Vec3Deg;
  dimensionsMm: DimensionsMm;
  materialId: string;
  visible: boolean;
  locked: boolean;
  constraints: ComponentConstraints;
  schemaVersion: number;
  quantityMetadata: ComponentQuantityMetadata;
}

export interface DesignRoom {
  id: string;
  floorId: string;
  name: string;
  roomType: string;
  xMm: number;
  zMm: number;
  widthMm: number;
  depthMm: number;
  areaSqMm: number;
  floorMaterialId: string;
  wallFinishMaterialId: string;
}

export interface DesignMaterialPreset {
  id: string;
  name: string;
  category: string;
  colorHex: string;
  roughness: number;
  metalness: number;
  unitRateEstimateInr: number;
  unitLabel: string;
}

export interface DesignModel {
  id: string;
  title: string;
  schemaVersion: number;
  plotWidthMm: number;
  plotDepthMm: number;
  gridSpacingMm: number;
  snapEnabled: boolean;
  gridVisible: boolean;
  floors: DesignFloor[];
  layers: DesignLayer[];
  components: DesignComponent[];
  rooms: DesignRoom[];
}

export interface ValidationIssue {
  code: string;
  targetId: string;
  message: string;
}

export interface BoqCalculationOptions {
  areaUnit?: "SQM" | "SQFT";
  paintingUnit?: "SQM" | "SQFT";
  wastageOverrides?: {
    masonry?: number;
    concrete?: number;
    flooring?: number;
    painting?: number;
    doors?: number;
    windows?: number;
    fixtures?: number;
  };
}

export interface IndicativeBoqLine {
  key: string;
  category: string;
  categorySlug?: string;
  description: string;
  uom: string;
  netQuantity: number;
  wastagePercent: number;
  grossQuantity: number;
  estimatedUnitRateInr: number;
  estimatedCostInr: number;
  sourceComponentIds?: string[];
  mappedCatalogProductId?: string | null;
  mappedCatalogProductName?: string | null;
  mappedBoqItemId?: string | null;
  mappedBoqItemCode?: string | null;
}

export interface IndicativeBoqSummary {
  isEstimate: true;
  disclaimer: string;
  totalEstimatedCostInr: number;
  wallGrossAreaSqM: number;
  wallNetAreaSqM: number;
  slabAreaSqM: number;
  concreteVolumeCuM: number;
  floorFinishAreaSqM: number;
  paintSurfaceAreaSqM: number;
  doorCount: number;
  windowCount: number;
  lines: IndicativeBoqLine[];
}
