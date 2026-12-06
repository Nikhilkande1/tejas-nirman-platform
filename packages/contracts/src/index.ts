import { z } from "zod";

export const OrgTypes = [
  "BUILDER_DEVELOPER",
  "CONTRACTOR",
  "ARCHITECT_FIRM",
  "SUPPLIER",
  "ENTERPRISE_BUYER",
  "FINANCE_PARTNER",
  "MANUFACTURER",
  "MATERIAL_DEALER",
  "DISTRIBUTOR",
  "CONSTRUCTION_SERVICE",
  "INTERIOR_DESIGNER",
  "STRUCTURAL_ENGINEER",
  "PROPERTY_DEVELOPER"
] as const;

export type OrgType = (typeof OrgTypes)[number];

export const UnitSystems = ["METRIC_MM", "METRIC_M", "IMPERIAL_FT_IN"] as const;
export type UnitSystem = (typeof UnitSystems)[number];

export const ErrorCodes = {
  VALIDATION_FAILED: "VALIDATION_FAILED",
  AUTHENTICATION_REQUIRED: "AUTHENTICATION_REQUIRED",
  INVALID_CREDENTIALS: "INVALID_CREDENTIALS",
  TENANT_ACCESS_DENIED: "TENANT_ACCESS_DENIED",
  PERMISSION_DENIED: "PERMISSION_DENIED",
  RESOURCE_NOT_FOUND: "RESOURCE_NOT_FOUND",
  RESOURCE_CONFLICT: "RESOURCE_CONFLICT",
  CONFLICT_OPTIMISTIC_LOCK: "CONFLICT_OPTIMISTIC_LOCK",
  RATE_LIMIT_EXCEEDED: "RATE_LIMIT_EXCEEDED",
  TOKEN_INVALID_OR_EXPIRED: "TOKEN_INVALID_OR_EXPIRED",
  SUPPLIER_NOT_APPROVED: "SUPPLIER_NOT_APPROVED",
  PO_APPROVAL_REQUIRED: "PO_APPROVAL_REQUIRED",
  INVALID_WORKFLOW_STATE: "INVALID_WORKFLOW_STATE",
  INVALID_FILE_UPLOAD: "INVALID_FILE_UPLOAD",
  INTERNAL_ERROR: "INTERNAL_ERROR"
} as const;

export type ErrorCode = (typeof ErrorCodes)[keyof typeof ErrorCodes];

export interface ApiFieldError {
  field: string;
  message: string;
}

export interface ApiError {
  code: string;
  message: string;
  fieldErrors?: ApiFieldError[];
}

export interface PageMeta {
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
}

export interface ApiEnvelope<T> {
  success: boolean;
  data: T | null;
  meta: PageMeta | null;
  error: ApiError | null;
  traceId: string | null;
}

export interface CitySummary {
  id: string;
  name: string;
  stateCode: string;
  countryCode: string;
  isPilot: boolean;
}

export interface OrganizationMembershipSummary {
  organizationId: string;
  organizationName: string;
  organizationSlug: string;
  orgType: OrgType;
  roleCode: string;
  roleName: string;
  permissions: string[];
}

export interface AuthUserSummary {
  id: string;
  email: string;
  fullName: string;
  phone: string | null;
  preferredUnitSystem: UnitSystem;
  preferredLocale: string;
  activeOrganizationId: string | null;
  activeOrganization: OrganizationMembershipSummary | null;
  organizations: OrganizationMembershipSummary[];
  platformRoles?: string[];
}

export interface SessionSummary {
  id: string;
  ipAddress: string | null;
  userAgent: string | null;
  createdAt: string;
  expiresAt: string;
  current: boolean;
}

export interface OrganizationSummary {
  id: string;
  name: string;
  slug: string;
  orgType: OrgType;
  gstin: string | null;
  pan: string | null;
  status: string;
  primaryCityId: string;
  primaryCityName: string;
  version: number;
  createdAt: string;
}

export interface OrganizationBranchSummary {
  id: string;
  name: string;
  cityId: string;
  cityName: string;
  addressLine1: string;
  addressLine2: string | null;
  pincode: string;
  isHeadquarters: boolean;
}

export interface TeamMemberItem {
  userId: string;
  fullName: string;
  email: string;
  roleCode: string;
}

export interface OrganizationTeamSummary {
  id: string;
  name: string;
  description: string | null;
  memberCount: number;
  members: TeamMemberItem[];
  createdAt: string;
}

export interface OrganizationMemberSummary {
  membershipId: string;
  userId: string;
  fullName: string;
  email: string;
  phone: string | null;
  roleId: string;
  roleCode: string;
  roleName: string;
  status: string;
  joinedAt: string;
}

export interface OrganizationInvitationSummary {
  id: string;
  email: string;
  roleId: string;
  roleCode: string;
  roleName: string;
  status: string;
  invitedByName: string;
  expiresAt: string;
  createdAt: string;
  previewToken?: string | null;
}

export interface PermissionSummary {
  id: string;
  code: string;
  module: string;
  description: string;
}

export interface RoleSummary {
  id: string;
  scope: string;
  code: string;
  name: string;
  description: string | null;
  isSystem: boolean;
  permissions: string[];
}

export interface AuditEventSummary {
  id: string;
  organizationId: string | null;
  actorUserId: string | null;
  actorEmail: string | null;
  action: string;
  resourceType: string;
  resourceId: string | null;
  ipAddress: string | null;
  traceId: string | null;
  createdAt: string;
  metadataJson: string | null;
}

