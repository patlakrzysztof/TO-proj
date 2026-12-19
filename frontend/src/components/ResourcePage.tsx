import { useEffect, useState } from "react"
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query"
import { Eye, Hash, Inbox, Info, Loader2, Plus, RefreshCw, Search, Trash2, X } from "lucide-react"
import {
  AlertDialog,
  AlertDialogAction,
  AlertDialogCancel,
  AlertDialogContent,
  AlertDialogDescription,
  AlertDialogFooter,
  AlertDialogHeader,
  AlertDialogTitle,
} from "@/components/ui/alert-dialog"
import { Button } from "@/components/ui/button"
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/components/ui/card"
import { Input } from "@/components/ui/input"
import { Skeleton } from "@/components/ui/skeleton"
import { Table, TableBody, TableCell, TableHead, TableHeader, TableRow } from "@/components/ui/table"
import { Tooltip, TooltipContent, TooltipTrigger } from "@/components/ui/tooltip"
import { CreateDialog } from "@/components/CreateDialog"
import { DetailsSheet } from "@/components/DetailsSheet"
import { EndpointTag } from "@/components/EndpointTag"
import { listUrl, resourceApi } from "@/api/resources"
import { notifyError, notifySuccess } from "@/lib/notify"
import type { ResourceDef, Row } from "@/lib/resources"
import { capitalize, cn, plural } from "@/lib/utils"

type DeleteTarget = { id: number | string; label: string }

