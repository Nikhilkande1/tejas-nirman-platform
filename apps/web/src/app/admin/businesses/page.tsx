"use client";

import React, { useState } from "react";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { CheckCircle2, ShieldAlert, XCircle } from "lucide-react";
import type { BusinessProfileView } from "@tejas-nirman/contracts";
import { Alert, Badge, Button, Card, Input } from "@tejas-nirman/ui";
import { EnterpriseShell } from "@/components/AppShell";
import { ApiClientError, apiRequest } from "@/lib/api-client";
import { useAuth } from "@/lib/auth-provider";

export default function AdminBusinessVerificationPage() {
  const { user } = useAuth();
  const queryClient = useQueryClient();
  const isAdmin = Boolean(
    user?.platformRoles?.some((r) => r === "PLATFORM_ADMIN" || r === "SUPPLIER_REVIEWER")
  );

  const [notesById, setNotesById] = useState<Record<string, string>>({});
  const [msg, setMsg] = useState<string | null>(null);
  const [err, setErr] = useState<string | null>(null);

  const listQuery = useQuery({
    queryKey: ["admin", "businesses"],
    enabled: isAdmin,
    queryFn: async () => (await apiRequest<BusinessProfileView[]>("/admin/businesses")).data
  });

  const reviewMutation = useMutation({
    mutationFn: async ({
      id,
      verificationStatus
    }: {
      id: string;
      verificationStatus: string;
    }) =>
      (
        await apiRequest<BusinessProfileView>(`/admin/businesses/${id}/review`, {
          method: "POST",
          body: JSON.stringify({
            verificationStatus,
            reviewerNotes: notesById[id] ?? `Reviewed as ${verificationStatus}`
          })
        })
      ).data,
    onSuccess: async (updated) => {
      setErr(null);
      setMsg(`Updated "${updated.businessName}" to ${updated.verificationStatus}.`);
      await queryClient.invalidateQueries({ queryKey: ["admin", "businesses"] });
    },
    onError: (e) => {
      setErr(e instanceof ApiClientError ? e.message : "Failed to apply review status.");
    }
  });

  const businesses = listQuery.data ?? [];

  return (
    <EnterpriseShell>
      <div className="space-y-6">
        <div>
          <h1 className="font-display text-2xl font-bold text-[#21281D]">
            Business Network Manual Verification Queue
          </h1>
          <p className="text-sm text-[#5C6556] mt-1">
            Platform administration review queue governing public visibility across all 11 business network categories
          </p>
        </div>

        {!isAdmin ? (
          <Alert tone="error">
            Only Platform Administration (<code>PLATFORM_ADMIN</code>) can review or approve business network listings.
          </Alert>
        ) : (
          <div className="space-y-4">
            {err && <Alert tone="error">{err}</Alert>}
            {msg && <Alert tone="success">{msg}</Alert>}

            {listQuery.isLoading ? (
              <Card className="p-8 text-sm text-[#5C6556]">Loading applications...</Card>
            ) : (
              <div className="space-y-3">
                {businesses.map((biz) => (
                  <Card key={biz.id} className="p-5 space-y-3">
                    <div className="flex flex-wrap items-center justify-between gap-2">
                      <div>
                        <div className="flex items-center gap-2">
                          <h2 className="font-display text-base font-bold text-[#21281D]">
                            {biz.businessName}
                          </h2>
                          <Badge tone="sky">{biz.categoryName}</Badge>
                          {biz.demo && <Badge>DEMO</Badge>}
                        </div>
                        <p className="text-xs text-[#5C6556] mt-1">
                          {biz.contactName} ({biz.contactEmail}) · {biz.cityName} · Reg:{" "}
                          {biz.registrationNumber ?? "N/A"} · {biz.documents.length} doc(s) attached
                        </p>
                      </div>
                      <Badge tone={biz.verificationStatus === "APPROVED" ? "sage" : "peach"}>
                        {biz.verificationStatus}
                      </Badge>
                    </div>

                    <div className="flex flex-wrap items-center gap-2 pt-2 border-t border-slate-100">
                      <Input
                        placeholder="Reviewer checklist notes..."
                        value={notesById[biz.id] ?? biz.reviewerNotes ?? ""}
                        onChange={(e) =>
                          setNotesById((prev) => ({ ...prev, [biz.id]: e.target.value }))
                        }
                        className="max-w-md"
                      />
                      <Button
                        size="sm"
                        variant="secondary"
                        disabled={reviewMutation.isPending}
                        onClick={() =>
                          reviewMutation.mutate({ id: biz.id, verificationStatus: "UNDER_REVIEW" })
                        }
                      >
                        Under Review
                      </Button>
                      <Button
                        size="sm"
                        variant="secondary"
                        disabled={reviewMutation.isPending}
                        onClick={() =>
                          reviewMutation.mutate({
                            id: biz.id,
                            verificationStatus: "CORRECTION_REQUIRED"
                          })
                        }
                      >
                        <ShieldAlert className="h-3.5 w-3.5 mr-1" />
                        Request Corrections
                      </Button>
                      <Button
                        size="sm"
                        disabled={reviewMutation.isPending}
                        onClick={() =>
                          reviewMutation.mutate({ id: biz.id, verificationStatus: "APPROVED" })
                        }
                      >
                        <CheckCircle2 className="h-3.5 w-3.5 mr-1" />
                        Approve
                      </Button>
                      <Button
                        size="sm"
                        variant="ghost"
                        disabled={reviewMutation.isPending}
                        onClick={() =>
                          reviewMutation.mutate({ id: biz.id, verificationStatus: "REJECTED" })
                        }
                      >
                        <XCircle className="h-3.5 w-3.5 mr-1 text-rose-600" />
                        Reject
                      </Button>
                    </div>
                  </Card>
                ))}
              </div>
            )}
          </div>
        )}
      </div>
    </EnterpriseShell>
  );
}
