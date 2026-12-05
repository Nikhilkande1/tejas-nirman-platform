"use client";

import React from "react";
import Link from "next/link";
import { ArrowRight, Sparkles } from "lucide-react";
import { SmartImage } from "@/components/ui/SmartImage";

interface PageHeroBannerProps {
  eyebrow: string;
  title: string;
  description: string;
  imageSrc: string;
  imageAlt: string;
  badgeText?: string;
  metrics?: Array<{ label: string; value: string }>;
  primaryCta?: { label: string; href: string };
  secondaryCta?: { label: string; href: string };
}

/**
 * Full-bleed frosted glass architectural header band combining real local visual media,
 * luminous ice-glass panels, and key metrics across marketplace sections.
 */
export function PageHeroBanner({
  eyebrow,
  title,
  description,
  imageSrc,
  imageAlt,
  badgeText,
  metrics = [],
  primaryCta,
  secondaryCta
}: PageHeroBannerProps) {
  return (
    <section className="relative overflow-hidden rounded-3xl tn-glass p-4 sm:p-6">
      <div className="grid gap-6 lg:grid-cols-12 items-center">
        <div className="lg:col-span-7 space-y-4">
          <div className="flex flex-wrap items-center gap-2">
            <span className="inline-flex items-center gap-1.5 rounded-full tn-glass-gold px-3 py-1 text-[11px] font-semibold uppercase tracking-wider text-[#4967D6]">
              <Sparkles className="h-3.5 w-3.5 text-[#5D7CE6]" />
              {eyebrow}
            </span>
            {badgeText && (
              <span className="inline-flex items-center rounded-full bg-gradient-to-r from-[#7896F6] to-[#5D7CE6] px-3 py-1 text-[11px] font-semibold text-white shadow-xs">
                {badgeText}
              </span>
            )}
          </div>

          <h1 className="font-display text-3xl sm:text-4xl font-bold tracking-tight text-[#1E2433] leading-[1.12]">
            {title}
          </h1>

          <p className="text-sm sm:text-base text-[#636E85] leading-relaxed max-w-2xl">
            {description}
          </p>

          {(primaryCta || secondaryCta) && (
            <div className="flex flex-wrap items-center gap-2.5 pt-1">
              {primaryCta && (
                <Link
                  href={primaryCta.href}
                  className="inline-flex items-center gap-2 rounded-full bg-gradient-to-r from-[#7896F6] to-[#5D7CE6] px-5 py-2.5 text-xs font-semibold text-white shadow-[0_10px_24px_-6px_rgba(93,124,230,0.55)] hover:brightness-105 transition"
                >
                  {primaryCta.label}
                  <ArrowRight className="h-3.5 w-3.5" />
                </Link>
              )}
              {secondaryCta && (
                <Link
                  href={secondaryCta.href}
                  className="inline-flex items-center gap-2 rounded-full border border-white/90 bg-white/70 backdrop-blur-md px-4 py-2.5 text-xs font-semibold text-[#1E2433] hover:bg-white transition"
                >
                  {secondaryCta.label}
                </Link>
              )}
            </div>
          )}
        </div>

        <div className="lg:col-span-5">
          <div className="relative rounded-2xl overflow-hidden border border-white/85 shadow-sm">
            <SmartImage
              src={imageSrc}
              alt={imageAlt}
              aspectClass="aspect-[16/10]"
              priority
            />
            {metrics.length > 0 && (
              <div className="absolute bottom-2.5 left-2.5 right-2.5 grid grid-cols-3 gap-1.5">
                {metrics.slice(0, 3).map((m) => (
                  <div
                    key={m.label}
                    className="rounded-xl tn-glass px-2.5 py-1.5 text-center"
                  >
                    <div className="font-display text-xs font-bold text-[#1E2433]">{m.value}</div>
                    <div className="text-[10px] text-[#636E85] truncate">{m.label}</div>
                  </div>
                ))}
              </div>
            )}
          </div>
        </div>
      </div>
    </section>
  );
}
