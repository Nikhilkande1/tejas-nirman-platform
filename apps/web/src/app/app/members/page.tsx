"use client";

import React, { useEffect, useState } from "react";
import { useForm } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import {
  inviteMemberSchema,
  type OrganizationInvitationSummary,
  type OrganizationMemberSummary,
  type RoleSummary
} from "@tejas-nirman/contracts";
import { Alert, Badge, Button, Card, EmptyState, Input, Label, Select, Skeleton } from "@tejas-nirman/ui";
import { MailPlus, Trash2, Users } from "lucide-react";
import { EnterpriseShell } from "@/components/AppShell";
import { ApiClientError, apiRequest } from "@/lib/api-client";
import { useAuth } from "@/lib/auth-provider";

type InviteForm = { email: string; roleId: string };

export default function MembersPage() {
  const { user, hasPermission } = useAuth();
  const orgId = user?.activeOrganizationId;
  const queryClient = useQueryClient();
  const canInvite = hasPermission("member:invite");
  const canManage = hasPermission("member:manage");
  const canReadRoles = hasPermission("role:read");

  const [errorMsg, setErrorMsg] = useState<string | null>(null);
  const [latestInviteToken, setLatestInviteToken] = useState<string | null>(null);

  const membersQuery = useQuery({
    queryKey: ["org", orgId, "members"],
    enabled: Boolean(orgId),
    queryFn: async () => (await apiRequest<OrganizationMemberSummary[]>(`/orgs/${orgId}/members`)).data
  });

  const invitesQuery = useQuery({
    queryKey: ["org", orgId, "invitations"],
    enabled: Boolean(orgId),
    queryFn: async () => (await apiRequest<OrganizationInvitationSummary[]>(`/orgs/${orgId}/invitations`)).data
  });

  const rolesQuery = useQuery({
    queryKey: ["org", orgId, "roles"],
    enabled: Boolean(orgId) && (canReadRoles || canInvite || canManage),
    queryFn: async () => (await apiRequest<RoleSummary[]>(`/orgs/${orgId}/roles`)).data
  });

  const inviteForm = useForm<InviteForm>({
    resolver: zodResolver(inviteMemberSchema)
  });

  useEffect(() => {
    const roles = rolesQuery.data;
    if (roles && roles.length > 0 && !inviteForm.getValues("roleId")) {
      const defaultRole = roles.find((r) => r.code === "PROCUREMENT_MANAGER") ?? roles[0];
      if (defaultRole) inviteForm.setValue("roleId", defaultRole.id);
    }
  }, [rolesQuery.data, inviteForm]);

  const inviteMutation = useMutation({
    mutationFn: async (vals: InviteForm) =>
      (await apiRequest<OrganizationInvitationSummary>(`/orgs/${orgId}/invitations`, {
        method: "POST",
        body: JSON.stringify(vals)
      })).data,
    onSuccess: async (created) => {
      setErrorMsg(null);
      setLatestInviteToken(created.previewToken ?? null);
      inviteForm.reset({ email: "", roleId: created.roleId });
      await queryClient.invalidateQueries({ queryKey: ["org", orgId, "invitations"] });
      await queryClient.invalidateQueries({ queryKey: ["org", orgId, "dashboard"] });
    },
    onError: (err) => {
      setErrorMsg(err instanceof ApiClientError ? err.message : "Failed to send invitation.");
    }
  });

  const changeRoleMutation = useMutation({
    mutationFn: async ({ membershipId, roleId }: { membershipId: string; roleId: string }) =>
      (await apiRequest<OrganizationMemberSummary>(`/orgs/${orgId}/members/${membershipId}/role`, {
        method: "PATCH",
        body: JSON.stringify({ roleId })
      })).data,
    onSuccess: async () => {
      setErrorMsg(null);
      await queryClient.invalidateQueries({ queryKey: ["org", orgId, "members"] });
    },
    onError: (err) => {
      setErrorMsg(err instanceof ApiClientError ? err.message : "Unable to update member role.");
    }
  });

  const removeMemberMutation = useMutation({
    mutationFn: async (membershipId: string) =>
      apiRequest<void>(`/orgs/${orgId}/members/${membershipId}`, { method: "DELETE" }),
    onSuccess: async () => {
      setErrorMsg(null);
      await queryClient.invalidateQueries({ queryKey: ["org", orgId, "members"] });
      await queryClient.invalidateQueries({ queryKey: ["org", orgId, "dashboard"] });
    },
    onError: (err) => {
      setErrorMsg(err instanceof ApiClientError ? err.message : "Unable to remove member.");
    }
  });

  const revokeInviteMutation = useMutation({
    mutationFn: async (invitationId: string) =>
      apiRequest<void>(`/orgs/${orgId}/invitations/${invitationId}`, { method: "DELETE" }),
    onSuccess: async () => {
      setErrorMsg(null);
      await queryClient.invalidateQueries({ queryKey: ["org", orgId, "invitations"] });
      await queryClient.invalidateQueries({ queryKey: ["org", orgId, "dashboard"] });
    }
  });

  return (
    <EnterpriseShell>
      <div className="space-y-8">
        <div>
          <h1 className="font-display text-3xl font-bold text-[#172033]">Members & Invitations</h1>
          <p className="text-sm text-[#64748B]">
            Invite colleagues, assign organization roles, and manage active memberships.
          </p>
        </div>

        {errorMsg && <Alert tone="error">{errorMsg}</Alert>}
        {latestInviteToken && (
          <Alert tone="info" title="Development Invitation Link">
            Share this acceptance path with the invitee:{" "}
            <code className="block mt-1 break-all font-mono text-xs">
              /accept-invitation?token={latestInviteToken}
            </code>
          </Alert>
        )}

        <div className="grid gap-6 lg:grid-cols-12">
          <div className={canInvite ? "lg:col-span-8 space-y-6" : "lg:col-span-12 space-y-6"}>
            <div className="space-y-3">
              <h2 className="font-display text-xl font-bold text-[#172033]">Active Members</h2>
              {membersQuery.isLoading ? (
                <Skeleton className="h-48 w-full" />
              ) : membersQuery.data && membersQuery.data.length === 0 ? (
                <EmptyState
                  icon={<Users className="h-6 w-6" />}
                  title="No active members"
                  description="Invite teammates to collaborate in this workspace."
                />
              ) : (
                <Card className="overflow-hidden">
                  <div className="overflow-x-auto">
                    <table className="w-full text-left text-sm">
                      <thead className="bg-slate-50 text-xs uppercase text-[#64748B]">
                        <tr>
                          <th className="px-4 py-3 font-semibold">Member</th>
                          <th className="px-4 py-3 font-semibold">Role</th>
                          <th className="px-4 py-3 font-semibold">Joined</th>
                          {canManage && <th className="px-4 py-3 font-semibold text-right">Actions</th>}
                        </tr>
                      </thead>
                      <tbody className="divide-y divide-slate-100">
                        {membersQuery.data?.map((m) => (
                          <tr key={m.membershipId}>
                            <td className="px-4 py-3">
                              <div className="font-medium text-[#172033]">{m.fullName}</div>
                              <div className="text-xs text-[#64748B]">{m.email}</div>
                            </td>
                            <td className="px-4 py-3">
                              {canManage && rolesQuery.data ? (
                                <Select
                                  aria-label={`Role for ${m.fullName}`}
                                  value={m.roleId}
                                  onChange={(e) =>
                                    changeRoleMutation.mutate({
                                      membershipId: m.membershipId,
                                      roleId: e.target.value
                                    })
                                  }
                                >
                                  {rolesQuery.data.map((r) => (
                                    <option key={r.id} value={r.id}>{r.name}</option>
                                  ))}
                                </Select>
                              ) : (
                                <Badge tone="lavender">{m.roleName}</Badge>
                              )}
                            </td>
                            <td className="px-4 py-3 text-xs text-[#64748B]">
                              {new Date(m.joinedAt).toLocaleDateString()}
                            </td>
                            {canManage && (
                              <td className="px-4 py-3 text-right">
                                <Button
                                  variant="ghost"
                                  size="sm"
                                  aria-label={`Remove ${m.fullName}`}
                                  onClick={() => removeMemberMutation.mutate(m.membershipId)}
                                >
                                  <Trash2 className="h-4 w-4 text-rose-600" />
                                </Button>
                              </td>
                            )}
                          </tr>
                        ))}
                      </tbody>
                    </table>
                  </div>
                </Card>
              )}
            </div>

            <div className="space-y-3">
              <h2 className="font-display text-xl font-bold text-[#172033]">Invitations</h2>
              {invitesQuery.isLoading ? (
                <Skeleton className="h-32 w-full" />
              ) : invitesQuery.data && invitesQuery.data.length === 0 ? (
                <EmptyState
                  icon={<MailPlus className="h-6 w-6" />}
                  title="No invitations sent"
                  description="Sent organization invitations appear here with expiry status."
                />
              ) : (
                <Card className="overflow-hidden">
                  <div className="overflow-x-auto">
                    <table className="w-full text-left text-sm">
                      <thead className="bg-slate-50 text-xs uppercase text-[#64748B]">
                        <tr>
                          <th className="px-4 py-3 font-semibold">Email</th>
                          <th className="px-4 py-3 font-semibold">Role</th>
                          <th className="px-4 py-3 font-semibold">Status</th>
                          {canInvite && <th className="px-4 py-3 font-semibold text-right">Action</th>}
                        </tr>
                      </thead>
                      <tbody className="divide-y divide-slate-100">
                        {invitesQuery.data?.map((inv) => (
                          <tr key={inv.id}>
                            <td className="px-4 py-3 text-[#172033]">{inv.email}</td>
                            <td className="px-4 py-3 text-[#64748B]">{inv.roleName}</td>
                            <td className="px-4 py-3">
                              <Badge
                                tone={
                                  inv.status === "ACCEPTED"
                                    ? "sage"
                                    : inv.status === "PENDING"
                                    ? "peach"
                                    : "neutral"
                                }
                              >
                                {inv.status}
                              </Badge>
                            </td>
                            {canInvite && (
                              <td className="px-4 py-3 text-right">
                                {inv.status === "PENDING" && (
                                  <Button
                                    variant="ghost"
                                    size="sm"
                                    onClick={() => revokeInviteMutation.mutate(inv.id)}
                                  >
                                    Revoke
                                  </Button>
                                )}
                              </td>
                            )}
                          </tr>
                        ))}
                      </tbody>
                    </table>
                  </div>
                </Card>
              )}
            </div>
          </div>

          {canInvite && (
            <div className="lg:col-span-4">
              <Card tone="sky" className="p-6 space-y-4">
                <h2 className="font-display text-lg font-bold text-[#172033]">Invite Member</h2>
                <form
                  onSubmit={inviteForm.handleSubmit((vals) => inviteMutation.mutate(vals))}
                  className="space-y-3"
                  noValidate
                >
                  <div>
                    <Label htmlFor="inv-email" required>Work Email</Label>
                    <Input
                      id="inv-email"
                      type="email"
                      placeholder="qs@company.in"
                      {...inviteForm.register("email")}
                    />
                    {inviteForm.formState.errors.email && (
                      <p className="mt-1 text-xs text-rose-600">{inviteForm.formState.errors.email.message}</p>
                    )}
                  </div>
                  <div>
                    <Label htmlFor="inv-role" required>Assigned Role</Label>
                    <Select id="inv-role" {...inviteForm.register("roleId")}>
                      {rolesQuery.data?.map((r) => (
                        <option key={r.id} value={r.id}>
                          {r.name} ({r.code})
                        </option>
                      ))}
                    </Select>
                  </div>
                  <Button type="submit" className="w-full" loading={inviteMutation.isPending}>
                    Send Invitation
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
