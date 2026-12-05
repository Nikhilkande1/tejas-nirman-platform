"use client";

import React from "react";
import Link from "next/link";
import { useQuery } from "@tanstack/react-query";
import { ArrowRight, CheckCircle2, Hammer } from "lucide-react";
import type { ConstructionServiceView } from "@tejas-nirman/contracts";
import { Alert, Badge, Card } from "@tejas-nirman/ui";
import { MarketplaceFooter, MarketplaceHeader } from "@/components/public/MarketplaceChrome";
import { SmartImage } from "@/components/ui/SmartImage";
import { EnquiryAndContactSection } from "@/components/EnquiryAndContactSection";
import { apiRequest } from "@/lib/api-client";

export default function ConstructionServicesPage() {
  const servicesQuery = useQuery({
    queryKey: ["marketplace", "construction-services"],
    queryFn: async () =>
      (await apiRequest<ConstructionServiceView[]>("/marketplace/construction-services")).data
  });

  const services = servicesQuery.data ?? [];

  return (
    <div className="min-h-screen bg-[#EEF2FA]/40 text-[#1E2433]">
      <MarketplaceHeader />

      <main className="mx-auto max-w-7xl px-4 sm:px-6 lg:px-8 py-12 space-y-12">
        <div className="flex flex-wrap items-end justify-between gap-4">
          <div className="space-y-2 max-w-2xl">
            <span className="text-xs font-semibold uppercase tracking-widest text-[#7896F6]">
              Turnkey Build · Architecture · Structural · Interiors · Solar
            </span>
            <h1 className="font-display text-3xl sm:text-4xl font-bold text-[#1E2433]">
              Construction &amp; Renovation Services
            </h1>
            <p className="text-sm text-[#636E85]">
              From foundation excavation and structural RCC engineering to interior woodwork,
              waterproofing, and rooftop solar installation — executed through vetted specialists.
            </p>
          </div>
          <Link
            href="/business-network"
            className="inline-flex items-center gap-2 rounded-xl bg-[#5D7CE6] px-4 py-2.5 text-xs font-semibold text-white hover:bg-[#1E2433]"
          >
            <Hammer className="h-4 w-4 text-[#7896F6]" />
            Browse Service Providers
          </Link>
        </div>

        {servicesQuery.isError && <Alert tone="error">Unable to load construction services.</Alert>}

        {servicesQuery.isLoading ? (
          <div className="grid gap-6 md:grid-cols-2 lg:grid-cols-3">
            {[1, 2, 3].map((n) => (
              <div key={n} className="h-80 rounded-2xl bg-[#E3EAF8]/60 animate-pulse" />
            ))}
          </div>
        ) : (
          <div className="grid gap-6 md:grid-cols-2 lg:grid-cols-3">
            {services.map((svc) => (
              <Card
                key={svc.id}
                className="overflow-hidden tn-glass flex flex-col justify-between"
              >
                <div>
                  <SmartImage
                    src={svc.imageUrl}
                    alt={svc.title}
                    aspectClass="aspect-[16/10]"
                    caption={svc.categoryCode}
                  />
                  <div className="p-5 space-y-2.5">
                    <div className="flex items-center justify-between gap-2">
                      <Badge className="bg-[#EEF2FA] text-[#5D7CE6] border border-[#E3EAF8]">
                        {svc.categoryCode}
                      </Badge>
                      {svc.demo && <Badge className="bg-[#E3EAF8] text-[#1E2433]">DEMO BENCHMARK</Badge>}
                    </div>
                    <h2 className="font-display text-lg font-bold text-[#1E2433]">{svc.title}</h2>
                    <p className="text-xs text-[#636E85] leading-relaxed">{svc.description}</p>
                    <div className="pt-2 text-xs font-semibold text-[#5D7CE6] flex items-center gap-1.5">
                      <CheckCircle2 className="h-3.5 w-3.5 text-[#7896F6]" />
                      {svc.indicativeRateLabel}
                    </div>
                  </div>
                </div>
                <div className="px-5 pb-5 pt-2 flex items-center justify-between border-t border-[#E3EAF8]">
                  <a
                    href="#service-enquiry"
                    className="text-xs font-semibold text-[#5D7CE6] hover:underline inline-flex items-center gap-1"
                  >
                    Request Service Quote <ArrowRight className="h-3.5 w-3.5" />
                  </a>
                  <Link href="/build-your-home" className="text-xs text-[#636E85] hover:text-[#1E2433]">
                    3D Takeoff
                  </Link>
                </div>
              </Card>
            ))}
          </div>
        )}

        <section id="service-enquiry" className="pt-4">
          <EnquiryAndContactSection />
        </section>
      </main>

      <MarketplaceFooter />
    </div>
  );
}
