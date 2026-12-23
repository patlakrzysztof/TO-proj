import { useEffect } from "react"
import { useForm } from "react-hook-form"
import { useMutation, useQueries, useQueryClient } from "@tanstack/react-query"
import { Loader2, Sparkles } from "lucide-react"
import { Button } from "@/components/ui/button"
import { Dialog, DialogContent, DialogDescription, DialogFooter, DialogHeader, DialogTitle } from "@/components/ui/dialog"
import { Input } from "@/components/ui/input"
import { Label } from "@/components/ui/label"
import { EndpointTag } from "@/components/EndpointTag"
import { api } from "@/api/client"
import { resourceApi } from "@/api/resources"
import { notifyError, notifySuccess } from "@/lib/notify"
import type { ResourceDef, Row } from "@/lib/resources"
import { capitalize, cn } from "@/lib/utils"

const required = (v: string) => v.trim().length > 0 || "This field is required"

const SELECT_CLASS = cn(
  "h-9 w-full min-w-0 rounded-md border border-input bg-transparent px-3 py-1 text-base shadow-xs transition-[color,box-shadow] outline-none md:text-sm",
  "focus-visible:border-ring focus-visible:ring-[3px] focus-visible:ring-ring/50",
  "aria-invalid:border-destructive aria-invalid:ring-destructive/20",
)

interface Props {
  def: ResourceDef
  open: boolean
  onOpenChange: (open: boolean) => void
  onCreated: (row: Row) => void
}

export function CreateDialog({ def, open, onOpenChange, onCreated }: Props) {
  const queryClient = useQueryClient()
  const empty = Object.fromEntries(def.formFields.map((f) => [f.key, ""]))
  const { register, handleSubmit, reset, formState } = useForm<Record<string, string>>({ defaultValues: empty })

  useEffect(() => {
    if (open) reset(empty)
  }, [open, def.key])

  // Records for the ref drop-downs (e.g. doctors and offices of a shift). The query key is the same as the list
  // in that resource's tab, so both share the cache and a newly added doctor shows up here.
  const refFields = def.formFields.filter((f) => f.ref)
  const refQueries = useQueries({
    queries: refFields.map((f) => ({
      queryKey: [f.ref!.resource, "list", ""],
      queryFn: () => api<Row[]>("GET", f.ref!.path),
      enabled: open,
    })),
  })
  const refRows: Record<string, Row[]> = Object.fromEntries(refFields.map((f, i) => [f.ref!.resource, refQueries[i].data ?? []]))

  // Form values are strings; ids of referenced records are sent as numbers.
  const toBody = (values: Record<string, string>) =>
    Object.fromEntries(def.formFields.map((f) => [f.key, f.ref && values[f.key] ? Number(values[f.key]) : values[f.key]]))

  const mutation = useMutation({
    mutationFn: (values: Record<string, string>) => resourceApi.create(def, toBody(values)),
    onSuccess: (row) => {
      notifySuccess(`${capitalize(def.singular)} ${def.displayName(row)} added`, "POST", def.path, 201)
      for (const key of [def.key, ...(def.invalidates ?? [])]) queryClient.invalidateQueries({ queryKey: [key] })
      onCreated(row)
      onOpenChange(false)
    },
    // The dialog stays open so the data can be corrected.
    onError: notifyError,
  })

  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent className="sm:max-w-md">
        <form onSubmit={handleSubmit((values) => mutation.mutate(values))} noValidate>
          <DialogHeader>
            <DialogTitle>Add {def.singular}</DialogTitle>
            <DialogDescription asChild>
              <div className="flex flex-col gap-2">
                <EndpointTag method="POST" path={def.path} />
                <span>{def.formNote ?? "Field formats (e.g. PESEL, PWZ) are validated by the backend. Invalid data returns 400."}</span>
              </div>
            </DialogDescription>
          </DialogHeader>

          <div className="my-5 grid gap-4">
            {def.formFields.map((f) => {
              const error = formState.errors[f.key]
              const refQuery = f.ref ? refQueries[refFields.indexOf(f)] : undefined
              const options = f.ref
                ? refRows[f.ref.resource].map((r) => ({ value: String(r.id), label: f.ref!.label(r) }))
                : f.options?.map((o) => ({ value: o, label: f.format ? f.format(o) : o }))
              const placeholder = refQuery?.isLoading
                ? "Loading…"
                : f.ref && options?.length === 0
                  ? `No ${f.ref.resource} yet, add one first`
                  : (f.placeholder ?? "Select…")
              return (
                <div key={f.key} className="grid gap-1.5">
                  <Label htmlFor={`${def.key}-${f.key}`}>{f.label}</Label>
                  {options ? (
                    <select
                      id={`${def.key}-${f.key}`}
                      aria-invalid={!!error}
                      className={cn(SELECT_CLASS, f.mono && "font-mono")}
                      {...register(f.key, { validate: required })}
                    >
                      <option value="" disabled>
                        {placeholder}
                      </option>
                      {options.map((o) => (
                        <option key={o.value} value={o.value}>
                          {o.label}
                        </option>
                      ))}
                    </select>
                  ) : (
                    <Input
                      id={`${def.key}-${f.key}`}
                      type={f.type ?? "text"}
                      placeholder={f.placeholder}
                      autoComplete="off"
                      aria-invalid={!!error}
                      className={cn(f.mono && "font-mono")}
                      {...register(f.key, { validate: required })}
                    />
                  )}
                  {error ? (
                    <p className="text-xs text-destructive">{String(error.message)}</p>
                  ) : f.hint ? (
                    <p className="text-xs text-muted-foreground">{f.hint}</p>
                  ) : null}
                </div>
              )
            })}
          </div>

          <DialogFooter className="gap-2 sm:justify-between">
            <Button type="button" variant="ghost" onClick={() => reset(def.sample(refRows))}>
              <Sparkles /> Fill with sample data
            </Button>
            <div className="flex gap-2">
              <Button type="button" variant="outline" onClick={() => onOpenChange(false)}>
                Cancel
              </Button>
              <Button type="submit" disabled={mutation.isPending}>
                {mutation.isPending && <Loader2 className="animate-spin" />}
                Save
              </Button>
            </div>
          </DialogFooter>
        </form>
      </DialogContent>
    </Dialog>
  )
}
