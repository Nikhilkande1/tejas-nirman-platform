import type { DisplayUnit } from "./types";

const MM_PER_FOOT = 304.8;

export function convertFromMm(mm: number, unit: DisplayUnit): number {
  switch (unit) {
    case "mm":
      return Math.round(mm);
    case "cm":
      return Number((mm / 10).toFixed(2));
    case "m":
      return Number((mm / 1000).toFixed(3));
    case "ft":
      return Number((mm / MM_PER_FOOT).toFixed(2));
  }
}

export function convertToMm(value: number, unit: DisplayUnit): number {
  if (!Number.isFinite(value)) return 0;
  switch (unit) {
    case "mm":
      return Math.round(value);
    case "cm":
      return Math.round(value * 10);
    case "m":
      return Math.round(value * 1000);
    case "ft":
      return Math.round(value * MM_PER_FOOT);
  }
}

export function formatLength(mm: number, unit: DisplayUnit): string {
  return `${convertFromMm(mm, unit)} ${unit}`;
}

export function sqMmToSqM(sqMm: number): number {
  return Number((sqMm / 1_000_000).toFixed(2));
}

export function sqMmToSqFt(sqMm: number): number {
  return Number((sqMm / (MM_PER_FOOT * MM_PER_FOOT)).toFixed(2));
}

export function cuMmToCuM(cuMm: number): number {
  return Number((cuMm / 1_000_000_000).toFixed(3));
}
