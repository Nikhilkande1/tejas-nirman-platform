"use client";

import React, { useState } from "react";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import type { DeliveryView, PurchaseOrderView } from "@tejas-nirman/contracts";
import { Alert, Badge, Button, Card, EmptyState, Input, Skeleton } from "@tejas-nirman/ui";
import { Truck } from "lucide-react";
import { EnterpriseShell } from "@/components/AppShell";
import { ApiClientError, apiRequest } from "@/lib/api-client";
import { useAuth } from "@/lib/auth-provider";

export default function PurchaseOrdersPage() {
  const { user, hasPermission } = useAuth();
  const orgId = user?.activeOrganizationId;
  const queryClient = useQueryClient();
  const canManage = hasPermission("procurement:manage");

  const [deliveryQty, setDeliveryQty] = useState<Record<string, string>>({});
  const [deliveryNote, setDeliveryNote] = useState<Record<string, string>>({});
  const [rejectedQty, setRejectedQty] = useState<Record<string, string>>({});
  const [rejectionReasons, setRejectionReasons] = useState<Record<string, string>>({});
  const [inspectionNotes, setInspectionNotes] = useState<Record<string, string>>({});
  const [msg, setMsg] = useState<string | null>(null);
  const [err, setErr] = useState<string | null>(null);

  const posQuery = useQuery({
    queryKey: ["org", orgId, "purchase-orders"],
    enabled: Boolean(orgId),
    queryFn: async () => (await apiRequest<PurchaseOrderView[]>(`/orgs/${orgId}/purchase-orders`)).data
  });

  const deliveriesQuery = useQuery({
    queryKey: ["org", orgId, "deliveries"],
    enabled: Boolean(orgId),
    queryFn: async () => (await apiRequest<DeliveryView[]>(`/orgs/${orgId}/deliveries`)).data
  });

  const submitApprovalMutation = useMutation({
    mutationFn: async (poId: string) =>
      apiRequest(`/orgs/${orgId}/purchase-orders/${poId}/submit-for-approval`, { method: "POST" }),
    onSuccess: async () => {
      setErr(null);
      setMsg("Purchase Order submitted for approval.");
      await queryClient.invalidateQueries({ queryKey: ["org", orgId, "purchase-orders"] });
      await queryClient.invalidateQueries({ queryKey: ["org", orgId, "approvals"] });
    },
    onError: (e) => setErr(e instanceof ApiClientError ? e.message : "Failed to submit.")
  });

  const issuePoMutation = useMutation({
    mutationFn: async (poId: string) =>
      apiRequest(`/orgs/${orgId}/purchase-orders/${poId}/issue`, { method: "POST" }),
    onSuccess: async () => {
      setErr(null);
      setMsg("Purchase Order issued to supplier.");
      await queryClient.invalidateQueries({ queryKey: ["org", orgId, "purchase-orders"] });
    },
    onError: (e) => setErr(e instanceof ApiClientError ? e.message : "Cannot issue PO.")
  });

  const recordDeliveryMutation = useMutation({
    mutationFn: async (po: PurchaseOrderView) =>
      apiRequest(`/orgs/${orgId}/purchase-orders/${po.id}/deliveries`, {
        method: "POST",
        body: JSON.stringify({
          deliveryNoteNumber: deliveryNote[po.id] || `DN-${Date.now()}`,
          items: po.items.map((item) => ({
            purchaseOrderItemId: item.id,
            deliveredQty: Number(deliveryQty[item.id] ?? (item.orderedQty - item.receivedQty))
          }))
        })
      }),
    onSuccess: async () => {
      setErr(null);
      setMsg("Delivery recorded. Proceed to site inspection below.");
      await queryClient.invalidateQueries({ queryKey: ["org", orgId, "deliveries"] });
    },
    onError: (e) => setErr(e instanceof ApiClientError ? e.message : "Failed to record delivery.")
  });

  const inspectMutation = useMutation({
    mutationFn: async (delivery: DeliveryView) =>
      apiRequest(`/orgs/${orgId}/deliveries/${delivery.id}/inspect`, {
        method: "POST",
        body: JSON.stringify({
          notes: (inspectionNotes[delivery.id] ?? "").trim() || "Site quality inspection completed",
          items: delivery.items.map((item) => {
            const rej = Number(rejectedQty[item.id] ?? "0");
            const acc = Math.max(0, item.deliveredQty - rej);
            return {
              deliveryItemId: item.id,
              acceptedQty: acc,
              rejectedQty: rej,
              rejectionReason: rej > 0 ? ((rejectionReasons[item.id] ?? "").trim() || "Quality / moisture variance") : ""
            };
          })
        })
      }),
    onSuccess: async () => {
      setErr(null);
      setMsg("Inspection recorded and PO received quantities updated.");
      await queryClient.invalidateQueries({ queryKey: ["org", orgId, "deliveries"] });
      await queryClient.invalidateQueries({ queryKey: ["org", orgId, "purchase-orders"] });
    },
    onError: (e) => setErr(e instanceof ApiClientError ? e.message : "Inspection failed.")
  });

  return (
    <EnterpriseShell>
      <div className="space-y-8">
        <div>
          <h1 className="font-display text-3xl font-bold text-[#172033]">Purchase Orders, Deliveries & Inspections</h1>
          <p className="text-sm text-[#64748B]">Manage PO approvals, issuance, partial deliveries, and site inspections.</p>
        </div>

        {err && <Alert tone="error">{err}</Alert>}
        {msg && <Alert tone="success">{msg}</Alert>}

        {posQuery.isLoading ? (
          <Skeleton className="h-56 w-full" />
        ) : (posQuery.data?.length ?? 0) === 0 ? (
          <EmptyState icon={<Truck className="h-6 w-6" />} title="No purchase orders" description="Compare supplier quotes under RFQs & Quotes to raise a draft Purchase Order." />
        ) : (
          <div className="space-y-4">
            {posQuery.data?.map((po) => (
              <Card key={po.id} className="p-6 space-y-4">
                <div className="flex flex-wrap items-start justify-between gap-3">
                  <div>
                    <div className="flex items-center gap-2">
                      <span className="font-display text-lg font-bold text-[#172033]">{po.poNumber}</span>
                      <Badge tone="lavender">Rev {po.revisionNumber}</Badge>
                      <Badge tone={po.status === "COMPLETED" || po.status === "ISSUED" ? "sage" : "peach"}>{po.status}</Badge>
                    </div>
                    <p className="text-xs text-[#64748B]">
                      {po.supplierLegalName} • Project: {po.projectName} • Total: <strong>INR {po.totalAmount}</strong>
                    </p>
                  </div>

                  {canManage && (
                    <div className="flex flex-wrap gap-2">
                      {po.status === "DRAFT" && (
                        <Button size="sm" onClick={() => submitApprovalMutation.mutate(po.id)}>
                          Submit for Approval
                        </Button>
                      )}
                      {po.status === "APPROVED" && (
                        <Button size="sm" onClick={() => issuePoMutation.mutate(po.id)}>
                          Issue PO to Supplier
                        </Button>
                      )}
                    </div>
                  )}
                </div>

                <div className="space-y-2">
                  {po.items.map((item) => (
                    <div key={item.id} className="rounded-xl bg-[#F8FAFC] p-3 flex flex-wrap items-center justify-between gap-2 text-xs">
                      <div>
                        <strong>{item.description}</strong> ({item.uomCode}) — Ordered: {item.orderedQty}, Accepted: {item.receivedQty}, Rejected: {item.rejectedQty}
                      </div>
                      {(po.status === "ISSUED" || po.status === "PARTIALLY_DELIVERED") && canManage && (
                        <Input
                          className="w-32 h-8 text-xs"
                          type="number"
                          aria-label={`Delivery qty for ${item.description}`}
                          value={deliveryQty[item.id] ?? String(Math.max(0, item.orderedQty - item.receivedQty))}
                          onChange={(e) => setDeliveryQty((d) => ({ ...d, [item.id]: e.target.value }))}
                        />
                      )}
                    </div>
                  ))}
                </div>

                {(po.status === "ISSUED" || po.status === "PARTIALLY_DELIVERED") && canManage && (
                  <div className="flex gap-2">
                    <Input
                      className="max-w-xs"
                      placeholder="Delivery Note # (e.g. DN-HYD-101)"
                      value={deliveryNote[po.id] ?? ""}
                      onChange={(e) => setDeliveryNote((n) => ({ ...n, [po.id]: e.target.value }))}
                    />
                    <Button size="sm" variant="outline" onClick={() => recordDeliveryMutation.mutate(po)}>
                      Record Delivery
                    </Button>
                  </div>
                )}
              </Card>
            ))}
          </div>
        )}

        {(deliveriesQuery.data?.length ?? 0) > 0 && (
          <div className="space-y-3">
            <h2 className="font-display text-xl font-bold text-[#172033]">Deliveries & Site Inspections</h2>
            {deliveriesQuery.data?.map((d) => (
              <Card key={d.id} className="p-5 space-y-3 text-sm">
                <div className="flex items-center justify-between">
                  <div>
                    <strong>{d.deliveryNoteNumber}</strong> ({d.poNumber})
                  </div>
                  <Badge tone={d.status === "INSPECTED" ? "sage" : "peach"}>{d.status}</Badge>
                </div>
                {d.items.map((di) => (
                  <div key={di.id} className="flex flex-wrap items-center justify-between gap-2 text-xs text-[#64748B]">
                    <span>{di.description}: Delivered {di.deliveredQty} {di.uomCode} (Accepted {di.acceptedQty}, Rejected {di.rejectedQty})</span>
                    {d.status === "RECORDED" && canManage && (
                      <div className="flex items-center gap-2">
                        <Input
                          className="w-24 h-8 text-xs"
                          type="number"
                          placeholder="Rej qty"
                          value={rejectedQty[di.id] ?? "0"}
                          onChange={(e) => setRejectedQty((r) => ({ ...r, [di.id]: e.target.value }))}
                        />
                        {Number(rejectedQty[di.id] ?? "0") > 0 && (
                          <Input
                            className="w-44 h-8 text-xs"
                            placeholder="Rejection reason"
                            value={rejectionReasons[di.id] ?? ""}
                            onChange={(e) => setRejectionReasons((r) => ({ ...r, [di.id]: e.target.value }))}
                          />
                        )}
                      </div>
                    )}
                  </div>
                ))}
                {d.status === "RECORDED" && canManage && (
                  <div className="flex flex-wrap items-center gap-2 pt-1">
                    <Input
                      className="max-w-sm h-8 text-xs"
                      placeholder="Site inspection notes (optional)"
                      value={inspectionNotes[d.id] ?? ""}
                      onChange={(e) => setInspectionNotes((n) => ({ ...n, [d.id]: e.target.value }))}
                    />
                    <Button size="sm" onClick={() => inspectMutation.mutate(d)}>
                      Complete Site Inspection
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
