export interface MediaAsset {
  id: string;
  src: string;
  alt: string;
  category: "HERO" | "EXTERIOR" | "INTERIOR" | "CONSTRUCTION" | "MATERIALS" | "LANDSCAPING";
  aspectRatio: "16:9" | "16:10" | "4:3";
  attribution: string;
}

export const MEDIA_MANIFEST = {
  heroLuxuryResidence: {
    id: "hero-luxury-residence",
    src: "/images/hero/hero-luxury-residence.jpg",
    alt: "Contemporary luxury Indian villa residence with limestone facade, teak louvers, cantilevered slabs, and tropical garden at golden hour",
    category: "HERO",
    aspectRatio: "16:9",
    attribution: "Tejas Nirman Architectural Visual Archive (Local Asset)"
  },
  southIndianVilla: {
    id: "south-indian-contemporary-villa",
    src: "/images/homes/south-indian-contemporary-villa.jpg",
    alt: "South Indian and Telangana contemporary duplex villa exterior with sandstone compound wall and shaded verandah",
    category: "EXTERIOR",
    aspectRatio: "16:9",
    attribution: "Tejas Nirman Architectural Visual Archive (Local Asset)"
  },
  minimalistDuplex: {
    id: "minimalist-glass-duplex",
    src: "/images/homes/minimalist-glass-duplex.jpg",
    alt: "Modern minimalist concrete and glass duplex house with landscaped lawn and wooden deck terrace",
    category: "EXTERIOR",
    aspectRatio: "16:9",
    attribution: "Tejas Nirman Architectural Visual Archive (Local Asset)"
  },
  traditionalCourtyard: {
    id: "traditional-indian-courtyard",
    src: "/images/homes/traditional-indian-courtyard.jpg",
    alt: "Traditional Indian courtyard home with Mangalore clay roof tiles, carved timber columns, and sunlit central atrium",
    category: "EXTERIOR",
    aspectRatio: "16:9",
    attribution: "Tejas Nirman Architectural Visual Archive (Local Asset)"
  },
  ecoTropicalBungalow: {
    id: "eco-tropical-bungalow",
    src: "/images/homes/eco-tropical-bungalow.jpg",
    alt: "Eco-friendly tropical bungalow and farmhouse nestled among palms with natural stone facade and shaded verandah",
    category: "EXTERIOR",
    aspectRatio: "16:9",
    attribution: "Tejas Nirman Architectural Visual Archive (Local Asset)"
  },
  gatedCommunityVillas: {
    id: "gated-community-villas",
    src: "/images/properties/gated-community-villas.jpg",
    alt: "Premium gated community villa boulevard with stucco arches, warm timber balconies, and tree-lined paved avenue",
    category: "EXTERIOR",
    aspectRatio: "16:9",
    attribution: "Tejas Nirman Architectural Visual Archive (Local Asset)"
  },
  luxuryLivingKitchen: {
    id: "luxury-living-kitchen",
    src: "/images/interiors/luxury-living-kitchen.jpg",
    alt: "Sunlit double-height contemporary living room with warm ivory upholstery, deep forest green accents, and fluted-teak modular kitchen",
    category: "INTERIOR",
    aspectRatio: "16:9",
    attribution: "Tejas Nirman Interior Studio Archive (Local Asset)"
  },
  rccSteelConstruction: {
    id: "rcc-steel-site",
    src: "/images/construction/rcc-steel-site.jpg",
    alt: "Active reinforced concrete slab shuttering and TMT steel reinforcement construction site with site engineers reviewing plans",
    category: "CONSTRUCTION",
    aspectRatio: "16:9",
    attribution: "Tejas Nirman Engineering Field Archive (Local Asset)"
  },
  materialsDepot: {
    id: "materials-depot-showcase",
    src: "/images/materials/materials-depot-showcase.jpg",
    alt: "Construction materials depot displaying cement bags on pallets, TMT steel bars, AAC blocks, clay bricks, and floor tile samples",
    category: "MATERIALS",
    aspectRatio: "16:9",
    attribution: "Tejas Nirman Supply Catalog Archive (Local Asset)"
  },
  courtyardPoolSolar: {
    id: "courtyard-pool-solar",
    src: "/images/landscaping/courtyard-pool-solar.jpg",
    alt: "Evening courtyard swimming pool and landscaped terrace garden with rooftop solar pergola panels and stone paving",
    category: "LANDSCAPING",
    aspectRatio: "16:9",
    attribution: "Tejas Nirman Landscape Archive (Local Asset)"
  },
  industrialLoftHouse: {
    id: "industrial-loft-house",
    src: "/images/homes/industrial-loft-house.jpg",
    alt: "Modern industrial loft concrete and blackened mild-steel residential house with floor-to-ceiling windows",
    category: "EXTERIOR",
    aspectRatio: "16:9",
    attribution: "Tejas Nirman Architectural Visual Archive (Local Asset)"
  },
  foundationBrickworkSite: {
    id: "foundation-brickwork-site",
    src: "/images/construction/foundation-brickwork-site.jpg",
    alt: "Excavation and poured RCC footing foundation stage with red brickwork perimeter wall and engineering crew",
    category: "CONSTRUCTION",
    aspectRatio: "16:9",
    attribution: "Tejas Nirman Engineering Field Archive (Local Asset)"
  },
  staircaseHomeOffice: {
    id: "staircase-home-office",
    src: "/images/interiors/staircase-home-office.jpg",
    alt: "Floating timber staircase with vertical oak slats beside warm library shelving and garden-facing home office",
    category: "INTERIOR",
    aspectRatio: "16:9",
    attribution: "Tejas Nirman Interior Studio Archive (Local Asset)"
  }
} as const satisfies Record<string, MediaAsset>;

export function resolveMediaSrc(keyOrPath: string | null | undefined): string {
  if (!keyOrPath) return "/images/fallback-architecture.svg";
  if (keyOrPath.startsWith("/images/")) return keyOrPath;
  const manifest = MEDIA_MANIFEST as Record<string, MediaAsset>;
  return manifest[keyOrPath]?.src ?? "/images/fallback-architecture.svg";
}
