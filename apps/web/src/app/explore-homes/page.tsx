"use client";

import React, { Suspense, useMemo, useState } from "react";
import Link from "next/link";
import { useSearchParams } from "next/navigation";
import { useQuery } from "@tanstack/react-query";
import {
  ArrowRight,
  Bath,
  BedDouble,
  Box,
  Compass,
  Layers,
  Maximize2,
  Search
} from "lucide-react";
import type { HomeDesignStyleView, HomeDesignView } from "@tejas-nirman/contracts";
import { Alert, Badge, Card, Input, Label, Select } from "@tejas-nirman/ui";
import { MarketplaceFooter, MarketplaceHeader } from "@/components/public/MarketplaceChrome";
import { SmartImage } from "@/components/ui/SmartImage";
import { apiRequest } from "@/lib/api-client";

function formatInrCrore(val: number): string {
  if (val >= 10000000) {
    return `₹${(val / 10000000).toFixed(2)} Cr`;
  }
  return `₹${(val / 100000).toFixed(0)} L`;
}

function ExploreHomesContent() {
  const searchParams = useSearchParams();
  const initialStyle = searchParams.get("style") ?? "";
  const initialLocation = searchParams.get("location") ?? "";

  const [selectedStyle, setSelectedStyle] = useState(initialStyle);
  const [search, setSearch] = useState(initialLocation);
  const [bedrooms, setBedrooms] = useState("");
  const [floors, setFloors] = useState("");
  const [maxBudget, setMaxBudget] = useState("");
  const [minBuiltup, setMinBuiltup] = useState("");

  const stylesQuery = useQuery({
    queryKey: ["marketplace", "home-styles"],
    queryFn: async () => (await apiRequest<HomeDesignStyleView[]>("/marketplace/home-styles")).data
  });

  const designsQuery = useQuery({
    queryKey: ["marketplace", "home-designs", selectedStyle, search, bedrooms, floors, maxBudget, minBuiltup],
    queryFn: async () => {
      const qs = new URLSearchParams();
      if (selectedStyle) qs.set("styleSlug", selectedStyle);
      if (search.trim()) qs.set("search", search.trim());
      if (bedrooms) qs.set("bedrooms", bedrooms);
      if (floors) qs.set("floors", floors);
      if (maxBudget) qs.set("maxBudgetInr", maxBudget);
      if (minBuiltup) qs.set("minBuiltUpSqft", minBuiltup);
      return (await apiRequest<HomeDesignView[]>(`/marketplace/home-designs?${qs.toString()}`)).data;
    }
  });

  const styles = useMemo(() => stylesQuery.data ?? [], [stylesQuery.data]);
  const designs = useMemo(() => designsQuery.data ?? [], [designsQuery.data]);

  return (
    <div className="min-h-screen bg-[#F8F7F2] text-[#242B29]">
      <MarketplaceHeader />

      <main className="mx-auto max-w-7xl px-4 sm:px-6 lg:px-8 py-12 space-y-10">
        {/* Intro */}
        <div className="flex flex-wrap items-end justify-between gap-4">
          <div className="space-y-2 max-w-2xl">
            <span className="text-xs font-semibold uppercase tracking-widest text-[#C49A50]">
              20 Architectural Home Styles · Discovery Catalog
            </span>
            <h1 className="font-display text-3xl sm:text-4xl font-bold text-[#10372D]">
              Find a home that matches your lifestyle.
            </h1>
            <p className="text-sm text-[#5C6662]">
              Explore South Indian, Telangana, Modern Contemporary, Traditional, Minimalist, Eco-Friendly,
              and Villa architectures. Designs carrying a parametric template badge open directly inside the 3D builder.
            </p>
          </div>
          <Link
            href="/build-your-home"
            className="inline-flex items-center gap-2 rounded-xl bg-[#174C3C] px-4 py-2.5 text-xs font-semibold text-white hover:bg-[#10372D]"
          >
            <Box className="h-4 w-4 text-[#C49A50]" />
            Launch Custom 3D Builder
          </Link>
        </div>

        {/* 20 Architectural Styles Horizontal Pill / Gallery Strip */}
        <section aria-label="20 Home Architectural Styles" className="space-y-3">
          <div className="flex items-center justify-between">
            <h2 className="font-display text-lg font-bold text-[#10372D]">
              Browse Architectural Styles ({styles.length})
            </h2>
            {selectedStyle && (
              <button
                type="button"
                onClick={() => setSelectedStyle("")}
                className="text-xs font-semibold text-[#174C3C] hover:underline"
              >
                Show All Styles
              </button>
            )}
          </div>
          <div className="grid gap-3 sm:grid-cols-2 md:grid-cols-4 lg:grid-cols-5">
            {styles.map((st) => {
              const active = selectedStyle === st.slug;
              return (
                <button
                  key={st.id}
                  type="button"
                  onClick={() => setSelectedStyle(active ? "" : st.slug)}
                  className={`rounded-2xl border p-3 text-left transition ${
                    active
                      ? "border-[#174C3C] bg-[#10372D] text-[#F8F7F2] shadow-sm"
                      : "border-[#EDE7DA] bg-white hover:border-[#C49A50]"
                  }`}
                >
                  <div className="font-display text-xs font-bold line-clamp-1">{st.name}</div>
                  <div className={`text-[11px] mt-1 ${active ? "text-[#EDE7DA]/80" : "text-[#5C6662]"}`}>
                    {st.typicalPlotDimensions} · {st.typicalBuiltupAreaSqft} sq ft
                  </div>
                </button>
              );
            })}
          </div>
        </section>

        {/* Filter Bar */}
        <Card className="p-5 border-[#EDE7DA] bg-white">
          <div className="grid gap-3 sm:grid-cols-2 lg:grid-cols-6">
            <div className="lg:col-span-2">
              <Label htmlFor="eh-search" className="text-xs text-[#5C6662]">Search Title, Style or Plot</Label>
              <div className="relative mt-1">
                <Search className="h-4 w-4 text-slate-400 absolute left-3 top-2.5" />
                <Input
                  id="eh-search"
                  placeholder="e.g. Kokapet, Duplex, Manduva..."
                  value={search}
                  onChange={(e) => setSearch(e.target.value)}
                  className="pl-9"
                />
              </div>
            </div>
            <div>
              <Label htmlFor="eh-beds" className="text-xs text-[#5C6662]">Min Bedrooms</Label>
              <Select id="eh-beds" value={bedrooms} onChange={(e) => setBedrooms(e.target.value)} className="mt-1">
                <option value="">Any BHK</option>
                <option value="3">3+ BHK</option>
                <option value="4">4+ BHK</option>
                <option value="5">5 BHK</option>
              </Select>
            </div>
            <div>
              <Label htmlFor="eh-floors" className="text-xs text-[#5C6662]">Floors</Label>
              <Select id="eh-floors" value={floors} onChange={(e) => setFloors(e.target.value)} className="mt-1">
                <option value="">Any Floors</option>
                <option value="1">Single Level (G)</option>
                <option value="2">Duplex (G+1)</option>
                <option value="3">Triplex (G+2)</option>
              </Select>
            </div>
            <div>
              <Label htmlFor="eh-budget" className="text-xs text-[#5C6662]">Max Build Budget</Label>
              <Select id="eh-budget" value={maxBudget} onChange={(e) => setMaxBudget(e.target.value)} className="mt-1">
                <option value="">Any Budget</option>
                <option value="7500000">Up to ₹75 Lakhs</option>
                <option value="10000000">Up to ₹1 Cr</option>
                <option value="15000000">Up to ₹1.5 Cr</option>
              </Select>
            </div>
            <div>
              <Label htmlFor="eh-area" className="text-xs text-[#5C6662]">Min Area (sq ft)</Label>
              <Select id="eh-area" value={minBuiltup} onChange={(e) => setMinBuiltup(e.target.value)} className="mt-1">
                <option value="">Any Size</option>
                <option value="2000">2,000+ sq ft</option>
                <option value="2500">2,500+ sq ft</option>
                <option value="3000">3,000+ sq ft</option>
              </Select>
            </div>
          </div>
        </Card>

        {designsQuery.isError && (
          <Alert tone="error">Unable to load architectural designs right now.</Alert>
        )}

        {/* Results */}
        {designsQuery.isLoading ? (
          <div className="grid gap-6 md:grid-cols-2 lg:grid-cols-3">
            {[1, 2, 3].map((n) => (
              <div key={n} className="h-96 rounded-2xl bg-[#EDE7DA]/60 animate-pulse" />
            ))}
          </div>
        ) : designs.length === 0 ? (
          <Card className="p-10 text-center space-y-2 border-[#EDE7DA]">
            <h3 className="font-display text-lg font-bold text-[#10372D]">
              No home concepts match those filters
            </h3>
            <p className="text-sm text-[#5C6662]">
              Reset your bedroom/budget filters or launch a blank custom plot in the 3D builder.
            </p>
          </Card>
        ) : (
          <div className="grid gap-6 md:grid-cols-2 lg:grid-cols-3">
            {designs.map((home) => (
              <div
                key={home.id}
                className="rounded-2xl overflow-hidden border border-[#EDE7DA] bg-white shadow-xs flex flex-col justify-between hover:shadow-md transition"
              >
                <div>
                  <SmartImage
                    src={home.exteriorImageUrl}
                    alt={`${home.title} — ${home.architecturalStyle}`}
                    aspectClass="aspect-[16/10]"
                  />
                  <div className="p-5 space-y-3">
                    <div className="flex flex-wrap items-center justify-between gap-2">
                      <Badge className="bg-[#F8F7F2] text-[#174C3C] border border-[#EDE7DA]">
                        {home.architecturalStyle}
                      </Badge>
                      {home.hasParametric3dTemplate ? (
                        <Badge className="bg-[#EAF6EE] text-emerald-800">
                          3D Template Ready
                        </Badge>
                      ) : (
                        <Badge className="bg-slate-100 text-slate-600">
                          Concept Gallery
                        </Badge>
                      )}
                    </div>

                    <div>
                      <h3 className="font-display text-lg font-bold text-[#10372D]">{home.title}</h3>
                      <p className="text-xs text-[#5C6662] line-clamp-2 mt-1">{home.summary}</p>
                    </div>

                    <div className="grid grid-cols-2 gap-2 text-xs text-[#242B29] bg-[#F8F7F2] rounded-xl p-3">
                      <div className="flex items-center gap-1.5">
                        <BedDouble className="h-3.5 w-3.5 text-[#174C3C]" />
                        {home.bedrooms} Bed · <Bath className="h-3.5 w-3.5 text-[#174C3C]" /> {home.bathrooms} Bath
                      </div>
                      <div className="flex items-center gap-1.5">
                        <Layers className="h-3.5 w-3.5 text-[#174C3C]" />
                        {home.floors} {home.floors === 1 ? "Floor" : "Floors"}
                      </div>
                      <div className="flex items-center gap-1.5">
                        <Compass className="h-3.5 w-3.5 text-[#C49A50]" />
                        Plot {home.plotDimensions}
                      </div>
                      <div className="flex items-center gap-1.5">
                        <Maximize2 className="h-3.5 w-3.5 text-[#C49A50]" />
                        {home.builtUpAreaSqft.toLocaleString("en-IN")} sq ft
                      </div>
                    </div>

                    <div className="text-xs text-[#5C6662]">
                      Indicative Build Cost (DEMO):{" "}
                      <span className="font-display font-bold text-[#10372D]">
                        {formatInrCrore(home.estimatedCostMinInr)} – {formatInrCrore(home.estimatedCostMaxInr)}
                      </span>
                    </div>
                  </div>
                </div>

                <div className="px-5 pb-5 pt-2 flex flex-wrap gap-2">
                  <Link
                    href={`/explore-homes/${home.slug}`}
                    className="flex-1 text-center rounded-xl border border-[#174C3C] px-3 py-2 text-xs font-semibold text-[#174C3C] hover:bg-[#F8F7F2]"
                  >
                    View Details
                  </Link>
                  {home.hasParametric3dTemplate && (
                    <Link
                      href={`/build-your-home?template=${home.parametricTemplateCode ?? ""}&style=${home.styleSlug}&title=${encodeURIComponent(home.title)}`}
                      className="flex-1 inline-flex items-center justify-center gap-1 rounded-xl bg-[#174C3C] px-3 py-2 text-xs font-semibold text-white hover:bg-[#10372D]"
                    >
                      Customize in 3D <ArrowRight className="h-3.5 w-3.5" />
                    </Link>
                  )}
                </div>
              </div>
            ))}
          </div>
        )}
      </main>

      <MarketplaceFooter />
    </div>
  );
}

export default function ExploreHomesPage() {
  return (
    <Suspense fallback={<div className="min-h-screen bg-[#F8F7F2]" />}>
      <ExploreHomesContent />
    </Suspense>
  );
}
