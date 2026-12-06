"use client";

import React, { useEffect, useState } from "react";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import type {
  CategoryView,
  CitySummary,
  InventoryBalanceView,
  PriceListView,
  ProductView,
  UomView,
  WarehouseView
} from "@tejas-nirman/contracts";
import { Alert, Badge, Button, Card, EmptyState, Input, Label, Select, Skeleton } from "@tejas-nirman/ui";
import { Package, Warehouse } from "lucide-react";
import { EnterpriseShell } from "@/components/AppShell";
import { ApiClientError, apiRequest } from "@/lib/api-client";
import { useAuth } from "@/lib/auth-provider";

export default function SupplierCatalogInventoryPage() {
  const { user } = useAuth();
  const orgId = user?.activeOrganizationId;
  const queryClient = useQueryClient();

  const [errorMsg, setErrorMsg] = useState<string | null>(null);
  const [successMsg, setSuccessMsg] = useState<string | null>(null);

  // Product form
  const [categoryId, setCategoryId] = useState("");
  const [sku, setSku] = useState("");
  const [name, setName] = useState("");
  const [uomCode, setUomCode] = useState("BAG");
  const [gstRate, setGstRate] = useState("18");
  const [variantSku, setVariantSku] = useState("");
  const [unitPrice, setUnitPrice] = useState("420");
  const [minOrderQty, setMinOrderQty] = useState("50");
  const [leadTimeDays, setLeadTimeDays] = useState("2");
  const [brandName, setBrandName] = useState("");
  const [gradeSpec, setGradeSpec] = useState("");

  // Regional price list form
  const [plCityId, setPlCityId] = useState("");
  const [plStateCode, setPlStateCode] = useState("TG");
  const [plLocality, setPlLocality] = useState("Kokapet / Gachibowli");
  const [plName, setPlName] = useState("");
  const [plVariantId, setPlVariantId] = useState("");
  const [plUnitPrice, setPlUnitPrice] = useState("410");
  const [plTransport, setPlTransport] = useState("15");
  const [plEtaDays, setPlEtaDays] = useState("2");

  // Warehouse + inventory form
  const [whCityId, setWhCityId] = useState("");
  const [whName, setWhName] = useState("");
  const [whAddress, setWhAddress] = useState("");
  const [whPincode, setWhPincode] = useState("500033");
  const [invWarehouseId, setInvWarehouseId] = useState("");
  const [invVariantId, setInvVariantId] = useState("");
  const [invQty, setInvQty] = useState("1000");

  const categoriesQuery = useQuery({
    queryKey: ["catalog", "categories"],
    queryFn: async () => (await apiRequest<CategoryView[]>("/catalog/categories")).data
  });
  const uomsQuery = useQuery({
    queryKey: ["catalog", "uoms"],
    queryFn: async () => (await apiRequest<UomView[]>("/catalog/uoms")).data
  });
  const citiesQuery = useQuery({
    queryKey: ["reference", "cities"],
    queryFn: async () => (await apiRequest<CitySummary[]>("/reference/cities")).data
  });

  const productsQuery = useQuery({
    queryKey: ["supplier", orgId, "products"],
    enabled: Boolean(orgId),
    queryFn: async () => (await apiRequest<ProductView[]>(`/supplier/catalog/products?orgId=${orgId}`)).data
  });
  const priceListsQuery = useQuery({
    queryKey: ["supplier", orgId, "price-lists"],
    enabled: Boolean(orgId),
    queryFn: async () => (await apiRequest<PriceListView[]>(`/supplier/price-lists?orgId=${orgId}`)).data
  });
  const warehousesQuery = useQuery({
    queryKey: ["supplier", orgId, "warehouses"],
    enabled: Boolean(orgId),
    queryFn: async () => (await apiRequest<WarehouseView[]>(`/supplier/warehouses?orgId=${orgId}`)).data
  });
  const inventoryQuery = useQuery({
    queryKey: ["supplier", orgId, "inventory"],
    enabled: Boolean(orgId),
    queryFn: async () => (await apiRequest<InventoryBalanceView[]>(`/supplier/inventory?orgId=${orgId}`)).data
  });

  useEffect(() => {
    if (categoriesQuery.data?.[0] && !categoryId) setCategoryId(categoriesQuery.data[0].id);
    if (citiesQuery.data?.[0] && !whCityId) setWhCityId(citiesQuery.data[0].id);
    if (citiesQuery.data?.[0] && !plCityId) setPlCityId(citiesQuery.data[0].id);
    if (warehousesQuery.data?.[0] && !invWarehouseId) setInvWarehouseId(warehousesQuery.data[0].id);
    const firstVariant = productsQuery.data?.flatMap((p) => p.variants)[0];
    if (firstVariant && !invVariantId) setInvVariantId(firstVariant.id);
    if (firstVariant && !plVariantId) setPlVariantId(firstVariant.id);
  }, [categoriesQuery.data, citiesQuery.data, warehousesQuery.data, productsQuery.data, categoryId, whCityId, plCityId, invWarehouseId, invVariantId, plVariantId]);

  const createProductMutation = useMutation({
    mutationFn: async () =>
      (await apiRequest<ProductView>(`/supplier/catalog/products?orgId=${orgId}`, {
        method: "POST",
        body: JSON.stringify({
          categoryId,
          sku,
          name,
          uomCode,
          gstRate: Number(gstRate),
          brandName: brandName || undefined,
          variants: [
            {
              variantSku: variantSku || `${sku}-STD`,
              unitPrice: Number(unitPrice),
              minOrderQty: Number(minOrderQty),
              leadTimeDays: Number(leadTimeDays),
              gradeSpec: gradeSpec || undefined
            }
          ]
        })
      })).data,
    onSuccess: async () => {
      setErrorMsg(null);
      setSuccessMsg("Catalog product created.");
      setSku("");
      setName("");
      setVariantSku("");
      await queryClient.invalidateQueries({ queryKey: ["supplier", orgId, "products"] });
    },
    onError: (err) => {
      setSuccessMsg(null);
      setErrorMsg(err instanceof ApiClientError ? err.message : "Unable to create product.");
    }
  });

  const publishMutation = useMutation({
    mutationFn: async (productId: string) =>
      apiRequest(`/supplier/catalog/products/${productId}/publish?orgId=${orgId}`, { method: "POST" }),
    onSuccess: async () => {
      setSuccessMsg("Product published to verified catalog.");
      await queryClient.invalidateQueries({ queryKey: ["supplier", orgId, "products"] });
    }
  });

  const createWarehouseMutation = useMutation({
    mutationFn: async () =>
      apiRequest(`/supplier/warehouses?orgId=${orgId}`, {
        method: "POST",
        body: JSON.stringify({ cityId: whCityId, name: whName, addressLine1: whAddress, pincode: whPincode })
      }),
    onSuccess: async () => {
      setWhName("");
      setWhAddress("");
      setSuccessMsg("Warehouse added.");
      await queryClient.invalidateQueries({ queryKey: ["supplier", orgId, "warehouses"] });
    },
    onError: (err) => setErrorMsg(err instanceof ApiClientError ? err.message : "Failed to create warehouse.")
  });

  const upsertInventoryMutation = useMutation({
    mutationFn: async () =>
      apiRequest(`/supplier/inventory?orgId=${orgId}`, {
        method: "PUT",
        body: JSON.stringify({
          warehouseId: invWarehouseId,
          productVariantId: invVariantId,
          availableQty: Number(invQty)
        })
      }),
    onSuccess: async () => {
      setSuccessMsg("Inventory balance updated.");
      await queryClient.invalidateQueries({ queryKey: ["supplier", orgId, "inventory"] });
    },
    onError: (err) => setErrorMsg(err instanceof ApiClientError ? err.message : "Failed to update inventory.")
  });

  const createPriceListMutation = useMutation({
    mutationFn: async () =>
      apiRequest(`/supplier/price-lists?orgId=${orgId}`, {
        method: "POST",
        body: JSON.stringify({
          cityId: plCityId || null,
          stateCode: plStateCode,
          localityName: plLocality,
          transportChargePerUnit: Number(plTransport),
          deliveryEtaDays: Number(plEtaDays),
          name: plName || `${plLocality} Regional Rate Card`,
          validFrom: new Date().toISOString().slice(0, 10),
          items: [
            {
              productVariantId: plVariantId,
              unitPrice: Number(plUnitPrice)
            }
          ]
        })
      }),
    onSuccess: async () => {
      setErrorMsg(null);
      setSuccessMsg("Regional price list published cleanly.");
      setPlName("");
      await queryClient.invalidateQueries({ queryKey: ["supplier", orgId, "price-lists"] });
    },
    onError: (err) => setErrorMsg(err instanceof ApiClientError ? err.message : "Failed to publish regional price list.")
  });

  const isBlockedUnapproved =
    productsQuery.isError &&
    productsQuery.error instanceof ApiClientError &&
    productsQuery.error.code === "SUPPLIER_NOT_APPROVED";

  const allVariants = productsQuery.data?.flatMap((p) => p.variants) ?? [];

  return (
    <EnterpriseShell>
      <div className="space-y-8">
        <div>
          <h1 className="font-display text-3xl font-bold text-[#172033]">Supplier Catalog, Pricing & Inventory</h1>
          <p className="text-sm text-[#64748B]">
            Publish construction materials, regional price lists, and warehouse stock levels (available after manual supplier approval).
          </p>
        </div>

        {errorMsg && <Alert tone="error">{errorMsg}</Alert>}
        {successMsg && <Alert tone="success">{successMsg}</Alert>}

        {isBlockedUnapproved ? (
          <Alert tone="warning" title="Manual Supplier Approval Required">
            {(productsQuery.error as ApiClientError).message}. Complete your onboarding application and await platform review before publishing products.
          </Alert>
        ) : productsQuery.isLoading ? (
          <Skeleton className="h-72 w-full" />
        ) : (
          <>
            <div className="grid gap-6 lg:grid-cols-12">
              <div className="lg:col-span-7 space-y-4">
                <h2 className="font-display text-xl font-bold text-[#172033]">My Catalog Products</h2>
                {productsQuery.data && productsQuery.data.length === 0 ? (
                  <EmptyState
                    icon={<Package className="h-6 w-6" />}
                    title="No catalog products yet"
                    description="Add your first material SKU and publish it so buyers can discover and invite you."
                  />
                ) : (
                  <div className="space-y-3">
                    {productsQuery.data?.map((p) => (
                      <Card key={p.id} className="p-4 space-y-2">
                        <div className="flex items-start justify-between gap-3">
                          <div>
                            <div className="flex items-center gap-2">
                              <span className="font-semibold text-[#172033]">{p.name}</span>
                              <Badge tone={p.status === "PUBLISHED" ? "sage" : "peach"}>{p.status}</Badge>
                            </div>
                            <p className="text-xs text-[#64748B]">
                              SKU: {p.sku} • {p.categoryName} • UOM: {p.uomCode} • GST {p.gstRate}%
                            </p>
                          </div>
                          {p.status === "DRAFT" && (
                            <Button size="sm" onClick={() => publishMutation.mutate(p.id)}>
                              Publish
                            </Button>
                          )}
                        </div>
                        {p.variants.map((v) => (
                          <div key={v.id} className="rounded-xl bg-[#F8FAFC] px-3 py-2 text-xs flex justify-between">
                            <span className="font-mono">{v.variantSku}</span>
                            <span>INR {v.unitPrice} / {p.uomCode} (MOQ {v.minOrderQty}, {v.leadTimeDays}d lead)</span>
                          </div>
                        ))}
                      </Card>
                    ))}
                  </div>
                )}
              </div>

              <Card tone="sky" className="lg:col-span-5 p-6 space-y-3">
                <h2 className="font-display text-lg font-bold text-[#172033]">Add Material Product</h2>
                <div>
                  <Label htmlFor="cat-sel">Category</Label>
                  <Select id="cat-sel" value={categoryId} onChange={(e) => setCategoryId(e.target.value)}>
                    {categoriesQuery.data?.map((c) => (
                      <option key={c.id} value={c.id}>{c.name}</option>
                    ))}
                  </Select>
                </div>
                <div className="grid grid-cols-2 gap-3">
                  <div>
                    <Label htmlFor="prod-sku">SKU</Label>
                    <Input id="prod-sku" placeholder="OPC53-BAG" value={sku} onChange={(e) => setSku(e.target.value)} />
                  </div>
                  <div>
                    <Label htmlFor="prod-uom">UOM</Label>
                    <Select id="prod-uom" value={uomCode} onChange={(e) => setUomCode(e.target.value)}>
                      {uomsQuery.data?.map((u) => (
                        <option key={u.code} value={u.code}>{u.code} — {u.name}</option>
                      ))}
                    </Select>
                  </div>
                </div>
                <div>
                  <Label htmlFor="prod-name">Product Name</Label>
                  <Input id="prod-name" placeholder="OPC 53 Grade Cement" value={name} onChange={(e) => setName(e.target.value)} />
                </div>
                <div className="grid grid-cols-2 gap-3">
                  <div>
                    <Label htmlFor="var-sku">Variant SKU</Label>
                    <Input id="var-sku" placeholder="OPC53-50KG" value={variantSku} onChange={(e) => setVariantSku(e.target.value)} />
                  </div>
                  <div>
                    <Label htmlFor="var-price">Unit Price (INR)</Label>
                    <Input id="var-price" type="number" value={unitPrice} onChange={(e) => setUnitPrice(e.target.value)} />
                  </div>
                  <div>
                    <Label htmlFor="var-moq">Min Order Qty</Label>
                    <Input id="var-moq" type="number" value={minOrderQty} onChange={(e) => setMinOrderQty(e.target.value)} />
                  </div>
                  <div>
                    <Label htmlFor="var-gst">GST %</Label>
                    <Input id="var-gst" type="number" value={gstRate} onChange={(e) => setGstRate(e.target.value)} />
                  </div>
                  <div>
                    <Label htmlFor="var-lead">Lead Time (Days)</Label>
                    <Input id="var-lead" type="number" min="1" value={leadTimeDays} onChange={(e) => setLeadTimeDays(e.target.value)} />
                  </div>
                  <div>
                    <Label htmlFor="var-brand">Brand</Label>
                    <Input id="var-brand" placeholder="e.g. UltraTech" value={brandName} onChange={(e) => setBrandName(e.target.value)} />
                  </div>
                  <div className="col-span-2">
                    <Label htmlFor="var-grade">Grade / Spec</Label>
                    <Input id="var-grade" placeholder="e.g. OPC 53 / Fe 550D / SS 304" value={gradeSpec} onChange={(e) => setGradeSpec(e.target.value)} />
                  </div>
                </div>
                <Button className="w-full" onClick={() => createProductMutation.mutate()} loading={createProductMutation.isPending}>
                  Save Product
                </Button>
              </Card>
            </div>

            <div className="grid gap-6 lg:grid-cols-12">
              <Card className="lg:col-span-6 p-6 space-y-4">
                <h2 className="font-display text-lg font-bold text-[#172033] flex items-center gap-2">
                  <Warehouse className="h-5 w-5 text-[#6685F0]" />
                  Warehouses & Stock Levels
                </h2>
                <div className="grid grid-cols-2 gap-3">
                  <Input placeholder="Depot Name" value={whName} onChange={(e) => setWhName(e.target.value)} />
                  <Select value={whCityId} onChange={(e) => setWhCityId(e.target.value)}>
                    {citiesQuery.data?.map((c) => <option key={c.id} value={c.id}>{c.name}</option>)}
                  </Select>
                  <Input placeholder="Address" value={whAddress} onChange={(e) => setWhAddress(e.target.value)} />
                  <Input placeholder="Pincode" value={whPincode} onChange={(e) => setWhPincode(e.target.value)} />
                </div>
                <Button size="sm" variant="outline" onClick={() => createWarehouseMutation.mutate()}>
                  Add Warehouse
                </Button>

                {allVariants.length > 0 && (warehousesQuery.data?.length ?? 0) > 0 && (
                  <div className="pt-4 border-t border-slate-100 space-y-2">
                    <div className="grid grid-cols-3 gap-2">
                      <Select value={invWarehouseId} onChange={(e) => setInvWarehouseId(e.target.value)}>
                        {warehousesQuery.data?.map((w) => <option key={w.id} value={w.id}>{w.name}</option>)}
                      </Select>
                      <Select value={invVariantId} onChange={(e) => setInvVariantId(e.target.value)}>
                        {allVariants.map((v) => <option key={v.id} value={v.id}>{v.variantSku}</option>)}
                      </Select>
                      <Input type="number" value={invQty} onChange={(e) => setInvQty(e.target.value)} />
                    </div>
                    <Button size="sm" onClick={() => upsertInventoryMutation.mutate()}>
                      Set Available Inventory
                    </Button>
                  </div>
                )}

                {(inventoryQuery.data?.length ?? 0) > 0 && (
                  <div className="space-y-1.5 pt-2">
                    {inventoryQuery.data?.map((b) => (
                      <div key={b.id} className="rounded-xl bg-[#EAF6EE] px-3 py-2 text-xs flex justify-between">
                        <span><strong>{b.warehouseName}</strong> • {b.variantSku}</span>
                        <span>Available: {b.availableQty}</span>
                      </div>
                    ))}
                  </div>
                )}
              </Card>

              <Card className="lg:col-span-6 p-6 space-y-3">
                <h2 className="font-display text-lg font-bold text-[#172033]">Regional Price Lists & Transport Rates</h2>
                {allVariants.length > 0 && (
                  <div className="grid grid-cols-2 gap-2 border-b border-slate-100 pb-3">
                    <Input placeholder="Price list name" value={plName} onChange={(e) => setPlName(e.target.value)} />
                    <Select value={plCityId} onChange={(e) => setPlCityId(e.target.value)}>
                      {citiesQuery.data?.map((c) => <option key={c.id} value={c.id}>{c.name}</option>)}
                    </Select>
                    <Input placeholder="State Code (TG)" value={plStateCode} onChange={(e) => setPlStateCode(e.target.value)} />
                    <Input placeholder="Locality zone" value={plLocality} onChange={(e) => setPlLocality(e.target.value)} />
                    <Select value={plVariantId} onChange={(e) => setPlVariantId(e.target.value)}>
                      {allVariants.map((v) => <option key={v.id} value={v.id}>{v.variantSku}</option>)}
                    </Select>
                    <Input type="number" placeholder="Regional Unit INR" value={plUnitPrice} onChange={(e) => setPlUnitPrice(e.target.value)} />
                    <Input type="number" placeholder="Transport / unit INR" value={plTransport} onChange={(e) => setPlTransport(e.target.value)} />
                    <Input type="number" min="1" placeholder="Delivery ETA (days)" value={plEtaDays} onChange={(e) => setPlEtaDays(e.target.value)} />
                    <Button size="sm" onClick={() => createPriceListMutation.mutate()} loading={createPriceListMutation.isPending}>
                      Add Regional Price List
                    </Button>
                  </div>
                )}
                {(priceListsQuery.data?.length ?? 0) === 0 ? (
                  <p className="text-sm text-[#64748B]">No regional price lists configured yet.</p>
                ) : (
                  priceListsQuery.data?.map((pl) => (
                    <div key={pl.id} className="rounded-xl border border-slate-200 p-3 text-xs space-y-1">
                      <div className="font-semibold text-[#172033]">
                        {pl.name} {pl.localityName ? `(${pl.stateCode ?? "TG"} · ${pl.localityName})` : ""}
                      </div>
                      <div className="text-[#64748B]">
                        Effective from {pl.validFrom} · {pl.items.length} SKUs · ETA {pl.deliveryEtaDays ?? 3}d
                      </div>
                    </div>
                  ))
                )}
              </Card>
            </div>
          </>
        )}
      </div>
    </EnterpriseShell>
  );
}
