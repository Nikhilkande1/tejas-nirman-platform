import * as React from "react";
import { cn } from "./tokens";

export interface ButtonProps extends React.ButtonHTMLAttributes<HTMLButtonElement> {
  variant?: "primary" | "secondary" | "outline" | "ghost" | "danger";
  size?: "sm" | "md" | "lg";
  loading?: boolean;
}

const variantClasses: Record<NonNullable<ButtonProps["variant"]>, string> = {
  primary:
    "bg-[#5278D8] text-white hover:bg-[#4165C4] shadow-sm focus-visible:ring-[#5278D8]/40",
  secondary:
    "bg-[#8668D5] text-white hover:bg-[#7354C4] shadow-sm focus-visible:ring-[#8668D5]/40",
  outline:
    "bg-white text-[#172033] border border-slate-200 hover:bg-[#F0F5FF] hover:border-[#5278D8]/40 focus-visible:ring-[#5278D8]/30",
  ghost:
    "bg-transparent text-[#172033] hover:bg-slate-100 focus-visible:ring-slate-300",
  danger:
    "bg-[#FCEEF2] text-[#9F1239] border border-rose-200 hover:bg-rose-100 focus-visible:ring-rose-300"
};

const sizeClasses: Record<NonNullable<ButtonProps["size"]>, string> = {
  sm: "h-9 px-3.5 text-xs rounded-xl",
  md: "h-10 px-4 text-sm rounded-xl",
  lg: "h-12 px-6 text-base rounded-2xl"
};

export const Button = React.forwardRef<HTMLButtonElement, ButtonProps>(
  ({ className, variant = "primary", size = "md", loading = false, disabled, children, ...props }, ref) => {
    return (
      <button
        ref={ref}
        disabled={disabled || loading}
        aria-busy={loading || undefined}
        className={cn(
          "inline-flex items-center justify-center gap-2 font-medium transition-all duration-150 focus-visible:outline-none focus-visible:ring-4 disabled:opacity-50 disabled:cursor-not-allowed cursor-pointer",
          variantClasses[variant],
          sizeClasses[size],
          className
        )}
        {...props}
      >
        {loading && (
          <span
            aria-hidden="true"
            className="h-4 w-4 animate-spin rounded-full border-2 border-current border-t-transparent"
          />
        )}
        {children}
      </button>
    );
  }
);
Button.displayName = "Button";

export interface InputProps extends React.InputHTMLAttributes<HTMLInputElement> {
  hasError?: boolean;
}

export const Input = React.forwardRef<HTMLInputElement, InputProps>(
  ({ className, hasError, ...props }, ref) => (
    <input
      ref={ref}
      aria-invalid={hasError || undefined}
      className={cn(
        "flex h-11 w-full rounded-xl border bg-white px-3.5 py-2 text-sm text-[#172033] placeholder:text-slate-400 transition-colors focus-visible:outline-none focus-visible:ring-4",
        hasError
          ? "border-rose-400 focus-visible:ring-rose-200"
          : "border-slate-200 focus-visible:border-[#5278D8] focus-visible:ring-[#5278D8]/20",
        "disabled:cursor-not-allowed disabled:bg-slate-50 disabled:text-slate-500",
        className
      )}
      {...props}
    />
  )
);
Input.displayName = "Input";

export interface SelectProps extends React.SelectHTMLAttributes<HTMLSelectElement> {
  hasError?: boolean;
}

export const Select = React.forwardRef<HTMLSelectElement, SelectProps>(
  ({ className, hasError, children, ...props }, ref) => (
    <select
      ref={ref}
      aria-invalid={hasError || undefined}
      className={cn(
        "flex h-11 w-full rounded-xl border bg-white px-3.5 py-2 text-sm text-[#172033] transition-colors focus-visible:outline-none focus-visible:ring-4",
        hasError
          ? "border-rose-400 focus-visible:ring-rose-200"
          : "border-slate-200 focus-visible:border-[#5278D8] focus-visible:ring-[#5278D8]/20",
        "disabled:cursor-not-allowed disabled:bg-slate-50",
        className
      )}
      {...props}
    >
      {children}
    </select>
  )
);
Select.displayName = "Select";

