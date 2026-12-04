"use client";

import React, { useState } from "react";
import { useForm } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import {
  createTeamSchema,
  type OrganizationMemberSummary,
  type OrganizationTeamSummary
} from "@tejas-nirman/contracts";
import { Alert, Badge, Button, Card, EmptyState, Input, Label, Select, Skeleton } from "@tejas-nirman/ui";
import { UserMinus, UserPlus, UsersRound } from "lucide-react";
import { EnterpriseShell } from "@/components/AppShell";
import { ApiClientError, apiRequest } from "@/lib/api-client";
import { useAuth } from "@/lib/auth-provider";

type TeamForm = { name: string; description?: string };

export default function TeamsPage() {
  const { user, hasPermission } = useAuth();
  const orgId = user?.activeOrganizationId;
  const queryClient = useQueryClient();
  const canManage = hasPermission("team:manage");
  const canReadMembers = hasPermission("member:read");
  const [teamError, setTeamError] = useState<string | null>(null);
  const [selectedUserByTeam, setSelectedUserByTeam] = useState<Record<string, string>>({});

  const teamsQuery = useQuery({
    queryKey: ["org", orgId, "teams"],
    enabled: Boolean(orgId),
    queryFn: async () => (await apiRequest<OrganizationTeamSummary[]>(`/orgs/${orgId}/teams`)).data
  });

  const membersQuery = useQuery({
    queryKey: ["org", orgId, "members"],
    enabled: Boolean(orgId) && canReadMembers,
    queryFn: async () => (await apiRequest<OrganizationMemberSummary[]>(`/orgs/${orgId}/members`)).data
  });

  const form = useForm<TeamForm>({
    resolver: zodResolver(createTeamSchema)
  });

  const createTeamMutation = useMutation({
    mutationFn: async (vals: TeamForm) =>
      (await apiRequest<OrganizationTeamSummary>(`/orgs/${orgId}/teams`, {
        method: "POST",
        body: JSON.stringify(vals)
      })).data,
    onSuccess: async () => {
      setTeamError(null);
      form.reset({ name: "", description: "" });
      await queryClient.invalidateQueries({ queryKey: ["org", orgId, "teams"] });
      await queryClient.invalidateQueries({ queryKey: ["org", orgId, "dashboard"] });
    },
    onError: (err) => {
      setTeamError(err instanceof ApiClientError ? err.message : "Unable to create team.");
    }
  });

  const addMemberMutation = useMutation({
    mutationFn: async ({ teamId, userId }: { teamId: string; userId: string }) =>
      apiRequest<void>(`/orgs/${orgId}/teams/${teamId}/members`, {
        method: "POST",
        body: JSON.stringify({ userId })
      }),
    onSuccess: async () => {
      await queryClient.invalidateQueries({ queryKey: ["org", orgId, "teams"] });
    },
    onError: (err) => {
      setTeamError(err instanceof ApiClientError ? err.message : "Unable to add team member.");
    }
  });

  const removeMemberMutation = useMutation({
    mutationFn: async ({ teamId, userId }: { teamId: string; userId: string }) =>
      apiRequest<void>(`/orgs/${orgId}/teams/${teamId}/members/${userId}`, {
        method: "DELETE"
      }),
    onSuccess: async () => {
      await queryClient.invalidateQueries({ queryKey: ["org", orgId, "teams"] });
    }
  });

  return (
    <EnterpriseShell>
      <div className="space-y-8">
        <div>
          <h1 className="font-display text-3xl font-bold text-[#172033]">Team Management</h1>
          <p className="text-sm text-[#64748B]">
            Organize procurement officers, quantity surveyors, and site engineers into functional teams.
          </p>
        </div>

        {teamError && <Alert tone="error">{teamError}</Alert>}

        <div className="grid gap-6 lg:grid-cols-12">
          <div className={canManage ? "lg:col-span-8 space-y-4" : "lg:col-span-12 space-y-4"}>
            {teamsQuery.isLoading ? (
              <Skeleton className="h-60 w-full" />
            ) : teamsQuery.isError ? (
              <Alert tone="error">Unable to load teams.</Alert>
            ) : teamsQuery.data && teamsQuery.data.length === 0 ? (
              <EmptyState
                icon={<UsersRound className="h-6 w-6" />}
                title="No teams configured"
                description="Create a team to group project and procurement collaborators."
              />
            ) : (
              teamsQuery.data?.map((team) => {
                const availableMembers = (membersQuery.data ?? []).filter(
                  (m) => !team.members.some((tm) => tm.userId === m.userId)
                );
                const selectedUser = selectedUserByTeam[team.id] ?? availableMembers[0]?.userId ?? "";

                return (
                  <Card key={team.id} className="p-5 space-y-4">
                    <div className="flex flex-wrap items-start justify-between gap-2">
                      <div>
                        <h2 className="font-display text-lg font-bold text-[#172033]">{team.name}</h2>
                        {team.description && <p className="text-sm text-[#64748B]">{team.description}</p>}
                      </div>
                      <Badge tone="sage">{team.memberCount} members</Badge>
                    </div>

                    {team.members.length === 0 ? (
                      <p className="text-xs text-[#64748B]">No members assigned to this team yet.</p>
                    ) : (
                      <div className="divide-y divide-slate-100 rounded-xl border border-slate-100">
                        {team.members.map((m) => (
                          <div key={m.userId} className="flex items-center justify-between px-3.5 py-2.5 text-sm">
                            <div>
                              <span className="font-medium text-[#172033]">{m.fullName}</span>{" "}
                              <span className="text-xs text-[#64748B]">({m.email})</span>
                            </div>
                            <div className="flex items-center gap-2">
                              <Badge tone="sky">{m.roleCode}</Badge>
                              {canManage && (
                                <Button
                                  variant="ghost"
                                  size="sm"
                                  aria-label={`Remove ${m.fullName} from ${team.name}`}
                                  onClick={() => removeMemberMutation.mutate({ teamId: team.id, userId: m.userId })}
                                >
                                  <UserMinus className="h-3.5 w-3.5 text-rose-600" />
                                </Button>
                              )}
                            </div>
                          </div>
                        ))}
                      </div>
                    )}

                    {canManage && canReadMembers && availableMembers.length > 0 && (
                      <div className="flex flex-col sm:flex-row gap-2 pt-1">
                        <Select
                          aria-label={`Select member to add to ${team.name}`}
                          value={selectedUser}
                          onChange={(e) =>
                            setSelectedUserByTeam((prev) => ({ ...prev, [team.id]: e.target.value }))
                          }
                        >
                          {availableMembers.map((m) => (
                            <option key={m.userId} value={m.userId}>
                              {m.fullName} ({m.email})
                            </option>
                          ))}
                        </Select>
                        <Button
                          size="sm"
                          variant="outline"
                          disabled={!selectedUser}
                          loading={addMemberMutation.isPending}
                          onClick={() => {
                            if (selectedUser) {
                              addMemberMutation.mutate({ teamId: team.id, userId: selectedUser });
                            }
                          }}
                        >
                          <UserPlus className="h-4 w-4" />
                          Assign
                        </Button>
                      </div>
                    )}
                  </Card>
                );
              })
            )}
          </div>

          {canManage && (
            <div className="lg:col-span-4">
              <Card tone="lavender" className="p-6 space-y-4">
                <h2 className="font-display text-lg font-bold text-[#172033]">Create Team</h2>
                <form
                  onSubmit={form.handleSubmit((vals) => createTeamMutation.mutate(vals))}
                  className="space-y-3"
                  noValidate
                >
                  <div>
                    <Label htmlFor="team-name" required>Team Name</Label>
                    <Input id="team-name" placeholder="Hyderabad QS & BOQ" {...form.register("name")} />
                    {form.formState.errors.name && (
                      <p className="mt-1 text-xs text-rose-600">{form.formState.errors.name.message}</p>
                    )}
                  </div>
                  <div>
                    <Label htmlFor="team-desc">Description</Label>
                    <Input id="team-desc" placeholder="Quantity surveying and tender prep" {...form.register("description")} />
                  </div>
                  <Button type="submit" className="w-full" loading={createTeamMutation.isPending}>
                    Create Team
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
