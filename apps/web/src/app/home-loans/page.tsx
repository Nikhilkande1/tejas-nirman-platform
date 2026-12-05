"use client";

import React, { useMemo, useState } from "react";
import { useMutation, useQuery } from "@tanstack/react-query";
import {
  AlertTriangle,
  Building2,
  Calculator,
  CheckCircle2,
  FileSearch,
  ShieldCheck
} from "lucide-react";
import type {
  EmiCalculateResponse,
  FinancePartnerView,
  LoanEnquiryView
} from "@tejas-nirman/contracts";
import { Alert, Badge, Button, Card, Input, Label, Select } from "@tejas-nirman/ui";
import { MarketplaceFooter, MarketplaceHeader } from "@/components/public/MarketplaceChrome";
import { PageHeroBanner } from "@/components/public/PageHeroBanner";
import { ApiClientError, apiRequest } from "@/lib/api-client";
import { MEDIA_MANIFEST } from "@/lib/media-manifest";

const LOAN_CATEGORIES = [
  { code: "HOME_PURCHASE", label: "Home Purchase Loan" },
  { code: "HOME_CONSTRUCTION", label: "Home Construction Loan" },
  { code: "PLOT_PURCHASE", label: "Plot Purchase Loan" },
  { code: "PLOT_PLUS_CONSTRUCTION", label: "Plot + Construction Loan" },
  { code: "HOME_RENOVATION", label: "Home Renovation Loan" },
  { code: "HOME_EXTENSION", label: "Home Extension Loan" },
  { code: "HOME_IMPROVEMENT", label: "Home Improvement & Solar" },
  { code: "BALANCE_TRANSFER", label: "Balance Transfer Enquiry" },
  { code: "LOAN_TOP_UP", label: "Loan Top-Up Enquiry" }
];

const STATUS_TIMELINE = [
  "SUBMITTED",
  "UNDER_REVIEW",
  "DOCUMENTS_REQUESTED",
  "REFERRED_TO_PARTNER",
  "PARTNER_CONTACTED",
  "APPLICATION_IN_PROGRESS",
  "CLOSED"
];

function computeLocalEmi(principal: number, annualRate: number, years: number) {
  const months = Math.max(1, years * 12);
  if (annualRate <= 0) {
    const emi = principal / months;
    return { emi, totalInterest: 0, totalRepayment: principal };
  }
  const r = annualRate / 1200;
  const f = Math.pow(1 + r, months);
  const emi = (principal * r * f) / (f - 1);
  const totalRepayment = emi * months;
  return {
    emi: Math.round(emi),
    totalInterest: Math.round(totalRepayment - principal),
    totalRepayment: Math.round(totalRepayment)
  };
}

