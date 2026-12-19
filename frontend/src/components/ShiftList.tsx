import { useState } from "react"
import { useMutation, useQueryClient } from "@tanstack/react-query"
import { CalendarX2, Loader2, Trash2 } from "lucide-react"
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
import { Table, TableBody, TableCell, TableHead, TableHeader, TableRow } from "@/components/ui/table"
import { Tooltip, TooltipContent, TooltipTrigger } from "@/components/ui/tooltip"
import { EndpointTag } from "@/components/EndpointTag"
import { api } from "@/api/client"
import { doctorName, formatOffice, formatShiftTerm, formatShortDate, formatTime } from "@/lib/format"
import { notifyError, notifySuccess } from "@/lib/notify"
import { cn } from "@/lib/utils"

/**
 * DoctorShiftResponse (has office, no doctor) or OfficeShiftResponse (has doctor, no office):
 * the details endpoint does not repeat its own record in every shift.
 */
type Shift = { id: number; date: string; startTime: string; endTime: string; doctor?: unknown; office?: unknown }

interface Props {
  /** The shifts field of DoctorDetailsResponse (DoctorShiftResponse[]) / OfficeDetailsResponse (OfficeShiftResponse[]). */
  shifts: unknown
  /** What to show next to the term: the office (in a doctor's details) or the doctor (in an office's details). */
  counterpart: "doctor" | "office"
}

/** Shifts shown in a doctor's or an office's details, with the option to delete them. */
export function ShiftList({ shifts, counterpart }: Props) {
  const queryClient = useQueryClient()
  const [deleteTarget, setDeleteTarget] = useState<Shift | null>(null)

  const rows = [...((shifts as Shift[] | undefined) ?? [])].sort((a, b) =>
    `${a.date}T${a.startTime}`.localeCompare(`${b.date}T${b.startTime}`),
  )

  const counterpartLabel = (s: Shift) => (counterpart === "office" ? formatOffice(s.office) : doctorName(s.doctor))

  const remove = useMutation({
    mutationFn: (shift: Shift) => api<void>("DELETE", `/shifts/${shift.id}`),
    onSuccess: (_, shift) => {
      notifySuccess(`Shift #${shift.id} deleted`, "DELETE", `/shifts/${shift.id}`, 204)
      // The shift disappears from both the doctor's and the office's details.
      for (const key of ["shifts", "doctors", "offices"]) queryClient.invalidateQueries({ queryKey: [key] })
      setDeleteTarget(null)
    },
    onError: (err) => {
      notifyError(err)
      setDeleteTarget(null)
    },
  })

  if (rows.length === 0) {
    return (
      <div className="flex flex-col items-center gap-2 rounded-lg border border-dashed py-8 text-muted-foreground">
        <CalendarX2 className="size-6 opacity-50" />
        <span className="text-sm">No shifts assigned</span>
      </div>
    )
  }

  return (
    <>
      <div className="overflow-hidden rounded-lg border">
        <Table>
          <TableHeader>
            <TableRow className="hover:bg-transparent">
              <TableHead className="w-12 px-3">ID</TableHead>
              <TableHead className="px-3">Day</TableHead>
              <TableHead className="px-3">Hours</TableHead>
              <TableHead className="px-3">{counterpart === "office" ? "Office" : "Doctor"}</TableHead>
              <TableHead className="w-10 px-3" />
            </TableRow>
          </TableHeader>
          <TableBody>
            {rows.map((s) => (
              <TableRow key={s.id}>
                <TableCell className="px-3 font-mono text-muted-foreground">{s.id}</TableCell>
                <TableCell className="px-3">{formatShortDate(s.date)}</TableCell>
                <TableCell className="px-3 font-mono">
                  {formatTime(s.startTime)}–{formatTime(s.endTime)}
                </TableCell>
                <TableCell className={cn("px-3", counterpart === "office" && "font-mono")}>
                  {counterpartLabel(s)}
                </TableCell>
                <TableCell className="px-3 text-right">
                  <Tooltip>
                    <TooltipTrigger asChild>
                      <Button
                        variant="ghost"
                        size="icon"
                        className="size-7 text-destructive hover:bg-destructive/10 hover:text-destructive"
                        onClick={() => setDeleteTarget(s)}
                        aria-label="Delete shift"
                      >
                        <Trash2 />
                      </Button>
                    </TooltipTrigger>
                    <TooltipContent>DELETE /shifts/{s.id}</TooltipContent>
                  </Tooltip>
                </TableCell>
              </TableRow>
            ))}
          </TableBody>
        </Table>
      </div>

      <AlertDialog open={deleteTarget !== null} onOpenChange={(o) => !o && !remove.isPending && setDeleteTarget(null)}>
        <AlertDialogContent>
          <AlertDialogHeader>
            <AlertDialogTitle>Delete shift #{deleteTarget?.id}?</AlertDialogTitle>
            <AlertDialogDescription asChild>
              <div className="flex flex-col gap-2">
                <EndpointTag method="DELETE" path={`/shifts/${deleteTarget?.id ?? ""}`} />
                {deleteTarget && (
                  <span>
                    {formatShiftTerm(deleteTarget)} · {counterpart === "office" ? "office " : ""}
                    {counterpartLabel(deleteTarget)}
                  </span>
                )}
                <span>The doctor and the office become available at this time again. This action cannot be undone.</span>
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
    </>
  )
}
