"use client";

import React, { useState } from "react";
import Link from "next/link";
import { motion } from "motion/react";
import { ArrowRight, Flame, MapPin, ShieldCheck, Sparkles, Tag } from "lucide-react";
import { SmartImage } from "@/components/ui/SmartImage";
import { MEDIA_MANIFEST } from "@/lib/media-manifest";

interface HotDealItem {
  slug: string;
  tag: string;
  tagTone: "flame" | "flash" | "corner";
  title: string;
  location: string;
  specs: string;
  listPrice: string;
  dealPrice: string;
  savingsBadge: string;
  category: "ALL" | "READY" | "PLOT" | "PENTHOUSE";
  perks: string[];
  image: string;
}

const HOT_CAKE_DEALS: HotDealItem[] = [
  {
    slug: "kokapet-sky-villa-01",
    tag: "HOT CAKE · 2 UNITS LEFT",
    tagTone: "flame",
    title: "Neopolis Crest 4BHK Courtyard Villa",
    location: "Kokapet, Hyderabad",
    specs: "3,450 sq ft · 350 Sq Yds · East Facing",
    listPrice: "₹3.05 Cr",
    dealPrice: "₹2.85 Cr",
    savingsBadge: "Save ₹20L Early Allotment (DEMO)",
    category: "READY",
    perks: ["Zero Brokerage", "Dual EV Porch", "RERA / HMDA Sample"],
    image: MEDIA_MANIFEST.gatedCommunityVillas.src
  },
  {
    slug: "miyapur-apartment-04",
    tag: "FLASH SALE · SKY DECK",
    tagTone: "flash",
    title: "Neopolis Horizon Sky Penthouse & 3BHK",
    location: "Miyapur Metro / ORR Corridor",
    specs: "1,820 sq ft · Twilight Lounge Deck · IGBC Gold",
    listPrice: "₹1.08 Cr",
    dealPrice: "₹96.0 L",
    savingsBadge: "Price-Lock Offer · No Floor Rise (DEMO)",
    category: "PENTHOUSE",
    perks: ["800m to Metro", "8.50% Loan Pre-Screened", "Direct Builder"],
    image: MEDIA_MANIFEST.skylinePenthouse.src
  },
  {
    slug: "gachibowli-plot-02",
    tag: "TRENDING · CORNER PLOT",
    tagTone: "corner",
    title: "Gachibowli Financial District Corner Plot",
    location: "Financial District, Hyderabad",
    specs: "360 Sq Yards · North-East 40ft BT Road",
    listPrice: "₹2.08 Cr",
    dealPrice: "₹1.92 Cr",
    savingsBadge: "Free 3D Villa Plan + BOQ Included (DEMO)",
    category: "PLOT",
    perks: ["Ready for G+2", "Clear Title Sample", "100% Bankable Grid"],
    image: MEDIA_MANIFEST.hmdaCornerPlot.src
  }
];

export function HotCakeTickerBar() {
  return (
    <div className="border-b border-white/80 bg-gradient-to-r from-[#EDF2FD]/90 via-white/80 to-[#EAEFFF]/90 backdrop-blur-xl">
      <div className="mx-auto max-w-7xl px-4 sm:px-6 lg:px-8 py-2.5 flex flex-wrap items-center justify-between gap-2 text-xs">
        <div className="flex flex-wrap items-center gap-2.5">
          <span className="inline-flex items-center gap-1.5 rounded-full bg-gradient-to-r from-[#FF6B4A] to-[#F54E35] px-2.5 py-0.5 text-[10px] font-bold uppercase tracking-wider text-white shadow-xs">
            <Flame className="h-3 w-3 animate-pulse" />
            Hot Cake Deals
          </span>
          <span className="font-medium text-[#1E2433]">
            Hyderabad Builder Showcase: Zero Brokerage + Price-Lock Savings up to ₹20 Lakhs on Select Kokapet Villas &amp; FD Plots (DEMO)
          </span>
        </div>
        <Link
          href="/properties"
          className="inline-flex items-center gap-1 font-semibold text-[#5D7CE6] hover:underline shrink-0"
        >
          View All Flash Deals <ArrowRight className="h-3.5 w-3.5" />
        </Link>
      </div>
    </div>
  );
}

