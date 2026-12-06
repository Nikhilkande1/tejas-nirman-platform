"use client";

import React, { Suspense, useState } from "react";
import Link from "next/link";
import { useRouter, useSearchParams } from "next/navigation";
import { useForm } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import { useQueryClient } from "@tanstack/react-query";
import { loginSchema, type AuthUserSummary } from "@tejas-nirman/contracts";
import { Alert, Button, Card, Input, Label } from "@tejas-nirman/ui";
import { PublicHeader } from "@/components/AppShell";
import { TejasNirmanLogo } from "@/components/brand/TejasNirmanLogo";
import { ApiClientError, apiRequest } from "@/lib/api-client";
import { AUTH_QUERY_KEY } from "@/lib/auth-provider";

type LoginForm = { email: string; password: string };

function LoginContent() {
  const router = useRouter();
  const searchParams = useSearchParams();
  const queryClient = useQueryClient();
  const [serverError, setServerError] = useState<string | null>(null);
  const initialPortal = (searchParams.get("portal") || "business") as "customer" | "business" | "supplier" | "finance" | "admin";
  const [portal, setPortal] = useState<"customer" | "business" | "supplier" | "finance" | "admin">(initialPortal);

  const {
    register,
    handleSubmit,
    setValue,
    formState: { errors, isSubmitting }
  } = useForm<LoginForm>({
    resolver: zodResolver(loginSchema)
  });

  const fillDemoAccount = (demoEmail: string) => {
    setValue("email", demoEmail, { shouldValidate: true });
    setValue("password", "TejasDemo@123!", { shouldValidate: true });
  };

  const onSubmit = async (values: LoginForm) => {
    setServerError(null);
    try {
      const res = await apiRequest<AuthUserSummary>("/auth/login", {
        method: "POST",
        body: JSON.stringify(values)
      });
      queryClient.setQueryData(AUTH_QUERY_KEY, res.data);
      const next = searchParams.get("next");
      if (next && next.startsWith("/") && !next.startsWith("//")) {
        router.push(next);
        return;
      }
      if (portal === "finance" || res.data.activeOrganization?.orgType === "FINANCE_PARTNER") {
        router.push("/portal/finance");
      } else if (portal === "supplier" || res.data.activeOrganization?.orgType === "SUPPLIER") {
        router.push("/supplier/catalog");
      } else if (portal === "admin" && res.data.platformRoles?.includes("PLATFORM_ADMIN")) {
        router.push("/admin/businesses");
      } else if (portal === "customer" && !res.data.activeOrganization) {
        router.push("/explore-homes");
      } else {
        router.push("/app");
      }
    } catch (err) {
      setServerError(err instanceof ApiClientError ? err.message : "Unable to sign in right now.");
    }
  };

  return (
    <div className="min-h-screen bg-[#EEF2FA]/40 flex flex-col">
      <PublicHeader />
      <main className="flex-1 flex items-center justify-center p-4 sm:p-8 relative overflow-hidden">
        <div
          aria-hidden="true"
          className="pointer-events-none absolute -top-24 left-1/4 h-80 w-80 rounded-full bg-[#7896F6]/15 blur-3xl"
        />
        <div
          aria-hidden="true"
          className="pointer-events-none absolute bottom-0 right-1/4 h-80 w-80 rounded-full bg-[#5D7CE6]/15 blur-3xl"
        />
        <Card className="relative z-10 w-full max-w-md p-7 sm:p-8 space-y-5 tn-glass">
          <div className="flex flex-col items-center text-center space-y-3">
            <TejasNirmanLogo variant="full" theme="light" />
            <div className="space-y-1">
              <h1 className="font-display text-2xl font-bold text-[#5D7CE6]">Sign in to Tejas Nirman</h1>
              <p className="text-sm text-[#636E85]">
                Choose your portal role and sign in with your verified account.
              </p>
            </div>
          </div>

          <div className="grid grid-cols-5 gap-1 rounded-xl bg-white/55 backdrop-blur-md p-1 border border-[#7896F6]/30">
            {[
              { id: "customer", label: "Customer" },
              { id: "business", label: "Business" },
              { id: "supplier", label: "Supplier" },
              { id: "finance", label: "Finance" },
              { id: "admin", label: "Admin" }
            ].map((p) => (
              <button
                key={p.id}
                type="button"
                onClick={() => setPortal(p.id as typeof portal)}
                className={`rounded-lg py-1.5 text-[11px] font-semibold transition ${
                  portal === p.id
                    ? "bg-[#5D7CE6] text-[#EEF2FA] shadow-xs"
                    : "text-[#636E85] hover:text-[#5D7CE6]"
                }`}
              >
                {p.label}
              </button>
            ))}
          </div>

          {serverError && <Alert tone="error">{serverError}</Alert>}

          <form onSubmit={handleSubmit(onSubmit)} className="space-y-4" noValidate>
            <div>
              <Label htmlFor="login-email" required>Work Email</Label>
              <Input
                id="login-email"
                type="email"
                autoComplete="email"
                placeholder="name@company.in"
                hasError={Boolean(errors.email)}
                {...register("email")}
              />
              {errors.email && <p className="mt-1 text-xs text-rose-600">{errors.email.message}</p>}
            </div>

            <div>
              <div className="flex items-center justify-between">
                <Label htmlFor="login-password" required>Password</Label>
                <Link href="/forgot-password" className="text-xs font-medium text-[#6685F0] hover:underline mb-1.5">
                  Forgot password?
                </Link>
              </div>
              <Input
                id="login-password"
                type="password"
                autoComplete="current-password"
                hasError={Boolean(errors.password)}
                {...register("password")}
              />
              {errors.password && <p className="mt-1 text-xs text-rose-600">{errors.password.message}</p>}
            </div>

            <Button type="submit" className="w-full" size="lg" loading={isSubmitting}>
              Sign In
            </Button>
          </form>

          <p className="text-center text-sm text-[#636E85]">
            New to Tejas Nirman?{" "}
            <Link href="/register" className="font-medium text-[#6685F0] hover:underline">
              Create an account
            </Link>
          </p>

          <div className="border-t border-[#7896F6]/25 pt-4 space-y-2">
            <div className="text-[11px] font-semibold uppercase tracking-wider text-[#636E85]">
              Seeded SQL Pilot Accounts (Password: TejasDemo@123!)
            </div>
            <div className="grid grid-cols-1 gap-1.5 text-xs">
              <button
                type="button"
                onClick={() => fillDemoAccount("builder@deccanhomes.in")}
                className="rounded-xl border border-white/80 bg-white/65 px-2.5 py-1.5 text-left hover:border-[#5D7CE6]/50 hover:bg-[#EDF2FD]/70 transition"
              >
                <strong>Buyer / 3D Architect:</strong> builder@deccanhomes.in
              </button>
              <button
                type="button"
                onClick={() => fillDemoAccount("sales@telanganacements.in")}
                className="rounded-xl border border-white/80 bg-white/65 px-2.5 py-1.5 text-left hover:border-[#6685F0]/50 hover:bg-[#EAEFFF]/70 transition"
              >
                <strong>Approved Supplier:</strong> sales@telanganacements.in
              </button>
              <button
                type="button"
                onClick={() => {
                  setPortal("finance");
                  fillDemoAccount("finance@deccanhfc.in");
                }}
                className="rounded-xl border border-white/80 bg-white/65 px-2.5 py-1.5 text-left hover:border-[#5D7CE6]/50 hover:bg-[#EDF2FD]/70 transition"
              >
                <strong>Finance Partner:</strong> finance@deccanhfc.in
              </button>
              <button
                type="button"
                onClick={() => fillDemoAccount("reviewer@tejasnirman.in")}
                className="rounded-xl border border-white/80 bg-white/65 px-2.5 py-1.5 text-left hover:border-[#7896F6]/60 hover:bg-[#DCE5FF]/40 transition"
              >
                <strong>Admin Reviewer:</strong> reviewer@tejasnirman.in
              </button>
            </div>
          </div>
        </Card>
      </main>
    </div>
  );
}

export default function LoginPage() {
  return (
    <Suspense fallback={<div className="min-h-screen bg-[#EEF2FA]" />}>
      <LoginContent />
    </Suspense>
  );
}
