"use client";

import React, { useMemo, useState } from "react";
import Link from "next/link";
import { useRouter } from "next/navigation";
import { motion } from "motion/react";
import {
  ArrowRight,
  BadgeCheck,
  Banknote,
  Box,
  Building2,
  Calculator,
  Compass,
  Hammer,
  HardHat,
  Home,
  Landmark,
  Layers,
  MapPin,
  Package,
  PaintBucket,
  Quote,
  Search,
  ShieldCheck,
  Sparkles,
  Wrench
} from "lucide-react";
import { MarketplaceFooter, MarketplaceHeader } from "@/components/public/MarketplaceChrome";
import { SmartImage } from "@/components/ui/SmartImage";
import { EnquiryAndContactSection } from "@/components/EnquiryAndContactSection";
import { MEDIA_MANIFEST } from "@/lib/media-manifest";

const FEATURED_STYLES = [
  {
    slug: "modern-contemporary",
    name: "Modern Contemporary Homes",
    range: "₹68L – ₹1.45 Cr",
    specs: "3–4 BHK · 2 Floors · 2,400+ sq ft",
    image: MEDIA_MANIFEST.heroLuxuryResidence.src,
    alt: MEDIA_MANIFEST.heroLuxuryResidence.alt
  },
  {
    slug: "south-indian",
    name: "South Indian & Telangana Courtyard",
    range: "₹72L – ₹1.60 Cr",
    specs: "3–4 BHK · G+1 · 2,600 sq ft",
    image: MEDIA_MANIFEST.southIndianVilla.src,
    alt: MEDIA_MANIFEST.southIndianVilla.alt
  },
  {
    slug: "minimalist",
    name: "Minimalist Duplex Homes",
    range: "₹58L – ₹1.20 Cr",
    specs: "3 BHK · Duplex · 2,100 sq ft",
    image: MEDIA_MANIFEST.minimalistDuplex.src,
    alt: MEDIA_MANIFEST.minimalistDuplex.alt
  },
  {
    slug: "traditional-indian",
    name: "Traditional Mangalore-Tile Homes",
    range: "₹64L – ₹1.35 Cr",
    specs: "4 BHK · Central Atrium · 2,800 sq ft",
    image: MEDIA_MANIFEST.traditionalCourtyard.src,
    alt: MEDIA_MANIFEST.traditionalCourtyard.alt
  },
  {
    slug: "eco-friendly",
    name: "Tropical & Eco-Friendly Bungalows",
    range: "₹55L – ₹1.15 Cr",
    specs: "3 BHK · Solar + Rainwater · 2,200 sq ft",
    image: MEDIA_MANIFEST.ecoTropicalBungalow.src,
    alt: MEDIA_MANIFEST.ecoTropicalBungalow.alt
  },
  {
    slug: "gated-community-villa",
    name: "Premium Gated Community Villas",
    range: "₹1.40 Cr – ₹3.20 Cr",
    specs: "4–5 BHK · Club Access · 3,600 sq ft",
    image: MEDIA_MANIFEST.gatedCommunityVillas.src,
    alt: MEDIA_MANIFEST.gatedCommunityVillas.alt
  }
];

const FEATURED_PROPERTIES = [
  {
    title: "Deccan Crest Courtyard Villa",
    location: "Kokapet, Hyderabad",
    price: "₹2.85 Cr",
    type: "Villa · Buy",
    area: "3,450 sq ft · 4 BHK",
    image: MEDIA_MANIFEST.gatedCommunityVillas.src,
    badge: "DEMO LISTING"
  },
  {
    title: "Narsingi Sky Garden Duplex",
    location: "Narsingi, Hyderabad",
    price: "₹1.72 Cr",
    type: "Independent House · Buy",
    area: "2,620 sq ft · 3 BHK",
    image: MEDIA_MANIFEST.southIndianVilla.src,
    badge: "DEMO LISTING"
  },
  {
    title: "Gachibowli Corner Residential Plot",
    location: "Gachibowli, Hyderabad",
    price: "₹1.35 Cr",
    type: "HMDA Residential Plot",
    area: "360 Sq Yards · East Facing",
    image: MEDIA_MANIFEST.ecoTropicalBungalow.src,
    badge: "DEMO LISTING"
  }
];

const FEATURED_PROFESSIONALS = [
  {
    name: "Deccan Skyline Infra Developers",
    category: "Builders & Turnkey Contractors",
    city: "Banjara Hills, Hyderabad",
    specialty: "G+1 to G+4 Villas & Boutique Apartments",
    badge: "DEMO · VERIFIED WORKSPACE"
  },
  {
    name: "Studio Nava Vastu & Architecture",
    category: "Architects & Interior Designers",
    city: "Jubilee Hills, Hyderabad",
    specialty: "Courtyard Contemporaries & Passive Cooling",
    badge: "DEMO PROFILE"
  },
  {
    name: "Telangana Structural Associates",
    category: "Structural Engineers",
    city: "Madhapur, Hyderabad",
    specialty: "IS 456 RCC & Foundation Engineering",
    badge: "DEMO PROFILE"
  }
];

