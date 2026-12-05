import type { MetadataRoute } from "next";

export default function sitemap(): MetadataRoute.Sitemap {
  const base = process.env.NEXT_PUBLIC_SITE_URL || "http://localhost:3000";
  const routes = [
    "/",
    "/explore-homes",
    "/build-your-home",
    "/properties",
    "/construction-services",
    "/materials",
    "/home-loans",
    "/business-network",
    "/contact",
    "/login",
    "/register"
  ];
  return routes.map((route) => ({
    url: `${base}${route}`,
    lastModified: new Date(),
    changeFrequency: "weekly",
    priority: route === "/" ? 1 : 0.8
  }));
}
