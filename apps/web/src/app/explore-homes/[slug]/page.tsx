"use client";

import React from "react";
import Link from "next/link";
import { useParams } from "next/navigation";
import { useQuery } from "@tanstack/react-query";
import {
  ArrowLeft,
  Bath,
  BedDouble,
  Box,
  Car,
  CheckCircle2,
  Compass,
  Layers,
  Trees
} from "lucide-react";
import type { HomeDesignView } from "@tejas-nirman/contracts";
import { Alert, Badge, Card } from "@tejas-nirman/ui";
import { MarketplaceFooter, MarketplaceHeader } from "@/components/public/MarketplaceChrome";
import { SmartImage } from "@/components/ui/SmartImage";
import { apiRequest } from "@/lib/api-client";

export default function HomeDesignDetailPage() {
  const params = useParams<{ slug: string }>();
  const slug = params?.slug ?? "";

  const designQuery = useQuery({
    queryKey: ["marketplace", "home-design", slug],
    enabled: Boolean(slug),
    queryFn: async () =>
      (await apiRequest<HomeDesignView>(`/marketplace/home-designs/${slug}`)).data
  });

  const home = designQuery.data;

  return (
    <div className="min-h-screen bg-[#EEF2FA]/40 text-[#1E2433]">
      <MarketplaceHeader />

      <main className="mx-auto max-w-7xl px-4 sm:px-6 lg:px-8 py-10 space-y-8">
        <Link
          href="/explore-homes"
          className="inline-flex items-center gap-1.5 text-xs font-semibold text-[#5D7CE6] hover:underline"
        >
          <ArrowLeft className="h-4 w-4" /> Back to Explore Homes
        </Link>

        {designQuery.isLoading ? (
          <div className="h-96 rounded-3xl bg-[#E3EAF8]/60 animate-pulse" />
        ) : designQuery.isError || !home ? (
          <Alert tone="error">Home design concept could not be loaded.</Alert>
        ) : (
          <div className="space-y-8">
            <div className="grid lg:grid-cols-12 gap-8 items-start">
              <div className="lg:col-span-7 space-y-4">
                <div className="rounded-3xl overflow-hidden tn-glass p-2">
                  <SmartImage
                    src={home.exteriorImageUrl}
                    alt={home.title}
                    aspectClass="aspect-[16/10]"
                    className="rounded-2xl"
                    priority
                    caption="Architectural Concept Elevation (DEMO)"
                  />
                </div>
                <div className="grid grid-cols-2 gap-4">
                  {home.interiorImages.map((img, i) => (
                    <div key={`${img}-${i}`} className="rounded-2xl overflow-hidden tn-glass p-1.5">
                      <SmartImage
                        src={img}
                        alt={`${home.title} interior preview ${i + 1}`}
                        aspectClass="aspect-[16/10]"
                        className="rounded-xl"
                      />
                    </div>
                  ))}
                </div>
              </div>

              <div className="lg:col-span-5 space-y-5">
                <Card className="p-6 tn-glass space-y-5">
                  <div className="flex flex-wrap items-center gap-2">
                    <Badge className="bg-[#5D7CE6] text-white">{home.architecturalStyle}</Badge>
                    {home.demo && <Badge className="bg-[#E3EAF8] text-[#1E2433]">DEMO SPEC</Badge>}
                    {home.hasParametric3dTemplate ? (
                      <Badge className="bg-[#EAF6EE] text-emerald-800">Editable 3D Template</Badge>
                    ) : (
                      <Badge className="bg-slate-100 text-slate-700">Architectural Gallery Only</Badge>
                    )}
                  </div>

                  <div>
                    <h1 className="font-display text-2xl sm:text-3xl font-bold text-[#1E2433]">
                      {home.title}
                    </h1>
                    <p className="text-sm text-[#636E85] mt-2 leading-relaxed">{home.summary}</p>
                  </div>

                  <div className="rounded-2xl tn-glass-soft p-4 grid grid-cols-2 gap-3 text-xs">
                    <div className="flex items-center gap-2">
                      <BedDouble className="h-4 w-4 text-[#5D7CE6]" />
                      <span>{home.bedrooms} Bedrooms</span>
                    </div>
                    <div className="flex items-center gap-2">
                      <Bath className="h-4 w-4 text-[#5D7CE6]" />
                      <span>{home.bathrooms} Bathrooms</span>
                    </div>
                    <div className="flex items-center gap-2">
                      <Layers className="h-4 w-4 text-[#5D7CE6]" />
                      <span>{home.floors} Floors</span>
                    </div>
                    <div className="flex items-center gap-2">
                      <Compass className="h-4 w-4 text-[#7896F6]" />
                      <span>Plot {home.plotDimensions} ({home.plotAreaSqYds} sq yds)</span>
                    </div>
                    <div className="col-span-2 flex items-center gap-2">
                      <Car className="h-4 w-4 text-[#5D7CE6]" />
                      <span>{home.parkingInfo}</span>
                    </div>
                    <div className="col-span-2 flex items-center gap-2">
                      <Trees className="h-4 w-4 text-[#5D7CE6]" />
                      <span>{home.gardenBalconyDetails}</span>
                    </div>
                  </div>

                  <div className="border-t border-[#E3EAF8] pt-4 space-y-2">
                    <div className="text-xs font-semibold uppercase tracking-wider text-[#636E85]">
                      Indicative Construction Cost Range (DEMO Estimate)
                    </div>
                    <div className="font-display text-2xl font-bold text-[#5D7CE6]">
                      ₹{(home.estimatedCostMinInr / 100000).toFixed(1)}L – ₹{(home.estimatedCostMaxInr / 100000).toFixed(1)}L
                    </div>
                    <p className="text-xs text-[#636E85]">
                      Materials Overview: {home.materialsOverview}
                    </p>
                  </div>

                  <div className="space-y-2">
                    <div className="text-xs font-semibold uppercase tracking-wider text-[#636E85]">
                      Available Customization Options
                    </div>
                    <ul className="space-y-1.5 text-xs text-[#1E2433]">
                      {home.customizationOptions.map((opt) => (
                        <li key={opt} className="flex items-center gap-2">
                          <CheckCircle2 className="h-3.5 w-3.5 text-[#5D7CE6]" />
                          {opt}
                        </li>
                      ))}
                    </ul>
                  </div>

                  <div className="flex flex-col gap-2.5 pt-2">
                    {home.hasParametric3dTemplate ? (
                      <Link
                        href={`/build-your-home?template=${home.parametricTemplateCode ?? ""}&style=${home.styleSlug}&title=${encodeURIComponent(home.title)}`}
                        className="w-full inline-flex items-center justify-center gap-2 rounded-full bg-gradient-to-r from-[#7896F6] to-[#5D7CE6] px-4 py-3 text-sm font-semibold text-white shadow-sm hover:brightness-105"
                      >
                        <Box className="h-4 w-4 text-white" />
                        Customize This Design in 3D Builder
                      </Link>
                    ) : (
                      <Link
                        href="/contact"
                        className="w-full inline-flex items-center justify-center gap-2 rounded-full bg-gradient-to-r from-[#7896F6] to-[#5D7CE6] px-4 py-3 text-sm font-semibold text-white shadow-sm hover:brightness-105"
                      >
                        Request Architectural Feasibility Consultation
                      </Link>
                    )}
                    <Link
                      href="/home-loans"
                      className="w-full text-center rounded-full border border-white/90 bg-white/70 px-4 py-2.5 text-xs font-semibold text-[#5D7CE6] hover:bg-white"
                    >
                      Estimate Home Construction Loan EMI
                    </Link>
                  </div>
                </Card>
              </div>
            </div>
          </div>
        )}
      </main>

      <MarketplaceFooter />
    </div>
  );
}
