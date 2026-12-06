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
  HardHat,
  Inbox,
  Landmark,
  LayoutDashboard,
  LogOut,
  Package,
  PlusCircle,
  Receipt,
  Ruler,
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
    <header className="sticky top-0 z-40 border-b border-white/80 bg-white/60 backdrop-blur-2xl shadow-[0_10px_30px_-14px_rgba(72,92,150,0.20)]">
      <div className="mx-auto flex h-16 max-w-7xl items-center justify-between px-4 sm:px-6 lg:px-8">
        <Link href="/" className="rounded-xl px-1 py-1 focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-[#6685F0]">
          <span className="hidden sm:inline-flex">
            <TejasNirmanLogo variant="horizontal" theme="light" />
          </span>
          <span className="inline-flex sm:hidden">
            <TejasNirmanLogo variant="compact" theme="light" />
          </span>
        </Link>

        <nav aria-label="Primary navigation" className="hidden lg:flex items-center gap-5 text-xs font-medium text-[#1E2433]/85">
          <Link href="/" className="hover:text-[#5D7CE6] transition-colors">Home</Link>
          <Link href="/explore-homes" className="hover:text-[#5D7CE6] transition-colors">Explore Homes</Link>
          <Link href="/build-your-home" className="hover:text-[#5D7CE6] transition-colors">Build Your Home</Link>
          <Link href="/properties" className="hover:text-[#5D7CE6] transition-colors">Properties</Link>
          <Link href="/construction-services" className="hover:text-[#5D7CE6] transition-colors">Construction</Link>
          <Link href="/materials" className="hover:text-[#5D7CE6] transition-colors">Materials</Link>
          <Link href="/home-loans" className="hover:text-[#5D7CE6] transition-colors">Home Loans</Link>
          <Link href="/business-network" className="hover:text-[#5D7CE6] transition-colors">Business Network</Link>
        </nav>

        <div className="flex items-center gap-2.5">
          {isAuthenticated && user ? (
            <Link href="/app">
              <Button size="sm">Open Workspace</Button>
            </Link>
          ) : (
            <>
              <Link href="/login">
                <Button variant="outline" size="sm">Login / Register</Button>
              </Link>
              <Link href="/business-network#register-business">
                <Button variant="primary" size="sm">List Your Business</Button>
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
  { href: "/app/boq-calculator", label: "BOQ Calculator", icon: Ruler, perm: "procurement:read" },
  { href: "/app/projects", label: "Projects", icon: FolderKanban, perm: "project:read" },
  { href: "/app/construction", label: "Site Execution & Billing", icon: HardHat, perm: "project:read" },
  { href: "/app/procurement/boqs", label: "BOQs", icon: FileSpreadsheet, perm: "procurement:read" },
  { href: "/app/procurement/rfqs", label: "RFQs & Quotes", icon: Scale, perm: "procurement:read" },
  { href: "/app/procurement/approvals", label: "Approvals", icon: ClipboardCheck, perm: "procurement:read" },
  { href: "/app/procurement/purchase-orders", label: "Orders & Deliveries", icon: Truck, perm: "procurement:read" },
  { href: "/app/procurement/invoices", label: "Invoices", icon: Receipt, perm: "procurement:read" },
  { href: "/app/payments", label: "Payments Ledger", icon: Landmark, perm: "procurement:read" },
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
      <div className="min-h-screen bg-[#EEF2FA] p-6 sm:p-10">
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
    <div className="min-h-screen bg-[#EEF2FA]/45 flex flex-col lg:flex-row">
      <aside className="w-full lg:w-72 border-b lg:border-b-0 lg:border-r border-white/88 tn-glass flex flex-col justify-between p-5 gap-6">
        <div className="space-y-6">
          <div className="flex items-center justify-between">
            <Link href="/app/dashboard" className="flex items-center gap-2.5">
              <TejasNirmanMark size={38} theme="light" />
              <div>
                <div className="font-display text-base font-bold text-[#1E2433]">
                  Tejas <span className="text-[#5D7CE6]">Nirman</span>
                </div>
                <div className="text-[11px] font-medium text-[#636E85]">Enterprise Console</div>
              </div>
            </Link>
          </div>

          {user.organizations.length > 0 && (
            <div className="space-y-2 rounded-2xl tn-glass-gold p-3.5">
              <div className="flex items-center justify-between">
                <span className="text-[11px] font-semibold uppercase tracking-wider text-[#4967D6]">
                  Active Organization
                </span>
                {user.activeOrganization && (
                  <Badge tone="sky">{user.activeOrganization.roleName}</Badge>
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
                className="inline-flex items-center gap-1.5 text-xs font-medium text-[#5D7CE6] hover:underline pt-1"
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
                  className={`flex items-center gap-3 rounded-xl px-3.5 py-2 text-sm font-medium transition-all focus-visible:outline-none focus-visible:ring-4 focus-visible:ring-[#6685F0]/30 ${
                    active
                      ? "bg-gradient-to-r from-[#7896F6] to-[#5D7CE6] text-white shadow-[0_8px_20px_-6px_rgba(93,124,230,0.55)]"
                      : "text-[#636E85] hover:bg-white/75 hover:text-[#1E2433]"
                  }`}
                >
                  <Icon className={`h-4 w-4 shrink-0 ${active ? "text-white" : ""}`} />
                  <span>{item.label}</span>
                </Link>
              );
            })}

            {user.activeOrganization?.orgType &&
              ["SUPPLIER", "MANUFACTURER", "MATERIAL_DEALER", "DISTRIBUTOR"].includes(user.activeOrganization.orgType) && (
              <div className="pt-3 mt-3 border-t border-white/80 space-y-1">
                <div className="px-3.5 pb-1 text-[11px] font-semibold uppercase tracking-wider text-[#4967D6]">
                  Supplier Portal
                </div>
                {SUPPLIER_NAV_ITEMS.map((item) => {
                  const Icon = item.icon;
                  const active = pathname === item.href;
                  return (
                    <Link
                      key={item.href}
                      href={item.href}
                      className={`flex items-center gap-3 rounded-xl px-3.5 py-2 text-sm font-medium transition-all focus-visible:outline-none focus-visible:ring-4 focus-visible:ring-[#6685F0]/30 ${
                        active
                          ? "bg-gradient-to-r from-[#7896F6] to-[#5D7CE6] text-white shadow-xs"
                          : "text-[#636E85] hover:bg-white/75 hover:text-[#1E2433]"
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
              <div className="pt-3 mt-3 border-t border-white/80 space-y-1">
                <div className="px-3.5 pb-1 text-[11px] font-semibold uppercase tracking-wider text-[#4967D6]">
                  Finance Partner
                </div>
                <Link
                  href="/portal/finance"
                  className={`flex items-center gap-3 rounded-xl px-3.5 py-2 text-sm font-medium transition-all ${
                    pathname === "/portal/finance"
                      ? "bg-gradient-to-r from-[#7896F6] to-[#5D7CE6] text-white"
                      : "text-[#636E85] hover:bg-white/75 hover:text-[#1E2433]"
                  }`}
                >
                  <Landmark className="h-4 w-4 shrink-0" />
                  <span>Finance Workbench</span>
                </Link>
              </div>
            )}

            {user.platformRoles?.some((r) => r === "SUPPLIER_REVIEWER" || r === "PLATFORM_SUPER_ADMIN" || r === "PLATFORM_ADMIN") && (
              <div className="pt-3 mt-3 border-t border-white/80 space-y-1">
                <div className="px-3.5 pb-1 text-[11px] font-semibold uppercase tracking-wider text-[#4967D6]">
                  Platform Admin
                </div>
                <Link
                  href="/admin/suppliers"
                  className={`flex items-center gap-3 rounded-xl px-3.5 py-2 text-sm font-medium transition-all ${
                    pathname === "/admin/suppliers"
                      ? "bg-[#EDF2FD] text-[#4967D6]"
                      : "text-[#636E85] hover:bg-white/75 hover:text-[#1E2433]"
                  }`}
                >
                  <ShieldAlert className="h-4 w-4 shrink-0" />
                  <span>Supplier Review Queue</span>
                </Link>
                <Link
                  href="/admin/businesses"
                  className={`flex items-center gap-3 rounded-xl px-3.5 py-2 text-sm font-medium transition-all ${
                    pathname === "/admin/businesses"
                      ? "bg-[#EDF2FD] text-[#4967D6]"
                      : "text-[#636E85] hover:bg-white/75 hover:text-[#1E2433]"
                  }`}
                >
                  <Building2 className="h-4 w-4 shrink-0" />
                  <span>Business Verification Queue</span>
                </Link>
                <Link
                  href="/admin/services"
                  className={`flex items-center gap-3 rounded-xl px-3.5 py-2 text-sm font-medium transition-all ${
                    pathname === "/admin/services"
                      ? "bg-[#EDF2FD] text-[#4967D6]"
                      : "text-[#636E85] hover:bg-white/75 hover:text-[#1E2433]"
                  }`}
                >
                  <Ruler className="h-4 w-4 shrink-0" />
                  <span>Services Catalogue Admin</span>
                </Link>
              </div>
            )}

            {!user.activeOrganization && (
              <div className="space-y-1">
                <div className="px-3.5 pb-1 text-[11px] font-semibold uppercase tracking-wider text-[#4967D6]">
                  Homeowner Portal
                </div>
                <Link
                  href="/app/customer"
                  className={`flex items-center gap-3 rounded-xl px-3.5 py-2.5 text-sm font-medium ${
                    pathname === "/app/customer"
                      ? "bg-gradient-to-r from-[#7896F6] to-[#5D7CE6] text-white"
                      : "text-[#636E85] hover:bg-white/75 hover:text-[#1E2433]"
                  }`}
                >
                  <FolderKanban className="h-4 w-4" />
                  <span>My Requirements & Projects</span>
                </Link>
                <Link
                  href="/app/boq-calculator"
                  className={`flex items-center gap-3 rounded-xl px-3.5 py-2.5 text-sm font-medium ${
                    pathname === "/app/boq-calculator"
                      ? "bg-gradient-to-r from-[#7896F6] to-[#5D7CE6] text-white"
                      : "text-[#636E85] hover:bg-white/75 hover:text-[#1E2433]"
                  }`}
                >
                  <Ruler className="h-4 w-4" />
                  <span>BOQ Calculator</span>
                </Link>
                <Link
                  href="/app/onboarding"
                  className={`flex items-center gap-3 rounded-xl px-3.5 py-2.5 text-sm font-medium ${
                    pathname === "/app/onboarding"
                      ? "bg-gradient-to-r from-[#7896F6] to-[#5D7CE6] text-white"
                      : "text-[#636E85] hover:bg-white/75 hover:text-[#1E2433]"
                  }`}
                >
                  <Building2 className="h-4 w-4" />
                  <span>Create Business Org</span>
                </Link>
              </div>
            )}
          </nav>
        </div>

        <Card tone="sky" className="p-3.5 space-y-3">
          <div className="min-w-0">
            <p className="truncate text-sm font-semibold text-[#1E2433]">{user.fullName}</p>
            <p className="truncate text-xs text-[#636E85]">{user.email}</p>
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
