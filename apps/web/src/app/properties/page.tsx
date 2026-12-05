"use client";

import React, { Suspense, useMemo, useState } from "react";
import Link from "next/link";
import { useSearchParams } from "next/navigation";
import { useMutation, useQuery } from "@tanstack/react-query";
import {
  Bath,
  BedDouble,
  Building2,
  Compass,
  MapPin,
  Maximize2,
  Search,
  Send,
  X
} from "lucide-react";
import type { PropertyView } from "@tejas-nirman/contracts";
import { Alert, Badge, Button, Card, Input, Label, Select } from "@tejas-nirman/ui";
import { MarketplaceFooter, MarketplaceHeader } from "@/components/public/MarketplaceChrome";
import { SmartImage } from "@/components/ui/SmartImage";
import { ApiClientError, apiRequest } from "@/lib/api-client";

function formatPrice(prop: PropertyView): string {
  if (prop.listingMode === "RENT" && prop.monthlyRentInr) {
    return `₹${prop.monthlyRentInr.toLocaleString("en-IN")} / mo`;
  }
  if (prop.priceInr >= 10000000) {
    return `₹${(prop.priceInr / 10000000).toFixed(2)} Cr`;
  }
  return `₹${(prop.priceInr / 100000).toFixed(1)} Lakhs`;
}

