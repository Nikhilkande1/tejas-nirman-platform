"use client";

import React, { useState } from "react";

interface SmartImageProps {
  src: string;
  alt: string;
  aspectClass?: string;
  className?: string;
  priority?: boolean;
  caption?: string;
}

const FALLBACK_SRC = "/images/fallback-architecture.svg";

export function SmartImage({
  src,
  alt,
  aspectClass = "aspect-[16/10]",
  className = "",
  priority = false,
  caption
}: SmartImageProps) {
  const [currentSrc, setCurrentSrc] = useState(src || FALLBACK_SRC);
  const [loaded, setLoaded] = useState(false);

  return (
    <div
      className={`relative overflow-hidden bg-[#E3EAF8]/65 ${aspectClass} ${className}`}
    >
      {!loaded && (
        <div
          aria-hidden="true"
          className="absolute inset-0 animate-pulse bg-gradient-to-br from-[#E3EAF8] via-[#F4F7FE] to-[#E3EAF8]"
        />
      )}
      {/* eslint-disable-next-line @next/next/no-img-element */}
      <img
        src={currentSrc}
        alt={alt}
        loading={priority ? "eager" : "lazy"}
        decoding="async"
        onLoad={() => setLoaded(true)}
        onError={() => {
          if (currentSrc !== FALLBACK_SRC) {
            setCurrentSrc(FALLBACK_SRC);
          }
          setLoaded(true);
        }}
        className={`h-full w-full object-cover transition-transform duration-500 ${
          loaded ? "opacity-100" : "opacity-0"
        }`}
      />
      {caption && (
        <div className="absolute bottom-3 left-3 rounded-full tn-glass-dark px-3.5 py-1.5 text-[11px] font-medium text-[#EEF2FA]">
          {caption}
        </div>
      )}
    </div>
  );
}
