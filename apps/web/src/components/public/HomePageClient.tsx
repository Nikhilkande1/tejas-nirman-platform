"use client";

import React, { useMemo, useState } from "react";
import Link from "next/link";
import { useRouter } from "next/navigation";
import { useQuery } from "@tanstack/react-query";
import type {
  BusinessProfileView,
  CategoryView,
  HomeDesignStyleView,
  PropertyView
} from "@tejas-nirman/contracts";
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
import { HotCakeDealsShowcase, HotCakeTickerBar } from "@/components/public/HotCakeDealsShowcase";
import { SmartImage } from "@/components/ui/SmartImage";
import { EnquiryAndContactSection } from "@/components/EnquiryAndContactSection";
import { apiRequest } from "@/lib/api-client";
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
    slug: "kokapet-sky-villa-01",
    title: "Deccan Crest Courtyard Villa",
    location: "Kokapet, Hyderabad",
    price: "₹2.85 Cr",
    type: "Villa · Buy",
    area: "3,450 sq ft · 4 BHK",
    image: MEDIA_MANIFEST.gatedCommunityVillas.src,
    badge: "DEMO LISTING"
  },
  {
    slug: "narsingi-duplex-03",
    title: "Narsingi Sky Garden Duplex",
    location: "Narsingi, Hyderabad",
    price: "₹1.72 Cr",
    type: "Independent House · Buy",
    area: "2,620 sq ft · 3 BHK",
    image: MEDIA_MANIFEST.southIndianVilla.src,
    badge: "DEMO LISTING"
  },
  {
    slug: "gachibowli-plot-02",
    title: "Gachibowli Corner Residential Plot",
    location: "Gachibowli, Hyderabad",
    price: "₹1.35 Cr",
    type: "HMDA Residential Plot",
    area: "360 Sq Yards · East Facing",
    image: MEDIA_MANIFEST.hmdaCornerPlot.src,
    badge: "DEMO LISTING"
  }
];

const FEATURED_PROFESSIONALS = [
  {
    name: "Deccan Skyline Infra Developers",
    category: "Builders & Turnkey Contractors",
    city: "Banjara Hills, Hyderabad",
    specialty: "G+1 to G+4 Villas & Boutique Apartments",
    badge: "DEMO · VERIFIED WORKSPACE",
    image: MEDIA_MANIFEST.boutiqueCommercialBay.src
  },
  {
    name: "Studio Nava Vastu & Architecture",
    category: "Architects & Interior Designers",
    city: "Jubilee Hills, Hyderabad",
    specialty: "Courtyard Contemporaries & Passive Cooling",
    badge: "DEMO PROFILE",
    image: MEDIA_MANIFEST.staircaseHomeOffice.src
  },
  {
    name: "Telangana Structural Associates",
    category: "Structural Engineers",
    city: "Madhapur, Hyderabad",
    specialty: "IS 456 RCC & Foundation Engineering",
    badge: "DEMO PROFILE",
    image: MEDIA_MANIFEST.foundationBrickworkSite.src
  }
];

const MATERIAL_CATEGORIES = [
  { name: "OPC 53 / PPC Cement", unit: "50 kg Bag", indicative: "₹365 – ₹415", icon: Package, image: MEDIA_MANIFEST.materialsDepot.src },
  { name: "Fe 550D TMT Steel", unit: "Metric Ton", indicative: "₹61,500 – ₹66,000", icon: Hammer, image: MEDIA_MANIFEST.rccSteelConstruction.src },
  { name: "AAC Blocks (200mm)", unit: "Cubic Meter", indicative: "₹3,850 – ₹4,250", icon: Layers, image: MEDIA_MANIFEST.foundationBrickworkSite.src },
  { name: "Vitrified & Ceramic Tiles", unit: "Sq Ft", indicative: "₹58 – ₹165", icon: Compass, image: MEDIA_MANIFEST.luxuryLivingKitchen.src },
  { name: "Exterior & Interior Paints", unit: "20L Bucket", indicative: "₹3,400 – ₹7,900", icon: PaintBucket, image: MEDIA_MANIFEST.renovationInteriors.src },
  { name: "FRLS Copper & Switchgear", unit: "Coils / Unit", indicative: "₹1,450 – ₹6,800", icon: Wrench, image: MEDIA_MANIFEST.industrialLoftHouse.src }
];

