import { toast } from "sonner"
import { ApiError, statusLabel } from "@/api/client"

/** Error toast: title = HTTP status + error name, description = message from the backend. */
export function notifyError(err: unknown) {
  if (err instanceof ApiError) {
    if (err.isNetworkError) {
      toast.error(err.title, { id: "network-error", description: err.message })
      return
    }
    const lines = [err.message, ...err.details].filter(Boolean)
    toast.error(`${err.status} ${err.title}`, {
      description: `${err.method} ${err.url}${lines.length ? "\n" + lines.join("\n") : ""}`,
      duration: 7000,
    })
    return
  }
  toast.error("Unexpected error", { description: err instanceof Error ? err.message : String(err) })
}

export function notifySuccess(title: string, method: string, url: string, status: number) {
  toast.success(title, { description: `${method} ${url} → ${statusLabel(status)}` })
}
