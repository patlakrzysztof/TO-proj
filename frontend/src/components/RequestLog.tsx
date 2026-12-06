import { useState } from "react"
import { Activity, ChevronRight, Trash } from "lucide-react"
import { Button } from "@/components/ui/button"
import { Card, CardAction, CardDescription, CardHeader, CardTitle } from "@/components/ui/card"
import { MethodBadge, StatusPill } from "@/components/EndpointTag"
import { clearRequestLog, useRequestLog, type LogEntry } from "@/api/client"
import { cn } from "@/lib/utils"

function JsonBlock({ label, value }: { label: string; value: unknown }) {
  if (value === undefined) return null
  return (
    <div className="min-w-0">
      <p className="mb-1 text-[11px] font-medium tracking-wide text-muted-foreground uppercase">{label}</p>
      <pre className="max-h-56 overflow-auto rounded-md bg-zinc-950 p-2.5 font-mono text-[11px] leading-relaxed text-zinc-100">
        {typeof value === "string" ? value : JSON.stringify(value, null, 2)}
      </pre>
    </div>
  )
}

function LogItem({ entry }: { entry: LogEntry }) {
  const [open, setOpen] = useState(false)
  const hasBody = entry.requestBody !== undefined || entry.responseBody !== undefined
  return (
    <li className="min-w-0 border-b last:border-b-0">
      <button
        type="button"
        className={cn("flex w-full items-center gap-2 px-4 py-2.5 text-left text-sm hover:bg-muted/60", !hasBody && "cursor-default")}
        onClick={() => hasBody && setOpen((o) => !o)}
      >
        <ChevronRight className={cn("size-3.5 shrink-0 text-muted-foreground transition-transform", open && "rotate-90", !hasBody && "invisible")} />
        <MethodBadge method={entry.method} />
        <code className="min-w-0 flex-1 truncate font-mono text-xs">{entry.url}</code>
        <StatusPill status={entry.status} />
      </button>
      <div className="-mt-1 flex justify-between pr-4 pb-2 pl-[2.6rem] text-[11px] text-muted-foreground">
        <span>{entry.statusText}</span>
        <span>
          {entry.at.toLocaleTimeString("pl-PL")} · {entry.durationMs} ms
        </span>
      </div>
      {open && (
        <div className="space-y-2 px-4 pb-3">
          <JsonBlock label="Request body" value={entry.requestBody} />
          <JsonBlock label="Response body" value={entry.responseBody} />
        </div>
      )}
    </li>
  )
}

/** Historia wszystkich wywołań API z tej sesji: metoda, URL, status i body. */
export function RequestLog() {
  const entries = useRequestLog()
  return (
    <Card className="gap-0 overflow-hidden py-0 shadow-sm lg:sticky lg:top-20">
      <CardHeader className="border-b py-4">
        <CardTitle className="flex items-center gap-2 text-base">
          <Activity className="size-4 text-primary" /> Log zapytań
        </CardTitle>
        <CardDescription>Każde wywołanie API. Kliknij, żeby zobaczyć body.</CardDescription>
        <CardAction>
          <Button variant="ghost" size="sm" onClick={clearRequestLog} disabled={entries.length === 0}>
            <Trash /> Wyczyść
          </Button>
        </CardAction>
      </CardHeader>
      <div className="h-[calc(100vh-14rem)] min-h-80 overflow-y-auto">
        {entries.length === 0 ? (
          <p className="px-4 py-10 text-center text-sm text-muted-foreground">Brak zapytań</p>
        ) : (
          <ul>
            {entries.map((e) => (
              <LogItem key={e.id} entry={e} />
            ))}
          </ul>
        )}
      </div>
    </Card>
  )
}
