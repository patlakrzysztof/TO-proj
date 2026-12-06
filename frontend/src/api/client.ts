import { useSyncExternalStore } from "react"

export type HttpMethod = "GET" | "POST" | "PUT" | "PATCH" | "DELETE"

export interface LogEntry {
  id: number
  at: Date
  method: HttpMethod
  url: string
  /** 0 = brak odpowiedzi (błąd sieci) */
  status: number
  statusText: string
  durationMs: number
  requestBody?: unknown
  responseBody?: unknown
}

/** Błąd zwrócony przez backend (albo brak połączenia, wtedy status = 0). */
export class ApiError extends Error {
  readonly status: number
  readonly title: string
  readonly details: string[]
  readonly method: HttpMethod
  readonly url: string

  constructor(opts: {
    status: number
    title: string
    message: string
    details?: string[]
    method: HttpMethod
    url: string
  }) {
    super(opts.message)
    this.name = "ApiError"
    this.status = opts.status
    this.title = opts.title
    this.details = opts.details ?? []
    this.method = opts.method
    this.url = opts.url
  }

  get isNetworkError() {
    return this.status === 0
  }
}

// ---------- log zapytań (prosty store pod useSyncExternalStore) ----------

const MAX_LOG = 60
let logEntries: LogEntry[] = []
let nextId = 1
const listeners = new Set<() => void>()

function emit() {
  listeners.forEach((l) => l())
}

function pushLog(entry: Omit<LogEntry, "id">) {
  logEntries = [{ ...entry, id: nextId++ }, ...logEntries].slice(0, MAX_LOG)
  emit()
}

export function clearRequestLog() {
  logEntries = []
  emit()
}

export function useRequestLog(): LogEntry[] {
  return useSyncExternalStore(
    (cb) => {
      listeners.add(cb)
      return () => listeners.delete(cb)
    },
    () => logEntries,
  )
}

// ---------- fetch ----------

const STATUS_TEXT: Record<number, string> = {
  200: "OK",
  201: "Created",
  204: "No Content",
  400: "Bad Request",
  404: "Not Found",
  405: "Method Not Allowed",
  409: "Conflict",
  415: "Unsupported Media Type",
  500: "Internal Server Error",
}

async function readBody(res: Response): Promise<unknown> {
  const text = await res.text()
  if (!text) return undefined
  try {
    return JSON.parse(text)
  } catch {
    return text
  }
}

/** Wyciąga czytelny komunikat z odpowiedzi błędu Springa (lub ProblemDetail). */
function parseSpringError(body: unknown, res: Response) {
  const statusText = res.statusText || STATUS_TEXT[res.status] || "Error"
  if (body && typeof body === "object") {
    const b = body as Record<string, unknown>
    const title = (b.error ?? b.title ?? statusText) as string
    const message = (b.message ?? b.detail ?? "") as string
    const details: string[] = []
    if (Array.isArray(b.errors)) {
      for (const e of b.errors) {
        if (typeof e === "string") details.push(e)
        else if (e && typeof e === "object") {
          const err = e as Record<string, unknown>
          const msg = (err.defaultMessage ?? err.message ?? JSON.stringify(err)) as string
          details.push(err.field ? `${err.field}: ${msg}` : msg)
        }
      }
    }
    return { title, message, details }
  }
  return { title: statusText, message: typeof body === "string" ? body : "", details: [] }
}

export async function api<T>(method: HttpMethod, url: string, body?: unknown): Promise<T> {
  const started = performance.now()
  let res: Response
  try {
    res = await fetch(url, {
      method,
      headers: body !== undefined ? { "Content-Type": "application/json", Accept: "application/json" } : { Accept: "application/json" },
      body: body !== undefined ? JSON.stringify(body) : undefined,
    })
  } catch {
    pushLog({
      at: new Date(),
      method,
      url,
      status: 0,
      statusText: "Brak połączenia",
      durationMs: Math.round(performance.now() - started),
      requestBody: body,
    })
    throw new ApiError({
      status: 0,
      title: "Brak połączenia z serwerem",
      message: "Nie udało się połączyć z backendem. Czy aplikacja Spring działa na porcie 8080?",
      method,
      url,
    })
  }

  const data = await readBody(res)
  const statusText = res.statusText || STATUS_TEXT[res.status] || ""
  pushLog({
    at: new Date(),
    method,
    url,
    status: res.status,
    statusText,
    durationMs: Math.round(performance.now() - started),
    requestBody: body,
    responseBody: data,
  })

  if (!res.ok) {
    const { title, message, details } = parseSpringError(data, res)
    throw new ApiError({ status: res.status, title, message, details, method, url })
  }
  return data as T
}

export function statusLabel(status: number, statusText?: string) {
  if (status === 0) return "Brak połączenia"
  return `${status} ${statusText || STATUS_TEXT[status] || ""}`.trim()
}
