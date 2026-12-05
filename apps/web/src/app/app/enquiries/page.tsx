"use client";

import React, { useEffect, useState } from "react";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { FolderPlus, Inbox, Mail, MapPin, Phone } from "lucide-react";
import type { CitySummary, EnquiryView } from "@tejas-nirman/contracts";
import { Alert, Badge, Button, Card, EmptyState, Input, Label, Select, Skeleton } from "@tejas-nirman/ui";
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
  const canManageProjects = hasPermission("project:manage");

  const [statusFilter, setStatusFilter] = useState("ALL");
  const [notesDraft, setNotesDraft] = useState<Record<string, string>>({});
  const [acceptingId, setAcceptingId] = useState<string | null>(null);
  const [projectCode, setProjectCode] = useState("");
  const [projectName, setProjectName] = useState("");
  const [cityId, setCityId] = useState("");
  const [siteAddress, setSiteAddress] = useState("");
  const [totalBudget, setTotalBudget] = useState("12500000");
  const [msg, setMsg] = useState<string | null>(null);
  const [err, setErr] = useState<string | null>(null);

  const citiesQuery = useQuery({
    queryKey: ["reference", "cities"],
    queryFn: async () => (await apiRequest<CitySummary[]>("/reference/cities")).data
  });

  useEffect(() => {
    if (citiesQuery.data && !cityId) {
      const pilot = citiesQuery.data.find((c) => c.isPilot) ?? citiesQuery.data[0];
      if (pilot) setCityId(pilot.id);
    }
  }, [citiesQuery.data, cityId]);

  const enquiriesQuery = useQuery({
    queryKey: ["org", orgId, "enquiries"],
    enabled: Boolean(orgId),
    queryFn: async () => (await apiRequest<EnquiryView[]>(`/orgs/${orgId}/enquiries`)).data
  });

  const acceptProjectMutation = useMutation({
    mutationFn: async (enquiryId: string) =>
      (await apiRequest<{ enquiry: EnquiryView; project: { code: string; name: string } }>(
        `/orgs/${orgId}/enquiries/${enquiryId}/accept-project`,
        {
          method: "POST",
          body: JSON.stringify({
            cityId,
            projectCode,
            projectName,
            siteAddress,
            totalBudget: Number(totalBudget)
          })
        }
      )).data,
    onSuccess: async (res) => {
      setErr(null);
      setMsg(`Accepted enquiry ${res.enquiry.referenceCode} into project ${res.project.code} (${res.project.name}).`);
      setAcceptingId(null);
      setProjectCode("");
      setProjectName("");
      setSiteAddress("");
      await queryClient.invalidateQueries({ queryKey: ["org", orgId, "enquiries"] });
      await queryClient.invalidateQueries({ queryKey: ["org", orgId, "projects"] });
    },
    onError: (e) => {
      setMsg(null);
      setErr(e instanceof ApiClientError ? e.message : "Failed to accept enquiry into project.");
    }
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
                    {canManageProjects && !enq.linkedProjectId && (
                      <Button
                        size="sm"
                        variant="outline"
                        onClick={() => {
                          if (acceptingId === enq.id) {
                            setAcceptingId(null);
                          } else {
                            setAcceptingId(enq.id);
                            setProjectCode(`PRJ-${enq.referenceCode.slice(-4)}`);
                            setProjectName(`${enq.fullName} Construction Project`);
                            setSiteAddress(`${enq.cityName} Residential Site`);
                          }
                        }}
                      >
                        <FolderPlus className="h-3.5 w-3.5" />
                        Accept & Create Project
                      </Button>
                    )}
                    {enq.linkedProjectId && (
                      <Badge tone="sage">Linked to Project</Badge>
                    )}
                  </div>
                )}

                {acceptingId === enq.id && canManageProjects && (
                  <div className="mt-3 rounded-2xl border border-[#DCE6FF] bg-[#F5F8FF] p-4 space-y-3">
                    <h3 className="font-display text-sm font-bold text-[#172033]">
                      Initialize Customer-Linked Project from {enq.referenceCode}
                    </h3>
                    <div className="grid gap-3 sm:grid-cols-2">
                      <div>
                        <Label htmlFor={`pcode-${enq.id}`} required>Project Code</Label>
                        <Input
                          id={`pcode-${enq.id}`}
                          value={projectCode}
                          onChange={(e) => setProjectCode(e.target.value)}
                        />
                      </div>
                      <div>
                        <Label htmlFor={`pname-${enq.id}`} required>Project Name</Label>
                        <Input
                          id={`pname-${enq.id}`}
                          value={projectName}
                          onChange={(e) => setProjectName(e.target.value)}
                        />
                      </div>
                      <div>
                        <Label htmlFor={`pcity-${enq.id}`} required>City</Label>
                        <Select id={`pcity-${enq.id}`} value={cityId} onChange={(e) => setCityId(e.target.value)}>
                          {(citiesQuery.data ?? []).map((c) => (
                            <option key={c.id} value={c.id}>{c.name}</option>
                          ))}
                        </Select>
                      </div>
                      <div>
                        <Label htmlFor={`pbud-${enq.id}`} required>Total Budget (INR)</Label>
                        <Input
                          id={`pbud-${enq.id}`}
                          type="number"
                          value={totalBudget}
                          onChange={(e) => setTotalBudget(e.target.value)}
                        />
                      </div>
                      <div className="sm:col-span-2">
                        <Label htmlFor={`paddr-${enq.id}`} required>Site Address</Label>
                        <Input
                          id={`paddr-${enq.id}`}
                          value={siteAddress}
                          onChange={(e) => setSiteAddress(e.target.value)}
                        />
                      </div>
                    </div>
                    <div className="flex flex-wrap gap-2">
                      <Button
                        size="sm"
                        loading={acceptProjectMutation.isPending}
                        onClick={() => acceptProjectMutation.mutate(enq.id)}
                      >
                        Confirm & Create Project
                      </Button>
                      <Button size="sm" variant="outline" onClick={() => setAcceptingId(null)}>
                        Cancel
                      </Button>
                    </div>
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
