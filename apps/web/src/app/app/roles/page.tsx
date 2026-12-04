"use client";

import React, { useState } from "react";
import { useForm } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import {
  createRoleSchema,
  type PermissionSummary,
  type RoleSummary
} from "@tejas-nirman/contracts";
import { Alert, Badge, Button, Card, Input, Label, Skeleton } from "@tejas-nirman/ui";
import { Check, ShieldCheck } from "lucide-react";
import { EnterpriseShell } from "@/components/AppShell";
import { ApiClientError, apiRequest } from "@/lib/api-client";
import { useAuth } from "@/lib/auth-provider";

type RoleForm = {
  code: string;
  name: string;
  description?: string;
  permissionCodes: string[];
};

export default function RolesPermissionsPage() {
  const { user, hasPermission } = useAuth();
  const orgId = user?.activeOrganizationId;
  const queryClient = useQueryClient();
  const canManageRoles = hasPermission("role:manage");
  const [roleError, setRoleError] = useState<string | null>(null);
  const [roleSuccess, setRoleSuccess] = useState<string | null>(null);

  const rolesQuery = useQuery({
    queryKey: ["org", orgId, "roles"],
    enabled: Boolean(orgId),
    queryFn: async () => (await apiRequest<RoleSummary[]>(`/orgs/${orgId}/roles`)).data
  });

  const permissionsQuery = useQuery({
    queryKey: ["org", orgId, "permissions"],
    enabled: Boolean(orgId),
    queryFn: async () => (await apiRequest<PermissionSummary[]>(`/orgs/${orgId}/permissions`)).data
  });

  const form = useForm<RoleForm>({
    resolver: zodResolver(createRoleSchema),
    defaultValues: {
      code: "",
      name: "",
      description: "",
      permissionCodes: ["org:read"]
    }
  });

  const selectedPerms = form.watch("permissionCodes");

  const createRoleMutation = useMutation({
    mutationFn: async (vals: RoleForm) =>
      (await apiRequest<RoleSummary>(`/orgs/${orgId}/roles`, {
        method: "POST",
        body: JSON.stringify(vals)
      })).data,
    onSuccess: async () => {
      setRoleError(null);
      setRoleSuccess("Custom organization role created.");
      form.reset({ code: "", name: "", description: "", permissionCodes: ["org:read"] });
      await queryClient.invalidateQueries({ queryKey: ["org", orgId, "roles"] });
    },
    onError: (err) => {
      setRoleSuccess(null);
      setRoleError(err instanceof ApiClientError ? err.message : "Failed to create custom role.");
    }
  });

  const togglePermission = (code: string) => {
    const current = new Set(selectedPerms);
    if (current.has(code)) {
      current.delete(code);
    } else {
      current.add(code);
    }
    form.setValue("permissionCodes", Array.from(current), { shouldValidate: true });
  };

  return (
    <EnterpriseShell>
      <div className="space-y-8">
        <div>
          <h1 className="font-display text-3xl font-bold text-[#172033]">Roles & Permissions</h1>
          <p className="text-sm text-[#64748B]">
            Server-enforced RBAC matrix across system roles and custom organization roles.
          </p>
        </div>

        {roleError && <Alert tone="error">{roleError}</Alert>}
        {roleSuccess && <Alert tone="success">{roleSuccess}</Alert>}

        {rolesQuery.isLoading || permissionsQuery.isLoading ? (
          <Skeleton className="h-80 w-full" />
        ) : rolesQuery.isError || permissionsQuery.isError ? (
          <Alert tone="error">Unable to load roles and permissions.</Alert>
        ) : (
          <div className="space-y-8">
            <Card className="overflow-hidden">
              <div className="overflow-x-auto">
                <table className="w-full text-left text-xs sm:text-sm">
                  <thead className="bg-slate-50 text-xs uppercase text-[#64748B]">
                    <tr>
                      <th className="px-4 py-3 font-semibold">Permission</th>
                      {rolesQuery.data?.map((role) => (
                        <th key={role.id} className="px-3 py-3 font-semibold text-center min-w-[110px]">
                          <div className="text-[#172033]">{role.name}</div>
                          <div className="text-[10px] font-normal text-[#64748B]">
                            {role.isSystem ? "System" : "Custom"}
                          </div>
                        </th>
                      ))}
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-slate-100">
                    {permissionsQuery.data?.map((perm) => (
                      <tr key={perm.id} className="hover:bg-[#F8FAFC]">
                        <td className="px-4 py-2.5">
                          <div className="font-mono text-xs font-semibold text-[#172033]">{perm.code}</div>
                          <div className="text-xs text-[#64748B]">{perm.description}</div>
                        </td>
                        {rolesQuery.data?.map((role) => {
                          const has = role.permissions.includes(perm.code);
                          return (
                            <td key={role.id} className="px-3 py-2.5 text-center">
                              {has ? (
                                <span className="inline-flex h-6 w-6 items-center justify-center rounded-full bg-[#EAF6EE] text-emerald-700">
                                  <Check className="h-3.5 w-3.5" />
                                </span>
                              ) : (
                                <span className="text-slate-300">—</span>
                              )}
                            </td>
                          );
                        })}
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            </Card>

            {canManageRoles && (
              <Card tone="lavender" className="p-6 space-y-4">
                <div className="flex items-center gap-2">
                  <ShieldCheck className="h-5 w-5 text-[#8668D5]" />
                  <h2 className="font-display text-lg font-bold text-[#172033]">Create Custom Organization Role</h2>
                  <Badge tone="lavender">RBAC</Badge>
                </div>

                <form
                  onSubmit={form.handleSubmit((vals) => createRoleMutation.mutate(vals))}
                  className="space-y-4"
                  noValidate
                >
                  <div className="grid gap-4 sm:grid-cols-3">
                    <div>
                      <Label htmlFor="role-code" required>Role Code</Label>
                      <Input id="role-code" placeholder="SITE_LEAD" {...form.register("code")} />
                      {form.formState.errors.code && (
                        <p className="mt-1 text-xs text-rose-600">{form.formState.errors.code.message}</p>
                      )}
                    </div>
                    <div>
                      <Label htmlFor="role-name" required>Display Name</Label>
                      <Input id="role-name" placeholder="Site Lead" {...form.register("name")} />
                      {form.formState.errors.name && (
                        <p className="mt-1 text-xs text-rose-600">{form.formState.errors.name.message}</p>
                      )}
                    </div>
                    <div>
                      <Label htmlFor="role-desc">Description</Label>
                      <Input id="role-desc" placeholder="Coordinates site execution" {...form.register("description")} />
                    </div>
                  </div>

                  <div>
                    <Label required>Granted Permissions</Label>
                    <div className="grid gap-2 sm:grid-cols-2 lg:grid-cols-4 pt-1">
                      {permissionsQuery.data?.map((p) => {
                        const checked = selectedPerms.includes(p.code);
                        return (
                          <label
                            key={p.id}
                            className={`flex items-start gap-2 rounded-xl border p-2.5 text-xs cursor-pointer transition-colors ${
                              checked
                                ? "bg-white border-[#8668D5] text-[#172033]"
                                : "bg-white/60 border-slate-200 text-[#64748B]"
                            }`}
                          >
                            <input
                              type="checkbox"
                              checked={checked}
                              onChange={() => togglePermission(p.code)}
                              className="mt-0.5 accent-[#8668D5]"
                            />
                            <div>
                              <div className="font-mono font-semibold">{p.code}</div>
                              <div className="text-[11px]">{p.module}</div>
                            </div>
                          </label>
                        );
                      })}
                    </div>
                    {form.formState.errors.permissionCodes && (
                      <p className="mt-1 text-xs text-rose-600">
                        {form.formState.errors.permissionCodes.message}
                      </p>
                    )}
                  </div>

                  <Button type="submit" variant="secondary" loading={createRoleMutation.isPending}>
                    Create Custom Role
                  </Button>
                </form>
              </Card>
            )}
          </div>
        )}
      </div>
    </EnterpriseShell>
  );
}
