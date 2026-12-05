"use client";

import React from "react";
import { PublicHeader } from "@/components/AppShell";
import { EnquiryAndContactSection } from "@/components/EnquiryAndContactSection";

export default function ContactAndRequirementsPage() {
  return (
    <div className="min-h-screen bg-[#EEF2FA]">
      <PublicHeader />
      <main className="py-6">
        <EnquiryAndContactSection />
      </main>
    </div>
  );
}
