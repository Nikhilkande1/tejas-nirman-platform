"use client";

import React from "react";

export type LogoVariant = "full" | "horizontal" | "compact" | "footer";
export type LogoTheme = "light" | "dark";

export const BRAND_LOGO_SRC = "/images/brand/tejas-nirman-logo.jpg";

interface TejasNirmanLogoProps {
  variant?: LogoVariant;
  theme?: LogoTheme;
  className?: string;
}

/**
 * Official Tejas Nirman emblem framed in a luminous ice-frosted glass medallion.
 */
export function TejasNirmanMark({
  theme = "light",
  size = 44
}: {
  theme?: LogoTheme;
  size?: number;
}) {
  const isDark = theme === "dark";
  const width = Math.round(size * 1.48);

  return (
    <span
      className={`inline-flex shrink-0 items-center justify-center overflow-hidden rounded-xl border backdrop-blur-md transition-all ${
        isDark
          ? "border-white/30 bg-white/95 shadow-[0_10px_26px_-8px_rgba(0,0,0,0.5)]"
          : "border-white/90 bg-white/85 shadow-[0_8px_22px_-8px_rgba(72,92,150,0.28)]"
      }`}
      style={{ width, height: size }}
    >
      {/* eslint-disable-next-line @next/next/no-img-element */}
      <img
        src={BRAND_LOGO_SRC}
        alt="Tejas Nirman — Construct, Build, Manage, Grow"
        className="h-full w-full object-contain object-center"
      />
    </span>
  );
}

export function TejasNirmanLogo({
  variant = "horizontal",
  theme = "light",
  className = ""
}: TejasNirmanLogoProps) {
  const isDark = theme === "dark";
  const primaryText = isDark ? "text-[#F4F7FE]" : "text-[#1E2433]";
  const accentText = isDark ? "text-[#9AB2FF]" : "text-[#5D7CE6]";
  const subText = isDark ? "text-[#C5D1EE]/85" : "text-[#636E85]";

  if (variant === "compact") {
    return (
      <span className={`inline-flex items-center ${className}`}>
        <TejasNirmanMark theme={theme} size={38} />
      </span>
    );
  }

  if (variant === "full") {
    return (
      <div className={`inline-flex flex-col items-start gap-2.5 ${className}`}>
        <div
          className={`overflow-hidden rounded-2xl border p-1.5 backdrop-blur-xl ${
            isDark
              ? "border-white/35 bg-white/95 shadow-[0_16px_38px_-12px_rgba(0,0,0,0.55)]"
              : "border-white/90 bg-white/85 shadow-[0_16px_38px_-14px_rgba(72,92,150,0.28)]"
          }`}
        >
          {/* eslint-disable-next-line @next/next/no-img-element */}
          <img
            src={BRAND_LOGO_SRC}
            alt="Tejas Nirman Official Brand Logo — Construct, Build, Manage, Grow"
            className="h-24 w-auto sm:h-28 rounded-xl object-contain"
          />
        </div>
      </div>
    );
  }

  if (variant === "footer") {
    return (
      <div className={`space-y-3.5 ${className}`}>
        <div className="inline-flex items-center gap-3.5 rounded-2xl border border-white/20 bg-white/10 p-2 pr-4 backdrop-blur-xl">
          <div className="overflow-hidden rounded-xl border border-white/80 bg-white p-1 shadow-sm">
            {/* eslint-disable-next-line @next/next/no-img-element */}
            <img
              src={BRAND_LOGO_SRC}
              alt="Tejas Nirman Official Brand Logo"
              className="h-14 w-auto rounded-lg object-contain"
            />
          </div>
          <div>
            <div className="font-display text-lg font-bold tracking-tight text-white">
              Tejas <span className="text-[#9AB2FF]">Nirman</span>
            </div>
            <div className="text-[11px] font-semibold uppercase tracking-[0.18em] text-[#A8BEFF]">
              Construct · Build · Manage · Grow
            </div>
          </div>
        </div>
        <p className={`text-sm max-w-sm leading-relaxed ${subText}`}>
          From Dream Home to Reality — Everything Under One Roof.
        </p>
      </div>
    );
  }

  return (
    <div className={`inline-flex items-center gap-2.5 ${className}`}>
      <TejasNirmanMark theme={theme} size={42} />
      <div className="leading-none">
        <div className="font-display text-base sm:text-lg font-bold tracking-tight">
          <span className={primaryText}>Tejas</span>{" "}
          <span className={accentText}>Nirman</span>
        </div>
        <div
          className={`hidden sm:block text-[9.5px] font-semibold tracking-[0.16em] uppercase mt-1 ${subText}`}
        >
          Construct · Build · Manage · Grow
        </div>
      </div>
    </div>
  );
}
