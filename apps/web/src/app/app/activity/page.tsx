"use client";

import React, { useState } from "react";
import { useQuery } from "@tanstack/react-query";
import type { AuditEventSummary } from "@tejas-nirman/contracts";
import { Alert, Badge, Button, Card, EmptyState, Skeleton } from "@tejas-nirman/ui";
import { Activity } from "lucide-react";
import { EnterpriseShell } from "@/components/AppShell";
import { apiRequest } from "@/lib/api-client";
import { useAuth } from "@/lib/auth-provider";

export default function AuditActivityPage() {
  const { user } = useAuth();
  const orgId = user?.activeOrganizationId;
  const [page, setPage] = useState(0);

  const auditQuery = useQuery({
    queryKey: ["org", orgId, "audit", page],
    enabled: Boolean(orgId),
    queryFn: async () =>
      apiRequest<AuditEventSummary[]>(`/orgs/${orgId}/audit-events?page=${page}&size=15`)
  });

  const events = auditQuery.data?.data ?? [];
  const meta = auditQuery.data?.meta;

  return (
    <EnterpriseShell>
      <div className="space-y-6">
        <div>
          <h1 className="font-display text-3xl font-bold text-[#172033]">Organization Audit Trail</h1>
          <p className="text-sm text-[#64748B]">
            Immutable record of security, membership, role, and configuration events.
          </p>
        </div>

        {auditQuery.isLoading ? (
          <Skeleton className="h-72 w-full" />
        ) : auditQuery.isError ? (
          <Alert tone="error">Unable to load audit events (requires <code>audit:read</code> permission).</Alert>
        ) : events.length === 0 ? (
          <EmptyState
            icon={<Activity className="h-6 w-6" />}
            title="No audit records"
            description="Events will appear here as actions occur in this organization."
          />
        ) : (
          <div className="space-y-4">
            <Card className="overflow-hidden">
              <div className="overflow-x-auto">
                <table className="w-full text-left text-sm">
                  <thead className="bg-slate-50 text-xs uppercase text-[#64748B]">
                    <tr>
                      <th className="px-4 py-3 font-semibold">Action</th>
                      <th className="px-4 py-3 font-semibold">Actor</th>
                      <th className="px-4 py-3 font-semibold">Resource</th>
                      <th className="px-4 py-3 font-semibold">Trace ID</th>
                      <th className="px-4 py-3 font-semibold">Timestamp</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-slate-100">
                    {events.map((ev) => (
                      <tr key={ev.id} className="hover:bg-[#F8FAFC]">
                        <td className="px-4 py-3">
                          <Badge tone="sky">{ev.action}</Badge>
                        </td>
                        <td className="px-4 py-3 text-[#172033]">{ev.actorEmail ?? "System"}</td>
                        <td className="px-4 py-3 text-[#64748B]">{ev.resourceType}</td>
                        <td className="px-4 py-3 font-mono text-xs text-[#64748B]">{ev.traceId ?? "—"}</td>
                        <td className="px-4 py-3 text-xs text-[#64748B]">
                          {new Date(ev.createdAt).toLocaleString()}
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            </Card>

            {meta && meta.totalPages > 1 && (
              <div className="flex items-center justify-between">
                <span className="text-xs text-[#64748B]">
                  Page {meta.page + 1} of {meta.totalPages} ({meta.totalElements} events)
                </span>
                <div className="flex gap-2">
                  <Button
                    variant="outline"
                    size="sm"
                    disabled={page === 0}
                    onClick={() => setPage((p) => Math.max(0, p - 1))}
                  >
                    Previous
                  </Button>
                  <Button
                    variant="outline"
                    size="sm"
                    disabled={page + 1 >= meta.totalPages}
                    onClick={() => setPage((p) => p + 1)}
                  >
                    Next
                  </Button>
                </div>
              </div>
            )}
          </div>
        )}
      </div>
    </EnterpriseShell>
  );
}
