import type { NextConfig } from "next";

const nextConfig: NextConfig = {
  output: "standalone",
  basePath: process.env.NEXT_PUBLIC_BASE_PATH ?? "",
  poweredByHeader: false,
  agentRules: false,
};

export default nextConfig;
