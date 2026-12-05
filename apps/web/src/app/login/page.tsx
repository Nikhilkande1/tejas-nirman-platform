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
import { ApiClientError, apiRequest } from "@/lib/api-client";
import { AUTH_QUERY_KEY } from "@/lib/auth-provider";

type LoginForm = { email: string; password: string };

function LoginContent() {
  const router = useRouter();
  const searchParams = useSearchParams();
  const queryClient = useQueryClient();
  const [serverError, setServerError] = useState<string | null>(null);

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
      router.push(next && next.startsWith("/") ? next : "/app");
    } catch (err) {
      setServerError(err instanceof ApiClientError ? err.message : "Unable to sign in right now.");
    }
  };

  return (
    <div className="min-h-screen bg-[#F8FAFC] flex flex-col">
      <PublicHeader />
      <main className="flex-1 flex items-center justify-center p-4 sm:p-8">
        <Card className="w-full max-w-md p-7 sm:p-8 space-y-6">
          <div className="space-y-1.5">
            <h1 className="font-display text-2xl font-bold text-[#172033]">Sign in to Tejas Nirman</h1>
            <p className="text-sm text-[#64748B]">
              Access your enterprise construction and procurement workspace.
            </p>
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
                <Link href="/forgot-password" className="text-xs font-medium text-[#5278D8] hover:underline mb-1.5">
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

          <p className="text-center text-sm text-[#64748B]">
            New to Tejas Nirman?{" "}
            <Link href="/register" className="font-medium text-[#5278D8] hover:underline">
              Create an account
            </Link>
          </p>

          <div className="border-t border-slate-200/80 pt-4 space-y-2">
            <div className="text-[11px] font-semibold uppercase tracking-wider text-[#64748B]">
              Seeded SQL Pilot Accounts (Password: TejasDemo@123!)
            </div>
            <div className="grid grid-cols-1 gap-1.5 text-xs">
              <button
                type="button"
                onClick={() => fillDemoAccount("builder@deccanhomes.in")}
                className="rounded-lg border border-slate-200 bg-[#F8FAFC] px-2.5 py-1.5 text-left hover:border-[#5278D8] hover:bg-[#EFF4FF]"
              >
                <strong>Buyer / 3D Architect:</strong> builder@deccanhomes.in
              </button>
              <button
                type="button"
                onClick={() => fillDemoAccount("sales@telanganacements.in")}
                className="rounded-lg border border-slate-200 bg-[#F8FAFC] px-2.5 py-1.5 text-left hover:border-[#5278D8] hover:bg-[#EFF4FF]"
              >
                <strong>Approved Supplier:</strong> sales@telanganacements.in
              </button>
              <button
                type="button"
                onClick={() => fillDemoAccount("reviewer@tejasnirman.in")}
                className="rounded-lg border border-slate-200 bg-[#F8FAFC] px-2.5 py-1.5 text-left hover:border-[#5278D8] hover:bg-[#EFF4FF]"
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
    <Suspense fallback={<div className="min-h-screen bg-[#F8FAFC]" />}>
      <LoginContent />
    </Suspense>
  );
}
