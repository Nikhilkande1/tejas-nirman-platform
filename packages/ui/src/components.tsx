import * as React from "react";
import { cn } from "./tokens";

export interface ButtonProps extends React.ButtonHTMLAttributes<HTMLButtonElement> {
  variant?: "primary" | "secondary" | "outline" | "ghost" | "danger";
  size?: "sm" | "md" | "lg";
  loading?: boolean;
}

const variantClasses: Record<NonNullable<ButtonProps["variant"]>, string> = {
  primary:
    "bg-gradient-to-r from-[#3F5928] to-[#2E441C] text-[#FAF7F0] hover:from-[#334A20] hover:to-[#243715] shadow-[0_8px_20px_-8px_rgba(63,89,40,0.55)] focus-visible:ring-[#3F5928]/35",
  secondary:
    "bg-gradient-to-r from-[#B8542D] to-[#9E4320] text-[#FAF7F0] hover:from-[#A34723] hover:to-[#8A3717] shadow-[0_8px_20px_-8px_rgba(184,84,45,0.5)] focus-visible:ring-[#B8542D]/35",
  outline:
    "bg-white/75 backdrop-blur-md text-[#21281D] border border-[#D4A13E]/35 hover:bg-[#FAF7F0]/90 hover:border-[#3F5928]/45 focus-visible:ring-[#3F5928]/25",
  ghost:
    "bg-transparent text-[#21281D] hover:bg-[#EDE6D6]/55 focus-visible:ring-[#3F5928]/25",
  danger:
    "bg-[#FAE9DF]/85 backdrop-blur-sm text-[#9C331A] border border-rose-200 hover:bg-rose-100 focus-visible:ring-rose-300"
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
        "flex h-11 w-full rounded-xl border bg-white/75 backdrop-blur-md px-3.5 py-2 text-sm text-[#21281D] placeholder:text-[#7D8576] transition-all focus-visible:outline-none focus-visible:ring-4 focus-visible:bg-white/95",
        hasError
          ? "border-rose-400 focus-visible:ring-rose-200"
          : "border-[#D9D2C1]/80 focus-visible:border-[#3F5928] focus-visible:ring-[#3F5928]/20",
        "disabled:cursor-not-allowed disabled:bg-stone-100/80 disabled:text-stone-500",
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
        "flex h-11 w-full rounded-xl border bg-white/75 backdrop-blur-md px-3.5 py-2 text-sm text-[#21281D] transition-all focus-visible:outline-none focus-visible:ring-4 focus-visible:bg-white/95",
        hasError
          ? "border-rose-400 focus-visible:ring-rose-200"
          : "border-[#D9D2C1]/80 focus-visible:border-[#3F5928] focus-visible:ring-[#3F5928]/20",
        "disabled:cursor-not-allowed disabled:bg-stone-100/80",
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
    white: "bg-white/74 border-white/80",
    sky: "bg-[#EEF3EC]/78 border-white/80",
    lavender: "bg-[#F4ECE4]/78 border-[#E6DACD]/75",
    sage: "bg-[#E8F0E3]/80 border-[#C9DEC0]/80",
    peach: "bg-[#FAE9DF]/80 border-[#F0CDBB]/75",
    rose: "bg-[#F8E5DF]/80 border-rose-200/70",
    ivory: "bg-[#F7F1DE]/78 border-[#D4A13E]/30"
  };

  return (
    <div
      className={cn(
        "rounded-2xl border backdrop-blur-xl shadow-[0_14px_38px_-18px_rgba(33,40,29,0.14),inset_0_1px_0_rgba(255,255,255,0.88)]",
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
    sky: "bg-[#EEF3EC]/85 text-[#3F5928] border-[#3F5928]/20",
    lavender: "bg-[#F4ECE4]/85 text-[#9C4321] border-[#B8542D]/20",
    sage: "bg-[#E8F0E3]/90 text-[#2E441C] border-[#3F5928]/25",
    peach: "bg-[#FAE9DF]/90 text-[#B8542D] border-[#B8542D]/25",
    rose: "bg-[#F8E5DF]/90 text-[#9C331A] border-rose-200/75",
    neutral: "bg-[#F4EFE4]/85 text-[#5C6556] border-[#D4A13E]/30"
  };

  return (
    <span
      className={cn(
        "inline-flex items-center rounded-full border backdrop-blur-sm px-2.5 py-0.5 text-xs font-medium",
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
