"use client";

import React, { Suspense, useEffect, useMemo, useState } from "react";
import Link from "next/link";
import { useRouter, useSearchParams } from "next/navigation";
import { useMutation } from "@tanstack/react-query";
import {
  Box,
  Calculator,
  Compass,
  Layers,
  PaintBucket,
  Trees
} from "lucide-react";
import {
  computeIndicativeBoq,
  createConfiguredDesignModel,
  createHistory
} from "@tejas-nirman/design-engine";
import type { CreateDesignRequest, DesignDetailView } from "@tejas-nirman/contracts";
import { Alert, Badge, Button, Card, Input, Label, Select } from "@tejas-nirman/ui";
import { MarketplaceFooter, MarketplaceHeader } from "@/components/public/MarketplaceChrome";
import { PageHeroBanner } from "@/components/public/PageHeroBanner";
import { FloorPlan2DView } from "@/components/studio/FloorPlan2DView";
import { ApiClientError, apiRequest } from "@/lib/api-client";
import { useAuth } from "@/lib/auth-provider";
import { useStudioStore } from "@/lib/studio-store";
import { MEDIA_MANIFEST } from "@/lib/media-manifest";

function BuildYourHomeContent() {
  const router = useRouter();
  const params = useSearchParams();
  const { user, isAuthenticated } = useAuth();

  const [designTitle, setDesignTitle] = useState(
    params.get("title") || "Custom Hyderabad 3D Residence"
  );
  const [plotPreset, setPlotPreset] = useState<"30x40" | "40x60" | "50x80">("40x60");
  const [homeStyle, setHomeStyle] = useState(params.get("style") || "modern-contemporary");
  const [floorCount, setFloorCount] = useState<1 | 2 | 3>(2);
  const [roomFocus, setRoomFocus] = useState("4BHK + Study + Double Living");
  const [exteriorFinish, setExteriorFinish] = useState("Warm Ivory Limestone & Teak Louvers");
  const [landscapePkg, setLandscapePkg] = useState("Solar Pergola + Courtyard Lawn");
  const [launchError, setLaunchError] = useState<string | null>(null);

  const dimsMm = useMemo(() => {
    if (plotPreset === "30x40") return { width: 9144, depth: 12192, sqft: 1200 };
    if (plotPreset === "50x80") return { width: 15240, depth: 24384, sqft: 4000 };
    return { width: 12192, depth: 18288, sqft: 2400 };
  }, [plotPreset]);

  const liveParametricPreview = useMemo(() => {
    const model = createConfiguredDesignModel("preview-model", designTitle, {
      plotWidthMm: dimsMm.width,
      plotDepthMm: dimsMm.depth,
      homeStyle,
      floorCount,
      roomFocus,
      exteriorFinish,
      landscapePkg
    });
    const activeFloorId = model.floors[0]?.id ?? "floor-0";
    const takeoff = computeIndicativeBoq(model);
    const indicativeCostInr = Math.round(dimsMm.sqft * floorCount * 0.65 * 2450);
    return { model, activeFloorId, takeoff, indicativeCostInr };
  }, [designTitle, dimsMm, floorCount, homeStyle, roomFocus, exteriorFinish, landscapePkg]);

  useEffect(() => {
    useStudioStore.setState({
      history: createHistory(liveParametricPreview.model),
      activeFloorId: liveParametricPreview.activeFloorId,
      selectedComponentId: null,
      selectedRoomId: null
    });
  }, [liveParametricPreview]);

  const launchMutation = useMutation({
    mutationFn: async () => {
      const orgId = user?.activeOrganizationId;
      if (!orgId) {
        router.push("/login?next=/build-your-home");
        return null;
      }
      const m = liveParametricPreview.model;
      const req: CreateDesignRequest = {
        title: designTitle.trim() || "Custom Tejas Nirman Residence",
        plotWidthMm: m.plotWidthMm,
        plotDepthMm: m.plotDepthMm,
        initialModel: {
          title: designTitle.trim() || "Custom Tejas Nirman Residence",
          schemaVersion: m.schemaVersion,
          plotWidthMm: m.plotWidthMm,
          plotDepthMm: m.plotDepthMm,
          gridSpacingMm: m.gridSpacingMm,
          snapEnabled: m.snapEnabled,
          gridVisible: m.gridVisible,
          floors: m.floors,
          layers: m.layers,
          components: m.components,
          rooms: m.rooms
        }
      };
      const res = await apiRequest<DesignDetailView>(`/orgs/${orgId}/designs`, {
        method: "POST",
        body: JSON.stringify(req)
      });
      return res.data;
    },
    onSuccess: (created) => {
      if (created?.id) {
        router.push(`/studio/${created.id}`);
      }
    },
    onError: (err) => {
      if (err instanceof ApiClientError && err.status === 401) {
        router.push("/login?next=/build-your-home");
      } else {
        setLaunchError(
          err instanceof Error ? err.message : "Sign in to launch the full persistent 3D Studio workspace."
        );
      }
    }
  });

  return (
    <div className="min-h-screen bg-[#EEF2FA]/40 text-[#1E2433]">
      <MarketplaceHeader />

      <main className="mx-auto max-w-7xl px-4 sm:px-6 lg:px-8 py-10 space-y-8">
        <PageHeroBanner
          eyebrow="Real Parametric 3D Engine · React Three Fiber + Architectural Core"
          badgeText="Live BOQ Takeoff"
          title="Build Your Home in Interactive 3D"
          description="From your first floor plan to the final finishing touch, bring your dream home to life. Configure plot size, style, floors, and finishes, inspect live geometry, and launch directly into the persistent Tejas Nirman 3D Design Studio."
          imageSrc={MEDIA_MANIFEST.foundationBrickworkSite.src}
          imageAlt={MEDIA_MANIFEST.foundationBrickworkSite.alt}
          metrics={[
            { label: "Plot Grid", value: "mm Exact" },
            { label: "Layers", value: "31 Toggles" },
            { label: "BOQ Export", value: "RFQ Linked" }
          ]}
          primaryCta={{ label: "Open Saved 3D Studio Projects", href: "/studio" }}
          secondaryCta={{ label: "Explore 20 Home Styles", href: "/explore-homes" }}
        />

        {launchError && <Alert tone="error">{launchError}</Alert>}

        <div className="grid lg:grid-cols-12 gap-8 items-start">
          {/* Configurator Controls */}
          <Card className="lg:col-span-5 p-6 tn-glass space-y-4">
            <h2 className="font-display text-lg font-bold text-[#1E2433]">
              Configure Your Home Parameters
            </h2>

            <div>
              <Label htmlFor="byh-title">Project / Home Name</Label>
              <Input
                id="byh-title"
                value={designTitle}
                onChange={(e) => setDesignTitle(e.target.value)}
                className="mt-1"
              />
            </div>

            <div className="grid grid-cols-2 gap-3">
              <div>
                <Label htmlFor="byh-plot">Plot Dimensions</Label>
                <Select
                  id="byh-plot"
                  value={plotPreset}
                  onChange={(e) => setPlotPreset(e.target.value as "30x40" | "40x60" | "50x80")}
                  className="mt-1"
                >
                  <option value="30x40">30 × 40 ft (133 sq yds)</option>
                  <option value="40x60">40 × 60 ft (267 sq yds)</option>
                  <option value="50x80">50 × 80 ft (444 sq yds)</option>
                </Select>
              </div>
              <div>
                <Label htmlFor="byh-floors">Floors</Label>
                <Select
                  id="byh-floors"
                  value={String(floorCount)}
                  onChange={(e) => setFloorCount(Number(e.target.value) as 1 | 2 | 3)}
                  className="mt-1"
                >
                  <option value="1">Ground Only (G)</option>
                  <option value="2">Duplex (G+1)</option>
                  <option value="3">Triplex (G+2)</option>
                </Select>
              </div>
            </div>

            <div>
              <Label htmlFor="byh-style">Architectural Style</Label>
              <Select
                id="byh-style"
                value={homeStyle}
                onChange={(e) => setHomeStyle(e.target.value)}
                className="mt-1"
              >
                <option value="modern-contemporary">Modern Contemporary</option>
                <option value="south-indian">South Indian / Telangana Courtyard</option>
                <option value="traditional-indian">Traditional Mangalore-Tile</option>
                <option value="minimalist">Minimalist Duplex</option>
                <option value="eco-friendly">Eco-Friendly Solar Villa</option>
              </Select>
            </div>

            <div>
              <Label htmlFor="byh-rooms">Room Program Customization</Label>
              <Select
                id="byh-rooms"
                value={roomFocus}
                onChange={(e) => setRoomFocus(e.target.value)}
                className="mt-1"
              >
                <option value="3BHK + Study">3 BHK + Home Office Study</option>
                <option value="4BHK + Study + Double Living">4 BHK + Double Living + Puja</option>
                <option value="5BHK Villa + Staff Room">5 BHK Luxury Villa + Staff Quarters</option>
              </Select>
            </div>

            <div>
              <Label htmlFor="byh-finish">Interior &amp; Exterior Finishes</Label>
              <Select
                id="byh-finish"
                value={exteriorFinish}
                onChange={(e) => setExteriorFinish(e.target.value)}
                className="mt-1"
              >
                <option value="Warm Ivory Limestone & Teak Louvers">Warm Ivory Limestone &amp; Teak</option>
                <option value="Deccan Granite & Terracotta">Deccan Granite &amp; Clay Terracotta</option>
                <option value="Exposed Fair-Faced Concrete & Steel">Minimalist Exposed Concrete &amp; Glass</option>
              </Select>
            </div>

            <div>
              <Label htmlFor="byh-landscape">Landscape &amp; Sustainability</Label>
              <Select
                id="byh-landscape"
                value={landscapePkg}
                onChange={(e) => setLandscapePkg(e.target.value)}
                className="mt-1"
              >
                <option value="Solar Pergola + Courtyard Lawn">5 kW Solar Pergola + Courtyard Lawn</option>
                <option value="Plunge Pool + Native Trees">Plunge Pool Deck + Native Trees</option>
                <option value="Perimeter Rainwater + EV Porch">Rainwater Recharge + EV Charging Bay</option>
              </Select>
            </div>

            <div className="rounded-2xl tn-glass-gold p-4 space-y-1.5">
              <div className="flex items-center gap-1.5 text-xs font-semibold text-[#6685F0]">
                <Calculator className="h-4 w-4" /> Live Indicative Cost Estimate
              </div>
              <div className="font-display text-2xl font-bold text-[#1E2433]">
                ₹{(liveParametricPreview.indicativeCostInr / 100000).toFixed(1)} Lakhs
              </div>
              <p className="text-[11px] text-[#636E85]">
                Engine-derived takeoff includes {liveParametricPreview.takeoff.lines.length} indicative BOQ line groups.
                Not an engineering certification.
              </p>
            </div>

            <div className="space-y-2 pt-1">
              <Button
                type="button"
                disabled={launchMutation.isPending}
                onClick={() => {
                  if (!isAuthenticated || !user?.activeOrganizationId) {
                    router.push("/login?redirect=/studio");
                    return;
                  }
                  launchMutation.mutate();
                }}
                className="w-full py-3"
              >
                <Box className="h-4 w-4 mr-2 text-[#DCE5FF]" />
                {launchMutation.isPending
                  ? "Creating 3D Project..."
                  : "Start Designing Your Home"}
              </Button>
              {!isAuthenticated && (
                <p className="text-[11px] text-center text-[#636E85]">
                  Opens sign-in / demo workspace so your parametric 3D model persists to PostgreSQL.
                </p>
              )}
            </div>
          </Card>

          {/* Live Parametric Design Engine Preview */}
          <Card className="lg:col-span-7 p-6 tn-glass space-y-4">
            <div className="flex flex-wrap items-center justify-between gap-2">
              <div>
                <div className="text-xs font-semibold uppercase tracking-wider text-[#6685F0]">
                  Interactive Parametric Plan Preview (@tejas-nirman/design-engine)
                </div>
                <h2 className="font-display text-lg font-bold text-[#1E2433]">
                  {designTitle} · {dimsMm.width}×{dimsMm.depth} mm
                </h2>
              </div>
              <Badge tone="sky">
                {homeStyle} · {floorCount} {floorCount === 1 ? "Floor" : "Floors"}
              </Badge>
            </div>

            <div className="relative h-[420px] rounded-2xl overflow-hidden border border-white/80 bg-[#F4F6EE]/70">
              <FloorPlan2DView canEdit={false} />
              <div className="pointer-events-none absolute top-3 right-3 rounded-2xl tn-glass px-3 py-2 text-[11px]">
                <div className="font-semibold text-[#5D7CE6]">Live Parametric Summary</div>
                <div className="text-[#636E85]">{dimsMm.sqft} sq ft · {floorCount} Floor(s)</div>
              </div>
            </div>

            <div className="grid sm:grid-cols-3 gap-3 text-xs">
              <div className="rounded-xl tn-glass-soft p-3 flex items-start gap-2">
                <Compass className="h-4 w-4 text-[#5D7CE6] shrink-0 mt-0.5" />
                <div>
                  <div className="font-semibold text-[#1E2433]">Room Program</div>
                  <div className="text-[#636E85]">{roomFocus}</div>
                </div>
              </div>
              <div className="rounded-xl tn-glass-soft p-3 flex items-start gap-2">
                <PaintBucket className="h-4 w-4 text-[#6685F0] shrink-0 mt-0.5" />
                <div>
                  <div className="font-semibold text-[#1E2433]">Exterior Finish</div>
                  <div className="text-[#636E85]">{exteriorFinish}</div>
                </div>
              </div>
              <div className="rounded-xl tn-glass-soft p-3 flex items-start gap-2">
                <Trees className="h-4 w-4 text-[#5D7CE6] shrink-0 mt-0.5" />
                <div>
                  <div className="font-semibold text-[#1E2433]">Landscape &amp; Solar</div>
                  <div className="text-[#636E85]">{landscapePkg}</div>
                </div>
              </div>
            </div>

            <div className="rounded-xl tn-glass-gold p-3 flex flex-wrap items-center justify-between gap-2 text-xs">
              <span className="inline-flex items-center gap-1.5 font-medium text-[#1E2433]">
                <Layers className="h-4 w-4 text-[#6685F0]" />
                Full 3D Viewport, 31 Layer Toggles, Undo/Redo, Wall Snapping &amp; BOQ Export live in Studio
              </span>
              <Link href="/studio" className="font-semibold text-[#5D7CE6] hover:underline">
                Open 3D Workspace →
              </Link>
            </div>
          </Card>
        </div>
      </main>

      <MarketplaceFooter />
    </div>
  );
}

export default function BuildYourHomePage() {
  return (
    <Suspense fallback={<div className="min-h-screen bg-[#EEF2FA]" />}>
      <BuildYourHomeContent />
    </Suspense>
  );
}