const MATERIAL_CATEGORIES = [
  { name: "OPC 53 / PPC Cement", unit: "50 kg Bag", indicative: "₹365 – ₹415", icon: Package },
  { name: "Fe 550D TMT Steel", unit: "Metric Ton", indicative: "₹61,500 – ₹66,000", icon: Hammer },
  { name: "AAC Blocks (200mm)", unit: "Cubic Meter", indicative: "₹3,850 – ₹4,250", icon: Layers },
  { name: "Vitrified & Ceramic Tiles", unit: "Sq Ft", indicative: "₹58 – ₹165", icon: Compass },
  { name: "Exterior & Interior Paints", unit: "20L Bucket", indicative: "₹3,400 – ₹7,900", icon: PaintBucket },
  { name: "FRLS Copper & Switchgear", unit: "Coils / Unit", indicative: "₹1,450 – ₹6,800", icon: Wrench }
];

export function HomePageClient() {
  const router = useRouter();
  const [location, setLocation] = useState("Hyderabad");
  const [intent, setIntent] = useState("explore-homes");
  const [budget, setBudget] = useState("1.5cr");

  // Interactive Cost Estimator state
  const [estSqft, setEstSqft] = useState(2200);
  const [estTier, setEstTier] = useState<"STANDARD" | "PREMIUM" | "LUXURY">("PREMIUM");

  const costBreakdown = useMemo(() => {
    const ratePerSqft = estTier === "STANDARD" ? 1950 : estTier === "PREMIUM" ? 2450 : 3250;
    const total = Math.round(estSqft * ratePerSqft);
    return {
      ratePerSqft,
      total,
      structure: Math.round(total * 0.48),
      finishes: Math.round(total * 0.34),
      mep: Math.round(total * 0.18)
    };
  }, [estSqft, estTier]);

  function handleHeroSearch(e: React.FormEvent) {
    e.preventDefault();
    const qs = new URLSearchParams({ location, budget });
    if (intent === "properties") {
      router.push(`/properties?${qs.toString()}`);
    } else if (intent === "build") {
      router.push(`/build-your-home?${qs.toString()}`);
    } else if (intent === "materials") {
      router.push(`/materials?${qs.toString()}`);
    } else if (intent === "loans") {
      router.push(`/home-loans?${qs.toString()}`);
    } else {
      router.push(`/explore-homes?${qs.toString()}`);
    }
  }

  return (
    <div className="min-h-screen bg-[#F8F7F2] text-[#242B29]">
      <MarketplaceHeader />

      <main>
        {/* 1. HERO SECTION */}
        <section className="relative overflow-hidden border-b border-[#EDE7DA] bg-gradient-to-b from-[#F8F7F2] via-[#F8F7F2] to-[#EDE7DA]/45 pt-10 pb-16 lg:py-18">
          <div className="mx-auto max-w-7xl px-4 sm:px-6 lg:px-8 grid lg:grid-cols-12 gap-10 items-center">
            <motion.div
              initial={{ opacity: 0, y: 14 }}
              animate={{ opacity: 1, y: 0 }}
              transition={{ duration: 0.4 }}
              className="lg:col-span-6 space-y-6"
            >
              <div className="inline-flex items-center gap-2 rounded-full border border-[#C49A50]/40 bg-white px-3.5 py-1.5 text-xs font-semibold text-[#174C3C] shadow-xs">
                <Sparkles className="h-3.5 w-3.5 text-[#C49A50]" />
                Build. Buy. Design. Finance. All in One Place.
              </div>

              <h1 className="font-display text-4xl sm:text-5xl lg:text-[3.4rem] font-bold tracking-tight text-[#10372D] leading-[1.06]">
                Your Dream Home Starts Here.
              </h1>

              <p className="max-w-xl text-base sm:text-lg text-[#5C6662] leading-relaxed">
                Discover homes, plan construction, connect with trusted professionals and explore
                financing — all in one place.
              </p>

              {/* Interactive Multi-Mode Search Bar */}
              <form
                onSubmit={handleHeroSearch}
                className="rounded-2xl border border-[#EDE7DA] bg-white p-3 shadow-sm space-y-3"
              >
                <div className="grid gap-2.5 sm:grid-cols-3">
                  <div>
                    <label
                      htmlFor="hero-location"
                      className="block text-[11px] font-semibold uppercase tracking-wider text-[#5C6662] mb-1"
                    >
                      Location
                    </label>
                    <select
                      id="hero-location"
                      value={location}
                      onChange={(e) => setLocation(e.target.value)}
                      className="w-full rounded-xl border border-[#EDE7DA] bg-[#F8F7F2] px-3 py-2 text-xs font-medium text-[#242B29] focus:border-[#174C3C] focus:outline-none"
                    >
                      <option value="Hyderabad">Hyderabad (Pilot)</option>
                      <option value="Gachibowli">Gachibowli, HYD</option>
                      <option value="Kokapet">Kokapet, HYD</option>
                      <option value="Miyapur">Miyapur, HYD</option>
                      <option value="Kompally">Kompally, HYD</option>
                      <option value="Narsingi">Narsingi, HYD</option>
                      <option value="Bengaluru">Bengaluru</option>
                      <option value="Pune">Pune</option>
                    </select>
                  </div>

                  <div>
                    <label
                      htmlFor="hero-intent"
                      className="block text-[11px] font-semibold uppercase tracking-wider text-[#5C6662] mb-1"
                    >
                      Requirement
                    </label>
                    <select
                      id="hero-intent"
                      value={intent}
                      onChange={(e) => setIntent(e.target.value)}
                      className="w-full rounded-xl border border-[#EDE7DA] bg-[#F8F7F2] px-3 py-2 text-xs font-medium text-[#242B29] focus:border-[#174C3C] focus:outline-none"
                    >
                      <option value="explore-homes">Home Designs &amp; Styles</option>
                      <option value="properties">Buy / Rent Properties</option>
                      <option value="build">Custom 3D Construction</option>
                      <option value="materials">Construction Materials</option>
                      <option value="loans">Home Loan Assistance</option>
                    </select>
                  </div>

                  <div>
                    <label
                      htmlFor="hero-budget"
                      className="block text-[11px] font-semibold uppercase tracking-wider text-[#5C6662] mb-1"
                    >
                      Budget Range
                    </label>
                    <select
                      id="hero-budget"
                      value={budget}
                      onChange={(e) => setBudget(e.target.value)}
                      className="w-full rounded-xl border border-[#EDE7DA] bg-[#F8F7F2] px-3 py-2 text-xs font-medium text-[#242B29] focus:border-[#174C3C] focus:outline-none"
                    >
                      <option value="under-75l">Under ₹75 Lakhs</option>
                      <option value="1.5cr">₹75L – ₹1.5 Cr</option>
                      <option value="3cr">₹1.5 Cr – ₹3 Cr</option>
                      <option value="3cr-plus">₹3 Cr+</option>
                    </select>
                  </div>
                </div>

                <div className="flex flex-wrap items-center gap-2.5 pt-1">
                  <button
                    type="submit"
                    className="inline-flex items-center gap-2 rounded-xl bg-[#174C3C] px-5 py-2.5 text-sm font-semibold text-white transition hover:bg-[#10372D]"
                  >
                    <Search className="h-4 w-4 text-[#C49A50]" />
                    Explore Homes
                  </button>
                  <Link
                    href="/build-your-home"
                    className="inline-flex items-center gap-2 rounded-xl border border-[#174C3C] bg-[#F8F7F2] px-5 py-2.5 text-sm font-semibold text-[#174C3C] transition hover:bg-[#EDE7DA]"
                  >
                    <Box className="h-4 w-4 text-[#174C3C]" />
                    Build Your Home
                  </Link>
                  <Link
                    href="/home-loans"
                    className="ml-auto text-xs font-semibold text-[#174C3C] hover:text-[#C49A50] inline-flex items-center gap-1"
                  >
                    Estimate Home Loan EMI <ArrowRight className="h-3.5 w-3.5" />
                  </Link>
                </div>
              </form>
            </motion.div>

            {/* Hero Architectural Photograph */}
            <motion.div
              initial={{ opacity: 0, scale: 0.98 }}
              animate={{ opacity: 1, scale: 1 }}
              transition={{ duration: 0.45, delay: 0.08 }}
              className="lg:col-span-6"
            >
              <div className="relative rounded-3xl overflow-hidden border border-[#EDE7DA] bg-white p-2.5 shadow-md">
                <SmartImage
                  src={MEDIA_MANIFEST.heroLuxuryResidence.src}
                  alt={MEDIA_MANIFEST.heroLuxuryResidence.alt}
                  aspectClass="aspect-[16/10]"
                  className="rounded-2xl"
                  priority
                  caption="Tejas Nirman Residence Showcase · Hyderabad Architectural Series"
                />
                <div className="grid grid-cols-3 gap-2 pt-2.5 text-center">
                  <div className="rounded-xl bg-[#F8F7F2] px-3 py-2">
                    <div className="font-display text-sm font-bold text-[#10372D]">20 Styles</div>
                    <div className="text-[11px] text-[#5C6662]">Architectural Catalog</div>
                  </div>
                  <div className="rounded-xl bg-[#F8F7F2] px-3 py-2">
                    <div className="font-display text-sm font-bold text-[#10372D]">Parametric 3D</div>
                    <div className="text-[11px] text-[#5C6662]">Live BOQ Takeoff</div>
                  </div>
                  <div className="rounded-xl bg-[#F8F7F2] px-3 py-2">
                    <div className="font-display text-sm font-bold text-[#10372D]">B2B + B2C</div>
                    <div className="text-[11px] text-[#5C6662]">Verified Network</div>
                  </div>
                </div>
              </div>
            </motion.div>
          </div>
        </section>

        {/* 2. POPULAR HOME STYLES */}
        <section className="mx-auto max-w-7xl px-4 sm:px-6 lg:px-8 py-16 space-y-8">
          <div className="flex flex-wrap items-end justify-between gap-4">
            <div className="space-y-1.5">
              <span className="text-xs font-semibold uppercase tracking-widest text-[#C49A50]">
                Explore Home Designs
              </span>
              <h2 className="font-display text-3xl font-bold text-[#10372D]">
                Find a home that matches your lifestyle.
              </h2>
            </div>
            <Link
              href="/explore-homes"
              className="inline-flex items-center gap-1.5 rounded-xl border border-[#174C3C]/25 bg-white px-4 py-2 text-xs font-semibold text-[#174C3C] hover:border-[#174C3C]"
            >
              Browse All 20 Home Styles <ArrowRight className="h-3.5 w-3.5" />
            </Link>
          </div>

          <div className="grid gap-6 md:grid-cols-2 lg:grid-cols-3">
            {FEATURED_STYLES.map((style) => (
              <Link
                key={style.slug}
                href={`/explore-homes?style=${style.slug}`}
                className="group rounded-2xl overflow-hidden border border-[#EDE7DA] bg-white shadow-xs transition hover:shadow-md hover:border-[#C49A50]/60"
              >
                <div className="overflow-hidden">
                  <SmartImage
                    src={style.image}
                    alt={style.alt}
                    aspectClass="aspect-[16/10]"
                    className="group-hover:scale-[1.03] transition-transform duration-500"
                  />
                </div>
                <div className="p-5 space-y-2">
                  <div className="flex items-center justify-between gap-2">
                    <span className="text-[11px] font-semibold uppercase tracking-wider text-[#C49A50]">
                      Indicative Build {style.range}
                    </span>
                    <span className="rounded-full bg-[#F8F7F2] px-2.5 py-0.5 text-[10px] font-medium text-[#174C3C]">
                      DEMO CONCEPT
                    </span>
                  </div>
                  <h3 className="font-display text-lg font-bold text-[#10372D] group-hover:text-[#174C3C]">
                    {style.name}
                  </h3>
                  <p className="text-xs text-[#5C6662]">{style.specs}</p>
                </div>
              </Link>
            ))}
          </div>
        </section>

        {/* 3. EXPLORE PROPERTIES */}
        <section className="border-y border-[#EDE7DA] bg-white py-16">
          <div className="mx-auto max-w-7xl px-4 sm:px-6 lg:px-8 space-y-8">
            <div className="flex flex-wrap items-end justify-between gap-4">
              <div className="space-y-1.5">
                <span className="text-xs font-semibold uppercase tracking-widest text-[#C49A50]">
                  Hyderabad &amp; Metro Real Estate
                </span>
                <h2 className="font-display text-3xl font-bold text-[#10372D]">
                  Explore Properties for Sale &amp; Rent
                </h2>
              </div>
              <Link
                href="/properties"
                className="inline-flex items-center gap-1.5 rounded-xl bg-[#174C3C] px-4 py-2 text-xs font-semibold text-white hover:bg-[#10372D]"
              >
                View All Properties <ArrowRight className="h-3.5 w-3.5" />
              </Link>
            </div>

            <div className="grid gap-6 md:grid-cols-3">
              {FEATURED_PROPERTIES.map((prop) => (
                <div
                  key={prop.title}
                  className="rounded-2xl overflow-hidden border border-[#EDE7DA] bg-[#F8F7F2]/60 flex flex-col justify-between"
                >
                  <SmartImage src={prop.image} alt={prop.title} aspectClass="aspect-[16/10]" />
                  <div className="p-5 space-y-3">
                    <div className="flex items-center justify-between text-[11px]">
                      <span className="font-semibold text-[#174C3C]">{prop.type}</span>
                      <span className="rounded-full bg-[#EDE7DA] px-2 py-0.5 font-semibold text-[#242B29]">
                        {prop.badge}
                      </span>
                    </div>
                    <div>
                      <h3 className="font-display text-lg font-bold text-[#10372D]">
                        {prop.title}
                      </h3>
                      <p className="text-xs text-[#5C6662] flex items-center gap-1 mt-1">
                        <MapPin className="h-3.5 w-3.5 text-[#C49A50]" />
                        {prop.location} · {prop.area}
                      </p>
                    </div>
                    <div className="flex items-center justify-between pt-2 border-t border-[#EDE7DA]">
                      <span className="font-display text-xl font-bold text-[#10372D]">
                        {prop.price}
                      </span>
                      <Link
                        href="/properties"
                        className="text-xs font-semibold text-[#174C3C] hover:underline"
                      >
                        Enquire Details →
                      </Link>
                    </div>
                  </div>
                </div>
              ))}
            </div>
          </div>
        </section>

        {/* 4. BUILD YOUR DREAM HOME (3D STUDIO BRIDGE) + 5. CONSTRUCTION COST ESTIMATOR */}
        <section className="mx-auto max-w-7xl px-4 sm:px-6 lg:px-8 py-16 grid lg:grid-cols-12 gap-8 items-stretch">
          <div className="lg:col-span-7 rounded-3xl bg-[#10372D] text-[#F8F7F2] p-8 flex flex-col justify-between gap-6">
            <div className="space-y-4">
              <span className="inline-flex items-center gap-1.5 rounded-full bg-white/10 px-3 py-1 text-xs font-semibold text-[#C49A50]">
                <Box className="h-3.5 w-3.5" /> Parametric 3D Design Studio
              </span>
              <h2 className="font-display text-3xl font-bold">
                Build Your Dream Home in Interactive 3D
              </h2>
              <p className="text-sm sm:text-base text-[#EDE7DA]/85 leading-relaxed max-w-xl">
                From your first floor plan to the final finishing touch, bring your dream home to
                life. Configure plot dimensions, structural walls, rooms, openings, and generate an
                indicative BOQ connected directly to supplier RFQs.
              </p>
            </div>
            <div className="rounded-2xl overflow-hidden border border-white/15">
              <SmartImage
                src={MEDIA_MANIFEST.rccSteelConstruction.src}
                alt={MEDIA_MANIFEST.rccSteelConstruction.alt}
                aspectClass="aspect-[16/9]"
              />
            </div>
            <div className="flex flex-wrap items-center gap-3">
              <Link
                href="/build-your-home"
                className="inline-flex items-center gap-2 rounded-xl bg-[#C49A50] px-5 py-3 text-sm font-semibold text-[#10372D] hover:bg-[#d3aa60] transition"
              >
                Start Designing Your Home <ArrowRight className="h-4 w-4" />
              </Link>
              <Link
                href="/studio"
                className="inline-flex items-center gap-2 rounded-xl border border-white/25 px-5 py-3 text-sm font-semibold text-white hover:bg-white/10 transition"
              >
                Open Saved Studio Projects
              </Link>
            </div>
          </div>

          {/* Construction Cost Estimator */}
          <div className="lg:col-span-5 rounded-3xl border border-[#EDE7DA] bg-white p-8 flex flex-col justify-between gap-5 shadow-xs">
            <div className="space-y-2">
              <div className="flex items-center gap-2 text-xs font-semibold uppercase tracking-wider text-[#C49A50]">
                <Calculator className="h-4 w-4" /> Indicative Estimate Tool
              </div>
              <h3 className="font-display text-2xl font-bold text-[#10372D]">
                Construction Cost Estimator
              </h3>
              <p className="text-xs text-[#5C6662]">
                Estimate structural, finishing, and MEP budgets for Hyderabad residential builds.
              </p>
            </div>

            <div className="space-y-4">
              <div>
                <div className="flex justify-between text-xs font-semibold text-[#242B29] mb-1.5">
                  <label htmlFor="est-sqft-range">Built-Up Area (sq ft)</label>
                  <span className="text-[#174C3C]">{estSqft.toLocaleString("en-IN")} sq ft</span>
                </div>
                <input
                  id="est-sqft-range"
                  type="range"
                  min={800}
                  max={6000}
                  step={100}
                  value={estSqft}
                  onChange={(e) => setEstSqft(Number(e.target.value))}
                  className="w-full accent-[#174C3C]"
                />
              </div>

              <div>
                <span className="block text-xs font-semibold text-[#242B29] mb-1.5">
                  Specification Package
                </span>
                <div className="grid grid-cols-3 gap-2">
                  {(["STANDARD", "PREMIUM", "LUXURY"] as const).map((tier) => (
                    <button
                      key={tier}
                      type="button"
                      onClick={() => setEstTier(tier)}
                      className={`rounded-xl py-2 text-xs font-semibold border transition ${
                        estTier === tier
                          ? "bg-[#174C3C] border-[#174C3C] text-white"
                          : "bg-[#F8F7F2] border-[#EDE7DA] text-[#242B29] hover:border-[#C49A50]"
                      }`}
                    >
                      {tier}
                    </button>
                  ))}
                </div>
              </div>

              <div className="rounded-2xl bg-[#F8F7F2] border border-[#EDE7DA] p-4 space-y-2">
                <div className="flex items-baseline justify-between">
                  <span className="text-xs text-[#5C6662]">
                    Indicative Total (@ ₹{costBreakdown.ratePerSqft.toLocaleString("en-IN")}/sq ft)
                  </span>
                  <span className="font-display text-2xl font-bold text-[#10372D]">
                    ₹{(costBreakdown.total / 100000).toFixed(2)} Lakhs
                  </span>
                </div>
                <div className="grid grid-cols-3 gap-2 pt-2 border-t border-[#EDE7DA] text-[11px]">
                  <div>
                    <div className="text-[#5C6662]">Structure</div>
                    <div className="font-semibold text-[#242B29]">
                      ₹{(costBreakdown.structure / 100000).toFixed(1)}L
                    </div>
                  </div>
                  <div>
                    <div className="text-[#5C6662]">Finishes</div>
                    <div className="font-semibold text-[#242B29]">
                      ₹{(costBreakdown.finishes / 100000).toFixed(1)}L
                    </div>
                  </div>
                  <div>
                    <div className="text-[#5C6662]">MEP &amp; Solar</div>
                    <div className="font-semibold text-[#242B29]">
                      ₹{(costBreakdown.mep / 100000).toFixed(1)}L
                    </div>
                  </div>
                </div>
              </div>
              <p className="text-[11px] text-[#5C6662]">
                Indicative planning estimate only — not an engineering quotation or certified structural BOQ.
              </p>
            </div>

            <Link
              href="/build-your-home"
              className="inline-flex items-center justify-center gap-2 rounded-xl bg-[#174C3C] px-4 py-2.5 text-sm font-semibold text-white hover:bg-[#10372D]"
            >
              Generate 3D Model &amp; Custom BOQ <ArrowRight className="h-4 w-4" />
            </Link>
          </div>
        </section>

        {/* 6. TRUSTED BUILDERS & ARCHITECTS + 7. MATERIALS MARKETPLACE */}
        <section className="border-y border-[#EDE7DA] bg-white py-16">
          <div className="mx-auto max-w-7xl px-4 sm:px-6 lg:px-8 space-y-14">
            {/* Trusted Construction Network */}
            <div className="space-y-6">
              <div className="flex flex-wrap items-end justify-between gap-4">
                <div>
                  <span className="text-xs font-semibold uppercase tracking-widest text-[#C49A50]">
                    Trusted Construction Network
                  </span>
                  <h2 className="font-display text-3xl font-bold text-[#10372D]">
                    Connect with builders, architects, suppliers and experts who help turn plans into reality.
                  </h2>
                </div>
                <Link
                  href="/business-network"
                  className="text-xs font-semibold text-[#174C3C] hover:underline"
                >
                  Explore Full Network →
                </Link>
              </div>
              <div className="grid gap-5 md:grid-cols-3">
                {FEATURED_PROFESSIONALS.map((pro) => (
                  <div
                    key={pro.name}
                    className="rounded-2xl border border-[#EDE7DA] bg-[#F8F7F2] p-5 space-y-3"
                  >
                    <div className="flex items-center justify-between text-[11px]">
                      <span className="font-semibold text-[#174C3C]">{pro.category}</span>
                      <span className="rounded-full bg-[#EDE7DA] px-2 py-0.5 font-medium text-[#242B29]">
                        {pro.badge}
                      </span>
                    </div>
                    <h3 className="font-display text-lg font-bold text-[#10372D]">{pro.name}</h3>
                    <p className="text-xs text-[#5C6662]">{pro.specialty}</p>
                    <div className="pt-2 border-t border-[#EDE7DA] flex items-center justify-between text-xs text-[#5C6662]">
                      <span>{pro.city}</span>
                      <Link href="/business-network" className="font-semibold text-[#174C3C]">
                        View Profile
                      </Link>
                    </div>
                  </div>
                ))}
              </div>
            </div>

            {/* Materials Marketplace */}
            <div className="grid lg:grid-cols-12 gap-8 items-center">
              <div className="lg:col-span-5 rounded-3xl overflow-hidden border border-[#EDE7DA]">
                <SmartImage
                  src={MEDIA_MANIFEST.materialsDepot.src}
                  alt={MEDIA_MANIFEST.materialsDepot.alt}
                  aspectClass="aspect-[16/10]"
                />
              </div>
              <div className="lg:col-span-7 space-y-5">
                <div>
                  <span className="text-xs font-semibold uppercase tracking-widest text-[#C49A50]">
                    B2B &amp; Direct Bulk Supply
                  </span>
                  <h2 className="font-display text-3xl font-bold text-[#10372D]">
                    Construction Materials Marketplace
                  </h2>
                  <p className="text-sm text-[#5C6662] mt-1">
                    Compare verified material specifications, indicative unit rates, and submit bulk RFQs.
                  </p>
                </div>
                <div className="grid sm:grid-cols-2 md:grid-cols-3 gap-3">
                  {MATERIAL_CATEGORIES.map((mat) => {
                    const Icon = mat.icon;
                    return (
                      <Link
                        key={mat.name}
                        href="/materials"
                        className="rounded-xl border border-[#EDE7DA] bg-[#F8F7F2] p-3.5 hover:border-[#C49A50] transition"
                      >
                        <Icon className="h-4 w-4 text-[#174C3C] mb-1.5" />
                        <div className="text-xs font-bold text-[#10372D]">{mat.name}</div>
                        <div className="text-[11px] text-[#5C6662] mt-0.5">
                          {mat.indicative} / {mat.unit}
                        </div>
                      </Link>
                    );
                  })}
                </div>
                <Link
                  href="/materials"
                  className="inline-flex items-center gap-2 rounded-xl bg-[#174C3C] px-4 py-2.5 text-xs font-semibold text-white hover:bg-[#10372D]"
                >
                  Open Materials Marketplace <ArrowRight className="h-3.5 w-3.5" />
                </Link>
              </div>
            </div>
          </div>
        </section>

        {/* 8. HOME LOAN ASSISTANCE + 9. RENOVATION & INTERIORS */}
        <section className="mx-auto max-w-7xl px-4 sm:px-6 lg:px-8 py-16 grid lg:grid-cols-2 gap-8">
          <div className="rounded-3xl border border-[#EDE7DA] bg-white p-8 space-y-5">
            <div className="flex items-center justify-between">
              <span className="inline-flex items-center gap-1.5 rounded-full bg-[#F8F7F2] px-3 py-1 text-xs font-semibold text-[#174C3C]">
                <Landmark className="h-3.5 w-3.5 text-[#C49A50]" /> Home Loan Support
              </span>
              <span className="text-[11px] font-medium text-[#5C6662]">
                Tejas Nirman is a facilitator, not a bank
              </span>
            </div>
            <h2 className="font-display text-2xl font-bold text-[#10372D]">
              Explore financing options and connect with finance partners for your home journey.
            </h2>
            <p className="text-sm text-[#5C6662] leading-relaxed">
              Use our reducing-balance EMI calculator, estimate home purchase or plot-plus-construction
              affordability, and submit a consent-based finance enquiry routed securely to authorized
              lending partners.
            </p>
            <div className="grid grid-cols-3 gap-2.5 text-xs">
              <div className="rounded-xl bg-[#F8F7F2] p-3">
                <Banknote className="h-4 w-4 text-[#174C3C] mb-1" />
                <div className="font-semibold text-[#10372D]">Construction Loans</div>
              </div>
              <div className="rounded-xl bg-[#F8F7F2] p-3">
                <Home className="h-4 w-4 text-[#174C3C] mb-1" />
                <div className="font-semibold text-[#10372D]">Plot + Build Finance</div>
              </div>
              <div className="rounded-xl bg-[#F8F7F2] p-3">
                <ShieldCheck className="h-4 w-4 text-[#174C3C] mb-1" />
                <div className="font-semibold text-[#10372D]">Consent Protected</div>
              </div>
            </div>
            <Link
              href="/home-loans"
              className="inline-flex items-center gap-2 rounded-xl bg-[#174C3C] px-5 py-2.5 text-sm font-semibold text-white hover:bg-[#10372D]"
            >
              Open EMI Calculator &amp; Loan Support <ArrowRight className="h-4 w-4" />
            </Link>
          </div>

          <div className="rounded-3xl border border-[#EDE7DA] bg-white overflow-hidden flex flex-col justify-between">
            <SmartImage
              src={MEDIA_MANIFEST.luxuryLivingKitchen.src}
              alt={MEDIA_MANIFEST.luxuryLivingKitchen.alt}
              aspectClass="aspect-[16/9]"
            />
            <div className="p-7 space-y-3">
              <span className="text-xs font-semibold uppercase tracking-widest text-[#C49A50]">
                Turnkey Execution &amp; Upgrades
              </span>
              <h3 className="font-display text-2xl font-bold text-[#10372D]">
                Renovation, Interiors &amp; Solar Rooftops
              </h3>
              <p className="text-sm text-[#5C6662]">
                Modular kitchens, structural remodeling, waterproofing, landscaping, and rooftop solar
                installations by vetted specialists.
              </p>
              <Link
                href="/construction-services"
                className="inline-flex items-center gap-1.5 text-sm font-semibold text-[#174C3C] hover:underline"
              >
                Browse Construction Services <ArrowRight className="h-4 w-4" />
              </Link>
            </div>
          </div>
        </section>

        {/* 10. VERIFIED BUSINESS NETWORK + 11. TESTIMONIALS */}
        <section className="border-y border-[#EDE7DA] bg-[#10372D] text-[#F8F7F2] py-16">
          <div className="mx-auto max-w-7xl px-4 sm:px-6 lg:px-8 space-y-12">
            <div className="grid lg:grid-cols-12 gap-8 items-center">
              <div className="lg:col-span-7 space-y-4">
                <span className="text-xs font-semibold uppercase tracking-widest text-[#C49A50]">
                  Business Network
                </span>
                <h2 className="font-display text-3xl sm:text-4xl font-bold">
                  Grow your construction business with a connected network of buyers, builders, suppliers and professionals.
                </h2>
                <p className="text-sm sm:text-base text-[#EDE7DA]/85 max-w-2xl">
                  Dedicated B2B portals for builders, manually approved suppliers, architects, and
                  regulated finance partners—complete with RFQs, quotes, purchase orders, deliveries,
                  and consent-gated loan lead management.
                </p>
                <div className="flex flex-wrap gap-3 pt-2">
                  <Link
                    href="/business-network#register-business"
                    className="inline-flex items-center gap-2 rounded-xl bg-[#C49A50] px-5 py-3 text-sm font-semibold text-[#10372D] hover:bg-[#d3aa60]"
                  >
                    <HardHat className="h-4 w-4" />
                    Register Your Business
                  </Link>
                  <Link
                    href="/login?portal=business"
                    className="inline-flex items-center gap-2 rounded-xl border border-white/25 px-5 py-3 text-sm font-semibold text-white hover:bg-white/10"
                  >
                    Open Business / Supplier Portal
                  </Link>
                </div>
              </div>
              <div className="lg:col-span-5 rounded-3xl overflow-hidden border border-white/15">
                <SmartImage
                  src={MEDIA_MANIFEST.courtyardPoolSolar.src}
                  alt={MEDIA_MANIFEST.courtyardPoolSolar.alt}
                  aspectClass="aspect-[16/10]"
                />
              </div>
            </div>

            {/* Customer Testimonials (Pilot Demo) */}
            <div className="grid gap-5 md:grid-cols-3 pt-4 border-t border-white/10">
              {[
                {
                  quote:
                    "Planning our 2,600 sq ft Telangana courtyard home in 3D and seeing indicative cement and steel quantities upfront gave our family real clarity.",
                  author: "Srinivas & Kavitha G. (Pilot Story)",
                  city: "Kokapet, Hyderabad"
                },
                {
                  quote:
                    "Manual verification and document review keep unverified brokers out of our bulk RFQ pipeline. Our supplier quotes are cleaner and faster.",
                  author: "Vikramaditya R. (Demo Builder)",
                  city: "Banjara Hills, Hyderabad"
                },
                {
                  quote:
                    "Separating loan eligibility estimation from bank-side underwriting protects our customers while connecting serious homebuilders to finance desks.",
                  author: "Meera N. (Demo Finance Desk)",
                  city: "Hitec City, Hyderabad"
                }
              ].map((t) => (
                <div key={t.author} className="rounded-2xl bg-white/5 border border-white/10 p-5 space-y-3">
                  <Quote className="h-5 w-5 text-[#C49A50]" />
                  <p className="text-xs sm:text-sm text-[#EDE7DA]/90 leading-relaxed">{t.quote}</p>
                  <div className="text-xs font-semibold text-white">{t.author}</div>
                  <div className="text-[11px] text-[#EDE7DA]/70 flex items-center gap-1">
                    <BadgeCheck className="h-3.5 w-3.5 text-[#C49A50]" /> {t.city}
                  </div>
                </div>
              ))}
            </div>
          </div>
        </section>

        {/* 12. PARTNER REGISTRATION & REQUIREMENTS ENQUIRY DESK */}
        <section className="mx-auto max-w-7xl px-4 sm:px-6 lg:px-8 py-14 space-y-6">
          <div className="rounded-2xl border border-[#C49A50]/35 bg-white p-6 flex flex-wrap items-center justify-between gap-4">
            <div className="flex items-center gap-3">
              <Building2 className="h-6 w-6 text-[#174C3C]" />
              <div>
                <h3 className="font-display text-lg font-bold text-[#10372D]">
                  Ready to join the Tejas Nirman Partner Network?
                </h3>
                <p className="text-xs text-[#5C6662]">
                  Submit company credentials, GSTIN/RERA/COA records, and service zones for manual review.
                </p>
              </div>
            </div>
            <Link
              href="/business-network#register-business"
              className="rounded-xl bg-[#174C3C] px-4 py-2.5 text-xs font-semibold text-white hover:bg-[#10372D]"
            >
              Start Business Onboarding
            </Link>
          </div>
          <EnquiryAndContactSection />
        </section>
      </main>

      <MarketplaceFooter />
    </div>
  );
}
