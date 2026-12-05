"use client";

import React, { Suspense, useState } from "react";
import Link from "next/link";
import { useSearchParams } from "next/navigation";
import { useForm } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import { forgotPasswordSchema, resetPasswordSchema } from "@tejas-nirman/contracts";
import { Alert, Button, Card, Input, Label } from "@tejas-nirman/ui";
import { PublicHeader } from "@/components/AppShell";
import { ApiClientError, apiRequest } from "@/lib/api-client";

type ForgotForm = { email: string };
type ResetForm = { token: string; newPassword: string };

function ForgotPasswordContent() {
  const searchParams = useSearchParams();
  const initialToken = searchParams.get("token") ?? "";
  const [mode, setMode] = useState<"request" | "reset">(initialToken ? "reset" : "request");
  const [statusMessage, setStatusMessage] = useState<string | null>(null);
  const [devResetToken, setDevResetToken] = useState<string | null>(null);
  const [errorMessage, setErrorMessage] = useState<string | null>(null);

  const forgotForm = useForm<ForgotForm>({
    resolver: zodResolver(forgotPasswordSchema)
  });

  const resetForm = useForm<ResetForm>({
    resolver: zodResolver(resetPasswordSchema),
    defaultValues: { token: initialToken, newPassword: "" }
  });

  const onRequestReset = async (values: ForgotForm) => {
    setErrorMessage(null);
    setStatusMessage(null);
    try {
      const res = await apiRequest<{ message: string; devResetToken?: string | null }>(
        "/auth/forgot-password",
        { method: "POST", body: JSON.stringify(values) }
      );
      setStatusMessage(res.data.message);
      if (res.data.devResetToken) {
        setDevResetToken(res.data.devResetToken);
        resetForm.setValue("token", res.data.devResetToken);
      }
    } catch (err) {
      setErrorMessage(err instanceof ApiClientError ? err.message : "Could not process request.");
    }
  };

  const onResetPassword = async (values: ResetForm) => {
    setErrorMessage(null);
    setStatusMessage(null);
    try {
      await apiRequest<void>("/auth/reset-password", {
        method: "POST",
        body: JSON.stringify(values)
      });
      setStatusMessage("Password updated and all prior sessions revoked. You can now sign in.");
    } catch (err) {
      setErrorMessage(err instanceof ApiClientError ? err.message : "Failed to reset password.");
    }
  };

  return (
    <div className="min-h-screen bg-[#EEF2FA]/40 flex flex-col">
      <PublicHeader />
      <main className="flex-1 flex items-center justify-center p-4 sm:p-8">
        <Card className="w-full max-w-md p-7 sm:p-8 space-y-6 tn-glass">
          <div className="space-y-1.5">
            <h1 className="font-display text-2xl font-bold text-[#5D7CE6]">Password Recovery</h1>
            <p className="text-sm text-[#636E85]">
              {mode === "request"
                ? "Request a single-use recovery token for your account."
                : "Enter your recovery token and a strong new password."}
            </p>
          </div>

          <div className="flex rounded-xl bg-white/55 backdrop-blur-md p-1 border border-[#7896F6]/30">
            <button
              type="button"
              onClick={() => setMode("request")}
              className={`flex-1 rounded-lg py-2 text-xs font-semibold transition-colors cursor-pointer ${
                mode === "request" ? "bg-[#5D7CE6] text-[#EEF2FA] shadow-sm" : "text-[#636E85]"
              }`}
            >
              1. Request Token
            </button>
            <button
              type="button"
              onClick={() => setMode("reset")}
              className={`flex-1 rounded-lg py-2 text-xs font-semibold transition-colors cursor-pointer ${
                mode === "reset" ? "bg-[#5D7CE6] text-[#EEF2FA] shadow-sm" : "text-[#636E85]"
              }`}
            >
              2. Reset Password
            </button>
          </div>

          {errorMessage && <Alert tone="error">{errorMessage}</Alert>}
          {statusMessage && <Alert tone="success">{statusMessage}</Alert>}
          {devResetToken && (
            <Alert tone="info" title="Development Recovery Token">
              <p className="break-all font-mono text-xs mt-1">{devResetToken}</p>
              <button
                type="button"
                onClick={() => setMode("reset")}
                className="mt-2 text-xs font-semibold text-[#6685F0] underline cursor-pointer"
              >
                Continue to reset form →
              </button>
            </Alert>
          )}

          {mode === "request" ? (
            <form onSubmit={forgotForm.handleSubmit(onRequestReset)} className="space-y-4" noValidate>
              <div>
                <Label htmlFor="fp-email" required>Account Email</Label>
                <Input
                  id="fp-email"
                  type="email"
                  hasError={Boolean(forgotForm.formState.errors.email)}
                  {...forgotForm.register("email")}
                />
                {forgotForm.formState.errors.email && (
                  <p className="mt-1 text-xs text-rose-600">{forgotForm.formState.errors.email.message}</p>
                )}
              </div>
              <Button type="submit" className="w-full" loading={forgotForm.formState.isSubmitting}>
                Send Recovery Instructions
              </Button>
            </form>
          ) : (
            <form onSubmit={resetForm.handleSubmit(onResetPassword)} className="space-y-4" noValidate>
              <div>
                <Label htmlFor="rp-token" required>Recovery Token</Label>
                <Input
                  id="rp-token"
                  hasError={Boolean(resetForm.formState.errors.token)}
                  {...resetForm.register("token")}
                />
                {resetForm.formState.errors.token && (
                  <p className="mt-1 text-xs text-rose-600">{resetForm.formState.errors.token.message}</p>
                )}
              </div>
              <div>
                <Label htmlFor="rp-password" required>New Password</Label>
                <Input
                  id="rp-password"
                  type="password"
                  hasError={Boolean(resetForm.formState.errors.newPassword)}
                  {...resetForm.register("newPassword")}
                />
                {resetForm.formState.errors.newPassword && (
                  <p className="mt-1 text-xs text-rose-600">{resetForm.formState.errors.newPassword.message}</p>
                )}
              </div>
              <Button type="submit" className="w-full" loading={resetForm.formState.isSubmitting}>
                Update Password
              </Button>
            </form>
          )}

          <p className="text-center text-sm text-[#64748B]">
            <Link href="/login" className="font-medium text-[#6685F0] hover:underline">
              Back to Sign In
            </Link>
          </p>
        </Card>
      </main>
    </div>
  );
}

export default function ForgotPasswordPage() {
  return (
    <Suspense fallback={<div className="min-h-screen bg-[#F8FAFC]" />}>
      <ForgotPasswordContent />
    </Suspense>
  );
}
