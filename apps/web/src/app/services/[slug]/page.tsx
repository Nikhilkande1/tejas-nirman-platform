"use client";

import React, { useState } from "react";
import Link from "next/link";
import { useParams } from "next/navigation";
import { useMutation, useQuery } from "@tanstack/react-query";
import {
  ArrowLeft,
  CheckCircle2,
  Compass,
  Layers,
  Send,
  ShieldCheck,
  Star,
  Wrench
} from "lucide-react";
import type { ServiceDetailView, ServiceEnquiryView } from "@tejas-nirman/contracts";
import { Alert, Badge, Button, Card, Input, Label, Select, Skeleton } from "@tejas-nirman/ui";
import { MarketplaceFooter, MarketplaceHeader } from "@/components/public/MarketplaceChrome";
import { SmartImage } from "@/components/ui/SmartImage";
import { ApiClientError, apiRequest } from "@/lib/api-client";
import { useAuth } from "@/lib/auth-provider";

export default function ServiceDetailPage() {
  const params = useParams<{ slug: string }>();
  const slug = String(params.slug ?? "");
  const { user } = useAuth();

  const detailQuery = useQuery({
    queryKey: ["services", "detail", slug],
    queryFn: async () => (await apiRequest<ServiceDetailView>(`/services/${slug}`)).data
  });

  const [fullName, setFullName] = useState(user?.fullName ?? "");
  const [email, setEmail] = useState(user?.email ?? "");
  const [phone, setPhone] = useState(user?.phone ?? "");
  const [cityName, setCityName] = useState("Hyderabad");
  const [enquiryKind, setEnquiryKind] = useState("QUOTATION_REQUEST");
  const [notes, setNotes] = useState("");
  const [eqMsg, setEqMsg] = useState<string | null>(null);
  const [eqErr, setEqErr] = useState<string | null>(null);

  const detail = detailQuery.data;

  const enquiryMutation = useMutation({
    mutationFn: async () =>
      (
        await apiRequest<ServiceEnquiryView>(`/services/${detail!.service.id}/enquiries`, {
          method: "POST",
          body: JSON.stringify({
            fullName: fullName || "Customer",
            email,
            phone,
            cityName,
            enquiryKind,
            notes
          })
        })
      ).data,
    onSuccess: (created) => {
      setEqErr(null);
      setEqMsg(`Submitted enquiry ${created.referenceCode} (status: ${created.status}). Verified suppliers respond with confirmed quotations.`);
      setNotes("");
    },
    onError: (e) => {
      setEqMsg(null);
      setEqErr(e instanceof ApiClientError ? e.message : "Unable to submit service enquiry.");
    }
  });

  return (
    <div className="min-h-screen bg-[#EEF2FA]/45 text-[#1E2433]">
      <MarketplaceHeader />

      <main className="mx-auto max-w-7xl px-4 sm:px-6 lg:px-8 py-10 space-y-10">
        <div className="flex flex-wrap items-center justify-between gap-2 text-xs">
          <Link
            href={detail ? `/services/category/${detail.category.slug}` : "/services"}
            className="inline-flex items-center gap-1.5 font-semibold text-[#5D7CE6] hover:underline"
          >
            <ArrowLeft className="h-3.5 w-3.5" /> Back to {detail?.category.name ?? "Services"}
          </Link>
          <Link href={`/customise-home?service=${slug}`} className="font-semibold text-[#4967D6] hover:underline">
            + Add to My Home Project
          </Link>
        </div>

        {detailQuery.isLoading ? (
          <Skeleton className="h-96 w-full" />
        ) : detailQuery.isError || !detail ? (
          <Alert tone="error">Service detail could not be loaded.</Alert>
        ) : (
          <>
            <div className="grid gap-8 lg:grid-cols-12">
              <div className="lg:col-span-7 space-y-4">
                <Card className="overflow-hidden tn-glass">
                  <SmartImage
                    src={detail.service.imageUrl}
                    alt={detail.service.name}
                    aspectClass="aspect-[16/10]"
                    priority
                    caption={`${detail.category.name} · ${detail.service.serviceTier}`}
                  />
                </Card>
                {detail.galleryImages.length > 1 && (
                  <div className="grid grid-cols-3 gap-3">
                    {detail.galleryImages.slice(0, 3).map((img, i) => (
                      <Card key={i} className="overflow-hidden">
                        <SmartImage src={img} alt={`${detail.service.name} view ${i + 1}`} aspectClass="aspect-[16/10]" />
                      </Card>
                    ))}
                  </div>
                )}

                <Card className="p-6 space-y-4 tn-glass">
                  <div className="flex flex-wrap items-center gap-2">
                    <Badge tone="sky">{detail.category.name}</Badge>
                    <Badge tone="lavender">{detail.service.serviceTier}</Badge>
                    {detail.service.sampleData && <Badge tone="peach">SAMPLE BENCHMARK</Badge>}
                  </div>
                  <h1 className="font-display text-3xl font-bold text-[#1E2433]">{detail.service.name}</h1>
                  <p className="text-sm text-[#334155] leading-relaxed">{detail.detailedDescription}</p>

                  <div className="grid gap-4 sm:grid-cols-2 pt-2">
                    <div className="rounded-xl bg-[#F5F8FF] border border-[#DCE6FF] p-4 space-y-1">
                      <div className="flex items-center gap-1.5 text-xs font-bold text-[#4967D6]">
                        <Compass className="h-4 w-4" /> Vastu Shastra Placement
                      </div>
                      <p className="text-xs text-[#334155]">{detail.service.vastuGuidance}</p>
                    </div>
                    <div className="rounded-xl bg-[#EDFDF3] border border-[#CBEFD8] p-4 space-y-1">
                      <div className="flex items-center gap-1.5 text-xs font-bold text-[#1D6B42]">
                        <Layers className="h-4 w-4" /> Vedic &amp; Archeological Factor
                      </div>
                      <p className="text-xs text-[#334155]">{detail.vedicArcheologyFactor}</p>
                    </div>
                  </div>

                  <div className="grid gap-3 sm:grid-cols-3 text-xs pt-2 border-t border-[#E3EAF8]">
                    <div>
                      <span className="text-[#636E85]">Estimated Installation Time</span>
                      <p className="font-semibold text-[#1E2433]">{detail.service.estimatedDurationLabel}</p>
                    </div>
                    <div>
                      <span className="text-[#636E85]">Warranty Coverage</span>
                      <p className="font-semibold text-[#1E2433]">{detail.warrantySummary}</p>
                    </div>
                    <div>
                      <span className="text-[#636E85]">Maintenance Care</span>
                      <p className="font-semibold text-[#1E2433]">{detail.maintenanceRequirements}</p>
                    </div>
                  </div>
                </Card>

                {/* Automatic BOM Templates */}
                <Card className="p-6 space-y-4 tn-glass">
                  <div className="flex items-center justify-between gap-2">
                    <div className="flex items-center gap-2">
                      <Wrench className="h-5 w-5 text-[#5D7CE6]" />
                      <h2 className="font-display text-lg font-bold text-[#1E2433]">
                        Bill of Materials &amp; BOQ Formula Mapping
                      </h2>
                    </div>
                    <Badge tone="sky">{detail.bomTemplates.length} BOM Components</Badge>
                  </div>

                  {detail.bomTemplates.length === 0 ? (
                    <p className="text-xs text-[#636E85]">
                      This turnkey service uses dimensional specifications configured per project in Customise Your Home &amp; BOQ Calculator.
                    </p>
                  ) : (
                    <div className="overflow-x-auto">
                      <table className="w-full text-left text-xs">
                        <thead>
                          <tr className="border-b border-[#E3EAF8] text-[#636E85]">
                            <th className="py-2 pr-3">Code</th>
                            <th className="py-2 pr-3">Material / Scope</th>
                            <th className="py-2 pr-3">Formula</th>
                            <th className="py-2 pr-3">Qty / Unit</th>
                            <th className="py-2 pr-3">Wastage</th>
                            <th className="py-2">Sample Rate (INR)</th>
                          </tr>
                        </thead>
                        <tbody className="divide-y divide-[#EEF2FA]">
                          {detail.bomTemplates.map((b) => (
                            <tr key={b.id}>
                              <td className="py-2 pr-3 font-mono text-[#5D7CE6]">{b.itemCode}</td>
                              <td className="py-2 pr-3 font-medium text-[#1E2433]">{b.materialName}</td>
                              <td className="py-2 pr-3 text-[#636E85]">{b.formulaExpression}</td>
                              <td className="py-2 pr-3">{b.defaultQtyPerUnit} {b.unitCode}</td>
                              <td className="py-2 pr-3">{b.defaultWastagePercent}%</td>
                              <td className="py-2 font-semibold">INR {b.defaultMaterialRateInr.toLocaleString()}</td>
                            </tr>
                          ))}
                        </tbody>
                      </table>
                    </div>
                  )}
                </Card>

                {/* Verified / Sample Supplier Comparison */}
                <Card className="p-6 space-y-4 tn-glass">
                  <div className="flex items-center justify-between gap-2">
                    <div className="flex items-center gap-2">
                      <ShieldCheck className="h-5 w-5 text-[#1D6B42]" />
                      <h2 className="font-display text-lg font-bold text-[#1E2433]">
                        Supplier &amp; Manufacturer Landed Price Comparison
                      </h2>
                    </div>
                  </div>
                  {detail.supplierOffers.length === 0 ? (
                    <p className="text-xs text-[#636E85]">
                      No standing catalogue offers listed yet for Hyderabad. Submit a quotation request on the right to invite approved network specialists.
                    </p>
                  ) : (
                    <div className="space-y-3">
                      {detail.supplierOffers.map((off) => (
                        <div key={off.id} className="rounded-xl border border-[#E3EAF8] bg-white/80 p-4 flex flex-wrap items-center justify-between gap-3">
                          <div className="space-y-1">
                            <div className="flex flex-wrap items-center gap-2">
                              <strong className="text-sm text-[#1E2433]">{off.supplierDisplayName}</strong>
                              {off.verified && <Badge tone="sage">Verified</Badge>}
                              {off.sampleData && <Badge tone="peach">Sample Price</Badge>}
                            </div>
                            <p className="text-xs text-[#636E85]">
                              Brand: {off.brandName} · Mfr: {off.manufacturerName} · City: {off.serviceCity} · Lead Time: {off.leadTimeDays} days · Warranty: {off.warrantyYears} yr
                            </p>
                            <p className="text-[11px] text-[#636E85]">
                              Product: INR {off.unitPriceInr.toLocaleString()} + Install: INR {off.installationChargeInr.toLocaleString()} + Delivery: INR {off.deliveryChargeInr.toLocaleString()} + {off.gstRate}% GST
                            </p>
                          </div>
                          <div className="text-right">
                            <span className="text-[11px] text-[#636E85]">Est. Landed Cost</span>
                            <p className="font-display text-lg font-bold text-[#1E2433]">
                              INR {off.estimatedLandedCostInr.toLocaleString()}
                            </p>
                          </div>
                        </div>
                      ))}
                    </div>
                  )}
                </Card>

                {/* Approved Reviews */}
                <Card className="p-6 space-y-3 tn-glass">
                  <div className="flex items-center gap-2">
                    <Star className="h-5 w-5 text-[#F59E0B]" />
                    <h2 className="font-display text-lg font-bold text-[#1E2433]">Moderated Customer Reviews</h2>
                  </div>
                  {detail.reviews.length === 0 ? (
                    <p className="text-xs text-[#636E85]">No admin-approved customer reviews published yet for this service.</p>
                  ) : (
                    detail.reviews.map((rev) => (
                      <div key={rev.id} className="rounded-xl bg-white/80 p-3 text-xs space-y-1">
                        <div className="flex items-center justify-between">
                          <strong>{rev.reviewerName}</strong>
                          <Badge tone="sage">{rev.rating} / 5</Badge>
                        </div>
                        <p className="text-[#334155]">{rev.comment}</p>
                      </div>
                    ))
                  )}
                </Card>
              </div>

              {/* Sticky Right Action & Quote Form */}
              <div className="lg:col-span-5 space-y-4">
                <Card tone="sky" className="p-6 space-y-4 sticky top-24">
                  <div className="space-y-1">
                    <Badge tone="lavender">Direct Service Quotation Desk</Badge>
                    <h2 className="font-display text-xl font-bold text-[#1E2433]">Request Quote / Site Visit</h2>
                    {detail.service.priceVisible && detail.service.indicativePriceMinInr != null && (
                      <p className="text-sm font-bold text-[#4967D6]">
                        Indicative Range: INR {detail.service.indicativePriceMinInr.toLocaleString()} –{" "}
                        {(detail.service.indicativePriceMaxInr ?? detail.service.indicativePriceMinInr).toLocaleString()}{" "}
                        <span className="text-xs font-normal text-[#636E85]">{detail.service.priceUnitLabel}</span>
                      </p>
                    )}
                    <p className="text-[11px] text-[#636E85]">
                      Note: An enquiry request is not a confirmed booking until accepted by an approved supplier with a formal quotation.
                    </p>
                  </div>

                  {eqMsg && <Alert tone="success">{eqMsg}</Alert>}
                  {eqErr && <Alert tone="error">{eqErr}</Alert>}

                  <div className="grid gap-3">
                    <div>
                      <Label htmlFor="sq-name" required>Full Name</Label>
                      <Input id="sq-name" value={fullName} onChange={(e) => setFullName(e.target.value)} placeholder="Homeowner / Project Manager" />
                    </div>
                    <div className="grid grid-cols-2 gap-3">
                      <div>
                        <Label htmlFor="sq-email" required>Email</Label>
                        <Input id="sq-email" type="email" value={email} onChange={(e) => setEmail(e.target.value)} placeholder="name@email.com" />
                      </div>
                      <div>
                        <Label htmlFor="sq-phone" required>Mobile (10 digits)</Label>
                        <Input id="sq-phone" value={phone} onChange={(e) => setPhone(e.target.value)} placeholder="9849012345" />
                      </div>
                    </div>
                    <div className="grid grid-cols-2 gap-3">
                      <div>
                        <Label htmlFor="sq-city" required>City</Label>
                        <Input id="sq-city" value={cityName} onChange={(e) => setCityName(e.target.value)} />
                      </div>
                      <div>
                        <Label htmlFor="sq-kind" required>Request Type</Label>
                        <Select id="sq-kind" value={enquiryKind} onChange={(e) => setEnquiryKind(e.target.value)}>
                          <option value="QUOTATION_REQUEST">Request Quotation</option>
                          <option value="SITE_VISIT">Request Site Visit</option>
                          <option value="CONSULTATION">Schedule Consultation</option>
                        </Select>
                      </div>
                    </div>
                    <div>
                      <Label htmlFor="sq-notes">Dimensions, Brand &amp; Vastu Preferences</Label>
                      <textarea
                        id="sq-notes"
                        rows={3}
                        className="w-full rounded-xl border border-slate-200 bg-white/90 px-3.5 py-2 text-xs text-[#1E2433]"
                        placeholder="e.g. Plot facing East, swimming pool 8m x 4m in North-East garden..."
                        value={notes}
                        onChange={(e) => setNotes(e.target.value)}
                      />
                    </div>
                    <Button
                      loading={enquiryMutation.isPending}
                      disabled={!email.trim() || !/^[6-9][0-9]{9}$/.test(phone.trim())}
                      onClick={() => enquiryMutation.mutate()}
                    >
                      <Send className="h-4 w-4" />
                      Submit Service Enquiry
                    </Button>
                    <Link href={`/customise-home?service=${detail.service.slug}`} className="w-full">
                      <Button variant="outline" className="w-full">
                        <CheckCircle2 className="h-4 w-4" />
                        Add to Home Project &amp; BOQ
                      </Button>
                    </Link>
                  </div>
                </Card>
              </div>
            </div>
          </>
        )}
      </main>

      <MarketplaceFooter />
    </div>
  );
}
