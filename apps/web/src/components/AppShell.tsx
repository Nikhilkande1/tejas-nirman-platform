"use client";

import React, { useEffect } from "react";
import Link from "next/link";
import { usePathname, useRouter } from "next/navigation";
import {
  Activity,
  Box,
  Building2,
  ClipboardCheck,
  FileSpreadsheet,
  FolderKanban,
  GanttChartSquare,
  Inbox,
  Landmark,
  LayoutDashboard,
  LogOut,
  Package,
  PlusCircle,
  Receipt,
  Scale,
  Settings,
  ShieldAlert,
  ShieldCheck,
  ShoppingBag,
  Truck,
  UserCircle2,
  Users,
  UsersRound
} from "lucide-react";
import { Badge, Button, Card, Select, Skeleton } from "@tejas-nirman/ui";
import { TejasNirmanLogo, TejasNirmanMark } from "@/components/brand/TejasNirmanLogo";
import { useAuth } from "@/lib/auth-provider";

export function PublicHeader() {
  const { isAuthenticated, user } = useAuth();

  return (
    <header className="sticky top-0 z-40 border-b border-white/75 bg-[#FAF7F0]/75 backdrop-blur-xl shadow-[0_8px_28px_-14px_rgba(37,55,25,0.16)]">
      <div className="mx-auto flex h-16 max-w-7xl items-center justify-between px-4 sm:px-6 lg:px-8">
        <Link href="/" className="rounded-xl px-1 py-1 focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-[#3F5928]">
          <span className="hidden sm:inline-flex">
            <TejasNirmanLogo variant="horizontal" theme="light" />
          </span>
          <span className="inline-flex sm:hidden">
            <TejasNirmanLogo variant="compact" theme="light" />
          </span>
        </Link>

        <nav aria-label="Primary navigation" className="hidden lg:flex items-center gap-5 text-xs font-medium text-[#21281D]/85">
          <Link href="/" className="hover:text-[#3F5928] transition-colors">Home</Link>
          <Link href="/explore-homes" className="hover:text-[#3F5928] transition-colors">Explore Homes</Link>
          <Link href="/build-your-home" className="hover:text-[#3F5928] transition-colors">Build Your Home</Link>
          <Link href="/properties" className="hover:text-[#3F5928] transition-colors">Properties</Link>
          <Link href="/construction-services" className="hover:text-[#3F5928] transition-colors">Construction</Link>
          <Link href="/materials" className="hover:text-[#3F5928] transition-colors">Materials</Link>
          <Link href="/home-loans" className="hover:text-[#3F5928] transition-colors">Home Loans</Link>
          <Link href="/business-network" className="hover:text-[#3F5928] transition-colors">Business Network</Link>
        </nav>

        <div className="flex items-center gap-2.5">
          {isAuthenticated && user ? (
            <Link href="/app">
              <Button size="sm">Open Workspace</Button>
            </Link>
          ) : (
            <>
              <Link href="/login">
                <Button variant="ghost" size="sm">Login / Register</Button>
              </Link>
              <Link href="/business-network#register-business">
                <Button variant="secondary" size="sm">List Your Business</Button>
              </Link>
            </>
          )}
        </div>
      </div>
    </header>
  );
}

const BUYER_NAV_ITEMS = [
  { href: "/app/dashboard", label: "Dashboard", icon: LayoutDashboard, perm: "org:read" },
  { href: "/app/project-control", label: "Project Control Center", icon: GanttChartSquare, perm: "project_control:read" },
  { href: "/studio", label: "3D Design Studio", icon: Box, perm: "design:read" },
  { href: "/app/projects", label: "Projects", icon: FolderKanban, perm: "project:read" },
  { href: "/app/procurement/boqs", label: "BOQs", icon: FileSpreadsheet, perm: "procurement:read" },
  { href: "/app/procurement/rfqs", label: "RFQs & Quotes", icon: Scale, perm: "procurement:read" },
  { href: "/app/procurement/approvals", label: "Approvals", icon: ClipboardCheck, perm: "procurement:read" },
  { href: "/app/procurement/purchase-orders", label: "Orders & Deliveries", icon: Truck, perm: "procurement:read" },
  { href: "/app/procurement/invoices", label: "Invoices", icon: Receipt, perm: "procurement:read" },
  { href: "/app/enquiries", label: "Enquiries & Leads", icon: Inbox, perm: "org:read" },
  { href: "/app/teams", label: "Teams", icon: UsersRound, perm: "team:read" },
  { href: "/app/members", label: "Members & Invites", icon: Users, perm: "member:read" },
  { href: "/app/roles", label: "Roles & Permissions", icon: ShieldCheck, perm: "role:read" },
  { href: "/app/settings", label: "Organization Settings", icon: Settings, perm: "org:read" },
  { href: "/app/activity", label: "Audit Activity", icon: Activity, perm: "audit:read" },
  { href: "/app/profile", label: "My Profile & Sessions", icon: UserCircle2, perm: null }
] as const;

