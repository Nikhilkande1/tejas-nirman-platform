"use client";

import React, { useState } from "react";
import Link from "next/link";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { ArrowRight, PlusCircle, ShieldAlert } from "lucide-react";
import type { ServiceCategoryView } from "@tejas-nirman/contracts";
import { Alert, Badge, Button, Card, Input, Label, Select, Skeleton } from "@tejas-nirman/ui";
import { EnterpriseShell } from "@/components/AppShell";
import { ApiClientError, apiRequest } from "@/lib/api-client";
import { useAuth } from "@/lib/auth-provider";

export default function AdminServicesPage() {
  const { user } = useAuth();
  const queryClient = useQueryClient();
  const isAdmin = Boolean(
    user?.platformRoles?.some((r) => r === "PLATFORM_ADMIN" || r === "PLATFORM_SUPER_ADMIN")
  );

  const [categoryId, setCategoryId] = useState("");
  const [slug, setSlug] = useState("");
  const [name, setName] = useState("");
  const [shortDescription, setShortDescription] = useState("");
  const [vastuGuidance, setVastuGuidance] = useState("North-East / East aligned placement per Sthapatya Veda");
  const [serviceTier, setServiceTier] = useState<"STANDARD" | "PREMIUM" | "LUXURY">("PREMIUM");
  const [minPrice, setMinPrice] = useState("150000");
  const [msg, setMsg] = useState<string | null>(null);
  const [err, setErr] = useState<string | null>(null);

  const categoriesQuery = useQuery({
    queryKey: ["services", "categories"],
    queryFn: async () => (await apiRequest<ServiceCategoryView[]>("/services/categories")).data
  });

  const createServiceMutation = useMutation({
    mutationFn: async () =>
      (
        await apiRequest("/admin/services", {
          method: "POST",
          body: JSON.stringify({
            categoryId: categoryId || categoriesQuery.data?.[0]?.id,
            slug,
            name,
            shortDescription,
            detailedDescription: shortDescription,
            imageUrl: "/images/hero/hero-luxury-residence.jpg",
            serviceTier,
            vastuGuidance,
            vedicArcheologyFactor: "Engineered with breathable natural materials and Vedic spatial balance.",
            installationAvailable: true,
            estimatedDurationLabel: "3 - 6 Weeks",
            warrantySummary: "2 Years Standard Service Warranty",
            maintenanceRequirements: "Annual inspection recommended",
            indicativePriceMinInr: Number(minPrice),
            indicativePriceMaxInr: Number(minPrice) * 1.5,
            priceUnitLabel: "per package",
            priceVisible: true,
            featured: false
          })
        })
      ).data,
    onSuccess: async () => {
      setErr(null);
      setMsg(`Added service "${name}" cleanly to the database catalogue.`);
      setSlug("");
      setName("");
      setShortDescription("");
      await queryClient.invalidateQueries({ queryKey: ["services"] });
    },
    onError: (e) => setErr(e instanceof ApiClientError ? e.message : "Failed to create service.")
  });

  return (
    <EnterpriseShell requireOrg={false}>
      <div className="space-y-8">
        <div>
          <Badge tone="peach">Platform Administration</Badge>
          <h1 className="font-display text-3xl font-bold text-[#172033] mt-1">
            Services &amp; Vastu Catalogue Governance
          </h1>
          <p className="text-sm text-[#64748B]">
            Manage the 24 construction and luxury service categories stored in PostgreSQL. Public users cannot bypass admin controls.
          </p>
        </div>

        {!isAdmin && (
          <Alert tone="error">
            <div className="flex items-center gap-2">
              <ShieldAlert className="h-4 w-4" />
              <span>Platform Admin (`PLATFORM_ADMIN`) role required to publish or edit master services.</span>
            </div>
          </Alert>
        )}

        {msg && <Alert tone="success">{msg}</Alert>}
        {err && <Alert tone="error">{err}</Alert>}

        <div className="grid gap-6 lg:grid-cols-12">
          <div className="lg:col-span-7 space-y-3">
            <h2 className="font-display text-lg font-bold text-[#172033]">
              Active Service Categories ({categoriesQuery.data?.length ?? 0})
            </h2>
            {categoriesQuery.isLoading ? (
              <Skeleton className="h-64 w-full" />
            ) : (
              <div className="grid gap-3 sm:grid-cols-2">
                {(categoriesQuery.data ?? []).map((c) => (
                  <Card key={c.id} className="p-4 space-y-1.5">
                    <div className="flex items-center justify-between gap-2">
                      <Badge tone="sky">{c.code}</Badge>
                      <Badge tone="lavender">{c.serviceCount} items</Badge>
                    </div>
                    <h3 className="font-semibold text-sm text-[#172033]">{c.name}</h3>
                    <p className="text-[11px] text-[#64748B] line-clamp-1">{c.vastuZone}</p>
                    <Link href={`/services/category/${c.slug}`} className="text-xs text-[#5D7CE6] hover:underline inline-flex items-center gap-1 pt-1">
                      Inspect Public Page <ArrowRight className="h-3 w-3" />
                    </Link>
                  </Card>
                ))}
              </div>
            )}
          </div>

          {isAdmin && (
            <Card tone="sky" className="lg:col-span-5 p-6 space-y-4">
              <div className="flex items-center gap-2">
                <PlusCircle className="h-5 w-5 text-[#5D7CE6]" />
                <h2 className="font-display text-lg font-bold text-[#172033]">Add New Service</h2>
              </div>
              <div>
                <Label htmlFor="adm-cat" required>Category</Label>
                <Select
                  id="adm-cat"
                  value={categoryId || categoriesQuery.data?.[0]?.id || ""}
                  onChange={(e) => setCategoryId(e.target.value)}
                >
                  {(categoriesQuery.data ?? []).map((c) => (
                    <option key={c.id} value={c.id}>
                      {c.code} — {c.name}
                    </option>
                  ))}
                </Select>
              </div>
              <div className="grid grid-cols-2 gap-3">
                <div>
                  <Label htmlFor="adm-name" required>Service Name</Label>
                  <Input id="adm-name" value={name} onChange={(e) => setName(e.target.value)} placeholder="Stone Courtyard Pergola" />
                </div>
                <div>
                  <Label htmlFor="adm-slug" required>URL Slug</Label>
                  <Input id="adm-slug" value={slug} onChange={(e) => setSlug(e.target.value)} placeholder="stone-courtyard-pergola" />
                </div>
              </div>
              <div>
                <Label htmlFor="adm-desc" required>Short Description</Label>
                <Input id="adm-desc" value={shortDescription} onChange={(e) => setShortDescription(e.target.value)} placeholder="Hand-chiselled granite pergola with climbing jasmine shade..." />
              </div>
              <div>
                <Label htmlFor="adm-vastu" required>Vastu Guidance</Label>
                <Input id="adm-vastu" value={vastuGuidance} onChange={(e) => setVastuGuidance(e.target.value)} />
              </div>
              <div className="grid grid-cols-2 gap-3">
                <div>
                  <Label htmlFor="adm-tier" required>Tier</Label>
                  <Select id="adm-tier" value={serviceTier} onChange={(e) => setServiceTier(e.target.value as "STANDARD" | "PREMIUM" | "LUXURY")}>
                    <option value="STANDARD">STANDARD</option>
                    <option value="PREMIUM">PREMIUM</option>
                    <option value="LUXURY">LUXURY</option>
                  </Select>
                </div>
                <div>
                  <Label htmlFor="adm-price">Min Price (INR)</Label>
                  <Input id="adm-price" type="number" value={minPrice} onChange={(e) => setMinPrice(e.target.value)} />
                </div>
              </div>
              <Button
                className="w-full"
                loading={createServiceMutation.isPending}
                disabled={!slug.trim() || !name.trim() || !shortDescription.trim()}
                onClick={() => createServiceMutation.mutate()}
              >
                Publish Service to Catalogue
              </Button>
            </Card>
          )}
        </div>
      </div>
    </EnterpriseShell>
  );
}
