"use client";

import React, { useEffect, useState } from "react";
import { useForm } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import {
  UnitSystems,
  updateProfileSchema,
  type AuthUserSummary,
  type SessionSummary
} from "@tejas-nirman/contracts";
import { Alert, Badge, Button, Card, Input, Label, Select, Skeleton } from "@tejas-nirman/ui";
import { Laptop, Trash2 } from "lucide-react";
import { EnterpriseShell } from "@/components/AppShell";
import { ApiClientError, apiRequest } from "@/lib/api-client";
import { AUTH_QUERY_KEY, useAuth } from "@/lib/auth-provider";

type ProfileForm = {
  fullName: string;
  phone?: string;
  preferredUnitSystem: (typeof UnitSystems)[number];
};

export default function ProfileSessionsPage() {
  const { user } = useAuth();
  const queryClient = useQueryClient();
  const [savedMsg, setSavedMsg] = useState<string | null>(null);
  const [errMsg, setErrMsg] = useState<string | null>(null);

  const sessionsQuery = useQuery({
    queryKey: ["profile", "sessions"],
    queryFn: async () => (await apiRequest<SessionSummary[]>("/profile/sessions")).data
  });

  const form = useForm<ProfileForm>({
    resolver: zodResolver(updateProfileSchema),
    defaultValues: {
      fullName: user?.fullName ?? "",
      phone: user?.phone ?? "",
      preferredUnitSystem: user?.preferredUnitSystem ?? "METRIC_MM"
    }
  });

  useEffect(() => {
    if (user) {
      form.reset({
        fullName: user.fullName,
        phone: user.phone ?? "",
        preferredUnitSystem: user.preferredUnitSystem
      });
    }
  }, [user, form]);

  const updateMutation = useMutation({
    mutationFn: async (vals: ProfileForm) =>
      (await apiRequest<AuthUserSummary>("/profile", {
        method: "PATCH",
        body: JSON.stringify(vals)
      })).data,
    onSuccess: (updated) => {
      setErrMsg(null);
      setSavedMsg("Profile preferences updated.");
      queryClient.setQueryData(AUTH_QUERY_KEY, updated);
    },
    onError: (err) => {
      setSavedMsg(null);
      setErrMsg(err instanceof ApiClientError ? err.message : "Failed to update profile.");
    }
  });

  const revokeMutation = useMutation({
    mutationFn: async (sessionId: string) =>
      apiRequest<void>(`/profile/sessions/${sessionId}`, { method: "DELETE" }),
    onSuccess: async () => {
      await queryClient.invalidateQueries({ queryKey: ["profile", "sessions"] });
    }
  });

  return (
    <EnterpriseShell requireOrg={false}>
      <div className="space-y-8 max-w-4xl">
        <div>
          <h1 className="font-display text-3xl font-bold text-[#172033]">Profile & Active Sessions</h1>
          <p className="text-sm text-[#64748B]">
            Update your personal details, measurement unit preferences, and active authentication sessions.
          </p>
        </div>

        <Card className="p-6 space-y-4">
          <h2 className="font-display text-lg font-bold text-[#172033]">Account Details</h2>
          {errMsg && <Alert tone="error">{errMsg}</Alert>}
          {savedMsg && <Alert tone="success">{savedMsg}</Alert>}

          <form
            onSubmit={form.handleSubmit((vals) => updateMutation.mutate(vals))}
            className="grid gap-4 sm:grid-cols-2"
            noValidate
          >
            <div>
              <Label htmlFor="prof-name" required>Full Name</Label>
              <Input id="prof-name" {...form.register("fullName")} />
              {form.formState.errors.fullName && (
                <p className="mt-1 text-xs text-rose-600">{form.formState.errors.fullName.message}</p>
              )}
            </div>

            <div>
              <Label htmlFor="prof-phone">Mobile Number</Label>
              <Input id="prof-phone" placeholder="9876543210" {...form.register("phone")} />
              {form.formState.errors.phone && (
                <p className="mt-1 text-xs text-rose-600">{form.formState.errors.phone.message}</p>
              )}
            </div>

            <div className="sm:col-span-2">
              <Label htmlFor="prof-units" required>Preferred Measurement Display</Label>
              <Select id="prof-units" {...form.register("preferredUnitSystem")}>
                <option value="METRIC_MM">Millimetres (mm — canonical)</option>
                <option value="METRIC_M">Metres (m)</option>
                <option value="IMPERIAL_FT_IN">Feet & Inches (ft-in)</option>
              </Select>
            </div>

            <div className="sm:col-span-2">
              <Button type="submit" loading={updateMutation.isPending}>
                Save Profile
              </Button>
            </div>
          </form>
        </Card>

        <div className="space-y-3">
          <h2 className="font-display text-xl font-bold text-[#172033]">Active Sessions</h2>
          {sessionsQuery.isLoading ? (
            <Skeleton className="h-36 w-full" />
          ) : sessionsQuery.isError ? (
            <Alert tone="error">Unable to load active sessions.</Alert>
          ) : (
            <div className="space-y-3">
              {sessionsQuery.data?.map((s) => (
                <Card key={s.id} className="p-4 flex items-center justify-between gap-4">
                  <div className="flex items-start gap-3">
                    <div className="h-10 w-10 rounded-xl bg-[#F0F5FF] text-[#6685F0] flex items-center justify-center shrink-0">
                      <Laptop className="h-5 w-5" />
                    </div>
                    <div className="space-y-0.5 text-sm">
                      <div className="flex items-center gap-2">
                        <span className="font-semibold text-[#172033]">{s.ipAddress ?? "Unknown IP"}</span>
                        {s.current && <Badge tone="sage">Current Session</Badge>}
                      </div>
                      <p className="text-xs text-[#64748B] line-clamp-1">{s.userAgent ?? "Browser session"}</p>
                      <p className="text-xs text-[#64748B]">
                        Expires {new Date(s.expiresAt).toLocaleString()}
                      </p>
                    </div>
                  </div>
                  {!s.current && (
                    <Button
                      variant="danger"
                      size="sm"
                      onClick={() => revokeMutation.mutate(s.id)}
                    >
                      <Trash2 className="h-3.5 w-3.5" />
                      Revoke
                    </Button>
                  )}
                </Card>
              ))}
            </div>
          )}
        </div>
      </div>
    </EnterpriseShell>
  );
}
