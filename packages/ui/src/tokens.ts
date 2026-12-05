import { clsx, type ClassValue } from "clsx";
import { twMerge } from "tailwind-merge";

export function cn(...inputs: ClassValue[]): string {
  return twMerge(clsx(inputs));
}

export const BRAND_PALETTE = {
  forestGreen: "#5D7CE6",
  deepGreen: "#1E2433",
  terracotta: "#7896F6",
  warmIvory: "#EEF2FA",
  softSand: "#E3EAF8",
  premiumGold: "#7896F6",
  sunlightGold: "#DCE5FF",
  charcoal: "#1E2433",
  white: "#FFFFFF",
  mutedStone: "#636E85"
} as const;

export const PASTEL_THEME = {
  background: "#EEF2FA",
  surface: "rgba(255, 255, 255, 0.68)",
  skyMist: "#EDF2FD",
  lavender: "#EAEFFF",
  sageMint: "#E6F6F1",
  peachCream: "#FFF1E8",
  roseCloud: "#FDEEF4",
  warmIvory: "#F5F7FC",
  primaryAccent: "#6685F0",
  secondaryAccent: "#4D6BE0",
  textMain: "#1E2433",
  textSecondary: "#636E85"
} as const;
