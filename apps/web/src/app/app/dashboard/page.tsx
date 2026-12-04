"use client";

import React from "react";
import Link from "next/link";
import { useQuery } from "@tanstack/react-query";
import { Activity, Building, MailPlus, ShieldCheck, Users, UsersRound } from "lucide-react";
import type { EnterpriseDashboardSummary } from "@tejas-nirman/contracts";
import { Alert, Badge, Button, Card, EmptyState, Skeleton } from "@tejas-nirman/ui";
import { EnterpriseShell } from "@/components/AppShell";
import { apiRequest } from "@/lib/api-client";
import { useAuth } from "@/lib/auth-provider";

export default function EnterpriseDashboardPage() {
  const { user, hasPermission } = useAuth();
  const orgId = user?.activeOrganizationId;

  const dashboardQuery = useQuery({
    queryKey: ["org", orgId, "dashboard"],
    enabled: Boolean(orgId),
    queryFn: async () =>
      (await apiRequest<EnterpriseDashboardSummary>(`/orgs/${orgId}/dashboard`)).data
  });

  return (
    <EnterpriseShell>
      <div className="space-y-8">
        <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4">
          <div>
            <div className="flex items-center gap-2 mb-1">
              <Badge tone="sky">Enterprise Workspace</Badge>
              {user?.activeOrganization && (
                <Badge tone="lavender">{user.activeOrganization.roleName}</Badge>
              )}
            </div>
            <h1 className="font-display text-3xl font-bold text-[#172033]">
              {user?.activeOrganization?.organizationName ?? "Dashboard"}
            </h1>
            <p className="text-sm text-[#64748B]">
              Real-time tenant directory, governance metrics, and verified audit activity.
            </p>
          </div>
          <div className="flex flex-wrap gap-2">
            {hasPermission("member:invite") && (
              <Link href="/app/members">
                <Button size="sm">
                  <MailPlus className="h-4 w-4" />
                  Invite Member
                </Button>
              </Link>
            )}
            {hasPermission("team:manage") && (
              <Link href="/app/teams">
                <Button variant="outline" size="sm">
                  Manage Teams
                </Button>
              </Link>
            )}
          </div>
        </div>

        {dashboardQuery.isLoading ? (
          <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
            <Skeleton className="h-28 w-full" />
            <Skeleton className="h-28 w-full" />
            <Skeleton className="h-28 w-full" />
            <Skeleton className="h-28 w-full" />
          </div>
        ) : dashboardQuery.isError ? (
          <Alert tone="error">Unable to load organization dashboard metrics.</Alert>
        ) : dashboardQuery.data ? (
          <>
            <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
              <Card tone="sky" className="p-5 space-y-2">
                <div className="flex items-center justify-between text-[#3556B8]">
                  <span className="text-xs font-semibold uppercase tracking-wider">Members</span>
                  <Users className="h-4 w-4" />
                </div>
                <p className="font-display text-3xl font-bold text-[#172033]">
                  {dashboardQuery.data.memberCount}
                </p>
              </Card>

              <Card tone="lavender" className="p-5 space-y-2">
                <div className="flex items-center justify-between text-[#6646B8]">
                  <span className="text-xs font-semibold uppercase tracking-wider">Pending Invites</span>
                  <MailPlus className="h-4 w-4" />
                </div>
                <p className="font-display text-3xl font-bold text-[#172033]">
                  {dashboardQuery.data.pendingInvitationCount}
                </p>
              </Card>

              <Card tone="sage" className="p-5 space-y-2">
                <div className="flex items-center justify-between text-[#1D6B42]">
                  <span className="text-xs font-semibold uppercase tracking-wider">Teams</span>
                  <UsersRound className="h-4 w-4" />
                </div>
                <p className="font-display text-3xl font-bold text-[#172033]">
                  {dashboardQuery.data.teamCount}
                </p>
              </Card>

              <Card tone="peach" className="p-5 space-y-2">
                <div className="flex items-center justify-between text-[#9A4E12]">
                  <span className="text-xs font-semibold uppercase tracking-wider">Branches</span>
                  <Building className="h-4 w-4" />
                </div>
                <p className="font-display text-3xl font-bold text-[#172033]">
                  {dashboardQuery.data.branchCount}
                </p>
              </Card>
            </div>

            <div className="space-y-3">
              <div className="flex items-center justify-between">
                <h2 className="font-display text-xl font-bold text-[#172033] flex items-center gap-2">
                  <Activity className="h-5 w-5 text-[#5278D8]" />
                  Recent Organization Audit Log
                </h2>
                {hasPermission("audit:read") && (
                  <Link href="/app/activity" className="text-sm font-medium text-[#5278D8] hover:underline">
                    View full audit log →
                  </Link>
                )}
              </div>

              {dashboardQuery.data.recentAuditEvents.length === 0 ? (
                <EmptyState
                  icon={<ShieldCheck className="h-6 w-6" />}
                  title="No audit activity yet"
                  description="Sensitive organization actions will appear here automatically."
                />
              ) : (
                <Card className="overflow-hidden">
                  <div className="overflow-x-auto">
                    <table className="w-full text-left text-sm">
                      <thead className="bg-slate-50 text-xs uppercase text-[#64748B]">
                        <tr>
                          <th className="px-4 py-3 font-semibold">Action</th>
                          <th className="px-4 py-3 font-semibold">Actor</th>
                          <th className="px-4 py-3 font-semibold">Resource</th>
                          <th className="px-4 py-3 font-semibold">Timestamp</th>
                        </tr>
                      </thead>
                      <tbody className="divide-y divide-slate-100">
                        {dashboardQuery.data.recentAuditEvents.map((ev) => (
                          <tr key={ev.id} className="hover:bg-[#F8FAFC]">
                            <td className="px-4 py-3">
                              <Badge tone="sky">{ev.action}</Badge>
                            </td>
                            <td className="px-4 py-3 text-[#172033]">{ev.actorEmail ?? "System"}</td>
                            <td className="px-4 py-3 text-[#64748B]">{ev.resourceType}</td>
                            <td className="px-4 py-3 text-[#64748B]">
                              {new Date(ev.createdAt).toLocaleString()}
                            </td>
                          </tr>
                        ))}
                      </tbody>
                    </table>
                  </div>
                </Card>
              )}
            </div>
          </>
        ) : null}
      </div>
    </EnterpriseShell>
  );
}
