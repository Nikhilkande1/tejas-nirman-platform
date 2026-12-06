"use client";

import React, { useState } from "react";
import Link from "next/link";
import { usePathname } from "next/navigation";
import { Building2, ChevronDown, Menu, Sparkles, X } from "lucide-react";
import { TejasNirmanLogo } from "@/components/brand/TejasNirmanLogo";
import { useAuth } from "@/lib/auth-provider";

const PRIMARY_NAV_ITEMS = [
  { href: "/", label: "Home" },
  { href: "/build-your-home", label: "Build Your Home" },
  { href: "/explore-homes", label: "Home Design" },
  { href: "/customise-home", label: "3D Home Customiser" },
  { href: "/services", label: "Construction Services" },
  { href: "/materials", label: "Materials Marketplace" },
  { href: "/business-network", label: "Suppliers & Manufacturers" },
  { href: "/app/boq-calculator", label: "Cost Estimator / BOQ" },
  { href: "/home-loans", label: "Banking & Home Loans" }
];

const SERVICES_MEGA_ITEMS = [
  { href: "/services", label: "All 24 Service Categories", desc: "Complete Vastu-aligned construction & home directory" },
  { href: "/services/category/complete-home-construction", label: "Complete Home Construction", desc: "Turnkey villas, G+1/G+2, RCC, brickwork & renovation" },
  { href: "/services/category/elevators-and-vertical-transport", label: "Luxury Home Features", desc: "Glass elevators, home theatres, private gyms & spas" },
  { href: "/services/category/kitchen-and-food-facilities", label: "Interiors & Furniture", desc: "Modular kitchens, master bedrooms, bespoke furniture" },
  { href: "/services/category/smart-home-and-automation", label: "Smart Home", desc: "Lighting, biometric locks, voice control & smart glass" },
  { href: "/services/category/swimming-pools-and-water-features", label: "Swimming Pools & Outdoor", desc: "Infinity pools, koi ponds, pergolas & landscaping" },
  { href: "/services/category/solar-power-and-energy", label: "Solar & Energy", desc: "Rooftop solar plants, battery storage & EV chargers" },
  { href: "/services/category/flooring-walls-and-finishes", label: "Home Improvement", desc: "Marble, tiles, UPVC windows, painting & upgrades" },
  { href: "/services/category/home-maintenance-and-repair", label: "Home Maintenance", desc: "AMCs, pool/lift/HVAC/solar servicing & pest control" }
];

const ALL_16_MOBILE_LINKS = [
  { href: "/", label: "Home" },
  { href: "/build-your-home", label: "Build Your Home" },
  { href: "/explore-homes", label: "Home Design" },
  { href: "/customise-home", label: "3D Home Customiser" },
  { href: "/services", label: "Construction Services" },
  { href: "/services/category/elevators-and-vertical-transport", label: "Luxury Home Features" },
  { href: "/services/category/kitchen-and-food-facilities", label: "Interiors & Furniture" },
  { href: "/services/category/smart-home-and-automation", label: "Smart Home" },
  { href: "/services/category/swimming-pools-and-water-features", label: "Swimming Pools & Outdoor" },
  { href: "/services/category/solar-power-and-energy", label: "Solar & Energy" },
  { href: "/services/category/flooring-walls-and-finishes", label: "Home Improvement" },
  { href: "/services/category/home-maintenance-and-repair", label: "Home Maintenance" },
  { href: "/materials", label: "Materials Marketplace" },
  { href: "/business-network", label: "Suppliers & Manufacturers" },
  { href: "/app/boq-calculator", label: "Cost Estimator / BOQ" },
  { href: "/home-loans", label: "Banking & Home Loans" }
];