export function HomePageClient() {
  const router = useRouter();
  const [location, setLocation] = useState("Hyderabad");
  const [intent, setIntent] = useState("explore-homes");
  const [budget, setBudget] = useState("1.5cr");

  const stylesQuery = useQuery({
    queryKey: ["home", "styles"],
    queryFn: async () => (await apiRequest<HomeDesignStyleView[]>("/marketplace/home-styles")).data
  });
  const propertiesQuery = useQuery({
    queryKey: ["home", "properties"],
    queryFn: async () => (await apiRequest<PropertyView[]>("/marketplace/properties")).data
  });
  const businessesQuery = useQuery({
    queryKey: ["home", "businesses"],
    queryFn: async () => (await apiRequest<BusinessProfileView[]>("/marketplace/businesses")).data
  });
  const categoriesQuery = useQuery({
    queryKey: ["home", "categories"],
    queryFn: async () => (await apiRequest<CategoryView[]>("/catalog/categories")).data
  });

  const liveStyles = useMemo(() => {
    const items = stylesQuery.data ?? [];
    if (items.length === 0) return FEATURED_STYLES;
    return items.slice(0, 6).map((s) => ({
      slug: s.slug,
      name: s.name,
      range: `₹${Math.round(s.indicativeCostMinInr / 100000)}L – ₹${Math.round(s.indicativeCostMaxInr / 100000)}L`,
      specs: `${s.typicalPlotDimensions} · ${s.typicalBuiltupAreaSqft.toLocaleString("en-IN")} sq ft`,
      image: s.heroImageUrl || MEDIA_MANIFEST.heroLuxuryResidence.src,
      alt: s.name
    }));
  }, [stylesQuery.data]);

  const liveProperties = useMemo(() => {
    const items = propertiesQuery.data ?? [];
    if (items.length === 0) return FEATURED_PROPERTIES;
    return items.slice(0, 3).map((p) => ({
      slug: p.slug,
      title: p.title,
      location: `${p.locality}, ${p.cityName}`,
      price:
        p.listingMode === "RENT" && p.monthlyRentInr
          ? `₹${p.monthlyRentInr.toLocaleString("en-IN")}/mo`
          : p.priceInr >= 10000000
            ? `₹${(p.priceInr / 10000000).toFixed(2)} Cr`
            : `₹${Math.round(p.priceInr / 100000)}L`,
      type: `${p.propertyType.replace(/_/g, " ")} · ${p.listingMode}`,
      area: `${p.areaSqft.toLocaleString("en-IN")} sq ft${p.bedrooms > 0 ? ` · ${p.bedrooms} BHK` : ""}`,
      image: p.primaryImageUrl || MEDIA_MANIFEST.gatedCommunityVillas.src,
      badge: p.demo ? "DEMO LISTING" : p.verificationStatus
    }));
  }, [propertiesQuery.data]);

  const liveProfessionals = useMemo(() => {
    const items = businessesQuery.data ?? [];
    if (items.length === 0) return FEATURED_PROFESSIONALS;
    return items.slice(0, 3).map((b) => ({
      name: b.businessName,
      category: b.categoryName,
      city: b.cityName,
      specialty: b.specialties || b.portfolioSummary || b.serviceAreasText,
      badge: b.demo ? "DEMO PROFILE" : b.verificationStatus,
      image: b.imageUrl || MEDIA_MANIFEST.boutiqueCommercialBay.src
    }));
  }, [businessesQuery.data]);

  const liveCategoryCount = categoriesQuery.data?.length ?? 29;
  const liveStyleCount = stylesQuery.data?.length ?? 20;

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
    <div className="min-h-screen bg-[#EEF2FA]/40 text-[#1E2433]">
      <MarketplaceHeader />

      <main>
        <HotCakeTickerBar />
        {/* 1. HERO SECTION */}
        <section className="relative overflow-hidden border-b border-[#7896F6]/25 bg-gradient-to-br from-[#EEF2FA] via-[#F4F7FE] to-[#EDF2FD]/65 pt-10 pb-16 lg:py-18">
          <div
            aria-hidden="true"
            className="pointer-events-none absolute -top-24 -left-16 h-96 w-96 rounded-full bg-[#7896F6]/18 blur-3xl"
          />
          <div
            aria-hidden="true"
            className="pointer-events-none absolute -bottom-24 right-0 h-[28rem] w-[28rem] rounded-full bg-[#5D7CE6]/14 blur-3xl"
          />
          <div className="relative mx-auto max-w-7xl px-4 sm:px-6 lg:px-8 grid lg:grid-cols-12 gap-10 items-center">
            <motion.div
              initial={{ opacity: 0, y: 14 }}
              animate={{ opacity: 1, y: 0 }}
              transition={{ duration: 0.4 }}
              className="lg:col-span-6 space-y-6"
            >
              <div className="inline-flex items-center gap-2 rounded-full tn-glass-gold px-4 py-1.5 text-xs font-semibold text-[#5D7CE6]">
                <Sparkles className="h-3.5 w-3.5 text-[#6685F0]" />
                Build. Buy. Design. Finance. All in One Place.
              </div>

              <h1 className="font-display text-4xl sm:text-5xl lg:text-[3.4rem] font-bold tracking-tight text-[#1E2433] leading-[1.06]">
                Your Dream Home Starts Here.
              </h1>

              <p className="max-w-xl text-base sm:text-lg text-[#636E85] leading-relaxed">
                Discover homes, plan construction, connect with trusted professionals and explore
                financing — all in one place.
              </p>

              {/* Interactive Multi-Mode Frosted Glass Search Bar */}
              <form
                onSubmit={handleHeroSearch}
                className="rounded-3xl tn-glass p-4 space-y-3"
              >
                <div className="grid gap-2.5 sm:grid-cols-3">
                  <div>
                    <label
                      htmlFor="hero-location"
                      className="block text-[11px] font-semibold uppercase tracking-wider text-[#636E85] mb-1"
                    >
                      Location
                    </label>
                    <select
                      id="hero-location"
                      value={location}
                      onChange={(e) => setLocation(e.target.value)}
                      className="w-full rounded-xl border border-white/80 bg-white/70 backdrop-blur-md px-3 py-2 text-xs font-medium text-[#1E2433] focus:border-[#5D7CE6] focus:outline-none"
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
                      className="block text-[11px] font-semibold uppercase tracking-wider text-[#636E85] mb-1"
                    >
                      Requirement
                    </label>
                    <select
                      id="hero-intent"
                      value={intent}
                      onChange={(e) => setIntent(e.target.value)}
                      className="w-full rounded-xl border border-white/80 bg-white/70 backdrop-blur-md px-3 py-2 text-xs font-medium text-[#1E2433] focus:border-[#5D7CE6] focus:outline-none"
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
                      className="block text-[11px] font-semibold uppercase tracking-wider text-[#636E85] mb-1"
                    >
                      Budget Range
                    </label>
                    <select
                      id="hero-budget"
                      value={budget}
                      onChange={(e) => setBudget(e.target.value)}
                      className="w-full rounded-xl border border-white/80 bg-white/70 backdrop-blur-md px-3 py-2 text-xs font-medium text-[#1E2433] focus:border-[#5D7CE6] focus:outline-none"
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
                    className="inline-flex items-center gap-2 rounded-xl bg-gradient-to-r from-[#5D7CE6] to-[#4B6BD8] px-5 py-2.5 text-sm font-semibold text-[#EEF2FA] shadow-sm transition hover:from-[#6786EA] hover:to-[#4B6BD8]"
                  >
                    <Search className="h-4 w-4 text-[#DCE5FF]" />
                    Explore Homes
                  </button>
                  <Link
                    href="/build-your-home"
                    className="inline-flex items-center gap-2 rounded-xl bg-gradient-to-r from-[#6685F0] to-[#4F6EE0] px-5 py-2.5 text-sm font-semibold text-[#EEF2FA] shadow-sm transition hover:from-[#5A78EA] hover:to-[#4260D0]"
                  >
                    <Box className="h-4 w-4 text-[#DCE5FF]" />
                    Build Your Home
                  </Link>
                  <Link
                    href="/home-loans"
                    className="ml-auto text-xs font-semibold text-[#5D7CE6] hover:text-[#6685F0] inline-flex items-center gap-1 transition"
                  >
                    Estimate Home Loan EMI <ArrowRight className="h-3.5 w-3.5" />
                  </Link>
                </div>
              </form>
            </motion.div>

            {/* Hero Architectural Photograph with Glassmorphism Spatial HUD Overlays */}
            <motion.div
              initial={{ opacity: 0, scale: 0.98 }}
              animate={{ opacity: 1, scale: 1 }}
              transition={{ duration: 0.45, delay: 0.08 }}
              className="lg:col-span-6"
            >
              <div className="relative rounded-3xl tn-glass p-3">
                <div className="relative">
                  <SmartImage
                    src={MEDIA_MANIFEST.heroLuxuryResidence.src}
                    alt={MEDIA_MANIFEST.heroLuxuryResidence.alt}
                    aspectClass="aspect-[16/10]"
                    className="rounded-2xl"
                    priority
                    caption="Tejas Nirman Residence Showcase · Hyderabad Series"
                  />

                  {/* Floating Glassmorphism HUD Callout Pills & Leader Pins matching reference Spatial Studio */}
                  <div className="hidden sm:flex flex-col gap-2 absolute top-3 right-3 rounded-2xl tn-glass px-3.5 py-2.5 text-[11px] max-w-[195px]">
                    <div className="font-semibold text-[#1E2433] flex items-center justify-between gap-2">
                      <span>Project Summary</span>
                      <span className="h-2 w-2 rounded-full bg-[#6685F0]" />
                    </div>
                    <div className="grid grid-cols-2 gap-x-3 gap-y-1 text-[#1E2433]">
                      <span className="text-[#636E85]">Area</span>
                      <span className="font-semibold text-right">2,400 sq ft</span>
                      <span className="text-[#636E85]">Floors</span>
                      <span className="font-semibold text-right">G + 1</span>
                      <span className="text-[#636E85]">Est.</span>
                      <span className="font-semibold text-[#5D7CE6] text-right">₹68L+</span>
                    </div>
                  </div>

                  <div className="hidden sm:inline-flex items-center gap-2 absolute top-3 left-3 rounded-full tn-glass px-3 py-1.5 text-[11px] font-semibold text-[#1E2433]">
                    <span className="h-2 w-2 rounded-full bg-[#6685F0]" />
                    Courtyard Villa · 3D Spatial Ready
                  </div>

                  <div className="hidden md:inline-flex items-center gap-1.5 absolute left-3 top-1/2 -translate-y-1/2 rounded-full tn-glass px-3 py-1 text-[11px] font-medium text-[#1E2433]">
                    <span className="font-semibold text-[#5D7CE6]">Kitchen</span>
                    <span className="text-[#8A94AA]">|</span>
                    <span>40 m²</span>
                  </div>

                  <div className="hidden md:inline-flex items-center gap-1.5 absolute right-3 bottom-14 rounded-full tn-glass px-3 py-1 text-[11px] font-medium text-[#1E2433]">
                    <span className="font-semibold text-[#5D7CE6]">Living</span>
                    <span className="text-[#8A94AA]">|</span>
                    <span>52 m²</span>
                  </div>
                </div>

                {/* Floating Bottom Frosted Dock Strip */}
                <div className="grid grid-cols-3 gap-2.5 pt-3 text-center">
                  <div className="rounded-2xl tn-glass-dock px-3 py-2.5">
                    <div className="font-display text-sm font-bold text-[#5D7CE6]">{liveStyleCount} Styles</div>
                    <div className="text-[11px] text-[#636E85]">Architectural Catalog</div>
                  </div>
                  <div className="rounded-2xl tn-glass-dock px-3 py-2.5">
                    <div className="font-display text-sm font-bold text-[#1E2433]">{liveCategoryCount} Material Trades</div>
                    <div className="text-[11px] text-[#636E85]">Parametric 3D + BOQ</div>
                  </div>
                  <div className="rounded-2xl tn-glass-dock px-3 py-2.5">
                    <div className="font-display text-sm font-bold text-[#5D7CE6]">B2B + B2C</div>
                    <div className="text-[11px] text-[#636E85]">Verified Network</div>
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
              <span className="text-xs font-semibold uppercase tracking-widest text-[#6685F0]">
                Explore Home Designs
              </span>
              <h2 className="font-display text-3xl font-bold text-[#1E2433]">
                Find a home that matches your lifestyle.
              </h2>
            </div>
            <Link
              href="/explore-homes"
              className="inline-flex items-center gap-1.5 rounded-xl tn-glass-soft px-4 py-2 text-xs font-semibold text-[#5D7CE6] hover:border-[#7896F6]"
            >
              Browse All 20 Home Styles <ArrowRight className="h-3.5 w-3.5" />
            </Link>
          </div>

          <div className="grid gap-6 md:grid-cols-2 lg:grid-cols-3">
            {liveStyles.map((style) => (
              <Link
                key={style.slug}
                href={`/explore-homes?style=${style.slug}`}
                className="group rounded-3xl overflow-hidden tn-glass-soft transition duration-300 hover:-translate-y-0.5 hover:shadow-lg hover:border-[#7896F6]/65"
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
                    <span className="text-[11px] font-semibold uppercase tracking-wider text-[#6685F0]">
                      Indicative Build {style.range}
                    </span>
                    <span className="rounded-full tn-glass-gold px-2.5 py-0.5 text-[10px] font-semibold text-[#5D7CE6]">
                      DEMO CONCEPT
                    </span>
                  </div>
                  <h3 className="font-display text-lg font-bold text-[#1E2433] group-hover:text-[#5D7CE6]">
                    {style.name}
                  </h3>
                  <p className="text-xs text-[#636E85]">{style.specs}</p>
                </div>
              </Link>
            ))}
          </div>
        </section>

        {/* 2B. HOT CAKE PROPERTIES & FLASH BUILDER DEALS */}
        <HotCakeDealsShowcase />

        {/* 3. EXPLORE PROPERTIES */}
        <section className="border-y border-[#7896F6]/25 bg-white/45 backdrop-blur-sm py-16">
          <div className="mx-auto max-w-7xl px-4 sm:px-6 lg:px-8 space-y-8">
            <div className="flex flex-wrap items-end justify-between gap-4">
              <div className="space-y-1.5">
                <span className="text-xs font-semibold uppercase tracking-widest text-[#6685F0]">
                  Hyderabad &amp; Metro Real Estate
                </span>
                <h2 className="font-display text-3xl font-bold text-[#1E2433]">
                  Explore Properties for Sale &amp; Rent
                </h2>
              </div>
              <Link
                href="/properties"
                className="inline-flex items-center gap-1.5 rounded-xl bg-gradient-to-r from-[#5D7CE6] to-[#4B6BD8] px-4 py-2 text-xs font-semibold text-white hover:from-[#6786EA] hover:to-[#4B6BD8] shadow-xs"
              >
                View All Properties <ArrowRight className="h-3.5 w-3.5" />
              </Link>
            </div>

            <div className="grid gap-6 md:grid-cols-3">
              {liveProperties.map((prop) => (
                <div
                  key={prop.title}
                  className="rounded-3xl overflow-hidden tn-glass flex flex-col justify-between"
                >
                  <SmartImage src={prop.image} alt={prop.title} aspectClass="aspect-[16/10]" />
                  <div className="p-5 space-y-3">
                    <div className="flex items-center justify-between text-[11px]">
                      <span className="font-semibold text-[#5D7CE6]">{prop.type}</span>
                      <span className="rounded-full tn-glass-gold px-2.5 py-0.5 font-semibold text-[#1E2433]">
                        {prop.badge}
                      </span>
                    </div>
                    <div>
                      <h3 className="font-display text-lg font-bold text-[#1E2433]">
                        {prop.title}
                      </h3>
                      <p className="text-xs text-[#636E85] flex items-center gap-1 mt-1">
                        <MapPin className="h-3.5 w-3.5 text-[#6685F0]" />
                        {prop.location} · {prop.area}
                      </p>
                    </div>
                    <div className="flex items-center justify-between pt-2 border-t border-[#7896F6]/25">
                      <span className="font-display text-xl font-bold text-[#5D7CE6]">
                        {prop.price}
                      </span>
                      <Link
                        href={`/properties/${prop.slug}`}
                        className="text-xs font-semibold text-[#6685F0] hover:underline"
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
          <div className="lg:col-span-7 rounded-3xl bg-gradient-to-br from-[#1E2433] via-[#222E4D] to-[#131A2D] text-[#EEF2FA] p-8 flex flex-col justify-between gap-6 border border-[#7896F6]/30 shadow-lg">
            <div className="space-y-4">
              <span className="inline-flex items-center gap-1.5 rounded-full tn-glass-dark px-3.5 py-1 text-xs font-semibold text-[#DCE5FF]">
                <Box className="h-3.5 w-3.5 text-[#7896F6]" /> Parametric 3D Design Studio
              </span>
              <h2 className="font-display text-3xl font-bold">
                Build Your Dream Home in Interactive 3D
              </h2>
              <p className="text-sm sm:text-base text-[#E3EAF8]/88 leading-relaxed max-w-xl">
                From your first floor plan to the final finishing touch, bring your dream home to
                life. Configure plot dimensions, structural walls, rooms, openings, and generate an
                indicative BOQ connected directly to supplier RFQs.
              </p>
            </div>
            <div className="relative rounded-2xl overflow-hidden border border-[#DCE5FF]/20">
              <SmartImage
                src={MEDIA_MANIFEST.rccSteelConstruction.src}
                alt={MEDIA_MANIFEST.rccSteelConstruction.alt}
                aspectClass="aspect-[16/9]"
              />
            </div>
            <div className="flex flex-wrap items-center gap-3">
              <Link
                href="/build-your-home"
                className="inline-flex items-center gap-2 rounded-full bg-gradient-to-r from-[#7896F6] to-[#5D7CE6] px-5 py-3 text-sm font-semibold text-white hover:brightness-105 transition shadow-[0_10px_24px_-6px_rgba(93,124,230,0.55)]"
              >
                Start Designing Your Home <ArrowRight className="h-4 w-4" />
              </Link>
              <Link
                href="/studio"
                className="inline-flex items-center gap-2 rounded-xl tn-glass-dark px-5 py-3 text-sm font-semibold text-white hover:bg-white/15 transition"
              >
                Open Saved Studio Projects
              </Link>
            </div>
          </div>

          {/* Construction Cost Estimator */}
          <div className="lg:col-span-5 rounded-3xl tn-glass overflow-hidden flex flex-col justify-between">
            <SmartImage
              src={MEDIA_MANIFEST.foundationBrickworkSite.src}
              alt={MEDIA_MANIFEST.foundationBrickworkSite.alt}
              aspectClass="aspect-[21/9]"
              caption="Indicative Construction Planning Benchmark"
            />
            <div className="p-7 flex-1 flex flex-col justify-between gap-5">
            <div className="space-y-2">
              <div className="flex items-center gap-2 text-xs font-semibold uppercase tracking-wider text-[#6685F0]">
                <Calculator className="h-4 w-4" /> Indicative Estimate Tool
              </div>
              <h3 className="font-display text-2xl font-bold text-[#1E2433]">
                Construction Cost Estimator
              </h3>
              <p className="text-xs text-[#636E85]">
                Estimate structural, finishing, and MEP budgets for Hyderabad residential builds.
              </p>
            </div>

            <div className="space-y-4">
              <div>
                <div className="flex justify-between text-xs font-semibold text-[#1E2433] mb-1.5">
                  <label htmlFor="est-sqft-range">Built-Up Area (sq ft)</label>
                  <span className="text-[#5D7CE6]">{estSqft.toLocaleString("en-IN")} sq ft</span>
                </div>
                <input
                  id="est-sqft-range"
                  type="range"
                  min={800}
                  max={6000}
                  step={100}
                  value={estSqft}
                  onChange={(e) => setEstSqft(Number(e.target.value))}
                  className="w-full accent-[#5D7CE6]"
                />
              </div>

              <div>
                <span className="block text-xs font-semibold text-[#1E2433] mb-1.5">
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
                          ? "bg-[#5D7CE6] border-[#5D7CE6] text-[#EEF2FA] shadow-xs"
                          : "bg-white/65 border-white/80 text-[#1E2433] hover:border-[#7896F6]"
                      }`}
                    >
                      {tier}
                    </button>
                  ))}
                </div>
              </div>

              <div className="rounded-2xl tn-glass-gold p-4 space-y-2">
                <div className="flex items-baseline justify-between">
                  <span className="text-xs text-[#636E85]">
                    Indicative Total (@ ₹{costBreakdown.ratePerSqft.toLocaleString("en-IN")}/sq ft)
                  </span>
                  <span className="font-display text-2xl font-bold text-[#1E2433]">
                    ₹{(costBreakdown.total / 100000).toFixed(2)} Lakhs
                  </span>
                </div>
                <div className="grid grid-cols-3 gap-2 pt-2 border-t border-[#7896F6]/30 text-[11px]">
                  <div>
                    <div className="text-[#636E85]">Structure</div>
                    <div className="font-semibold text-[#1E2433]">
                      ₹{(costBreakdown.structure / 100000).toFixed(1)}L
                    </div>
                  </div>
                  <div>
                    <div className="text-[#636E85]">Finishes</div>
                    <div className="font-semibold text-[#1E2433]">
                      ₹{(costBreakdown.finishes / 100000).toFixed(1)}L
                    </div>
                  </div>
                  <div>
                    <div className="text-[#636E85]">MEP &amp; Solar</div>
                    <div className="font-semibold text-[#1E2433]">
                      ₹{(costBreakdown.mep / 100000).toFixed(1)}L
                    </div>
                  </div>
                </div>
              </div>
              <p className="text-[11px] text-[#636E85]">
                Indicative planning estimate only — not an engineering quotation or certified structural BOQ.
              </p>
            </div>

            <Link
              href="/build-your-home"
              className="inline-flex items-center justify-center gap-2 rounded-xl bg-gradient-to-r from-[#5D7CE6] to-[#4B6BD8] px-4 py-2.5 text-sm font-semibold text-white hover:from-[#6786EA] hover:to-[#4B6BD8] shadow-xs"
            >
              Generate 3D Model &amp; Custom BOQ <ArrowRight className="h-4 w-4" />
            </Link>
            </div>
          </div>
        </section>

        {/* 6. TRUSTED BUILDERS & ARCHITECTS + 7. MATERIALS MARKETPLACE */}
        <section className="border-y border-[#7896F6]/25 bg-white/45 backdrop-blur-sm py-16">
          <div className="mx-auto max-w-7xl px-4 sm:px-6 lg:px-8 space-y-14">
            {/* Trusted Construction Network */}
            <div className="space-y-6">
              <div className="flex flex-wrap items-end justify-between gap-4">
                <div>
                  <span className="text-xs font-semibold uppercase tracking-widest text-[#6685F0]">
                    Trusted Construction Network
                  </span>
                  <h2 className="font-display text-3xl font-bold text-[#1E2433]">
                    Connect with builders, architects, suppliers and experts who help turn plans into reality.
                  </h2>
                </div>
                <Link
                  href="/business-network"
                  className="text-xs font-semibold text-[#5D7CE6] hover:underline"
                >
                  Explore Full Network →
                </Link>
              </div>
              <div className="grid gap-5 md:grid-cols-3">
                {liveProfessionals.map((pro) => (
                  <div
                    key={pro.name}
                    className="rounded-3xl tn-glass-soft overflow-hidden flex flex-col justify-between transition hover:-translate-y-0.5 hover:border-[#7896F6]"
                  >
                    <SmartImage src={pro.image} alt={pro.name} aspectClass="aspect-[16/9]" />
                    <div className="p-5 space-y-3">
                      <div className="flex items-center justify-between text-[11px]">
                        <span className="font-semibold text-[#5D7CE6]">{pro.category}</span>
                        <span className="rounded-full tn-glass-gold px-2.5 py-0.5 font-medium text-[#1E2433]">
                          {pro.badge}
                        </span>
                      </div>
                      <h3 className="font-display text-lg font-bold text-[#1E2433]">{pro.name}</h3>
                      <p className="text-xs text-[#636E85]">{pro.specialty}</p>
                      <div className="pt-2 border-t border-[#7896F6]/25 flex items-center justify-between text-xs text-[#636E85]">
                        <span>{pro.city}</span>
                        <Link href="/business-network" className="font-semibold text-[#6685F0]">
                          View Profile
                        </Link>
                      </div>
                    </div>
                  </div>
                ))}
              </div>
            </div>

            {/* Materials Marketplace */}
            <div className="grid lg:grid-cols-12 gap-8 items-center">
              <div className="lg:col-span-5 rounded-3xl overflow-hidden tn-glass p-2">
                <SmartImage
                  src={MEDIA_MANIFEST.materialsDepot.src}
                  alt={MEDIA_MANIFEST.materialsDepot.alt}
                  aspectClass="aspect-[16/10]"
                  className="rounded-2xl"
                />
              </div>
              <div className="lg:col-span-7 space-y-5">
                <div>
                  <span className="text-xs font-semibold uppercase tracking-widest text-[#6685F0]">
                    B2B &amp; Direct Bulk Supply
                  </span>
                  <h2 className="font-display text-3xl font-bold text-[#1E2433]">
                    Construction Materials Marketplace
                  </h2>
                  <p className="text-sm text-[#636E85] mt-1">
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
                        className="rounded-2xl tn-glass-soft p-3 hover:border-[#7896F6] transition flex items-center gap-3"
                      >
                        <div className="h-12 w-14 shrink-0 overflow-hidden rounded-xl border border-white/80">
                          <SmartImage src={mat.image} alt={mat.name} aspectClass="aspect-square" />
                        </div>
                        <div className="min-w-0">
                          <Icon className="h-3.5 w-3.5 text-[#6685F0] mb-0.5" />
                          <div className="text-xs font-bold text-[#1E2433] truncate">{mat.name}</div>
                          <div className="text-[11px] text-[#636E85]">
                            {mat.indicative} / {mat.unit}
                          </div>
                        </div>
                      </Link>
                    );
                  })}
                </div>
                <Link
                  href="/materials"
                  className="inline-flex items-center gap-2 rounded-xl bg-gradient-to-r from-[#5D7CE6] to-[#4B6BD8] px-4 py-2.5 text-xs font-semibold text-white hover:from-[#6786EA] hover:to-[#4B6BD8] shadow-xs"
                >
                  Open Materials Marketplace <ArrowRight className="h-3.5 w-3.5" />
                </Link>
              </div>
            </div>
          </div>
        </section>

        {/* 8. HOME LOAN ASSISTANCE + 9. RENOVATION & INTERIORS */}
        <section className="mx-auto max-w-7xl px-4 sm:px-6 lg:px-8 py-16 grid lg:grid-cols-2 gap-8">
          <div className="rounded-3xl tn-glass overflow-hidden flex flex-col justify-between">
            <SmartImage
              src={MEDIA_MANIFEST.homeLoanAdvisory.src}
              alt={MEDIA_MANIFEST.homeLoanAdvisory.alt}
              aspectClass="aspect-[16/9]"
              caption="Authorized Housing Finance Support (Facilitator)"
            />
            <div className="p-7 space-y-5 flex-1 flex flex-col justify-between">
            <div className="space-y-4">
            <div className="flex items-center justify-between">
              <span className="inline-flex items-center gap-1.5 rounded-full tn-glass-gold px-3 py-1 text-xs font-semibold text-[#5D7CE6]">
                <Landmark className="h-3.5 w-3.5 text-[#6685F0]" /> Home Loan Support
              </span>
              <span className="text-[11px] font-medium text-[#636E85]">
                Tejas Nirman is a facilitator, not a bank
              </span>
            </div>
            <h2 className="font-display text-2xl font-bold text-[#1E2433]">
              Explore financing options and connect with finance partners for your home journey.
            </h2>
            <p className="text-sm text-[#636E85] leading-relaxed">
              Use our reducing-balance EMI calculator, estimate home purchase or plot-plus-construction
              affordability, and submit a consent-based finance enquiry routed securely to authorized
              lending partners.
            </p>
            <div className="grid grid-cols-3 gap-2.5 text-xs">
              <div className="rounded-2xl tn-glass-soft p-3">
                <Banknote className="h-4 w-4 text-[#5D7CE6] mb-1" />
                <div className="font-semibold text-[#1E2433]">Construction Loans</div>
              </div>
              <div className="rounded-2xl tn-glass-soft p-3">
                <Home className="h-4 w-4 text-[#6685F0] mb-1" />
                <div className="font-semibold text-[#1E2433]">Plot + Build Finance</div>
              </div>
              <div className="rounded-2xl tn-glass-soft p-3">
                <ShieldCheck className="h-4 w-4 text-[#5D7CE6] mb-1" />
                <div className="font-semibold text-[#1E2433]">Consent Protected</div>
              </div>
            </div>
            </div>
            <Link
              href="/home-loans"
              className="inline-flex items-center justify-center gap-2 rounded-xl bg-gradient-to-r from-[#5D7CE6] to-[#4B6BD8] px-5 py-2.5 text-sm font-semibold text-white hover:from-[#6786EA] hover:to-[#4B6BD8] shadow-xs w-fit"
            >
              Open EMI Calculator &amp; Loan Support <ArrowRight className="h-4 w-4" />
            </Link>
            </div>
          </div>

          <div className="rounded-3xl tn-glass overflow-hidden flex flex-col justify-between">
            <SmartImage
              src={MEDIA_MANIFEST.renovationInteriors.src}
              alt={MEDIA_MANIFEST.renovationInteriors.alt}
              aspectClass="aspect-[16/9]"
              caption="Turnkey Remodeling & Fluted Wood Modular Kitchens"
            />
            <div className="p-7 space-y-3 flex-1 flex flex-col justify-between">
              <div className="space-y-3">
              <span className="text-xs font-semibold uppercase tracking-widest text-[#6685F0]">
                Turnkey Execution &amp; Upgrades
              </span>
              <h3 className="font-display text-2xl font-bold text-[#1E2433]">
                Renovation, Interiors &amp; Solar Rooftops
              </h3>
              <p className="text-sm text-[#636E85]">
                Modular kitchens, structural remodeling, waterproofing, landscaping, and rooftop solar
                installations by vetted specialists.
              </p>
              </div>
              <Link
                href="/construction-services"
                className="inline-flex items-center gap-1.5 text-sm font-semibold text-[#5D7CE6] hover:underline pt-2"
              >
                Browse Construction Services <ArrowRight className="h-4 w-4" />
              </Link>
            </div>
          </div>
        </section>

        {/* 10. VERIFIED BUSINESS NETWORK + 11. TESTIMONIALS */}
        <section className="border-y border-[#7896F6]/30 bg-gradient-to-br from-[#1E2433] via-[#1A233A] to-[#111829] text-[#EEF2FA] py-16">
          <div className="mx-auto max-w-7xl px-4 sm:px-6 lg:px-8 space-y-12">
            <div className="grid lg:grid-cols-12 gap-8 items-center">
              <div className="lg:col-span-7 space-y-4">
                <span className="text-xs font-semibold uppercase tracking-widest text-[#7896F6]">
                  Business Network
                </span>
                <h2 className="font-display text-3xl sm:text-4xl font-bold">
                  Grow your construction business with a connected network of buyers, builders, suppliers and professionals.
                </h2>
                <p className="text-sm sm:text-base text-[#E3EAF8]/85 max-w-2xl">
                  Dedicated B2B portals for builders, manually approved suppliers, architects, and
                  regulated finance partners—complete with RFQs, quotes, purchase orders, deliveries,
                  and consent-gated loan lead management.
                </p>
                <div className="flex flex-wrap gap-3 pt-2">
                  <Link
                    href="/business-network#register-business"
                    className="inline-flex items-center gap-2 rounded-full bg-gradient-to-r from-[#7896F6] to-[#5D7CE6] px-5 py-3 text-sm font-semibold text-white hover:brightness-105 shadow-[0_10px_24px_-6px_rgba(93,124,230,0.55)]"
                  >
                    <HardHat className="h-4 w-4" />
                    Register Your Business
                  </Link>
                  <Link
                    href="/login?portal=business"
                    className="inline-flex items-center gap-2 rounded-xl tn-glass-dark px-5 py-3 text-sm font-semibold text-white hover:bg-white/15"
                  >
                    Open Business / Supplier Portal
                  </Link>
                </div>
              </div>
              <div className="lg:col-span-5 rounded-3xl overflow-hidden border border-[#DCE5FF]/20">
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
                  city: "Kokapet, Hyderabad",
                  thumb: MEDIA_MANIFEST.southIndianVilla.src
                },
                {
                  quote:
                    "Manual verification and document review keep unverified brokers out of our bulk RFQ pipeline. Our supplier quotes are cleaner and faster.",
                  author: "Vikramaditya R. (Demo Builder)",
                  city: "Banjara Hills, Hyderabad",
                  thumb: MEDIA_MANIFEST.boutiqueCommercialBay.src
                },
                {
                  quote:
                    "Separating loan eligibility estimation from bank-side underwriting protects our customers while connecting serious homebuilders to finance desks.",
                  author: "Meera N. (Demo Finance Desk)",
                  city: "Hitec City, Hyderabad",
                  thumb: MEDIA_MANIFEST.homeLoanAdvisory.src
                }
              ].map((t) => (
                <div key={t.author} className="rounded-2xl tn-glass-dark p-5 space-y-3 flex flex-col justify-between">
                  <div className="space-y-3">
                    <Quote className="h-5 w-5 text-[#7896F6]" />
                    <p className="text-xs sm:text-sm text-[#E3EAF8]/90 leading-relaxed">{t.quote}</p>
                  </div>
                  <div className="flex items-center gap-3 pt-2 border-t border-white/10">
                    <div className="h-10 w-10 shrink-0 overflow-hidden rounded-xl border border-white/20">
                      <SmartImage src={t.thumb} alt={t.author} aspectClass="aspect-square" />
                    </div>
                    <div>
                      <div className="text-xs font-semibold text-white">{t.author}</div>
                      <div className="text-[11px] text-[#E3EAF8]/70 flex items-center gap-1">
                        <BadgeCheck className="h-3.5 w-3.5 text-[#7896F6]" /> {t.city}
                      </div>
                    </div>
                  </div>
                </div>
              ))}
            </div>
          </div>
        </section>

        {/* 12. PARTNER REGISTRATION & REQUIREMENTS ENQUIRY DESK */}
        <section className="mx-auto max-w-7xl px-4 sm:px-6 lg:px-8 py-14 space-y-6">
          <div className="rounded-3xl tn-glass p-6 flex flex-wrap items-center justify-between gap-4 border border-[#7896F6]/35">
            <div className="flex items-center gap-4">
              <div className="hidden sm:block h-14 w-20 shrink-0 overflow-hidden rounded-2xl border border-white/80">
                <SmartImage src={MEDIA_MANIFEST.rccSteelConstruction.src} alt="Partner Network" aspectClass="aspect-[16/10]" />
              </div>
              <div>
                <h3 className="font-display text-lg font-bold text-[#1E2433] flex items-center gap-2">
                  <Building2 className="h-5 w-5 text-[#5D7CE6] shrink-0" />
                  Ready to join the Tejas Nirman Partner Network?
                </h3>
                <p className="text-xs text-[#636E85] mt-0.5">
                  Submit company credentials, GSTIN/RERA/COA records, and service zones for manual review.
                </p>
              </div>
            </div>
            <Link
              href="/business-network#register-business"
              className="rounded-xl bg-gradient-to-r from-[#6685F0] to-[#4F6EE0] px-4 py-2.5 text-xs font-semibold text-white hover:from-[#5A78EA] hover:to-[#4260D0] shadow-xs"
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
