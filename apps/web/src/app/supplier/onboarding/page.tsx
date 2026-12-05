"use client";

import React, { useEffect, useState } from "react";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import type { CitySummary, DocumentSummary, SupplierDetailView } from "@tejas-nirman/contracts";
import { Alert, Badge, Button, Card, EmptyState, Input, Label, Select, Skeleton } from "@tejas-nirman/ui";
import { ClipboardCheck, FileUp, Send } from "lucide-react";
import { EnterpriseShell } from "@/components/AppShell";
import { ApiClientError, apiRequest, uploadMultipart } from "@/lib/api-client";
import { useAuth } from "@/lib/auth-provider";

const DOC_TYPES = [
  "GST_CERTIFICATE",
  "PAN_CARD",
  "INCORPORATION_CERT",
  "BANK_PROOF",
  "TRADE_LICENSE"
] as const;

export default function SupplierOnboardingPage() {
  const { user } = useAuth();
  const orgId = user?.activeOrganizationId;
  const queryClient = useQueryClient();

  const [legalName, setLegalName] = useState("");
  const [tradeName, setTradeName] = useState("");
  const [gstin, setGstin] = useState("");
  const [pan, setPan] = useState("");
  const [primaryCityId, setPrimaryCityId] = useState("");
  const [contactEmail, setContactEmail] = useState("");
  const [contactPhone, setContactPhone] = useState("");
  const [description, setDescription] = useState("");
  const [docType, setDocType] = useState<(typeof DOC_TYPES)[number]>("GST_CERTIFICATE");
  const [selectedFile, setSelectedFile] = useState<File | null>(null);
  const [summaryNotes, setSummaryNotes] = useState("");
  const [statusMsg, setStatusMsg] = useState<string | null>(null);
  const [errorMsg, setErrorMsg] = useState<string | null>(null);

  const citiesQuery = useQuery({
    queryKey: ["reference", "cities"],
    queryFn: async () => (await apiRequest<CitySummary[]>("/reference/cities")).data
  });

  const profileQuery = useQuery({
    queryKey: ["supplier", orgId, "profile"],
    enabled: Boolean(orgId),
    queryFn: async () => {
      try {
        return (await apiRequest<SupplierDetailView>(`/supplier/profile?orgId=${orgId}`)).data;
      } catch (err) {
        if (err instanceof ApiClientError && err.status === 404) return null;
        throw err;
      }
    }
  });

  useEffect(() => {
    const p = profileQuery.data?.profile;
    if (p) {
      setLegalName(p.legalName);
      setTradeName(p.tradeName ?? "");
      setGstin(p.gstin ?? "");
      setPan(p.pan ?? "");
      setPrimaryCityId(p.primaryCityId);
      setContactEmail(p.contactEmail);
      setContactPhone(p.contactPhone ?? "");
      setDescription(p.description ?? "");
    } else if (citiesQuery.data && !primaryCityId) {
      const pilot = citiesQuery.data.find((c) => c.isPilot) ?? citiesQuery.data[0];
      if (pilot) setPrimaryCityId(pilot.id);
      if (user) {
        setLegalName(user.activeOrganization?.organizationName ?? "");
        setContactEmail(user.email);
      }
    }
  }, [profileQuery.data, citiesQuery.data, primaryCityId, user]);

  const saveDraftMutation = useMutation({
    mutationFn: async () =>
      (await apiRequest<SupplierDetailView>(`/supplier/profile?orgId=${orgId}`, {
        method: "PUT",
        body: JSON.stringify({
          legalName,
          tradeName,
          gstin,
          pan,
          primaryCityId,
          contactEmail,
          contactPhone,
          description
        })
      })).data,
    onSuccess: async (saved) => {
      setErrorMsg(null);
      setStatusMsg("Supplier profile draft saved.");
      queryClient.setQueryData(["supplier", orgId, "profile"], saved);
    },
    onError: (err) => {
      setStatusMsg(null);
      setErrorMsg(err instanceof ApiClientError ? err.message : "Failed to save supplier draft.");
    }
  });

  const uploadDocMutation = useMutation({
    mutationFn: async () => {
      if (!selectedFile) throw new Error("Choose a PDF or image file first");
      const fd = new FormData();
      fd.append("file", selectedFile);
      fd.append("organizationId", orgId ?? "");
      fd.append("visibility", "SUPPLIER_ONBOARDING");
      const uploaded = await uploadMultipart<DocumentSummary>("/documents", fd);
      await apiRequest(`/supplier/documents?orgId=${orgId}`, {
        method: "POST",
        body: JSON.stringify({ documentType: docType, fileId: uploaded.data.id })
      });
    },
    onSuccess: async () => {
      setErrorMsg(null);
      setSelectedFile(null);
      setStatusMsg("Verification document uploaded and attached.");
      await queryClient.invalidateQueries({ queryKey: ["supplier", orgId, "profile"] });
    },
    onError: (err) => {
      setStatusMsg(null);
      setErrorMsg(err instanceof Error ? err.message : "Document upload failed.");
    }
  });

  const submitMutation = useMutation({
    mutationFn: async () =>
      (await apiRequest<SupplierDetailView>(`/supplier/submit?orgId=${orgId}`, {
        method: "POST",
        body: JSON.stringify({ summaryNotes })
      })).data,
    onSuccess: (updated) => {
      setErrorMsg(null);
      setStatusMsg("Supplier application submitted for manual platform review.");
      queryClient.setQueryData(["supplier", orgId, "profile"], updated);
    },
    onError: (err) => {
      setStatusMsg(null);
      setErrorMsg(err instanceof ApiClientError ? err.message : "Submission failed.");
    }
  });

  const detail = profileQuery.data;
  const status = detail?.profile.onboardingStatus ?? "NOT_STARTED";

  return (
    <EnterpriseShell>
      <div className="space-y-8">
        <div className="flex flex-wrap items-center justify-between gap-4">
          <div>
            <div className="flex items-center gap-2 mb-1">
              <Badge tone={status === "APPROVED" ? "sage" : status === "REJECTED" ? "rose" : "peach"}>
                Status: {status}
              </Badge>
            </div>
            <h1 className="font-display text-3xl font-bold text-[#172033]">Manual Supplier Onboarding</h1>
            <p className="text-sm text-[#64748B]">
              Complete KYC profile, upload supporting documents, and submit for manual verification before publishing products or quoting RFQs.
            </p>
          </div>
        </div>

        {errorMsg && <Alert tone="error">{errorMsg}</Alert>}
        {statusMsg && <Alert tone="success">{statusMsg}</Alert>}
        {status === "CORRECTIONS_REQUIRED" && (
          <Alert tone="warning" title="Corrections Requested by Reviewer">
            Review the feedback below, update your profile or upload corrected documents, and resubmit your application.
          </Alert>
        )}

        {profileQuery.isLoading ? (
          <Skeleton className="h-80 w-full" />
        ) : (
          <div className="grid gap-6 lg:grid-cols-12">
            <Card className="lg:col-span-7 p-6 space-y-4">
              <h2 className="font-display text-lg font-bold text-[#172033]">1. Business & Compliance Profile</h2>
              <div className="grid gap-4 sm:grid-cols-2">
                <div className="sm:col-span-2">
                  <Label htmlFor="sup-legal" required>Legal Entity Name</Label>
                  <Input id="sup-legal" value={legalName} onChange={(e) => setLegalName(e.target.value)} />
                </div>
                <div>
                  <Label htmlFor="sup-trade">Trade Name</Label>
                  <Input id="sup-trade" value={tradeName} onChange={(e) => setTradeName(e.target.value)} />
                </div>
                <div>
                  <Label htmlFor="sup-city" required>Primary City</Label>
                  <Select id="sup-city" value={primaryCityId} onChange={(e) => setPrimaryCityId(e.target.value)}>
                    {citiesQuery.data?.map((c) => (
                      <option key={c.id} value={c.id}>{c.name}, {c.stateCode}</option>
                    ))}
                  </Select>
                </div>
                <div>
                  <Label htmlFor="sup-gstin">GSTIN</Label>
                  <Input id="sup-gstin" placeholder="36AAACA9999F1Z5" value={gstin} onChange={(e) => setGstin(e.target.value)} />
                </div>
                <div>
                  <Label htmlFor="sup-pan">PAN</Label>
                  <Input id="sup-pan" placeholder="AAACA9999F" value={pan} onChange={(e) => setPan(e.target.value)} />
                </div>
                <div>
                  <Label htmlFor="sup-email" required>Contact Email</Label>
                  <Input id="sup-email" type="email" value={contactEmail} onChange={(e) => setContactEmail(e.target.value)} />
                </div>
                <div>
                  <Label htmlFor="sup-phone">Contact Phone</Label>
                  <Input id="sup-phone" value={contactPhone} onChange={(e) => setContactPhone(e.target.value)} />
                </div>
                <div className="sm:col-span-2">
                  <Label htmlFor="sup-desc">Capabilities & Materials Supplied</Label>
                  <Input id="sup-desc" value={description} onChange={(e) => setDescription(e.target.value)} />
                </div>
              </div>
              <Button onClick={() => saveDraftMutation.mutate()} loading={saveDraftMutation.isPending}>
                Save Profile Draft
              </Button>
            </Card>

            <div className="lg:col-span-5 space-y-6">
              <Card tone="lavender" className="p-6 space-y-4">
                <h2 className="font-display text-lg font-bold text-[#172033]">2. Upload Verification Documents</h2>
                <div>
                  <Label htmlFor="doc-type">Document Type</Label>
                  <Select id="doc-type" value={docType} onChange={(e) => setDocType(e.target.value as (typeof DOC_TYPES)[number])}>
                    {DOC_TYPES.map((t) => (
                      <option key={t} value={t}>{t.replace(/_/g, " ")}</option>
                    ))}
                  </Select>
                </div>
                <div>
                  <Label htmlFor="doc-file">File (PDF, PNG, JPEG, WEBP — max 10MB)</Label>
                  <input
                    id="doc-file"
                    type="file"
                    accept=".pdf,.png,.jpg,.jpeg,.webp"
                    onChange={(e) => setSelectedFile(e.target.files?.[0] ?? null)}
                    className="block w-full text-xs text-[#64748B] file:mr-3 file:rounded-xl file:border-0 file:bg-white file:px-3 file:py-2 file:font-semibold file:text-[#172033]"
                  />
                </div>
                <Button
                  variant="secondary"
                  disabled={!detail || !selectedFile}
                  loading={uploadDocMutation.isPending}
                  onClick={() => uploadDocMutation.mutate()}
                >
                  <FileUp className="h-4 w-4" />
                  Upload & Attach Document
                </Button>

                {detail && detail.documents.length > 0 && (
                  <ul className="space-y-2 pt-2 border-t border-purple-200/60">
                    {detail.documents.map((doc) => (
                      <li key={doc.id} className="rounded-xl bg-white p-3 text-xs space-y-1">
                        <div className="flex items-center justify-between">
                          <span className="font-semibold text-[#172033]">{doc.documentType}</span>
                          <Badge tone="sky">{doc.verificationStatus}</Badge>
                        </div>
                        <div className="flex items-center justify-between text-[#64748B]">
                          <span className="truncate">{doc.originalFilename}</span>
                          <a
                            href={`/api/v1/documents/${doc.fileId}/download`}
                            className="text-[#6685F0] font-medium hover:underline shrink-0 ml-2"
                          >
                            Download
                          </a>
                        </div>
                        {doc.reviewerNote && <p className="text-rose-700">{doc.reviewerNote}</p>}
                      </li>
                    ))}
                  </ul>
                )}
              </Card>

              {detail && (status === "DRAFT" || status === "CORRECTIONS_REQUIRED") && (
                <Card tone="sage" className="p-6 space-y-3">
                  <h2 className="font-display text-lg font-bold text-[#172033]">3. Submit for Review</h2>
                  <Input
                    placeholder="Submission notes for reviewer (optional)"
                    value={summaryNotes}
                    onChange={(e) => setSummaryNotes(e.target.value)}
                  />
                  <Button className="w-full" onClick={() => submitMutation.mutate()} loading={submitMutation.isPending}>
                    <Send className="h-4 w-4" />
                    Submit Application for Manual Approval
                  </Button>
                </Card>
              )}
            </div>
          </div>
        )}

        <div className="space-y-3">
          <h2 className="font-display text-xl font-bold text-[#172033]">Decision & Review History</h2>
          {!detail || detail.reviews.length === 0 ? (
            <EmptyState
              icon={<ClipboardCheck className="h-6 w-6" />}
              title="No reviewer decisions yet"
              description="Platform reviewer checklists and decisions will appear here once evaluated."
            />
          ) : (
            <div className="space-y-3">
              {detail.reviews.map((rev) => (
                <Card key={rev.id} className="p-4 space-y-1.5 text-sm">
                  <div className="flex items-center justify-between">
                    <Badge tone={rev.decision === "APPROVE" ? "sage" : rev.decision === "REJECT" ? "rose" : "peach"}>
                      {rev.decision}
                    </Badge>
                    <span className="text-xs text-[#64748B]">
                      {rev.reviewerEmail} • {new Date(rev.decidedAt).toLocaleString()}
                    </span>
                  </div>
                  {rev.comments && <p className="text-[#172033]">{rev.comments}</p>}
                </Card>
              ))}
            </div>
          )}
        </div>
      </div>
    </EnterpriseShell>
  );
}
