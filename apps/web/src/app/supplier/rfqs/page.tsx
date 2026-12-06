"use client";

import React, { useState } from "react";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import type { QuotationView, RfqView } from "@tejas-nirman/contracts";
import { Alert, Badge, Button, Card, EmptyState, Input, Label, Skeleton } from "@tejas-nirman/ui";
import { Scale } from "lucide-react";
import { EnterpriseShell } from "@/components/AppShell";
import { ApiClientError, apiRequest } from "@/lib/api-client";
import { useAuth } from "@/lib/auth-provider";

export default function SupplierRfqsPage() {
  const { user } = useAuth();
  const orgId = user?.activeOrganizationId;
  const queryClient = useQueryClient();

  const [prices, setPrices] = useState<Record<string, string>>({});
  const [taxRates, setTaxRates] = useState<Record<string, string>>({});
  const [itemRemarks, setItemRemarks] = useState<Record<string, string>>({});
  const [leadDays, setLeadDays] = useState("3");
  const [shipping, setShipping] = useState("1500");
  const [validUntil, setValidUntil] = useState(() => {
    const d = new Date();
    d.setDate(d.getDate() + 14);
    return d.toISOString().slice(0, 10);
  });
  const [msg, setMsg] = useState<string | null>(null);
  const [err, setErr] = useState<string | null>(null);

  const rfqsQuery = useQuery({
    queryKey: ["supplier", orgId, "rfqs"],
    enabled: Boolean(orgId),
    queryFn: async () => (await apiRequest<RfqView[]>(`/supplier/rfqs?orgId=${orgId}`)).data
  });

  const quotesQuery = useQuery({
    queryKey: ["supplier", orgId, "quotations"],
    enabled: Boolean(orgId),
    queryFn: async () => (await apiRequest<QuotationView[]>(`/supplier/quotations?orgId=${orgId}`)).data
  });

  const submitQuoteMutation = useMutation({
    mutationFn: async (rfq: RfqView) =>
      (await apiRequest<QuotationView>(`/supplier/rfqs/${rfq.id}/quotations?orgId=${orgId}`, {
        method: "POST",
        body: JSON.stringify({
          validUntil,
          leadTimeDays: Number(leadDays),
          shippingAmount: Number(shipping),
          items: rfq.items.map((item) => ({
            rfqItemId: item.id,
            unitPrice: Number(prices[item.id] ?? "400"),
            taxRate: Number(taxRates[item.id] ?? "18"),
            quotedQty: item.requestedQty,
            remarks: itemRemarks[item.id] || undefined
          }))
        })
      })).data,
    onSuccess: async (q) => {
      setErr(null);
      setMsg(`Quotation ${q.quoteNumber} submitted (Total INR ${q.totalAmount}).`);
      await queryClient.invalidateQueries({ queryKey: ["supplier", orgId, "rfqs"] });
      await queryClient.invalidateQueries({ queryKey: ["supplier", orgId, "quotations"] });
    },
    onError: (e) => {
      setMsg(null);
      setErr(e instanceof ApiClientError ? e.message : "Failed to submit quotation.");
    }
  });

  return (
    <EnterpriseShell>
      <div className="space-y-8">
        <div>
          <h1 className="font-display text-3xl font-bold text-[#172033]">Supplier RFQs & Quotations</h1>
          <p className="text-sm text-[#64748B]">Respond to invited buyer tenders with itemized unit rates, taxes, shipping, and lead times.</p>
        </div>

        {err && <Alert tone="error">{err}</Alert>}
        {msg && <Alert tone="success">{msg}</Alert>}

        {rfqsQuery.isLoading ? (
          <Skeleton className="h-64 w-full" />
        ) : rfqsQuery.isError ? (
          <Alert tone="warning">{(rfqsQuery.error as Error).message}</Alert>
        ) : (rfqsQuery.data?.length ?? 0) === 0 ? (
          <EmptyState icon={<Scale className="h-6 w-6" />} title="No invited RFQs" description="Buyer tender invitations will appear here once your supplier profile is approved and invited." />
        ) : (
          <div className="space-y-4">
            {rfqsQuery.data?.map((rfq) => (
              <Card key={rfq.id} className="p-6 space-y-4">
                <div className="flex flex-wrap items-center justify-between gap-2">
                  <div>
                    <h2 className="font-display text-lg font-bold text-[#172033]">
                      {rfq.rfqNumber} — {rfq.title}
                    </h2>
                    <p className="text-xs text-[#64748B]">
                      Project: {rfq.projectName} • Deadline: {new Date(rfq.submissionDeadline).toLocaleString()}
                    </p>
                  </div>
                  <Badge tone="sky">{rfq.status}</Badge>
                </div>

                <div className="space-y-2">
                  {rfq.items.map((item) => (
                    <div key={item.id} className="grid sm:grid-cols-12 gap-3 items-center rounded-xl bg-[#F8FAFC] p-3 text-sm">
                      <div className="sm:col-span-4">
                        <div className="font-medium text-[#172033]">{item.description}</div>
                        <div className="text-xs text-[#64748B]">Requested: {item.requestedQty} {item.uomCode}</div>
                      </div>
                      <div className="sm:col-span-3">
                        <Label htmlFor={`price-${item.id}`}>Unit Price (INR)</Label>
                        <Input
                          id={`price-${item.id}`}
                          type="number"
                          value={prices[item.id] ?? "400"}
                          onChange={(e) => setPrices((p) => ({ ...p, [item.id]: e.target.value }))}
                        />
                      </div>
                      <div className="sm:col-span-2">
                        <Label htmlFor={`gst-${item.id}`}>GST %</Label>
                        <Input
                          id={`gst-${item.id}`}
                          type="number"
                          min="0"
                          max="28"
                          value={taxRates[item.id] ?? "18"}
                          onChange={(e) => setTaxRates((t) => ({ ...t, [item.id]: e.target.value }))}
                        />
                      </div>
                      <div className="sm:col-span-3">
                        <Label htmlFor={`rem-${item.id}`}>Spec / Remarks</Label>
                        <Input
                          id={`rem-${item.id}`}
                          placeholder="Grade / Delivery note"
                          value={itemRemarks[item.id] ?? ""}
                          onChange={(e) => setItemRemarks((r) => ({ ...r, [item.id]: e.target.value }))}
                        />
                      </div>
                    </div>
                  ))}
                </div>

                <div className="grid sm:grid-cols-3 gap-3">
                  <div>
                    <Label>Valid Until</Label>
                    <Input type="date" value={validUntil} onChange={(e) => setValidUntil(e.target.value)} />
                  </div>
                  <div>
                    <Label>Lead Time (Days)</Label>
                    <Input type="number" value={leadDays} onChange={(e) => setLeadDays(e.target.value)} />
                  </div>
                  <div>
                    <Label>Shipping (INR)</Label>
                    <Input type="number" value={shipping} onChange={(e) => setShipping(e.target.value)} />
                  </div>
                </div>

                <Button onClick={() => submitQuoteMutation.mutate(rfq)} loading={submitQuoteMutation.isPending}>
                  Submit Quotation
                </Button>
              </Card>
            ))}
          </div>
        )}

        {(quotesQuery.data?.length ?? 0) > 0 && (
          <div className="space-y-3">
            <h2 className="font-display text-xl font-bold text-[#172033]">Submitted Quotations</h2>
            {quotesQuery.data?.map((q) => (
              <Card key={q.id} className="p-4 flex items-center justify-between text-sm">
                <div>
                  <div className="font-semibold text-[#172033]">{q.quoteNumber} ({q.rfqNumber})</div>
                  <div className="text-xs text-[#64748B]">Lead time: {q.leadTimeDays} days • Valid until {q.validUntil}</div>
                </div>
                <div className="text-right">
                  <div className="font-bold text-[#172033]">INR {q.totalAmount}</div>
                  <Badge tone="lavender">{q.status}</Badge>
                </div>
              </Card>
            ))}
          </div>
        )}
      </div>
    </EnterpriseShell>
  );
}