export interface EnterpriseDashboardSummary {
  organizationId: string;
  organizationName: string;
  memberCount: number;
  pendingInvitationCount: number;
  teamCount: number;
  branchCount: number;
  recentAuditEvents: AuditEventSummary[];
}

// Zod Validation Schemas
export const registerSchema = z.object({
  fullName: z.string().trim().min(2, "Full name must be at least 2 characters").max(120),
  email: z.string().trim().email("Enter a valid work email address"),
  phone: z
    .string()
    .trim()
    .regex(/^(\+91)?[6-9]\d{9}$/, "Enter a valid 10-digit Indian mobile number")
    .optional()
    .or(z.literal("")),
  password: z
    .string()
    .min(10, "Password must be at least 10 characters")
    .max(128)
    .regex(/[A-Z]/, "Include at least one uppercase letter")
    .regex(/[a-z]/, "Include at least one lowercase letter")
    .regex(/\d/, "Include at least one digit")
});

export const loginSchema = z.object({
  email: z.string().trim().email("Enter a valid email address"),
  password: z.string().min(1, "Password is required")
});

export const forgotPasswordSchema = z.object({
  email: z.string().trim().email("Enter a valid email address")
});

export const resetPasswordSchema = z.object({
  token: z.string().trim().min(16, "Invalid reset token"),
  newPassword: z
    .string()
    .min(10, "Password must be at least 10 characters")
    .max(128)
    .regex(/[A-Z]/, "Include at least one uppercase letter")
    .regex(/[a-z]/, "Include at least one lowercase letter")
    .regex(/\d/, "Include at least one digit")
});

export const updateProfileSchema = z.object({
  fullName: z.string().trim().min(2, "Full name is required").max(120),
  phone: z
    .string()
    .trim()
    .regex(/^(\+91)?[6-9]\d{9}$/, "Enter a valid Indian mobile number")
    .optional()
    .or(z.literal("")),
  preferredUnitSystem: z.enum(UnitSystems)
});

export const createOrganizationSchema = z.object({
  name: z.string().trim().min(2, "Organization name must be at least 2 characters").max(160),
  orgType: z.enum(OrgTypes),
  primaryCityId: z.string().uuid("Select a primary operating city"),
  gstin: z
    .string()
    .trim()
    .toUpperCase()
    .regex(/^[0-9]{2}[A-Z]{5}[0-9]{4}[A-Z]{1}[1-9A-Z]{1}Z[0-9A-Z]{1}$/, "Enter a valid 15-character GSTIN")
    .optional()
    .or(z.literal("")),
  pan: z
    .string()
    .trim()
    .toUpperCase()
    .regex(/^[A-Z]{5}[0-9]{4}[A-Z]{1}$/, "Enter a valid 10-character PAN")
    .optional()
    .or(z.literal("")),
  hqBranchName: z.string().trim().min(2, "Headquarters branch name is required").max(120),
  addressLine1: z.string().trim().min(4, "Address line 1 is required").max(200),
  addressLine2: z.string().trim().max(200).optional().or(z.literal("")),
  pincode: z.string().trim().regex(/^[1-9][0-9]{5}$/, "Enter a valid 6-digit Indian pincode")
});

export const updateOrganizationSchema = z.object({
  name: z.string().trim().min(2, "Organization name must be at least 2 characters").max(160),
  orgType: z.enum(OrgTypes),
  primaryCityId: z.string().uuid("Select a valid city"),
  gstin: z
    .string()
    .trim()
    .toUpperCase()
    .regex(/^[0-9]{2}[A-Z]{5}[0-9]{4}[A-Z]{1}[1-9A-Z]{1}Z[0-9A-Z]{1}$/, "Enter a valid 15-character GSTIN")
    .optional()
    .or(z.literal("")),
  pan: z
    .string()
    .trim()
    .toUpperCase()
    .regex(/^[A-Z]{5}[0-9]{4}[A-Z]{1}$/, "Enter a valid 10-character PAN")
    .optional()
    .or(z.literal("")),
  version: z.number().int().nonnegative()
});

export const createBranchSchema = z.object({
  name: z.string().trim().min(2, "Branch name is required").max(120),
  cityId: z.string().uuid("Select a city"),
  addressLine1: z.string().trim().min(4, "Address line 1 is required").max(200),
  addressLine2: z.string().trim().max(200).optional().or(z.literal("")),
  pincode: z.string().trim().regex(/^[1-9][0-9]{5}$/, "Enter a valid 6-digit Indian pincode"),
  isHeadquarters: z.boolean()
});

export const createTeamSchema = z.object({
  name: z.string().trim().min(2, "Team name is required").max(120),
  description: z.string().trim().max(300).optional().or(z.literal(""))
});

export const inviteMemberSchema = z.object({
  email: z.string().trim().email("Enter a valid invitee email"),
  roleId: z.string().uuid("Select a role")
});

export * from "./procurement";
export * from "./design";
export * from "./enquiry";
export * from "./project-control";
export * from "./marketplace";
export * from "./payment";
export * from "./calculation";
export * from "./services";
export * from "./execution";

export const createRoleSchema = z.object({
  code: z
    .string()
    .trim()
    .toUpperCase()
    .regex(/^[A-Z][A-Z0-9_]{2,40}$/, "Use uppercase letters, numbers, and underscores (3-41 chars)"),
  name: z.string().trim().min(2, "Role name is required").max(80),
  description: z.string().trim().max(250).optional().or(z.literal("")),
  permissionCodes: z.array(z.string()).min(1, "Select at least one permission")
});
