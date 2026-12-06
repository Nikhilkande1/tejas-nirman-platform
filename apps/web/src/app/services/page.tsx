"use client";

import React, { useMemo, useState } from "react";
import Link from "next/link";
import { useQuery } from "@tanstack/react-query";
import {
  ArrowRight,
  Building2,
  Compass,
  Filter,
  Search,
  ShieldCheck,
  Sparkles,
  Sun
} from "lucide-react";
import type { ServiceCategoryView, ServiceSummaryView } from "@tejas-nirman/contracts";
import { Alert, Badge, Button, Card, Input, Select, Skeleton } from "@tejas-nirman/ui";
import { MarketplaceFooter, MarketplaceHeader } from "@/components/public/MarketplaceChrome";
import { PageHeroBanner } from "@/components/public/PageHeroBanner";
import { SmartImage } from "@/components/ui/SmartImage";
import { EnquiryAndContactSection } from "@/components/EnquiryAndContactSection";
import { MEDIA_MANIFEST } from "@/lib/media-manifest";
import { apiRequest } from "@/lib/api-client";

const QUICK_FEATURE_SHORTCUTS = [
  { label: "Home Construction", href: "/services/category/complete-home-construction" },
  { label: "Vastu & Architecture", href: "/services/category/architecture-and-structural-design" },
  { label: "Home Elevators", href: "/services/category/elevators-and-vertical-transport" },
  { label: "Swimming Pools", href: "/services/category/swimming-pools-and-water-features" },
  { label: "Dolby Home Theatres", href: "/services/category/home-theatre-and-entertainment" },
  { label: "Gym & Spa Wellness", href: "/services/category/gym-spa-and-wellness" },
  { label: "Modular Kitchens", href: "/services/category/kitchen-and-food-facilities" },
  { label: "Smart Home", href: "/services/category/smart-home-and-automation" },
  { label: "Solar & Energy", href: "/services/category/solar-power-and-energy" },
  { label: "Home Maintenance", href: "/services/category/home-maintenance-and-repair" }
];