export function Label({
  className,
  required,
  children,
  ...props
}: React.LabelHTMLAttributes<HTMLLabelElement> & { required?: boolean }) {
  return (
    <label
      className={cn("block text-sm font-medium text-[#172033] mb-1.5", className)}
      {...props}
    >
      {children}
      {required && <span className="text-rose-600 ml-1" aria-hidden="true">*</span>}
    </label>
  );
}

export function Card({
  className,
  tone = "white",
  ...props
}: React.HTMLAttributes<HTMLDivElement> & {
  tone?: "white" | "sky" | "lavender" | "sage" | "peach" | "rose" | "ivory";
}) {
  const toneMap = {
    white: "bg-white border-slate-200/80",
    sky: "bg-[#F0F5FF] border-blue-100",
    lavender: "bg-[#F2EDFF] border-purple-100",
    sage: "bg-[#EAF6EE] border-emerald-100",
    peach: "bg-[#FFF2E6] border-orange-100",
    rose: "bg-[#FCEEF2] border-rose-100",
    ivory: "bg-[#F5F2E9] border-amber-100"
  };

  return (
    <div
      className={cn(
        "rounded-2xl border shadow-[0_1px_3px_rgba(23,32,51,0.04),0_8px_24px_rgba(23,32,51,0.03)]",
        toneMap[tone],
        className
      )}
      {...props}
    />
  );
}

export function Badge({
  className,
  tone = "sky",
  children,
  ...props
}: React.HTMLAttributes<HTMLSpanElement> & {
  tone?: "sky" | "lavender" | "sage" | "peach" | "rose" | "neutral";
}) {
  const styles = {
    sky: "bg-[#F0F5FF] text-[#3556B8] border-blue-200/70",
    lavender: "bg-[#F2EDFF] text-[#6646B8] border-purple-200/70",
    sage: "bg-[#EAF6EE] text-[#1D6B42] border-emerald-200/70",
    peach: "bg-[#FFF2E6] text-[#9A4E12] border-orange-200/70",
    rose: "bg-[#FCEEF2] text-[#9F1239] border-rose-200/70",
    neutral: "bg-slate-100 text-[#475569] border-slate-200"
  };

  return (
    <span
      className={cn(
        "inline-flex items-center rounded-full border px-2.5 py-0.5 text-xs font-medium",
        styles[tone],
        className
      )}
      {...props}
    >
      {children}
    </span>
  );
}

export function Alert({
  tone = "error",
  title,
  children,
  className
}: {
  tone?: "error" | "success" | "info" | "warning";
  title?: string;
  children: React.ReactNode;
  className?: string;
}) {
  const styles = {
    error: "bg-[#FCEEF2] border-rose-200 text-[#881337]",
    success: "bg-[#EAF6EE] border-emerald-200 text-[#14532D]",
    info: "bg-[#F0F5FF] border-blue-200 text-[#1E3A8A]",
    warning: "bg-[#FFF2E6] border-orange-200 text-[#7C2D12]"
  };

  return (
    <div
      role={tone === "error" ? "alert" : "status"}
      className={cn("rounded-xl border px-4 py-3 text-sm", styles[tone], className)}
    >
      {title && <p className="font-semibold mb-0.5">{title}</p>}
      <div>{children}</div>
    </div>
  );
}

export function Skeleton({ className }: { className?: string }) {
  return (
    <div
      aria-hidden="true"
      className={cn("animate-pulse rounded-xl bg-slate-200/70", className)}
    />
  );
}

export function EmptyState({
  title,
  description,
  action,
  icon
}: {
  title: string;
  description: string;
  action?: React.ReactNode;
  icon?: React.ReactNode;
}) {
  return (
    <Card className="p-8 text-center flex flex-col items-center justify-center gap-3">
      {icon && (
        <div className="h-12 w-12 rounded-2xl bg-[#F0F5FF] text-[#5278D8] flex items-center justify-center">
          {icon}
        </div>
      )}
      <div className="space-y-1 max-w-md">
        <h3 className="text-base font-semibold text-[#172033]">{title}</h3>
        <p className="text-sm text-[#64748B]">{description}</p>
      </div>
      {action && <div className="pt-2">{action}</div>}
    </Card>
  );
}
