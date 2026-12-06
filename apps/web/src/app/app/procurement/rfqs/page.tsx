"use client";

import React, { useEffect, useState } from "react";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import type { BoqView, PurchaseOrderView, QuotationView, RfqView, SupplierSummary } from "@tejas-nirman/contracts";
import { Alert, Badge, Button, Card, EmptyState, Input, Label, Select, Skeleton } from "@tejas-nirman/ui";
import { Scale } from "lucide-react";
import { EnterpriseShell } from "@/components/AppShell";
import { ApiClientError, apiRequest } from "@/lib/api-client";
import { useAuth } from "@/lib/auth-provider";

export default function RfqsAndComparePage() {
  const { user, hasPermission } = useAuth();
  const orgId = user?.activeOrganizationId;
  const queryClient = useQueryClient();
  const canManage = hasPermission("procurement:manage");

  const [boqId, setBoqId] = useState("");
  const [title, setTitle] = useState("");
  const [selectedSupplierIds, setSelectedSupplierIds] = useState<string[]>([]);
  const [selectedItemIds, setSelectedItemIds] = useState<string[]>([]);
  const [compareRfqId, setCompareRfqId] = useState<string | null>(null);
  const [msg, setMsg] = useState<string | null>(null);
  const [err, setErr] = useState<string | null>(null);

  const boqsQuery = useQuery({
    queryKey: ["org", orgId, "boqs"],
    enabled: Boolean(orgId),
    queryFn: async () => (await apiRequest<BoqView[]>(`/orgs/${orgId}/boqs`)).data
  });
  const approvedSuppliersQuery = useQuery({
    queryKey: ["suppliers", "approved"],
    queryFn: async () => (await apiRequest<SupplierSummary[]>("/suppliers/approved")).data
  });
  const rfqsQuery = useQuery({
    queryKey: ["org", orgId, "rfqs"],
    enabled: Boolean(orgId),
    queryFn: async () => (await apiRequest<RfqView[]>(`/orgs/${orgId}/rfqs`)).data
  });
  const compareQuery = useQuery({
    queryKey: ["org", orgId, "rfq", compareRfqId, "compare"],
    enabled: Boolean(orgId && compareRfqId),
    queryFn: async () => (await apiRequest<QuotationView[]>(`/orgs/${orgId}/rfqs/${compareRfqId}/compare`)).data
  });

  useEffect(() => {
    const q = new URLSearchParams(window.location.search).get("material");
    if (q) setTitle((prev) => prev || `${q} RFQ Tender`);
  }, []);

  useEffect(() => {
    if (boqsQuery.data?.[0] && !boqId) setBoqId(boqsQuery.data[0].id);
    if (approvedSuppliersQuery.data?.[0] && selectedSupplierIds.length === 0) {
      setSelectedSupplierIds([approvedSuppliersQuery.data[0].id]);
    }
  }, [boqsQuery.data, approvedSuppliersQuery.data, boqId, selectedSupplierIds.length]);

  const selectedBoq = boqsQuery.data?.find((b) => b.id === boqId);
  const allBoqItems = selectedBoq?.sections.flatMap((s) => s.items) ?? [];

  useEffect(() => {
    if (selectedBoq) {
      setSelectedItemIds(selectedBoq.sections.flatMap((s) => s.items.map((i) => i.id)));
    }
  }, [boqId, selectedBoq]);

  const createRfqMutation = useMutation({
    mutationFn: async () => {
      if (!selectedBoq) throw new Error("Select a BOQ first");
      const itemIds = selectedItemIds.length > 0 ? selectedItemIds : allBoqItems.map((i) => i.id);
      const deadline = new Date(Date.now() + 7 * 86400_000).toISOString();
      return (await apiRequest<RfqView>(`/orgs/${orgId}/rfqs`, {
        method: "POST",
        body: JSON.stringify({
          projectId: selectedBoq.projectId,
          boqId: selectedBoq.id,
          title,
          submissionDeadline: deadline,
          boqItemIds: itemIds,
          supplierProfileIds: selectedSupplierIds
        })
      })).data;
    },
    onSuccess: async (created) => {
      setErr(null);
      setMsg(`RFQ ${created.rfqNumber} issued to ${created.invitations.length} approved supplier(s).`);
      setTitle("");
      await queryClient.invalidateQueries({ queryKey: ["org", orgId, "rfqs"] });
    },
    onError: (e) => setErr(e instanceof ApiClientError ? e.message : "Unable to issue RFQ.")
  });

  const createPoMutation = useMutation({
    mutationFn: async (quotationId: string) =>
      (await apiRequest<PurchaseOrderView>(`/orgs/${orgId}/purchase-orders`, {
        method: "POST",
        body: JSON.stringify({ quotationId })
      })).data,
    onSuccess: (po) => {
      setErr(null);
      setMsg(`Draft PO ${po.poNumber} created! Submit it for approval under Orders & Deliveries.`);
    },
    onError: (e) => setErr(e instanceof ApiClientError ? e.message : "Failed to create PO draft.")
  });

  return (
    <EnterpriseShell>
      <div className="space-y-8">
        <div>
          <h1 className="font-display text-3xl font-bold text-[#172033]">RFQs & Quote Comparison</h1>
          <p className="text-sm text-[#64748B]">Invite approved suppliers to quote BOQ items, compare landed cost & lead time, and raise draft POs.</p>
        </div>

        {err && <Alert tone="error">{err}</Alert>}
        {msg && <Alert tone="success">{msg}</Alert>}

        <div className="grid gap-6 lg:grid-cols-12">
          <div className={canManage ? "lg:col-span-7 space-y-4" : "lg:col-span-12 space-y-4"}>
            {rfqsQuery.isLoading ? (
              <Skeleton className="h-56 w-full" />
            ) : (rfqsQuery.data?.length ?? 0) === 0 ? (
              <EmptyState icon={<Scale className="h-6 w-6" />} title="No RFQs issued" description="Issue an RFQ from any BOQ to invite approved suppliers." />
            ) : (
              rfqsQuery.data?.map((rfq) => (
                <Card key={rfq.id} className="p-5 space-y-3">
                  <div className="flex items-start justify-between">
                    <div>
                      <span className="font-mono text-xs font-semibold text-[#6685F0]">{rfq.rfqNumber}</span>
                      <h2 className="font-display text-lg font-bold text-[#172033]">{rfq.title}</h2>
                      <p className="text-xs text-[#64748B]">
                        {rfq.projectName} • {rfq.invitations.length} invited supplier(s)
                      </p>
                    </div>
                    <Button size="sm" variant="outline" onClick={() => setCompareRfqId(rfq.id)}>
                      Compare Quotes
                    </Button>
                  </div>
                </Card>
              ))
            )}

            {compareRfqId && (
              <Card tone="sky" className="p-6 space-y-3">
                <h2 className="font-display text-lg font-bold text-[#172033]">
                  Quote Comparison Matrix (Weighted Score: Landed Cost, Stock & Delivery SLA)
                </h2>
                {compareQuery.isLoading ? (
                  <Skeleton className="h-24 w-full" />
                ) : (compareQuery.data?.length ?? 0) === 0 ? (
                  <p className="text-sm text-[#64748B]">No quotations submitted for this RFQ yet.</p>
                ) : (
                  compareQuery.data?.map((q, idx) => (
                    <div key={q.id} className="rounded-xl bg-white p-4 flex flex-wrap items-center justify-between gap-3">
                      <div>
                        <div className="flex flex-wrap items-center gap-2">
                          <Badge tone={idx === 0 ? "sage" : "neutral"}>Rank #{idx + 1}</Badge>
                          <span className="font-semibold text-[#172033]">{q.supplierLegalName}</span>
                          <span className="text-xs text-[#64748B]">({q.quoteNumber})</span>
                          {q.recommendationTag && (
                            <Badge tone={q.recommendationTag.includes("BALANCED") ? "sage" : "sky"}>
                              {q.recommendationTag.replaceAll("_", " ")}
                            </Badge>
                          )}
                        </div>
                        <p className="text-xs text-[#64748B] mt-1">
                          Total: <strong>INR {q.totalAmount}</strong> (Subtotal {q.subtotalAmount} + Tax {q.taxAmount} + Shipping {q.shippingAmount}) • Lead time: {q.leadTimeDays} days
                          {typeof q.weightedScore === "number" && ` • Weighted Score: ${q.weightedScore}/100`}
                          {typeof q.fulfilmentScore === "number" && ` • Reliability: ${q.fulfilmentScore}%`}
                          {typeof q.availableStockQty === "number" && ` • Stock: ${q.availableStockQty}`}
                        </p>
                      </div>
                      {canManage && q.status === "SUBMITTED" && (
                        <Button size="sm" onClick={() => createPoMutation.mutate(q.id)}>
                          Create Draft PO
                        </Button>
                      )}
                    </div>
                  ))
                )}
              </Card>
            )}
          </div>

          {canManage && (
            <Card tone="peach" className="lg:col-span-5 p-6 space-y-3">
              <h2 className="font-display text-lg font-bold text-[#172033]">Issue New RFQ</h2>
              <div>
                <Label>Source BOQ</Label>
                <Select value={boqId} onChange={(e) => setBoqId(e.target.value)}>
                  {boqsQuery.data?.map((b) => (
                    <option key={b.id} value={b.id}>{b.title} (v{b.versionNumber})</option>
                  ))}
                </Select>
              </div>
              <div>
                <Label>RFQ Title</Label>
                <Input placeholder="Cement & Steel Tender Batch 1" value={title} onChange={(e) => setTitle(e.target.value)} />
              </div>
              {allBoqItems.length > 0 && (
                <div>
                  <Label>Select BOQ Line Items ({selectedItemIds.length}/{allBoqItems.length})</Label>
                  <div className="max-h-36 overflow-y-auto space-y-1 rounded-xl border border-slate-200 bg-white/80 p-2 text-xs">
                    {allBoqItems.map((it) => (
                      <label key={it.id} className="flex items-center gap-2 cursor-pointer">
                        <input
                          type="checkbox"
                          checked={selectedItemIds.includes(it.id)}
                          onChange={() =>
                            setSelectedItemIds((prev) =>
                              prev.includes(it.id) ? prev.filter((id) => id !== it.id) : [...prev, it.id]
                            )
                          }
                        />
                        <span>{it.itemCode}: {it.description} ({it.estimatedQty} {it.uomCode})</span>
                      </label>
                    ))}
                  </div>
                </div>
              )}
              <div>
                <Label>Invite Approved Suppliers ({selectedSupplierIds.length} selected)</Label>
                <div className="max-h-36 overflow-y-auto space-y-1 rounded-xl border border-slate-200 bg-white/80 p-2 text-xs">
                  {approvedSuppliersQuery.data?.map((s) => (
                    <label key={s.id} className="flex items-center gap-2 cursor-pointer">
                      <input
                        type="checkbox"
                        checked={selectedSupplierIds.includes(s.id)}
                        onChange={() =>
                          setSelectedSupplierIds((prev) =>
                            prev.includes(s.id) ? prev.filter((id) => id !== s.id) : [...prev, s.id]
                          )
                        }
                      />
                      <span>{s.legalName} ({s.primaryCityName})</span>
                    </label>
                  ))}
                </div>
              </div>
              <Button
                className="w-full"
                disabled={!boqId || selectedSupplierIds.length === 0 || !title}
                onClick={() => createRfqMutation.mutate()}
                loading={createRfqMutation.isPending}
              >
                Issue RFQ & Invite Selected Suppliers
              </Button>
            </Card>
          )}
        </div>
      </div>
    </EnterpriseShell>
  );
}
