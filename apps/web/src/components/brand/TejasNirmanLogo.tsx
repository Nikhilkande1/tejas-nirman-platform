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
 * Brand crest wrapper showcasing the official Tejas Nirman emblem artwork
 * framed inside a frosted warm-alabaster & heritage-gold glass medallion.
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
      className={`inline-flex shrink-0 items-center justify-center overflow-hidden rounded-xl border transition-all ${
        isDark
          ? "border-[#D4A13E]/55 bg-[#FAF8F2]/95 shadow-[0_8px_22px_-6px_rgba(0,0,0,0.45)]"
          : "border-[#D4A13E]/45 bg-[#FAF8F2]/92 shadow-[0_6px_18px_-8px_rgba(37,55,25,0.28)]"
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
  const oliveText = isDark ? "text-[#FAF7F0]" : "text-[#3F5928]";
  const terracottaText = isDark ? "text-[#F2C38B]" : "text-[#B8542D]";
  const subText = isDark ? "text-[#EDE6D6]/85" : "text-[#5C6556]";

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
          className={`overflow-hidden rounded-2xl border p-1.5 backdrop-blur-md ${
            isDark
              ? "border-[#D4A13E]/55 bg-[#FAF8F2]/95 shadow-[0_14px_34px_-12px_rgba(0,0,0,0.5)]"
              : "border-[#D4A13E]/45 bg-[#FAF8F2]/92 shadow-[0_14px_34px_-14px_rgba(63,89,40,0.22)]"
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
        <div className="inline-flex items-center gap-3.5 rounded-2xl border border-[#D4A13E]/45 bg-white/10 p-2 pr-4 backdrop-blur-md">
          <div className="overflow-hidden rounded-xl border border-[#D4A13E]/50 bg-[#FAF8F2] p-1 shadow-sm">
            {/* eslint-disable-next-line @next/next/no-img-element */}
            <img
              src={BRAND_LOGO_SRC}
              alt="Tejas Nirman Official Brand Logo"
              className="h-14 w-auto rounded-lg object-contain"
            />
          </div>
          <div>
            <div className="font-display text-lg font-bold tracking-tight text-[#FAF7F0]">
              Tejas <span className="text-[#E89B6C]">Nirman</span>
            </div>
            <div className="text-[11px] font-semibold uppercase tracking-[0.18em] text-[#D4A13E]">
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

  // Horizontal header logo combining official emblem crest + serif-inspired dual-tone wordmark
  return (
    <div className={`inline-flex items-center gap-2.5 ${className}`}>
      <TejasNirmanMark theme={theme} size={42} />
      <div className="leading-none">
        <div className="font-display text-base sm:text-lg font-bold tracking-tight">
          <span className={oliveText}>Tejas</span>{" "}
          <span className={terracottaText}>Nirman</span>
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
