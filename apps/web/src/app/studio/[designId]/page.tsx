"use client";

import React, { useEffect } from "react";
import { useParams, useRouter } from "next/navigation";
import { StudioWorkspace } from "@/components/studio/StudioWorkspace";
import { useAuth } from "@/lib/auth-provider";

export default function StudioEditorPage() {
  const params = useParams<{ designId: string }>();
  const router = useRouter();
  const { user, isLoading, isAuthenticated, hasPermission } = useAuth();

  useEffect(() => {
    if (!isLoading && !isAuthenticated) {
      router.replace("/login");
    }
  }, [isLoading, isAuthenticated, router]);

  if (isLoading || !isAuthenticated || !user?.activeOrganizationId) {
    return (
      <div className="flex h-screen items-center justify-center bg-[#F8FAFC] text-sm text-[#64748B]">
        Verifying organization session...
      </div>
    );
  }

  return (
    <StudioWorkspace
      orgId={user.activeOrganizationId}
      designId={params.designId}
      canEdit={hasPermission("design:manage")}
    />
  );
}
