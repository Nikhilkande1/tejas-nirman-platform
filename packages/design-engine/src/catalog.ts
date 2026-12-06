import type {
  ComponentType,
  DesignComponent,
  DesignFloor,
  DesignLayer,
  DesignMaterialPreset,
  DesignModel,
  LayerKey
} from "./types";

export const DEFAULT_MATERIALS: DesignMaterialPreset[] = [
  { id: "mat_concrete_m25", name: "M25 Reinforced Concrete", category: "Structural", colorHex: "#CBD5E1", roughness: 0.85, metalness: 0.05, unitRateEstimateInr: 6800, unitLabel: "CUM" },
  { id: "mat_aac_block", name: "AAC Block Masonry (Plastered)", category: "Walls", colorHex: "#F5F2E9", roughness: 0.8, metalness: 0.02, unitRateEstimateInr: 1450, unitLabel: "SQM" },
  { id: "mat_brick_masonry", name: "Red Clay Brick Wall", category: "Walls", colorHex: "#E8C5B5", roughness: 0.85, metalness: 0.02, unitRateEstimateInr: 1650, unitLabel: "SQM" },
  { id: "mat_vitrified_tile", name: "Double-Charged Vitrified Tile", category: "Flooring", colorHex: "#F0F5FF", roughness: 0.25, metalness: 0.05, unitRateEstimateInr: 1150, unitLabel: "SQM" },
  { id: "mat_italian_marble", name: "Statuario Marble Finish", category: "Flooring", colorHex: "#FFFFFF", roughness: 0.15, metalness: 0.08, unitRateEstimateInr: 3800, unitLabel: "SQM" },
  { id: "mat_teak_wood", name: "Burma Teak Door Timber", category: "Openings", colorHex: "#9C6B43", roughness: 0.55, metalness: 0.04, unitRateEstimateInr: 28000, unitLabel: "UNIT" },
  { id: "mat_tempered_glass", name: "UPVC + Toughened Glazing", category: "Openings", colorHex: "#93C5FD", roughness: 0.1, metalness: 0.25, unitRateEstimateInr: 18500, unitLabel: "UNIT" },
  { id: "mat_exterior_stucco", name: "Pastel Ivory Weathercoat", category: "Facade", colorHex: "#FAF8F2", roughness: 0.72, metalness: 0.02, unitRateEstimateInr: 320, unitLabel: "SQM" },
  { id: "mat_terracotta_roof", name: "Cool-Roof Terracotta Tile", category: "Roof", colorHex: "#D99B82", roughness: 0.65, metalness: 0.05, unitRateEstimateInr: 1400, unitLabel: "SQM" },
  { id: "mat_solar_pv", name: "Monocrystalline Solar PV", category: "Solar", colorHex: "#334155", roughness: 0.2, metalness: 0.6, unitRateEstimateInr: 45000, unitLabel: "UNIT" },
  { id: "mat_sanitary_ceramic", name: "Vitreous Sanitaryware Fixture", category: "Fixtures", colorHex: "#F8FAFC", roughness: 0.2, metalness: 0.04, unitRateEstimateInr: 12500, unitLabel: "UNIT" },
  { id: "mat_electrical_kit", name: "Modular Switchgear & DB Fixture", category: "Electrical", colorHex: "#CBD5E1", roughness: 0.35, metalness: 0.3, unitRateEstimateInr: 6200, unitLabel: "UNIT" }
];

