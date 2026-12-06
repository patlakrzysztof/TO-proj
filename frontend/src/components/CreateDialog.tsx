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
import { cn } from "@/lib/utils"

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
      notifySuccess(`Dodano ${def.accusative} ${def.displayName(row)}`, "POST", def.path, 201)
      queryClient.invalidateQueries({ queryKey: [def.key] })
      onCreated(row)
      onOpenChange(false)
    },
    // Dialog zostaje otwarty, żeby można było poprawić dane.
    onError: notifyError,
  })

  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent className="sm:max-w-md">
        <form onSubmit={handleSubmit((values) => mutation.mutate(values))} noValidate>
          <DialogHeader>
            <DialogTitle>Dodaj {def.accusative}</DialogTitle>
            <DialogDescription asChild>
              <div className="flex flex-col gap-2">
                <EndpointTag method="POST" path={def.path} />
                <span>Format pól (np. PESEL, PWZ) sprawdza backend. Błędne dane zwrócą 400.</span>
              </div>
            </DialogDescription>
          </DialogHeader>

          <div className="my-5 grid gap-4">
            {def.formFields.map((f) => {
              const error = formState.errors[f.key]
              return (
                <div key={f.key} className="grid gap-1.5">
                  <Label htmlFor={`${def.key}-${f.key}`}>{f.label}</Label>
                  <Input
                    id={`${def.key}-${f.key}`}
                    placeholder={f.placeholder}
                    autoComplete="off"
                    aria-invalid={!!error}
                    className={cn(f.mono && "font-mono")}
                    {...register(f.key, { validate: (v) => v.trim().length > 0 || "To pole jest wymagane" })}
                  />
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
              <Sparkles /> Wypełnij przykładem
            </Button>
            <div className="flex gap-2">
              <Button type="button" variant="outline" onClick={() => onOpenChange(false)}>
                Anuluj
              </Button>
              <Button type="submit" disabled={mutation.isPending}>
                {mutation.isPending && <Loader2 className="animate-spin" />}
                Zapisz
              </Button>
            </div>
          </DialogFooter>
        </form>
      </DialogContent>
    </Dialog>
  )
}
