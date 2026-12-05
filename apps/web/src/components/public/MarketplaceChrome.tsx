"use client";

import React, { useState } from "react";
import Link from "next/link";
import { usePathname } from "next/navigation";
import { Building2, ChevronDown, Menu, X } from "lucide-react";
import { TejasNirmanLogo } from "@/components/brand/TejasNirmanLogo";
import { useAuth } from "@/lib/auth-provider";

const PUBLIC_NAV_ITEMS = [
  { href: "/", label: "Home" },
  { href: "/explore-homes", label: "Explore Homes" },
  { href: "/build-your-home", label: "Build Your Home" },
  { href: "/properties", label: "Properties" },
  { href: "/construction-services", label: "Construction Services" },
  { href: "/materials", label: "Materials" },
  { href: "/home-loans", label: "Home Loans" },
  { href: "/business-network", label: "Business Network" }
];

export function MarketplaceHeader() {
  const pathname = usePathname();
  const { isAuthenticated, user } = useAuth();
  const [mobileOpen, setMobileOpen] = useState(false);

  return (
    <header className="sticky top-0 z-50 border-b border-white/80 bg-white/60 backdrop-blur-2xl shadow-[0_10px_34px_-14px_rgba(72,92,150,0.20)]">
      <div className="mx-auto flex h-18 max-w-7xl items-center justify-between gap-4 px-4 sm:px-6 lg:px-8">
        <Link
          href="/"
          className="rounded-xl py-1 focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-[#6685F0]"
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
          className="hidden xl:flex items-center gap-1 rounded-full border border-white/90 bg-white/55 px-2.5 py-1 text-[13px] font-medium text-[#1E2433]/85 backdrop-blur-xl shadow-[inset_0_1px_0_rgba(255,255,255,0.95)]"
        >
          {PUBLIC_NAV_ITEMS.map((item) => {
            const active =
              item.href === "/"
                ? pathname === "/"
                : pathname.startsWith(item.href);
            return (
              <Link
                key={item.href}
                href={item.href}
                className={`whitespace-nowrap rounded-full px-3 py-1.5 transition-all ${
                  active
                    ? "bg-gradient-to-r from-[#7896F6] to-[#5D7CE6] text-white font-semibold shadow-[0_6px_16px_-6px_rgba(93,124,230,0.55)]"
                    : "hover:bg-white/80 hover:text-[#4967D6]"
                }`}
              >
                {item.label}
              </Link>
            );
          })}
        </nav>

        <div className="hidden md:flex items-center gap-2.5">
          {isAuthenticated && user ? (
            <Link
              href="/app"
              className="inline-flex items-center gap-2 rounded-full bg-gradient-to-r from-[#7896F6] to-[#5D7CE6] px-4 py-2 text-xs font-semibold text-white shadow-[0_8px_20px_-6px_rgba(93,124,230,0.55)] transition hover:from-[#6786EA] hover:to-[#4B6BD8]"
            >
              <Building2 className="h-3.5 w-3.5 text-white/90" />
              Open Workspace
            </Link>
          ) : (
            <>
              <Link
                href="/login"
                className="rounded-full border border-white/90 bg-white/65 backdrop-blur-md px-3.5 py-2 text-xs font-semibold text-[#1E2433] hover:bg-white/95 transition"
              >
                Login / Register
              </Link>
              <Link
                href="/business-network#register-business"
                className="inline-flex items-center gap-1.5 rounded-full bg-gradient-to-r from-[#7896F6] to-[#5D7CE6] px-4 py-2 text-xs font-semibold text-white shadow-[0_8px_20px_-6px_rgba(93,124,230,0.55)] transition hover:from-[#6786EA] hover:to-[#4B6BD8]"
              >
                List Your Business
                <ChevronDown className="h-3.5 w-3.5 text-white/90 -rotate-90" />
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
        <div className="xl:hidden border-t border-white/80 bg-white/80 backdrop-blur-2xl px-4 py-4 space-y-3">
          <div className="grid grid-cols-2 gap-2">
            {PUBLIC_NAV_ITEMS.map((item) => (
              <Link
                key={item.href}
                href={item.href}
                onClick={() => setMobileOpen(false)}
                className="rounded-xl bg-white/75 px-3 py-2.5 text-xs font-semibold text-[#1E2433] border border-white/90 hover:border-[#7896F6]"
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
                Open Enterprise Workspace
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
            For Homeowners
          </h3>
          <ul className="space-y-2 text-sm text-[#C5D1EE]/85">
            <li><Link href="/explore-homes" className="hover:text-white transition">Explore Home Styles</Link></li>
            <li><Link href="/build-your-home" className="hover:text-white transition">3D Home Builder</Link></li>
            <li><Link href="/properties" className="hover:text-white transition">Buy &amp; Rent Properties</Link></li>
            <li><Link href="/home-loans" className="hover:text-white transition">Home Loans &amp; EMI</Link></li>
          </ul>
        </div>

        <div className="space-y-3">
          <h3 className="font-display text-xs font-semibold uppercase tracking-wider text-[#9AB2FF]">
            Materials &amp; Experts
          </h3>
          <ul className="space-y-2 text-sm text-[#C5D1EE]/85">
            <li><Link href="/construction-services" className="hover:text-white transition">Construction Services</Link></li>
            <li><Link href="/materials" className="hover:text-white transition">Materials Marketplace</Link></li>
            <li><Link href="/business-network" className="hover:text-white transition">Verified Professionals</Link></li>
            <li><Link href="/contact" className="hover:text-white transition">Requirements Desk</Link></li>
          </ul>
        </div>

        <div className="space-y-3">
          <h3 className="font-display text-xs font-semibold uppercase tracking-wider text-[#9AB2FF]">
            Business &amp; Portals
          </h3>
          <ul className="space-y-2 text-sm text-[#C5D1EE]/85">
            <li><Link href="/login?portal=customer" className="hover:text-white transition">Customer Login</Link></li>
            <li><Link href="/login?portal=business" className="hover:text-white transition">Builder &amp; Business Portal</Link></li>
            <li><Link href="/login?portal=supplier" className="hover:text-white transition">Supplier Portal</Link></li>
            <li><Link href="/login?portal=finance" className="hover:text-white transition">Finance Partner Portal</Link></li>
            <li><Link href="/business-network#register-business" className="text-[#9AB2FF] hover:text-white transition">Register Your Business</Link></li>
          </ul>
        </div>
      </div>

      <div className="border-t border-white/10 bg-[#0B2820]">
        <div className="mx-auto max-w-7xl px-4 sm:px-6 lg:px-8 py-5 flex flex-col sm:flex-row items-center justify-between gap-3 text-xs text-[#EDE7DA]/70">
          <p>
            © {new Date().getFullYear()} Tejas Nirman. All demo listings and sample finance estimates are clearly labeled DEMO and are not underwriting offers.
          </p>
          <p>Hyderabad Pilot · Pan-India Architecture Ready</p>
        </div>
      </div>
    </footer>
  );
}
