import { clsx, type ClassValue } from "clsx";
import { twMerge } from "tailwind-merge";

export function cn(...inputs: ClassValue[]): string {
  return twMerge(clsx(inputs));
}

export const BRAND_PALETTE = {
  forestGreen: "#3F5928",
  deepGreen: "#253719",
  terracotta: "#B8542D",
  warmIvory: "#FAF7F0",
  softSand: "#EDE6D6",
  premiumGold: "#D4A13E",
  sunlightGold: "#F2E5AC",
  charcoal: "#21281D",
  white: "#FFFFFF",
  mutedStone: "#5C6556"
} as const;

export const PASTEL_THEME = {
  background: "#FAF7F0",
  surface: "rgba(255, 253, 248, 0.78)",
  skyMist: "#EEF3EC",
  lavender: "#F4ECE4",
  sageMint: "#E8F0E3",
  peachCream: "#FAE9DF",
  roseCloud: "#F8E5DF",
  warmIvory: "#F4EFE4",
  primaryAccent: "#3F5928",
  secondaryAccent: "#B8542D",
  textMain: "#21281D",
  textSecondary: "#5C6556"
} as const;
