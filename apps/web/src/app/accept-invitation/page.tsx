"use client";

import React, { Suspense, useState } from "react";
import Link from "next/link";
import { useRouter, useSearchParams } from "next/navigation";
import { useQueryClient } from "@tanstack/react-query";
import type { AuthUserSummary } from "@tejas-nirman/contracts";
import { Alert, Button, Card, Input, Label } from "@tejas-nirman/ui";
import { PublicHeader } from "@/components/AppShell";
import { ApiClientError, apiRequest } from "@/lib/api-client";
import { AUTH_QUERY_KEY, useAuth } from "@/lib/auth-provider";

function AcceptInvitationContent() {
  const searchParams = useSearchParams();
  const router = useRouter();
  const queryClient = useQueryClient();
  const { isAuthenticated, user, isLoading } = useAuth();
  const [token, setToken] = useState(searchParams.get("token") ?? "");
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const handleAccept = async (e: React.FormEvent) => {
    e.preventDefault();
    setError(null);
    setSubmitting(true);
    try {
      const res = await apiRequest<AuthUserSummary>("/invitations/accept", {
        method: "POST",
        body: JSON.stringify({ token })
      });
      queryClient.setQueryData(AUTH_QUERY_KEY, res.data);
      router.push("/app/dashboard");
    } catch (err) {
      setError(err instanceof ApiClientError ? err.message : "Could not accept invitation.");
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="min-h-screen bg-[#F8FAFC] flex flex-col">
      <PublicHeader />
      <main className="flex-1 flex items-center justify-center p-4 sm:p-8">
        <Card className="w-full max-w-md p-7 sm:p-8 space-y-5">
          <div className="space-y-1">
            <h1 className="font-display text-2xl font-bold text-[#172033]">Accept Organization Invitation</h1>
            <p className="text-sm text-[#64748B]">
              Join an enterprise workspace on Tejas Nirman using your invitation token.
            </p>
          </div>

          {error && <Alert tone="error">{error}</Alert>}

          {!isLoading && !isAuthenticated ? (
            <Alert tone="info" title="Sign in required">
              Please sign in with the invited email address before accepting this invitation.
              <div className="mt-3 flex gap-2">
                <Link href={`/login?next=${encodeURIComponent(`/accept-invitation?token=${token}`)}`}>
                  <Button size="sm">Sign In</Button>
                </Link>
                <Link href="/register">
                  <Button size="sm" variant="outline">Register</Button>
                </Link>
              </div>
            </Alert>
          ) : (
            <form onSubmit={handleAccept} className="space-y-4">
              {user && (
                <p className="text-xs text-[#64748B]">
                  Signed in as <strong className="text-[#172033]">{user.email}</strong>
                </p>
              )}
              <div>
                <Label htmlFor="invite-token" required>Invitation Token</Label>
                <Input
                  id="invite-token"
                  value={token}
                  onChange={(e) => setToken(e.target.value)}
                  placeholder="Paste your invitation token"
                  required
                />
              </div>
              <Button type="submit" className="w-full" loading={submitting}>
                Accept & Join Organization
              </Button>
            </form>
          )}
        </Card>
      </main>
    </div>
  );
}

export default function AcceptInvitationPage() {
  return (
    <Suspense fallback={<div className="min-h-screen bg-[#F8FAFC]" />}>
      <AcceptInvitationContent />
    </Suspense>
  );
}