export function MarketplaceHeader() {
  const pathname = usePathname();
  const { isAuthenticated, user } = useAuth();
  const [mobileOpen, setMobileOpen] = useState(false);
  const [servicesMenuOpen, setServicesMenuOpen] = useState(false);

  return (
    <header className="sticky top-0 z-50 border-b border-white/80 bg-white/65 backdrop-blur-2xl shadow-[0_10px_34px_-14px_rgba(72,92,150,0.20)]">
      <div className="mx-auto flex h-18 max-w-7xl items-center justify-between gap-3 px-4 sm:px-6 lg:px-8">
        <Link
          href="/"
          className="rounded-xl py-1 shrink-0 focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-[#6685F0]"
        >
          <span className="hidden sm:inline-flex">
            <TejasNirmanLogo variant="horizontal" theme="light" />
          </span>
          <span className="inline-flex sm:hidden">
            <TejasNirmanLogo variant="compact" theme="light" />
          </span>
        </Link>

        <nav
          aria-label="Marketplace navigation"
          className="hidden xl:flex items-center gap-0.5 rounded-full border border-white/90 bg-white/60 px-2 py-1 text-[12px] font-medium text-[#1E2433]/85 backdrop-blur-xl shadow-[inset_0_1px_0_rgba(255,255,255,0.95)]"
        >
          {PRIMARY_NAV_ITEMS.slice(0, 4).map((item) => {
            const active = item.href === "/" ? pathname === "/" : pathname.startsWith(item.href);
            return (
              <Link
                key={item.href}
                href={item.href}
                className={`whitespace-nowrap rounded-full px-2.5 py-1.5 transition-all ${
                  active
                    ? "bg-gradient-to-r from-[#7896F6] to-[#5D7CE6] text-white font-semibold shadow-[0_6px_16px_-6px_rgba(93,124,230,0.55)]"
                    : "hover:bg-white/85 hover:text-[#4967D6]"
                }`}
              >
                {item.label}
              </Link>
            );
          })}

          <div
            className="relative"
            onMouseEnter={() => setServicesMenuOpen(true)}
            onMouseLeave={() => setServicesMenuOpen(false)}
          >
            <button
              type="button"
              onClick={() => setServicesMenuOpen((v) => !v)}
              aria-expanded={servicesMenuOpen}
              className={`whitespace-nowrap inline-flex items-center gap-1 rounded-full px-2.5 py-1.5 transition-all ${
                pathname.startsWith("/services") || pathname.startsWith("/construction-services")
                  ? "bg-gradient-to-r from-[#7896F6] to-[#5D7CE6] text-white font-semibold"
                  : "hover:bg-white/85 hover:text-[#4967D6]"
              }`}
            >
              <Sparkles className="h-3.5 w-3.5" />
              Services &amp; Luxury
              <ChevronDown className="h-3.5 w-3.5" />
            </button>

            {servicesMenuOpen && (
              <div className="absolute left-0 top-full pt-2 w-[560px]">
                <div className="rounded-2xl border border-white/90 bg-white/95 backdrop-blur-2xl p-4 shadow-[0_24px_48px_-14px_rgba(30,36,51,0.22)] grid grid-cols-2 gap-2">
                  {SERVICES_MEGA_ITEMS.map((sub) => (
                    <Link
                      key={sub.href}
                      href={sub.href}
                      onClick={() => setServicesMenuOpen(false)}
                      className="rounded-xl p-2.5 hover:bg-[#EDF2FD] transition-colors block"
                    >
                      <div className="text-xs font-semibold text-[#1E2433]">{sub.label}</div>
                      <div className="text-[11px] text-[#636E85] mt-0.5 line-clamp-1">{sub.desc}</div>
                    </Link>
                  ))}
                </div>
              </div>
            )}
          </div>

          {PRIMARY_NAV_ITEMS.slice(5).map((item) => {
            const active = pathname.startsWith(item.href);
            return (
              <Link
                key={item.href}
                href={item.href}
                className={`whitespace-nowrap rounded-full px-2.5 py-1.5 transition-all ${
                  active
                    ? "bg-gradient-to-r from-[#7896F6] to-[#5D7CE6] text-white font-semibold shadow-[0_6px_16px_-6px_rgba(93,124,230,0.55)]"
                    : "hover:bg-white/85 hover:text-[#4967D6]"
                }`}
              >
                {item.label}
              </Link>
            );
          })}
        </nav>

        <div className="hidden md:flex items-center gap-2 shrink-0">
          {isAuthenticated && user ? (
            <Link
              href="/app"
              className="inline-flex items-center gap-2 rounded-full bg-gradient-to-r from-[#7896F6] to-[#5D7CE6] px-4 py-2 text-xs font-semibold text-white shadow-[0_8px_20px_-6px_rgba(93,124,230,0.55)] transition hover:from-[#6786EA] hover:to-[#4B6BD8]"
            >
              <Building2 className="h-3.5 w-3.5 text-white/90" />
              Workspace
            </Link>
          ) : (
            <>
              <Link
                href="/login"
                className="rounded-full border border-white/90 bg-white/65 backdrop-blur-md px-3.5 py-2 text-xs font-semibold text-[#1E2433] hover:bg-white/95 transition"
              >
                Login
              </Link>
              <Link
                href="/business-network#register-business"
                className="inline-flex items-center gap-1 rounded-full bg-gradient-to-r from-[#7896F6] to-[#5D7CE6] px-3.5 py-2 text-xs font-semibold text-white shadow-[0_8px_20px_-6px_rgba(93,124,230,0.55)] transition hover:from-[#6786EA] hover:to-[#4B6BD8]"
              >
                List Business
              </Link>
            </>
          )}
        </div>

        <button
          type="button"
          aria-label={mobileOpen ? "Close navigation menu" : "Open navigation menu"}
          onClick={() => setMobileOpen((v) => !v)}
          className="xl:hidden rounded-xl border border-white/90 bg-white/75 backdrop-blur-md p-2 text-[#1E2433]"
        >
          {mobileOpen ? <X className="h-5 w-5" /> : <Menu className="h-5 w-5" />}
        </button>
      </div>

      {mobileOpen && (
        <div className="xl:hidden border-t border-white/80 bg-white/92 backdrop-blur-2xl px-4 py-4 space-y-3 max-h-[80vh] overflow-y-auto">
          <div className="grid grid-cols-2 sm:grid-cols-3 gap-2">
            {ALL_16_MOBILE_LINKS.map((item) => (
              <Link
                key={item.href + item.label}
                href={item.href}
                onClick={() => setMobileOpen(false)}
                className="rounded-xl bg-white/85 px-3 py-2.5 text-xs font-semibold text-[#1E2433] border border-[#E3EAF8] hover:border-[#7896F6]"
              >
                {item.label}
              </Link>
            ))}
          </div>
          <div className="flex flex-wrap gap-2 pt-2 border-t border-white/80">
            {isAuthenticated && user ? (
              <Link
                href="/app"
                onClick={() => setMobileOpen(false)}
                className="w-full text-center rounded-full bg-gradient-to-r from-[#7896F6] to-[#5D7CE6] px-4 py-2.5 text-xs font-semibold text-white"
              >
                Open Workspace
              </Link>
            ) : (
              <>
                <Link
                  href="/login"
                  onClick={() => setMobileOpen(false)}
                  className="flex-1 text-center rounded-full border border-white/90 bg-white/85 px-3 py-2.5 text-xs font-semibold text-[#1E2433]"
                >
                  Login / Register
                </Link>
                <Link
                  href="/business-network#register-business"
                  onClick={() => setMobileOpen(false)}
                  className="flex-1 text-center rounded-full bg-gradient-to-r from-[#7896F6] to-[#5D7CE6] px-3 py-2.5 text-xs font-semibold text-white"
                >
                  List Your Business
                </Link>
              </>
            )}
          </div>
        </div>
      )}
    </header>
  );
}

