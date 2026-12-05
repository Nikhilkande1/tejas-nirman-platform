"use client";

import React, { useEffect, useMemo, useRef } from "react";
import * as THREE from "three";
import { Canvas, useThree } from "@react-three/fiber";
import {
  Grid,
  OrbitControls,
  OrthographicCamera,
  PerspectiveCamera,
  TransformControls
} from "@react-three/drei";
import {
  DEFAULT_MATERIALS,
  resolveComponentWorldTransform,
  type DesignComponent,
  type DesignModel
} from "@tejas-nirman/design-engine";
import { useStudioStore, type StudioCameraPreset } from "@/lib/studio-store";

const MM_TO_M = 0.001;

function getCameraPresetPosition(preset: StudioCameraPreset, plotWidthMm: number, plotDepthMm: number) {
  const maxSpanM = Math.max(plotWidthMm, plotDepthMm) * MM_TO_M;
  const dist = Math.max(14, maxSpanM * 1.15);
  switch (preset) {
    case "top":
      return new THREE.Vector3(0, dist * 1.35, 0.01);
    case "front":
      return new THREE.Vector3(0, 5, dist);
    case "back":
      return new THREE.Vector3(0, 5, -dist);
    case "left":
      return new THREE.Vector3(-dist, 5, 0);
    case "right":
      return new THREE.Vector3(dist, 5, 0);
    case "iso":
    default:
      return new THREE.Vector3(dist * 0.78, dist * 0.62, dist * 0.85);
  }
}

function CameraPresetController() {
  const { camera } = useThree();
  const cameraPreset = useStudioStore((s) => s.cameraPreset);
  const cameraPresetNonce = useStudioStore((s) => s.cameraPresetNonce);
  const plotWidthMm = useStudioStore((s) => s.history.present.plotWidthMm);
  const plotDepthMm = useStudioStore((s) => s.history.present.plotDepthMm);

  useEffect(() => {
    const targetPos = getCameraPresetPosition(cameraPreset, plotWidthMm, plotDepthMm);
    camera.position.copy(targetPos);
    camera.lookAt(0, 1.5, 0);
    camera.updateProjectionMatrix();
  }, [camera, cameraPreset, cameraPresetNonce, plotWidthMm, plotDepthMm]);

  return null;
}

interface StudioMeshProps {
  component: DesignComponent;
  model: DesignModel;
  isSelected: boolean;
  isLocked: boolean;
  canEdit: boolean;
  explodedOffsetMm: number;
  transformMode: "translate" | "rotate" | "scale";
  measureMode: boolean;
  lowPerfMode: boolean;
  clippingPlane: THREE.Plane | null;
  onSelect: () => void;
  onMeasureClick: (ptMm: { x: number; y: number; z: number }) => void;
}

