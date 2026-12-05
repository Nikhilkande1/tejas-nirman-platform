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
  title: {
    default: "Tejas Nirman | Build. Buy. Design. Finance. All in One Place.",
    template: "%s | Tejas Nirman"
  },
  description:
    "India's Integrated Home, Construction & Property Marketplace. Discover 20 architectural styles, customize 3D house designs, compare Hyderabad properties, source materials, and explore home loans.",
  openGraph: {
    title: "Tejas Nirman — India's Integrated Home, Construction & Property Marketplace",
    description:
      "From Dream Home to Reality — Everything Under One Roof. Explore homes, 3D parametric builder, verified construction materials, builders, and home finance.",
    type: "website",
    locale: "en_IN",
    siteName: "Tejas Nirman",
    images: [
      {
        url: "/images/hero/hero-luxury-residence.jpg",
        width: 1280,
        height: 720,
        alt: "Tejas Nirman Contemporary Luxury Residence"
      }
    ]
  }
};

export default function RootLayout({ children }: { children: React.ReactNode }) {
  return (
    <html lang="en" className={`${inter.variable} ${manrope.variable}`}>
      <body className="min-h-screen bg-[#FAF7F0] text-[#21281D]">
        <Providers>{children}</Providers>
      </body>
    </html>
  );
}
