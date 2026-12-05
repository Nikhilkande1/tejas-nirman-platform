"use client";

import React, { useMemo, useState } from "react";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import type {
  PaymentGatewayStatusView,
  PaymentOrderView,
  ProjectView,
  SupplierInvoiceView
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
import { Landmark, ShieldCheck } from "lucide-react";
import { EnterpriseShell } from "@/components/AppShell";
import { ApiClientError, apiRequest } from "@/lib/api-client";
import { useAuth } from "@/lib/auth-provider";

const STATUS_TONE: Record<string, "sky" | "sage" | "rose" | "lavender" | "peach"> = {
  CREATED: "sky",
  PENDING: "sky",
  SUCCEEDED: "sage",
  FAILED: "rose",
  REFUNDED: "lavender",
  GATEWAY_UNAVAILABLE: "peach"
};

export default function PaymentsLedgerPage() {
  const { user, hasPermission } = useAuth();
  const orgId = user?.activeOrganizationId;
  const queryClient = useQueryClient();
  const canManage = hasPermission("procurement:manage");

  const [invoiceId, setInvoiceId] = useState("");
  const [projectId, setProjectId] = useState("");
  const [amountInr, setAmountInr] = useState("");
  const [purpose, setPurpose] = useState("Reconciled supplier invoice payment");
  const [msg, setMsg] = useState<string | null>(null);
  const [err, setErr] = useState<string | null>(null);

  const gatewayQuery = useQuery({
    queryKey: ["payments", "gateway-status"],
    queryFn: async () => (await apiRequest<PaymentGatewayStatusView>("/payments/gateway-status")).data
  });

  const ordersQuery = useQuery({
    queryKey: ["org", orgId, "payments"],
    enabled: Boolean(orgId),
    queryFn: async () => (await apiRequest<PaymentOrderView[]>(`/orgs/${orgId}/payments`)).data
  });

  const invoicesQuery = useQuery({
    queryKey: ["org", orgId, "invoices"],
    enabled: Boolean(orgId),
    queryFn: async () => (await apiRequest<SupplierInvoiceView[]>(`/orgs/${orgId}/invoices`)).data
  });

  const projectsQuery = useQuery({
    queryKey: ["org", orgId, "projects"],
    enabled: Boolean(orgId),
    queryFn: async () => (await apiRequest<ProjectView[]>(`/orgs/${orgId}/projects`)).data
  });

  const approvedInvoices = useMemo(
    () => (invoicesQuery.data ?? []).filter((inv) => inv.reconciliationStatus === "APPROVED_FOR_PAYMENT"),
    [invoicesQuery.data]
  );

  const createOrderMutation = useMutation({
    mutationFn: async () => {
      const idempotencyKey =
        typeof crypto !== "undefined" && typeof crypto.randomUUID === "function"
          ? `pay_${crypto.randomUUID()}`
          : `pay_${Date.now()}_${Math.random().toString(36).slice(2, 10)}`;

      return (
        await apiRequest<PaymentOrderView>(`/orgs/${orgId}/payments/orders`, {
          method: "POST",
          body: JSON.stringify({
            invoiceId: invoiceId || undefined,
            projectId: !invoiceId && projectId ? projectId : undefined,
            amountInr: !invoiceId && amountInr ? Number(amountInr) : undefined,
            idempotencyKey,
            purpose
          })
        })
      ).data;
    },
    onSuccess: async (created) => {
      setErr(null);
      setMsg(`Recorded server payment order ${created.orderReference} with status ${created.status}.`);
      setAmountInr("");
      await queryClient.invalidateQueries({ queryKey: ["org", orgId, "payments"] });
    },
    onError: (e) => {
      setMsg(null);
      setErr(e instanceof ApiClientError ? e.message : "Failed to initialize payment order.");
    }
  });

  return (
    <EnterpriseShell>
      <div className="space-y-8">
        <div>
          <h1 className="font-display text-3xl font-bold text-[#172033]">
            Payments & Escrow Settlement Ledger
          </h1>
          <p className="text-sm text-[#64748B] mt-1">
            Server-side payment orders, idempotency protection, and cryptographic webhook verification logs.
          </p>
        </div>

        {gatewayQuery.data && (
          <Alert tone={gatewayQuery.data.liveGatewayConfigured ? "success" : "info"}>
            <div className="flex flex-wrap items-center justify-between gap-2">
              <span>
                <strong>Gateway Mode ({gatewayQuery.data.gatewayMode}):</strong> {gatewayQuery.data.notice}
              </span>
              <Badge tone={gatewayQuery.data.webhookSigningConfigured ? "sage" : "peach"}>
                {gatewayQuery.data.webhookSigningConfigured ? "HMAC Webhook Active" : "Gateway Unconfigured"}
              </Badge>
            </div>
          </Alert>
        )}

        {msg && <Alert tone="success">{msg}</Alert>}
        {err && <Alert tone="error">{err}</Alert>}

        <div className="grid gap-6 lg:grid-cols-12">
          <div className={canManage ? "lg:col-span-7 space-y-3" : "lg:col-span-12 space-y-3"}>
            {ordersQuery.isLoading ? (
              <Skeleton className="h-56 w-full" />
            ) : (ordersQuery.data?.length ?? 0) === 0 ? (
              <EmptyState
                icon={<Landmark className="h-6 w-6" />}
                title="No payment orders initialized"
                description="Reconcile a supplier invoice or select a construction project to initiate a server-tracked payment order."
              />
            ) : (
              ordersQuery.data?.map((order) => (
                <Card key={order.id} className="p-5 space-y-3">
                  <div className="flex flex-wrap items-start justify-between gap-3">
                    <div>
                      <div className="flex flex-wrap items-center gap-2">
                        <span className="font-mono text-xs font-semibold text-[#6685F0]">
                          {order.orderReference}
                        </span>
                        <Badge tone={STATUS_TONE[order.status] ?? "sky"}>{order.status}</Badge>
                        <Badge tone="lavender">{order.gatewayMode}</Badge>
                      </div>
                      <p className="font-semibold text-[#172033] mt-1">{order.purpose}</p>
                      <p className="text-xs text-[#64748B]">
                        {order.invoiceNumber ? `Invoice: ${order.invoiceNumber} • ` : ""}
                        {order.projectCode ? `Project: ${order.projectCode} • ` : ""}
                        Idempotency: <span className="font-mono">{order.idempotencyKey}</span>
                      </p>
                    </div>
                    <div className="text-right">
                      <p className="font-display text-lg font-bold text-[#172033]">
                        INR {order.amountInr.toLocaleString()}
                      </p>
                      <p className="text-[11px] text-[#64748B]">
                        {new Date(order.createdAt).toLocaleString()}
                      </p>
                    </div>
                  </div>

                  {order.failureReason && (
                    <p className="rounded-lg bg-amber-50/80 border border-amber-200 px-3 py-2 text-xs text-amber-900">
                      {order.failureReason}
                    </p>
                  )}

                  {order.transactions.length > 0 && (
                    <div className="border-t border-slate-100 pt-2.5 space-y-1.5">
                      <p className="text-[11px] font-semibold uppercase tracking-wider text-[#64748B]">
                        Transaction Events ({order.transactions.length})
                      </p>
                      {order.transactions.map((tx) => (
                        <div
                          key={tx.id}
                          className="flex flex-wrap items-center justify-between gap-2 text-xs text-[#334155]"
                        >
                          <span className="inline-flex items-center gap-1.5">
                            <ShieldCheck className="h-3.5 w-3.5 text-[#1D6B42]" />
                            {tx.eventType} ({tx.status})
                          </span>
                          <span className="font-mono text-[11px] text-[#64748B]">
                            {tx.providerEventId} • sig={tx.signatureVerified ? "verified" : "unverified"}
                          </span>
                        </div>
                      ))}
                    </div>
                  )}
                </Card>
              ))
            )}
          </div>

          {canManage && (
            <Card tone="sky" className="lg:col-span-5 p-6 space-y-4">
              <h2 className="font-display text-lg font-bold text-[#172033]">
                Create Server Payment Order
              </h2>
              <p className="text-xs text-[#64748B]">
                Invoice totals are locked server-side. Payment settlement changes only via signed gateway webhooks.
              </p>

              <div>
                <Label htmlFor="pay-inv">Approved Supplier Invoice (Optional)</Label>
                <Select
                  id="pay-inv"
                  value={invoiceId}
                  onChange={(e) => setInvoiceId(e.target.value)}
                >
                  <option value="">Manual Project Milestone Payment</option>
                  {approvedInvoices.map((inv) => (
                    <option key={inv.id} value={inv.id}>
                      {inv.invoiceNumber} — INR {inv.totalAmount.toLocaleString()} ({inv.supplierLegalName})
                    </option>
                  ))}
                </Select>
              </div>

              {!invoiceId && (
                <>
                  <div>
                    <Label htmlFor="pay-proj">Project</Label>
                    <Select
                      id="pay-proj"
                      value={projectId}
                      onChange={(e) => setProjectId(e.target.value)}
                    >
                      <option value="">Select project (optional)</option>
                      {(projectsQuery.data ?? []).map((p) => (
                        <option key={p.id} value={p.id}>
                          {p.code} — {p.name}
                        </option>
                      ))}
                    </Select>
                  </div>

                  <div>
                    <Label htmlFor="pay-amt" required>Amount (INR)</Label>
                    <Input
                      id="pay-amt"
                      type="number"
                      min="1"
                      placeholder="50000"
                      value={amountInr}
                      onChange={(e) => setAmountInr(e.target.value)}
                    />
                  </div>
                </>
              )}

              <div>
                <Label htmlFor="pay-purpose" required>Purpose</Label>
                <Input
                  id="pay-purpose"
                  value={purpose}
                  onChange={(e) => setPurpose(e.target.value)}
                />
              </div>

              <Button
                className="w-full"
                loading={createOrderMutation.isPending}
                disabled={
                  !purpose.trim() || (!invoiceId && (!amountInr || Number(amountInr) < 1))
                }
                onClick={() => createOrderMutation.mutate()}
              >
                Initialize Payment Order
              </Button>
            </Card>
          )}
        </div>
      </div>
    </EnterpriseShell>
  );
}
