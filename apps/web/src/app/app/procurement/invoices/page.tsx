"use client";

import React, { useState } from "react";
import Link from "next/link";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import type { SupplierInvoiceView } from "@tejas-nirman/contracts";
import { Alert, Badge, Button, Card, EmptyState, Skeleton } from "@tejas-nirman/ui";
import { Receipt } from "lucide-react";
import { EnterpriseShell } from "@/components/AppShell";
import { ApiClientError, apiRequest } from "@/lib/api-client";
import { useAuth } from "@/lib/auth-provider";

export default function BuyerInvoicesPage() {
  const { user, hasPermission } = useAuth();
  const orgId = user?.activeOrganizationId;
  const queryClient = useQueryClient();
  const canApprove = hasPermission("po:approve");
  const [err, setErr] = useState<string | null>(null);

  const invoicesQuery = useQuery({
    queryKey: ["org", orgId, "invoices"],
    enabled: Boolean(orgId),
    queryFn: async () => (await apiRequest<SupplierInvoiceView[]>(`/orgs/${orgId}/invoices`)).data
  });

  const reconcileMutation = useMutation({
    mutationFn: async (invoiceId: string) =>
      apiRequest(`/orgs/${orgId}/invoices/${invoiceId}/reconcile`, { method: "POST" }),
    onSuccess: async () => {
      setErr(null);
      await queryClient.invalidateQueries({ queryKey: ["org", orgId, "invoices"] });
      await queryClient.invalidateQueries({ queryKey: ["org", orgId, "projects"] });
    },
    onError: (e) => setErr(e instanceof ApiClientError ? e.message : "Reconciliation failed.")
  });

  return (
    <EnterpriseShell>
      <div className="space-y-8">
        <div>
          <h1 className="font-display text-3xl font-bold text-[#172033]">Supplier Invoices & 3-Way Reconciliation</h1>
          <p className="text-sm text-[#64748B]">Verify supplier invoices against PO rates and site-accepted delivery quantities.</p>
        </div>

        {err && <Alert tone="error">{err}</Alert>}

        {invoicesQuery.isLoading ? (
          <Skeleton className="h-48 w-full" />
        ) : (invoicesQuery.data?.length ?? 0) === 0 ? (
          <EmptyState icon={<Receipt className="h-6 w-6" />} title="No supplier invoices" description="Invoices submitted by suppliers for issued POs will appear here." />
        ) : (
          <div className="space-y-3">
            {invoicesQuery.data?.map((inv) => (
              <Card key={inv.id} className="p-5 flex flex-wrap items-center justify-between gap-4">
                <div className="space-y-1">
                  <div className="flex items-center gap-2">
                    <span className="font-semibold text-[#172033]">{inv.invoiceNumber}</span>
                    <Badge tone={inv.reconciliationStatus === "APPROVED_FOR_PAYMENT" ? "sage" : inv.reconciliationStatus === "DISCREPANCY" ? "rose" : "sky"}>
                      {inv.reconciliationStatus}
                    </Badge>
                  </div>
                  <p className="text-xs text-[#64748B]">
                    {inv.supplierLegalName} • {inv.poNumber} • Total: <strong>INR {inv.totalAmount}</strong>
                  </p>
                  {inv.reconciliationNotes && <p className="text-xs text-[#172033]">{inv.reconciliationNotes}</p>}
                </div>
                {canApprove && inv.reconciliationStatus === "SUBMITTED" && (
                  <Button size="sm" onClick={() => reconcileMutation.mutate(inv.id)}>
                    Run 3-Way Reconciliation
                  </Button>
                )}
                {inv.reconciliationStatus === "APPROVED_FOR_PAYMENT" && (
                  <Link href="/app/payments">
                    <Button size="sm" variant="outline">
                      Open Payments Ledger
                    </Button>
                  </Link>
                )}
              </Card>
            ))}
          </div>
        )}
      </div>
    </EnterpriseShell>
  );
}
