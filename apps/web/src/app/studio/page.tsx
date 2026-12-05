"use client";

import React, { useState } from "react";
import Link from "next/link";
import { useRouter } from "next/navigation";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { Box, ExternalLink, Plus, Ruler } from "lucide-react";
import type { CreateDesignRequest, DesignDetailView, DesignSummaryView } from "@tejas-nirman/contracts";
import { createStarterDesignModel } from "@tejas-nirman/design-engine";
import { Alert, Button, Card, EmptyState, Input, Label, Skeleton } from "@tejas-nirman/ui";
import { EnterpriseShell } from "@/components/AppShell";
import { apiRequest, ApiClientError } from "@/lib/api-client";
import { useAuth } from "@/lib/auth-provider";

export default function StudioDashboardPage() {
  const router = useRouter();
  const queryClient = useQueryClient();
  const { user, hasPermission } = useAuth();
  const orgId = user?.activeOrganizationId;
  const canManage = hasPermission("design:manage");

  const [title, setTitle] = useState("G+1 Residence Concept");
  const [plotWidthMm, setPlotWidthMm] = useState("12000");
  const [plotDepthMm, setPlotDepthMm] = useState("18000");
  const [formError, setFormError] = useState<string | null>(null);

  const designsQuery = useQuery({
    queryKey: ["designs", orgId],
    enabled: Boolean(orgId),
    queryFn: async () => {
      const res = await apiRequest<DesignSummaryView[]>(`/orgs/${orgId}/designs`);
      return res.data;
    }
  });

  const createMutation = useMutation({
    mutationFn: async () => {
      const w = Math.max(4000, Math.min(200000, Number(plotWidthMm) || 12000));
      const d = Math.max(4000, Math.min(200000, Number(plotDepthMm) || 18000));
      const starter = createStarterDesignModel("new-design", title.trim() || "New Residence", w, d);
      const req: CreateDesignRequest = {
        title: starter.title,
        plotWidthMm: starter.plotWidthMm,
        plotDepthMm: starter.plotDepthMm,
        initialModel: {
          title: starter.title,
          schemaVersion: starter.schemaVersion,
          plotWidthMm: starter.plotWidthMm,
          plotDepthMm: starter.plotDepthMm,
          gridSpacingMm: starter.gridSpacingMm,
          snapEnabled: starter.snapEnabled,
          gridVisible: starter.gridVisible,
          floors: starter.floors,
          layers: starter.layers,
          components: starter.components,
          rooms: starter.rooms
        }
      };
      const res = await apiRequest<DesignDetailView>(`/orgs/${orgId}/designs`, {
        method: "POST",
        body: JSON.stringify(req)
      });
      return res.data;
    },
    onSuccess: async (created) => {
      await queryClient.invalidateQueries({ queryKey: ["designs", orgId] });
      router.push(`/studio/${created.id}`);
    },
    onError: (err) => {
      setFormError(err instanceof ApiClientError ? err.message : "Failed to create parametric design.");
    }
  });

  return (
    <EnterpriseShell>
      <div className="space-y-6">
        <div className="flex flex-wrap items-center justify-between gap-4">
          <div>
            <h1 className="font-display text-2xl font-bold text-[#21281D]">
              Tejas Nirman 3D Design Studio
            </h1>
            <p className="mt-1 text-sm text-[#5C6556]">
              Parametric millimetre architectural modeling, 2D floor plans, versioned snapshots, and indicative BOQ estimation.
            </p>
          </div>
        </div>

        <Alert tone="info">
          All 3D models and derived BOQ quantities provide indicative planning estimates only and are not certified architectural or structural engineering deliverables.
        </Alert>

        {canManage && (
          <Card className="p-5">
            <h2 className="text-base font-semibold text-[#21281D]">Create New Parametric Design</h2>
            {formError && (
              <Alert tone="error" className="mt-3">
                {formError}
              </Alert>
            )}
            <form
              className="mt-4 grid gap-4 md:grid-cols-4"
              onSubmit={(e) => {
                e.preventDefault();
                setFormError(null);
                createMutation.mutate();
              }}
            >
              <div className="md:col-span-2">
                <Label htmlFor="design-title">Design Title</Label>
                <Input
                  id="design-title"
                  value={title}
                  onChange={(e) => setTitle(e.target.value)}
                  required
                  minLength={2}
                  maxLength={180}
                />
              </div>
              <div>
                <Label htmlFor="plot-width">Plot Width (mm)</Label>
                <Input
                  id="plot-width"
                  type="number"
                  min={4000}
                  max={200000}
                  value={plotWidthMm}
                  onChange={(e) => setPlotWidthMm(e.target.value)}
                  required
                />
              </div>
              <div>
                <Label htmlFor="plot-depth">Plot Depth (mm)</Label>
                <Input
                  id="plot-depth"
                  type="number"
                  min={4000}
                  max={200000}
                  value={plotDepthMm}
                  onChange={(e) => setPlotDepthMm(e.target.value)}
                  required
                />
              </div>
              <div className="md:col-span-4 flex justify-end">
                <Button type="submit" disabled={createMutation.isPending || !orgId}>
                  <Plus className="h-4 w-4" />
                  {createMutation.isPending ? "Creating Studio Workspace..." : "Launch New 3D Model"}
                </Button>
              </div>
            </form>
          </Card>
        )}

        <Card className="p-5">
          <div className="mb-4 flex items-center justify-between">
            <h2 className="text-base font-semibold text-[#21281D]">Organization Parametric Models</h2>
            <span className="text-xs text-[#5C6556]">
              {designsQuery.data?.length ?? 0} model(s)
            </span>
          </div>

          {designsQuery.isLoading ? (
            <div className="grid gap-3 md:grid-cols-3">
              <Skeleton className="h-28" />
              <Skeleton className="h-28" />
              <Skeleton className="h-28" />
            </div>
          ) : designsQuery.isError ? (
            <Alert tone="error">Could not load designs for your organization.</Alert>
          ) : !designsQuery.data || designsQuery.data.length === 0 ? (
            <EmptyState
              icon={<Box className="h-6 w-6 text-[#3F5928]" />}
              title="No parametric designs yet"
              description="Create your first G+1 starter residence above to launch the interactive 3D & 2D Design Studio."
            />
          ) : (
            <div className="grid gap-4 md:grid-cols-3">
              {designsQuery.data.map((design) => (
                <div
                  key={design.id}
                  className="flex flex-col justify-between rounded-xl border border-[#E2E8F0] bg-[#FAF7F0] p-4 transition hover:border-[#3F5928]"
                >
                  <div>
                    <div className="flex items-start justify-between gap-2">
                      <h3 className="font-semibold text-[#21281D]">{design.title}</h3>
                      <span className="rounded bg-[#EFF4FF] px-2 py-0.5 font-mono text-[11px] font-medium text-[#3B5BDB]">
                        v{design.currentVersionNumber}
                      </span>
                    </div>
                    <div className="mt-2 flex items-center gap-1.5 text-xs text-[#5C6556]">
                      <Ruler className="h-3.5 w-3.5" />
                      <span>
                        {(design.plotWidthMm / 1000).toFixed(1)}m × {(design.plotDepthMm / 1000).toFixed(1)}m
                      </span>
                    </div>
                    <p className="mt-1 text-[11px] text-[#94A3B8]">
                      Updated {new Date(design.updatedAt).toLocaleString()}
                    </p>
                  </div>
                  <div className="mt-4">
                    <Link
                      href={`/studio/${design.id}`}
                      className="inline-flex w-full items-center justify-center gap-1.5 rounded-lg bg-[#3F5928] px-3 py-2 text-xs font-medium text-white hover:bg-[#4165C2]"
                    >
                      Open in Studio
                      <ExternalLink className="h-3.5 w-3.5" />
                    </Link>
                  </div>
                </div>
              ))}
            </div>
          )}
        </Card>
      </div>
    </EnterpriseShell>
  );
}
