import type { MetadataRoute } from "next";

export default function robots(): MetadataRoute.Robots {
  return {
    rules: [
      {
        userAgent: "*",
        allow: [
          "/",
          "/explore-homes",
          "/build-your-home",
          "/properties",
          "/construction-services",
          "/materials",
          "/home-loans",
          "/business-network",
          "/contact"
        ],
        disallow: ["/app/", "/admin/", "/portal/", "/supplier/"]
      }
    ]
  };
}
