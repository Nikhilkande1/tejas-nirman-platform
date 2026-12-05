"use client";

import React, { useState } from "react";
import Link from "next/link";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import type {
  CustomerProjectProgressView,
  EnquiryView,
  PaymentOrderView
} from "@tejas-nirman/contracts";
import {
  Alert,
  Badge,
  Button,
  Card,
  EmptyState,
  Input,
  Label,
  Select,
  Skeleton
} from "@tejas-nirman/ui";
import { Building2, FolderKanban, Inbox, Landmark, Send } from "lucide-react";
import { EnterpriseShell } from "@/components/AppShell";
import { ApiClientError, apiRequest } from "@/lib/api-client";
import { useAuth } from "@/lib/auth-provider";

const STATUS_TONE: Record<string, "sky" | "peach" | "sage" | "lavender" | "rose"> = {
  NEW: "sky",
  IN_PROGRESS: "peach",
  CONTACTED: "lavender",
  CLOSED: "sage",
  ACTIVE: "sage",
  SUCCEEDED: "sage",
  PENDING: "sky",
  FAILED: "rose",
  REFUNDED: "lavender",
  GATEWAY_UNAVAILABLE: "peach"
};

export default function CustomerPortalPage() {
  const { user } = useAuth();
  const queryClient = useQueryClient();

  const [phone, setPhone] = useState(user?.phone ?? "");
  const [cityName, setCityName] = useState("Hyderabad");
  const [enquiryType, setEnquiryType] = useState("CONSTRUCTION_EXECUTION");
  const [plotSizeSqft, setPlotSizeSqft] = useState("2400 sq ft (40x60)");
  const [budgetRange, setBudgetRange] = useState("INR 1.2 Cr - 1.5 Cr");
  const [requirementsText, setRequirementsText] = useState("");
  const [msg, setMsg] = useState<string | null>(null);
  const [err, setErr] = useState<string | null>(null);

  const enquiriesQuery = useQuery({
    queryKey: ["my", "enquiries"],
    queryFn: async () => (await apiRequest<EnquiryView[]>("/my/enquiries")).data
  });

  const projectsQuery = useQuery({
    queryKey: ["my", "projects"],
    queryFn: async () => (await apiRequest<CustomerProjectProgressView[]>("/my/projects")).data
  });

  const paymentsQuery = useQuery({
    queryKey: ["my", "payments"],
    queryFn: async () => (await apiRequest<PaymentOrderView[]>("/my/payments")).data
  });

  const submitMutation = useMutation({
    mutationFn: async () =>
      (await apiRequest<EnquiryView>("/my/enquiries", {
        method: "POST",
        body: JSON.stringify({
          fullName: user?.fullName ?? "Homeowner",
          email: user?.email ?? "",
          phone,
          cityName,
          enquiryType,
          plotSizeSqft,
          budgetRange,
          requirementsText
        })
      })).data,
    onSuccess: async (created) => {
      setErr(null);
      setMsg(`Submitted construction requirement ${created.referenceCode}. Builders can now review and accept it into a project.`);
      setRequirementsText("");
      await queryClient.invalidateQueries({ queryKey: ["my", "enquiries"] });
    },
    onError: (e) => {
      setMsg(null);
      setErr(e instanceof ApiClientError ? e.message : "Failed to submit construction requirement.");
    }
  });

  return (
    <EnterpriseShell requireOrg={false}>
      <div className="space-y-8">
        <div className="flex flex-wrap items-center justify-between gap-4">
          <div>
            <Badge tone="sky">Homeowner Customer Portal</Badge>
            <h1 className="font-display text-3xl font-bold text-[#172033] mt-1">
              My Construction Projects & Requirements
            </h1>
            <p className="text-sm text-[#64748B] mt-1">
              Track residential requirements, assigned builder projects, delivery milestones, and verified payment records.
            </p>
          </div>
          <Link href="/app/onboarding">
            <Button variant="outline" size="sm">
              <Building2 className="h-4 w-4" />
              Are you a Builder or Supplier? Create Org
            </Button>
          </Link>
        </div>

        {msg && <Alert tone="success">{msg}</Alert>}
        {err && <Alert tone="error">{err}</Alert>}

        <div className="grid gap-6 lg:grid-cols-12">
          <Card tone="sky" className="lg:col-span-5 p-6 space-y-4">
            <h2 className="font-display text-lg font-bold text-[#172033]">
              Submit Construction Requirement
            </h2>
            <p className="text-xs text-[#64748B]">
              Verified builder organizations accept requirements directly into tracked residential construction projects.
            </p>

            <div className="grid gap-3">
              <div>
                <Label htmlFor="cust-phone" required>Mobile Number (10 digits)</Label>
                <Input
                  id="cust-phone"
                  placeholder="9849012345"
                  value={phone}
                  onChange={(e) => setPhone(e.target.value)}
                />
              </div>
              <div className="grid grid-cols-2 gap-3">
                <div>
                  <Label htmlFor="cust-city" required>City</Label>
                  <Input id="cust-city" value={cityName} onChange={(e) => setCityName(e.target.value)} />
                </div>
                <div>
                  <Label htmlFor="cust-type" required>Type</Label>
                  <Select id="cust-type" value={enquiryType} onChange={(e) => setEnquiryType(e.target.value)}>
                    <option value="CONSTRUCTION_EXECUTION">Home Construction</option>
                    <option value="DESIGN_3D_CONSULTATION">3D Design Consultation</option>
                    <option value="GENERAL_ENQUIRY">General Enquiry</option>
                  </Select>
                </div>
              </div>
              <div className="grid grid-cols-2 gap-3">
                <div>
                  <Label htmlFor="cust-plot">Plot Size</Label>
                  <Input id="cust-plot" value={plotSizeSqft} onChange={(e) => setPlotSizeSqft(e.target.value)} />
                </div>
                <div>
                  <Label htmlFor="cust-budget">Budget Range</Label>
                  <Input id="cust-budget" value={budgetRange} onChange={(e) => setBudgetRange(e.target.value)} />
                </div>
              </div>
              <div>
                <Label htmlFor="cust-req" required>Project Scope & Requirements</Label>
                <textarea
                  id="cust-req"
                  rows={4}
                  className="w-full rounded-xl border border-slate-200 bg-white/90 px-3.5 py-2.5 text-sm text-[#172033] focus:outline-none focus:ring-2 focus:ring-[#6685F0]"
                  placeholder="Describe your plot, floors (e.g. G+1), target timeline, and material expectations..."
                  value={requirementsText}
                  onChange={(e) => setRequirementsText(e.target.value)}
                />
              </div>
              <Button
                onClick={() => submitMutation.mutate()}
                loading={submitMutation.isPending}
                disabled={requirementsText.trim().length < 10 || !/^[6-9][0-9]{9}$/.test(phone.trim())}
              >
                <Send className="h-4 w-4" />
                Submit Requirement
              </Button>
            </div>
          </Card>

          <div className="lg:col-span-7 space-y-6">
            <section className="space-y-3">
              <h2 className="font-display text-xl font-bold text-[#172033]">
                Active Residential Projects
              </h2>
              {projectsQuery.isLoading ? (
                <Skeleton className="h-40 w-full" />
              ) : (projectsQuery.data?.length ?? 0) === 0 ? (
                <EmptyState
                  icon={<FolderKanban className="h-6 w-6" />}
                  title="No active construction projects yet"
                  description="Once a verified builder organization accepts your requirement into execution, live budget and delivery progress appear here."
                />
              ) : (
                <div className="space-y-3">
                  {projectsQuery.data?.map((proj) => {
                    const pct = proj.totalBudget > 0
                      ? Math.min(100, Math.round((proj.actualSpend / proj.totalBudget) * 100))
                      : 0;
                    return (
                      <Card key={proj.id} className="p-5 space-y-3">
                        <div className="flex flex-wrap items-center justify-between gap-2">
                          <div>
                            <span className="font-mono text-xs font-semibold text-[#6685F0]">{proj.code}</span>
                            <h3 className="font-display text-lg font-bold text-[#172033]">{proj.name}</h3>
                            <p className="text-xs text-[#64748B]">
                              Builder: <strong>{proj.builderOrganizationName}</strong> • {proj.siteAddress}, {proj.cityName}
                            </p>
                          </div>
                          <Badge tone={STATUS_TONE[proj.status] ?? "sage"}>{proj.status}</Badge>
                        </div>

                        <div className="grid grid-cols-2 sm:grid-cols-4 gap-3 text-xs bg-white/75 rounded-xl p-3 border border-slate-100">
                          <div>
                            <span className="text-[#64748B]">Budget</span>
                            <p className="font-semibold text-[#172033]">INR {proj.totalBudget.toLocaleString()}</p>
                          </div>
                          <div>
                            <span className="text-[#64748B]">Committed POs</span>
                            <p className="font-semibold text-[#172033]">INR {proj.committedPoSpend.toLocaleString()}</p>
                          </div>
                          <div>
                            <span className="text-[#64748B]">Verified Spend</span>
                            <p className="font-semibold text-[#1D6B42]">INR {proj.actualSpend.toLocaleString()}</p>
                          </div>
                          <div>
                            <span className="text-[#64748B]">Deliveries</span>
                            <p className="font-semibold text-[#172033]">
                              {proj.deliveredOrderCount} / {proj.purchaseOrderCount} POs
                            </p>
                          </div>
                        </div>

                        <div className="space-y-1">
                          <div className="flex justify-between text-[11px] text-[#64748B]">
                            <span>Budget Utilization</span>
                            <span>{pct}%</span>
                          </div>
                          <div className="h-2 w-full rounded-full bg-slate-100 overflow-hidden">
                            <div className="h-full bg-[#6685F0] rounded-full" style={{ width: `${pct}%` }} />
                          </div>
                        </div>
                      </Card>
                    );
                  })}
                </div>
              )}
            </section>

            <section className="space-y-3">
              <h2 className="font-display text-xl font-bold text-[#172033]">My Requirements</h2>
              {enquiriesQuery.isLoading ? (
                <Skeleton className="h-32 w-full" />
              ) : (enquiriesQuery.data?.length ?? 0) === 0 ? (
                <EmptyState
                  icon={<Inbox className="h-6 w-6" />}
                  title="No requirements submitted yet"
                  description="Submit your residential construction requirement on the left to start tracking builder responses."
                />
              ) : (
                <div className="space-y-3">
                  {enquiriesQuery.data?.map((enq) => (
                    <Card key={enq.id} className="p-4 space-y-2">
                      <div className="flex flex-wrap items-center justify-between gap-2">
                        <div className="flex items-center gap-2">
                          <span className="font-mono text-xs font-semibold text-[#6685F0]">{enq.referenceCode}</span>
                          <Badge tone={STATUS_TONE[enq.status] ?? "sky"}>{enq.status}</Badge>
                          {enq.linkedProjectId && <Badge tone="sage">Project Active</Badge>}
                        </div>
                        <span className="text-[11px] text-[#64748B]">{new Date(enq.createdAt).toLocaleDateString()}</span>
                      </div>
                      <p className="text-sm text-[#172033]">{enq.requirementsText}</p>
                      {enq.followUpNotes && (
                        <p className="text-xs text-[#64748B]">Builder Update: {enq.followUpNotes}</p>
                      )}
                    </Card>
                  ))}
                </div>
              )}
            </section>

            <section className="space-y-3">
              <h2 className="font-display text-xl font-bold text-[#172033]">Project Payment Ledger</h2>
              {paymentsQuery.isLoading ? (
                <Skeleton className="h-28 w-full" />
              ) : (paymentsQuery.data?.length ?? 0) === 0 ? (
                <EmptyState
                  icon={<Landmark className="h-6 w-6" />}
                  title="No project payments recorded"
                  description="Verified milestone and reconciled supplier payment orders linked to your projects appear here."
                />
              ) : (
                <div className="space-y-2">
                  {paymentsQuery.data?.map((ord) => (
                    <Card key={ord.id} className="p-4 flex flex-wrap items-center justify-between gap-3">
                      <div>
                        <div className="flex items-center gap-2">
                          <span className="font-mono text-xs font-semibold text-[#6685F0]">{ord.orderReference}</span>
                          <Badge tone={STATUS_TONE[ord.status] ?? "sky"}>{ord.status}</Badge>
                        </div>
                        <p className="text-xs text-[#64748B] mt-1">{ord.purpose}</p>
                      </div>
                      <div className="text-right">
                        <p className="text-sm font-bold text-[#172033]">INR {ord.amountInr.toLocaleString()}</p>
                        <p className="text-[11px] text-[#64748B]">{ord.gatewayMode}</p>
                      </div>
                    </Card>
                  ))}
                </div>
              )}
            </section>
          </div>
        </div>
      </div>
    </EnterpriseShell>
  );
}
