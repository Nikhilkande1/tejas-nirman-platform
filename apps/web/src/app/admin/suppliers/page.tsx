"use client";

import React, { useState } from "react";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import type { SupplierDetailView, SupplierSummary } from "@tejas-nirman/contracts";
import { Alert, Badge, Button, Card, EmptyState, Input, Label, Skeleton } from "@tejas-nirman/ui";
import { ShieldAlert } from "lucide-react";
import { EnterpriseShell } from "@/components/AppShell";
import { ApiClientError, apiRequest } from "@/lib/api-client";

export default function AdminSupplierReviewPage() {
  const queryClient = useQueryClient();
  const [selectedId, setSelectedId] = useState<string | null>(null);
  const [comments, setComments] = useState("");
  const [checklist, setChecklist] = useState({
    gstinVerified: true,
    panVerified: true,
    addressVerified: true,
    bankProofVerified: true,
    tradeLicenseVerified: true,
    documentsLegible: true
  });
  const [err, setErr] = useState<string | null>(null);
  const [msg, setMsg] = useState<string | null>(null);

  const queueQuery = useQuery({
    queryKey: ["admin", "suppliers"],
    queryFn: async () => (await apiRequest<SupplierSummary[]>("/admin/suppliers")).data
  });

  const detailQuery = useQuery({
    queryKey: ["admin", "suppliers", selectedId],
    enabled: Boolean(selectedId),
    queryFn: async () => (await apiRequest<SupplierDetailView>(`/admin/suppliers/${selectedId}`)).data
  });

  const claimMutation = useMutation({
    mutationFn: async (id: string) =>
      (await apiRequest<SupplierDetailView>(`/admin/suppliers/${id}/claim-review`, { method: "POST" })).data,
    onSuccess: async (updated) => {
      setErr(null);
      queryClient.setQueryData(["admin", "suppliers", updated.profile.id], updated);
      await queryClient.invalidateQueries({ queryKey: ["admin", "suppliers"] });
    },
    onError: (e) => setErr(e instanceof ApiClientError ? e.message : "Failed to claim review.")
  });

  const decisionMutation = useMutation({
    mutationFn: async ({ id, decision }: { id: string; decision: "APPROVE" | "REQUEST_CORRECTIONS" | "REJECT" }) =>
      (await apiRequest<SupplierDetailView>(`/admin/suppliers/${id}/decision`, {
        method: "POST",
        body: JSON.stringify({ decision, checklist, comments })
      })).data,
    onSuccess: async (updated) => {
      setErr(null);
      setMsg(`Decision recorded: supplier is now ${updated.profile.onboardingStatus}.`);
      queryClient.setQueryData(["admin", "suppliers", updated.profile.id], updated);
      await queryClient.invalidateQueries({ queryKey: ["admin", "suppliers"] });
    },
    onError: (e) => setErr(e instanceof ApiClientError ? e.message : "Failed to record decision.")
  });

  return (
    <EnterpriseShell requireOrg={false}>
      <div className="space-y-8">
        <div>
          <Badge tone="peach">Platform Administration</Badge>
          <h1 className="font-display text-3xl font-bold text-[#172033] mt-1">Manual Supplier Review Queue</h1>
          <p className="text-sm text-[#64748B]">
            Inspect KYC documents, complete verification checklists, request corrections, approve, or reject supplier applications.
          </p>
        </div>

        {err && <Alert tone="error">{err}</Alert>}
        {msg && <Alert tone="success">{msg}</Alert>}

        {queueQuery.isLoading ? (
          <Skeleton className="h-72 w-full" />
        ) : queueQuery.isError ? (
          <Alert tone="error">Access denied or unable to load supplier review queue.</Alert>
        ) : (queueQuery.data?.length ?? 0) === 0 ? (
          <EmptyState icon={<ShieldAlert className="h-6 w-6" />} title="No supplier applications" description="Submitted supplier onboarding profiles appear here for manual review." />
        ) : (
          <div className="grid gap-6 lg:grid-cols-12">
            <div className="lg:col-span-5 space-y-3">
              {queueQuery.data?.map((s) => (
                <Card
                  key={s.id}
                  onClick={() => setSelectedId(s.id)}
                  className={`p-4 cursor-pointer transition-colors ${
                    selectedId === s.id ? "border-[#6685F0] bg-[#F0F5FF]" : "hover:bg-slate-50"
                  }`}
                >
                  <div className="flex items-center justify-between">
                    <span className="font-semibold text-[#172033]">{s.legalName}</span>
                    <Badge tone={s.onboardingStatus === "APPROVED" ? "sage" : s.onboardingStatus === "REJECTED" ? "rose" : "peach"}>
                      {s.onboardingStatus}
                    </Badge>
                  </div>
                  <p className="text-xs text-[#64748B] mt-1">
                    {s.primaryCityName} • GSTIN: {s.gstin ?? "—"} • {s.contactEmail}
                  </p>
                </Card>
              ))}
            </div>

            <div className="lg:col-span-7">
              {!selectedId ? (
                <Card className="p-8 text-center text-sm text-[#64748B]">
                  Select a supplier application on the left to review documents and record a decision.
                </Card>
              ) : detailQuery.isLoading ? (
                <Skeleton className="h-96 w-full" />
              ) : detailQuery.data ? (
                <Card className="p-6 space-y-5">
                  <div className="flex items-center justify-between">
                    <div>
                      <h2 className="font-display text-xl font-bold text-[#172033]">{detailQuery.data.profile.legalName}</h2>
                      <p className="text-xs text-[#64748B]">
                        GSTIN: {detailQuery.data.profile.gstin ?? "—"} • PAN: {detailQuery.data.profile.pan ?? "—"}
                      </p>
                    </div>
                    {detailQuery.data.profile.onboardingStatus === "SUBMITTED" && (
                      <Button size="sm" variant="outline" onClick={() => claimMutation.mutate(detailQuery.data!.profile.id)}>
                        Claim Review
                      </Button>
                    )}
                  </div>

                  <div className="space-y-2">
                    <h3 className="text-sm font-semibold text-[#172033]">Uploaded Documents</h3>
                    {detailQuery.data.documents.map((d) => (
                      <div key={d.id} className="rounded-xl bg-[#F8FAFC] p-3 flex items-center justify-between text-xs">
                        <span><strong>{d.documentType}</strong> — {d.originalFilename}</span>
                        <a href={`/api/v1/documents/${d.fileId}/download`} className="font-medium text-[#6685F0] hover:underline">
                          Download File
                        </a>
                      </div>
                    ))}
                  </div>

                  <div className="space-y-2 border-t border-slate-100 pt-4">
                    <h3 className="text-sm font-semibold text-[#172033]">Reviewer Checklist</h3>
                    <div className="grid grid-cols-2 gap-2 text-xs">
                      {Object.entries(checklist).map(([k, val]) => (
                        <label key={k} className="flex items-center gap-2">
                          <input
                            type="checkbox"
                            checked={val}
                            onChange={(e) => setChecklist((c) => ({ ...c, [k]: e.target.checked }))}
                          />
                          <span>{k}</span>
                        </label>
                      ))}
                    </div>
                  </div>

                  <div>
                    <Label htmlFor="rev-comments">Reviewer Comments</Label>
                    <Input
                      id="rev-comments"
                      placeholder="Verification notes or requested corrections"
                      value={comments}
                      onChange={(e) => setComments(e.target.value)}
                    />
                  </div>

                  <div className="flex flex-wrap gap-2">
                    <Button
                      onClick={() => decisionMutation.mutate({ id: detailQuery.data!.profile.id, decision: "APPROVE" })}
                      loading={decisionMutation.isPending}
                    >
                      Approve Supplier
                    </Button>
                    <Button
                      variant="outline"
                      onClick={() => decisionMutation.mutate({ id: detailQuery.data!.profile.id, decision: "REQUEST_CORRECTIONS" })}
                    >
                      Request Corrections
                    </Button>
                    <Button
                      variant="danger"
                      onClick={() => decisionMutation.mutate({ id: detailQuery.data!.profile.id, decision: "REJECT" })}
                    >
                      Reject
                    </Button>
                  </div>
                </Card>
              ) : null}
            </div>
          </div>
        )}
      </div>
    </EnterpriseShell>
  );
}
