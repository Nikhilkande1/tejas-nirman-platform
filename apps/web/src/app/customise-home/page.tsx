"use client";

import React, { useEffect, useMemo, useState } from "react";
import Link from "next/link";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import {
  CheckCircle2,
  Compass,
  FileSpreadsheet,
  Landmark,
  Plus,
  Sparkles,
  Trash2
} from "lucide-react";
import type {
  CustomerProjectProgressView,
  ProjectServiceSummaryResponse,
  ProjectView,
  ServiceSummaryView
} from "@tejas-nirman/contracts";
import { Alert, Badge, Button, Card, EmptyState, Input, Label, Select, Skeleton } from "@tejas-nirman/ui";
import { MarketplaceFooter, MarketplaceHeader } from "@/components/public/MarketplaceChrome";
import { PageHeroBanner } from "@/components/public/PageHeroBanner";
import { SmartImage } from "@/components/ui/SmartImage";
import { ApiClientError, apiRequest } from "@/lib/api-client";
import { useAuth } from "@/lib/auth-provider";
import { MEDIA_MANIFEST } from "@/lib/media-manifest";

const FEATURE_QUICK_ADD_SLUGS = [
  "complete-house-construction",
  "vastu-consultation",
  "residential-passenger-elevators",
  "outdoor-swimming-pools",
  "private-home-theatres",
  "private-home-gyms",
  "modular-kitchens",
  "master-bedroom-design",
  "luxury-bathroom-design",
  "complete-home-automation",
  "rooftop-solar-systems",
  "garden-landscaping"
];

