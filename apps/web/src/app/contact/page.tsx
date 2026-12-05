"use client";

import React from "react";
import { MarketplaceFooter, MarketplaceHeader } from "@/components/public/MarketplaceChrome";
import { PageHeroBanner } from "@/components/public/PageHeroBanner";
import { EnquiryAndContactSection } from "@/components/EnquiryAndContactSection";
import { MEDIA_MANIFEST } from "@/lib/media-manifest";

export default function ContactAndRequirementsPage() {
  return (
    <div className="min-h-screen bg-[#EEF2FA]/40 text-[#1E2433]">
      <MarketplaceHeader />
      <main className="mx-auto max-w-7xl px-4 sm:px-6 lg:px-8 py-10 space-y-8">
        <PageHeroBanner
          eyebrow="Hyderabad Advisory Desk · Buyer, Builder & Material Concierge"
          badgeText="24h Response SLA"
          title="Share Your Home, Plot or Bulk Material Requirements"
          description="Connect directly with our Banjara Hills engineering and marketplace desk for custom 3D home builds, HMDA property tours, approved supplier RFQs, or housing finance support."
          imageSrc={MEDIA_MANIFEST.staircaseHomeOffice.src}
          imageAlt={MEDIA_MANIFEST.staircaseHomeOffice.alt}
          metrics={[
            { label: "Head Office", value: "Banjara Hills" },
            { label: "Direct Line", value: "+91 40 4890" },
            { label: "Service Zone", value: "Hyderabad+" }
          ]}
          primaryCta={{ label: "Browse Properties", href: "/properties" }}
          secondaryCta={{ label: "Launch 3D Builder", href: "/build-your-home" }}
        />
        <EnquiryAndContactSection />
      </main>
      <MarketplaceFooter />
    </div>
  );
}
