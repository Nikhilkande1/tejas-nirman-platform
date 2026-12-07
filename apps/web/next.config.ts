import type { NextConfig } from "next";

const apiOrigin = process.env.TN_API_INTERNAL_URL || (process.env.VERCEL === "1" ? "" : "http://127.0.0.1:8080");

const nextConfig: NextConfig = {
  transpilePackages: ["@tejas-nirman/ui", "@tejas-nirman/contracts", "@tejas-nirman/design-engine"],
  async rewrites() {
    if (!apiOrigin) {
      return [];
    }
    return [
      {
        source: "/api/v1/:path*",
        destination: `${apiOrigin}/api/v1/:path*`
      }
    ];
  }
};

export default nextConfig;
