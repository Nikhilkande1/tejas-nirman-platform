export type PaymentGatewayMode = "UNCONFIGURED" | "HMAC_SANDBOX" | "RAZORPAY";

export type PaymentOrderStatus =
  | "CREATED"
  | "PENDING"
  | "SUCCEEDED"
  | "FAILED"
  | "REFUNDED"
  | "GATEWAY_UNAVAILABLE";

export interface PaymentGatewayStatusView {
  gatewayMode: PaymentGatewayMode;
  liveGatewayConfigured: boolean;
  webhookSigningConfigured: boolean;
  notice: string;
}

export interface PaymentTransactionView {
  id: string;
  paymentOrderId: string;
  eventType: string;
  providerEventId: string;
  status: string;
  amountInr: number;
  signatureVerified: boolean;
  payloadSummary: string | null;
  createdAt: string;
}

export interface PaymentOrderView {
  id: string;
  orderReference: string;
  organizationId: string;
  projectId: string | null;
  projectCode: string | null;
  invoiceId: string | null;
  invoiceNumber: string | null;
  customerUserId: string | null;
  gatewayMode: PaymentGatewayMode;
  gatewayOrderId: string | null;
  currency: string;
  amountInr: number;
  status: PaymentOrderStatus;
  idempotencyKey: string;
  purpose: string;
  failureReason: string | null;
  createdAt: string;
  updatedAt: string;
  transactions: PaymentTransactionView[];
}

export interface CreatePaymentOrderRequest {
  projectId?: string;
  invoiceId?: string;
  amountInr?: number;
  idempotencyKey: string;
  purpose: string;
}

export interface CustomerProjectProgressView {
  id: string;
  organizationId: string;
  builderOrganizationName: string;
  code: string;
  name: string;
  cityId: string;
  cityName: string;
  siteAddress: string;
  status: string;
  totalBudget: number;
  actualSpend: number;
  committedPoSpend: number;
  purchaseOrderCount: number;
  deliveredOrderCount: number;
  sourceEnquiryId: string | null;
  createdAt: string;
  updatedAt: string;
}
