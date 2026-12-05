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
      className={`relative overflow-hidden bg-[#EDE7DA]/70 ${aspectClass} ${className}`}
    >
      {!loaded && (
        <div
          aria-hidden="true"
          className="absolute inset-0 animate-pulse bg-gradient-to-br from-[#EDE7DA] via-[#F8F7F2] to-[#EDE7DA]"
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
        <div className="absolute bottom-2.5 left-2.5 rounded-full bg-[#10372D]/85 px-3 py-1 text-[11px] font-medium text-[#F8F7F2] backdrop-blur-sm">
          {caption}
        </div>
      )}
    </div>
  );
}