export default function HomeLoansPage() {
  // EMI Calculator state
  const [emiPrincipal, setEmiPrincipal] = useState(7500000);
  const [emiRate, setEmiRate] = useState(8.75);
  const [emiYears, setEmiYears] = useState(20);
  const [serverEmi, setServerEmi] = useState<EmiCalculateResponse | null>(null);

  // Customer Finance Journey state
  const [financeCategory, setFinanceCategory] = useState("HOME_CONSTRUCTION");
  const [propertyLocation, setPropertyLocation] = useState("Kokapet, Hyderabad");
  const [propertyValue, setPropertyValue] = useState("14000000");
  const [constructionBudget, setConstructionBudget] = useState("7500000");
  const [requestedLoan, setRequestedLoan] = useState("8500000");
  const [employmentType, setEmploymentType] = useState("SALARIED");
  const [monthlyIncomeRange, setMonthlyIncomeRange] = useState("₹2,00,000 - ₹3,50,000");
  const [existingEmiRange, setExistingEmiRange] = useState("₹0 - ₹15,000");
  const [creditScoreRange, setCreditScoreRange] = useState("750+ (Voluntary)");
  const [applicantName, setApplicantName] = useState("");
  const [applicantEmail, setApplicantEmail] = useState("");
  const [applicantPhone, setApplicantPhone] = useState("");
  const [selectedPartnerId, setSelectedPartnerId] = useState("");
  const [consentAccepted, setConsentAccepted] = useState(false);

  const [submitErr, setSubmitErr] = useState<string | null>(null);
  const [submittedEnquiry, setSubmittedEnquiry] = useState<LoanEnquiryView | null>(null);

  // Tracker state
  const [trackRef, setTrackRef] = useState("LNQ-DEMO01");
  const [trackEmail, setTrackEmail] = useState("srinivas.demo@example.in");
  const [trackedEnquiry, setTrackedEnquiry] = useState<LoanEnquiryView | null>(null);
  const [trackErr, setTrackErr] = useState<string | null>(null);

  const localEmi = useMemo(
    () => computeLocalEmi(emiPrincipal, emiRate, emiYears),
    [emiPrincipal, emiRate, emiYears]
  );

  const partnersQuery = useQuery({
    queryKey: ["marketplace", "finance-partners", financeCategory],
    queryFn: async () =>
      (
        await apiRequest<FinancePartnerView[]>(
          `/marketplace/finance-partners?loanCategory=${financeCategory}`
        )
      ).data
  });

  const emiMutation = useMutation({
    mutationFn: async () =>
      (
        await apiRequest<EmiCalculateResponse>("/marketplace/emi-calculate", {
          method: "POST",
          body: JSON.stringify({
            loanAmountInr: emiPrincipal,
            annualInterestRate: emiRate,
            tenureYears: emiYears,
            saveScenario: true
          })
        })
      ).data,
    onSuccess: (data) => setServerEmi(data)
  });

  const loanSubmitMutation = useMutation({
    mutationFn: async () =>
      (
        await apiRequest<LoanEnquiryView>("/marketplace/loan-enquiries", {
          method: "POST",
          body: JSON.stringify({
            financeCategory,
            propertyLocation,
            estimatedPropertyValueInr: Number(propertyValue) || 1000000,
            constructionBudgetInr: Number(constructionBudget) || 0,
            requestedLoanAmountInr: Number(requestedLoan) || 500000,
            employmentType,
            monthlyIncomeRange,
            existingEmiRange,
            creditScoreRange,
            applicantName,
            applicantEmail,
            applicantPhone,
            preferredFinancePartnerId: selectedPartnerId || null,
            consentAccepted,
            consentText:
              "I explicitly consent to Tejas Nirman sharing this finance enquiry and affordability details with the chosen regulated lending partner solely for loan assistance contact. I understand Tejas Nirman is not a bank or lender."
          })
        })
      ).data,
    onSuccess: (created) => {
      setSubmitErr(null);
      setSubmittedEnquiry(created);
      setTrackRef(created.referenceCode);
      setTrackEmail(created.applicantEmail);
      setTrackedEnquiry(created);
    },
    onError: (e) => {
      setSubmitErr(e instanceof ApiClientError ? e.message : "Failed to submit loan enquiry.");
    }
  });

  const trackMutation = useMutation({
    mutationFn: async () => {
      const qs = new URLSearchParams({ referenceCode: trackRef, email: trackEmail });
      return (await apiRequest<LoanEnquiryView>(`/marketplace/loan-enquiries/track?${qs.toString()}`))
        .data;
    },
    onSuccess: (data) => {
      setTrackErr(null);
      setTrackedEnquiry(data);
    },
    onError: (e) => {
      setTrackErr(e instanceof ApiClientError ? e.message : "Reference & email did not match.");
      setTrackedEnquiry(null);
    }
  });

  const partners = partnersQuery.data ?? [];
  const totalIndicativeCost =
    (Number(propertyValue) || 0) + (Number(constructionBudget) || 0);
  const indicativeMin = Math.round(totalIndicativeCost * 0.65);
  const indicativeMax = Math.round(totalIndicativeCost * 0.82);

  return (
    <div className="min-h-screen bg-[#EEF2FA]/40 text-[#1E2433]">
      <MarketplaceHeader />

      <main className="mx-auto max-w-7xl px-4 sm:px-6 lg:px-8 py-10 space-y-10">
        {/* Visual Hero + Compliance Header */}
        <div className="space-y-5">
          <PageHeroBanner
            eyebrow="Banking, Home Loan & Construction Finance Support"
            badgeText="8.50% Indicative Onwards"
            title="Home Loans & Construction Financing Assistance"
            description="Estimate reducing-balance EMIs, model stage-linked plot-plus-construction disbursement eligibility, and route consent-protected finance enquiries to authorized lending desks."
            imageSrc={MEDIA_MANIFEST.homeLoanAdvisory.src}
            imageAlt={MEDIA_MANIFEST.homeLoanAdvisory.alt}
            metrics={[
              { label: "EMI Formula", value: "Reducing Bal." },
              { label: "Max Tenure", value: "Up to 30 Yrs" },
              { label: "Data Privacy", value: "AES-256-GCM" }
            ]}
            primaryCta={{ label: "Finance Partner Portal Login", href: "/portal/finance" }}
            secondaryCta={{ label: "Explore 3D Cost Estimator", href: "/build-your-home" }}
          />

          <div className="rounded-2xl border border-amber-200 bg-[#FFF2E6]/70 p-4 flex items-start gap-3 text-xs text-amber-950">
            <AlertTriangle className="h-5 w-5 text-amber-700 shrink-0 mt-0.5" />
            <div>
              <strong>Regulatory Transparency Notice:</strong> Tejas Nirman is a property &amp;
              construction marketplace platform, <strong>not a bank, HFC, or NBFC lender</strong>.
              EMI outputs, indicative affordability ranges, and sample product sheets labeled{" "}
              <Badge className="bg-white text-amber-900 mx-1">DEMO</Badge> are not loan offers or
              approvals. Underwriting, KYC verification, and final interest rates are determined
              exclusively by regulated lending institutions. Never enter netbanking passwords, ATM PINs,
              or OTPs here.
            </div>
          </div>
        </div>

        {/* Row 1: Functional Reducing-Balance EMI Calculator + Finance Categories */}
        <div className="grid lg:grid-cols-12 gap-8 items-start">
          <Card className="lg:col-span-6 p-6 tn-glass space-y-5">
            <div className="flex items-center justify-between">
              <div className="flex items-center gap-2">
                <Calculator className="h-5 w-5 text-[#5D7CE6]" />
                <h2 className="font-display text-xl font-bold text-[#1E2433]">
                  Reducing-Balance EMI Calculator
                </h2>
              </div>
              <Badge className="bg-[#EEF2FA] text-[#636E85]">Indicative Estimate Only</Badge>
            </div>

            <div className="space-y-4">
              <div>
                <div className="flex justify-between text-xs font-semibold mb-1">
                  <Label htmlFor="emi-principal">Loan Amount (INR)</Label>
                  <span className="text-[#5D7CE6]">
                    ₹{emiPrincipal.toLocaleString("en-IN")}
                  </span>
                </div>
                <Input
                  id="emi-principal"
                  type="number"
                  min={100000}
                  max={500000000}
                  step={100000}
                  value={emiPrincipal}
                  onChange={(e) => setEmiPrincipal(Math.max(50000, Number(e.target.value) || 0))}
                />
              </div>

              <div className="grid grid-cols-2 gap-4">
                <div>
                  <Label htmlFor="emi-rate">Annual Interest Rate (%)</Label>
                  <Input
                    id="emi-rate"
                    type="number"
                    min={0}
                    max={30}
                    step={0.05}
                    value={emiRate}
                    onChange={(e) => setEmiRate(Math.max(0, Number(e.target.value) || 0))}
                    className="mt-1"
                  />
                </div>
                <div>
                  <Label htmlFor="emi-years">Loan Tenure (Years)</Label>
                  <Input
                    id="emi-years"
                    type="number"
                    min={1}
                    max={35}
                    value={emiYears}
                    onChange={(e) => setEmiYears(Math.max(1, Number(e.target.value) || 1))}
                    className="mt-1"
                  />
                </div>
              </div>

              <div className="rounded-2xl bg-[#1E2433] text-[#EEF2FA] p-5 space-y-4">
                <div>
                  <div className="text-xs text-[#E3EAF8]/80">
                    Estimated Monthly EMI ({emiYears * 12} months)
                  </div>
                  <div className="font-display text-3xl font-bold text-white mt-1">
                    ₹{(serverEmi?.monthlyEmiInr ?? localEmi.emi).toLocaleString("en-IN")} / mo
                  </div>
                </div>
                <div className="grid grid-cols-3 gap-3 border-t border-white/15 pt-3 text-xs">
                  <div>
                    <div className="text-[#E3EAF8]/70">Principal</div>
                    <div className="font-semibold text-white">
                      ₹{emiPrincipal.toLocaleString("en-IN")}
                    </div>
                  </div>
                  <div>
                    <div className="text-[#E3EAF8]/70">Total Interest</div>
                    <div className="font-semibold text-[#7896F6]">
                      ₹{(serverEmi?.totalInterestInr ?? localEmi.totalInterest).toLocaleString("en-IN")}
                    </div>
                  </div>
                  <div>
                    <div className="text-[#E3EAF8]/70">Total Repayment</div>
                    <div className="font-semibold text-white">
                      ₹{(serverEmi?.totalRepaymentInr ?? localEmi.totalRepayment).toLocaleString("en-IN")}
                    </div>
                  </div>
                </div>
              </div>

              <div className="flex flex-wrap items-center justify-between gap-2">
                <Button
                  type="button"
                  onClick={() => emiMutation.mutate()}
                  disabled={emiMutation.isPending}
                  className="bg-[#5D7CE6] hover:bg-[#1E2433] text-white"
                >
                  {emiMutation.isPending ? "Calculating..." : "Verify & Save Scenario to API"}
                </Button>
                <span className="text-[11px] text-[#636E85]">
                  {serverEmi ? "Verified server calculation active" : "Estimate — not a loan sanction"}
                </span>
              </div>
            </div>
          </Card>

          {/* 9 Finance Categories & Authorized/Demo Partners */}
          <Card className="lg:col-span-6 p-6 tn-glass space-y-5">
            <h2 className="font-display text-xl font-bold text-[#1E2433]">
              Step 1 &amp; 4 · Finance Categories &amp; Partner Products
            </h2>
            <div className="grid grid-cols-2 sm:grid-cols-3 gap-2">
              {LOAN_CATEGORIES.map((cat) => (
                <button
                  key={cat.code}
                  type="button"
                  onClick={() => setFinanceCategory(cat.code)}
                  className={`rounded-xl border px-3 py-2 text-left text-xs font-semibold transition ${
                    financeCategory === cat.code
                      ? "bg-[#5D7CE6] text-white border-[#5D7CE6]"
                      : "bg-[#EEF2FA] text-[#1E2433] border-[#E3EAF8] hover:border-[#7896F6]"
                  }`}
                >
                  {cat.label}
                </button>
              ))}
            </div>

            <div className="space-y-3 pt-2 border-t border-[#E3EAF8]">
              <div className="text-xs font-semibold uppercase tracking-wider text-[#636E85]">
                Sample Partner Categories for {LOAN_CATEGORIES.find((c) => c.code === financeCategory)?.label}
              </div>
              {partnersQuery.isLoading ? (
                <div className="h-24 rounded-xl bg-[#E3EAF8]/60 animate-pulse" />
              ) : partners.length === 0 ? (
                <p className="text-xs text-[#636E85]">No active partner categories for this type yet.</p>
              ) : (
                partners.map((partner) => (
                  <div
                    key={partner.id}
                    className="rounded-xl border tn-glass-soft p-4 space-y-2"
                  >
                    <div className="flex items-center justify-between gap-2">
                      <div className="font-display font-bold text-sm text-[#1E2433] flex items-center gap-1.5">
                        <Building2 className="h-4 w-4 text-[#5D7CE6]" />
                        {partner.partnerName}
                      </div>
                      <Badge className="bg-[#E3EAF8] text-[#1E2433]">
                        {partner.verificationStatus}
                      </Badge>
                    </div>
                    <p className="text-xs text-[#636E85]">
                      {partner.institutionCategory} · Cities: {partner.serviceableCities}
                    </p>
                    {partner.products.map((prod) => (
                      <div
                        key={prod.id}
                        className="rounded-lg bg-white border border-[#E3EAF8] px-3 py-2 flex flex-wrap items-center justify-between gap-2 text-xs"
                      >
                        <div>
                          <div className="font-semibold text-[#1E2433]">{prod.productTitle}</div>
                          <div className="text-[11px] text-[#636E85]">{prod.eligibilitySummary}</div>
                        </div>
                        <div className="text-right">
                          <div className="font-semibold text-[#5D7CE6]">
                            {prod.indicativeRateMin}% – {prod.indicativeRateMax}% p.a.
                          </div>
                          <div className="text-[11px] text-[#636E85]">
                            Up to {prod.maxTenureYears} yrs · {prod.maxLtvPercent}% LTV
                          </div>
                        </div>
                      </div>
                    ))}
                  </div>
                ))
              )}
            </div>
          </Card>
        </div>

        {/* Row 2: Consent-Backed Loan Enquiry Form & Status Tracker */}
        <div className="grid lg:grid-cols-12 gap-8 items-start">
          <Card className="lg:col-span-7 p-6 tn-glass space-y-5">
            <div>
              <span className="text-xs font-semibold uppercase tracking-wider text-[#7896F6]">
                Steps 2, 3 &amp; 5 · Explicit Consent Required
              </span>
              <h2 className="font-display text-2xl font-bold text-[#1E2433]">
                Submit Consent-Based Loan Assistance Enquiry
              </h2>
            </div>

            {submitErr && <Alert tone="error">{submitErr}</Alert>}
            {submittedEnquiry && (
              <Alert tone="success">
                Enquiry <strong>{submittedEnquiry.referenceCode}</strong> submitted and routed to{" "}
                <strong>{submittedEnquiry.assignedPartnerName}</strong> (Consent timestamp recorded).
              </Alert>
            )}

            <form
              onSubmit={(e) => {
                e.preventDefault();
                loanSubmitMutation.mutate();
              }}
              className="space-y-4"
            >
              <div className="grid sm:grid-cols-2 gap-3">
                <div>
                  <Label htmlFor="le-loc">Property or Plot Location</Label>
                  <Input
                    id="le-loc"
                    required
                    value={propertyLocation}
                    onChange={(e) => setPropertyLocation(e.target.value)}
                  />
                </div>
                <div>
                  <Label htmlFor="le-emp">Employment Type</Label>
                  <Select
                    id="le-emp"
                    value={employmentType}
                    onChange={(e) => setEmploymentType(e.target.value)}
                  >
                    <option value="SALARIED">Salaried</option>
                    <option value="SELF_EMPLOYED_PROFESSIONAL">Self-Employed Professional</option>
                    <option value="BUSINESS_OWNER">Business Owner</option>
                    <option value="NRI">NRI</option>
                  </Select>
                </div>
                <div>
                  <Label htmlFor="le-val">Estimated Property Value (INR)</Label>
                  <Input
                    id="le-val"
                    type="number"
                    required
                    value={propertyValue}
                    onChange={(e) => setPropertyValue(e.target.value)}
                  />
                </div>
                <div>
                  <Label htmlFor="le-bud">Construction Budget (INR)</Label>
                  <Input
                    id="le-bud"
                    type="number"
                    required
                    value={constructionBudget}
                    onChange={(e) => setConstructionBudget(e.target.value)}
                  />
                </div>
                <div>
                  <Label htmlFor="le-req">Requested Loan Amount (INR)</Label>
                  <Input
                    id="le-req"
                    type="number"
                    required
                    value={requestedLoan}
                    onChange={(e) => setRequestedLoan(e.target.value)}
                  />
                </div>
                <div>
                  <Label htmlFor="le-inc">Monthly Income Range</Label>
                  <Select
                    id="le-inc"
                    value={monthlyIncomeRange}
                    onChange={(e) => setMonthlyIncomeRange(e.target.value)}
                  >
                    <option value="₹75,000 - ₹1,50,000">₹75,000 – ₹1,50,000</option>
                    <option value="₹1,50,000 - ₹2,50,000">₹1,50,000 – ₹2,50,000</option>
                    <option value="₹2,00,000 - ₹3,50,000">₹2,00,000 – ₹3,50,000</option>
                    <option value="₹3,50,000+">₹3,50,000+</option>
                  </Select>
                </div>
                <div>
                  <Label htmlFor="le-emi">Existing Monthly EMIs</Label>
                  <Select
                    id="le-emi"
                    value={existingEmiRange}
                    onChange={(e) => setExistingEmiRange(e.target.value)}
                  >
                    <option value="Nil">Nil</option>
                    <option value="₹0 - ₹15,000">₹0 – ₹15,000</option>
                    <option value="₹15,000 - ₹35,000">₹15,000 – ₹35,000</option>
                    <option value="₹35,000+">₹35,000+</option>
                  </Select>
                </div>
                <div>
                  <Label htmlFor="le-cibil">Credit Score Range (Optional)</Label>
                  <Select
                    id="le-cibil"
                    value={creditScoreRange}
                    onChange={(e) => setCreditScoreRange(e.target.value)}
                  >
                    <option value="">Prefer not to share now</option>
                    <option value="750+ (Voluntary)">750+ (Excellent)</option>
                    <option value="700-749 (Voluntary)">700 – 749 (Good)</option>
                    <option value="Below 700 (Voluntary)">Below 700</option>
                  </Select>
                </div>
              </div>

              {/* Step 3: Live Indicative Affordability Banner */}
              <div className="rounded-2xl bg-[#EEF2FA] border border-[#E3EAF8] p-4 space-y-1">
                <div className="text-xs font-semibold text-[#5D7CE6]">
                  Indicative Property-Value Benchmark Range (Estimate Only — Not Sanction)
                </div>
                <div className="font-display text-lg font-bold text-[#1E2433]">
                  ₹{(indicativeMin / 100000).toFixed(1)} Lakhs – ₹{(indicativeMax / 100000).toFixed(1)} Lakhs
                </div>
              </div>

              <div className="grid sm:grid-cols-3 gap-3">
                <div>
                  <Label htmlFor="le-name">Applicant Full Name</Label>
                  <Input
                    id="le-name"
                    required
                    value={applicantName}
                    onChange={(e) => setApplicantName(e.target.value)}
                  />
                </div>
                <div>
                  <Label htmlFor="le-email">Email</Label>
                  <Input
                    id="le-email"
                    type="email"
                    required
                    value={applicantEmail}
                    onChange={(e) => setApplicantEmail(e.target.value)}
                  />
                </div>
                <div>
                  <Label htmlFor="le-phone">Mobile Number</Label>
                  <Input
                    id="le-phone"
                    required
                    value={applicantPhone}
                    onChange={(e) => setApplicantPhone(e.target.value)}
                  />
                </div>
              </div>

              {partners.length > 0 && (
                <div>
                  <Label htmlFor="le-partner">Target Finance Partner (Optional)</Label>
                  <Select
                    id="le-partner"
                    value={selectedPartnerId}
                    onChange={(e) => setSelectedPartnerId(e.target.value)}
                  >
                    <option value="">Auto-route to Tejas Nirman Partner Desk</option>
                    {partners.map((p) => (
                      <option key={p.id} value={p.id}>
                        {p.partnerName} ({p.verificationStatus})
                      </option>
                    ))}
                  </Select>
                </div>
              )}

              <label className="flex items-start gap-2.5 rounded-xl border tn-glass-soft p-3 text-xs text-[#1E2433]">
                <input
                  type="checkbox"
                  checked={consentAccepted}
                  onChange={(e) => setConsentAccepted(e.target.checked)}
                  className="mt-0.5 h-4 w-4 accent-[#5D7CE6]"
                />
                <span>
                  <strong>Explicit Customer Consent:</strong> I authorize Tejas Nirman to store
                  this finance enquiry and share it solely with the selected lending partner for
                  home/construction financing assistance.
                </span>
              </label>

              <Button
                type="submit"
                disabled={!consentAccepted || loanSubmitMutation.isPending}
                className="w-full bg-[#5D7CE6] hover:bg-[#1E2433] text-white py-3"
              >
                <ShieldCheck className="h-4 w-4 mr-2 text-[#7896F6]" />
                {loanSubmitMutation.isPending ? "Recording Consent & Submitting..." : "Submit Loan Assistance Enquiry"}
              </Button>
            </form>
          </Card>

          {/* Step 7: Loan Enquiry Status Tracker */}
          <Card className="lg:col-span-5 p-6 tn-glass space-y-5">
            <div className="flex items-center gap-2">
              <FileSearch className="h-5 w-5 text-[#5D7CE6]" />
              <h2 className="font-display text-xl font-bold text-[#1E2433]">
                Step 7 · Track Loan Enquiry Status
              </h2>
            </div>

            <form
              onSubmit={(e) => {
                e.preventDefault();
                trackMutation.mutate();
              }}
              className="space-y-3"
            >
              <div>
                <Label htmlFor="tr-ref">Reference Code</Label>
                <Input
                  id="tr-ref"
                  value={trackRef}
                  onChange={(e) => setTrackRef(e.target.value)}
                />
              </div>
              <div>
                <Label htmlFor="tr-email">Applicant Email</Label>
                <Input
                  id="tr-email"
                  type="email"
                  value={trackEmail}
                  onChange={(e) => setTrackEmail(e.target.value)}
                />
              </div>
              <Button
                type="submit"
                variant="secondary"
                disabled={trackMutation.isPending}
                className="w-full"
              >
                Check Status
              </Button>
            </form>

            {trackErr && <Alert tone="error">{trackErr}</Alert>}

            {trackedEnquiry && (
              <div className="rounded-2xl border tn-glass-soft p-4 space-y-3">
                <div className="flex items-center justify-between gap-2">
                  <span className="font-mono text-xs font-bold text-[#5D7CE6]">
                    {trackedEnquiry.referenceCode}
                  </span>
                  <Badge className="bg-[#5D7CE6] text-white">
                    {trackedEnquiry.status.replace(/_/g, " ")}
                  </Badge>
                </div>
                <div className="text-xs text-[#636E85]">
                  Partner: <strong className="text-[#1E2433]">{trackedEnquiry.assignedPartnerName}</strong> ·{" "}
                  Requested ₹{trackedEnquiry.requestedLoanAmountInr.toLocaleString("en-IN")}
                </div>
                {trackedEnquiry.requestedDocumentsNote && (
                  <div className="rounded-lg bg-white p-2.5 text-xs border border-[#E3EAF8]">
                    <strong>Documents Requested:</strong> {trackedEnquiry.requestedDocumentsNote}
                  </div>
                )}

                <div className="space-y-1.5 pt-2 border-t border-[#E3EAF8]">
                  {STATUS_TIMELINE.map((st) => {
                    const currentIdx = STATUS_TIMELINE.indexOf(trackedEnquiry.status);
                    const stepIdx = STATUS_TIMELINE.indexOf(st);
                    const reached = stepIdx <= currentIdx;
                    return (
                      <div key={st} className="flex items-center gap-2 text-xs">
                        <CheckCircle2
                          className={`h-3.5 w-3.5 ${
                            reached ? "text-[#5D7CE6]" : "text-slate-300"
                          }`}
                        />
                        <span className={reached ? "font-semibold text-[#1E2433]" : "text-slate-400"}>
                          {st.replace(/_/g, " ")}
                        </span>
                      </div>
                    );
                  })}
                </div>
              </div>
            )}
          </Card>
        </div>
      </main>

      <MarketplaceFooter />
    </div>
  );
}
