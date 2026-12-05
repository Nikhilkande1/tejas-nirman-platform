export interface HomeDesignStyleView {
  id: string;
  slug: string;
  name: string;
  description: string;
  characteristics: string[];
  typicalPlotDimensions: string;
  typicalBuiltupAreaSqft: number;
  indicativeCostMinInr: number;
  indicativeCostMaxInr: number;
  heroImageUrl: string;
  sortOrder: number;
  demo: boolean;
}

export interface HomeDesignView {
  id: string;
  styleId: string;
  styleSlug: string;
  slug: string;
  title: string;
  summary: string;
  architecturalStyle: string;
  floors: number;
  bedrooms: number;
  bathrooms: number;
  builtUpAreaSqft: number;
  plotDimensions: string;
  plotAreaSqYds: number;
  parkingInfo: string;
  gardenBalconyDetails: string;
  estimatedCostMinInr: number;
  estimatedCostMaxInr: number;
  materialsOverview: string;
  customizationOptions: string[];
  exteriorImageUrl: string;
  interiorImages: string[];
  cityId: string | null;
  cityName: string;
  hasParametric3dTemplate: boolean;
  parametricTemplateCode: string | null;
  demo: boolean;
}

export interface PropertyView {
  id: string;
  slug: string;
  title: string;
  listingMode: "BUY" | "RENT";
  propertyType: "VILLA" | "APARTMENT" | "PLOT" | "INDEPENDENT_HOUSE" | "COMMERCIAL";
  cityId: string;
  cityName: string;
  locality: string;
  addressSummary: string;
  priceInr: number;
  monthlyRentInr: number | null;
  areaSqft: number;
  plotAreaSqYds: number | null;
  bedrooms: number;
  bathrooms: number;
  facing: string | null;
  verificationStatus: "DEMO" | "PENDING_VERIFICATION" | "VERIFIED";
  primaryImageUrl: string;
  galleryImages: string[];
  highlights: string;
  demo: boolean;
  createdAt: string;
}

export interface BusinessCategoryView {
  code: string;
  name: string;
  description: string;
}

export interface BusinessDocView {
  id: string;
  fileId: string;
  docType: string;
  createdAt: string;
}

export interface BusinessProfileView {
  id: string;
  organizationId: string | null;
  businessName: string;
  slug: string;
  businessCategory: string;
  categoryName: string;
  registrationNumber: string | null;
  cityId: string;
  cityName: string;
  serviceAreasText: string;
  addressLine1: string;
  pincode: string;
  contactName: string;
  contactEmail: string;
  contactPhone: string;
  specialties: string;
  portfolioSummary: string | null;
  imageUrl: string;
  verificationStatus: string;
  reviewerNotes: string | null;
  demo: boolean;
  createdAt: string;
  documents: BusinessDocView[];
}

export interface ConstructionServiceView {
  id: string;
  slug: string;
  categoryCode: string;
  title: string;
  description: string;
  indicativeRateLabel: string;
  imageUrl: string;
  demo: boolean;
}

export interface MarketplaceMaterialView {
  productId: string;
  sku: string;
  name: string;
  description: string | null;
  categoryId: string;
  categorySlug: string;
  categoryName: string;
  uomCode: string;
  gstRate: number;
  indicativeUnitPrice: number;
  minOrderQty: number;
  leadTimeDays: number;
  supplierProfileId: string;
  supplierName: string;
  imageUrl: string;
  demo: boolean;
}

export interface EmiCalculateResponse {
  loanAmountInr: number;
  annualInterestRate: number;
  tenureYears: number;
  tenureMonths: number;
  monthlyEmiInr: number;
  totalInterestInr: number;
  totalRepaymentInr: number;
  disclaimer: string;
}

export interface FinanceProductView {
  id: string;
  financePartnerId: string;
  partnerName: string;
  loanCategory: string;
  productTitle: string;
  indicativeRateMin: number;
  indicativeRateMax: number;
  maxTenureYears: number;
  maxLtvPercent: number;
  eligibilitySummary: string;
  demo: boolean;
}

export interface FinancePartnerView {
  id: string;
  organizationId: string;
  partnerName: string;
  institutionCategory: string;
  serviceableCities: string;
  regulatoryRegistrationRef: string | null;
  verificationStatus: string;
  supportEmail: string;
  supportPhone: string;
  demo: boolean;
  products: FinanceProductView[];
}

export interface LoanStatusHistoryView {
  id: string;
  fromStatus: string | null;
  toStatus: string;
  actorEmail: string | null;
  note: string | null;
  createdAt: string;
}

export interface LoanEnquiryView {
  id: string;
  referenceCode: string;
  financeCategory: string;
  propertyLocation: string;
  estimatedPropertyValueInr: number;
  constructionBudgetInr: number;
  requestedLoanAmountInr: number;
  employmentType: string;
  monthlyIncomeRange: string;
  existingEmiRange: string;
  creditScoreRange: string | null;
  indicativeEligibleMinInr: number;
  indicativeEligibleMaxInr: number;
  indicativeMonthlyEmiInr: number;
  applicantName: string;
  applicantEmail: string;
  applicantPhone: string;
  assignedFinancePartnerId: string | null;
  assignedPartnerName: string;
  status: string;
  requestedDocumentsNote: string | null;
  partnerFollowUpNotes: string | null;
  consentGranted: boolean;
  consentGrantedAt: string;
  demo: boolean;
  createdAt: string;
  updatedAt: string;
  history: LoanStatusHistoryView[];
}

export interface FinanceDashboardView {
  partner: FinancePartnerView;
  totalEnquiries: number;
  activeEnquiries: number;
  closedEnquiries: number;
  enquiries: LoanEnquiryView[];
}
