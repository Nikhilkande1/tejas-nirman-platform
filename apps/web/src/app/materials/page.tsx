"use client";

import React, { useMemo, useState } from "react";
import Link from "next/link";
import { useQuery } from "@tanstack/react-query";
import { Building2, Package, Search, ShieldCheck, Truck } from "lucide-react";
import type { CategoryView, MarketplaceMaterialView } from "@tejas-nirman/contracts";
import { Alert, Badge, Card, Input, Label, Select } from "@tejas-nirman/ui";
import { MarketplaceFooter, MarketplaceHeader } from "@/components/public/MarketplaceChrome";
import { SmartImage } from "@/components/ui/SmartImage";
import { apiRequest } from "@/lib/api-client";

export default function MaterialsMarketplacePage() {
  const [categorySlug, setCategorySlug] = useState("");
  const [search, setSearch] = useState("");

  const categoriesQuery = useQuery({
    queryKey: ["catalog", "categories"],
    queryFn: async () => (await apiRequest<CategoryView[]>("/catalog/categories")).data
  });

  const materialsQuery = useQuery({
    queryKey: ["marketplace", "materials", categorySlug, search],
    queryFn: async () => {
      const qs = new URLSearchParams();
      if (categorySlug) qs.set("categorySlug", categorySlug);
      if (search.trim()) qs.set("search", search.trim());
      return (
        await apiRequest<MarketplaceMaterialView[]>(`/marketplace/materials?${qs.toString()}`)
      ).data;
    }
  });

  const categories = useMemo(() => categoriesQuery.data ?? [], [categoriesQuery.data]);
  const materials = useMemo(() => materialsQuery.data ?? [], [materialsQuery.data]);

  return (
    <div className="min-h-screen bg-[#EEF2FA]/40 text-[#1E2433]">
      <MarketplaceHeader />

      <main className="mx-auto max-w-7xl px-4 sm:px-6 lg:px-8 py-12 space-y-8">
        <div className="flex flex-wrap items-end justify-between gap-4">
          <div className="space-y-2 max-w-2xl">
            <span className="text-xs font-semibold uppercase tracking-widest text-[#7896F6]">
              12 Material Categories · Approved Suppliers Only
            </span>
            <h1 className="font-display text-3xl sm:text-4xl font-bold text-[#1E2433]">
              Construction Materials Marketplace
            </h1>
            <p className="text-sm text-[#636E85]">
              Discover cement, steel, AAC blocks, sand &amp; aggregates, tiles, wood flooring, paints,
              electricals, plumbing, doors, roofing, and modular kitchen products published solely by manually approved suppliers.
            </p>
          </div>
          <Link
            href="/contact"
            className="inline-flex items-center gap-2 rounded-xl bg-[#5D7CE6] px-4 py-2.5 text-xs font-semibold text-white hover:bg-[#1E2433]"
          >
            <Package className="h-4 w-4 text-[#7896F6]" />
            Submit Bulk Material Enquiry
          </Link>
        </div>

        {/* Category Filter Chips */}
        <div className="flex flex-wrap gap-2">
          <button
            type="button"
            onClick={() => setCategorySlug("")}
            className={`rounded-full px-3.5 py-1.5 text-xs font-semibold border transition ${
              categorySlug === ""
                ? "bg-[#5D7CE6] text-white border-[#5D7CE6]"
                : "bg-white text-[#1E2433] border-[#E3EAF8] hover:border-[#7896F6]"
            }`}
          >
            All Categories
          </button>
          {categories.map((cat) => (
            <button
              key={cat.id}
              type="button"
              onClick={() => setCategorySlug(categorySlug === cat.slug ? "" : cat.slug)}
              className={`rounded-full px-3.5 py-1.5 text-xs font-semibold border transition ${
                categorySlug === cat.slug
                  ? "bg-[#5D7CE6] text-white border-[#5D7CE6]"
                  : "bg-white text-[#1E2433] border-[#E3EAF8] hover:border-[#7896F6]"
              }`}
            >
              {cat.name}
            </button>
          ))}
        </div>

        {/* Search & Select Bar */}
        <Card className="p-4 tn-glass grid gap-3 sm:grid-cols-3">
          <div className="sm:col-span-2">
            <Label htmlFor="mat-search" className="text-xs text-[#636E85]">Search Product, SKU or Specification</Label>
            <div className="relative mt-1">
              <Search className="h-4 w-4 text-slate-400 absolute left-3 top-2.5" />
              <Input
                id="mat-search"
                placeholder="e.g. OPC 53, Fe 550D, AAC Block, Solar..."
                value={search}
                onChange={(e) => setSearch(e.target.value)}
                className="pl-9"
              />
            </div>
          </div>
          <div>
            <Label htmlFor="mat-cat" className="text-xs text-[#636E85]">Category Filter</Label>
            <Select
              id="mat-cat"
              value={categorySlug}
              onChange={(e) => setCategorySlug(e.target.value)}
              className="mt-1"
            >
              <option value="">All Material Categories</option>
              {categories.map((c) => (
                <option key={c.id} value={c.slug}>{c.name}</option>
              ))}
            </Select>
          </div>
        </Card>

        {materialsQuery.isError && <Alert tone="error">Unable to load materials catalog.</Alert>}

        {materialsQuery.isLoading ? (
          <div className="grid gap-6 md:grid-cols-2 lg:grid-cols-3">
            {[1, 2, 3].map((n) => (
              <div key={n} className="h-80 rounded-2xl bg-[#E3EAF8]/60 animate-pulse" />
            ))}
          </div>
        ) : (
          <div className="grid gap-6 md:grid-cols-2 lg:grid-cols-3">
            {materials.map((mat) => (
              <Card
                key={mat.productId}
                className="overflow-hidden tn-glass flex flex-col justify-between"
              >
                <div>
                  <SmartImage
                    src={mat.imageUrl}
                    alt={`${mat.name} — ${mat.categoryName}`}
                    aspectClass="aspect-[16/10]"
                    caption={mat.categoryName}
                  />
                  <div className="p-5 space-y-2.5">
                    <div className="flex items-center justify-between gap-2">
                      <span className="font-mono text-[11px] font-semibold text-[#636E85]">
                        {mat.sku}
                      </span>
                      <div className="flex gap-1.5">
                        {mat.demo && <Badge className="bg-[#E3EAF8] text-[#1E2433]">DEMO</Badge>}
                        <Badge className="bg-[#EAF6EE] text-emerald-800">GST {mat.gstRate}%</Badge>
                      </div>
                    </div>
                    <h2 className="font-display text-base font-bold text-[#1E2433]">{mat.name}</h2>
                    <div className="text-xs text-[#636E85] flex items-center gap-1.5">
                      <Building2 className="h-3.5 w-3.5 text-[#5D7CE6]" />
                      {mat.supplierName}
                    </div>
                    <div className="text-xs text-[#636E85] flex items-center justify-between rounded-xl bg-[#EEF2FA] px-3 py-2">
                      <span className="inline-flex items-center gap-1">
                        <Truck className="h-3.5 w-3.5 text-[#7896F6]" />
                        MOQ {mat.minOrderQty} {mat.uomCode}
                      </span>
                      <span>Lead ~{mat.leadTimeDays}d</span>
                    </div>
                  </div>
                </div>
                <div className="px-5 pb-5 pt-3 border-t border-[#E3EAF8] flex items-center justify-between gap-2">
                  <div>
                    <div className="text-[10px] uppercase tracking-wider text-[#636E85]">
                      Indicative Price / {mat.uomCode}
                    </div>
                    <div className="font-display text-xl font-bold text-[#1E2433]">
                      ₹{mat.indicativeUnitPrice.toLocaleString("en-IN")}
                    </div>
                  </div>
                  <div className="flex items-center gap-2">
                    <Link
                      href="/app/procurement/rfqs"
                      className="inline-flex items-center gap-1 rounded-xl bg-[#5D7CE6] px-3 py-2 text-xs font-semibold text-white hover:bg-[#1E2433]"
                    >
                      <ShieldCheck className="h-3.5 w-3.5 text-[#7896F6]" />
                      Request RFQ
                    </Link>
                  </div>
                </div>
              </Card>
            ))}
          </div>
        )}
      </main>

      <MarketplaceFooter />
    </div>
  );
}
