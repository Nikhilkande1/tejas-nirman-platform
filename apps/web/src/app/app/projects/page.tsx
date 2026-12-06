"use client";

import React, { useEffect, useState } from "react";
import Link from "next/link";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import type { CitySummary, ProjectView } from "@tejas-nirman/contracts";
import { Alert, Badge, Button, Card, EmptyState, Input, Label, Select, Skeleton } from "@tejas-nirman/ui";
import { FolderKanban } from "lucide-react";
import { EnterpriseShell } from "@/components/AppShell";
import { ApiClientError, apiRequest } from "@/lib/api-client";
import { useAuth } from "@/lib/auth-provider";

export default function ProjectsPage() {
  const { user, hasPermission } = useAuth();
  const orgId = user?.activeOrganizationId;
  const queryClient = useQueryClient();
  const canManage = hasPermission("project:manage");

  const [code, setCode] = useState("");
  const [name, setName] = useState("");
  const [cityId, setCityId] = useState("");
  const [siteAddress, setSiteAddress] = useState("");
  const [totalBudget, setTotalBudget] = useState("25000000");
  const [err, setErr] = useState<string | null>(null);

  const citiesQuery = useQuery({
    queryKey: ["reference", "cities"],
    queryFn: async () => (await apiRequest<CitySummary[]>("/reference/cities")).data
  });

  const projectsQuery = useQuery({
    queryKey: ["org", orgId, "projects"],
    enabled: Boolean(orgId),
    queryFn: async () => (await apiRequest<ProjectView[]>(`/orgs/${orgId}/projects`)).data
  });

  useEffect(() => {
    if (citiesQuery.data && !cityId) {
      const pilot = citiesQuery.data.find((c) => c.isPilot) ?? citiesQuery.data[0];
      if (pilot) setCityId(pilot.id);
    }
  }, [citiesQuery.data, cityId]);

  const createMutation = useMutation({
    mutationFn: async () =>
      (await apiRequest<ProjectView>(`/orgs/${orgId}/projects`, {
        method: "POST",
        body: JSON.stringify({ code, name, cityId, siteAddress, totalBudget: Number(totalBudget) })
      })).data,
    onSuccess: async () => {
      setErr(null);
      setCode("");
      setName("");
      setSiteAddress("");
      await queryClient.invalidateQueries({ queryKey: ["org", orgId, "projects"] });
    },
    onError: (e) => setErr(e instanceof ApiClientError ? e.message : "Failed to create project.")
  });

  return (
    <EnterpriseShell>
      <div className="space-y-8">
        <div>
          <h1 className="font-display text-3xl font-bold text-[#172033]">Construction Projects</h1>
          <p className="text-sm text-[#64748B]">Manage active sites, budgets, and downstream BOQ/RFQ procurement.</p>
        </div>

        {err && <Alert tone="error">{err}</Alert>}

        <div className="grid gap-6 lg:grid-cols-12">
          <div className={canManage ? "lg:col-span-7 space-y-3" : "lg:col-span-12 space-y-3"}>
            {projectsQuery.isLoading ? (
              <Skeleton className="h-56 w-full" />
            ) : (projectsQuery.data?.length ?? 0) === 0 ? (
              <EmptyState icon={<FolderKanban className="h-6 w-6" />} title="No projects yet" description="Create your first construction project to start building BOQs and issuing RFQs." />
            ) : (
              projectsQuery.data?.map((p) => (
                <Card key={p.id} className="p-5 space-y-2">
                  <div className="flex items-center justify-between">
                    <div>
                      <span className="font-mono text-xs font-semibold text-[#6685F0]">{p.code}</span>
                      <h2 className="font-display text-lg font-bold text-[#172033]">{p.name}</h2>
                    </div>
                    <Badge tone="sage">{p.status}</Badge>
                  </div>
                  <p className="text-xs text-[#64748B]">{p.siteAddress} • {p.cityName}</p>
                  <div className="flex flex-wrap items-center justify-between gap-4 pt-2 border-t border-slate-100 text-xs">
                    <div className="flex gap-6">
                      <span>Budget: <strong>INR {p.totalBudget.toLocaleString()}</strong></span>
                      <span>Actual Spend: <strong>INR {p.actualSpend.toLocaleString()}</strong></span>
                    </div>
                    <Link href={`/app/construction?projectId=${p.id}`} className="font-semibold text-[#5D7CE6] hover:underline">
                      Open Execution &amp; Billing →
                    </Link>
                  </div>
                </Card>
              ))
            )}
          </div>

          {canManage && (
            <Card tone="sky" className="lg:col-span-5 p-6 space-y-3">
              <h2 className="font-display text-lg font-bold text-[#172033]">Create Project</h2>
              <div>
                <Label htmlFor="prj-code" required>Project Code</Label>
                <Input id="prj-code" placeholder="HYD-PRJ-01" value={code} onChange={(e) => setCode(e.target.value)} />
              </div>
              <div>
                <Label htmlFor="prj-name" required>Project Name</Label>
                <Input id="prj-name" placeholder="Kokapet Residential Tower" value={name} onChange={(e) => setName(e.target.value)} />
              </div>
              <div>
                <Label htmlFor="prj-city" required>City</Label>
                <Select id="prj-city" value={cityId} onChange={(e) => setCityId(e.target.value)}>
                  {citiesQuery.data?.map((c) => <option key={c.id} value={c.id}>{c.name}, {c.stateCode}</option>)}
                </Select>
              </div>
              <div>
                <Label htmlFor="prj-addr" required>Site Address</Label>
                <Input id="prj-addr" placeholder="Plot 18, Kokapet SEZ Road" value={siteAddress} onChange={(e) => setSiteAddress(e.target.value)} />
              </div>
              <div>
                <Label htmlFor="prj-budget" required>Total Budget (INR)</Label>
                <Input id="prj-budget" type="number" value={totalBudget} onChange={(e) => setTotalBudget(e.target.value)} />
              </div>
              <Button className="w-full" onClick={() => createMutation.mutate()} loading={createMutation.isPending}>
                Create Project
              </Button>
            </Card>
          )}
        </div>
      </div>
    </EnterpriseShell>
  );
}
