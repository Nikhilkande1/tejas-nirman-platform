export interface EnquiryView {
  id: string;
  referenceCode: string;
  fullName: string;
  companyName: string | null;
  email: string;
  phone: string;
  cityName: string;
  enquiryType: string;
  plotSizeSqft: string | null;
  budgetRange: string | null;
  requirementsText: string;
  preferredContactWindow: string | null;
  status: string;
  followUpNotes: string | null;
  assignedOrganizationId: string | null;
  linkedProjectId: string | null;
  createdAt: string;
  updatedAt: string;
}

export interface CreateEnquiryRequest {
  fullName: string;
  companyName?: string;
  email: string;
  phone: string;
  cityName: string;
  enquiryType: string;
  plotSizeSqft?: string;
  budgetRange?: string;
  requirementsText: string;
  preferredContactWindow?: string;
  targetOrganizationId?: string;
}

export interface UpdateEnquiryStatusRequest {
  status: "NEW" | "IN_PROGRESS" | "CONTACTED" | "CLOSED";
  followUpNotes?: string;
}

export interface AcceptEnquiryAsProjectRequest {
  cityId: string;
  projectCode: string;
  projectName: string;
  siteAddress: string;
  totalBudget: number;
}