const LAYER_LABELS: Array<{ key: LayerKey; name: string; parent: LayerKey | null }> = [
  { key: "plot_boundary", name: "Plot Boundary", parent: null },
  { key: "terrain", name: "Terrain", parent: null },
  { key: "foundation", name: "Foundation", parent: null },
  { key: "plinth", name: "Plinth", parent: null },
  { key: "floors", name: "Floors", parent: null },
  { key: "columns", name: "Columns", parent: "floors" },
  { key: "beams", name: "Beams", parent: "floors" },
  { key: "slabs", name: "Slabs", parent: "floors" },
  { key: "external_walls", name: "External Walls", parent: "floors" },
  { key: "internal_partitions", name: "Internal Partitions", parent: "floors" },
  { key: "rooms", name: "Rooms", parent: "floors" },
  { key: "doors", name: "Doors", parent: "floors" },
  { key: "windows", name: "Windows", parent: "floors" },
  { key: "stairs", name: "Stairs", parent: "floors" },
  { key: "elevator_shaft", name: "Elevator Shaft", parent: "floors" },
  { key: "roof", name: "Roof", parent: null },
  { key: "terrace", name: "Terrace", parent: null },
  { key: "electrical", name: "Electrical Components", parent: "floors" },
  { key: "plumbing", name: "Plumbing Components", parent: "floors" },
  { key: "interior_elements", name: "Interior Elements", parent: "floors" },
  { key: "furniture", name: "Furniture", parent: "floors" },
  { key: "facade", name: "Facade", parent: null },
  { key: "compound_wall", name: "Compound Wall", parent: null },
  { key: "gate", name: "Gate", parent: null },
  { key: "garden", name: "Garden", parent: null },
  { key: "swimming_pool", name: "Swimming Pool", parent: null },
  { key: "parking", name: "Parking", parent: null },
  { key: "driveway", name: "Driveway", parent: null },
  { key: "solar", name: "Solar", parent: null },
  { key: "landscaping", name: "Landscaping", parent: null },
  { key: "lighting", name: "Lighting", parent: null }
];

export function createDefaultLayers(): DesignLayer[] {
  return LAYER_LABELS.map((item, idx) => ({
    id: `layer-${item.key}`,
    layerKey: item.key,
    name: item.name,
    parentLayerKey: item.parent,
    sortOrder: idx + 1,
    visible: true,
    locked: false
  }));
}

export interface ComponentTemplate {
  type: ComponentType;
  label: string;
  layerKey: LayerKey;
  dimensionsMm: { width: number; height: number; depth: number };
  materialId: string;
  wastagePercent: number;
}

export const COMPONENT_LIBRARY: ComponentTemplate[] = [
  {
    type: "WALL",
    label: "External Wall (230mm)",
    layerKey: "external_walls",
    dimensionsMm: { width: 4000, height: 3000, depth: 230 },
    materialId: "mat_aac_block",
    wastagePercent: 5
  },
  {
    type: "PARTITION_WALL",
    label: "Internal Partition (115mm)",
    layerKey: "internal_partitions",
    dimensionsMm: { width: 3000, height: 3000, depth: 115 },
    materialId: "mat_aac_block",
    wastagePercent: 5
  },
  {
    type: "SLAB",
    label: "Floor / Roof Slab",
    layerKey: "slabs",
    dimensionsMm: { width: 6000, height: 150, depth: 6000 },
    materialId: "mat_concrete_m25",
    wastagePercent: 3
  },
  {
    type: "COLUMN",
    label: "RCC Column (300x300)",
    layerKey: "columns",
    dimensionsMm: { width: 300, height: 3000, depth: 300 },
    materialId: "mat_concrete_m25",
    wastagePercent: 3
  },
  {
    type: "DOOR",
    label: "Teak Main / Room Door",
    layerKey: "doors",
    dimensionsMm: { width: 1000, height: 2100, depth: 260 },
    materialId: "mat_teak_wood",
    wastagePercent: 0
  },
  {
    type: "WINDOW",
    label: "UPVC Glazed Window",
    layerKey: "windows",
    dimensionsMm: { width: 1500, height: 1200, depth: 250 },
    materialId: "mat_tempered_glass",
    wastagePercent: 0
  },
  {
    type: "ROOF",
    label: "Parapet / Roof Deck",
    layerKey: "roof",
    dimensionsMm: { width: 7000, height: 200, depth: 8000 },
    materialId: "mat_terracotta_roof",
    wastagePercent: 4
  },
  {
    type: "SOLAR_PANEL",
    label: "Rooftop Solar Panel Array",
    layerKey: "solar",
    dimensionsMm: { width: 2000, height: 80, depth: 1000 },
    materialId: "mat_solar_pv",
    wastagePercent: 0
  },
  {
    type: "FIXTURE",
    label: "Plumbing & Sanitary Fixture",
    layerKey: "plumbing",
    dimensionsMm: { width: 650, height: 800, depth: 550 },
    materialId: "mat_sanitary_ceramic",
    wastagePercent: 2
  },
  {
    type: "FIXTURE",
    label: "Electrical DB & Switchgear Fixture",
    layerKey: "electrical",
    dimensionsMm: { width: 500, height: 650, depth: 180 },
    materialId: "mat_electrical_kit",
    wastagePercent: 2
  }
];

