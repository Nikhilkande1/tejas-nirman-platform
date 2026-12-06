export interface ServiceCategoryView {
  id: string;
  code: string;
  slug: string;
  name: string;
  description: string;
  imageUrl: string;
  iconKey: string;
  vastuZone: string;
  vedicArcheologyNote: string;
  costBucket: string;
  sortOrder: number;
  featured: boolean;
  sampleData: boolean;
  serviceCount: number;
}

export interface ServiceSubcategoryView {
  id: string;
  slug: string;
  name: string;
  description: string;
  imageUrl: string;
}

export interface ServiceSummaryView {
  id: string;
  categoryId: string;
  categoryCode: string;
  categorySlug: string;
  categoryName: string;
  costBucket: string;
  slug: string;
  name: string;
  shortDescription: string;
  imageUrl: string;
  serviceTier: "STANDARD" | "PREMIUM" | "LUXURY" | string;
  vastuGuidance: string;
  installationAvailable: boolean;
  estimatedDurationLabel: string;
  indicativePriceMinInr: number | null;
  indicativePriceMaxInr: number | null;
  priceUnitLabel: string;
  priceVisible: boolean;
  featured: boolean;
  sampleData: boolean;
}

export interface ServiceCategoryDetailView {
  category: ServiceCategoryView;
  subcategories: ServiceSubcategoryView[];
  services: ServiceSummaryView[];
}

export interface ServiceVariantView {
  id: string;
  variantName: string;
  sizeSpec: string;
  specificationsJson: string;
  indicativePriceInr: number;
  unitCode: string;
  sampleData: boolean;
}

export interface ServiceBomTemplateView {
  id: string;
  itemCode: string;
  materialName: string;
  workCategory: string;
  unitCode: string;
  formulaExpression: string;
  defaultQtyPerUnit: number;
  defaultWastagePercent: number;
  defaultMaterialRateInr: number;
  defaultLabourRateInr: number;
  defaultInstallationChargeInr: number;
}

export interface ServiceSupplierOfferView {
  id: string;
  supplierProfileId: string | null;
  businessProfileId: string | null;
  supplierDisplayName: string;
  brandName: string;
  manufacturerName: string;
  serviceCity: string;
  unitPriceInr: number;
  installationChargeInr: number;
  deliveryChargeInr: number;
  gstRate: number;
  estimatedLandedCostInr: number;
  leadTimeDays: number;
  warrantyYears: number;
  sampleData: boolean;
  verified: boolean;
}

export interface ServiceReviewView {
  id: string;
  reviewerName: string;
  rating: number;
  comment: string;
  approvalStatus: string;
  verifiedCompletion: boolean;
  createdAt: string;
}

export interface ServiceDetailView {
  service: ServiceSummaryView;
  category: ServiceCategoryView;
  detailedDescription: string;
  vedicArcheologyFactor: string;
  warrantySummary: string;
  maintenanceRequirements: string;
  galleryImages: string[];
  variants: ServiceVariantView[];
  bomTemplates: ServiceBomTemplateView[];
  supplierOffers: ServiceSupplierOfferView[];
  reviews: ServiceReviewView[];
}

export interface ServiceEnquiryView {
  id: string;
  referenceCode: string;
  serviceId: string;
  serviceName: string;
  projectId: string | null;
  fullName: string;
  email: string;
  phone: string;
  cityName: string;
  preferredVisitDate: string | null;
  enquiryKind: string;
  status: string;
  notes: string | null;
  createdAt: string;
  updatedAt: string;
}

export interface ProjectServiceSelectionView {
  id: string;
  projectId: string;
  serviceId: string;
  serviceSlug: string;
  serviceName: string;
  categoryName: string;
  imageUrl: string;
  costBucket: string;
  quantity: number;
  estimatedMaterialCostInr: number;
  estimatedInstallationCostInr: number;
  estimatedTotalCostInr: number;
  configuredDimensionsJson: string;
  notes: string | null;
  createdAt: string;
}

export interface CostBucketSummary {
  costBucket: string;
  subtotalInr: number;
  itemCount: number;
}

export interface ProjectServiceSummaryResponse {
  projectId: string;
  totalEstimatedCostInr: number;
  coreAndEssentialCostInr: number;
  luxuryAndOptionalCostInr: number;
  bucketBreakdown: CostBucketSummary[];
  selections: ProjectServiceSelectionView[];
}