const SUPPLIER_NAV_ITEMS = [
  { href: "/supplier/onboarding", label: "Supplier Onboarding", icon: ClipboardCheck },
  { href: "/supplier/catalog", label: "Catalog & Inventory", icon: Package },
  { href: "/supplier/rfqs", label: "RFQs & Quotations", icon: Scale },
  { href: "/supplier/orders", label: "Orders & Invoices", icon: ShoppingBag }
] as const;

export function EnterpriseShell({
  children,
  requireOrg = true
}: {
  children: React.ReactNode;
  requireOrg?: boolean;
}) {
  const { user, isLoading, isAuthenticated, switchOrganization, logout, hasPermission } = useAuth();
  const router = useRouter();
  const pathname = usePathname();

  useEffect(() => {
    if (!isLoading && !isAuthenticated) {
      router.replace(`/login?next=${encodeURIComponent(pathname || "/app")}`);
    } else if (!isLoading && isAuthenticated && requireOrg && user && user.organizations.length === 0) {
      router.replace("/app/onboarding");
    }
  }, [isLoading, isAuthenticated, requireOrg, user, router, pathname]);

  if (isLoading) {
    return (
      <div className="min-h-screen bg-[#FAF7F0] p-6 sm:p-10">
        <div className="mx-auto max-w-6xl space-y-6">
          <Skeleton className="h-14 w-full" />
          <div className="grid gap-6 md:grid-cols-3">
            <Skeleton className="h-32 w-full" />
            <Skeleton className="h-32 w-full" />
            <Skeleton className="h-32 w-full" />
          </div>
          <Skeleton className="h-64 w-full" />
        </div>
      </div>
    );
  }

  if (!isAuthenticated || !user) {
    return null;
  }

  if (requireOrg && !user.activeOrganization) {
    return null;
  }

  return (
    <div className="min-h-screen bg-[#FAF7F0]/40 flex flex-col lg:flex-row">
      <aside className="w-full lg:w-72 border-b lg:border-b-0 lg:border-r border-white/75 tn-glass flex flex-col justify-between p-5 gap-6">
        <div className="space-y-6">
          <div className="flex items-center justify-between">
            <Link href="/app/dashboard" className="flex items-center gap-2.5">
              <TejasNirmanMark size={38} theme="light" />
              <div>
                <div className="font-display text-base font-bold text-[#3F5928]">
                  Tejas <span className="text-[#B8542D]">Nirman</span>
                </div>
                <div className="text-[11px] font-medium text-[#5C6556]">Enterprise Console</div>
              </div>
            </Link>
          </div>

          {user.organizations.length > 0 && (
            <div className="space-y-2 rounded-2xl tn-glass-gold p-3.5">
              <div className="flex items-center justify-between">
                <span className="text-[11px] font-semibold uppercase tracking-wider text-[#3F5928]">
                  Active Organization
                </span>
                {user.activeOrganization && (
                  <Badge tone="peach">{user.activeOrganization.roleName}</Badge>
                )}
              </div>
              <Select
                aria-label="Switch organization"
                value={user.activeOrganizationId ?? ""}
                onChange={(e) => {
                  if (e.target.value) {
                    void switchOrganization(e.target.value);
                  }
                }}
              >
                {user.organizations.map((org) => (
                  <option key={org.organizationId} value={org.organizationId}>
                    {org.organizationName}
                  </option>
                ))}
              </Select>
              <Link
                href="/app/onboarding"
                className="inline-flex items-center gap-1.5 text-xs font-medium text-[#B8542D] hover:underline pt-1"
              >
                <PlusCircle className="h-3.5 w-3.5" />
                Create another organization
              </Link>
            </div>
          )}

          <nav aria-label="Workspace navigation" className="space-y-1">
            {BUYER_NAV_ITEMS.filter(
              (item) =>
                !item.perm ||
                Boolean(user.platformRoles?.includes("PLATFORM_ADMIN") && item.perm === "project_control:read") ||
                Boolean(user.activeOrganization && hasPermission(item.perm))
            ).map((item) => {
              const Icon = item.icon;
              const active = pathname === item.href;
              return (
                <Link
                  key={item.href}
                  href={item.href}
                  className={`flex items-center gap-3 rounded-xl px-3.5 py-2 text-sm font-medium transition-all focus-visible:outline-none focus-visible:ring-4 focus-visible:ring-[#3F5928]/25 ${
                    active
                      ? "bg-[#3F5928] text-[#FAF7F0] shadow-[0_6px_16px_-6px_rgba(63,89,40,0.48)]"
                      : "text-[#5C6556] hover:bg-white/75 hover:text-[#21281D]"
                  }`}
                >
                  <Icon className={`h-4 w-4 shrink-0 ${active ? "text-[#F2E5AC]" : ""}`} />
                  <span>{item.label}</span>
                </Link>
              );
            })}

            {user.activeOrganization?.orgType === "SUPPLIER" && (
              <div className="pt-3 mt-3 border-t border-[#D4A13E]/25 space-y-1">
                <div className="px-3.5 pb-1 text-[11px] font-semibold uppercase tracking-wider text-[#B8542D]">
                  Supplier Portal
                </div>
                {SUPPLIER_NAV_ITEMS.map((item) => {
                  const Icon = item.icon;
                  const active = pathname === item.href;
                  return (
                    <Link
                      key={item.href}
                      href={item.href}
                      className={`flex items-center gap-3 rounded-xl px-3.5 py-2 text-sm font-medium transition-all focus-visible:outline-none focus-visible:ring-4 focus-visible:ring-[#B8542D]/25 ${
                        active
                          ? "bg-[#B8542D] text-[#FAF7F0] shadow-xs"
                          : "text-[#5C6556] hover:bg-white/75 hover:text-[#21281D]"
                      }`}
                    >
                      <Icon className="h-4 w-4 shrink-0" />
                      <span>{item.label}</span>
                    </Link>
                  );
                })}
              </div>
            )}

            {(user.activeOrganization?.orgType === "FINANCE_PARTNER" || hasPermission("finance:read")) && (
              <div className="pt-3 mt-3 border-t border-[#D4A13E]/25 space-y-1">
                <div className="px-3.5 pb-1 text-[11px] font-semibold uppercase tracking-wider text-[#3F5928]">
                  Finance Partner
                </div>
                <Link
                  href="/portal/finance"
                  className={`flex items-center gap-3 rounded-xl px-3.5 py-2 text-sm font-medium transition-all ${
                    pathname === "/portal/finance"
                      ? "bg-[#3F5928] text-[#FAF7F0]"
                      : "text-[#5C6556] hover:bg-white/75 hover:text-[#21281D]"
                  }`}
                >
                  <Landmark className="h-4 w-4 shrink-0" />
                  <span>Finance Workbench</span>
                </Link>
              </div>
            )}

            {user.platformRoles?.some((r) => r === "SUPPLIER_REVIEWER" || r === "PLATFORM_SUPER_ADMIN" || r === "PLATFORM_ADMIN") && (
              <div className="pt-3 mt-3 border-t border-[#D4A13E]/25 space-y-1">
                <div className="px-3.5 pb-1 text-[11px] font-semibold uppercase tracking-wider text-[#B8542D]">
                  Platform Admin
                </div>
                <Link
                  href="/admin/suppliers"
                  className={`flex items-center gap-3 rounded-xl px-3.5 py-2 text-sm font-medium transition-all ${
                    pathname === "/admin/suppliers"
                      ? "bg-[#FAE9DF] text-[#9C331A]"
                      : "text-[#5C6556] hover:bg-white/75 hover:text-[#21281D]"
                  }`}
                >
                  <ShieldAlert className="h-4 w-4 shrink-0" />
                  <span>Supplier Review Queue</span>
                </Link>
                <Link
                  href="/admin/businesses"
                  className={`flex items-center gap-3 rounded-xl px-3.5 py-2 text-sm font-medium transition-all ${
                    pathname === "/admin/businesses"
                      ? "bg-[#FAE9DF] text-[#9C331A]"
                      : "text-[#5C6556] hover:bg-white/75 hover:text-[#21281D]"
                  }`}
                >
                  <Building2 className="h-4 w-4 shrink-0" />
                  <span>Business Verification Queue</span>
                </Link>
              </div>
            )}

            {!user.activeOrganization && (
              <Link
                href="/app/onboarding"
                className="flex items-center gap-3 rounded-xl px-3.5 py-2.5 text-sm font-medium bg-[#E8F0E3] text-[#3F5928]"
              >
                <Building2 className="h-4 w-4" />
                <span>Organization Onboarding</span>
              </Link>
            )}
          </nav>
        </div>

        <Card tone="ivory" className="p-3.5 space-y-3">
          <div className="min-w-0">
            <p className="truncate text-sm font-semibold text-[#21281D]">{user.fullName}</p>
            <p className="truncate text-xs text-[#5C6556]">{user.email}</p>
          </div>
          <Button
            variant="outline"
            size="sm"
            className="w-full"
            onClick={async () => {
              await logout();
              router.push("/login");
            }}
          >
            <LogOut className="h-3.5 w-3.5" />
            Sign Out
          </Button>
        </Card>
      </aside>

      <main className="flex-1 p-5 sm:p-8 lg:p-10">
        <div className="mx-auto max-w-6xl">{children}</div>
      </main>
    </div>
  );
}
