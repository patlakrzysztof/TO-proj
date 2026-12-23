import type { ReactNode } from "react"
import type { LucideIcon } from "lucide-react"
import { CalendarClock, DoorOpen, Stethoscope, Users } from "lucide-react"
import { ShiftList } from "@/components/ShiftList"
import { plural } from "@/lib/utils"
import { doctorName, formatDate, formatDoctor, formatEnum, formatOffice, formatShiftTerm, formatShortDate, formatTime } from "@/lib/format"
import { samplePatient, sampleDoctor, sampleOffice, sampleShift, SPECIALIZATIONS } from "@/lib/generators"

export { formatEnum } from "@/lib/format"

export type Row = { id: number } & Record<string, unknown>

export interface FieldDef {
  key: string
  label: string
  placeholder?: string
  hint?: string
  mono?: boolean
  /** Renders the form field as a drop-down with these values (e.g. a backend enum). */
  options?: readonly string[]
  /** Formats the value in the table and in the drop-down. */
  format?: (value: unknown) => string
  /** Type of the form input (date and time use the browser's pickers). */
  type?: "text" | "date" | "time"
  /**
   * Renders the form field as a drop-down with records of another resource (e.g. the doctor of a shift).
   * The record's id is sent to the backend as a number.
   */
  ref?: { resource: string; path: string; label: (row: Row) => string }
}

export interface DetailDef {
  key: string
  label: string
  format?: (value: unknown) => string
  mono?: boolean
  /** Shown as a separate section below the fields (e.g. a list of shifts), rendered by this function. */
  section?: (value: unknown) => ReactNode
}

/**
 * Declarative description of a REST resource. Every resource has the same set of endpoints:
 *   GET    {path}?{filter.param}=   list (optionally filtered)
 *   GET    {path}/{id}              details
 *   POST   {path}                   create
 *   DELETE {path}/{id}              delete
 * Adding a new resource = adding a new entry to the RESOURCES array.
 * A resource without a filter only has the plain list endpoint GET {path}.
 */
export interface ResourceDef {
  key: string
  path: string
  title: string
  description: string
  /** singular, lower case, e.g. "patient" (Add patient, Patient … added) */
  singular: string
  icon: LucideIcon
  columns: FieldDef[]
  formFields: FieldDef[]
  filter?: { param: string; label: string; placeholder: string }
  /** Order of the table rows (by default the order returned by the backend). */
  sort?: (a: Row, b: Row) => number
  /** Note in the create dialog about what the backend validates. */
  formNote?: string
  details: DetailDef[]
  displayName: (row: Record<string, unknown>) => string
  /** Sample form data; gets the records loaded for ref fields (key = resource). */
  sample: (refs: Record<string, Row[]>) => Record<string, string>
  /** Other resources whose data change when a record is created or deleted (their queries are refreshed). */
  invalidates?: string[]
}

const GENDER: Record<string, string> = { MALE: "Male", FEMALE: "Female" }

