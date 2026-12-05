import React from "react";
import { describe, expect, it, vi, beforeEach } from "vitest";
import { fireEvent, render, screen, waitFor } from "@testing-library/react";
import { EnquiryAndContactSection } from "@/components/EnquiryAndContactSection";

describe("Tejas Nirman Requirements, Enquiries & Contact Details", () => {
  beforeEach(() => {
    vi.restoreAllMocks();
  });

  it("displays Hyderabad contact details and submits requirements enquiry to real public API", async () => {
    const fetchMock = vi.spyOn(globalThis, "fetch").mockResolvedValue({
      ok: true,
      status: 201,
      json: async () => ({
        success: true,
        data: {
          id: "enq-id-1",
          referenceCode: "ENQ-HYD999",
          fullName: "Ravi Teja",
          companyName: "Banjara Estates",
          email: "ravi@banjaraestates.in",
          phone: "9849012345",
          cityName: "Hyderabad",
          enquiryType: "B2B_PROCUREMENT",
          plotSizeSqft: "4000 sq ft",
          budgetRange: "INR 2 Cr",
          requirementsText: "Bulk AAC blocks and cement supply for 4 villas in Tellapur.",
          preferredContactWindow: "10:00 AM - 1:00 PM IST",
          status: "NEW",
          followUpNotes: null,
          createdAt: "2026-12-04T15:00:00Z",
          updatedAt: "2026-12-04T15:00:00Z"
        },
        meta: null,
        error: null,
        traceId: null
      })
    } as Response);

    render(<EnquiryAndContactSection />);

    // Contact details visible
    expect(screen.getByText(/Road No 12, Banjara Hills/i)).toBeInTheDocument();
    expect(screen.getByText(/procurement@tejasnirman\.in/i)).toBeInTheDocument();
    expect(screen.getByText(/\+91 40 4890 2200/i)).toBeInTheDocument();

    fireEvent.change(screen.getByLabelText(/Full Name/i), { target: { value: "Ravi Teja" } });
    fireEvent.change(screen.getByLabelText(/Work Email/i), { target: { value: "ravi@banjaraestates.in" } });
    fireEvent.change(screen.getByLabelText(/Mobile Number/i), { target: { value: "9849012345" } });
    fireEvent.change(screen.getByLabelText(/Detailed Requirements/i), {
      target: { value: "Bulk AAC blocks and cement supply for 4 villas in Tellapur." }
    });

    fireEvent.click(screen.getByRole("button", { name: /Submit Requirement & Enquiry/i }));

    await waitFor(() => {
      expect(fetchMock).toHaveBeenCalledWith(
        "/api/v1/public/enquiries",
        expect.objectContaining({ method: "POST" })
      );
    });

    expect(await screen.findByText(/ENQ-HYD999/i)).toBeInTheDocument();
  });
});
