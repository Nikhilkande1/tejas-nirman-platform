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
import { useAuth } from "@/lib/auth-provider";

export function PublicHeader() {
  const { isAuthenticated, user } = useAuth();

  return (
    <header className="sticky top-0 z-40 border-b border-slate-200/80 bg-white/85 backdrop-blur-md">
      <div className="mx-auto flex h-16 max-w-7xl items-center justify-between px-4 sm:px-6 lg:px-8">
        <Link href="/" className="flex items-center gap-2.5 focus-visible:outline-none focus-visible:ring-4 focus-visible:ring-[#5278D8]/30 rounded-xl px-1">
          <div className="flex h-9 w-9 items-center justify-center rounded-xl bg-gradient-to-br from-[#5278D8] to-[#8668D5] text-white font-bold text-sm shadow-sm">
            TN
          </div>
          <span className="font-display text-lg font-bold text-[#172033]">
            Tejas <span className="text-[#5278D8]">Nirman</span>
          </span>
        </Link>

        <nav aria-label="Primary navigation" className="hidden md:flex items-center gap-6 text-sm font-medium text-[#64748B]">
          <Link href="/#capabilities" className="hover:text-[#172033] transition-colors">
            Platform
          </Link>
          <Link href="/#hyderabad-pilot" className="hover:text-[#172033] transition-colors">
            Hyderabad Pilot
          </Link>
          <Link href="/#security" className="hover:text-[#172033] transition-colors">
            Enterprise Security
          </Link>
          <Link href="/contact" className="hover:text-[#172033] transition-colors">
            Requirements & Contact
          </Link>
        </nav>

        <div className="flex items-center gap-3">
          {isAuthenticated && user ? (
            <Link href="/app">
              <Button size="sm">Open Workspace</Button>
            </Link>
          ) : (
            <>
              <Link href="/login">
                <Button variant="ghost" size="sm">Sign In</Button>
              </Link>
              <Link href="/register">
                <Button size="sm">Get Started</Button>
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
      <div className="min-h-screen bg-[#F8FAFC] p-6 sm:p-10">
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
    <div className="min-h-screen bg-[#F8FAFC] flex flex-col lg:flex-row">
      <aside className="w-full lg:w-72 border-b lg:border-b-0 lg:border-r border-slate-200/80 bg-white flex flex-col justify-between p-5 gap-6">
        <div className="space-y-6">
          <div className="flex items-center justify-between">
            <Link href="/app/dashboard" className="flex items-center gap-2.5">
              <div className="flex h-9 w-9 items-center justify-center rounded-xl bg-gradient-to-br from-[#5278D8] to-[#8668D5] text-white font-bold text-sm">
                TN
              </div>
              <div>
                <div className="font-display text-base font-bold text-[#172033]">Tejas Nirman</div>
                <div className="text-[11px] font-medium text-[#64748B]">Enterprise Console</div>
              </div>
            </Link>
          </div>

          {user.organizations.length > 0 && (
            <div className="space-y-2 rounded-2xl bg-[#F0F5FF] p-3.5 border border-blue-100">
              <div className="flex items-center justify-between">
                <span className="text-[11px] font-semibold uppercase tracking-wider text-[#3556B8]">
                  Active Organization
                </span>
                {user.activeOrganization && (
                  <Badge tone="lavender">{user.activeOrganization.roleName}</Badge>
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
                className="inline-flex items-center gap-1.5 text-xs font-medium text-[#5278D8] hover:underline pt-1"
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
                  className={`flex items-center gap-3 rounded-xl px-3.5 py-2 text-sm font-medium transition-colors focus-visible:outline-none focus-visible:ring-4 focus-visible:ring-[#5278D8]/30 ${
                    active
                      ? "bg-[#F0F5FF] text-[#5278D8]"
                      : "text-[#64748B] hover:bg-slate-50 hover:text-[#172033]"
                  }`}
                >
                  <Icon className="h-4 w-4 shrink-0" />
                  <span>{item.label}</span>
                </Link>
              );
            })}

            {user.activeOrganization?.orgType === "SUPPLIER" && (
              <div className="pt-3 mt-3 border-t border-slate-100 space-y-1">
                <div className="px-3.5 pb-1 text-[11px] font-semibold uppercase tracking-wider text-[#6646B8]">
                  Supplier Portal
                </div>
                {SUPPLIER_NAV_ITEMS.map((item) => {
                  const Icon = item.icon;
                  const active = pathname === item.href;
                  return (
                    <Link
                      key={item.href}
                      href={item.href}
                      className={`flex items-center gap-3 rounded-xl px-3.5 py-2 text-sm font-medium transition-colors focus-visible:outline-none focus-visible:ring-4 focus-visible:ring-[#8668D5]/30 ${
                        active
                          ? "bg-[#F2EDFF] text-[#6646B8]"
                          : "text-[#64748B] hover:bg-slate-50 hover:text-[#172033]"
                      }`}
                    >
                      <Icon className="h-4 w-4 shrink-0" />
                      <span>{item.label}</span>
                    </Link>
                  );
                })}
              </div>
            )}

            {user.platformRoles?.some((r) => r === "SUPPLIER_REVIEWER" || r === "PLATFORM_SUPER_ADMIN") && (
              <div className="pt-3 mt-3 border-t border-slate-100 space-y-1">
                <div className="px-3.5 pb-1 text-[11px] font-semibold uppercase tracking-wider text-amber-700">
                  Platform Admin
                </div>
                <Link
                  href="/admin/suppliers"
                  className={`flex items-center gap-3 rounded-xl px-3.5 py-2 text-sm font-medium transition-colors ${
                    pathname === "/admin/suppliers"
                      ? "bg-[#FFF2E6] text-amber-800"
                      : "text-[#64748B] hover:bg-slate-50 hover:text-[#172033]"
                  }`}
                >
                  <ShieldAlert className="h-4 w-4 shrink-0" />
                  <span>Supplier Review Queue</span>
                </Link>
              </div>
            )}

            {!user.activeOrganization && (
              <Link
                href="/app/onboarding"
                className="flex items-center gap-3 rounded-xl px-3.5 py-2.5 text-sm font-medium bg-[#F0F5FF] text-[#5278D8]"
              >
                <Building2 className="h-4 w-4" />
                <span>Organization Onboarding</span>
              </Link>
            )}
          </nav>
        </div>

        <Card tone="ivory" className="p-3.5 space-y-3">
          <div className="min-w-0">
            <p className="truncate text-sm font-semibold text-[#172033]">{user.fullName}</p>
            <p className="truncate text-xs text-[#64748B]">{user.email}</p>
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
