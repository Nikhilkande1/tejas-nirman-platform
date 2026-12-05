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
    <header className="sticky top-0 z-50 border-b border-[#EDE7DA] bg-[#F8F7F2]/95 backdrop-blur-md">
      <div className="mx-auto flex h-18 max-w-7xl items-center justify-between gap-4 px-4 sm:px-6 lg:px-8">
        <Link
          href="/"
          className="rounded-xl py-1 focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-[#174C3C]"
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
          className="hidden xl:flex items-center gap-5 text-[13px] font-medium text-[#242B29]/80"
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
                className={`whitespace-nowrap transition-colors py-1 border-b-2 ${
                  active
                    ? "border-[#C49A50] text-[#174C3C] font-semibold"
                    : "border-transparent hover:text-[#174C3C]"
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
              className="inline-flex items-center gap-2 rounded-xl bg-[#174C3C] px-4 py-2 text-xs font-semibold text-white shadow-xs transition hover:bg-[#10372D]"
            >
              <Building2 className="h-3.5 w-3.5 text-[#C49A50]" />
              Open Workspace
            </Link>
          ) : (
            <>
              <Link
                href="/login"
                className="rounded-xl px-3.5 py-2 text-xs font-semibold text-[#174C3C] hover:bg-[#EDE7DA]/70 transition"
              >
                Login / Register
              </Link>
              <Link
                href="/business-network#register-business"
                className="inline-flex items-center gap-1.5 rounded-xl bg-[#174C3C] px-4 py-2 text-xs font-semibold text-white shadow-xs transition hover:bg-[#10372D]"
              >
                List Your Business
                <ChevronDown className="h-3.5 w-3.5 text-[#C49A50] -rotate-90" />
              </Link>
            </>
          )}
        </div>

        <button
          type="button"
          aria-label={mobileOpen ? "Close navigation menu" : "Open navigation menu"}
          onClick={() => setMobileOpen((v) => !v)}
          className="xl:hidden rounded-xl border border-[#EDE7DA] bg-white p-2 text-[#174C3C]"
        >
          {mobileOpen ? <X className="h-5 w-5" /> : <Menu className="h-5 w-5" />}
        </button>
      </div>

      {mobileOpen && (
        <div className="xl:hidden border-t border-[#EDE7DA] bg-[#F8F7F2] px-4 py-4 space-y-3">
          <div className="grid grid-cols-2 gap-2">
            {PUBLIC_NAV_ITEMS.map((item) => (
              <Link
                key={item.href}
                href={item.href}
                onClick={() => setMobileOpen(false)}
                className="rounded-xl bg-white px-3 py-2.5 text-xs font-semibold text-[#242B29] border border-[#EDE7DA] hover:border-[#C49A50]"
              >
                {item.label}
              </Link>
            ))}
          </div>
          <div className="flex flex-wrap gap-2 pt-2 border-t border-[#EDE7DA]">
            {isAuthenticated && user ? (
              <Link
                href="/app"
                onClick={() => setMobileOpen(false)}
                className="w-full text-center rounded-xl bg-[#174C3C] px-4 py-2.5 text-xs font-semibold text-white"
              >
                Open Enterprise Workspace
              </Link>
            ) : (
              <>
                <Link
                  href="/login"
                  onClick={() => setMobileOpen(false)}
                  className="flex-1 text-center rounded-xl border border-[#174C3C] bg-white px-3 py-2.5 text-xs font-semibold text-[#174C3C]"
                >
                  Login / Register
                </Link>
                <Link
                  href="/business-network#register-business"
                  onClick={() => setMobileOpen(false)}
                  className="flex-1 text-center rounded-xl bg-[#174C3C] px-3 py-2.5 text-xs font-semibold text-white"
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
    <footer className="bg-[#10372D] text-[#F8F7F2] border-t border-[#C49A50]/25">
      <div className="mx-auto max-w-7xl px-4 sm:px-6 lg:px-8 py-14 grid gap-10 md:grid-cols-2 lg:grid-cols-5">
        <div className="lg:col-span-2 space-y-4">
          <TejasNirmanLogo variant="footer" theme="dark" />
          <div className="text-xs text-[#EDE7DA]/75 space-y-1">
            <p>Tejas Nirman Infrastructure Technologies Pvt Ltd</p>
            <p>Plot 19, Road No 12, Banjara Hills, Hyderabad, Telangana 500034</p>
            <p>+91 40 4890 2200 · procurement@tejasnirman.in</p>
          </div>
        </div>

        <div className="space-y-3">
          <h3 className="font-display text-xs font-semibold uppercase tracking-wider text-[#C49A50]">
            For Homeowners
          </h3>
          <ul className="space-y-2 text-sm text-[#EDE7DA]/85">
            <li><Link href="/explore-homes" className="hover:text-white">Explore Home Styles</Link></li>
            <li><Link href="/build-your-home" className="hover:text-white">3D Home Builder</Link></li>
            <li><Link href="/properties" className="hover:text-white">Buy &amp; Rent Properties</Link></li>
            <li><Link href="/home-loans" className="hover:text-white">Home Loans &amp; EMI</Link></li>
          </ul>
        </div>

        <div className="space-y-3">
          <h3 className="font-display text-xs font-semibold uppercase tracking-wider text-[#C49A50]">
            Materials &amp; Experts
          </h3>
          <ul className="space-y-2 text-sm text-[#EDE7DA]/85">
            <li><Link href="/construction-services" className="hover:text-white">Construction Services</Link></li>
            <li><Link href="/materials" className="hover:text-white">Materials Marketplace</Link></li>
            <li><Link href="/business-network" className="hover:text-white">Verified Professionals</Link></li>
            <li><Link href="/contact" className="hover:text-white">Requirements Desk</Link></li>
          </ul>
        </div>

        <div className="space-y-3">
          <h3 className="font-display text-xs font-semibold uppercase tracking-wider text-[#C49A50]">
            Business &amp; Portals
          </h3>
          <ul className="space-y-2 text-sm text-[#EDE7DA]/85">
            <li><Link href="/login?portal=customer" className="hover:text-white">Customer Login</Link></li>
            <li><Link href="/login?portal=business" className="hover:text-white">Builder &amp; Business Portal</Link></li>
            <li><Link href="/login?portal=supplier" className="hover:text-white">Supplier Portal</Link></li>
            <li><Link href="/login?portal=finance" className="hover:text-white">Finance Partner Portal</Link></li>
            <li><Link href="/business-network#register-business" className="hover:text-[#C49A50]">Register Your Business</Link></li>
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