export const RESOURCES: ResourceDef[] = [
  {
    key: "patients",
    path: "/patients",
    title: "Patients",
    description: "Registry of clinic patients. Date of birth, age and gender are derived from the PESEL number.",
    singular: "patient",
    icon: Users,
    // GET /patients returns PatientResponse: id, firstName, lastName, pesel
    columns: [
      { key: "id", label: "ID", mono: true },
      { key: "firstName", label: "First name" },
      { key: "lastName", label: "Last name" },
      { key: "pesel", label: "PESEL", mono: true },
    ],
    formFields: [
      { key: "firstName", label: "First name", placeholder: "Jan" },
      { key: "lastName", label: "Last name", placeholder: "Kowalski" },
      { key: "pesel", label: "PESEL", placeholder: "54102715353", hint: "11 digits with a valid checksum (@PESEL validation)", mono: true },
    ],
    filter: { param: "pesel", label: "PESEL", placeholder: "Search by PESEL…" },
    // GET /patients/{id} returns PatientDetailsResponse: the fields above + birthDate, age, gender
    details: [
      { key: "id", label: "ID", mono: true },
      { key: "firstName", label: "First name" },
      { key: "lastName", label: "Last name" },
      { key: "pesel", label: "PESEL", mono: true },
      { key: "birthDate", label: "Date of birth", format: formatDate },
      { key: "age", label: "Age", format: (v) => plural(Number(v), "year", "years") },
      { key: "gender", label: "Gender", format: (v) => GENDER[String(v)] ?? String(v) },
    ],
    displayName: (r) => `${r.firstName} ${r.lastName}`,
    sample: samplePatient,
  },
  {
    key: "doctors",
    path: "/doctors",
    title: "Doctors",
    description: "Doctors employed at the clinic, identified by their medical license number (PWZ). The PWZ number is shown in the details.",
    singular: "doctor",
    icon: Stethoscope,
    // GET /doctors returns DoctorResponse: id, firstName, lastName, specialization (no PWZ)
    columns: [
      { key: "id", label: "ID", mono: true },
      { key: "firstName", label: "First name" },
      { key: "lastName", label: "Last name" },
      { key: "specialization", label: "Specialization", format: formatEnum },
    ],
    formFields: [
      { key: "firstName", label: "First name", placeholder: "Anna" },
      { key: "lastName", label: "Last name", placeholder: "Nowak" },
      { key: "pwz", label: "PWZ number", placeholder: "5425740", hint: "7 digits, the first one is a check digit (@PWZ validation)", mono: true },
      { key: "specialization", label: "Specialization", placeholder: "Select a specialization…", options: SPECIALIZATIONS, format: formatEnum },
    ],
    filter: { param: "pwz", label: "PWZ", placeholder: "Search by PWZ number…" },
    // GET /doctors/{id} returns DoctorDetailsResponse: id, firstName, lastName, pwz, specialization, shifts
    details: [
      { key: "id", label: "ID", mono: true },
      { key: "firstName", label: "First name" },
      { key: "lastName", label: "Last name" },
      { key: "pwz", label: "PWZ number", mono: true },
      { key: "specialization", label: "Specialization", format: formatEnum },
      { key: "shifts", label: "Shifts", section: (v) => <ShiftList shifts={v} counterpart="office" /> },
    ],
    displayName: (r) => `${r.firstName} ${r.lastName}`,
    sample: sampleDoctor,
  },
  {
    key: "offices",
    path: "/offices",
    title: "Offices",
    description: "Doctor's offices in the clinic, identified by their number.",
    singular: "office",
    icon: DoorOpen,
    columns: [
      { key: "id", label: "ID", mono: true },
      { key: "number", label: "Office number", mono: true },
    ],
    formFields: [{ key: "number", label: "Office number", placeholder: "0-1", mono: true }],
    filter: { param: "number", label: "number", placeholder: "Search by office number…" },
    // GET /offices/{id} returns OfficeDetailsResponse: id, number, shifts
    details: [
      { key: "id", label: "ID", mono: true },
      { key: "number", label: "Office number", mono: true },
      { key: "shifts", label: "Shifts", section: (v) => <ShiftList shifts={v} counterpart="doctor" /> },
    ],
    displayName: (r) => String(r.number),
    sample: sampleOffice,
  },
  {
    key: "shifts",
    path: "/shifts",
    title: "Shifts",
    description:
      "Time slots in which a doctor works in an office. A doctor and an office can each have only one shift at a time; a shift may start exactly when another one ends.",
    singular: "shift",
    icon: CalendarClock,
    // GET /shifts returns ShiftDetailsResponse[]: id, doctor, office, date, startTime, endTime
    columns: [
      { key: "id", label: "ID", mono: true },
      { key: "date", label: "Day", format: formatShortDate },
      { key: "startTime", label: "Start", format: formatTime, mono: true },
      { key: "endTime", label: "End", format: formatTime, mono: true },
      { key: "doctor", label: "Doctor", format: doctorName },
      { key: "office", label: "Office", format: formatOffice, mono: true },
    ],
    // Chronologically: by day, then by start time.
    sort: (a, b) => `${a.date}T${a.startTime}`.localeCompare(`${b.date}T${b.startTime}`),
    // POST /shifts takes CreateShiftRequest: doctorId, officeId, date, startTime, endTime
    formFields: [
      {
        key: "doctorId",
        label: "Doctor",
        placeholder: "Select a doctor…",
        ref: { resource: "doctors", path: "/doctors", label: (r) => `${formatDoctor(r)} (ID ${r.id})` },
      },
      {
        key: "officeId",
        label: "Office",
        placeholder: "Select an office…",
        mono: true,
        ref: { resource: "offices", path: "/offices", label: (r) => `${r.number} (ID ${r.id})` },
      },
      { key: "date", label: "Day", type: "date" },
      { key: "startTime", label: "Start time", type: "time" },
      { key: "endTime", label: "End time", type: "time", hint: "Later than the start time, on the same day" },
    ],
    formNote:
      "Business rules are checked by the backend: an invalid time range returns 400, a missing doctor or office 404, a collision with another shift of the doctor or in the office 409.",
    // GET /shifts/{id} returns ShiftDetailsResponse: id, doctor, office, date, startTime, endTime
    details: [
      { key: "id", label: "ID", mono: true },
      { key: "doctor", label: "Doctor", format: formatDoctor },
      { key: "office", label: "Office", format: formatOffice, mono: true },
      { key: "date", label: "Day", format: formatDate },
      { key: "startTime", label: "Start time", format: formatTime, mono: true },
      { key: "endTime", label: "End time", format: formatTime, mono: true },
    ],
    displayName: (r) => `#${r.id} · ${formatShiftTerm(r)}`,
    sample: sampleShift,
    // A new or deleted shift changes the shift lists in the doctor's and the office's details.
    invalidates: ["doctors", "offices"],
  },
]
