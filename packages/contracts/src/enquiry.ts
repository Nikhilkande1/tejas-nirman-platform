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
}

export interface UpdateEnquiryStatusRequest {
  status: "NEW" | "IN_PROGRESS" | "CONTACTED" | "CLOSED";
  followUpNotes?: string;
}
