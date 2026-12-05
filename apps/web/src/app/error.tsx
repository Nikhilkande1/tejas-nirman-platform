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
    <div className="min-h-screen bg-[#F8F7F2] flex items-center justify-center p-6 text-[#242B29]">
      <div className="max-w-md w-full rounded-3xl border border-[#EDE7DA] bg-white p-8 space-y-4 text-center shadow-sm">
        <div className="mx-auto flex h-12 w-12 items-center justify-center rounded-2xl bg-[#FCEEF2] text-rose-700">
          <AlertTriangle className="h-6 w-6" />
        </div>
        <h2 className="font-display text-xl font-bold text-[#10372D]">
          Something went wrong while loading this view
        </h2>
        <p className="text-xs text-[#5C6662]">
          {error.message || "Unexpected rendering error occurred."}
        </p>
        <div className="flex justify-center gap-3 pt-2">
          <button
            type="button"
            onClick={() => reset()}
            className="inline-flex items-center gap-1.5 rounded-xl bg-[#174C3C] px-4 py-2 text-xs font-semibold text-white hover:bg-[#10372D]"
          >
            <RotateCcw className="h-3.5 w-3.5" /> Try Again
          </button>
          <Link
            href="/"
            className="rounded-xl border border-[#EDE7DA] px-4 py-2 text-xs font-semibold text-[#10372D] hover:bg-[#F8F7F2]"
          >
            Go Home
          </Link>
        </div>
      </div>
    </div>
  );
}
