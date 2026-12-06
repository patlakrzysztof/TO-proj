import { cn } from "@/lib/utils"
import type { HttpMethod } from "@/api/client"

const METHOD_STYLE: Record<HttpMethod, string> = {
  GET: "bg-sky-100 text-sky-800 ring-sky-200",
  POST: "bg-emerald-100 text-emerald-800 ring-emerald-200",
  PUT: "bg-amber-100 text-amber-800 ring-amber-200",
  PATCH: "bg-violet-100 text-violet-800 ring-violet-200",
  DELETE: "bg-rose-100 text-rose-800 ring-rose-200",
}

export function MethodBadge({ method, className }: { method: HttpMethod; className?: string }) {
  return (
    <span
      className={cn(
        "inline-flex min-w-[3.25rem] justify-center rounded px-1.5 py-0.5 font-mono text-[10px] font-semibold tracking-wide ring-1 ring-inset",
        METHOD_STYLE[method],
        className,
      )}
    >
      {method}
    </span>
  )
}

/** Mała etykieta „METODA /ścieżka” pokazująca, który endpoint obsługuje dany element UI. */
export function EndpointTag({ method, path, className }: { method: HttpMethod; path: string; className?: string }) {
  return (
    <span className={cn("inline-flex items-center gap-1.5 text-xs text-muted-foreground", className)}>
      <MethodBadge method={method} />
      <code className="font-mono">{path}</code>
    </span>
  )
}

export function StatusPill({ status }: { status: number }) {
  const style =
    status === 0
      ? "bg-zinc-200 text-zinc-700"
      : status < 300
        ? "bg-emerald-100 text-emerald-800"
        : status < 500
          ? "bg-amber-100 text-amber-800"
          : "bg-rose-100 text-rose-800"
  return (
    <span className={cn("inline-flex rounded-full px-2 py-0.5 font-mono text-[11px] font-semibold", style)}>
      {status === 0 ? "ERR" : status}
    </span>
  )
}
