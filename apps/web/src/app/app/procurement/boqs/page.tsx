"use client";

import React, { useEffect, useState } from "react";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import type { BoqView, CategoryView, ProjectView, UomView } from "@tejas-nirman/contracts";
import { Alert, Badge, Button, Card, EmptyState, Input, Label, Select, Skeleton } from "@tejas-nirman/ui";
import { FileSpreadsheet, Lock } from "lucide-react";
import { EnterpriseShell } from "@/components/AppShell";
import { ApiClientError, apiRequest } from "@/lib/api-client";
import { useAuth } from "@/lib/auth-provider";

export default function BoqsPage() {
  const { user, hasPermission } = useAuth();
  const orgId = user?.activeOrganizationId;
  const queryClient = useQueryClient();
  const canManage = hasPermission("procurement:manage");

  const [projectId, setProjectId] = useState("");
  const [title, setTitle] = useState("");
  const [sectionTitle, setSectionTitle] = useState("Structural & Concrete");
  const [itemCode, setItemCode] = useState("CEM-001");
  const [description, setDescription] = useState("OPC 53 Grade Cement");
  const [categoryId, setCategoryId] = useState("");
  const [uomCode, setUomCode] = useState("BAG");
  const [estimatedQty, setEstimatedQty] = useState("200");
  const [targetRate, setTargetRate] = useState("420");
  const [err, setErr] = useState<string | null>(null);
  const [msg, setMsg] = useState<string | null>(null);

  const projectsQuery = useQuery({
    queryKey: ["org", orgId, "projects"],
    enabled: Boolean(orgId),
    queryFn: async () => (await apiRequest<ProjectView[]>(`/orgs/${orgId}/projects`)).data
  });
  const boqsQuery = useQuery({
    queryKey: ["org", orgId, "boqs"],
    enabled: Boolean(orgId),
    queryFn: async () => (await apiRequest<BoqView[]>(`/orgs/${orgId}/boqs`)).data
  });
  const categoriesQuery = useQuery({
    queryKey: ["catalog", "categories"],
    queryFn: async () => (await apiRequest<CategoryView[]>("/catalog/categories")).data
  });
  const uomsQuery = useQuery({
    queryKey: ["catalog", "uoms"],
    queryFn: async () => (await apiRequest<UomView[]>("/catalog/uoms")).data
  });

  useEffect(() => {
    if (projectsQuery.data?.[0] && !projectId) setProjectId(projectsQuery.data[0].id);
    if (categoriesQuery.data?.[0] && !categoryId) setCategoryId(categoriesQuery.data[0].id);
  }, [projectsQuery.data, categoriesQuery.data, projectId, categoryId]);

  const createBoqMutation = useMutation({
    mutationFn: async () =>
      (await apiRequest<BoqView>(`/orgs/${orgId}/projects/${projectId}/boqs`, {
        method: "POST",
        body: JSON.stringify({
          title,
          sections: [
            {
              code: "SEC-01",
              title: sectionTitle,
              items: [
                {
                  itemCode,
                  description,
                  categoryId,
                  uomCode,
                  estimatedQty: Number(estimatedQty),
                  wastagePercent: 2,
                  targetUnitRate: Number(targetRate)
                }
              ]
            }
          ]
        })
      })).data,
    onSuccess: async (created) => {
      setErr(null);
      setMsg(`BOQ v${created.versionNumber} created.`);
      setTitle("");
      await queryClient.invalidateQueries({ queryKey: ["org", orgId, "boqs"] });
    },
    onError: (e) => {
      setMsg(null);
      setErr(e instanceof ApiClientError ? e.message : "Unable to create BOQ.");
    }
  });

  const lockMutation = useMutation({
    mutationFn: async (boqId: string) =>
      apiRequest(`/orgs/${orgId}/boqs/${boqId}/lock`, { method: "POST" }),
    onSuccess: async () => {
      setMsg("BOQ locked for RFQ issuance.");
      await queryClient.invalidateQueries({ queryKey: ["org", orgId, "boqs"] });
    }
  });

  return (
    <EnterpriseShell>
      <div className="space-y-8">
        <div>
          <h1 className="font-display text-3xl font-bold text-[#172033]">Bills of Quantities (BOQ)</h1>
          <p className="text-sm text-[#64748B]">Create versioned project BOQs with section line items, UOMs, and audit-tracked quantities.</p>
        </div>

        {err && <Alert tone="error">{err}</Alert>}
        {msg && <Alert tone="success">{msg}</Alert>}

        <div className="grid gap-6 lg:grid-cols-12">
          <div className={canManage ? "lg:col-span-7 space-y-4" : "lg:col-span-12 space-y-4"}>
            {boqsQuery.isLoading ? (
              <Skeleton className="h-60 w-full" />
            ) : (boqsQuery.data?.length ?? 0) === 0 ? (
              <EmptyState icon={<FileSpreadsheet className="h-6 w-6" />} title="No BOQs created" description="Create a versioned BOQ for a project to begin inviting suppliers via RFQ." />
            ) : (
              boqsQuery.data?.map((boq) => (
                <Card key={boq.id} className="p-5 space-y-3">
                  <div className="flex items-start justify-between gap-3">
                    <div>
                      <div className="flex flex-wrap items-center gap-2">
                        <h2 className="font-display text-lg font-bold text-[#172033]">{boq.title}</h2>
                        <Badge tone="lavender">v{boq.versionNumber}</Badge>
                        <Badge tone={boq.status === "LOCKED" ? "sage" : "peach"}>{boq.status}</Badge>
                        {boq.sourceDesignId && (
                          <Badge tone="peach">
                            3D Design v{boq.sourceDesignVersionNumber ?? 1} · Estimate Only
                          </Badge>
                        )}
                      </div>
                      <p className="text-xs text-[#64748B]">Project: {boq.projectName}</p>
                      {boq.notes && <p className="mt-1 text-[11px] text-amber-800">{boq.notes}</p>}
                    </div>
                    {canManage && boq.status === "DRAFT" && (
                      <Button size="sm" variant="outline" onClick={() => lockMutation.mutate(boq.id)}>
                        <Lock className="h-3.5 w-3.5" />
                        Lock BOQ
                      </Button>
                    )}
                  </div>

                  {boq.sections.map((sec) => (
                    <div key={sec.id} className="rounded-xl bg-[#F8FAFC] p-3 space-y-1.5">
                      <div className="text-xs font-semibold text-[#172033]">{sec.code} — {sec.title}</div>
                      {sec.items.map((item) => (
                        <div key={item.id} className="flex justify-between text-xs text-[#64748B]">
                          <span>{item.itemCode}: {item.description}</span>
                          <span>{item.estimatedQty} {item.uomCode} @ INR {item.targetUnitRate}</span>
                        </div>
                      ))}
                    </div>
                  ))}
                </Card>
              ))
            )}
          </div>

          {canManage && (
            <Card tone="lavender" className="lg:col-span-5 p-6 space-y-3">
              <h2 className="font-display text-lg font-bold text-[#172033]">New BOQ Version</h2>
              <div>
                <Label>Project</Label>
                <Select value={projectId} onChange={(e) => setProjectId(e.target.value)}>
                  {projectsQuery.data?.map((p) => <option key={p.id} value={p.id}>{p.code} — {p.name}</option>)}
                </Select>
              </div>
              <div>
                <Label>BOQ Title</Label>
                <Input placeholder="Phase 1 Concrete & Steel" value={title} onChange={(e) => setTitle(e.target.value)} />
              </div>
              <div>
                <Label>Section Title</Label>
                <Input value={sectionTitle} onChange={(e) => setSectionTitle(e.target.value)} />
              </div>
              <div className="grid grid-cols-2 gap-3">
                <div>
                  <Label>Item Code</Label>
                  <Input value={itemCode} onChange={(e) => setItemCode(e.target.value)} />
                </div>
                <div>
                  <Label>Category</Label>
                  <Select value={categoryId} onChange={(e) => setCategoryId(e.target.value)}>
                    {categoriesQuery.data?.map((c) => <option key={c.id} value={c.id}>{c.name}</option>)}
                  </Select>
                </div>
              </div>
              <div>
                <Label>Line Item Description</Label>
                <Input value={description} onChange={(e) => setDescription(e.target.value)} />
              </div>
              <div className="grid grid-cols-3 gap-2">
                <div>
                  <Label>Qty</Label>
                  <Input type="number" value={estimatedQty} onChange={(e) => setEstimatedQty(e.target.value)} />
                </div>
                <div>
                  <Label>UOM</Label>
                  <Select value={uomCode} onChange={(e) => setUomCode(e.target.value)}>
                    {uomsQuery.data?.map((u) => <option key={u.code} value={u.code}>{u.code}</option>)}
                  </Select>
                </div>
                <div>
                  <Label>Target Rate</Label>
                  <Input type="number" value={targetRate} onChange={(e) => setTargetRate(e.target.value)} />
                </div>
              </div>
              <Button className="w-full" disabled={!projectId || !title} onClick={() => createBoqMutation.mutate()} loading={createBoqMutation.isPending}>
                Create BOQ Version
              </Button>
            </Card>
          )}
        </div>
      </div>
    </EnterpriseShell>
  );
}
