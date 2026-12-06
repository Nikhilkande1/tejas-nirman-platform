"use client";

import React, { useEffect, useState } from "react";
import { useForm } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import {
  createBranchSchema,
  OrgTypes,
  updateOrganizationSchema,
  type CitySummary,
  type OrganizationBranchSummary,
  type OrganizationSummary
} from "@tejas-nirman/contracts";
import { Alert, Badge, Button, Card, EmptyState, Input, Label, Select, Skeleton } from "@tejas-nirman/ui";
import { Building2 } from "lucide-react";
import { EnterpriseShell } from "@/components/AppShell";
import { ApiClientError, apiRequest } from "@/lib/api-client";
import { AUTH_QUERY_KEY, useAuth } from "@/lib/auth-provider";

type OrgEditForm = {
  name: string;
  orgType: (typeof OrgTypes)[number];
  primaryCityId: string;
  gstin?: string;
  pan?: string;
  version: number;
};

type BranchForm = {
  name: string;
  cityId: string;
  addressLine1: string;
  addressLine2?: string;
  pincode: string;
  isHeadquarters: boolean;
};

export default function OrganizationSettingsPage() {
  const { user, hasPermission } = useAuth();
  const orgId = user?.activeOrganizationId;
  const queryClient = useQueryClient();
  const [orgSuccess, setOrgSuccess] = useState<string | null>(null);
  const [orgError, setOrgError] = useState<string | null>(null);
  const [branchError, setBranchError] = useState<string | null>(null);

  const canUpdateOrg = hasPermission("org:update");
  const canManageBranches = hasPermission("org:branches:manage");

  const citiesQuery = useQuery({
    queryKey: ["reference", "cities"],
    queryFn: async () => (await apiRequest<CitySummary[]>("/reference/cities")).data
  });

  const orgQuery = useQuery({
    queryKey: ["org", orgId, "details"],
    enabled: Boolean(orgId),
    queryFn: async () => (await apiRequest<OrganizationSummary>(`/orgs/${orgId}`)).data
  });

  const branchesQuery = useQuery({
    queryKey: ["org", orgId, "branches"],
    enabled: Boolean(orgId),
    queryFn: async () => (await apiRequest<OrganizationBranchSummary[]>(`/orgs/${orgId}/branches`)).data
  });

  const orgForm = useForm<OrgEditForm>({
    resolver: zodResolver(updateOrganizationSchema)
  });

  const branchForm = useForm<BranchForm>({
    resolver: zodResolver(createBranchSchema),
    defaultValues: { isHeadquarters: false }
  });

  useEffect(() => {
    if (orgQuery.data) {
      orgForm.reset({
        name: orgQuery.data.name,
        orgType: orgQuery.data.orgType,
        primaryCityId: orgQuery.data.primaryCityId,
        gstin: orgQuery.data.gstin ?? "",
        pan: orgQuery.data.pan ?? "",
        version: orgQuery.data.version
      });
    }
  }, [orgQuery.data, orgForm]);

  useEffect(() => {
    const cities = citiesQuery.data;
    if (cities && cities.length > 0 && !branchForm.getValues("cityId")) {
      const pilot = cities.find((c) => c.isPilot) ?? cities[0];
      if (pilot) branchForm.setValue("cityId", pilot.id);
    }
  }, [citiesQuery.data, branchForm]);

  const updateOrgMutation = useMutation({
    mutationFn: async (values: OrgEditForm) =>
      (await apiRequest<OrganizationSummary>(`/orgs/${orgId}`, {
        method: "PATCH",
        body: JSON.stringify(values)
      })).data,
    onSuccess: async (updated) => {
      setOrgError(null);
      setOrgSuccess("Organization settings updated.");
      queryClient.setQueryData(["org", orgId, "details"], updated);
      await queryClient.invalidateQueries({ queryKey: AUTH_QUERY_KEY });
    },
    onError: (err) => {
      setOrgSuccess(null);
      setOrgError(err instanceof ApiClientError ? err.message : "Failed to update organization.");
    }
  });

  const createBranchMutation = useMutation({
    mutationFn: async (values: BranchForm) =>
      (await apiRequest<OrganizationBranchSummary>(`/orgs/${orgId}/branches`, {
        method: "POST",
        body: JSON.stringify(values)
      })).data,
    onSuccess: async () => {
      setBranchError(null);
      branchForm.reset({
        name: "",
        cityId: citiesQuery.data?.[0]?.id ?? "",
        addressLine1: "",
        addressLine2: "",
        pincode: "",
        isHeadquarters: false
      });
      await queryClient.invalidateQueries({ queryKey: ["org", orgId, "branches"] });
      await queryClient.invalidateQueries({ queryKey: ["org", orgId, "dashboard"] });
    },
    onError: (err) => {
      setBranchError(err instanceof ApiClientError ? err.message : "Failed to add branch.");
    }
  });

  return (
    <EnterpriseShell>
      <div className="space-y-8">
        <div>
          <h1 className="font-display text-3xl font-bold text-[#172033]">Organization Settings</h1>
          <p className="text-sm text-[#64748B]">
            Manage corporate profile, tax identifiers (GSTIN/PAN), and regional office branches.
          </p>
        </div>

        {orgQuery.isLoading ? (
          <Skeleton className="h-72 w-full" />
        ) : orgQuery.isError ? (
          <Alert tone="error">Unable to load organization settings.</Alert>
        ) : (
          <Card className="p-6 space-y-5">
            <div className="flex items-center justify-between">
              <h2 className="font-display text-lg font-bold text-[#172033]">Profile & Compliance</h2>
              <Badge tone="neutral">Version {orgQuery.data?.version}</Badge>
            </div>

            {!canUpdateOrg && (
              <Alert tone="info">
                Read-only view: your current role does not include <code>org:update</code> permission.
              </Alert>
            )}
            {orgError && <Alert tone="error">{orgError}</Alert>}
            {orgSuccess && <Alert tone="success">{orgSuccess}</Alert>}

            <form
              onSubmit={orgForm.handleSubmit((vals) => updateOrgMutation.mutate(vals))}
              className="grid gap-4 sm:grid-cols-2"
              noValidate
            >
              <div className="sm:col-span-2">
                <Label htmlFor="set-name" required>Organization Name</Label>
                <Input
                  id="set-name"
                  disabled={!canUpdateOrg}
                  hasError={Boolean(orgForm.formState.errors.name)}
                  {...orgForm.register("name")}
                />
                {orgForm.formState.errors.name && (
                  <p className="mt-1 text-xs text-rose-600">{orgForm.formState.errors.name.message}</p>
                )}
              </div>

              <div>
                <Label htmlFor="set-type" required>Organization Type</Label>
                <Select id="set-type" disabled={!canUpdateOrg} {...orgForm.register("orgType")}>
                  <option value="BUILDER_DEVELOPER">Builder / Developer</option>
                  <option value="CONTRACTOR">General Contractor</option>
                  <option value="ARCHITECT_FIRM">Architecture & Design Firm</option>
                  <option value="STRUCTURAL_ENGINEER">Structural Engineering Practice</option>
                  <option value="INTERIOR_DESIGNER">Interior Design Studio</option>
                  <option value="CONSTRUCTION_SERVICE">Construction & Maintenance Service Provider</option>
                  <option value="PROPERTY_DEVELOPER">Property Developer & Leasing Operator</option>
                  <option value="ENTERPRISE_BUYER">Enterprise Buyer</option>
                  <option value="SUPPLIER">Material Supplier</option>
                  <option value="MANUFACTURER">Building Material Manufacturer</option>
                  <option value="MATERIAL_DEALER">Authorized Material Dealer</option>
                  <option value="DISTRIBUTOR">Regional Distributor</option>
                  <option value="FINANCE_PARTNER">Banking & Finance Partner</option>
                </Select>
              </div>

              <div>
                <Label htmlFor="set-city" required>Primary City</Label>
                <Select id="set-city" disabled={!canUpdateOrg} {...orgForm.register("primaryCityId")}>
                  {citiesQuery.data?.map((city) => (
                    <option key={city.id} value={city.id}>
                      {city.name}, {city.stateCode}
                    </option>
                  ))}
                </Select>
              </div>

              <div>
                <Label htmlFor="set-gstin">GSTIN</Label>
                <Input
                  id="set-gstin"
                  disabled={!canUpdateOrg}
                  hasError={Boolean(orgForm.formState.errors.gstin)}
                  {...orgForm.register("gstin")}
                />
                {orgForm.formState.errors.gstin && (
                  <p className="mt-1 text-xs text-rose-600">{orgForm.formState.errors.gstin.message}</p>
                )}
              </div>

              <div>
                <Label htmlFor="set-pan">PAN</Label>
                <Input
                  id="set-pan"
                  disabled={!canUpdateOrg}
                  hasError={Boolean(orgForm.formState.errors.pan)}
                  {...orgForm.register("pan")}
                />
                {orgForm.formState.errors.pan && (
                  <p className="mt-1 text-xs text-rose-600">{orgForm.formState.errors.pan.message}</p>
                )}
              </div>

              {canUpdateOrg && (
                <div className="sm:col-span-2 pt-2">
                  <Button type="submit" loading={updateOrgMutation.isPending}>
                    Save Organization Changes
                  </Button>
                </div>
              )}
            </form>
          </Card>
        )}

        <div className="grid gap-6 lg:grid-cols-12">
          <div className="lg:col-span-7 space-y-4">
            <h2 className="font-display text-xl font-bold text-[#172033]">Branches</h2>
            {branchesQuery.isLoading ? (
              <Skeleton className="h-44 w-full" />
            ) : branchesQuery.data && branchesQuery.data.length === 0 ? (
              <EmptyState
                icon={<Building2 className="h-6 w-6" />}
                title="No branches added"
                description="Add regional offices or site offices for multi-city operations."
              />
            ) : (
              <div className="space-y-3">
                {branchesQuery.data?.map((branch) => (
                  <Card key={branch.id} className="p-4 flex items-start justify-between gap-4">
                    <div className="space-y-1">
                      <div className="flex items-center gap-2">
                        <h3 className="font-semibold text-[#172033]">{branch.name}</h3>
                        {branch.isHeadquarters && <Badge tone="sage">HQ</Badge>}
                      </div>
                      <p className="text-sm text-[#64748B]">
                        {branch.addressLine1}
                        {branch.addressLine2 ? `, ${branch.addressLine2}` : ""}
                      </p>
                      <p className="text-xs font-medium text-[#6685F0]">
                        {branch.cityName} — {branch.pincode}
                      </p>
                    </div>
                  </Card>
                ))}
              </div>
            )}
          </div>

          {canManageBranches && (
            <div className="lg:col-span-5">
              <Card tone="sky" className="p-6 space-y-4">
                <h3 className="font-display text-lg font-bold text-[#172033]">Add Branch</h3>
                {branchError && <Alert tone="error">{branchError}</Alert>}
                <form
                  onSubmit={branchForm.handleSubmit((vals) => createBranchMutation.mutate(vals))}
                  className="space-y-3"
                  noValidate
                >
                  <div>
                    <Label htmlFor="br-name" required>Branch Name</Label>
                    <Input id="br-name" placeholder="Gachibowli Site Office" {...branchForm.register("name")} />
                    {branchForm.formState.errors.name && (
                      <p className="mt-1 text-xs text-rose-600">{branchForm.formState.errors.name.message}</p>
                    )}
                  </div>
                  <div>
                    <Label htmlFor="br-city" required>City</Label>
                    <Select id="br-city" {...branchForm.register("cityId")}>
                      {citiesQuery.data?.map((c) => (
                        <option key={c.id} value={c.id}>{c.name}</option>
                      ))}
                    </Select>
                  </div>
                  <div>
                    <Label htmlFor="br-addr1" required>Address Line 1</Label>
                    <Input id="br-addr1" {...branchForm.register("addressLine1")} />
                    {branchForm.formState.errors.addressLine1 && (
                      <p className="mt-1 text-xs text-rose-600">{branchForm.formState.errors.addressLine1.message}</p>
                    )}
                  </div>
                  <div>
                    <Label htmlFor="br-pin" required>Pincode</Label>
                    <Input id="br-pin" placeholder="500032" {...branchForm.register("pincode")} />
                    {branchForm.formState.errors.pincode && (
                      <p className="mt-1 text-xs text-rose-600">{branchForm.formState.errors.pincode.message}</p>
                    )}
                  </div>
                  <Button type="submit" className="w-full" loading={createBranchMutation.isPending}>
                    Add Branch
                  </Button>
                </form>
              </Card>
            </div>
          )}
        </div>
      </div>
    </EnterpriseShell>
  );
}
