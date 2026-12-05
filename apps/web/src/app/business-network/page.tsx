"use client";

import React, { useMemo, useState } from "react";
import Link from "next/link";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import {
  ArrowRight,
  Building2,
  CheckCircle2,
  FileUp,
  HardHat,
  Landmark,
  MapPin,
  Search,
  ShieldCheck,
  Truck
} from "lucide-react";
import type {
  BusinessCategoryView,
  BusinessProfileView,
  CitySummary,
  DocumentSummary
} from "@tejas-nirman/contracts";
import { Alert, Badge, Button, Card, Input, Label, Select } from "@tejas-nirman/ui";
import { MarketplaceFooter, MarketplaceHeader } from "@/components/public/MarketplaceChrome";
import { SmartImage } from "@/components/ui/SmartImage";
import { ApiClientError, apiRequest, uploadMultipart } from "@/lib/api-client";
import { useAuth } from "@/lib/auth-provider";

export default function BusinessNetworkPage() {
  const { user, isAuthenticated } = useAuth();
  const queryClient = useQueryClient();

  const [selectedCategory, setSelectedCategory] = useState("");
  const [search, setSearch] = useState("");

  // Multi-step onboarding state
  const [step, setStep] = useState<1 | 2 | 3>(1);
  const [businessCategory, setBusinessCategory] = useState("BUILDER");
  const [businessName, setBusinessName] = useState("");
  const [registrationNumber, setRegistrationNumber] = useState("");
  const [cityId, setCityId] = useState("11111111-1111-4111-8111-111111111001");
  const [serviceAreasText, setServiceAreasText] = useState("Hyderabad, Kokapet, Gachibowli");
  const [addressLine1, setAddressLine1] = useState("");
  const [pincode, setPincode] = useState("500034");
  const [contactName, setContactName] = useState("");
  const [contactEmail, setContactEmail] = useState("");
  const [contactPhone, setContactPhone] = useState("");
  const [specialties, setSpecialties] = useState("");
  const [portfolioSummary, setPortfolioSummary] = useState("");
  const [docType, setDocType] = useState("GST_OR_REGISTRATION_CERTIFICATE");
  const [docFile, setDocFile] = useState<File | null>(null);
  const [onboardErr, setOnboardErr] = useState<string | null>(null);
  const [onboardSuccess, setOnboardSuccess] = useState<string | null>(null);

  const catsQuery = useQuery({
    queryKey: ["marketplace", "business-categories"],
    queryFn: async () =>
      (await apiRequest<BusinessCategoryView[]>("/marketplace/business-categories")).data
  });

  const citiesQuery = useQuery({
    queryKey: ["reference", "cities"],
    queryFn: async () => (await apiRequest<CitySummary[]>("/reference/cities")).data
  });

  const businessesQuery = useQuery({
    queryKey: ["marketplace", "businesses", selectedCategory, search],
    queryFn: async () => {
      const qs = new URLSearchParams();
      if (selectedCategory) qs.set("category", selectedCategory);
      if (search.trim()) qs.set("search", search.trim());
      return (await apiRequest<BusinessProfileView[]>(`/marketplace/businesses?${qs.toString()}`)).data;
    }
  });

  const myBusinessesQuery = useQuery({
    queryKey: ["business-network", "my-profiles", user?.id],
    enabled: Boolean(isAuthenticated && user),
    queryFn: async () =>
      (await apiRequest<BusinessProfileView[]>("/business-network/my-profiles")).data
  });

  const registerMutation = useMutation({
    mutationFn: async () => {
      const created = (
        await apiRequest<BusinessProfileView>("/business-network/register", {
          method: "POST",
          body: JSON.stringify({
            businessName,
            businessCategory,
            registrationNumber: registrationNumber || null,
            cityId,
            serviceAreasText,
            addressLine1,
            pincode,
            contactName,
            contactEmail,
            contactPhone,
            specialties,
            portfolioSummary: portfolioSummary || null,
            organizationId: user?.activeOrganizationId ?? null
          })
        })
      ).data;

      if (docFile) {
        const fd = new FormData();
        fd.append("file", docFile);
        fd.append("visibility", "PRIVATE");
        const uploaded = (await uploadMultipart<DocumentSummary>("/documents", fd)).data;
        await apiRequest(`/business-network/my-profiles/${created.id}/documents`, {
          method: "POST",
          body: JSON.stringify({ fileId: uploaded.id, docType })
        });
      }
      return created;
    },
    onSuccess: async (created) => {
      setOnboardErr(null);
      setOnboardSuccess(
        `Submitted "${created.businessName}" (${created.verificationStatus}) for manual admin verification.`
      );
      setBusinessName("");
      setAddressLine1("");
      setSpecialties("");
      setDocFile(null);
      setStep(1);
      await queryClient.invalidateQueries({ queryKey: ["business-network", "my-profiles"] });
    },
    onError: (e) => {
      setOnboardErr(e instanceof ApiClientError ? e.message : "Failed to submit business registration.");
    }
  });

  const categories = useMemo(() => catsQuery.data ?? [], [catsQuery.data]);
  const cities = useMemo(() => citiesQuery.data ?? [], [citiesQuery.data]);
  const businesses = useMemo(() => businessesQuery.data ?? [], [businessesQuery.data]);
  const myApplications = useMemo(() => myBusinessesQuery.data ?? [], [myBusinessesQuery.data]);

  return (
    <div className="min-h-screen bg-[#F8F7F2] text-[#242B29]">
      <MarketplaceHeader />

      <main className="mx-auto max-w-7xl px-4 sm:px-6 lg:px-8 py-12 space-y-12">
        {/* Header + Separate B2B Portals Entry Strip */}
        <div className="space-y-6">
          <div className="flex flex-wrap items-end justify-between gap-4">
            <div className="space-y-2 max-w-2xl">
              <span className="text-xs font-semibold uppercase tracking-widest text-[#C49A50]">
                Verified B2B Ecosystem · Manual Approval Gate
              </span>
              <h1 className="font-display text-3xl sm:text-4xl font-bold text-[#10372D]">
                Tejas Nirman Business Network
              </h1>
              <p className="text-sm text-[#5C6662]">
                Discover approved builders, contractors, architects, material manufacturers,
                construction service providers, and finance partners. New applicants remain private
                until manually reviewed and approved by Platform Administration.
              </p>
            </div>
            <a
              href="#register-business"
              className="inline-flex items-center gap-2 rounded-xl bg-[#174C3C] px-4 py-2.5 text-xs font-semibold text-white hover:bg-[#10372D]"
            >
              <HardHat className="h-4 w-4 text-[#C49A50]" />
              Register Your Business
            </a>
          </div>

          <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
            {[
              {
                title: "Builder & Contractor Portal",
                desc: "Projects, 3D Studio, BOQs, RFQs, Purchase Orders & Delivery Inspection.",
                href: "/login?portal=business",
                icon: Building2
              },
              {
                title: "Supplier Portal",
                desc: "Manual KYC onboarding, Catalog, Price Lists, RFQ Quotes & Order Fulfilment.",
                href: "/login?portal=supplier",
                icon: Truck
              },
              {
                title: "Finance Partner Portal",
                desc: "Consented Home Loan Lead Inbox, Document Requests & Status Tracking.",
                href: "/login?portal=finance",
                icon: Landmark
              },
              {
                title: "Admin Verification Queue",
                desc: "Manual KYC checklist review, corrections, approvals & suspension controls.",
                href: "/admin/businesses",
                icon: ShieldCheck
              }
            ].map((portal) => {
              const Icon = portal.icon;
              return (
                <Link
                  key={portal.title}
                  href={portal.href}
                  className="rounded-2xl border border-[#EDE7DA] bg-white p-4 space-y-2 hover:border-[#C49A50] transition"
                >
                  <Icon className="h-5 w-5 text-[#174C3C]" />
                  <div className="font-display text-sm font-bold text-[#10372D]">{portal.title}</div>
                  <p className="text-xs text-[#5C6662]">{portal.desc}</p>
                </Link>
              );
            })}
          </div>
        </div>

        {/* Category Filter + Approved Businesses Directory */}
        <section className="space-y-5">
          <div className="flex flex-wrap gap-2">
            <button
              type="button"
              onClick={() => setSelectedCategory("")}
              className={`rounded-full px-3.5 py-1.5 text-xs font-semibold border transition ${
                selectedCategory === ""
                  ? "bg-[#174C3C] text-white border-[#174C3C]"
                  : "bg-white text-[#242B29] border-[#EDE7DA] hover:border-[#C49A50]"
              }`}
            >
              All 11 Categories
            </button>
            {categories.map((cat) => (
              <button
                key={cat.code}
                type="button"
                onClick={() => setSelectedCategory(selectedCategory === cat.code ? "" : cat.code)}
                className={`rounded-full px-3.5 py-1.5 text-xs font-semibold border transition ${
                  selectedCategory === cat.code
                    ? "bg-[#174C3C] text-white border-[#174C3C]"
                    : "bg-white text-[#242B29] border-[#EDE7DA] hover:border-[#C49A50]"
                }`}
              >
                {cat.name}
              </button>
            ))}
          </div>

          <Card className="p-4 border-[#EDE7DA] bg-white">
            <div className="relative">
              <Search className="h-4 w-4 text-slate-400 absolute left-3 top-3" />
              <Input
                placeholder="Search approved businesses by name, city corridor, or specialty..."
                value={search}
                onChange={(e) => setSearch(e.target.value)}
                className="pl-9"
              />
            </div>
          </Card>

          {businessesQuery.isLoading ? (
            <div className="grid gap-6 md:grid-cols-2 lg:grid-cols-3">
              {[1, 2, 3].map((n) => (
                <div key={n} className="h-72 rounded-2xl bg-[#EDE7DA]/60 animate-pulse" />
              ))}
            </div>
          ) : businesses.length === 0 ? (
            <Card className="p-8 text-center border-[#EDE7DA]">
              <p className="text-sm text-[#5C6662]">
                No approved businesses match this filter yet.
              </p>
            </Card>
          ) : (
            <div className="grid gap-6 md:grid-cols-2 lg:grid-cols-3">
              {businesses.map((biz) => (
                <Card key={biz.id} className="overflow-hidden border-[#EDE7DA] bg-white flex flex-col justify-between">
                  <div>
                    <SmartImage
                      src={biz.imageUrl}
                      alt={biz.businessName}
                      aspectClass="aspect-[16/9]"
                    />
                    <div className="p-5 space-y-2.5">
                      <div className="flex flex-wrap items-center justify-between gap-2">
                        <Badge className="bg-[#F8F7F2] text-[#174C3C] border border-[#EDE7DA]">
                          {biz.categoryName}
                        </Badge>
                        {biz.demo ? (
                          <Badge className="bg-[#EDE7DA] text-[#242B29]">DEMO PROFILE</Badge>
                        ) : (
                          <Badge className="bg-[#EAF6EE] text-emerald-800">APPROVED</Badge>
                        )}
                      </div>
                      <h2 className="font-display text-lg font-bold text-[#10372D]">
                        {biz.businessName}
                      </h2>
                      <p className="text-xs text-[#5C6662]">{biz.specialties}</p>
                      <div className="text-xs text-[#5C6662] flex items-center gap-1">
                        <MapPin className="h-3.5 w-3.5 text-[#C49A50]" />
                        {biz.serviceAreasText}
                      </div>
                    </div>
                  </div>
                  <div className="px-5 pb-4 pt-2 border-t border-[#EDE7DA] flex items-center justify-between text-xs">
                    <span className="text-[#5C6662]">Ref: {biz.registrationNumber ?? "On File"}</span>
                    <Link href="/contact" className="font-semibold text-[#174C3C] hover:underline">
                      Connect →
                    </Link>
                  </div>
                </Card>
              ))}
            </div>
          )}
        </section>

        {/* Multi-Step Business Registration Onboarding */}
        <section id="register-business" className="scroll-mt-24">
          <Card className="p-7 border-[#EDE7DA] bg-white space-y-6">
            <div className="flex flex-wrap items-center justify-between gap-4 border-b border-[#EDE7DA] pb-4">
              <div>
                <span className="text-xs font-semibold uppercase tracking-wider text-[#C49A50]">
                  Manual Verification Workflow · Starts in PENDING Queue
                </span>
                <h2 className="font-display text-2xl font-bold text-[#10372D]">
                  Register Your Business on Tejas Nirman
                </h2>
              </div>
              <div className="flex gap-2">
                {[1, 2, 3].map((s) => (
                  <button
                    key={s}
                    type="button"
                    onClick={() => setStep(s as 1 | 2 | 3)}
                    className={`rounded-full px-3.5 py-1.5 text-xs font-semibold ${
                      step === s
                        ? "bg-[#174C3C] text-white"
                        : "bg-[#F8F7F2] text-[#5C6662]"
                    }`}
                  >
                    Step {s}
                  </button>
                ))}
              </div>
            </div>

            {!isAuthenticated && (
              <Alert tone="info">
                Sign in or create a free account first so your business application and uploaded KYC
                documents are tied to your authenticated workspace.{" "}
                <Link href="/login?next=/business-network%23register-business" className="font-semibold underline ml-1">
                  Sign In to Continue →
                </Link>
              </Alert>
            )}

            {onboardErr && <Alert tone="error">{onboardErr}</Alert>}
            {onboardSuccess && <Alert tone="success">{onboardSuccess}</Alert>}

            <form
              onSubmit={(e) => {
                e.preventDefault();
                registerMutation.mutate();
              }}
              className="space-y-4"
            >
              {step === 1 && (
                <div className="grid gap-4 sm:grid-cols-3">
                  <div>
                    <Label htmlFor="bn-cat">1. Business Category</Label>
                    <Select
                      id="bn-cat"
                      value={businessCategory}
                      onChange={(e) => setBusinessCategory(e.target.value)}
                      className="mt-1"
                    >
                      {categories.map((c) => (
                        <option key={c.code} value={c.code}>
                          {c.name}
                        </option>
                      ))}
                    </Select>
                  </div>
                  <div>
                    <Label htmlFor="bn-name">2. Company Legal / Trading Name</Label>
                    <Input
                      id="bn-name"
                      required
                      value={businessName}
                      onChange={(e) => setBusinessName(e.target.value)}
                      className="mt-1"
                    />
                  </div>
                  <div>
                    <Label htmlFor="bn-reg">3. GSTIN / COA / RERA / NBFC Ref</Label>
                    <Input
                      id="bn-reg"
                      value={registrationNumber}
                      onChange={(e) => setRegistrationNumber(e.target.value)}
                      placeholder="e.g. 36AAACD..."
                      className="mt-1"
                    />
                  </div>
                  <div className="sm:col-span-3 flex justify-end">
                    <Button type="button" onClick={() => setStep(2)}>
                      Next: Location &amp; Service Areas <ArrowRight className="h-4 w-4 ml-1" />
                    </Button>
                  </div>
                </div>
              )}

              {step === 2 && (
                <div className="grid gap-4 sm:grid-cols-2">
                  <div>
                    <Label htmlFor="bn-city">4. Primary City</Label>
                    <Select
                      id="bn-city"
                      value={cityId}
                      onChange={(e) => setCityId(e.target.value)}
                      className="mt-1"
                    >
                      {cities.map((c) => (
                        <option key={c.id} value={c.id}>
                          {c.name} ({c.stateCode})
                        </option>
                      ))}
                    </Select>
                  </div>
                  <div>
                    <Label htmlFor="bn-areas">5. Service Areas / Localities</Label>
                    <Input
                      id="bn-areas"
                      required
                      value={serviceAreasText}
                      onChange={(e) => setServiceAreasText(e.target.value)}
                      className="mt-1"
                    />
                  </div>
                  <div>
                    <Label htmlFor="bn-addr">Business Address Line 1</Label>
                    <Input
                      id="bn-addr"
                      required
                      value={addressLine1}
                      onChange={(e) => setAddressLine1(e.target.value)}
                      className="mt-1"
                    />
                  </div>
                  <div>
                    <Label htmlFor="bn-pin">Indian Pincode</Label>
                    <Input
                      id="bn-pin"
                      required
                      value={pincode}
                      onChange={(e) => setPincode(e.target.value)}
                      className="mt-1"
                    />
                  </div>
                  <div className="sm:col-span-2 flex justify-between">
                    <Button type="button" variant="secondary" onClick={() => setStep(1)}>
                      Back
                    </Button>
                    <Button type="button" onClick={() => setStep(3)}>
                      Next: Contact &amp; Verification Docs <ArrowRight className="h-4 w-4 ml-1" />
                    </Button>
                  </div>
                </div>
              )}

              {step === 3 && (
                <div className="space-y-4">
                  <div className="grid gap-4 sm:grid-cols-3">
                    <div>
                      <Label htmlFor="bn-cname">Primary Contact Name</Label>
                      <Input
                        id="bn-cname"
                        required
                        value={contactName}
                        onChange={(e) => setContactName(e.target.value)}
                        className="mt-1"
                      />
                    </div>
                    <div>
                      <Label htmlFor="bn-cemail">Contact Email</Label>
                      <Input
                        id="bn-cemail"
                        type="email"
                        required
                        value={contactEmail}
                        onChange={(e) => setContactEmail(e.target.value)}
                        className="mt-1"
                      />
                    </div>
                    <div>
                      <Label htmlFor="bn-cphone">Contact Phone</Label>
                      <Input
                        id="bn-cphone"
                        required
                        value={contactPhone}
                        onChange={(e) => setContactPhone(e.target.value)}
                        className="mt-1"
                      />
                    </div>
                  </div>
                  <div>
                    <Label htmlFor="bn-spec">Specialties &amp; Core Capabilities</Label>
                    <Input
                      id="bn-spec"
                      required
                      value={specialties}
                      onChange={(e) => setSpecialties(e.target.value)}
                      placeholder="e.g. Residential RCC construction, villa architecture, waterproof membranes..."
                      className="mt-1"
                    />
                  </div>
                  <div>
                    <Label htmlFor="bn-portfolio">Portfolio Summary (Optional)</Label>
                    <Input
                      id="bn-portfolio"
                      value={portfolioSummary}
                      onChange={(e) => setPortfolioSummary(e.target.value)}
                      placeholder="Recent completed projects, certifications, or service highlights..."
                      className="mt-1"
                    />
                  </div>
                  <div className="grid gap-4 sm:grid-cols-2 rounded-xl bg-[#F8F7F2] p-4 border border-[#EDE7DA]">
                    <div>
                      <Label htmlFor="bn-doctype">Supporting Document Type (Optional)</Label>
                      <Select
                        id="bn-doctype"
                        value={docType}
                        onChange={(e) => setDocType(e.target.value)}
                        className="mt-1"
                      >
                        <option value="GST_OR_REGISTRATION_CERTIFICATE">GST / Incorporation Certificate</option>
                        <option value="COA_OR_RERA_LICENSE">COA / RERA License</option>
                        <option value="PORTFOLIO_BROCHURE">Portfolio &amp; Reference Projects</option>
                      </Select>
                    </div>
                    <div>
                      <Label htmlFor="bn-docfile">Upload PDF / Image</Label>
                      <div className="mt-1 flex items-center gap-2">
                        <FileUp className="h-4 w-4 text-[#174C3C]" />
                        <input
                          id="bn-docfile"
                          type="file"
                          accept=".pdf,.png,.jpg,.jpeg,.webp"
                          onChange={(e) => setDocFile(e.target.files?.[0] ?? null)}
                          className="text-xs"
                        />
                      </div>
                    </div>
                  </div>
                  <div className="flex justify-between">
                    <Button type="button" variant="secondary" onClick={() => setStep(2)}>
                      Back
                    </Button>
                    <Button
                      type="submit"
                      disabled={!isAuthenticated || registerMutation.isPending}
                      className="bg-[#174C3C] hover:bg-[#10372D] text-white"
                    >
                      <CheckCircle2 className="h-4 w-4 mr-1.5 text-[#C49A50]" />
                      {registerMutation.isPending ? "Submitting Application..." : "Submit for Manual Verification"}
                    </Button>
                  </div>
                </div>
              )}
            </form>

            {isAuthenticated && myApplications.length > 0 && (
              <div className="border-t border-[#EDE7DA] pt-5 space-y-2.5">
                <h3 className="font-display text-sm font-bold text-[#10372D]">
                  My Submitted Business Verification Status
                </h3>
                {myApplications.map((app) => (
                  <div
                    key={app.id}
                    className="rounded-xl border border-[#EDE7DA] bg-[#F8F7F2] px-4 py-3 flex flex-wrap items-center justify-between gap-2 text-xs"
                  >
                    <div>
                      <strong>{app.businessName}</strong> · {app.categoryName} · {app.documents.length} doc(s)
                      {app.reviewerNotes && <span className="ml-2 text-[#5C6662]">({app.reviewerNotes})</span>}
                    </div>
                    <Badge className="bg-white text-[#10372D]">{app.verificationStatus}</Badge>
                  </div>
                ))}
              </div>
            )}
          </Card>
        </section>
      </main>

      <MarketplaceFooter />
    </div>
  );
}
