import React from "react";
import { beforeEach, describe, expect, it, vi } from "vitest";
import { fireEvent, render, screen } from "@testing-library/react";
import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import { HomePageClient } from "@/components/public/HomePageClient";
import { TejasNirmanLogo } from "@/components/brand/TejasNirmanLogo";
import { AuthProvider } from "@/lib/auth-provider";

const pushMock = vi.fn();

vi.mock("next/navigation", () => ({
  useRouter: () => ({ push: pushMock, replace: vi.fn() }),
  usePathname: () => "/",
  useSearchParams: () => new URLSearchParams()
}));

function renderHome() {
  const client = new QueryClient({ defaultOptions: { queries: { retry: false } } });
  return render(
    <QueryClientProvider client={client}>
      <AuthProvider>
        <HomePageClient />
      </AuthProvider>
    </QueryClientProvider>
  );
}

describe("Tejas Nirman Phase 1 Brand Identity & Marketplace Homepage", () => {
  beforeEach(() => {
    vi.restoreAllMocks();
    pushMock.mockReset();
    vi.stubGlobal(
      "fetch",
      vi.fn(async () => new Response(JSON.stringify({ success: false }), { status: 401 }))
    );
  });

  it("renders all brand logo variants and themes cleanly", () => {
    const { container } = render(
      <div>
        <TejasNirmanLogo variant="full" theme="light" />
        <TejasNirmanLogo variant="horizontal" theme="dark" />
        <TejasNirmanLogo variant="compact" theme="light" />
        <TejasNirmanLogo variant="footer" theme="dark" />
      </div>
    );
    const images = container.querySelectorAll("img");
    expect(images.length).toBe(4);
    images.forEach((img) => {
      expect(img).toHaveAttribute("src", "/images/brand/tejas-nirman-logo.jpg");
    });
    expect(screen.getAllByText(/Tejas/i).length).toBeGreaterThanOrEqual(2);
  });

  it("renders homepage hero, interactive search routing, and cost estimator", () => {
    renderHome();

    expect(screen.getByRole("heading", { name: /Your Dream Home Starts Here\./i })).toBeInTheDocument();
    expect(screen.getByText(/Find a home that matches your lifestyle\./i)).toBeInTheDocument();
    expect(screen.getByText(/From your first floor plan to the final finishing touch/i)).toBeInTheDocument();

    // Test Cost Estimator package toggle updates total estimate
    fireEvent.click(screen.getByRole("button", { name: "LUXURY" }));
    expect(screen.getByText(/Indicative Total \(@ ₹3,250\/sq ft\)/i)).toBeInTheDocument();

    // Test Hero Search submission routes to selected discovery route
    fireEvent.change(screen.getByLabelText(/Location/i), { target: { value: "Kokapet" } });
    fireEvent.change(screen.getByLabelText(/^Requirement$/i), { target: { value: "properties" } });
    fireEvent.click(screen.getByRole("button", { name: /Explore Homes/i }));

    expect(pushMock).toHaveBeenCalledWith(expect.stringContaining("/properties?location=Kokapet"));
  });
});