function PropertiesContent() {
  const searchParams = useSearchParams();
  const [listingMode, setListingMode] = useState("");
  const [propertyType, setPropertyType] = useState("");
  const [locality, setLocality] = useState(
    searchParams.get("location") && searchParams.get("location") !== "Hyderabad"
      ? searchParams.get("location") ?? ""
      : ""
  );
  const [minBedrooms, setMinBedrooms] = useState("");
  const [search, setSearch] = useState("");

  // Modal/drawer enquiry state
  const [activeProperty, setActiveProperty] = useState<PropertyView | null>(null);
  const [fullName, setFullName] = useState("");
  const [email, setEmail] = useState("");
  const [phone, setPhone] = useState("");
  const [visitDate, setVisitDate] = useState("");
  const [message, setMessage] = useState("");
  const [enquirySuccess, setEnquirySuccess] = useState<string | null>(null);
  const [enquiryError, setEnquiryError] = useState<string | null>(null);

  const propsQuery = useQuery({
    queryKey: ["marketplace", "properties", listingMode, propertyType, locality, minBedrooms, search],
    queryFn: async () => {
      const qs = new URLSearchParams();
      if (listingMode) qs.set("listingMode", listingMode);
      if (propertyType) qs.set("propertyType", propertyType);
      if (locality) qs.set("locality", locality);
      if (minBedrooms) qs.set("minBedrooms", minBedrooms);
      if (search.trim()) qs.set("search", search.trim());
      return (await apiRequest<PropertyView[]>(`/marketplace/properties?${qs.toString()}`)).data;
    }
  });

  const enquiryMutation = useMutation({
    mutationFn: async () => {
      if (!activeProperty) return;
      return (
        await apiRequest(`/marketplace/properties/${activeProperty.id}/enquiries`, {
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
      setEnquiryError(null);
      setEnquirySuccess(`Enquiry submitted for ${activeProperty?.title}.`);
      setFullName("");
      setEmail("");
      setPhone("");
      setVisitDate("");
      setMessage("");
    },
    onError: (e) => {
      setEnquiryError(e instanceof ApiClientError ? e.message : "Unable to submit property enquiry.");
    }
  });

  const properties = useMemo(() => propsQuery.data ?? [], [propsQuery.data]);

  return (
    <div className="min-h-screen bg-[#F8F7F2] text-[#242B29]">
      <MarketplaceHeader />

      <main className="mx-auto max-w-7xl px-4 sm:px-6 lg:px-8 py-12 space-y-8">
        <div className="space-y-2 max-w-3xl">
          <span className="text-xs font-semibold uppercase tracking-widest text-[#C49A50]">
            Hyderabad Properties Marketplace · Buy · Rent · Plots
          </span>
          <h1 className="font-display text-3xl sm:text-4xl font-bold text-[#10372D]">
            Properties Across Greater Hyderabad
          </h1>
          <p className="text-sm text-[#5C6662]">
            Compare residential villas, apartments, HMDA-style demonstration plots, independent houses,
            and commercial bays. All seeded marketplace properties carry an explicit DEMO verification badge.
          </p>
        </div>

        {/* Mode Quick Tabs */}
        <div className="flex flex-wrap gap-2">
          {[
            { id: "", label: "All Listings" },
            { id: "BUY", label: "Buy Property" },
            { id: "RENT", label: "Rent Property" }
          ].map((m) => (
            <button
              key={m.id}
              type="button"
              onClick={() => setListingMode(m.id)}
              className={`rounded-xl px-4 py-2 text-xs font-semibold border transition ${
                listingMode === m.id
                  ? "bg-[#174C3C] text-white border-[#174C3C]"
                  : "bg-white text-[#242B29] border-[#EDE7DA] hover:border-[#C49A50]"
              }`}
            >
              {m.label}
            </button>
          ))}
        </div>

        {/* Filters */}
        <Card className="p-5 border-[#EDE7DA] bg-white">
          <div className="grid gap-3 sm:grid-cols-2 lg:grid-cols-5">
            <div className="lg:col-span-2">
              <Label htmlFor="prop-search" className="text-xs text-[#5C6662]">Search Title or Features</Label>
              <div className="relative mt-1">
                <Search className="h-4 w-4 text-slate-400 absolute left-3 top-2.5" />
                <Input
                  id="prop-search"
                  placeholder="e.g. Kokapet Villa, Metro, Solar..."
                  value={search}
                  onChange={(e) => setSearch(e.target.value)}
                  className="pl-9"
                />
              </div>
            </div>
            <div>
              <Label htmlFor="prop-type" className="text-xs text-[#5C6662]">Property Type</Label>
              <Select id="prop-type" value={propertyType} onChange={(e) => setPropertyType(e.target.value)} className="mt-1">
                <option value="">All Types</option>
                <option value="VILLA">Villas</option>
                <option value="APARTMENT">Apartments</option>
                <option value="PLOT">Residential Plots</option>
                <option value="INDEPENDENT_HOUSE">Independent Houses</option>
                <option value="COMMERCIAL">Commercial Properties</option>
              </Select>
            </div>
            <div>
              <Label htmlFor="prop-locality" className="text-xs text-[#5C6662]">Hyderabad Corridor</Label>
              <Select id="prop-locality" value={locality} onChange={(e) => setLocality(e.target.value)} className="mt-1">
                <option value="">All Localities</option>
                <option value="Gachibowli">Gachibowli</option>
                <option value="Kokapet">Kokapet</option>
                <option value="Miyapur">Miyapur</option>
                <option value="Kompally">Kompally</option>
                <option value="LB Nagar">LB Nagar</option>
                <option value="Uppal">Uppal</option>
                <option value="Narsingi">Narsingi</option>
                <option value="Tellapur">Tellapur</option>
                <option value="Banjara Hills">Banjara Hills</option>
              </Select>
            </div>
            <div>
              <Label htmlFor="prop-beds" className="text-xs text-[#5C6662]">Bedrooms</Label>
              <Select id="prop-beds" value={minBedrooms} onChange={(e) => setMinBedrooms(e.target.value)} className="mt-1">
                <option value="">Any BHK / Plot</option>
                <option value="2">2+ BHK</option>
                <option value="3">3+ BHK</option>
                <option value="4">4+ BHK</option>
              </Select>
            </div>
          </div>
        </Card>

        {propsQuery.isError && <Alert tone="error">Unable to load properties.</Alert>}

        {propsQuery.isLoading ? (
          <div className="grid gap-6 md:grid-cols-2 lg:grid-cols-3">
            {[1, 2, 3].map((n) => (
              <div key={n} className="h-96 rounded-2xl bg-[#EDE7DA]/60 animate-pulse" />
            ))}
          </div>
        ) : properties.length === 0 ? (
          <Card className="p-10 text-center border-[#EDE7DA]">
            <p className="font-display font-semibold text-[#10372D]">
              No matching properties found for these filters.
            </p>
          </Card>
        ) : (
          <div className="grid gap-6 md:grid-cols-2 lg:grid-cols-3">
            {properties.map((prop) => (
              <div
                key={prop.id}
                className="rounded-2xl overflow-hidden border border-[#EDE7DA] bg-white shadow-xs flex flex-col justify-between hover:shadow-md transition"
              >
                <div>
                  <SmartImage
                    src={prop.primaryImageUrl}
                    alt={`${prop.title} in ${prop.locality}`}
                    aspectClass="aspect-[16/10]"
                    caption={`${prop.listingMode} · ${prop.propertyType.replace("_", " ")}`}
                  />
                  <div className="p-5 space-y-3">
                    <div className="flex items-center justify-between gap-2">
                      <span className="inline-flex items-center gap-1 text-xs font-medium text-[#5C6662]">
                        <MapPin className="h-3.5 w-3.5 text-[#C49A50]" />
                        {prop.locality}, {prop.cityName}
                      </span>
                      <Badge className="bg-[#EDE7DA] text-[#242B29]">
                        {prop.verificationStatus}
                      </Badge>
                    </div>

                    <h2 className="font-display text-lg font-bold text-[#10372D]">
                      {prop.title}
                    </h2>
                    <p className="text-xs text-[#5C6662]">{prop.highlights}</p>

                    <div className="grid grid-cols-2 gap-2 rounded-xl bg-[#F8F7F2] p-3 text-xs">
                      <div className="flex items-center gap-1.5">
                        <Maximize2 className="h-3.5 w-3.5 text-[#174C3C]" />
                        {prop.areaSqft.toLocaleString("en-IN")} sq ft
                      </div>
                      {prop.bedrooms > 0 ? (
                        <div className="flex items-center gap-1.5">
                          <BedDouble className="h-3.5 w-3.5 text-[#174C3C]" />
                          {prop.bedrooms} Bed · <Bath className="h-3.5 w-3.5" /> {prop.bathrooms}
                        </div>
                      ) : (
                        <div className="flex items-center gap-1.5">
                          <Building2 className="h-3.5 w-3.5 text-[#174C3C]" />
                          {prop.plotAreaSqYds ? `${prop.plotAreaSqYds} sq yds` : prop.propertyType}
                        </div>
                      )}
                      {prop.facing && (
                        <div className="col-span-2 flex items-center gap-1.5 text-[#5C6662]">
                          <Compass className="h-3.5 w-3.5 text-[#C49A50]" />
                          {prop.facing} Facing · {prop.addressSummary}
                        </div>
                      )}
                    </div>
                  </div>
                </div>

                <div className="px-5 pb-5 pt-3 border-t border-[#EDE7DA] flex items-center justify-between gap-3">
                  <div>
                    <div className="text-[10px] uppercase tracking-wider text-[#5C6662]">
                      Indicative {prop.listingMode === "RENT" ? "Rent" : "Price"}
                    </div>
                    <div className="font-display text-xl font-bold text-[#10372D]">
                      {formatPrice(prop)}
                    </div>
                  </div>
                  <div className="flex items-center gap-2">
                    <Link
                      href={`/properties/${prop.slug}`}
                      className="rounded-xl border border-[#174C3C] px-3 py-2 text-xs font-semibold text-[#174C3C] hover:bg-[#F8F7F2]"
                    >
                      Details
                    </Link>
                    <Button
                      size="sm"
                      onClick={() => {
                        setActiveProperty(prop);
                        setEnquirySuccess(null);
                        setEnquiryError(null);
                      }}
                      className="bg-[#174C3C] hover:bg-[#10372D] text-white"
                    >
                      Enquire Now
                    </Button>
                  </div>
                </div>
              </div>
            ))}
          </div>
        )}
      </main>

      {/* Enquiry Modal */}
      {activeProperty && (
        <div
          role="dialog"
          aria-modal="true"
          aria-label={`Enquire about ${activeProperty.title}`}
          className="fixed inset-0 z-50 bg-black/45 flex items-center justify-center p-4"
        >
          <Card className="w-full max-w-lg bg-white border-[#EDE7DA] p-6 space-y-4">
            <div className="flex items-start justify-between gap-3">
              <div>
                <Badge className="bg-[#EDE7DA] text-[#242B29]">
                  {activeProperty.verificationStatus} LISTING
                </Badge>
                <h3 className="font-display text-xl font-bold text-[#10372D] mt-1">
                  {activeProperty.title}
                </h3>
                <p className="text-xs text-[#5C6662]">
                  {activeProperty.locality}, {activeProperty.cityName} · {formatPrice(activeProperty)}
                </p>
              </div>
              <button
                type="button"
                aria-label="Close property enquiry modal"
                onClick={() => setActiveProperty(null)}
                className="rounded-lg p-1.5 text-slate-500 hover:bg-slate-100"
              >
                <X className="h-5 w-5" />
              </button>
            </div>

            {enquiryError && <Alert tone="error">{enquiryError}</Alert>}
            {enquirySuccess && <Alert tone="success">{enquirySuccess}</Alert>}

            <form
              onSubmit={(e) => {
                e.preventDefault();
                enquiryMutation.mutate();
              }}
              className="space-y-3"
            >
              <div>
                <Label htmlFor="pe-name">Your Full Name</Label>
                <Input
                  id="pe-name"
                  required
                  value={fullName}
                  onChange={(e) => setFullName(e.target.value)}
                />
              </div>
              <div className="grid grid-cols-2 gap-3">
                <div>
                  <Label htmlFor="pe-email">Email Address</Label>
                  <Input
                    id="pe-email"
                    type="email"
                    required
                    value={email}
                    onChange={(e) => setEmail(e.target.value)}
                  />
                </div>
                <div>
                  <Label htmlFor="pe-phone">Phone Number</Label>
                  <Input
                    id="pe-phone"
                    required
                    value={phone}
                    onChange={(e) => setPhone(e.target.value)}
                  />
                </div>
              </div>
              <div>
                <Label htmlFor="pe-date">Preferred Site Visit Date (Optional)</Label>
                <Input
                  id="pe-date"
                  type="date"
                  value={visitDate}
                  onChange={(e) => setVisitDate(e.target.value)}
                />
              </div>
              <div>
                <Label htmlFor="pe-msg">Message / Questions</Label>
                <textarea
                  id="pe-msg"
                  required
                  minLength={5}
                  rows={3}
                  value={message}
                  onChange={(e) => setMessage(e.target.value)}
                  placeholder="Share financing needs, preferred move-in window, or floor-plan questions..."
                  className="w-full rounded-xl border border-slate-200 px-3 py-2 text-sm"
                />
              </div>
              <div className="flex justify-end gap-2 pt-2">
                <Button type="button" variant="secondary" onClick={() => setActiveProperty(null)}>
                  Close
                </Button>
                <Button
                  type="submit"
                  disabled={enquiryMutation.isPending}
                  className="bg-[#174C3C] hover:bg-[#10372D] text-white"
                >
                  <Send className="h-3.5 w-3.5 mr-1.5" />
                  Submit Enquiry
                </Button>
              </div>
            </form>
          </Card>
        </div>
      )}

      <MarketplaceFooter />
    </div>
  );
}

export default function PropertiesPage() {
  return (
    <Suspense fallback={<div className="min-h-screen bg-[#F8F7F2]" />}>
      <PropertiesContent />
    </Suspense>
  );
}
