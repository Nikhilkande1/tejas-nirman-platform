import { describe, expect, it } from "vitest";
import { render, screen } from "@testing-library/react";
import { Alert, Button, EmptyState } from "./components";

describe("@tejas-nirman/ui primitives", () => {
  it("renders accessible loading button state", () => {
    render(<Button loading>Saving</Button>);
    const btn = screen.getByRole("button", { name: "Saving" });
    expect(btn).toBeDisabled();
    expect(btn).toHaveAttribute("aria-busy", "true");
  });

  it("renders alert with role=alert for error tone", () => {
    render(<Alert tone="error" title="Access Denied">Tenant mismatch</Alert>);
    expect(screen.getByRole("alert")).toHaveTextContent("Tenant mismatch");
  });

  it("renders empty state title and description", () => {
    render(<EmptyState title="No teams yet" description="Create your first engineering team." />);
    expect(screen.getByText("No teams yet")).toBeInTheDocument();
  });
});
