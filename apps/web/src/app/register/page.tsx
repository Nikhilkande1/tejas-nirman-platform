"use client";

import React, { useState } from "react";
import Link from "next/link";
import { useRouter } from "next/navigation";
import { useForm } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import { useQueryClient } from "@tanstack/react-query";
import { registerSchema, type AuthUserSummary } from "@tejas-nirman/contracts";
import { Alert, Button, Card, Input, Label } from "@tejas-nirman/ui";
import { PublicHeader } from "@/components/AppShell";
import { TejasNirmanLogo } from "@/components/brand/TejasNirmanLogo";
import { ApiClientError, apiRequest } from "@/lib/api-client";
import { AUTH_QUERY_KEY } from "@/lib/auth-provider";

type RegisterForm = {
  fullName: string;
  email: string;
  phone?: string;
  password: string;
};

export default function RegisterPage() {
  const router = useRouter();
  const queryClient = useQueryClient();
  const [serverError, setServerError] = useState<string | null>(null);

  const {
    register,
    handleSubmit,
    formState: { errors, isSubmitting }
  } = useForm<RegisterForm>({
    resolver: zodResolver(registerSchema)
  });

  const onSubmit = async (values: RegisterForm) => {
    setServerError(null);
    try {
      const res = await apiRequest<AuthUserSummary>("/auth/register", {
        method: "POST",
        body: JSON.stringify(values)
      });
      queryClient.setQueryData(AUTH_QUERY_KEY, res.data);
      router.push("/app/onboarding");
    } catch (err) {
      setServerError(err instanceof ApiClientError ? err.message : "Registration failed.");
    }
  };

  return (
    <div className="min-h-screen bg-[#FAF7F0]/40 flex flex-col">
      <PublicHeader />
      <main className="flex-1 flex items-center justify-center p-4 sm:p-8 relative overflow-hidden">
        <div
          aria-hidden="true"
          className="pointer-events-none absolute -top-24 right-1/4 h-80 w-80 rounded-full bg-[#D4A13E]/15 blur-3xl"
        />
        <Card className="relative z-10 w-full max-w-md p-7 sm:p-8 space-y-6 tn-glass">
          <div className="flex flex-col items-center text-center space-y-3">
            <TejasNirmanLogo variant="full" theme="light" />
            <div className="space-y-1">
              <h1 className="font-display text-2xl font-bold text-[#3F5928]">Create your account</h1>
              <p className="text-sm text-[#5C6556]">
                Start your organization workspace for Hyderabad construction & procurement.
              </p>
            </div>
          </div>

          {serverError && <Alert tone="error">{serverError}</Alert>}

          <form onSubmit={handleSubmit(onSubmit)} className="space-y-4" noValidate>
            <div>
              <Label htmlFor="reg-name" required>Full Name</Label>
              <Input
                id="reg-name"
                placeholder="Aarav Reddy"
                hasError={Boolean(errors.fullName)}
                {...register("fullName")}
              />
              {errors.fullName && <p className="mt-1 text-xs text-rose-600">{errors.fullName.message}</p>}
            </div>

            <div>
              <Label htmlFor="reg-email" required>Work Email</Label>
              <Input
                id="reg-email"
                type="email"
                placeholder="aarav@deccanbuilders.in"
                hasError={Boolean(errors.email)}
                {...register("email")}
              />
              {errors.email && <p className="mt-1 text-xs text-rose-600">{errors.email.message}</p>}
            </div>

            <div>
              <Label htmlFor="reg-phone">Mobile Number (India)</Label>
              <Input
                id="reg-phone"
                placeholder="9876543210"
                hasError={Boolean(errors.phone)}
                {...register("phone")}
              />
              {errors.phone && <p className="mt-1 text-xs text-rose-600">{errors.phone.message}</p>}
            </div>

            <div>
              <Label htmlFor="reg-password" required>Password</Label>
              <Input
                id="reg-password"
                type="password"
                placeholder="Minimum 10 chars, upper/lower/digit"
                hasError={Boolean(errors.password)}
                {...register("password")}
              />
              {errors.password && <p className="mt-1 text-xs text-rose-600">{errors.password.message}</p>}
            </div>

            <Button type="submit" className="w-full" size="lg" loading={isSubmitting}>
              Create Account & Continue
            </Button>
          </form>

          <p className="text-center text-sm text-[#5C6556]">
            Already registered?{" "}
            <Link href="/login" className="font-medium text-[#B8542D] hover:underline">
              Sign in
            </Link>
          </p>
        </Card>
      </main>
    </div>
  );
}
