"use client";

import React, { useState } from "react";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import type { PurchaseOrderView, SupplierInvoiceView } from "@tejas-nirman/contracts";
import { Alert, Badge, Button, Card, EmptyState, Input, Label, Skeleton } from "@tejas-nirman/ui";
import { ShoppingBag } from "lucide-react";
import { EnterpriseShell } from "@/components/AppShell";
import { ApiClientError, apiRequest } from "@/lib/api-client";
import { useAuth } from "@/lib/auth-provider";

export default function SupplierOrdersInvoicesPage() {
  const { user } = useAuth();
  const orgId = user?.activeOrganizationId;
  const queryClient = useQueryClient();

  const [invoiceNumByPo, setInvoiceNumByPo] = useState<Record<string, string>>({});
  const [subtotalByPo, setSubtotalByPo] = useState<Record<string, string>>({});
  const [taxByPo, setTaxByPo] = useState<Record<string, string>>({});
  const [msg, setMsg] = useState<string | null>(null);
  const [err, setErr] = useState<string | null>(null);

  const ordersQuery = useQuery({
    queryKey: ["supplier", orgId, "orders"],
    enabled: Boolean(orgId),
    queryFn: async () => (await apiRequest<PurchaseOrderView[]>(`/supplier/orders?orgId=${orgId}`)).data
  });

  const invoicesQuery = useQuery({
    queryKey: ["supplier", orgId, "invoices"],
    enabled: Boolean(orgId),
    queryFn: async () => (await apiRequest<SupplierInvoiceView[]>(`/supplier/invoices?orgId=${orgId}`)).data
  });

  const submitInvoiceMutation = useMutation({
    mutationFn: async (po: PurchaseOrderView) =>
      (await apiRequest<SupplierInvoiceView>(`/supplier/orders/${po.id}/invoices?orgId=${orgId}`, {
        method: "POST",
        body: JSON.stringify({
          invoiceNumber: invoiceNumByPo[po.id] || `INV-${Date.now()}`,
          invoiceDate: new Date().toISOString().slice(0, 10),
          subtotalAmount: Number(subtotalByPo[po.id] || po.subtotalAmount + po.shippingAmount),
          taxAmount: Number(taxByPo[po.id] || po.taxAmount)
        })
      })).data,
    onSuccess: async (inv, po) => {
      setErr(null);
      setMsg(`Invoice ${inv.invoiceNumber} submitted for reconciliation.`);
      setInvoiceNumByPo((prev) => ({ ...prev, [po.id]: "" }));
      await queryClient.invalidateQueries({ queryKey: ["supplier", orgId, "invoices"] });
    },
    onError: (e) => {
      setMsg(null);
      setErr(e instanceof ApiClientError ? e.message : "Failed to submit invoice.");
    }
  });

  return (
    <EnterpriseShell>
      <div className="space-y-8">
        <div>
          <h1 className="font-display text-3xl font-bold text-[#172033]">Supplier Orders & Invoices</h1>
          <p className="text-sm text-[#64748B]">Track approved Purchase Orders and submit invoices for 3-way reconciliation.</p>
        </div>

        {err && <Alert tone="error">{err}</Alert>}
        {msg && <Alert tone="success">{msg}</Alert>}

        {ordersQuery.isLoading ? (
          <Skeleton className="h-56 w-full" />
        ) : (ordersQuery.data?.length ?? 0) === 0 ? (
          <EmptyState icon={<ShoppingBag className="h-6 w-6" />} title="No issued purchase orders" description="Approved and issued POs from buyers will appear here." />
        ) : (
          <div className="space-y-4">
            {ordersQuery.data?.map((po) => (
              <Card key={po.id} className="p-6 space-y-4">
                <div className="flex items-center justify-between">
                  <div>
                    <h2 className="font-display text-lg font-bold text-[#172033]">{po.poNumber} (Rev {po.revisionNumber})</h2>
                    <p className="text-xs text-[#64748B]">Project: {po.projectName} • Total: INR {po.totalAmount}</p>
                  </div>
                  <Badge tone="sage">{po.status}</Badge>
                </div>

                <div className="grid sm:grid-cols-3 gap-3 pt-2 border-t border-slate-100">
                  <div>
                    <Label>Invoice Number</Label>
                    <Input
                      placeholder="INV-2026-001"
                      value={invoiceNumByPo[po.id] ?? ""}
                      onChange={(e) => setInvoiceNumByPo((p) => ({ ...p, [po.id]: e.target.value }))}
                    />
                  </div>
                  <div>
                    <Label>Subtotal + Shipping (INR)</Label>
                    <Input
                      type="number"
                      placeholder={String(po.subtotalAmount + po.shippingAmount)}
                      value={subtotalByPo[po.id] ?? ""}
                      onChange={(e) => setSubtotalByPo((p) => ({ ...p, [po.id]: e.target.value }))}
                    />
                  </div>
                  <div>
                    <Label>Tax (INR)</Label>
                    <Input
                      type="number"
                      placeholder={String(po.taxAmount)}
                      value={taxByPo[po.id] ?? ""}
                      onChange={(e) => setTaxByPo((p) => ({ ...p, [po.id]: e.target.value }))}
                    />
                  </div>
                </div>
                <Button size="sm" onClick={() => submitInvoiceMutation.mutate(po)} loading={submitInvoiceMutation.isPending}>
                  Submit Supplier Invoice
                </Button>
              </Card>
            ))}
          </div>
        )}

        {(invoicesQuery.data?.length ?? 0) > 0 && (
          <div className="space-y-3">
            <h2 className="font-display text-xl font-bold text-[#172033]">Submitted Invoices</h2>
            {invoicesQuery.data?.map((inv) => (
              <Card key={inv.id} className="p-4 flex items-center justify-between text-sm">
                <div>
                  <div className="font-semibold text-[#172033]">{inv.invoiceNumber} — {inv.poNumber}</div>
                  <div className="text-xs text-[#64748B]">{inv.reconciliationNotes ?? "Pending buyer reconciliation"}</div>
                </div>
                <div className="text-right">
                  <div className="font-bold">INR {inv.totalAmount}</div>
                  <Badge tone={inv.reconciliationStatus === "APPROVED_FOR_PAYMENT" ? "sage" : inv.reconciliationStatus === "DISCREPANCY" ? "rose" : "sky"}>
                    {inv.reconciliationStatus}
                  </Badge>
                </div>
              </Card>
            ))}
          </div>
        )}
      </div>
    </EnterpriseShell>
  );
}
