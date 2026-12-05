import { clsx, type ClassValue } from "clsx";
import { twMerge } from "tailwind-merge";

export function cn(...inputs: ClassValue[]): string {
  return twMerge(clsx(inputs));
}

export const BRAND_PALETTE = {
  forestGreen: "#174C3C",
  deepGreen: "#10372D",
  warmIvory: "#F8F7F2",
  softSand: "#EDE7DA",
  premiumGold: "#C49A50",
  charcoal: "#242B29",
  white: "#FFFFFF",
  mutedStone: "#5C6662"
} as const;

export const PASTEL_THEME = {
  background: "#F8FAFC",
  surface: "#FFFFFF",
  skyMist: "#F0F5FF",
  lavender: "#F2EDFF",
  sageMint: "#EAF6EE",
  peachCream: "#FFF2E6",
  roseCloud: "#FCEEF2",
  warmIvory: "#F5F2E9",
  primaryAccent: "#5278D8",
  secondaryAccent: "#8668D5",
  textMain: "#172033",
  textSecondary: "#64748B"
} as const;
