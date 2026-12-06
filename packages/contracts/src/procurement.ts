export interface DocumentSummary {
  id: string;
  organizationId: string | null;
  originalFilename: string;
  contentType: string;
  byteSize: number;
  sha256Checksum: string;
  visibility: string;
  createdAt: string;
}

export interface SupplierSummary {
  id: string;
  organizationId: string;
  legalName: string;
  tradeName: string | null;
  gstin: string | null;
  pan: string | null;
  primaryCityId: string;
  primaryCityName: string;
  contactEmail: string;
  contactPhone: string | null;
  description: string | null;
  onboardingStatus: string;
  approvedAt: string | null;
  updatedAt: string;
}

export interface SupplierDocumentView {
  id: string;
  documentType: string;
  fileId: string;
  originalFilename: string;
  contentType: string;
  byteSize: number;
  verificationStatus: string;
  reviewerNote: string | null;
  uploadedAt: string;
}

export interface SupplierApplicationView {
  id: string;
  versionNum: number;
  status: string;
  submittedByUserId: string;
  submittedAt: string;
  summaryNotes: string | null;
}

export interface SupplierReviewView {
  id: string;
  supplierApplicationId: string;
  reviewerUserId: string;
  reviewerEmail: string;
  decision: string;
  checklistJson: string;
  comments: string | null;
  decidedAt: string;
}

export interface SupplierDetailView {
  profile: SupplierSummary;
  documents: SupplierDocumentView[];
  applications: SupplierApplicationView[];
  reviews: SupplierReviewView[];
}

export interface CategoryView {
  id: string;
  slug: string;
  name: string;
  defaultHsnCode: string | null;
}

export interface UomView {
  code: string;
  name: string;
  dimensionType: string;
}

export interface ProductVariantView {
  id: string;
  variantSku: string;
  attributesJson: string | null;
  unitPrice: number;
  minOrderQty: number;
  leadTimeDays: number;
  active: boolean;
  gradeSpec?: string | null;
  sizeSpec?: string | null;
  warrantyMonths?: number | null;
}

export interface ProductView {
  id: string;
  supplierProfileId: string;
  supplierLegalName: string;
  categoryId: string;
  categoryName: string;
  sku: string;
  name: string;
  description: string | null;
  uomCode: string;
  gstRate: number;
  status: string;
  brandName?: string | null;
  manufacturerName?: string | null;
  datasheetUrl?: string | null;
  variants: ProductVariantView[];
  createdAt: string;
}

export interface PriceListItemView {
  id: string;
  productVariantId: string;
  variantSku: string;
  unitPrice: number;
  bulkThresholdQty: number | null;
  bulkUnitPrice: number | null;
}

export interface PriceListView {
  id: string;
  cityId: string | null;
  stateCode?: string;
  localityName?: string | null;
  transportChargePerUnit?: number;
  deliveryEtaDays?: number;
  name: string;
  validFrom: string;
  validTo: string | null;
  active: boolean;
  items: PriceListItemView[];
}

export interface RegionalPricingOfferView {
  priceListId: string;
  supplierProfileId: string;
  supplierLegalName: string;
  categoryId: string;
  categoryName: string;
  productId: string;
  productName: string;
  brandName: string | null;
  manufacturerName: string | null;
  variantId: string;
  variantSku: string;
  gradeSpec: string | null;
  sizeSpec: string | null;
  uomCode: string;
  stateCode: string;
  cityId: string | null;
  localityName: string | null;
  unitPrice: number;
  transportChargePerUnit: number;
  landedUnitRate: number;
  gstRate: number;
  bulkThresholdQty: number | null;
  bulkUnitPrice: number | null;
  deliveryEtaDays: number;
  availableStockQty: number;
}

export interface QuantityLedgerRow {
  boqId: string;
  boqTitle: string;
  boqStatus: string;
  boqItemId: string;
  itemCode: string;
  description: string;
  uomCode: string;
  estimatedQty: number;
  approvedQty: number;
  orderedQty: number;
  deliveredQty: number;
  consumedQty: number;
  wastedQty: number;
  remainingQty: number;
  targetUnitRate: number;
}

export interface ProjectMemberView {
  id: string;
  projectId: string;
  userId: string;
  userFullName: string;
  userEmail: string;
  projectRole: string;
  status: string;
  createdAt: string;
}

export interface WarehouseView {
  id: string;
  name: string;
  cityId: string;
  cityName: string;
  addressLine1: string;
  pincode: string;
}

export interface InventoryBalanceView {
  id: string;
  warehouseId: string;
  warehouseName: string;
  productVariantId: string;
  variantSku: string;
  availableQty: number;
  reservedQty: number;
  updatedAt: string;
}

export interface ProjectView {
  id: string;
  organizationId: string;
  code: string;
  name: string;
  cityId: string;
  cityName: string;
  siteAddress: string;
  status: string;
  totalBudget: number;
  actualSpend: number;
  createdAt: string;
}

export interface BoqItemView {
  id: string;
  itemCode: string;
  description: string;
  categoryId: string;
  categoryName: string;
  uomCode: string;
  estimatedQty: number;
  wastagePercent: number;
  targetUnitRate: number;
  isEstimate: boolean;
  sourceComponentKey?: string | null;
  mappedProductId?: string | null;
}