function StudioComponentMesh({
  component,
  model,
  isSelected,
  isLocked,
  canEdit,
  explodedOffsetMm,
  transformMode,
  measureMode,
  lowPerfMode,
  clippingPlane,
  onSelect,
  onMeasureClick
}: StudioMeshProps) {
  const meshRef = useRef<THREE.Mesh>(null);
  const updateComponent = useStudioStore((s) => s.updateComponent);

  const world = useMemo(
    () => resolveComponentWorldTransform(component, model, explodedOffsetMm),
    [component, model, explodedOffsetMm]
  );

  const materialPreset = useMemo(
    () => DEFAULT_MATERIALS.find((m) => m.id === component.materialId),
    [component.materialId]
  );

  const wM = Math.max(0.05, component.dimensionsMm.width * MM_TO_M);
  const hM = Math.max(0.05, component.dimensionsMm.height * MM_TO_M);
  const dM = Math.max(0.05, component.dimensionsMm.depth * MM_TO_M);

  // Position center vertically from floor elevation + half height (boxes are centered in Three.js)
  const posX = world.positionMm.x * MM_TO_M;
  const posY = world.positionMm.y * MM_TO_M + hM / 2;
  const posZ = world.positionMm.z * MM_TO_M;

  const rotX = THREE.MathUtils.degToRad(world.rotationDeg.x);
  const rotY = THREE.MathUtils.degToRad(world.rotationDeg.y);
  const rotZ = THREE.MathUtils.degToRad(world.rotationDeg.z);

  const color =
    component.componentType === "WINDOW"
      ? "#BAE6FD"
      : component.componentType === "DOOR"
        ? "#A16207"
        : materialPreset?.colorHex ?? "#E2E8F0";

  const isTransparent = component.componentType === "WINDOW";

  const handleTransformEnd = () => {
    const obj = meshRef.current;
    if (!obj || isLocked || !canEdit) return;

    const floor = model.floors.find((f) => f.id === component.floorId);
    const floorElevMm = floor ? floor.elevationMm : 0;

    if (transformMode === "translate") {
      if (component.componentType === "DOOR" || component.componentType === "WINDOW") {
        // Re-project opening drag onto host wall axis
        const hostWall = model.components.find((c) => c.id === component.constraints.hostWallId);
        if (hostWall) {
          const nextWorldXMm = obj.position.x / MM_TO_M;
          const nextWorldZMm = obj.position.z / MM_TO_M;
          const rad = (hostWall.rotationDeg.y * Math.PI) / 180;
          const dx = nextWorldXMm - hostWall.positionMm.x;
          const dz = nextWorldZMm - hostWall.positionMm.z;
          const localX = dx * Math.cos(rad) - dz * Math.sin(rad);
          const rawOffset = localX + hostWall.dimensionsMm.width / 2 - component.dimensionsMm.width / 2;
          const clampedOffset = Math.max(
            0,
            Math.min(hostWall.dimensionsMm.width - component.dimensionsMm.width, Math.round(rawOffset))
          );
          const rawSill = Math.round((obj.position.y - hM / 2) / MM_TO_M - floorElevMm - explodedOffsetMm);
          const clampedSill = Math.max(
            0,
            Math.min(hostWall.dimensionsMm.height - component.dimensionsMm.height, rawSill)
          );
          updateComponent(component.id, {
            constraints: {
              ...component.constraints,
              offsetAlongWallMm: clampedOffset,
              sillHeightMm: clampedSill
            }
          });
        }
      } else {
        const nextYBase = Math.max(
          0,
          Math.round((obj.position.y - hM / 2) / MM_TO_M - floorElevMm - explodedOffsetMm)
        );
        updateComponent(
          component.id,
          {
            positionMm: {
              x: Math.round(obj.position.x / MM_TO_M),
              y: component.constraints.attachedToFloorElevation ? component.positionMm.y : nextYBase,
              z: Math.round(obj.position.z / MM_TO_M)
            }
          },
          { applySnap: true }
        );
      }
    } else if (transformMode === "rotate") {
      updateComponent(component.id, {
        rotationDeg: {
          x: Math.round(THREE.MathUtils.radToDeg(obj.rotation.x)),
          y: Math.round(THREE.MathUtils.radToDeg(obj.rotation.y)),
          z: Math.round(THREE.MathUtils.radToDeg(obj.rotation.z))
        }
      });
    } else if (transformMode === "scale") {
      const nextW = Math.max(100, Math.round(component.dimensionsMm.width * obj.scale.x));
      const nextH = Math.max(100, Math.round(component.dimensionsMm.height * obj.scale.y));
      const nextD = Math.max(50, Math.round(component.dimensionsMm.depth * obj.scale.z));
      obj.scale.set(1, 1, 1);
      updateComponent(component.id, {
        dimensionsMm: { width: nextW, height: nextH, depth: nextD }
      });
    }
  };

  const meshNode = (
    <mesh
      ref={meshRef}
      position={[posX, posY, posZ]}
      rotation={[rotX, rotY, rotZ]}
      castShadow={!lowPerfMode}
      receiveShadow={!lowPerfMode}
      onClick={(e) => {
        e.stopPropagation();
        if (measureMode) {
          onMeasureClick({
            x: Math.round(e.point.x / MM_TO_M),
            y: Math.round(e.point.y / MM_TO_M),
            z: Math.round(e.point.z / MM_TO_M)
          });
          return;
        }
        onSelect();
      }}
    >
      <boxGeometry args={[wM, hM, dM]} />
      <meshStandardMaterial
        color={color}
        roughness={materialPreset?.roughness ?? 0.75}
        metalness={materialPreset?.metalness ?? 0.05}
        transparent={isTransparent}
        opacity={isTransparent ? 0.6 : 1}
        emissive={isSelected ? "#6685F0" : "#000000"}
        emissiveIntensity={isSelected ? 0.16 : 0}
        clippingPlanes={clippingPlane ? [clippingPlane] : []}
      />
    </mesh>
  );

  if (isSelected && canEdit && !isLocked && !measureMode) {
    return (
      <TransformControls
        mode={transformMode}
        onMouseUp={handleTransformEnd}
        showY={component.componentType !== "SLAB"}
      >
        {meshNode}
      </TransformControls>
    );
  }

  return meshNode;
}

