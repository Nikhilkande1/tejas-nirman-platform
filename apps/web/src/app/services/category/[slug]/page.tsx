"use client";

import React, { useState } from "react";
import Link from "next/link";
import { useParams } from "next/navigation";
import { useQuery } from "@tanstack/react-query";
import { ArrowLeft, ArrowRight, Compass, Search, Sparkles } from "lucide-react";
import type { ServiceCategoryDetailView } from "@tejas-nirman/contracts";
import { Alert, Badge, Card, Input, Select, Skeleton } from "@tejas-nirman/ui";
import { MarketplaceFooter, MarketplaceHeader } from "@/components/public/MarketplaceChrome";
import { PageHeroBanner } from "@/components/public/PageHeroBanner";
import { SmartImage } from "@/components/ui/SmartImage";
import { EnquiryAndContactSection } from "@/components/EnquiryAndContactSection";
import { apiRequest } from "@/lib/api-client";

export default function ServiceCategoryPage() {
  const params = useParams<{ slug: string }>();
  const slug = String(params.slug ?? "");
  const [filterText, setFilterText] = useState("");
  const [tier, setTier] = useState("");

  const catQuery = useQuery({
    queryKey: ["services", "category", slug],
    queryFn: async () => (await apiRequest<ServiceCategoryDetailView>(`/services/categories/${slug}`)).data
  });

  const data = catQuery.data;
  const filteredServices = (data?.services ?? []).filter((svc) => {
    if (tier && svc.serviceTier !== tier) return false;
    if (filterText.trim()) {
      const q = filterText.trim().toLowerCase();
      return (svc.name + " " + svc.shortDescription).toLowerCase().includes(q);
    }
    return true;
  });

  return (
    <div className="min-h-screen bg-[#EEF2FA]/45 text-[#1E2433]">
      <MarketplaceHeader />

      <main className="mx-auto max-w-7xl px-4 sm:px-6 lg:px-8 py-10 space-y-10">
        <div className="flex flex-wrap items-center justify-between gap-2 text-xs">
          <Link href="/services" className="inline-flex items-center gap-1.5 font-semibold text-[#5D7CE6] hover:underline">
            <ArrowLeft className="h-3.5 w-3.5" /> Back to All 24 Service Categories
          </Link>
          <Link href="/customise-home" className="inline-flex items-center gap-1.5 font-semibold text-[#4967D6] hover:underline">
            <Sparkles className="h-3.5 w-3.5" /> Open 3D Home Customiser
          </Link>
        </div>

        {catQuery.isLoading ? (
          <div className="space-y-6">
            <Skeleton className="h-72 w-full" />
            <div className="grid gap-6 sm:grid-cols-2 lg:grid-cols-3">
              {[1, 2, 3, 4, 5, 6].map((i) => <Skeleton key={i} className="h-64 w-full" />)}
            </div>
          </div>
        ) : catQuery.isError || !data ? (
          <Alert tone="error">Unable to load this service category.</Alert>
        ) : (
          <>
            <PageHeroBanner
              eyebrow={`${data.category.code} · ${data.category.vastuZone}`}
              badgeText={data.category.costBucket.replace(/_/g, " ")}
              title={data.category.name}
              description={data.category.description}
              imageSrc={data.category.imageUrl}
              imageAlt={data.category.name}
              metrics={[
                { label: "Total Services", value: `${data.services.length} Items` },
                { label: "Vastu Zone", value: data.category.vastuZone.split(" ")[0] ?? "Aligned" },
                { label: "Cost Bucket", value: data.category.costBucket.split("_")[0] ?? "Core" }
              ]}
              primaryCta={{ label: "Customise in Home Project", href: "/customise-home" }}
              secondaryCta={{ label: "Request Category Quote", href: "#category-enquiry" }}
            />

            <Card tone="sky" className="p-5 flex flex-col md:flex-row items-start md:items-center justify-between gap-4">
              <div className="space-y-1">
                <div className="flex items-center gap-2">
                  <Compass className="h-4 w-4 text-[#5D7CE6]" />
                  <h2 className="font-display text-base font-bold text-[#1E2433]">
                    Vastu Shastra &amp; Vedic Archeology Architecture
                  </h2>
                </div>
                <p className="text-xs text-[#334155]">
                  <strong>Recommended Quadrant:</strong> {data.category.vastuZone} — {data.category.vedicArcheologyNote}
                </p>
              </div>
              <Badge tone="lavender">Sthapatya Veda Standard</Badge>
            </Card>

            <div className="flex flex-wrap items-center gap-3">
              <div className="relative flex-1 min-w-[240px]">
                <Search className="h-4 w-4 text-[#636E85] absolute left-3.5 top-3" />
                <Input
                  className="pl-10"
                  placeholder={`Filter ${data.services.length} services inside ${data.category.name}...`}
                  value={filterText}
                  onChange={(e) => setFilterText(e.target.value)}
                />
              </div>
              <Select className="w-44" value={tier} onChange={(e) => setTier(e.target.value)}>
                <option value="">All Tiers</option>
                <option value="STANDARD">Standard</option>
                <option value="PREMIUM">Premium</option>
                <option value="LUXURY">Luxury</option>
              </Select>
            </div>

            <div className="grid gap-6 sm:grid-cols-2 lg:grid-cols-3">
              {filteredServices.map((svc) => (
                <Card key={svc.id} className="overflow-hidden tn-glass flex flex-col justify-between">
                  <div>
                    <SmartImage src={svc.imageUrl} alt={svc.name} aspectClass="aspect-[16/10]" caption={svc.serviceTier} />
                    <div className="p-5 space-y-2.5">
                      <div className="flex flex-wrap items-center gap-2">
                        <Badge tone="sky">{svc.estimatedDurationLabel}</Badge>
                        {svc.installationAvailable && <Badge tone="sage">Install Included</Badge>}
                        {svc.sampleData && <Badge tone="peach">SAMPLE</Badge>}
                      </div>
                      <h3 className="font-display text-lg font-bold text-[#1E2433]">{svc.name}</h3>
                      <p className="text-xs text-[#636E85] leading-relaxed">{svc.shortDescription}</p>
                      {svc.priceVisible && svc.indicativePriceMinInr != null && (
                        <p className="text-xs font-semibold text-[#4967D6] pt-1">
                          Indicative: INR {svc.indicativePriceMinInr.toLocaleString()} –{" "}
                          {(svc.indicativePriceMaxInr ?? svc.indicativePriceMinInr).toLocaleString()} {svc.priceUnitLabel}
                        </p>
                      )}
                    </div>
                  </div>
                  <div className="px-5 py-3.5 border-t border-[#E3EAF8] flex items-center justify-between">
                    <Link
                      href={`/services/${svc.slug}`}
                      className="text-xs font-semibold text-[#5D7CE6] hover:underline inline-flex items-center gap-1"
                    >
                      View Specs, Suppliers &amp; BOM <ArrowRight className="h-3.5 w-3.5" />
                    </Link>
                    <Link href={`/customise-home?service=${svc.slug}`} className="text-xs font-medium text-[#636E85] hover:text-[#1E2433]">
                      + Add to Project
                    </Link>
                  </div>
                </Card>
              ))}
            </div>
          </>
        )}

        <section id="category-enquiry" className="pt-4">
          <EnquiryAndContactSection />
        </section>
      </main>

      <MarketplaceFooter />
    </div>
  );
}
