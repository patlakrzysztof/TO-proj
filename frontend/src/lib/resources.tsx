import type { LucideIcon } from "lucide-react"
import { DoorOpen, Stethoscope, Users } from "lucide-react"
import { plural } from "@/lib/utils"
import { samplePatient, sampleDoctor, sampleOffice, SPECIALIZATIONS } from "@/lib/generators"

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
}

export interface DetailDef {
  key: string
  label: string
  format?: (value: unknown) => string
  mono?: boolean
}

/**
 * Declarative description of a REST resource. Every resource has the same set of endpoints:
 *   GET    {path}?{filter.param}=   list (optionally filtered)
 *   GET    {path}/{id}              details
 *   POST   {path}                   create
 *   DELETE {path}/{id}              delete
 * Adding a new resource = adding a new entry to the RESOURCES array.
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
  filter: { param: string; label: string; placeholder: string }
  details: DetailDef[]
  displayName: (row: Record<string, unknown>) => string
  sample: () => Record<string, string>
}

const GENDER: Record<string, string> = { MALE: "Male", FEMALE: "Female" }

/** GENERAL_PRACTITIONER → "General practitioner" */
export const formatEnum = (v: unknown) => (v ? String(v).charAt(0) + String(v).slice(1).toLowerCase().replaceAll("_", " ") : "-")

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
      {
        key: "birthDate",
        label: "Date of birth",
        format: (v) => (v ? new Date(String(v)).toLocaleDateString("en-GB", { day: "numeric", month: "long", year: "numeric" }) : "-"),
      },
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
    // GET /doctors/{id} returns DoctorDetailsResponse: id, firstName, lastName, pwz, specialization
    details: [
      { key: "id", label: "ID", mono: true },
      { key: "firstName", label: "First name" },
      { key: "lastName", label: "Last name" },
      { key: "pwz", label: "PWZ number", mono: true },
      { key: "specialization", label: "Specialization", format: formatEnum },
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
    details: [
      { key: "id", label: "ID", mono: true },
      { key: "number", label: "Office number", mono: true },
    ],
    displayName: (r) => String(r.number),
    sample: sampleOffice,
  },
]