export function StudioViewport3D({ canEdit }: { canEdit: boolean }) {
  const model = useStudioStore((s) => s.history.present);
  const selectedComponentId = useStudioStore((s) => s.selectedComponentId);
  const transformMode = useStudioStore((s) => s.transformMode);
  const cameraProjection = useStudioStore((s) => s.cameraProjection);
  const sectionEnabled = useStudioStore((s) => s.sectionEnabled);
  const sectionHeightMm = useStudioStore((s) => s.sectionHeightMm);
  const explodedEnabled = useStudioStore((s) => s.explodedEnabled);
  const explodedOffsetMm = useStudioStore((s) => s.explodedOffsetMm);
  const measureMode = useStudioStore((s) => s.measureMode);
  const measurePointsMm = useStudioStore((s) => s.measurePointsMm);
  const lowPerfMode = useStudioStore((s) => s.lowPerfMode);

  const selectComponent = useStudioStore((s) => s.selectComponent);
  const addMeasurePointMm = useStudioStore((s) => s.addMeasurePointMm);

  const layerMap = useMemo(
    () => new Map(model.layers.map((l) => [l.layerKey, l])),
    [model.layers]
  );

  const clippingPlane = useMemo(() => {
    if (!sectionEnabled) return null;
    return new THREE.Plane(new THREE.Vector3(0, -1, 0), sectionHeightMm * MM_TO_M);
  }, [sectionEnabled, sectionHeightMm]);

  const visibleComponents = useMemo(
    () =>
      model.components.filter((c) => {
        if (!c.visible) return false;
        const layer = layerMap.get(c.layerKey);
        return layer ? layer.visible : true;
      }),
    [model.components, layerMap]
  );

  const plotWM = model.plotWidthMm * MM_TO_M;
  const plotDM = model.plotDepthMm * MM_TO_M;
  const gridStepM = Math.max(0.1, model.gridSpacingMm * MM_TO_M);
  const activeExplodeMm = explodedEnabled ? explodedOffsetMm : 0;

  return (
    <div className="relative h-full w-full bg-gradient-to-br from-[#F4F7FE] via-[#EEF3FC] to-[#E5ECFA]">
      <Canvas
        shadows={!lowPerfMode}
        dpr={lowPerfMode ? [1, 1] : [1, 2]}
        gl={{ localClippingEnabled: true, antialias: !lowPerfMode }}
        onPointerMissed={() => selectComponent(null)}
      >
        <color attach="background" args={["#EEF3FC"]} />

        {cameraProjection === "perspective" ? (
          <PerspectiveCamera makeDefault position={[14, 11, 15]} fov={45} near={0.1} far={250} />
        ) : (
          <OrthographicCamera makeDefault position={[14, 12, 15]} zoom={36} near={-100} far={250} />
        )}

        <CameraPresetController />

        <ambientLight intensity={0.75} />
        <directionalLight
          position={[18, 26, 16]}
          intensity={1.15}
          castShadow={!lowPerfMode}
          shadow-mapSize={[1024, 1024]}
        />
        <directionalLight position={[-12, 10, -14]} intensity={0.35} />

        {/* Ground Terrain & Plot Boundary */}
        <mesh
          rotation={[-Math.PI / 2, 0, 0]}
          position={[0, -0.02, 0]}
          receiveShadow={!lowPerfMode}
          onClick={(e) => {
            if (measureMode) {
              e.stopPropagation();
              addMeasurePointMm({
                x: Math.round(e.point.x / MM_TO_M),
                y: 0,
                z: Math.round(e.point.z / MM_TO_M)
              });
            }
          }}
        >
          <planeGeometry args={[plotWM, plotDM]} />
          <meshStandardMaterial color="#E4ECFA" roughness={0.95} />
        </mesh>

        {/* Plot perimeter border */}
        <lineLoop position={[0, 0.01, 0]}>
          <bufferGeometry>
            <bufferAttribute
              attach="attributes-position"
              args={[
                new Float32Array([
                  -plotWM / 2,
                  0,
                  -plotDM / 2,
                  plotWM / 2,
                  0,
                  -plotDM / 2,
                  plotWM / 2,
                  0,
                  plotDM / 2,
                  -plotWM / 2,
                  0,
                  plotDM / 2
                ]),
                3
              ]}
            />
          </bufferGeometry>
          <lineBasicMaterial color="#5D7CE6" />
        </lineLoop>

        {model.gridVisible && (
          <Grid
            args={[Math.max(24, plotWM + 8), Math.max(24, plotDM + 8)]}
            cellSize={gridStepM}
            cellThickness={0.5}
            cellColor="#CBD5E1"
            sectionSize={1}
            sectionThickness={1}
            sectionColor="#94A3B8"
            fadeDistance={55}
            position={[0, 0.002, 0]}
          />
        )}

        {/* Parametric Components */}
        {visibleComponents.map((comp) => {
          const layer = layerMap.get(comp.layerKey);
          const locked = comp.locked || Boolean(layer?.locked);
          return (
            <StudioComponentMesh
              key={comp.id}
              component={comp}
              model={model}
              isSelected={selectedComponentId === comp.id}
              isLocked={locked}
              canEdit={canEdit}
              explodedOffsetMm={activeExplodeMm}
              transformMode={transformMode}
              measureMode={measureMode}
              lowPerfMode={lowPerfMode}
              clippingPlane={clippingPlane}
              onSelect={() => selectComponent(comp.id)}
              onMeasureClick={addMeasurePointMm}
            />
          );
        })}

        {/* Measurement markers */}
        {measurePointsMm.map((pt, idx) => (
          <mesh key={idx} position={[pt.x * MM_TO_M, pt.y * MM_TO_M + 0.08, pt.z * MM_TO_M]}>
            <sphereGeometry args={[0.14, 16, 16]} />
            <meshStandardMaterial color="#D97706" />
          </mesh>
        ))}

        <OrbitControls makeDefault enableDamping dampingFactor={0.08} maxPolarAngle={Math.PI / 2 - 0.02} />
      </Canvas>

      {/* Viewport Frosted Glass HUD Pill */}
      <div className="pointer-events-none absolute bottom-3 left-3 flex items-center gap-2 rounded-full tn-glass-dock px-3.5 py-1.5 text-[11px] font-medium text-[#1E2433]">
        <span>Orbit: Left-drag</span>
        <span>·</span>
        <span>Pan: Right-drag</span>
        <span>·</span>
        <span>Zoom: Scroll</span>
        <span>·</span>
        <span className="text-[#6685F0] font-semibold">
          Plot: {(model.plotWidthMm / 1000).toFixed(1)}m × {(model.plotDepthMm / 1000).toFixed(1)}m
        </span>
      </div>
    </div>
  );
}
