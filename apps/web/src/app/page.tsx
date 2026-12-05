"use client";

import Link from "next/link";
import { motion } from "motion/react";
import { ArrowRight, Building2, CheckCircle2, Compass, Layers3, LockKeyhole, MapPin, ShieldCheck } from "lucide-react";
import { Badge, Button, Card } from "@tejas-nirman/ui";
import { PublicHeader } from "@/components/AppShell";
import { EnquiryAndContactSection } from "@/components/EnquiryAndContactSection";

export default function HomePage() {
  return (
    <div className="min-h-screen bg-[#F8FAFC]">
      <PublicHeader />

      <main>
        {/* Hero */}
        <section className="relative overflow-hidden border-b border-slate-200/70 bg-gradient-to-b from-[#F0F5FF] via-[#F8FAFC] to-[#FFFFFF] py-20 sm:py-28">
          <div className="mx-auto max-w-7xl px-4 sm:px-6 lg:px-8 grid lg:grid-cols-12 gap-12 items-center">
            <motion.div
              initial={{ opacity: 0, y: 14 }}
              animate={{ opacity: 1, y: 0 }}
              transition={{ duration: 0.45 }}
              className="lg:col-span-7 space-y-6"
            >
              <div className="flex flex-wrap items-center gap-2">
                <Badge tone="sky">Hyderabad Pilot Release</Badge>
                <Badge tone="lavender">B2B Construction & Procurement</Badge>
              </div>
              <h1 className="font-display text-4xl sm:text-5xl lg:text-6xl font-bold tracking-tight text-[#172033] leading-[1.08]">
                Build with architectural clarity and{" "}
                <span className="bg-gradient-to-r from-[#5278D8] to-[#8668D5] bg-clip-text text-transparent">
                  enterprise control
                </span>
                .
              </h1>
              <p className="max-w-2xl text-lg text-[#64748B] leading-relaxed">
                Tejas Nirman unifies multi-tenant project governance, verified material suppliers,
                auditable BOQ-to-PO procurement, and parametric 3D house design in one calm,
                high-precision platform.
              </p>
              <div className="flex flex-wrap gap-3 pt-2">
                <Link href="/register">
                  <Button size="lg">
                    Onboard Your Organization
                    <ArrowRight className="h-4 w-4" />
                  </Button>
                </Link>
                <Link href="/login">
                  <Button variant="outline" size="lg">
                    Sign In to Workspace
                  </Button>
                </Link>
              </div>
            </motion.div>

            <motion.div
              initial={{ opacity: 0, scale: 0.98 }}
              animate={{ opacity: 1, scale: 1 }}
              transition={{ duration: 0.5, delay: 0.08 }}
              className="lg:col-span-5"
            >
              <Card tone="white" className="p-6 space-y-5">
                <div className="flex items-center justify-between">
                  <span className="text-xs font-semibold uppercase tracking-wider text-[#64748B]">
                    Enterprise Workspace Snapshot
                  </span>
                  <Badge tone="sage">Tenant Isolated</Badge>
                </div>
                <div className="grid grid-cols-2 gap-3">
                  <div className="rounded-2xl bg-[#F0F5FF] p-4">
                    <Building2 className="h-5 w-5 text-[#5278D8] mb-2" />
                    <p className="text-xs text-[#64748B]">Pilot Geography</p>
                    <p className="font-display text-base font-bold text-[#172033]">Hyderabad, TG</p>
                  </div>
                  <div className="rounded-2xl bg-[#F2EDFF] p-4">
                    <ShieldCheck className="h-5 w-5 text-[#8668D5] mb-2" />
                    <p className="text-xs text-[#64748B]">Access Control</p>
                    <p className="font-display text-base font-bold text-[#172033]">Org & Role RBAC</p>
                  </div>
                  <div className="rounded-2xl bg-[#EAF6EE] p-4">
                    <Layers3 className="h-5 w-5 text-emerald-700 mb-2" />
                    <p className="text-xs text-[#64748B]">3D Engine Spec</p>
                    <p className="font-display text-base font-bold text-[#172033]">Canonical mm</p>
                  </div>
                  <div className="rounded-2xl bg-[#FFF2E6] p-4">
                    <Compass className="h-5 w-5 text-amber-700 mb-2" />
                    <p className="text-xs text-[#64748B]">Audit Trail</p>
                    <p className="font-display text-base font-bold text-[#172033]">PostgreSQL Logs</p>
                  </div>
                </div>
                <ul className="space-y-2.5 border-t border-slate-100 pt-4 text-sm text-[#172033]">
                  <li className="flex items-center gap-2">
                    <CheckCircle2 className="h-4 w-4 text-emerald-600 shrink-0" />
                    HttpOnly server-validated sessions & token rotation
                  </li>
                  <li className="flex items-center gap-2">
                    <CheckCircle2 className="h-4 w-4 text-emerald-600 shrink-0" />
                    Multi-branch organizations with scoped teams & invitations
                  </li>
                  <li className="flex items-center gap-2">
                    <CheckCircle2 className="h-4 w-4 text-emerald-600 shrink-0" />
                    Flyway-managed PostgreSQL migrations & strict isolation
                  </li>
                </ul>
              </Card>
            </motion.div>
          </div>
        </section>

        {/* Capabilities */}
        <section id="capabilities" className="mx-auto max-w-7xl px-4 sm:px-6 lg:px-8 py-20 space-y-10">
          <div className="max-w-2xl space-y-2">
            <Badge tone="lavender">Architecture</Badge>
            <h2 className="font-display text-3xl font-bold text-[#172033]">
              Built for Indian construction enterprises from day one
            </h2>
            <p className="text-[#64748B]">
              Every module enforces server-side authorization, decimal precision, and auditable state changes.
            </p>
          </div>

          <div className="grid gap-6 md:grid-cols-3">
            <Card tone="sky" className="p-6 space-y-3">
              <LockKeyhole className="h-6 w-6 text-[#5278D8]" />
              <h3 className="font-display text-lg font-bold text-[#172033]">Multi-Tenant Security</h3>
              <p className="text-sm text-[#64748B] leading-relaxed">
                Organizations, branches, custom roles, and team memberships are isolated at every API and database boundary.
              </p>
            </Card>
            <Card tone="sage" className="p-6 space-y-3">
              <MapPin className="h-6 w-6 text-emerald-700" />
              <h3 className="font-display text-lg font-bold text-[#172033]">Hyderabad Pilot Ready</h3>
              <p className="text-sm text-[#64748B] leading-relaxed">
                GSTIN & PAN validation, Indian pincode formatting, and multi-city expansion across Telangana and India.
              </p>
            </Card>
            <Card tone="peach" className="p-6 space-y-3">
              <Layers3 className="h-6 w-6 text-amber-700" />
              <h3 className="font-display text-lg font-bold text-[#172033]">Procurement & 3D Roadmap</h3>
              <p className="text-sm text-[#64748B] leading-relaxed">
                Foundation for manual supplier verification, versioned BOQ-to-PO workflows, and parametric 3D takeoff.
              </p>
            </Card>
          </div>
        </section>

        <section id="hyderabad-pilot" className="border-t border-slate-200/70 bg-white py-16">
          <div id="security" className="mx-auto max-w-7xl px-4 sm:px-6 lg:px-8 flex flex-col md:flex-row items-start md:items-center justify-between gap-6">
            <div className="space-y-1.5">
              <h2 className="font-display text-2xl font-bold text-[#172033]">
                Ready to configure your Hyderabad workspace?
              </h2>
              <p className="text-sm text-[#64748B]">
                Create an account, onboard your organization, invite engineering teammates, and review live audit trails.
              </p>
            </div>
            <div className="flex gap-3">
              <Link href="/register">
                <Button>Create Account</Button>
              </Link>
              <Link href="/login">
                <Button variant="outline">Sign In</Button>
              </Link>
            </div>
          </div>
        </section>

        <EnquiryAndContactSection />
      </main>
    </div>
  );
}
