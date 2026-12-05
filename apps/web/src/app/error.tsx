"use client";

import React from "react";
import Link from "next/link";
import { AlertTriangle, RotateCcw } from "lucide-react";

export default function GlobalErrorBoundary({
  error,
  reset
}: {
  error: Error & { digest?: string };
  reset: () => void;
}) {
  return (
    <div className="min-h-screen bg-[#EEF2FA]/60 flex items-center justify-center p-6 text-[#1E2433]">
      <div className="max-w-md w-full rounded-3xl tn-glass p-8 space-y-4 text-center">
        <div className="mx-auto flex h-12 w-12 items-center justify-center rounded-2xl bg-[#FDEEF4] text-rose-700">
          <AlertTriangle className="h-6 w-6" />
        </div>
        <h2 className="font-display text-xl font-bold text-[#1E2433]">
          Something went wrong while loading this view
        </h2>
        <p className="text-xs text-[#636E85]">
          {error.message || "Unexpected rendering error occurred."}
        </p>
        <div className="flex justify-center gap-3 pt-2">
          <button
            type="button"
            onClick={() => reset()}
            className="inline-flex items-center gap-1.5 rounded-full bg-gradient-to-r from-[#7896F6] to-[#5D7CE6] px-4 py-2 text-xs font-semibold text-white shadow-sm hover:brightness-105"
          >
            <RotateCcw className="h-3.5 w-3.5" /> Try Again
          </button>
          <Link
            href="/"
            className="rounded-full border border-white/90 bg-white/75 px-4 py-2 text-xs font-semibold text-[#1E2433] hover:bg-white"
          >
            Go Home
          </Link>
        </div>
      </div>
    </div>
  );
}