export function HotCakeDealsShowcase({ compact = false }: { compact?: boolean }) {
  const [filter, setFilter] = useState<"ALL" | "READY" | "PLOT" | "PENTHOUSE">("ALL");

  const visibleDeals =
    filter === "ALL" ? HOT_CAKE_DEALS : HOT_CAKE_DEALS.filter((d) => d.category === filter);

  return (
    <section
      aria-label="Hot Cake Properties and Flash Deals"
      className={compact ? "space-y-5" : "mx-auto max-w-7xl px-4 sm:px-6 lg:px-8 py-14 space-y-6"}
    >
      <div className="flex flex-wrap items-end justify-between gap-4">
        <div className="space-y-1.5">
          <div className="inline-flex items-center gap-1.5 rounded-full bg-gradient-to-r from-[#FF6B4A]/15 to-[#7896F6]/20 border border-[#FF6B4A]/30 px-3 py-1 text-[11px] font-bold uppercase tracking-wider text-[#C24127]">
            <Flame className="h-3.5 w-3.5 text-[#F54E35]" />
            Fast-Moving Inventory · Hot Cake Properties
          </div>
          <h2 className="font-display text-2xl sm:text-3xl font-bold text-[#1E2433]">
            Exclusive Builder Deals &amp; Hot Cake Listings
          </h2>
          <p className="text-xs sm:text-sm text-[#636E85]">
            Handpicked high-demand Hyderabad homes and corner plots with direct allotment benefits and 3D customizability (DEMO offers).
          </p>
        </div>

        <div className="flex flex-wrap gap-1.5 rounded-full tn-glass p-1">
          {[
            { id: "ALL", label: "All Hot Deals" },
            { id: "READY", label: "Luxury Villas" },
            { id: "PENTHOUSE", label: "Sky Decks" },
            { id: "PLOT", label: "Corner Plots" }
          ].map((tab) => (
            <button
              key={tab.id}
              type="button"
              onClick={() => setFilter(tab.id as typeof filter)}
              className={`rounded-full px-3 py-1 text-xs font-semibold transition ${
                filter === tab.id
                  ? "bg-gradient-to-r from-[#7896F6] to-[#5D7CE6] text-white shadow-xs"
                  : "text-[#636E85] hover:text-[#1E2433]"
              }`}
            >
              {tab.label}
            </button>
          ))}
        </div>
      </div>

      <div className="grid gap-6 md:grid-cols-2 lg:grid-cols-3">
        {visibleDeals.map((deal, idx) => (
          <motion.div
            key={deal.slug}
            initial={{ opacity: 0, y: 10 }}
            animate={{ opacity: 1, y: 0 }}
            transition={{ duration: 0.35, delay: idx * 0.06 }}
            className="group rounded-3xl overflow-hidden tn-glass flex flex-col justify-between transition duration-300 hover:-translate-y-1 hover:border-[#5D7CE6]"
          >
            <div>
              <div className="relative overflow-hidden">
                <SmartImage
                  src={deal.image}
                  alt={deal.title}
                  aspectClass="aspect-[16/10]"
                  className="group-hover:scale-[1.04] transition-transform duration-500"
                />
                <div className="absolute top-3 left-3 flex flex-wrap gap-1.5">
                  <span
                    className={`inline-flex items-center gap-1 rounded-full px-3 py-1 text-[10px] font-bold uppercase tracking-wider text-white shadow-sm ${
                      deal.tagTone === "flame"
                        ? "bg-gradient-to-r from-[#FF6B4A] to-[#E13C23]"
                        : deal.tagTone === "flash"
                          ? "bg-gradient-to-r from-[#7896F6] to-[#5D7CE6]"
                          : "bg-gradient-to-r from-[#148F68] to-[#0E6E4E]"
                    }`}
                  >
                    <Flame className="h-3 w-3" />
                    {deal.tag}
                  </span>
                </div>
                <div className="absolute top-3 right-3 rounded-full tn-glass px-2.5 py-1 text-[10px] font-bold text-[#1E2433]">
                  <Tag className="h-3 w-3 inline mr-1 text-[#5D7CE6]" />
                  {deal.savingsBadge}
                </div>
              </div>

              <div className="p-5 space-y-3">
                <div className="flex items-center justify-between text-xs text-[#636E85]">
                  <span className="inline-flex items-center gap-1 font-medium">
                    <MapPin className="h-3.5 w-3.5 text-[#5D7CE6]" />
                    {deal.location}
                  </span>
                  <span className="inline-flex items-center gap-1 text-[#4967D6] font-semibold">
                    <ShieldCheck className="h-3.5 w-3.5" />
                    Verified DEMO
                  </span>
                </div>

                <div>
                  <h3 className="font-display text-lg font-bold text-[#1E2433] group-hover:text-[#5D7CE6] transition-colors">
                    {deal.title}
                  </h3>
                  <p className="text-xs text-[#636E85] mt-0.5">{deal.specs}</p>
                </div>

                <div className="flex flex-wrap gap-1.5">
                  {deal.perks.map((perk) => (
                    <span
                      key={perk}
                      className="rounded-full bg-[#EDF2FD] border border-[#7896F6]/25 px-2.5 py-0.5 text-[10px] font-semibold text-[#4967D6]"
                    >
                      <Sparkles className="h-2.5 w-2.5 inline mr-1" />
                      {perk}
                    </span>
                  ))}
                </div>
              </div>
            </div>

            <div className="px-5 pb-5 pt-3 border-t border-white/80 flex items-center justify-between gap-3">
              <div>
                <div className="text-[11px] text-[#8A94AA] line-through">{deal.listPrice}</div>
                <div className="font-display text-xl font-bold text-[#5D7CE6]">{deal.dealPrice}</div>
              </div>
              <Link
                href={`/properties/${deal.slug}`}
                className="inline-flex items-center gap-1.5 rounded-full bg-gradient-to-r from-[#7896F6] to-[#5D7CE6] px-4 py-2 text-xs font-semibold text-white shadow-sm hover:brightness-105 transition"
              >
                Inspect Deal <ArrowRight className="h-3.5 w-3.5" />
              </Link>
            </div>
          </motion.div>
        ))}
      </div>
    </section>
  );
}