export default function CustomiseHomePage() {
  const { user, isAuthenticated, hasPermission } = useAuth();
  const orgId = user?.activeOrganizationId;
  const queryClient = useQueryClient();

  const [selectedProjectId, setSelectedProjectId] = useState("");
  const [selectedServiceSlug, setSelectedServiceSlug] = useState("outdoor-swimming-pools");
  const [quantity, setQuantity] = useState("1");
  const [dimensionsNote, setDimensionsNote] = useState("East-facing plot, Vastu quadrant placement verified");
  const [msg, setMsg] = useState<string | null>(null);
  const [err, setErr] = useState<string | null>(null);

  const catalogQuery = useQuery({
    queryKey: ["services", "customise-quick"],
    queryFn: async () => (await apiRequest<ServiceSummaryView[]>("/services?limit=200")).data
  });

  const orgProjectsQuery = useQuery({
    queryKey: ["org", orgId, "projects"],
    enabled: Boolean(isAuthenticated && orgId),
    queryFn: async () => (await apiRequest<ProjectView[]>(`/orgs/${orgId}/projects`)).data
  });

  const customerProjectsQuery = useQuery({
    queryKey: ["my", "projects"],
    enabled: Boolean(isAuthenticated && !orgId),
    queryFn: async () => (await apiRequest<CustomerProjectProgressView[]>("/my/projects")).data
  });

  const projects = useMemo(
    () => (orgId ? orgProjectsQuery.data : customerProjectsQuery.data) ?? [],
    [orgId, orgProjectsQuery.data, customerProjectsQuery.data]
  );

  useEffect(() => {
    if (!selectedProjectId && projects.length > 0) {
      setSelectedProjectId(projects[0]!.id);
    }
  }, [projects, selectedProjectId]);

  const selectionsQuery = useQuery({
    queryKey: ["project", selectedProjectId, "service-selections"],
    enabled: Boolean(isAuthenticated && selectedProjectId),
    queryFn: async () =>
      (await apiRequest<ProjectServiceSummaryResponse>(`/projects/${selectedProjectId}/service-selections`)).data
  });

  const quickServices = (catalogQuery.data ?? []).filter(
    (s) => FEATURE_QUICK_ADD_SLUGS.includes(s.slug) || s.featured
  );

  const addMutation = useMutation({
    mutationFn: async (serviceId: string) =>
      (
        await apiRequest<ProjectServiceSummaryResponse>(`/projects/${selectedProjectId}/service-selections`, {
          method: "POST",
          body: JSON.stringify({
            serviceId,
            quantity: Number(quantity) || 1,
            configuredDimensionsJson: JSON.stringify({ specification: dimensionsNote }),
            notes: dimensionsNote
          })
        })
      ).data,
    onSuccess: async () => {
      setErr(null);
      setMsg("Service and BOM cost breakdown added to your home project.");
      await queryClient.invalidateQueries({ queryKey: ["project", selectedProjectId, "service-selections"] });
    },
    onError: (e) => setErr(e instanceof ApiClientError ? e.message : "Failed to add service.")
  });

  const removeMutation = useMutation({
    mutationFn: async (selectionId: string) =>
      (
        await apiRequest<ProjectServiceSummaryResponse>(
          `/projects/${selectedProjectId}/service-selections/${selectionId}`,
          { method: "DELETE" }
        )
      ).data,
    onSuccess: async () => {
      setErr(null);
      await queryClient.invalidateQueries({ queryKey: ["project", selectedProjectId, "service-selections"] });
    }
  });

  const syncBoqMutation = useMutation({
    mutationFn: async () =>
      (
        await apiRequest<{ id: string; title: string; versionNumber: number }>(
          `/projects/${selectedProjectId}/service-selections/sync-to-boq`,
          { method: "POST" }
        )
      ).data,
    onSuccess: (boq) => {
      setErr(null);
      setMsg(`Synced selections to BOQ v${boq.versionNumber}: ${boq.title}.`);
    },
    onError: (e) => setErr(e instanceof ApiClientError ? e.message : "Unable to sync to BOQ.")
  });

  const chosenService = (catalogQuery.data ?? []).find((s) => s.slug === selectedServiceSlug) ?? quickServices[0];

  return (
    <div className="min-h-screen bg-[#EEF2FA]/45 text-[#1E2433]">
      <MarketplaceHeader />

      <main className="mx-auto max-w-7xl px-4 sm:px-6 lg:px-8 py-10 space-y-10">
        <PageHeroBanner
          eyebrow="Vastu Paradise Home Customiser · 24 Categories · Real-Time Cost Split"
          badgeText="Core vs Luxury Bank Breakdown"
          title="Customise Your Home & Features"
          description="Select rooms, elevators, pools, home theatres, kitchens, solar, and smart automation into your residential project. View live Core vs Optional Luxury cost breakdowns and push BOM templates straight to Procurement BOQs."
          imageSrc={MEDIA_MANIFEST.luxuryLivingKitchen.src}
          imageAlt={MEDIA_MANIFEST.luxuryLivingKitchen.alt}
          metrics={[
            { label: "Cost Split", value: "Core vs Luxury" },
            { label: "3D Geometry", value: "Parametric Link" },
            { label: "Vastu Check", value: "All Quadrants" }
          ]}
          primaryCta={{ label: "Open 3D Spatial Studio", href: "/studio" }}
          secondaryCta={{ label: "Browse All 24 Categories", href: "/services" }}
        />

        {msg && <Alert tone="success">{msg}</Alert>}
        {err && <Alert tone="error">{err}</Alert>}

        {!isAuthenticated ? (
          <Card tone="sky" className="p-6 flex flex-wrap items-center justify-between gap-4">
            <div className="space-y-1">
              <h2 className="font-display text-lg font-bold text-[#1E2433]">Sign in to Save Customisations to a Project</h2>
              <p className="text-xs text-[#636E85]">
                Homeowners and builders can customize rooms, swimming pools, elevators, and solar packages into tracked project estimates.
              </p>
            </div>
            <Link href="/login?next=/customise-home">
              <Button>Login / Register</Button>
            </Link>
          </Card>
        ) : (
          <div className="grid gap-6 lg:grid-cols-12">
            {/* Left Configurator */}
            <Card tone="sky" className="lg:col-span-5 p-6 space-y-4">
              <div className="flex items-center gap-2">
                <Sparkles className="h-5 w-5 text-[#5D7CE6]" />
                <h2 className="font-display text-lg font-bold text-[#1E2433]">Configure Home Feature</h2>
              </div>

              <div>
                <Label htmlFor="cust-proj" required>Active Residential Project</Label>
                <Select
                  id="cust-proj"
                  value={selectedProjectId}
                  onChange={(e) => setSelectedProjectId(e.target.value)}
                >
                  {projects.length === 0 && <option value="">No active projects found — create one in Workspace</option>}
                  {projects.map((p) => (
                    <option key={p.id} value={p.id}>
                      {p.code} — {p.name}
                    </option>
                  ))}
                </Select>
              </div>

              <div>
                <Label htmlFor="cust-svc" required>Select Feature / Service</Label>
                <Select
                  id="cust-svc"
                  value={selectedServiceSlug}
                  onChange={(e) => setSelectedServiceSlug(e.target.value)}
                >
                  {quickServices.map((s) => (
                    <option key={s.id} value={s.slug}>
                      [{s.categoryCode}] {s.name} ({s.serviceTier})
                    </option>
                  ))}
                </Select>
              </div>

              {chosenService && (
                <div className="rounded-xl bg-white/80 p-3 text-xs space-y-1 border border-[#DCE6FF]">
                  <div className="flex items-center justify-between">
                    <strong className="text-[#1E2433]">{chosenService.name}</strong>
                    <Badge tone="lavender">{chosenService.costBucket.replace(/_/g, " ")}</Badge>
                  </div>
                  <p className="text-[#4967D6] inline-flex items-center gap-1">
                    <Compass className="h-3.5 w-3.5" /> {chosenService.vastuGuidance}
                  </p>
                </div>
              )}

              <div className="grid grid-cols-2 gap-3">
                <div>
                  <Label htmlFor="cust-qty" required>Quantity / Units</Label>
                  <Input id="cust-qty" type="number" min="1" value={quantity} onChange={(e) => setQuantity(e.target.value)} />
                </div>
                <div>
                  <Label htmlFor="cust-dim">Vastu &amp; Dimension Note</Label>
                  <Input id="cust-dim" value={dimensionsNote} onChange={(e) => setDimensionsNote(e.target.value)} />
                </div>
              </div>

              <Button
                className="w-full"
                loading={addMutation.isPending}
                disabled={!selectedProjectId || !chosenService}
                onClick={() => chosenService && addMutation.mutate(chosenService.id)}
              >
                <Plus className="h-4 w-4" />
                Add Feature &amp; Calculate Cost
              </Button>

              <p className="text-[11px] text-[#636E85]">
                Note: Floor-plan geometry and wall/slab models are configured in 3D Studio (`/studio`); specialty pools, elevators, and acoustic theatres compute itemized BOM &amp; cost lines here without fabricating unsupported 3D meshes.
              </p>
            </Card>

            {/* Right Live Project Breakdown */}
            <div className="lg:col-span-7 space-y-5">
              {selectionsQuery.isLoading ? (
                <Skeleton className="h-64 w-full" />
              ) : !selectionsQuery.data ? (
                <EmptyState
                  icon={<Sparkles className="h-6 w-6" />}
                  title="Select or create a project"
                  description="Once a project is selected, your custom features, Vastu notes, and Core vs Luxury bank cost separation appear here."
                />
              ) : (
                <>
                  <div className="grid gap-4 sm:grid-cols-3">
                    <Card className="p-4 tn-glass">
                      <span className="text-xs text-[#636E85]">Total Selected Services</span>
                      <p className="font-display text-2xl font-bold text-[#1E2433]">
                        INR {selectionsQuery.data.totalEstimatedCostInr.toLocaleString()}
                      </p>
                    </Card>
                    <Card tone="sage" className="p-4">
                      <span className="text-xs text-[#1D6B42]">Core &amp; Essential Construction</span>
                      <p className="font-display text-2xl font-bold text-[#1E2433]">
                        INR {selectionsQuery.data.coreAndEssentialCostInr.toLocaleString()}
                      </p>
                    </Card>
                    <Card tone="peach" className="p-4">
                      <span className="text-xs text-[#9A5B13]">Luxury, Interiors &amp; Optional</span>
                      <p className="font-display text-2xl font-bold text-[#1E2433]">
                        INR {selectionsQuery.data.luxuryAndOptionalCostInr.toLocaleString()}
                      </p>
                    </Card>
                  </div>

                  <Alert tone="info">
                    Bank Financing Disclosure: Participating banks independently evaluate loan eligibility and often prioritize Core &amp; Essential construction costs over optional luxury upgrades.
                  </Alert>

                  <div className="flex flex-wrap items-center justify-between gap-3">
                    <h3 className="font-display text-lg font-bold text-[#1E2433]">
                      Selected Features ({selectionsQuery.data.selections.length})
                    </h3>
                    <div className="flex flex-wrap gap-2">
                      {hasPermission("procurement:manage") && selectionsQuery.data.selections.length > 0 && (
                        <Button size="sm" loading={syncBoqMutation.isPending} onClick={() => syncBoqMutation.mutate()}>
                          <FileSpreadsheet className="h-4 w-4" />
                          Generate Project BOQ
                        </Button>
                      )}
                      <Link href="/home-loans">
                        <Button size="sm" variant="outline">
                          <Landmark className="h-4 w-4" />
                          Proceed to Bank Loan Estimate
                        </Button>
                      </Link>
                    </div>
                  </div>

                  {selectionsQuery.data.selections.length === 0 ? (
                    <EmptyState
                      icon={<CheckCircle2 className="h-6 w-6" />}
                      title="No services added to this project yet"
                      description="Use the left panel to add construction, Vastu, kitchen, elevator, pool, or solar packages."
                    />
                  ) : (
                    <div className="space-y-3">
                      {selectionsQuery.data.selections.map((item) => (
                        <Card key={item.id} className="p-4 flex flex-wrap items-center justify-between gap-4 tn-glass">
                          <div className="flex items-center gap-3 min-w-0">
                            <div className="w-20 shrink-0 rounded-xl overflow-hidden">
                              <SmartImage src={item.imageUrl} alt={item.serviceName} aspectClass="aspect-[4/3]" />
                            </div>
                            <div className="space-y-1 min-w-0">
                              <div className="flex flex-wrap items-center gap-2">
                                <Link href={`/services/${item.serviceSlug}`} className="font-bold text-sm text-[#1E2433] hover:text-[#5D7CE6]">
                                  {item.serviceName}
                                </Link>
                                <Badge tone="lavender">{item.costBucket.replace(/_/g, " ")}</Badge>
                              </div>
                              <p className="text-xs text-[#636E85]">
                                Qty: {item.quantity} · Material: INR {item.estimatedMaterialCostInr.toLocaleString()} · Install/Labour: INR {item.estimatedInstallationCostInr.toLocaleString()}
                              </p>
                              {item.notes && <p className="text-[11px] text-[#4967D6] truncate">{item.notes}</p>}
                            </div>
                          </div>
                          <div className="flex items-center gap-3">
                            <span className="font-display text-base font-bold text-[#1E2433]">
                              INR {item.estimatedTotalCostInr.toLocaleString()}
                            </span>
                            <Button
                              size="sm"
                              variant="outline"
                              onClick={() => removeMutation.mutate(item.id)}
                              aria-label={`Remove ${item.serviceName}`}
                            >
                              <Trash2 className="h-3.5 w-3.5 text-rose-600" />
                            </Button>
                          </div>
                        </Card>
                      ))}
                    </div>
                  )}
                </>
              )}
            </div>
          </div>
        )}
      </main>

      <MarketplaceFooter />
    </div>
  );
}
