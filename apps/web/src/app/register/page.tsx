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
    <div className="min-h-screen bg-[#F8FAFC] flex flex-col">
      <PublicHeader />
      <main className="flex-1 flex items-center justify-center p-4 sm:p-8">
        <Card className="w-full max-w-md p-7 sm:p-8 space-y-6">
          <div className="space-y-1.5">
            <h1 className="font-display text-2xl font-bold text-[#172033]">Create your account</h1>
            <p className="text-sm text-[#64748B]">
              Start your organization workspace for Hyderabad construction & procurement.
            </p>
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

          <p className="text-center text-sm text-[#64748B]">
            Already registered?{" "}
            <Link href="/login" className="font-medium text-[#5278D8] hover:underline">
              Sign in
            </Link>
          </p>
        </Card>
      </main>
    </div>
  );
}
