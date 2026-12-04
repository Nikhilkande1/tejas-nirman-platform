"use client";

import React, { useState } from "react";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import type { ApprovalRequestView } from "@tejas-nirman/contracts";
import { Alert, Badge, Button, Card, EmptyState, Input, Skeleton } from "@tejas-nirman/ui";
import { ClipboardCheck } from "lucide-react";
import { EnterpriseShell } from "@/components/AppShell";
import { ApiClientError, apiRequest } from "@/lib/api-client";
import { useAuth } from "@/lib/auth-provider";

export default function ApprovalsPage() {
  const { user, hasPermission } = useAuth();
  const orgId = user?.activeOrganizationId;
  const queryClient = useQueryClient();
  const canApprove = hasPermission("po:approve");
  const [comments, setComments] = useState<Record<string, string>>({});
  const [err, setErr] = useState<string | null>(null);
  const [msg, setMsg] = useState<string | null>(null);

  const approvalsQuery = useQuery({
    queryKey: ["org", orgId, "approvals"],
    enabled: Boolean(orgId),
    queryFn: async () => (await apiRequest<ApprovalRequestView[]>(`/orgs/${orgId}/approvals`)).data
  });

  const decideMutation = useMutation({
    mutationFn: async ({ id, decision }: { id: string; decision: "APPROVE" | "REJECT" }) =>
      apiRequest(`/orgs/${orgId}/approvals/${id}/decide`, {
        method: "POST",
        body: JSON.stringify({ decision, comments: comments[id] ?? "" })
      }),
    onSuccess: async () => {
      setErr(null);
      setMsg("Approval decision recorded.");
      await queryClient.invalidateQueries({ queryKey: ["org", orgId, "approvals"] });
      await queryClient.invalidateQueries({ queryKey: ["org", orgId, "purchase-orders"] });
    },
    onError: (e) => setErr(e instanceof ApiClientError ? e.message : "Failed to submit decision.")
  });

  return (
    <EnterpriseShell>
      <div className="space-y-8">
        <div>
          <h1 className="font-display text-3xl font-bold text-[#172033]">Purchase Order Approvals</h1>
          <p className="text-sm text-[#64748B]">Authorize Purchase Orders before issuance (requires <code>po:approve</code> permission).</p>
        </div>

        {err && <Alert tone="error">{err}</Alert>}
        {msg && <Alert tone="success">{msg}</Alert>}

        {approvalsQuery.isLoading ? (
          <Skeleton className="h-56 w-full" />
        ) : (approvalsQuery.data?.length ?? 0) === 0 ? (
          <EmptyState icon={<ClipboardCheck className="h-6 w-6" />} title="No approval requests" description="Purchase Orders submitted for approval will appear in this queue." />
        ) : (
          <div className="space-y-4">
            {approvalsQuery.data?.map((ar) => (
              <Card key={ar.id} className="p-5 space-y-3">
                <div className="flex items-center justify-between">
                  <div>
                    <div className="font-semibold text-[#172033]">{ar.resourceType} • Amount: INR {ar.amount}</div>
                    <div className="text-xs text-[#64748B]">Submitted {new Date(ar.createdAt).toLocaleString()}</div>
                  </div>
                  <Badge tone={ar.status === "APPROVED" ? "sage" : ar.status === "REJECTED" ? "rose" : "peach"}>
                    {ar.status}
                  </Badge>
                </div>

                {ar.status === "PENDING" && canApprove && (
                  <div className="flex flex-col sm:flex-row gap-2 pt-2 border-t border-slate-100">
                    <Input
                      placeholder="Approval comments"
                      value={comments[ar.id] ?? ""}
                      onChange={(e) => setComments((c) => ({ ...c, [ar.id]: e.target.value }))}
                    />
                    <Button size="sm" onClick={() => decideMutation.mutate({ id: ar.id, decision: "APPROVE" })}>
                      Approve
                    </Button>
                    <Button size="sm" variant="danger" onClick={() => decideMutation.mutate({ id: ar.id, decision: "REJECT" })}>
                      Reject
                    </Button>
                  </div>
                )}
              </Card>
            ))}
          </div>
        )}
      </div>
    </EnterpriseShell>
  );
}
