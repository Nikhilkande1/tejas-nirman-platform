export interface DesignVersionSummary {
  id: string;
  versionNumber: number;
  label: string;
  createdByUserId: string;
  createdAt: string;
}

export interface DesignSummaryView {
  id: string;
  organizationId: string;
  projectId: string | null;
  title: string;
  plotWidthMm: number;
  plotDepthMm: number;
  currentVersionNumber: number;
  version: number;
  updatedAt: string;
}

export interface DesignFloorDto {
  id: string;
  name: string;
  levelIndex: number;
  elevationMm: number;
  floorToFloorHeightMm: number;
  slabThicknessMm: number;
}

export interface DesignLayerDto {
  id: string;
  layerKey: string;
  name: string;
  parentLayerKey: string | null;
  sortOrder: number;
  visible: boolean;
  locked: boolean;
}

export interface DesignComponentDto {
  id: string;
  name: string;
  componentType: string;
  layerKey: string;
  floorId: string;
  positionMm: { x: number; y: number; z: number };
  rotationDeg: { x: number; y: number; z: number };
  dimensionsMm: { width: number; height: number; depth: number };
  materialId: string;
  visible: boolean;
  locked: boolean;
  schemaVersion: number;
  constraints: {
    hostWallId?: string | null;
    offsetAlongWallMm?: number | null;
    sillHeightMm?: number | null;
    snapToGridMm?: number | null;
    attachedToFloorElevation?: boolean | null;
  } | null;
  quantityMetadata: {
    wastagePercent: number;
    mappedCatalogCategorySlug?: string | null;
    mappedCatalogProductId?: string | null;
    mappedCatalogProductName?: string | null;
    mappedBoqItemId?: string | null;
    mappedBoqItemCode?: string | null;
    unitOverride?: string | null;
  } | null;
}

export interface DesignRoomDto {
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

export interface SaveDesignPayload {
  title: string;
  schemaVersion: number;
  plotWidthMm: number;
  plotDepthMm: number;
  gridSpacingMm: number;
  snapEnabled: boolean;
  gridVisible: boolean;
  floors: DesignFloorDto[];
  layers: DesignLayerDto[];
  components: DesignComponentDto[];
  rooms: DesignRoomDto[];
  version?: number | null;
}

export interface CreateDesignRequest {
  title: string;
  projectId?: string | null;
  plotWidthMm: number;
  plotDepthMm: number;
  initialModel: SaveDesignPayload;
}

export interface CreateDesignVersionRequest {
  label: string;
}

export interface DesignDetailView extends SaveDesignPayload {
  id: string;
  organizationId: string;
  projectId: string | null;
  currentVersionNumber: number;
  version: number;
  createdAt: string;
  updatedAt: string;
  versions: DesignVersionSummary[];
}
