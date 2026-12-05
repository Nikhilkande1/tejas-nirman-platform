"use client";

import React, { useState } from "react";
import { Building2, Clock, Mail, MapPin, Phone, Send } from "lucide-react";
import type { CreateEnquiryRequest, EnquiryView } from "@tejas-nirman/contracts";
import { Alert, Badge, Button, Card, Input, Label, Select } from "@tejas-nirman/ui";
import { SmartImage } from "@/components/ui/SmartImage";
import { ApiClientError, apiRequest } from "@/lib/api-client";
import { MEDIA_MANIFEST } from "@/lib/media-manifest";

export const CONTACT_DETAILS = {
  companyLegalName: "Tejas Nirman Infrastructure Technologies Pvt Ltd",
  hqAddress: "Plot 19, Road No 12, Banjara Hills, Hyderabad, Telangana 500034",
  salesEmail: "procurement@tejasnirman.in",
  supplierEmail: "suppliers@tejasnirman.in",
  phone: "+91 40 4890 2200",
  hours: "Mon - Sat, 9:30 AM - 6:30 PM IST",
  pilotCities: "Hyderabad (Pilot HQ), Bengaluru, Mumbai, Pune, Chennai, Visakhapatnam"
};

export function EnquiryAndContactSection() {
  const [fullName, setFullName] = useState("");
  const [companyName, setCompanyName] = useState("");
  const [email, setEmail] = useState("");
  const [phone, setPhone] = useState("");
  const [cityName, setCityName] = useState("Hyderabad");
  const [enquiryType, setEnquiryType] = useState("B2B_PROCUREMENT");
  const [plotSizeSqft, setPlotSizeSqft] = useState("");
  const [budgetRange, setBudgetRange] = useState("");
  const [preferredContactWindow, setPreferredContactWindow] = useState("10:00 AM - 1:00 PM IST");
  const [requirementsText, setRequirementsText] = useState("");

  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [submitted, setSubmitted] = useState<EnquiryView | null>(null);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError(null);
    setSubmitting(true);
    try {
      const payload: CreateEnquiryRequest = {
        fullName,
        companyName: companyName || undefined,
        email,
        phone,
        cityName,
        enquiryType,
        plotSizeSqft: plotSizeSqft || undefined,
        budgetRange: budgetRange || undefined,
        preferredContactWindow: preferredContactWindow || undefined,
        requirementsText
      };
      const res = await apiRequest<EnquiryView>("/public/enquiries", {
        method: "POST",
        body: JSON.stringify(payload)
      });
      setSubmitted(res.data);
      setFullName("");
      setCompanyName("");
      setEmail("");
      setPhone("");
      setPlotSizeSqft("");
      setBudgetRange("");
      setRequirementsText("");
    } catch (err) {
      if (err instanceof ApiClientError && err.fieldErrors.length > 0) {
        setError(err.fieldErrors.map((f) => f.message).join(" · "));
      } else {
        setError(err instanceof ApiClientError ? err.message : "Unable to submit enquiry right now.");
      }
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <section id="enquiries" className="border-t border-slate-200/70 bg-[#EEF2FA] py-16">
      <div className="mx-auto max-w-7xl px-4 sm:px-6 lg:px-8 grid gap-8 lg:grid-cols-12 items-start">
        {/* Left: Direct Contact Details & Pilot Desk Info */}
        <div className="lg:col-span-5 space-y-6">
          <div className="space-y-2">
            <Badge tone="sky">Requirements & Contact Desk</Badge>
            <h2 className="font-display text-3xl font-bold text-[#1E2433]">
              Share your project or supplier requirements
            </h2>
            <p className="text-sm text-[#636E85] leading-relaxed">
              Every requirement submitted here is stored in PostgreSQL and assigned a live tracking reference for our Hyderabad engineering and procurement desks.
            </p>
          </div>

          <Card tone="white" className="overflow-hidden tn-glass">
            <SmartImage
              src={MEDIA_MANIFEST.boutiqueCommercialBay.src}
              alt="Tejas Nirman Hyderabad Banjara Hills Advisory Office"
              aspectClass="aspect-[21/9]"
              caption="Hyderabad Engineering & Procurement Desk"
            />
            <div className="p-6 space-y-4">
              <h3 className="font-display text-base font-bold text-[#1E2433]">
                {CONTACT_DETAILS.companyLegalName}
              </h3>

            <div className="space-y-3 text-sm text-[#475569]">
              <div className="flex items-start gap-3">
                <MapPin className="h-4 w-4 text-[#5D7CE6] mt-1 shrink-0" />
                <div>
                  <div className="font-medium text-[#1E2433]">Hyderabad Pilot Office</div>
                  <div>{CONTACT_DETAILS.hqAddress}</div>
                </div>
              </div>

              <div className="flex items-start gap-3">
                <Phone className="h-4 w-4 text-[#5D7CE6] mt-1 shrink-0" />
                <div>
                  <div className="font-medium text-[#1E2433]">Direct Desk</div>
                  <div>{CONTACT_DETAILS.phone}</div>
                </div>
              </div>

              <div className="flex items-start gap-3">
                <Mail className="h-4 w-4 text-[#5D7CE6] mt-1 shrink-0" />
                <div>
                  <div className="font-medium text-[#1E2433]">Enterprise Procurement & 3D Studio</div>
                  <div>{CONTACT_DETAILS.salesEmail}</div>
                  <div className="text-xs text-[#636E85] mt-0.5">
                    Supplier Verification: {CONTACT_DETAILS.supplierEmail}
                  </div>
                </div>
              </div>

              <div className="flex items-start gap-3">
                <Clock className="h-4 w-4 text-[#5D7CE6] mt-1 shrink-0" />
                <div>
                  <div className="font-medium text-[#1E2433]">Operating Hours</div>
                  <div>{CONTACT_DETAILS.hours}</div>
                </div>
              </div>

              <div className="flex items-start gap-3">
                <Building2 className="h-4 w-4 text-[#5D7CE6] mt-1 shrink-0" />
                <div>
                  <div className="font-medium text-[#1E2433]">Active Coverage</div>
                  <div className="text-xs text-[#636E85]">{CONTACT_DETAILS.pilotCities}</div>
                </div>
              </div>
            </div>
            </div>
          </Card>
        </div>

        {/* Right: Requirements / Enquiries Form */}
        <Card tone="white" className="lg:col-span-7 p-6 sm:p-8 space-y-5">
          <div>
            <h3 className="font-display text-xl font-bold text-[#1E2433]">
              Project Requirements & Enquiry Form
            </h3>
            <p className="text-xs text-[#636E85] mt-1">
              Provide plot specifications, BOQ material categories, or supplier onboarding details.
            </p>
          </div>

          {submitted && (
            <Alert tone="success">
              Requirement logged under reference <strong>{submitted.referenceCode}</strong> for {submitted.cityName}. Our team can now review it in the workspace enquiries queue.
            </Alert>
          )}
          {error && <Alert tone="error">{error}</Alert>}

          <form onSubmit={handleSubmit} className="grid gap-4 sm:grid-cols-2">
            <div>
              <Label htmlFor="enq-name" required>Full Name</Label>
              <Input
                id="enq-name"
                value={fullName}
                onChange={(e) => setFullName(e.target.value)}
                placeholder="Karthikeya Reddy"
                required
                minLength={2}
              />
            </div>
            <div>
              <Label htmlFor="enq-company">Company / Organization</Label>
              <Input
                id="enq-company"
                value={companyName}
                onChange={(e) => setCompanyName(e.target.value)}
                placeholder="Deccan Developers Pvt Ltd"
              />
            </div>

            <div>
              <Label htmlFor="enq-email" required>Work Email</Label>
              <Input
                id="enq-email"
                type="email"
                value={email}
                onChange={(e) => setEmail(e.target.value)}
                placeholder="name@company.in"
                required
              />
            </div>
            <div>
              <Label htmlFor="enq-phone" required>Mobile Number (10 digits)</Label>
              <Input
                id="enq-phone"
                value={phone}
                onChange={(e) => setPhone(e.target.value)}
                placeholder="9849012345"
                required
                pattern="^[6-9][0-9]{9}$"
              />
            </div>

            <div>
              <Label htmlFor="enq-city" required>City</Label>
              <Select id="enq-city" value={cityName} onChange={(e) => setCityName(e.target.value)}>
                <option value="Hyderabad">Hyderabad (Telangana Pilot)</option>
                <option value="Bengaluru">Bengaluru</option>
                <option value="Mumbai">Mumbai</option>
                <option value="Pune">Pune</option>
                <option value="Chennai">Chennai</option>
                <option value="Visakhapatnam">Visakhapatnam</option>
              </Select>
            </div>
            <div>
              <Label htmlFor="enq-type" required>Requirement Category</Label>
              <Select id="enq-type" value={enquiryType} onChange={(e) => setEnquiryType(e.target.value)}>
                <option value="B2B_PROCUREMENT">B2B Materials & BOQ Procurement</option>
                <option value="DESIGN_3D_CONSULTATION">Parametric 3D House Design & Takeoff</option>
                <option value="SUPPLIER_PARTNERSHIP">Verified Supplier Onboarding</option>
                <option value="CONSTRUCTION_EXECUTION">Enterprise Construction Governance</option>
                <option value="GENERAL_ENQUIRY">General Platform Enquiry</option>
              </Select>
            </div>

            <div>
              <Label htmlFor="enq-plot">Plot Size / Site Scale</Label>
              <Input
                id="enq-plot"
                value={plotSizeSqft}
                onChange={(e) => setPlotSizeSqft(e.target.value)}
                placeholder="e.g. 3600 sq ft (45x80) or G+2"
              />
            </div>
            <div>
              <Label htmlFor="enq-budget">Estimated Budget Range</Label>
              <Input
                id="enq-budget"
                value={budgetRange}
                onChange={(e) => setBudgetRange(e.target.value)}
                placeholder="e.g. INR 1.2 Cr - 2.0 Cr"
              />
            </div>

            <div className="sm:col-span-2">
              <Label htmlFor="enq-window">Preferred Callback Window</Label>
              <Input
                id="enq-window"
                value={preferredContactWindow}
                onChange={(e) => setPreferredContactWindow(e.target.value)}
                placeholder="10:00 AM - 1:00 PM IST"
              />
            </div>

            <div className="sm:col-span-2">
              <Label htmlFor="enq-req" required>Detailed Requirements</Label>
              <textarea
                id="enq-req"
                rows={4}
                required
                minLength={10}
                value={requirementsText}
                onChange={(e) => setRequirementsText(e.target.value)}
                placeholder="Describe target delivery location in Hyderabad/India, required materials, BOQ milestones, or 3D design requirements..."
                className="w-full rounded-xl border border-[#CBD5E1] bg-white px-3 py-2 text-sm text-[#1E2433] focus:border-[#5D7CE6] focus:outline-none focus:ring-2 focus:ring-[#5D7CE6]/20"
              />
            </div>

            <div className="sm:col-span-2 flex justify-end">
              <Button type="submit" loading={submitting}>
                <Send className="h-4 w-4" />
                Submit Requirement & Enquiry
              </Button>
            </div>
          </form>
        </Card>
      </div>
    </section>
  );
}