export function createStarterDesignModel(id: string, title: string, plotWidthMm = 12000, plotDepthMm = 15000): DesignModel {
  const groundFloorId = "floor-ground-0";
  const floor: DesignFloor = {
    id: groundFloorId,
    name: "Ground Floor",
    levelIndex: 0,
    elevationMm: 0,
    floorToFloorHeightMm: 3200,
    slabThicknessMm: 150
  };

  const frontWallId = "wall-front-01";
  const backWallId = "wall-back-01";
  const leftWallId = "wall-left-01";
  const rightWallId = "wall-right-01";
  const partitionWallId = "wall-part-01";

  const components: DesignComponent[] = [
    {
      id: "slab-ground-01",
      name: "Ground Plinth Slab",
      componentType: "SLAB",
      layerKey: "slabs",
      floorId: groundFloorId,
      positionMm: { x: 0, y: -150, z: 0 },
      rotationDeg: { x: 0, y: 0, z: 0 },
      dimensionsMm: { width: 8000, height: 150, depth: 9000 },
      materialId: "mat_concrete_m25",
      visible: true,
      locked: false,
      constraints: { attachedToFloorElevation: true },
      schemaVersion: 1,
      quantityMetadata: { wastagePercent: 3 }
    },
    {
      id: frontWallId,
      name: "South Front Wall",
      componentType: "WALL",
      layerKey: "external_walls",
      floorId: groundFloorId,
      positionMm: { x: 0, y: 0, z: 4500 },
      rotationDeg: { x: 0, y: 0, z: 0 },
      dimensionsMm: { width: 8000, height: 3050, depth: 230 },
      materialId: "mat_aac_block",
      visible: true,
      locked: false,
      constraints: { attachedToFloorElevation: true },
      schemaVersion: 1,
      quantityMetadata: { wastagePercent: 5 }
    },
    {
      id: backWallId,
      name: "North Rear Wall",
      componentType: "WALL",
      layerKey: "external_walls",
      floorId: groundFloorId,
      positionMm: { x: 0, y: 0, z: -4500 },
      rotationDeg: { x: 0, y: 0, z: 0 },
      dimensionsMm: { width: 8000, height: 3050, depth: 230 },
      materialId: "mat_aac_block",
      visible: true,
      locked: false,
      constraints: { attachedToFloorElevation: true },
      schemaVersion: 1,
      quantityMetadata: { wastagePercent: 5 }
    },
    {
      id: leftWallId,
      name: "West Side Wall",
      componentType: "WALL",
      layerKey: "external_walls",
      floorId: groundFloorId,
      positionMm: { x: -4000, y: 0, z: 0 },
      rotationDeg: { x: 0, y: 90, z: 0 },
      dimensionsMm: { width: 9000, height: 3050, depth: 230 },
      materialId: "mat_aac_block",
      visible: true,
      locked: false,
      constraints: { attachedToFloorElevation: true },
      schemaVersion: 1,
      quantityMetadata: { wastagePercent: 5 }
    },
    {
      id: rightWallId,
      name: "East Side Wall",
      componentType: "WALL",
      layerKey: "external_walls",
      floorId: groundFloorId,
      positionMm: { x: 4000, y: 0, z: 0 },
      rotationDeg: { x: 0, y: 90, z: 0 },
      dimensionsMm: { width: 9000, height: 3050, depth: 230 },
      materialId: "mat_aac_block",
      visible: true,
      locked: false,
      constraints: { attachedToFloorElevation: true },
      schemaVersion: 1,
      quantityMetadata: { wastagePercent: 5 }
    },
    {
      id: partitionWallId,
      name: "Living / Bedroom Partition",
      componentType: "PARTITION_WALL",
      layerKey: "internal_partitions",
      floorId: groundFloorId,
      positionMm: { x: 0, y: 0, z: 0 },
      rotationDeg: { x: 0, y: 0, z: 0 },
      dimensionsMm: { width: 7770, height: 3050, depth: 115 },
      materialId: "mat_aac_block",
      visible: true,
      locked: false,
      constraints: { attachedToFloorElevation: true },
      schemaVersion: 1,
      quantityMetadata: { wastagePercent: 5 }
    },
    {
      id: "door-main-01",
      name: "Main Teak Entrance Door",
      componentType: "DOOR",
      layerKey: "doors",
      floorId: groundFloorId,
      positionMm: { x: -2000, y: 0, z: 4500 },
      rotationDeg: { x: 0, y: 0, z: 0 },
      dimensionsMm: { width: 1100, height: 2150, depth: 260 },
      materialId: "mat_teak_wood",
      visible: true,
      locked: false,
      constraints: {
        hostWallId: frontWallId,
        offsetAlongWallMm: 1450,
        sillHeightMm: 0
      },
      schemaVersion: 1,
      quantityMetadata: { wastagePercent: 0 }
    },
    {
      id: "win-front-01",
      name: "Living Room Bay Window",
      componentType: "WINDOW",
      layerKey: "windows",
      floorId: groundFloorId,
      positionMm: { x: 1500, y: 900, z: 4500 },
      rotationDeg: { x: 0, y: 0, z: 0 },
      dimensionsMm: { width: 1800, height: 1200, depth: 260 },
      materialId: "mat_tempered_glass",
      visible: true,
      locked: false,
      constraints: {
        hostWallId: frontWallId,
        offsetAlongWallMm: 4600,
        sillHeightMm: 900
      },
      schemaVersion: 1,
      quantityMetadata: { wastagePercent: 0 }
    }
  ];

  return {
    id,
    title,
    schemaVersion: 1,
    plotWidthMm,
    plotDepthMm,
    gridSpacingMm: 500,
    snapEnabled: true,
    gridVisible: true,
    floors: [floor],
    layers: createDefaultLayers(),
    components,
    rooms: [
      {
        id: "room-living-01",
        floorId: groundFloorId,
        name: "Living & Dining Hall",
        roomType: "LIVING",
        xMm: 0,
        zMm: 2250,
        widthMm: 7770,
        depthMm: 4270,
        areaSqMm: 7770 * 4270,
        floorMaterialId: "mat_vitrified_tile",
        wallFinishMaterialId: "mat_exterior_stucco"
      },
      {
        id: "room-master-01",
        floorId: groundFloorId,
        name: "Master Bedroom",
        roomType: "BEDROOM",
        xMm: 0,
        zMm: -2250,
        widthMm: 7770,
        depthMm: 4270,
        areaSqMm: 7770 * 4270,
        floorMaterialId: "mat_italian_marble",
        wallFinishMaterialId: "mat_exterior_stucco"
      }
    ]
  };
}

