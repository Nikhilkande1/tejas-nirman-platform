"use client";

import React, { useState } from "react";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import {
  CheckCircle2,
  ClipboardList,
  Landmark,
  MapPin,
  ShieldCheck,
  UserCheck
} from "lucide-react";
import type { FinanceDashboardView, LoanEnquiryView } from "@tejas-nirman/contracts";
import { Alert, Badge, Button, Card, Input, Label, Select } from "@tejas-nirman/ui";
import { EnterpriseShell } from "@/components/AppShell";
import { ApiClientError, apiRequest } from "@/lib/api-client";
import { useAuth } from "@/lib/auth-provider";

const STATUS_OPTIONS = [
  "SUBMITTED",
  "UNDER_REVIEW",
  "DOCUMENTS_REQUESTED",
  "REFERRED_TO_PARTNER",
  "PARTNER_CONTACTED",
  "APPLICATION_IN_PROGRESS",
  "CLOSED"
];

export default function FinancePartnerPortalPage() {
  const { user, hasPermission } = useAuth();
  const queryClient = useQueryClient();
  const orgId = user?.activeOrganizationId;
  const canRead =
    Boolean(user?.platformRoles?.includes("PLATFORM_ADMIN")) || hasPermission("finance:read");
  const canManage =
    Boolean(user?.platformRoles?.includes("PLATFORM_ADMIN")) || hasPermission("finance:manage");

  const [selectedEnquiry, setSelectedEnquiry] = useState<LoanEnquiryView | null>(null);
  const [nextStatus, setNextStatus] = useState("UNDER_REVIEW");
  const [docsNote, setDocsNote] = useState("");
  const [followUpNotes, setFollowUpNotes] = useState("");
  const [statusMessage, setStatusMessage] = useState<string | null>(null);
  const [actionError, setActionError] = useState<string | null>(null);

  const dashboardQuery = useQuery({
    queryKey: ["finance-partner", "dashboard", orgId],
    enabled: Boolean(user && canRead),
    queryFn: async () =>
      (
        await apiRequest<FinanceDashboardView>(
          `/finance-partner/dashboard${orgId ? `?orgId=${orgId}` : ""}`
        )
      ).data
  });

  const updateMutation = useMutation({
    mutationFn: async () => {
      if (!selectedEnquiry) return;
      return (
        await apiRequest<LoanEnquiryView>(`/finance-partner/enquiries/${selectedEnquiry.id}`, {
          method: "PATCH",
          body: JSON.stringify({
            status: nextStatus,
            requestedDocumentsNote: docsNote,
            partnerFollowUpNotes: followUpNotes,
            note: `Updated by ${user?.email ?? "partner"}`
          })
        })
      ).data;
    },
    onSuccess: async (updated) => {
      setActionError(null);
      setStatusMessage(`Updated enquiry ${updated?.referenceCode} to ${updated?.status}.`);
      if (updated) setSelectedEnquiry(updated);
      await queryClient.invalidateQueries({ queryKey: ["finance-partner", "dashboard", orgId] });
    },
    onError: (e) => {
      setActionError(e instanceof ApiClientError ? e.message : "Failed to update loan enquiry.");
    }
  });

  const assignMutation = useMutation({
    mutationFn: async (enquiryId: string) =>
      (
        await apiRequest<LoanEnquiryView>(`/finance-partner/enquiries/${enquiryId}/assign`, {
          method: "POST",
          body: JSON.stringify({
            assignedToUserId: user?.id ?? null,
            notes: "Claimed by partner relationship manager"
          })
        })
      ).data,
    onSuccess: async (updated) => {
      setActionError(null);
      setStatusMessage(`Assigned enquiry ${updated.referenceCode}.`);
      setSelectedEnquiry(updated);
      await queryClient.invalidateQueries({ queryKey: ["finance-partner", "dashboard", orgId] });
    },
    onError: (e) => {
      setActionError(e instanceof ApiClientError ? e.message : "Failed to assign enquiry.");
    }
  });

  const data = dashboardQuery.data;

  return (
    <EnterpriseShell>
      <div className="space-y-6">
        <div>
          <h1 className="font-display text-2xl font-bold text-[#1E2433]">
            Finance Partner Workbench
          </h1>
          <p className="text-sm text-[#636E85] mt-1">
            Tenant-isolated loan assistance inbox, customer consent verification, document workflow, and audit trail
          </p>
        </div>

        {!canRead ? (
          <Alert tone="error">
            Finance Partner access requires an authorized Finance Partner organization membership with{" "}
            <code>finance:read</code>.
          </Alert>
        ) : dashboardQuery.isLoading ? (
          <Card className="p-8 text-sm text-[#636E85]">Loading partner workspace...</Card>
        ) : dashboardQuery.isError || !data ? (
          <Alert tone="error">
            {dashboardQuery.error instanceof ApiClientError
              ? dashboardQuery.error.message
              : "No finance partner profile linked to this organization."}
          </Alert>
        ) : (
          <div className="space-y-6">
            {/* Partner Profile Summary */}
            <Card tone="sky" className="p-5 flex flex-wrap items-center justify-between gap-4">
              <div className="space-y-1">
                <div className="flex items-center gap-2">
                  <Landmark className="h-5 w-5 text-[#5D7CE6]" />
                  <h2 className="font-display text-lg font-bold text-[#1E2433]">
                    {data.partner.partnerName}
                  </h2>
                  <Badge tone="lavender">{data.partner.verificationStatus}</Badge>
                </div>
                <p className="text-xs text-[#636E85]">
                  {data.partner.institutionCategory} · Cities: {data.partner.serviceableCities} · Reg:{" "}
                  {data.partner.regulatoryRegistrationRef ?? "Pending"}
                </p>
              </div>
              <div className="flex gap-4 text-center">
                <div className="rounded-xl bg-white px-4 py-2">
                  <div className="font-display text-xl font-bold text-[#1E2433]">
                    {data.totalEnquiries}
                  </div>
                  <div className="text-[11px] text-[#636E85]">Total Leads</div>
                </div>
                <div className="rounded-xl bg-white px-4 py-2">
                  <div className="font-display text-xl font-bold text-[#5D7CE6]">
                    {data.activeEnquiries}
                  </div>
                  <div className="text-[11px] text-[#636E85]">Active</div>
                </div>
                <div className="rounded-xl bg-white px-4 py-2">
                  <div className="font-display text-xl font-bold text-emerald-700">
                    {data.closedEnquiries}
                  </div>
                  <div className="text-[11px] text-[#636E85]">Closed</div>
                </div>
              </div>
            </Card>

            {actionError && <Alert tone="error">{actionError}</Alert>}
            {statusMessage && <Alert tone="success">{statusMessage}</Alert>}

            <div className="grid lg:grid-cols-12 gap-6 items-start">
              {/* Consented Enquiry Inbox */}
              <Card className="lg:col-span-7 p-5 space-y-3">
                <div className="flex items-center gap-2">
                  <ClipboardList className="h-5 w-5 text-[#5D7CE6]" />
                  <h3 className="font-display text-base font-bold text-[#1E2433]">
                    Consented Loan Enquiries Inbox
                  </h3>
                </div>
                {data.enquiries.length === 0 ? (
                  <p className="text-sm text-[#636E85]">No assigned customer enquiries yet.</p>
                ) : (
                  <div className="divide-y divide-slate-100">
                    {data.enquiries.map((enq) => (
                      <div
                        key={enq.id}
                        className={`py-3.5 px-3 rounded-xl cursor-pointer transition ${
                          selectedEnquiry?.id === enq.id ? "bg-[#EDF2FD]" : "hover:bg-slate-50"
                        }`}
                        onClick={() => {
                          setSelectedEnquiry(enq);
                          setNextStatus(enq.status);
                          setDocsNote(enq.requestedDocumentsNote ?? "");
                          setFollowUpNotes(enq.partnerFollowUpNotes ?? "");
                        }}
                      >
                        <div className="flex flex-wrap items-center justify-between gap-2">
                          <div className="flex items-center gap-2">
                            <span className="font-mono text-xs font-bold text-[#5D7CE6]">
                              {enq.referenceCode}
                            </span>
                            <span className="font-semibold text-sm text-[#1E2433]">
                              {enq.applicantName}
                            </span>
                            {enq.demo && <Badge>DEMO</Badge>}
                          </div>
                          <Badge tone="sky">{enq.status}</Badge>
                        </div>
                        <div className="text-xs text-[#636E85] mt-1 flex flex-wrap gap-3">
                          <span>{enq.financeCategory.replace(/_/g, " ")}</span>
                          <span>Requested: ₹{enq.requestedLoanAmountInr.toLocaleString("en-IN")}</span>
                          <span className="inline-flex items-center gap-1">
                            <MapPin className="h-3 w-3" /> {enq.propertyLocation}
                          </span>
                        </div>
                        <div className="text-[11px] text-emerald-700 mt-1 flex items-center gap-1">
                          <ShieldCheck className="h-3.5 w-3.5" />
                          Explicit consent verified on {new Date(enq.consentGrantedAt).toLocaleDateString()}
                        </div>
                      </div>
                    ))}
                  </div>
                )}
              </Card>

              {/* Selected Enquiry Review & Workflow */}
              <Card className="lg:col-span-5 p-5 space-y-4">
                {!selectedEnquiry ? (
                  <p className="text-sm text-[#636E85]">
                    Select a consented loan enquiry on the left to review eligibility notes, assign a
                    manager, request documents, or update application progress.
                  </p>
                ) : (
                  <div className="space-y-4">
                    <div className="flex items-start justify-between gap-2">
                      <div>
                        <div className="font-mono text-xs font-bold text-[#5D7CE6]">
                          {selectedEnquiry.referenceCode}
                        </div>
                        <h3 className="font-display text-lg font-bold text-[#1E2433]">
                          {selectedEnquiry.applicantName}
                        </h3>
                        <p className="text-xs text-[#636E85]">
                          {selectedEnquiry.applicantEmail} · {selectedEnquiry.applicantPhone}
                        </p>
                      </div>
                      {canManage && (
                        <Button
                          size="sm"
                          variant="secondary"
                          disabled={assignMutation.isPending}
                          onClick={() => assignMutation.mutate(selectedEnquiry.id)}
                        >
                          <UserCheck className="h-3.5 w-3.5 mr-1" />
                          Claim
                        </Button>
                      )}
                    </div>

                    <div className="rounded-xl bg-[#EEF2FA] p-3 text-xs space-y-1 border border-slate-100">
                      <div>Employment: <strong>{selectedEnquiry.employmentType}</strong></div>
                      <div>Monthly Income Range: <strong>{selectedEnquiry.monthlyIncomeRange}</strong></div>
                      <div>Existing EMI: <strong>{selectedEnquiry.existingEmiRange}</strong></div>
                      <div>
                        Property Value: ₹{selectedEnquiry.estimatedPropertyValueInr.toLocaleString("en-IN")} ·
                        Build Budget: ₹{selectedEnquiry.constructionBudgetInr.toLocaleString("en-IN")}
                      </div>
                    </div>

                    {canManage && (
                      <form
                        onSubmit={(e) => {
                          e.preventDefault();
                          updateMutation.mutate();
                        }}
                        className="space-y-3"
                      >
                        <div>
                          <Label>Workflow Status</Label>
                          <Select value={nextStatus} onChange={(e) => setNextStatus(e.target.value)}>
                            {STATUS_OPTIONS.map((s) => (
                              <option key={s} value={s}>
                                {s.replace(/_/g, " ")}
                              </option>
                            ))}
                          </Select>
                        </div>
                        <div>
                          <Label>Documents Requested Checklist</Label>
                          <Input
                            placeholder="e.g. Sanctioned plan, KYC, 6-mo bank statement"
                            value={docsNote}
                            onChange={(e) => setDocsNote(e.target.value)}
                          />
                        </div>
                        <div>
                          <Label>Follow-up Notes</Label>
                          <textarea
                            rows={2}
                            value={followUpNotes}
                            onChange={(e) => setFollowUpNotes(e.target.value)}
                            className="w-full rounded-xl border border-slate-200 px-3 py-2 text-xs"
                          />
                        </div>
                        <Button type="submit" disabled={updateMutation.isPending} className="w-full">
                          <CheckCircle2 className="h-4 w-4 mr-1.5" />
                          Save Status &amp; Audit Note
                        </Button>
                      </form>
                    )}

                    <div className="border-t border-slate-100 pt-3 space-y-1.5">
                      <div className="text-xs font-semibold text-[#636E85]">Audit Status History</div>
                      {selectedEnquiry.history.map((h) => (
                        <div key={h.id} className="text-[11px] text-[#1E2433]">
                          <strong>{h.toStatus}</strong> · {h.note} ({h.actorEmail})
                        </div>
                      ))}
                    </div>
                  </div>
                )}
              </Card>
            </div>
          </div>
        )}
      </div>
    </EnterpriseShell>
  );
}
