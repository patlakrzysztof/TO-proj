import { useEffect } from "react"
import { useQuery } from "@tanstack/react-query"
import { Sheet, SheetContent, SheetDescription, SheetHeader, SheetTitle } from "@/components/ui/sheet"
import { Skeleton } from "@/components/ui/skeleton"
import { EndpointTag } from "@/components/EndpointTag"
import { resourceApi } from "@/api/resources"
import { notifyError } from "@/lib/notify"
import type { ResourceDef } from "@/lib/resources"
import { cn } from "@/lib/utils"

interface Props {
  def: ResourceDef
  id: number | null
  onClose: () => void
}

/** Record details fetched from GET /{path}/{id} (DetailsResponse). */
export function DetailsSheet({ def, id, onClose }: Props) {
  const query = useQuery({
    queryKey: [def.key, "details", id],
    queryFn: () => resourceApi.get(def, id!),
    enabled: id !== null,
    meta: { silent: true },
    gcTime: 0,
  })

  useEffect(() => {
    if (query.isError && id !== null) {
      notifyError(query.error)
      onClose()
    }
  }, [query.isError, id])

  const data = query.data
  const fields = def.details.filter((d) => !d.section)
  const sections = def.details.filter((d) => d.section)

  return (
    <Sheet open={id !== null && !query.isError} onOpenChange={(o) => !o && onClose()}>
      <SheetContent className={cn("w-full gap-0", sections.length ? "sm:max-w-lg" : "sm:max-w-md")}>
        <SheetHeader className="border-b">
          <SheetTitle>{data ? def.displayName(data) : "Loading…"}</SheetTitle>
          <SheetDescription asChild>
            <div>
              <EndpointTag method="GET" path={`${def.path}/${id ?? ""}`} />
            </div>
          </SheetDescription>
        </SheetHeader>

        <div className="flex-1 overflow-y-auto p-4">
          {query.isLoading || !data ? (
            <div className="space-y-3">
              {fields.map((d) => (
                <Skeleton key={d.key} className="h-9 w-full" />
              ))}
            </div>
          ) : (
            <>
              <dl className="divide-y rounded-lg border">
                {fields.map((d) => (
                  <div key={d.key} className="grid grid-cols-[9rem_1fr] gap-2 px-3 py-2.5 text-sm">
                    <dt className="text-muted-foreground">{d.label}</dt>
                    <dd className={cn("font-medium", d.mono && "font-mono")}>
                      {d.format ? d.format(data[d.key]) : String(data[d.key] ?? "-")}
                    </dd>
                  </div>
                ))}
              </dl>
              {sections.map((d) => (
                <section key={d.key} className="mt-5">
                  <p className="mb-1.5 text-xs font-medium text-muted-foreground">{d.label}</p>
                  {d.section!(data[d.key])}
                </section>
              ))}
              <p className="mt-5 mb-1.5 text-xs font-medium text-muted-foreground">Raw JSON response</p>
              <pre className="overflow-x-auto rounded-lg bg-zinc-950 p-3 font-mono text-xs leading-relaxed text-zinc-100">
                {JSON.stringify(data, null, 2)}
              </pre>
            </>
          )}
        </div>
      </SheetContent>
    </Sheet>
  )
}
