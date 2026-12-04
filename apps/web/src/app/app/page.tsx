"use client";

import { useEffect } from "react";
import { useRouter } from "next/navigation";
import { Skeleton } from "@tejas-nirman/ui";
import { useAuth } from "@/lib/auth-provider";

export default function AppRedirectPage() {
  const { user, isLoading, isAuthenticated } = useAuth();
  const router = useRouter();

  useEffect(() => {
    if (isLoading) return;
    if (!isAuthenticated || !user) {
      router.replace("/login?next=/app");
      return;
    }
    if (user.organizations.length === 0) {
      router.replace("/app/onboarding");
    } else {
      router.replace("/app/dashboard");
    }
  }, [isLoading, isAuthenticated, user, router]);

  return (
    <div className="min-h-screen bg-[#F8FAFC] p-8">
      <div className="mx-auto max-w-4xl space-y-4">
        <Skeleton className="h-12 w-64" />
        <Skeleton className="h-48 w-full" />
      </div>
    </div>
  );
}
