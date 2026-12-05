"use client";

import React from "react";

export type LogoVariant = "full" | "horizontal" | "compact" | "footer";
export type LogoTheme = "light" | "dark";

interface TejasNirmanLogoProps {
  variant?: LogoVariant;
  theme?: LogoTheme;
  className?: string;
}

/**
 * Original scalable brand identity for Tejas Nirman:
 * Combines a modern house silhouette, cantilevered roofline,
 * construction column geometry, and 3-node ecosystem network symbol.
 */
export function TejasNirmanMark({
  theme = "light",
  size = 40
}: {
  theme?: LogoTheme;
  size?: number;
}) {
  const isDark = theme === "dark";
  const tileBg = isDark ? "#174C3C" : "#10372D";
  const strokePrimary = isDark ? "#F8F7F2" : "#FFFFFF";
  const accentGold = "#C49A50";
  const softFill = isDark ? "rgba(248,247,242,0.12)" : "rgba(248,247,242,0.10)";

  return (
    <svg
      width={size}
      height={size}
      viewBox="0 0 64 64"
      fill="none"
      xmlns="http://www.w3.org/2000/svg"
      role="img"
      aria-label="Tejas Nirman architectural emblem"
      className="shrink-0"
    >
      <rect x="2" y="2" width="60" height="60" rx="16" fill={tileBg} />
      <rect
        x="2.75"
        y="2.75"
        width="58.5"
        height="58.5"
        rx="15.25"
        stroke={accentGold}
        strokeOpacity="0.45"
        strokeWidth="1.5"
      />
      {/* House architectural volume fill */}
      <path
        d="M15 31L32 16L49 31V49H15V31Z"
        fill={softFill}
      />
      {/* Cantilevered architectural roofline */}
      <path
        d="M10 31.5L32 13L54 31.5"
        stroke={accentGold}
        strokeWidth="3.2"
        strokeLinecap="round"
        strokeLinejoin="round"
      />
      {/* Structural outer walls & base */}
      <path
        d="M17 28V48.5H47V28"
        stroke={strokePrimary}
        strokeWidth="2.6"
        strokeLinecap="round"
        strokeLinejoin="round"
      />
      {/* Construction structural grid / column */}
      <path
        d="M32 21V48.5M23.5 48.5V35H40.5V48.5"
        stroke={strokePrimary}
        strokeOpacity="0.85"
        strokeWidth="2"
        strokeLinecap="round"
        strokeLinejoin="round"
      />
      {/* Network nodes representing connected Home · Build · Finance ecosystem */}
      <path
        d="M23.5 35L32 27.5L40.5 35"
        stroke={accentGold}
        strokeWidth="1.8"
        strokeLinecap="round"
      />
      <circle cx="32" cy="27.5" r="2.7" fill={accentGold} />
      <circle cx="23.5" cy="35" r="2.2" fill={strokePrimary} />
      <circle cx="40.5" cy="35" r="2.2" fill={strokePrimary} />
    </svg>
  );
}

export function TejasNirmanLogo({
  variant = "horizontal",
  theme = "light",
  className = ""
}: TejasNirmanLogoProps) {
  const isDark = theme === "dark";
  const primaryText = isDark ? "text-[#F8F7F2]" : "text-[#10372D]";
  const subText = isDark ? "text-[#EDE7DA]/80" : "text-[#5C6662]";
  const goldText = "text-[#C49A50]";

  if (variant === "compact") {
    return (
      <span className={`inline-flex items-center ${className}`}>
        <TejasNirmanMark theme={theme} size={36} />
      </span>
    );
  }

  if (variant === "full") {
    return (
      <div className={`inline-flex flex-col items-start gap-2.5 ${className}`}>
        <div className="flex items-center gap-3">
          <TejasNirmanMark theme={theme} size={46} />
          <div>
            <div className={`font-display text-xl font-bold tracking-tight ${primaryText}`}>
              TEJAS <span className={goldText}>NIRMAN</span>
            </div>
            <div className={`text-[11px] font-semibold uppercase tracking-[0.2em] ${subText}`}>
              Home · Build · Finance
            </div>
          </div>
        </div>
      </div>
    );
  }

  if (variant === "footer") {
    return (
      <div className={`space-y-3 ${className}`}>
        <div className="flex items-center gap-3">
          <TejasNirmanMark theme={theme} size={44} />
          <div>
            <div className={`font-display text-xl font-bold tracking-tight ${primaryText}`}>
              TEJAS <span className={goldText}>NIRMAN</span>
            </div>
            <div className={`text-xs font-medium ${subText}`}>
              India&apos;s Integrated Home, Construction &amp; Property Marketplace
            </div>
          </div>
        </div>
        <p className={`text-sm max-w-sm leading-relaxed ${subText}`}>
          From Dream Home to Reality — Everything Under One Roof.
        </p>
      </div>
    );
  }

  // Horizontal header logo
  return (
    <div className={`inline-flex items-center gap-2.5 ${className}`}>
      <TejasNirmanMark theme={theme} size={38} />
      <div className="leading-none">
        <div className={`font-display text-base sm:text-lg font-bold tracking-tight ${primaryText}`}>
          TEJAS <span className={goldText}>NIRMAN</span>
        </div>
        <div className={`hidden sm:block text-[10px] font-medium tracking-[0.16em] uppercase mt-0.5 ${subText}`}>
          Build · Buy · Design · Finance
        </div>
      </div>
    </div>
  );
}
