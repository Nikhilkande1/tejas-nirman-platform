"use client";

import React, { useState } from "react";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { Inbox, Mail, MapPin, Phone } from "lucide-react";
import type { EnquiryView } from "@tejas-nirman/contracts";
import { Alert, Badge, Button, Card, EmptyState, Input, Select, Skeleton } from "@tejas-nirman/ui";
import { EnterpriseShell } from "@/components/AppShell";
import { CONTACT_DETAILS } from "@/components/EnquiryAndContactSection";
import { ApiClientError, apiRequest } from "@/lib/api-client";
import { useAuth } from "@/lib/auth-provider";

const STATUS_TONE: Record<string, "sky" | "peach" | "sage" | "lavender"> = {
  NEW: "sky",
  IN_PROGRESS: "peach",
  CONTACTED: "lavender",
  CLOSED: "sage"
};

export default function EnquiriesInboxPage() {
  const { user, hasPermission } = useAuth();
  const orgId = user?.activeOrganizationId;
  const queryClient = useQueryClient();
  const canUpdate = hasPermission("org:update");

  const [statusFilter, setStatusFilter] = useState("ALL");
  const [notesDraft, setNotesDraft] = useState<Record<string, string>>({});
  const [msg, setMsg] = useState<string | null>(null);
  const [err, setErr] = useState<string | null>(null);

  const enquiriesQuery = useQuery({
    queryKey: ["org", orgId, "enquiries"],
    enabled: Boolean(orgId),
    queryFn: async () => (await apiRequest<EnquiryView[]>(`/orgs/${orgId}/enquiries`)).data
  });

  const updateMutation = useMutation({
    mutationFn: async (params: { id: string; status: string; followUpNotes?: string }) =>
      (await apiRequest<EnquiryView>(`/orgs/${orgId}/enquiries/${params.id}`, {
        method: "PATCH",
        body: JSON.stringify({ status: params.status, followUpNotes: params.followUpNotes ?? "" })
      })).data,
    onSuccess: async (updated) => {
      setErr(null);
      setMsg(`Updated ${updated.referenceCode} to ${updated.status}.`);
      await queryClient.invalidateQueries({ queryKey: ["org", orgId, "enquiries"] });
    },
    onError: (e) => {
      setMsg(null);
      setErr(e instanceof ApiClientError ? e.message : "Failed to update enquiry.");
    }
  });

  const filtered = (enquiriesQuery.data ?? []).filter(
    (e) => statusFilter === "ALL" || e.status === statusFilter
  );

  return (
    <EnterpriseShell>
      <div className="space-y-6">
        <div className="flex flex-wrap items-center justify-between gap-4">
          <div>
            <h1 className="font-display text-2xl font-bold text-[#172033]">
              Customer Requirements & Enquiries
            </h1>
            <p className="text-sm text-[#64748B] mt-1">
              Incoming B2B procurement, 3D design consultation, and supplier partnership leads persisted in PostgreSQL.
            </p>
          </div>
          <Select value={statusFilter} onChange={(e) => setStatusFilter(e.target.value)} className="w-48">
            <option value="ALL">All Statuses</option>
            <option value="NEW">New</option>
            <option value="IN_PROGRESS">In Progress</option>
            <option value="CONTACTED">Contacted</option>
            <option value="CLOSED">Closed</option>
          </Select>
        </div>

        <Card tone="sky" className="p-4 flex flex-wrap items-center justify-between gap-4 text-xs text-[#334155]">
          <div>
            <strong className="text-[#172033]">{CONTACT_DETAILS.companyLegalName}</strong> — {CONTACT_DETAILS.hqAddress}
          </div>
          <div className="flex flex-wrap items-center gap-4">
            <span className="inline-flex items-center gap-1"><Phone className="h-3.5 w-3.5 text-[#6685F0]" /> {CONTACT_DETAILS.phone}</span>
            <span className="inline-flex items-center gap-1"><Mail className="h-3.5 w-3.5 text-[#6685F0]" /> {CONTACT_DETAILS.salesEmail}</span>
          </div>
        </Card>

        {msg && <Alert tone="success">{msg}</Alert>}
        {err && <Alert tone="error">{err}</Alert>}

        {enquiriesQuery.isLoading ? (
          <div className="space-y-3">
            <Skeleton className="h-28" />
            <Skeleton className="h-28" />
          </div>
        ) : filtered.length === 0 ? (
          <EmptyState
            icon={<Inbox className="h-6 w-6 text-[#6685F0]" />}
            title="No enquiries match this filter"
            description="Submit a test requirement on the public Requirements & Contact page to see live tracking here."
          />
        ) : (
          <div className="space-y-4">
            {filtered.map((enq) => (
              <Card key={enq.id} className="p-5 space-y-3">
                <div className="flex flex-wrap items-start justify-between gap-3">
                  <div>
                    <div className="flex flex-wrap items-center gap-2">
                      <span className="font-mono text-xs font-semibold text-[#6685F0]">
                        {enq.referenceCode}
                      </span>
                      <h2 className="font-display text-base font-bold text-[#172033]">
                        {enq.fullName}
                        {enq.companyName ? ` (${enq.companyName})` : ""}
                      </h2>
                      <Badge tone={STATUS_TONE[enq.status] ?? "sky"}>{enq.status}</Badge>
                      <Badge tone="lavender">{enq.enquiryType.replace(/_/g, " ")}</Badge>
                    </div>
                    <div className="mt-1 flex flex-wrap items-center gap-3 text-xs text-[#64748B]">
                      <span className="inline-flex items-center gap-1"><MapPin className="h-3 w-3" /> {enq.cityName}</span>
                      <span>{enq.email}</span>
                      <span>{enq.phone}</span>
                      {enq.plotSizeSqft && <span>Scale: {enq.plotSizeSqft}</span>}
                      {enq.budgetRange && <span>Budget: {enq.budgetRange}</span>}
                    </div>
                  </div>
                  <span className="text-[11px] text-[#94A3B8]">
                    {new Date(enq.createdAt).toLocaleString()}
                  </span>
                </div>

                <p className="rounded-xl bg-[#F8FAFC] p-3 text-sm text-[#172033]">
                  {enq.requirementsText}
                </p>

                {canUpdate && (
                  <div className="flex flex-wrap items-center gap-2 pt-1">
                    <Input
                      className="flex-1 min-w-[220px]"
                      placeholder="Follow-up notes..."
                      value={notesDraft[enq.id] ?? enq.followUpNotes ?? ""}
                      onChange={(e) =>
                        setNotesDraft((prev) => ({ ...prev, [enq.id]: e.target.value }))
                      }
                    />
                    {(["NEW", "IN_PROGRESS", "CONTACTED", "CLOSED"] as const).map((st) => (
                      <Button
                        key={st}
                        size="sm"
                        variant={enq.status === st ? "primary" : "outline"}
                        disabled={updateMutation.isPending}
                        onClick={() =>
                          updateMutation.mutate({
                            id: enq.id,
                            status: st,
                            followUpNotes: notesDraft[enq.id] ?? enq.followUpNotes ?? ""
                          })
                        }
                      >
                        {st.replace("_", " ")}
                      </Button>
                    ))}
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