export function MarketplaceFooter() {
  return (
    <footer className="bg-gradient-to-b from-[#1A233A] to-[#111829] text-[#F4F7FE] border-t border-white/15">
      <div className="mx-auto max-w-7xl px-4 sm:px-6 lg:px-8 py-14 grid gap-10 md:grid-cols-2 lg:grid-cols-5">
        <div className="lg:col-span-2 space-y-4">
          <TejasNirmanLogo variant="footer" theme="dark" />
          <div className="text-xs text-[#C5D1EE]/78 space-y-1">
            <p>Tejas Nirman Infrastructure Technologies Pvt Ltd</p>
            <p>Plot 19, Road No 12, Banjara Hills, Hyderabad, Telangana 500034</p>
            <p>+91 40 4890 2200 · procurement@tejasnirman.in</p>
          </div>
        </div>

        <div className="space-y-3">
          <h3 className="font-display text-xs font-semibold uppercase tracking-wider text-[#9AB2FF]">
            Build &amp; Customise
          </h3>
          <ul className="space-y-2 text-sm text-[#C5D1EE]/85">
            <li><Link href="/explore-homes" className="hover:text-white transition">Home Design &amp; Vastu</Link></li>
            <li><Link href="/build-your-home" className="hover:text-white transition">Build Your Home</Link></li>
            <li><Link href="/customise-home" className="hover:text-white transition">3D Home Customiser</Link></li>
            <li><Link href="/app/boq-calculator" className="hover:text-white transition">Cost Estimator / BOQ</Link></li>
            <li><Link href="/properties" className="hover:text-white transition">Buy &amp; Rent Properties</Link></li>
            <li><Link href="/home-loans" className="hover:text-white transition">Banking &amp; Home Loans</Link></li>
          </ul>
        </div>

        <div className="space-y-3">
          <h3 className="font-display text-xs font-semibold uppercase tracking-wider text-[#9AB2FF]">
            Services &amp; Luxury
          </h3>
          <ul className="space-y-2 text-sm text-[#C5D1EE]/85">
            <li><Link href="/services" className="hover:text-white transition">All 24 Service Categories</Link></li>
            <li><Link href="/services/category/elevators-and-vertical-transport" className="hover:text-white transition">Luxury Home Features</Link></li>
            <li><Link href="/services/category/kitchen-and-food-facilities" className="hover:text-white transition">Interiors &amp; Furniture</Link></li>
            <li><Link href="/services/category/smart-home-and-automation" className="hover:text-white transition">Smart Home Automation</Link></li>
            <li><Link href="/services/category/swimming-pools-and-water-features" className="hover:text-white transition">Swimming Pools &amp; Outdoor</Link></li>
            <li><Link href="/services/category/solar-power-and-energy" className="hover:text-white transition">Solar, Energy &amp; Maintenance</Link></li>
          </ul>
        </div>

        <div className="space-y-3">
          <h3 className="font-display text-xs font-semibold uppercase tracking-wider text-[#9AB2FF]">
            Marketplace &amp; Portals
          </h3>
          <ul className="space-y-2 text-sm text-[#C5D1EE]/85">
            <li><Link href="/materials" className="hover:text-white transition">Materials Marketplace</Link></li>
            <li><Link href="/business-network" className="hover:text-white transition">Suppliers &amp; Manufacturers</Link></li>
            <li><Link href="/login?portal=customer" className="hover:text-white transition">Customer Login</Link></li>
            <li><Link href="/login?portal=supplier" className="hover:text-white transition">Supplier Portal</Link></li>
            <li><Link href="/login?portal=finance" className="hover:text-white transition">Finance Partner Portal</Link></li>
            <li><Link href="/admin/services" className="text-[#9AB2FF] hover:text-white transition">Admin Services Catalogue</Link></li>
          </ul>
        </div>
      </div>

      <div className="border-t border-white/10 bg-[#0E1525]">
        <div className="mx-auto max-w-7xl px-4 sm:px-6 lg:px-8 py-5 flex flex-col sm:flex-row items-center justify-between gap-3 text-xs text-[#C5D1EE]/75">
          <p>
            © {new Date().getFullYear()} Tejas Nirman. All sample service prices, suppliers &amp; Vastu illustrations are clearly labeled SAMPLE and confirmed only via supplier quotes.
          </p>
          <p>Hyderabad Pilot · Pan-India Architecture Ready</p>
        </div>
      </div>
    </footer>
  );
}