export default function ServicesLandingPage() {
  const [search, setSearch] = useState("");
  const [tierFilter, setTierFilter] = useState("");
  const [bucketFilter, setBucketFilter] = useState("");
  const [selectedCatSlug, setSelectedCatSlug] = useState("");

  const categoriesQuery = useQuery({
    queryKey: ["services", "categories"],
    queryFn: async () => (await apiRequest<ServiceCategoryView[]>("/services/categories")).data
  });

  const isFiltering = Boolean(search.trim() || tierFilter || bucketFilter || selectedCatSlug);

  const searchQuery = useQuery({
    queryKey: ["services", "search", search, tierFilter, bucketFilter, selectedCatSlug],
    queryFn: async () => {
      const params = new URLSearchParams();
      if (search.trim()) params.set("search", search.trim());
      if (tierFilter) params.set("tier", tierFilter);
      if (bucketFilter) params.set("costBucket", bucketFilter);
      if (selectedCatSlug) params.set("categorySlug", selectedCatSlug);
      params.set("limit", isFiltering ? "120" : "12");
      if (!isFiltering) params.set("featuredOnly", "true");
      return (await apiRequest<ServiceSummaryView[]>(`/services?${params.toString()}`)).data;
    }
  });

  const categories = useMemo(() => categoriesQuery.data ?? [], [categoriesQuery.data]);
  const totalServices = useMemo(
    () => categories.reduce((sum, c) => sum + c.serviceCount, 0),
    [categories]
  );

  return (
    <div className="min-h-screen bg-[#EEF2FA]/45 text-[#1E2433]">
      <MarketplaceHeader />

      <main className="mx-auto max-w-7xl px-4 sm:px-6 lg:px-8 py-10 space-y-12">
        <PageHeroBanner
          eyebrow="24 Categories · 500+ Construction, Luxury, Vastu & Vedic Archeology Services"
          badgeText="100% Vastu Shastra & Sthapatya Veda Aligned"
          title="Build a Home That Feels Like Paradise"
          description="Discover everything required to design, construct, customise, automate, and maintain an Indian residence — harmonising Vedic Brahmasthan courtyards, ancient thermal stone craft, luxury elevators, swimming pools, smart automation, solar, and verified procurement."
          imageSrc={MEDIA_MANIFEST.vedicVastuCourtyardHome.src}
          imageAlt={MEDIA_MANIFEST.vedicVastuCourtyardHome.alt}
          metrics={[
            { label: "Categories", value: `${categories.length || 24} Complete` },
            { label: "Services", value: `${totalServices || 528}+ Offerings` },
            { label: "Spatial Design", value: "100% Vastu" }
          ]}
          primaryCta={{ label: "Customise Your Home", href: "/customise-home" }}
          secondaryCta={{ label: "BOQ & Cost Calculator", href: "/app/boq-calculator" }}
        />

        {/* Interactive Search & Filters */}
        <Card tone="sky" className="p-6 space-y-4 tn-glass">
          <div className="flex flex-wrap items-center justify-between gap-2">
            <div>
              <h2 className="font-display text-lg font-bold text-[#1E2433]">
                What would you like to build or install?
              </h2>
              <p className="text-xs text-[#636E85]">
                Search across construction trades, glass elevators, infinity pools, Dolby home theatres, kitchens, solar plants, and AMCs.
              </p>
            </div>
            <Badge tone="lavender">Hyderabad Initial Market · Sample Pricing Clearly Labeled</Badge>
          </div>

          <div className="grid gap-3 md:grid-cols-12">
            <div className="md:col-span-5 relative">
              <Search className="h-4 w-4 text-[#636E85] absolute left-3.5 top-3" />
              <Input
                aria-label="Search construction or luxury services"
                className="pl-10"
                placeholder="Search swimming pool, glass elevator, Vastu, modular kitchen, solar..."
                value={search}
                onChange={(e) => setSearch(e.target.value)}
              />
            </div>
            <div className="md:col-span-3">
              <Select
                aria-label="Filter by category"
                value={selectedCatSlug}
                onChange={(e) => setSelectedCatSlug(e.target.value)}
              >
                <option value="">All 24 Categories</option>
                {categories.map((c) => (
                  <option key={c.id} value={c.slug}>
                    {c.name}
                  </option>
                ))}
              </Select>
            </div>
            <div className="md:col-span-2">
              <Select aria-label="Filter by tier" value={tierFilter} onChange={(e) => setTierFilter(e.target.value)}>
                <option value="">All Tiers</option>
                <option value="STANDARD">Standard</option>
                <option value="PREMIUM">Premium</option>
                <option value="LUXURY">Luxury</option>
              </Select>
            </div>
            <div className="md:col-span-2">
              <Select aria-label="Filter by cost classification" value={bucketFilter} onChange={(e) => setBucketFilter(e.target.value)}>
                <option value="">All Buckets</option>
                <option value="CORE_CONSTRUCTION">Core Build</option>
                <option value="ESSENTIAL_SERVICES">Essential</option>
                <option value="LUXURY_FEATURES">Luxury</option>
                <option value="INTERIOR_FURNISHING">Interiors</option>
                <option value="EXTERNAL_DEVELOPMENT">Outdoor</option>
                <option value="MAINTENANCE_CONTRACTS">Maintenance</option>
              </Select>
            </div>
          </div>

          <div className="flex flex-wrap items-center gap-2 pt-1">
            <span className="text-[11px] font-semibold uppercase tracking-wider text-[#4967D6] inline-flex items-center gap-1">
              <Filter className="h-3.5 w-3.5" /> Popular:
            </span>
            {QUICK_FEATURE_SHORTCUTS.map((chip) => (
              <Link
                key={chip.href}
                href={chip.href}
                className="rounded-full bg-white/85 border border-[#DCE6FF] px-3 py-1 text-xs font-medium text-[#1E2433] hover:border-[#5D7CE6] hover:text-[#4967D6] transition"
              >
                {chip.label}
              </Link>
            ))}
          </div>
        </Card>

        {/* Filtered / Featured Services Results */}
        <section className="space-y-4">
          <div className="flex flex-wrap items-center justify-between gap-2">
            <div>
              <h2 className="font-display text-2xl font-bold text-[#1E2433]">
                {isFiltering ? "Matching Services" : "Featured Luxury & Turnkey Construction Services"}
              </h2>
              <p className="text-xs text-[#636E85]">
                Every service connects to measurable BOQ quantities, verified Hyderabad suppliers, and Vastu alignment notes.
              </p>
            </div>
            {isFiltering && (
              <Button
                size="sm"
                variant="outline"
                onClick={() => {
                  setSearch("");
                  setTierFilter("");
                  setBucketFilter("");
                  setSelectedCatSlug("");
                }}
              >
                Reset Filters
              </Button>
            )}
          </div>

          {searchQuery.isError && <Alert tone="error">Unable to load matching services.</Alert>}
          {searchQuery.isLoading ? (
            <div className="grid gap-5 sm:grid-cols-2 lg:grid-cols-4">
              {[1, 2, 3, 4].map((i) => (
                <Skeleton key={i} className="h-72 w-full" />
              ))}
            </div>
          ) : (
            <div className="grid gap-5 sm:grid-cols-2 lg:grid-cols-4">
              {(searchQuery.data ?? []).map((svc) => (
                <Card key={svc.id} className="overflow-hidden tn-glass flex flex-col justify-between">
                  <div>
                    <SmartImage src={svc.imageUrl} alt={svc.name} aspectClass="aspect-[16/10]" caption={svc.serviceTier} />
                    <div className="p-4 space-y-2">
                      <div className="flex flex-wrap items-center gap-1.5">
                        <Badge tone="sky">{svc.categoryCode}</Badge>
                        {svc.sampleData && <Badge tone="peach">SAMPLE</Badge>}
                      </div>
                      <h3 className="font-display text-sm font-bold text-[#1E2433] line-clamp-1">{svc.name}</h3>
                      <p className="text-xs text-[#636E85] line-clamp-2">{svc.shortDescription}</p>
                      <p className="text-[11px] text-[#4967D6] font-medium inline-flex items-center gap-1">
                        <Compass className="h-3 w-3 shrink-0" />
                        <span className="line-clamp-1">{svc.vastuGuidance}</span>
                      </p>
                      {svc.priceVisible && svc.indicativePriceMinInr != null && (
                        <p className="text-xs font-bold text-[#1E2433] pt-1">
                          INR {svc.indicativePriceMinInr.toLocaleString()} {svc.priceUnitLabel}
                        </p>
                      )}
                    </div>
                  </div>
                  <div className="px-4 py-3 border-t border-[#E3EAF8] flex items-center justify-between">
                    <Link
                      href={`/services/${svc.slug}`}
                      className="text-xs font-semibold text-[#5D7CE6] hover:underline inline-flex items-center gap-1"
                    >
                      Specs &amp; BOM <ArrowRight className="h-3.5 w-3.5" />
                    </Link>
                    <Link href="/customise-home" className="text-[11px] font-medium text-[#636E85] hover:text-[#1E2433]">
                      Add to Home
                    </Link>
                  </div>
                </Card>
              ))}
            </div>
          )}
        </section>

        {/* All 24 Service Categories Showcase */}
        <section className="space-y-5">
          <div className="flex flex-wrap items-end justify-between gap-4">
            <div>
              <Badge tone="sage">Complete Architectural &amp; Lifestyle Ecosystem</Badge>
              <h2 className="font-display text-2xl sm:text-3xl font-bold text-[#1E2433] mt-1">
                Browse All 24 Service Categories
              </h2>
              <p className="text-sm text-[#636E85]">
                Structured per Vedic Sthapatya Veda quadrants, IS-code civil engineering standards, and turnkey home luxury.
              </p>
            </div>
            <Link href="/business-network">
              <Button size="sm" variant="outline">
                <Building2 className="h-4 w-4" />
                Verified Suppliers &amp; Manufacturers
              </Button>
            </Link>
          </div>

          {categoriesQuery.isLoading ? (
            <div className="grid gap-6 sm:grid-cols-2 lg:grid-cols-3">
              {[1, 2, 3, 4, 5, 6].map((i) => (
                <Skeleton key={i} className="h-80 w-full" />
              ))}
            </div>
          ) : (
            <div className="grid gap-6 sm:grid-cols-2 lg:grid-cols-3">
              {categories.map((cat) => (
                <Card key={cat.id} className="overflow-hidden tn-glass flex flex-col justify-between group">
                  <div>
                    <SmartImage
                      src={cat.imageUrl}
                      alt={cat.name}
                      aspectClass="aspect-[16/10]"
                      caption={`${cat.serviceCount} Services · ${cat.code}`}
                    />
                    <div className="p-5 space-y-2.5">
                      <div className="flex flex-wrap items-center justify-between gap-2">
                        <Badge tone="lavender">{cat.vastuZone}</Badge>
                        <Badge tone="sky">{cat.costBucket.replace(/_/g, " ")}</Badge>
                      </div>
                      <h3 className="font-display text-lg font-bold text-[#1E2433] group-hover:text-[#5D7CE6] transition-colors">
                        {cat.name}
                      </h3>
                      <p className="text-xs text-[#636E85] leading-relaxed">{cat.description}</p>
                      <p className="rounded-xl bg-[#F5F8FF] border border-[#E3EAF8] p-2.5 text-[11px] text-[#334155]">
                        <strong className="text-[#4967D6]">Vedic / Vastu Principle:</strong> {cat.vedicArcheologyNote}
                      </p>
                    </div>
                  </div>
                  <div className="px-5 py-3.5 border-t border-[#E3EAF8] flex items-center justify-between">
                    <Link
                      href={`/services/category/${cat.slug}`}
                      className="text-xs font-semibold text-[#5D7CE6] hover:underline inline-flex items-center gap-1"
                    >
                      Explore {cat.serviceCount} Services <ArrowRight className="h-3.5 w-3.5" />
                    </Link>
                    <Link href="/customise-home" className="text-xs text-[#636E85] hover:text-[#1E2433] inline-flex items-center gap-1">
                      <Sparkles className="h-3 w-3 text-[#7896F6]" /> Customise
                    </Link>
                  </div>
                </Card>
              ))}
            </div>
          )}
        </section>

        {/* Vastu & Vedic Paradise Principles Strip */}
        <Card className="p-6 sm:p-8 tn-glass-gold grid gap-6 md:grid-cols-3">
          <div className="space-y-2">
            <Compass className="h-6 w-6 text-[#5D7CE6]" />
            <h3 className="font-display text-base font-bold text-[#1E2433]">100% Vastu Purusha Mandala Alignment</h3>
            <p className="text-xs text-[#636E85]">
              Every category highlights authentic North-East Ishanya water/prayer harmony, South-East Agni kitchen &amp; solar placement, and grounded South-West master stability.
            </p>
          </div>
          <div className="space-y-2">
            <Sun className="h-6 w-6 text-[#5D7CE6]" />
            <h3 className="font-display text-base font-bold text-[#1E2433]">Ancient Archeology &amp; Breathable Craft</h3>
            <p className="text-xs text-[#636E85]">
              Combines classical Indian Manduva open-sky courtyard cooling, lime plaster, Tandur/Kota stone, and cross-draft physics with modern VRV &amp; acoustic engineering.
            </p>
          </div>
          <div className="space-y-2">
            <ShieldCheck className="h-6 w-6 text-[#5D7CE6]" />
            <h3 className="font-display text-base font-bold text-[#1E2433]">BOQ-Linked Procurement &amp; Honest Pricing</h3>
            <p className="text-xs text-[#636E85]">
              Sample benchmark pricing is transparently separated from confirmed supplier quotes, and essential construction is cleanly separated from optional luxury upgrades for bank reports.
            </p>
          </div>
        </Card>

        <section id="service-enquiry">
          <EnquiryAndContactSection />
        </section>
      </main>

      <MarketplaceFooter />
    </div>
  );
}
