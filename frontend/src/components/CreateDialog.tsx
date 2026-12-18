import { useEffect } from "react"
import { useForm } from "react-hook-form"
import { useMutation, useQueryClient } from "@tanstack/react-query"
import { Loader2, Sparkles } from "lucide-react"
import { Button } from "@/components/ui/button"
import { Dialog, DialogContent, DialogDescription, DialogFooter, DialogHeader, DialogTitle } from "@/components/ui/dialog"
import { Input } from "@/components/ui/input"
import { Label } from "@/components/ui/label"
import { EndpointTag } from "@/components/EndpointTag"
import { resourceApi } from "@/api/resources"
import { notifyError, notifySuccess } from "@/lib/notify"
import type { ResourceDef, Row } from "@/lib/resources"
import { capitalize, cn } from "@/lib/utils"

const required = (v: string) => v.trim().length > 0 || "This field is required"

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

  const mutation = useMutation({
    mutationFn: (body: Record<string, string>) => resourceApi.create(def, body),
    onSuccess: (row) => {
      notifySuccess(`${capitalize(def.singular)} ${def.displayName(row)} added`, "POST", def.path, 201)
      queryClient.invalidateQueries({ queryKey: [def.key] })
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
                <span>Field formats (e.g. PESEL, PWZ) are validated by the backend. Invalid data returns 400.</span>
              </div>
            </DialogDescription>
          </DialogHeader>

          <div className="my-5 grid gap-4">
            {def.formFields.map((f) => {
              const error = formState.errors[f.key]
              return (
                <div key={f.key} className="grid gap-1.5">
                  <Label htmlFor={`${def.key}-${f.key}`}>{f.label}</Label>
                  {f.options ? (
                    <select
                      id={`${def.key}-${f.key}`}
                      aria-invalid={!!error}
                      className={cn(
                        "h-9 w-full min-w-0 rounded-md border border-input bg-transparent px-3 py-1 text-base shadow-xs transition-[color,box-shadow] outline-none md:text-sm",
                        "focus-visible:border-ring focus-visible:ring-[3px] focus-visible:ring-ring/50",
                        "aria-invalid:border-destructive aria-invalid:ring-destructive/20",
                        f.mono && "font-mono",
                      )}
                      {...register(f.key, { validate: required })}
                    >
                      <option value="" disabled>
                        {f.placeholder ?? "Select…"}
                      </option>
                      {f.options.map((o) => (
                        <option key={o} value={o}>
                          {f.format ? f.format(o) : o}
                        </option>
                      ))}
                    </select>
                  ) : (
                    <Input
                      id={`${def.key}-${f.key}`}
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
            <Button type="button" variant="ghost" onClick={() => reset(def.sample())}>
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
