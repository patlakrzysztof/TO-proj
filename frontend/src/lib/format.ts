// Formatting of values returned by the backend (tables, details, toasts).

/** GENERAL_PRACTITIONER → "General practitioner" */
export const formatEnum = (v: unknown) => (v ? String(v).charAt(0) + String(v).slice(1).toLowerCase().replaceAll("_", " ") : "-")

/** "2026-12-21" is a LocalDate, so it is read as a local date (not as UTC midnight). */
const toLocalDate = (v: unknown) => new Date(`${String(v)}T00:00`)

/** "2026-12-21" → "21 December 2026" */
export const formatDate = (v: unknown) =>
  v ? toLocalDate(v).toLocaleDateString("en-GB", { day: "numeric", month: "long", year: "numeric" }) : "-"

/** "2026-12-21" → "Mon, 21 Dec 2026" */
export const formatShortDate = (v: unknown) =>
  v ? toLocalDate(v).toLocaleDateString("en-GB", { weekday: "short", day: "numeric", month: "short", year: "numeric" }) : "-"

/** LocalTime "08:00" / "08:00:00" → "08:00" */
export const formatTime = (v: unknown) => (v ? String(v).slice(0, 5) : "-")

type Obj = Record<string, unknown>
const isObj = (v: unknown): v is Obj => typeof v === "object" && v !== null

/** DoctorResponse → "Anna Nowak" */
export const doctorName = (v: unknown) => (isObj(v) ? `${v.firstName} ${v.lastName}` : "-")

/** DoctorResponse → "Anna Nowak · Surgeon" */
export const formatDoctor = (v: unknown) => (isObj(v) ? `${doctorName(v)} · ${formatEnum(v.specialization)}` : "-")

/** OfficeResponse → "0-1" */
export const formatOffice = (v: unknown) => (isObj(v) ? String(v.number) : "-")

/** ShiftDetailsResponse → "Mon, 21 Dec 2026, 08:00–13:00" */
export const formatShiftTerm = (s: Obj) => `${formatShortDate(s.date)}, ${formatTime(s.startTime)}–${formatTime(s.endTime)}`
