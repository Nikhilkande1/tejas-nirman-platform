import type { DisplayUnit } from "./types";

const MM_PER_FOOT = 304.8;
const MM_PER_INCH = 25.4;

export type ExtendedLengthUnit = DisplayUnit | "inch";
export type AreaUnit = "SQMM" | "SQM" | "SQFT";
export type VolumeUnit = "CUM" | "CFT";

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

export function convertLength(value: number, from: ExtendedLengthUnit, to: ExtendedLengthUnit): number {
  if (!Number.isFinite(value) || value < 0) {
    throw new Error("Length must be a non-negative finite number");
  }
  const mm =
    from === "inch" ? value * MM_PER_INCH
      : from === "ft" ? value * MM_PER_FOOT
      : from === "m" ? value * 1000
      : from === "cm" ? value * 10
      : value;

  const out =
    to === "inch" ? mm / MM_PER_INCH
      : to === "ft" ? mm / MM_PER_FOOT
      : to === "m" ? mm / 1000
      : to === "cm" ? mm / 10
      : mm;

  return Number(out.toFixed(4));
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

export function cumToCft(cum: number): number {
  if (!Number.isFinite(cum) || cum < 0) throw new Error("Volume must be non-negative");
  return Number((cum * 35.3147).toFixed(4));
}

export function cftToCum(cft: number): number {
  if (!Number.isFinite(cft) || cft < 0) throw new Error("Volume must be non-negative");
  return Number((cft * 0.0283168).toFixed(4));
}

export function steelUnitWeightKgPerMetre(diameterMm: number): number {
  if (!Number.isFinite(diameterMm) || diameterMm <= 0) {
    throw new Error("Steel bar diameter must be positive");
  }
  return Number(((diameterMm * diameterMm) / 162).toFixed(4));
}
