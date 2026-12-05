"use client";

import React, { useState } from "react";
import Link from "next/link";
import { useParams } from "next/navigation";
import { useMutation, useQuery } from "@tanstack/react-query";
import {
  ArrowLeft,
  Bath,
  BedDouble,
  Building2,
  Compass,
  Landmark,
  MapPin,
  Maximize2,
  Send
} from "lucide-react";
import type { PropertyView } from "@tejas-nirman/contracts";
import { Alert, Badge, Button, Card, Input, Label } from "@tejas-nirman/ui";
import { MarketplaceFooter, MarketplaceHeader } from "@/components/public/MarketplaceChrome";
import { SmartImage } from "@/components/ui/SmartImage";
import { ApiClientError, apiRequest } from "@/lib/api-client";

function formatPropPrice(prop: PropertyView): string {
  if (prop.listingMode === "RENT" && prop.monthlyRentInr) {
    return `₹${prop.monthlyRentInr.toLocaleString("en-IN")} / mo`;
  }
  if (prop.priceInr >= 10000000) {
    return `₹${(prop.priceInr / 10000000).toFixed(2)} Cr`;
  }
  return `₹${(prop.priceInr / 100000).toFixed(1)} Lakhs`;
}

export default function PropertyDetailPage() {
  const params = useParams<{ slug: string }>();
  const slug = params?.slug ?? "";

  const [fullName, setFullName] = useState("");
  const [email, setEmail] = useState("");
  const [phone, setPhone] = useState("");
  const [visitDate, setVisitDate] = useState("");
  const [message, setMessage] = useState("");
  const [okMsg, setOkMsg] = useState<string | null>(null);
  const [errMsg, setErrMsg] = useState<string | null>(null);

  const propQuery = useQuery({
    queryKey: ["marketplace", "property", slug],
    enabled: Boolean(slug),
    queryFn: async () => (await apiRequest<PropertyView>(`/marketplace/properties/${slug}`)).data
  });

  const prop = propQuery.data;

  const enquiryMutation = useMutation({
    mutationFn: async () => {
      if (!prop) return;
      return (
        await apiRequest(`/marketplace/properties/${prop.id}/enquiries`, {
          method: "POST",
          body: JSON.stringify({
            fullName,
            email,
            phone,
            preferredVisitDate: visitDate || null,
            message
          })
        })
      ).data;
    },
    onSuccess: () => {
      setErrMsg(null);
      setOkMsg("Property visit enquiry recorded cleanly.");
      setFullName("");
      setEmail("");
      setPhone("");
      setVisitDate("");
      setMessage("");
    },
    onError: (e) => {
      setErrMsg(e instanceof ApiClientError ? e.message : "Failed to submit enquiry.");
    }
  });

  return (
    <div className="min-h-screen bg-[#EEF2FA]/40 text-[#1E2433]">
      <MarketplaceHeader />

      <main className="mx-auto max-w-7xl px-4 sm:px-6 lg:px-8 py-10 space-y-8">
        <Link
          href="/properties"
          className="inline-flex items-center gap-1.5 text-xs font-semibold text-[#5D7CE6] hover:underline"
        >
          <ArrowLeft className="h-4 w-4" /> Back to Properties Marketplace
        </Link>

        {propQuery.isLoading ? (
          <div className="h-96 rounded-3xl bg-[#E3EAF8]/60 animate-pulse" />
        ) : propQuery.isError || !prop ? (
          <Alert tone="error">Property listing could not be found.</Alert>
        ) : (
          <div className="grid lg:grid-cols-12 gap-8 items-start">
            <div className="lg:col-span-7 space-y-5">
              <div className="rounded-3xl overflow-hidden tn-glass p-2">
                <SmartImage
                  src={prop.primaryImageUrl}
                  alt={prop.title}
                  aspectClass="aspect-[16/10]"
                  className="rounded-2xl"
                  priority
                  caption={`${prop.listingMode} · ${prop.propertyType.replace("_", " ")} (${prop.verificationStatus})`}
                />
              </div>
              {prop.galleryImages.length > 0 && (
                <div className="grid grid-cols-2 gap-4">
                  {prop.galleryImages.map((img, i) => (
                    <div key={`${img}-${i}`} className="rounded-2xl overflow-hidden tn-glass p-1.5">
                      <SmartImage src={img} alt={`${prop.title} view ${i + 1}`} aspectClass="aspect-[16/10]" className="rounded-xl" />
                    </div>
                  ))}
                </div>
              )}

              <Card className="p-6 tn-glass space-y-4">
                <div className="flex flex-wrap items-center justify-between gap-2">
                  <Badge className="bg-[#E3EAF8] text-[#1E2433]">{prop.verificationStatus}</Badge>
                  <span className="text-xs text-[#636E85] inline-flex items-center gap-1">
                    <MapPin className="h-3.5 w-3.5 text-[#7896F6]" />
                    {prop.locality}, {prop.cityName}
                  </span>
                </div>
                <h1 className="font-display text-2xl sm:text-3xl font-bold text-[#1E2433]">
                  {prop.title}
                </h1>
                <div className="font-display text-2xl font-bold text-[#5D7CE6]">
                  {formatPropPrice(prop)}
                </div>
                <p className="text-sm text-[#636E85]">{prop.highlights}</p>
                <div className="grid grid-cols-2 sm:grid-cols-4 gap-3 rounded-2xl tn-glass-soft p-4 text-xs">
                  <div className="flex items-center gap-1.5">
                    <Maximize2 className="h-4 w-4 text-[#5D7CE6]" />
                    <span>{prop.areaSqft.toLocaleString("en-IN")} sq ft</span>
                  </div>
                  {prop.bedrooms > 0 && (
                    <div className="flex items-center gap-1.5">
                      <BedDouble className="h-4 w-4 text-[#5D7CE6]" />
                      <span>{prop.bedrooms} Bed</span>
                    </div>
                  )}
                  {prop.bathrooms > 0 && (
                    <div className="flex items-center gap-1.5">
                      <Bath className="h-4 w-4 text-[#5D7CE6]" />
                      <span>{prop.bathrooms} Bath</span>
                    </div>
                  )}
                  {prop.facing && (
                    <div className="flex items-center gap-1.5">
                      <Compass className="h-4 w-4 text-[#7896F6]" />
                      <span>{prop.facing}</span>
                    </div>
                  )}
                  <div className="col-span-2 flex items-center gap-1.5 text-[#636E85]">
                    <Building2 className="h-4 w-4 text-[#5D7CE6]" />
                    <span>{prop.addressSummary}</span>
                  </div>
                </div>
                <div className="pt-2">
                  <Link
                    href="/home-loans"
                    className="inline-flex items-center gap-2 text-xs font-semibold text-[#5D7CE6] hover:underline"
                  >
                    <Landmark className="h-4 w-4 text-[#7896F6]" />
                    Calculate Home Purchase / Plot Loan EMI →
                  </Link>
                </div>
              </Card>
            </div>

            <Card className="lg:col-span-5 p-6 tn-glass space-y-4">
              <h2 className="font-display text-xl font-bold text-[#1E2433]">
                Request Property Details / Site Visit
              </h2>
              {errMsg && <Alert tone="error">{errMsg}</Alert>}
              {okMsg && <Alert tone="success">{okMsg}</Alert>}
              <form
                onSubmit={(e) => {
                  e.preventDefault();
                  enquiryMutation.mutate();
                }}
                className="space-y-3"
              >
                <div>
                  <Label htmlFor="pd-name">Full Name</Label>
                  <Input id="pd-name" required value={fullName} onChange={(e) => setFullName(e.target.value)} />
                </div>
                <div>
                  <Label htmlFor="pd-email">Email</Label>
                  <Input id="pd-email" type="email" required value={email} onChange={(e) => setEmail(e.target.value)} />
                </div>
                <div>
                  <Label htmlFor="pd-phone">Mobile Number</Label>
                  <Input id="pd-phone" required value={phone} onChange={(e) => setPhone(e.target.value)} />
                </div>
                <div>
                  <Label htmlFor="pd-date">Preferred Visit Date</Label>
                  <Input id="pd-date" type="date" value={visitDate} onChange={(e) => setVisitDate(e.target.value)} />
                </div>
                <div>
                  <Label htmlFor="pd-msg">Message</Label>
                  <textarea
                    id="pd-msg"
                    required
                    minLength={5}
                    rows={3}
                    value={message}
                    onChange={(e) => setMessage(e.target.value)}
                    className="w-full rounded-xl border border-white/85 bg-white/70 px-3 py-2 text-sm backdrop-blur-md focus:border-[#5D7CE6] focus:outline-none"
                  />
                </div>
                <Button
                  type="submit"
                  disabled={enquiryMutation.isPending}
                  className="w-full"
                >
                  <Send className="h-4 w-4 mr-1.5" />
                  Submit Property Enquiry
                </Button>
              </form>
            </Card>
          </div>
        )}
      </main>

      <MarketplaceFooter />
    </div>
  );
}
