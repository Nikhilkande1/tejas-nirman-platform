"use client";

import React, { useEffect, useState } from "react";
import { useRouter } from "next/navigation";
import { useForm } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import { useQuery, useQueryClient } from "@tanstack/react-query";
import {
  createOrganizationSchema,
  OrgTypes,
  type CitySummary,
  type OrganizationSummary
} from "@tejas-nirman/contracts";
import { Alert, Button, Card, Input, Label, Select, Skeleton } from "@tejas-nirman/ui";
import { EnterpriseShell } from "@/components/AppShell";
import { ApiClientError, apiRequest } from "@/lib/api-client";
import { AUTH_QUERY_KEY } from "@/lib/auth-provider";

type OnboardingForm = {
  name: string;
  orgType: (typeof OrgTypes)[number];
  primaryCityId: string;
  gstin?: string;
  pan?: string;
  hqBranchName: string;
  addressLine1: string;
  addressLine2?: string;
  pincode: string;
};

export default function OrganizationOnboardingPage() {
  const router = useRouter();
  const queryClient = useQueryClient();
  const [serverError, setServerError] = useState<string | null>(null);

  const citiesQuery = useQuery({
    queryKey: ["reference", "cities"],
    queryFn: async () => (await apiRequest<CitySummary[]>("/reference/cities")).data
  });

  const {
    register,
    handleSubmit,
    setValue,
    watch,
    formState: { errors, isSubmitting }
  } = useForm<OnboardingForm>({
    resolver: zodResolver(createOrganizationSchema),
    defaultValues: {
      orgType: "BUILDER_DEVELOPER",
      hqBranchName: "Headquarters"
    }
  });

  const selectedCityId = watch("primaryCityId");

  useEffect(() => {
    const cities = citiesQuery.data;
    if (cities && cities.length > 0 && !selectedCityId) {
      const pilot = cities.find((c) => c.isPilot) ?? cities[0];
      if (pilot) {
        setValue("primaryCityId", pilot.id);
      }
    }
  }, [citiesQuery.data, selectedCityId, setValue]);

  const onSubmit = async (values: OnboardingForm) => {
    setServerError(null);
    try {
      await apiRequest<OrganizationSummary>("/orgs", {
        method: "POST",
        body: JSON.stringify(values)
      });
      await queryClient.invalidateQueries({ queryKey: AUTH_QUERY_KEY });
      router.push("/app/dashboard");
    } catch (err) {
      setServerError(err instanceof ApiClientError ? err.message : "Failed to create organization.");
    }
  };

  return (
    <EnterpriseShell requireOrg={false}>
      <div className="max-w-2xl space-y-6">
        <div className="space-y-1">
          <h1 className="font-display text-3xl font-bold text-[#172033]">Organization Onboarding</h1>
          <p className="text-sm text-[#64748B]">
            Establish your tenant workspace, headquarters branch, and owner governance role.
          </p>
        </div>

        {citiesQuery.isLoading ? (
          <Skeleton className="h-96 w-full" />
        ) : citiesQuery.isError ? (
          <Alert tone="error">Unable to load operating cities. Please refresh and try again.</Alert>
        ) : (
          <Card className="p-6 sm:p-8">
            {serverError && <Alert tone="error" className="mb-5">{serverError}</Alert>}

            <form onSubmit={handleSubmit(onSubmit)} className="space-y-5" noValidate>
              <div className="grid gap-4 sm:grid-cols-2">
                <div className="sm:col-span-2">
                  <Label htmlFor="org-name" required>Legal / Trading Organization Name</Label>
                  <Input
                    id="org-name"
                    placeholder="Deccan Infra Projects Pvt Ltd"
                    hasError={Boolean(errors.name)}
                    {...register("name")}
                  />
                  {errors.name && <p className="mt-1 text-xs text-rose-600">{errors.name.message}</p>}
                </div>

                <div>
                  <Label htmlFor="org-type" required>Organization Type</Label>
                  <Select id="org-type" hasError={Boolean(errors.orgType)} {...register("orgType")}>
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
                  <Label htmlFor="org-city" required>Primary City</Label>
                  <Select id="org-city" hasError={Boolean(errors.primaryCityId)} {...register("primaryCityId")}>
                    {citiesQuery.data?.map((city) => (
                      <option key={city.id} value={city.id}>
                        {city.name}, {city.stateCode} {city.isPilot ? "(Pilot)" : ""}
                      </option>
                    ))}
                  </Select>
                  {errors.primaryCityId && (
                    <p className="mt-1 text-xs text-rose-600">{errors.primaryCityId.message}</p>
                  )}
                </div>

                <div>
                  <Label htmlFor="org-gstin">GSTIN (Optional)</Label>
                  <Input
                    id="org-gstin"
                    placeholder="36AAACD1234F1Z5"
                    hasError={Boolean(errors.gstin)}
                    {...register("gstin")}
                  />
                  {errors.gstin && <p className="mt-1 text-xs text-rose-600">{errors.gstin.message}</p>}
                </div>

                <div>
                  <Label htmlFor="org-pan">PAN (Optional)</Label>
                  <Input
                    id="org-pan"
                    placeholder="AAACD1234F"
                    hasError={Boolean(errors.pan)}
                    {...register("pan")}
                  />
                  {errors.pan && <p className="mt-1 text-xs text-rose-600">{errors.pan.message}</p>}
                </div>
              </div>

              <div className="border-t border-slate-100 pt-5 grid gap-4 sm:grid-cols-2">
                <div className="sm:col-span-2">
                  <h2 className="font-display text-base font-semibold text-[#172033]">
                    Headquarters Branch Address
                  </h2>
                </div>

                <div>
                  <Label htmlFor="hq-name" required>Branch Name</Label>
                  <Input
                    id="hq-name"
                    hasError={Boolean(errors.hqBranchName)}
                    {...register("hqBranchName")}
                  />
                  {errors.hqBranchName && (
                    <p className="mt-1 text-xs text-rose-600">{errors.hqBranchName.message}</p>
                  )}
                </div>

                <div>
                  <Label htmlFor="hq-pin" required>Pincode</Label>
                  <Input
                    id="hq-pin"
                    placeholder="500033"
                    hasError={Boolean(errors.pincode)}
                    {...register("pincode")}
                  />
                  {errors.pincode && <p className="mt-1 text-xs text-rose-600">{errors.pincode.message}</p>}
                </div>

                <div className="sm:col-span-2">
                  <Label htmlFor="hq-addr1" required>Address Line 1</Label>
                  <Input
                    id="hq-addr1"
                    placeholder="Plot 42, Road No 36, Jubilee Hills"
                    hasError={Boolean(errors.addressLine1)}
                    {...register("addressLine1")}
                  />
                  {errors.addressLine1 && (
                    <p className="mt-1 text-xs text-rose-600">{errors.addressLine1.message}</p>
                  )}
                </div>

                <div className="sm:col-span-2">
                  <Label htmlFor="hq-addr2">Address Line 2</Label>
                  <Input id="hq-addr2" placeholder="Landmark / Suite" {...register("addressLine2")} />
                </div>
              </div>

              <Button type="submit" size="lg" loading={isSubmitting}>
                Create Organization Workspace
              </Button>
            </form>
          </Card>
        )}
      </div>
    </EnterpriseShell>
  );
}