export function ResourcePage({ def }: { def: ResourceDef }) {
  const queryClient = useQueryClient()

  const [filterInput, setFilterInput] = useState("")
  const [filter, setFilter] = useState("")
  const [idInput, setIdInput] = useState("")
  const [detailsId, setDetailsId] = useState<number | null>(null)
  const [createOpen, setCreateOpen] = useState(false)
  const [deleteTarget, setDeleteTarget] = useState<DeleteTarget | null>(null)
  const [flashId, setFlashId] = useState<number | null>(null)

  useEffect(() => {
    if (flashId === null) return
    const t = setTimeout(() => setFlashId(null), 2600)
    return () => clearTimeout(t)
  }, [flashId])

  // A resource without columns and filter (shifts) has no list endpoint.
  const columns = def.columns ?? []
  const hasList = def.columns !== undefined && def.filter !== undefined

  const list = useQuery({
    queryKey: [def.key, "list", filter],
    queryFn: () => resourceApi.list(def, filter || undefined),
    enabled: hasList,
  })

  const remove = useMutation({
    mutationFn: (target: DeleteTarget) => resourceApi.remove(def, target.id),
    onSuccess: (_, target) => {
      notifySuccess(`${capitalize(def.singular)} ${target.label} deleted`, "DELETE", `${def.path}/${target.id}`, 204)
      for (const key of [def.key, ...(def.invalidates ?? [])]) queryClient.invalidateQueries({ queryKey: [key] })
      setDeleteTarget(null)
    },
    onError: (err) => {
      notifyError(err)
      setDeleteTarget(null)
    },
  })

  const parsedId = idInput.trim()
  const idValid = /^\d+$/.test(parsedId)
  const rows = list.data ?? []
  const Icon = def.icon

  return (
    <Card className="gap-0 overflow-hidden py-0 shadow-sm">
      <CardHeader className="gap-3 border-b bg-gradient-to-b from-teal-50/60 to-transparent py-5">
        <div className="flex flex-wrap items-start justify-between gap-4">
          <div className="flex items-start gap-3">
            <div className="rounded-lg bg-primary/10 p-2.5 text-primary">
              <Icon className="size-5" />
            </div>
            <div>
              <CardTitle className="text-lg">{def.title}</CardTitle>
              <CardDescription className="mt-1 max-w-xl">{def.description}</CardDescription>
            </div>
          </div>
          <Button onClick={() => setCreateOpen(true)}>
            <Plus /> Add {def.singular}
          </Button>
        </div>
        <div className="flex flex-wrap gap-x-4 gap-y-1.5">
          {def.filter && <EndpointTag method="GET" path={`${def.path}?${def.filter.param}=`} />}
          <EndpointTag method="GET" path={`${def.path}/{id}`} />
          <EndpointTag method="POST" path={def.path} />
          <EndpointTag method="DELETE" path={`${def.path}/{id}`} />
        </div>
      </CardHeader>

      <CardContent className="p-0">
        {/* Toolbar */}
        <div className="grid gap-3 border-b p-4 lg:grid-cols-[1fr_auto]">
          {def.filter && (
            <form
              className="flex flex-col gap-1.5"
              onSubmit={(e) => {
                e.preventDefault()
                setFilter(filterInput.trim())
              }}
            >
              <div className="flex gap-2">
                <div className="relative flex-1">
                  <Search className="absolute top-1/2 left-2.5 size-4 -translate-y-1/2 text-muted-foreground" />
                  <Input
                    value={filterInput}
                    onChange={(e) => setFilterInput(e.target.value)}
                    placeholder={def.filter.placeholder}
                    className="pl-8 font-mono"
                  />
                </div>
                <Button type="submit" variant="secondary">
                  Filter
                </Button>
                {filter && (
                  <Button
                    type="button"
                    variant="ghost"
                    size="icon"
                    aria-label="Clear filter"
                    onClick={() => {
                      setFilter("")
                      setFilterInput("")
                    }}
                  >
                    <X />
                  </Button>
                )}
              </div>
              <EndpointTag method="GET" path={listUrl(def, filter || undefined)} />
            </form>
          )}

          <div className="flex flex-col gap-1.5">
            <div className="flex gap-2">
              <div className="relative w-28">
                <Hash className="absolute top-1/2 left-2.5 size-4 -translate-y-1/2 text-muted-foreground" />
                <Input
                  value={idInput}
                  onChange={(e) => setIdInput(e.target.value)}
                  placeholder="ID"
                  inputMode="numeric"
                  className="pl-8 font-mono"
                />
              </div>
              <Button variant="outline" disabled={!idValid} onClick={() => setDetailsId(Number(parsedId))}>
                <Eye /> Get
              </Button>
              <Button
                variant="outline"
                className="text-destructive hover:text-destructive"
                disabled={!idValid}
                onClick={() => setDeleteTarget({ id: parsedId, label: `with ID ${parsedId}` })}
              >
                <Trash2 /> Delete
              </Button>
            </div>
            <span className="text-xs text-muted-foreground">Operations on any ID (e.g. a non-existent one, to see a 404)</span>
          </div>
        </div>

        {!hasList ? (
          <div className="flex flex-col items-center gap-3 px-6 py-12 text-center">
            <Info className="size-8 text-muted-foreground opacity-50" />
            <p className="max-w-lg text-sm text-muted-foreground">{def.noListHint}</p>
          </div>
        ) : (
          <>
            {/* Table */}
            <div className="flex items-center justify-between px-4 pt-3 pb-1 text-xs text-muted-foreground">
              <span>
                {list.isSuccess && (
                  <>
                    {plural(rows.length, "record", "records")}
                    {filter && (
                      <>
                        {" "}for {def.filter?.label} = <code className="font-mono">{filter}</code>
                      </>
                    )}
                  </>
                )}
              </span>
              <Button variant="ghost" size="sm" onClick={() => list.refetch()} disabled={list.isFetching}>
                <RefreshCw className={cn(list.isFetching && "animate-spin")} /> Refresh
              </Button>
            </div>
            <Table>
              <TableHeader>
                <TableRow className="hover:bg-transparent">
                  {columns.map((c) => (
                    <TableHead key={c.key} className={cn("px-4", c.key === "id" && "w-16")}>
                      {c.label}
                    </TableHead>
                  ))}
                  <TableHead className="w-24 px-4 text-right">Actions</TableHead>
                </TableRow>
              </TableHeader>
              <TableBody>
                {list.isLoading ? (
                  Array.from({ length: 3 }).map((_, i) => (
                    <TableRow key={i}>
                      <TableCell colSpan={columns.length + 1} className="px-4">
                        <Skeleton className="h-5 w-full" />
                      </TableCell>
                    </TableRow>
                  ))
                ) : list.isError ? (
                  <TableRow>
                    <TableCell colSpan={columns.length + 1} className="px-4 py-10 text-center text-sm text-destructive">
                      Could not load data. See the notification and the request log for details.
                    </TableCell>
                  </TableRow>
                ) : rows.length === 0 ? (
                  <TableRow className="hover:bg-transparent">
                    <TableCell colSpan={columns.length + 1} className="py-12 text-center">
                      <div className="flex flex-col items-center gap-2 text-muted-foreground">
                        <Inbox className="size-8 opacity-50" />
                        <span className="text-sm">{filter ? "No results for this filter" : "No records yet. Add the first one!"}</span>
                      </div>
                    </TableCell>
                  </TableRow>
                ) : (
                  rows.map((row: Row) => (
                    <TableRow
                      key={row.id}
                      className={cn("cursor-pointer", flashId === row.id && "row-flash")}
                      onClick={() => setDetailsId(row.id)}
                    >
                      {columns.map((c) => (
                        <TableCell key={c.key} className={cn("px-4", c.mono && "font-mono", c.key === "id" && "text-muted-foreground")}>
                          {c.format ? c.format(row[c.key]) : String(row[c.key] ?? "-")}
                        </TableCell>
                      ))}
                      <TableCell className="px-4 text-right">
                        <div className="flex justify-end gap-1" onClick={(e) => e.stopPropagation()}>
                          <Tooltip>
                            <TooltipTrigger asChild>
                              <Button variant="ghost" size="icon" className="size-8" onClick={() => setDetailsId(row.id)} aria-label="Details">
                                <Eye />
                              </Button>
                            </TooltipTrigger>
                            <TooltipContent>GET {def.path}/{row.id}</TooltipContent>
                          </Tooltip>
                          <Tooltip>
                            <TooltipTrigger asChild>
                              <Button
                                variant="ghost"
                                size="icon"
                                className="size-8 text-destructive hover:bg-destructive/10 hover:text-destructive"
                                onClick={() => setDeleteTarget({ id: row.id, label: def.displayName(row) })}
                                aria-label="Delete"
                              >
                                <Trash2 />
                              </Button>
                            </TooltipTrigger>
                            <TooltipContent>DELETE {def.path}/{row.id}</TooltipContent>
                          </Tooltip>
                        </div>
                      </TableCell>
                    </TableRow>
                  ))
                )}
              </TableBody>
            </Table>
          </>
        )}
      </CardContent>

      <CreateDialog def={def} open={createOpen} onOpenChange={setCreateOpen} onCreated={(row) => (hasList ? setFlashId(row.id) : setDetailsId(row.id))} />
      <DetailsSheet def={def} id={detailsId} onClose={() => setDetailsId(null)} />

      <AlertDialog open={deleteTarget !== null} onOpenChange={(o) => !o && !remove.isPending && setDeleteTarget(null)}>
        <AlertDialogContent>
          <AlertDialogHeader>
            <AlertDialogTitle>
              Delete {def.singular} {deleteTarget?.label}?
            </AlertDialogTitle>
            <AlertDialogDescription asChild>
              <div className="flex flex-col gap-2">
                <EndpointTag method="DELETE" path={`${def.path}/${deleteTarget?.id ?? ""}`} />
                <span>This action cannot be undone.</span>
              </div>
            </AlertDialogDescription>
          </AlertDialogHeader>
          <AlertDialogFooter>
            <AlertDialogCancel disabled={remove.isPending}>Cancel</AlertDialogCancel>
            <AlertDialogAction
              className="bg-destructive text-white hover:bg-destructive/90"
              disabled={remove.isPending}
              onClick={(e) => {
                e.preventDefault()
                if (deleteTarget) remove.mutate(deleteTarget)
              }}
            >
              {remove.isPending && <Loader2 className="animate-spin" />}
              Delete
            </AlertDialogAction>
          </AlertDialogFooter>
        </AlertDialogContent>
      </AlertDialog>
    </Card>
  )
}