export interface BoqSectionView {
  id: string;
  code: string;
  title: string;
  sortOrder: number;
  items: BoqItemView[];
}

export interface BoqView {
  id: string;
  projectId: string;
  projectName: string;
  title: string;
  versionNumber: number;
  status: string;
  notes: string | null;
  version: number;
  createdAt: string;
  sourceDesignId?: string | null;
  sourceDesignVersionNumber?: number | null;
  sections: BoqSectionView[];
}

export interface DesignBoqTakeoffLineRequest {
  sourceKey: string;
  sectionCode: string;
  sectionTitle: string;
  itemCode: string;
  description: string;
  categorySlug: string;
  uomCode: string;
  estimatedQty: number;
  wastagePercent: number;
  targetUnitRate: number;
  mappedProductId?: string | null;
  sourceComponentIds: string[];
}

export interface SyncDesignToBoqRequest {
  projectId: string;
  boqTitle?: string | null;
  triggerReason: "INITIAL_TAKEOFF" | "RECALCULATION" | "MATERIAL_CHANGE" | "MAPPING_CHANGE";
  createNewBoqVersion?: boolean;
  lines: DesignBoqTakeoffLineRequest[];
}

export interface DesignBoqSyncLogView {
  id: string;
  designProjectId: string;
  designVersionNumber: number;
  boqId: string;
  boqVersionNumber: number;
  triggerReason: string;
  isEstimate: boolean;
  createdAt: string;
  linesSummaryJson: string;
}

export interface RfqItemView {
  id: string;
  boqItemId: string | null;
  description: string;
  uomCode: string;
  requestedQty: number;
}

export interface RfqInvitationView {
  id: string;
  supplierProfileId: string;
  supplierLegalName: string;
  status: string;
  invitedAt: string;
  respondedAt: string | null;
}

export interface RfqView {
  id: string;
  projectId: string;
  projectName: string;
  boqId: string;
  rfqNumber: string;
  title: string;
  submissionDeadline: string;
  status: string;
  createdAt: string;
  items: RfqItemView[];
  invitations: RfqInvitationView[];
}

export interface QuotationItemView {
  id: string;
  rfqItemId: string;
  description: string;
  uomCode: string;
  productVariantId: string | null;
  unitPrice: number;
  taxRate: number;
  quotedQty: number;
  lineTotal: number;
  remarks: string | null;
}

export interface QuotationView {
  id: string;
  rfqId: string;
  rfqNumber: string;
  rfqTitle: string;
  supplierProfileId: string;
  supplierLegalName: string;
  quoteNumber: string;
  validUntil: string;
  leadTimeDays: number;
  subtotalAmount: number;
  taxAmount: number;
  shippingAmount: number;
  totalAmount: number;
  status: string;
  submittedAt: string;
  items: QuotationItemView[];
  availableStockQty?: number;
  fulfilmentScore?: number;
  weightedScore?: number;
  recommendationTag?: string;
}

export interface PoItemView {
  id: string;
  boqItemId: string | null;
  productVariantId: string | null;
  description: string;
  uomCode: string;
  orderedQty: number;
  receivedQty: number;
  rejectedQty: number;
  unitPrice: number;
  taxRate: number;
  lineTotal: number;
}

export interface PurchaseOrderView {
  id: string;
  organizationId: string;
  projectId: string;
  projectName: string;
  quotationId: string | null;
  supplierProfileId: string;
  supplierLegalName: string;
  poNumber: string;
  revisionNumber: number;
  approvalRequestId: string | null;
  approvalStatus: string | null;
  status: string;
  subtotalAmount: number;
  taxAmount: number;
  shippingAmount: number;
  totalAmount: number;
  issuedAt: string | null;
  createdAt: string;
  items: PoItemView[];
}

export interface ApprovalStepView {
  id: string;
  stepOrder: number;
  approverUserId: string | null;
  delegatedFromUserId: string | null;
  decision: string;
  comments: string | null;
  decidedAt: string | null;
}

export interface ApprovalRequestView {
  id: string;
  resourceType: string;
  resourceId: string;
  amount: number;
  status: string;
  createdAt: string;
  decidedAt: string | null;
  steps: ApprovalStepView[];
}

export interface DeliveryItemView {
  id: string;
  purchaseOrderItemId: string;
  description: string;
  uomCode: string;
  deliveredQty: number;
  acceptedQty: number;
  rejectedQty: number;
  rejectionReason: string | null;
}

export interface InspectionView {
  id: string;
  inspectorUserId: string;
  status: string;
  notes: string | null;
  inspectedAt: string;
}

export interface DeliveryView {
  id: string;
  purchaseOrderId: string;
  poNumber: string;
  deliveryNoteNumber: string;
  receivedAt: string;
  status: string;
  items: DeliveryItemView[];
  inspection: InspectionView | null;
}

export interface SupplierInvoiceView {
  id: string;
  purchaseOrderId: string;
  poNumber: string;
  supplierProfileId: string;
  supplierLegalName: string;
  invoiceNumber: string;
  invoiceDate: string;
  subtotalAmount: number;
  taxAmount: number;
  totalAmount: number;
  reconciliationStatus: string;
  reconciliationNotes: string | null;
  fileId: string | null;
  createdAt: string;
}
