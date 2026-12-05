import * as React from "react";
import { cn } from "./tokens";

export interface ButtonProps extends React.ButtonHTMLAttributes<HTMLButtonElement> {
  variant?: "primary" | "secondary" | "outline" | "ghost" | "danger";
  size?: "sm" | "md" | "lg";
  loading?: boolean;
}

const variantClasses: Record<NonNullable<ButtonProps["variant"]>, string> = {
  primary:
    "bg-gradient-to-r from-[#7896F6] to-[#5D7CE6] text-white hover:from-[#6786EA] hover:to-[#4B6BD8] shadow-[0_10px_24px_-8px_rgba(93,124,230,0.58)] focus-visible:ring-[#6685F0]/40",
  secondary:
    "bg-gradient-to-r from-[#4B5B88] to-[#344269] text-white hover:from-[#3F4E78] hover:to-[#293659] shadow-[0_10px_22px_-8px_rgba(52,66,105,0.45)] focus-visible:ring-[#4B5B88]/35",
  outline:
    "bg-white/68 backdrop-blur-xl text-[#1E2433] border border-white/88 hover:bg-white/90 hover:border-[#7896F6]/45 shadow-[0_4px_14px_-4px_rgba(72,92,150,0.14)] focus-visible:ring-[#6685F0]/30",
  ghost:
    "bg-transparent text-[#1E2433] hover:bg-white/55 focus-visible:ring-[#6685F0]/25",
  danger:
    "bg-[#FDEEF4]/85 backdrop-blur-sm text-[#9F1239] border border-rose-200 hover:bg-rose-100 focus-visible:ring-rose-300"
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
        "flex h-11 w-full rounded-xl border bg-white/65 backdrop-blur-xl px-3.5 py-2 text-sm text-[#1E2433] placeholder:text-[#8A94AA] transition-all focus-visible:outline-none focus-visible:ring-4 focus-visible:bg-white/95",
        hasError
          ? "border-rose-400 focus-visible:ring-rose-200"
          : "border-white/85 shadow-[inset_0_1px_0_rgba(255,255,255,0.9)] focus-visible:border-[#6685F0] focus-visible:ring-[#6685F0]/22",
        "disabled:cursor-not-allowed disabled:bg-slate-100/70 disabled:text-slate-400",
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
        "flex h-11 w-full rounded-xl border bg-white/65 backdrop-blur-xl px-3.5 py-2 text-sm text-[#1E2433] transition-all focus-visible:outline-none focus-visible:ring-4 focus-visible:bg-white/95",
        hasError
          ? "border-rose-400 focus-visible:ring-rose-200"
          : "border-white/85 shadow-[inset_0_1px_0_rgba(255,255,255,0.9)] focus-visible:border-[#6685F0] focus-visible:ring-[#6685F0]/22",
        "disabled:cursor-not-allowed disabled:bg-slate-100/70",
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
    white: "bg-white/65 border-white/88",
    sky: "bg-[#EDF2FD]/72 border-white/88",
    lavender: "bg-[#EAEFFF]/72 border-white/88",
    sage: "bg-[#E6F6F1]/75 border-white/88",
    peach: "bg-[#FFF1E8]/75 border-white/88",
    rose: "bg-[#FDEEF4]/75 border-white/88",
    ivory: "bg-[#F5F7FC]/75 border-white/88"
  };

  return (
    <div
      className={cn(
        "rounded-3xl border backdrop-blur-2xl shadow-[0_20px_48px_-18px_rgba(72,92,150,0.18),inset_0_1.5px_0_rgba(255,255,255,0.94)]",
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
    sky: "bg-[#EDF2FD]/85 text-[#4967D6] border-[#7896F6]/30",
    lavender: "bg-[#EAEFFF]/85 text-[#5A54D4] border-indigo-200/75",
    sage: "bg-[#E6F6F1]/85 text-[#146B4F] border-emerald-200/75",
    peach: "bg-[#FFF1E8]/85 text-[#B5541C] border-orange-200/75",
    rose: "bg-[#FDEEF4]/85 text-[#9F1239] border-rose-200/75",
    neutral: "bg-white/75 text-[#636E85] border-white/90"
  };

  return (
    <span
      className={cn(
        "inline-flex items-center rounded-full border backdrop-blur-md px-2.5 py-0.5 text-xs font-medium",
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