export interface HomeWizardConfig {
  plotWidthMm?: number;
  plotDepthMm?: number;
  homeStyle?: string;
  floorCount?: number;
  roomFocus?: string;
  exteriorFinish?: string;
  landscapePkg?: string;
}

export function createConfiguredDesignModel(
  id: string,
  title: string,
  config: HomeWizardConfig
): DesignModel {
  const plotW = config.plotWidthMm ?? 12192;
  const plotD = config.plotDepthMm ?? 18288;
  const floorCount = Math.max(1, Math.min(3, config.floorCount ?? 1));
  const base = createStarterDesignModel(id, title, plotW, plotD);

  const finishLower = (config.exteriorFinish ?? "").toLowerCase();
  const wallMat = finishLower.includes("terracotta") || finishLower.includes("brick")
    ? "mat_red_brick"
    : finishLower.includes("stone") || finishLower.includes("limestone")
      ? "mat_exterior_stucco"
      : "mat_aac_block";

  base.components = base.components.map((c) =>
    c.componentType === "WALL" && c.layerKey === "external_walls"
      ? { ...c, materialId: wallMat, name: `${c.name} (${config.homeStyle || "Configured"})` }
      : c
  );

  for (let idx = 1; idx < floorCount; idx++) {
    const floorId = `floor-upper-${idx}`;
    const elev = idx * 3200;
    base.floors.push({
      id: floorId,
      name: idx === 1 ? "First Floor" : `Floor ${idx + 1}`,
      levelIndex: idx,
      elevationMm: elev,
      floorToFloorHeightMm: 3200,
      slabThicknessMm: 150
    });
    base.components.push(
      {
        id: `slab-upper-${idx}`,
        name: `Upper Slab Level ${idx}`,
        componentType: "SLAB",
        layerKey: "slabs",
        floorId,
        positionMm: { x: 0, y: elev - 150, z: 0 },
        rotationDeg: { x: 0, y: 0, z: 0 },
        dimensionsMm: { width: 8000, height: 150, depth: 9000 },
        materialId: "mat_concrete_m25",
        visible: true,
        locked: false,
        constraints: { attachedToFloorElevation: true },
        schemaVersion: 1,
        quantityMetadata: { wastagePercent: 3 }
      },
      {
        id: `wall-upper-front-${idx}`,
        name: `Level ${idx} Front Elevation Wall`,
        componentType: "WALL",
        layerKey: "external_walls",
        floorId,
        positionMm: { x: 0, y: elev, z: 4500 },
        rotationDeg: { x: 0, y: 0, z: 0 },
        dimensionsMm: { width: 8000, height: 3050, depth: 230 },
        materialId: wallMat,
        visible: true,
        locked: false,
        constraints: { attachedToFloorElevation: true },
        schemaVersion: 1,
        quantityMetadata: { wastagePercent: 5 }
      }
    );
    base.rooms.push({
      id: `room-upper-bed-${idx}`,
      floorId,
      name: config.roomFocus ? `${config.roomFocus} Suite L${idx}` : `Upper Bedroom L${idx}`,
      roomType: "BEDROOM",
      xMm: 0,
      zMm: 0,
      widthMm: 7600,
      depthMm: 8600,
      areaSqMm: 7600 * 8600,
      floorMaterialId: "mat_vitrified_tile",
      wallFinishMaterialId: wallMat
    });
  }

  const landscapeLower = (config.landscapePkg ?? "").toLowerCase();
  const topFloorId = base.floors[base.floors.length - 1]?.id ?? base.floors[0]?.id ?? "floor-ground-0";
  if (landscapeLower.includes("solar")) {
    base.components.push({
      id: "solar-wizard-01",
      name: "Rooftop Solar Array (Wizard)",
      componentType: "SOLAR_PANEL",
      layerKey: "solar",
      floorId: topFloorId,
      positionMm: { x: 0, y: floorCount * 3200 + 80, z: 0 },
      rotationDeg: { x: 0, y: 0, z: 0 },
      dimensionsMm: { width: 3200, height: 80, depth: 2000 },
      materialId: "mat_solar_pv",
      visible: true,
      locked: false,
      constraints: {},
      schemaVersion: 1,
      quantityMetadata: { wastagePercent: 0 }
    });
  }

  return base;
}
