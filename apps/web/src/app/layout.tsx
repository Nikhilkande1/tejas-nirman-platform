import type { Metadata } from "next";
import { Inter, Manrope } from "next/font/google";
import "./globals.css";
import { Providers } from "@/components/Providers";

const inter = Inter({
  subsets: ["latin"],
  variable: "--font-inter",
  display: "swap"
});

const manrope = Manrope({
  subsets: ["latin"],
  variable: "--font-manrope",
  display: "swap"
});

export const metadata: Metadata = {
  title: "Tejas Nirman | Enterprise Construction, Procurement & 3D Platform",
  description:
    "Multi-tenant B2B construction procurement, project execution, supplier verification, and parametric 3D house design platform — Hyderabad pilot & pan-India architecture."
};

export default function RootLayout({ children }: { children: React.ReactNode }) {
  return (
    <html lang="en" className={`${inter.variable} ${manrope.variable}`}>
      <body className="min-h-screen bg-[#F8FAFC] text-[#172033]">
        <Providers>{children}</Providers>
      </body>
    </html>
  );
}
