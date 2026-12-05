import React from "react";
import { HomePageClient } from "@/components/public/HomePageClient";

export default function HomePage() {
  const jsonLd = {
    "@context": "https://schema.org",
    "@type": "Organization",
    name: "Tejas Nirman",
    description: "India's Integrated Home, Construction & Property Marketplace",
    address: {
      "@type": "PostalAddress",
      streetAddress: "Plot 19, Road No 12, Banjara Hills",
      addressLocality: "Hyderabad",
      addressRegion: "Telangana",
      postalCode: "500034",
      addressCountry: "IN"
    }
  };

  return (
    <>
      <script
        type="application/ld+json"
        dangerouslySetInnerHTML={{ __html: JSON.stringify(jsonLd) }}
      />
      <HomePageClient />
    </>
  );
}
