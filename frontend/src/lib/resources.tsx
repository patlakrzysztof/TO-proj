import type { LucideIcon } from "lucide-react"
import { DoorOpen, Stethoscope, Users } from "lucide-react"
import { plural } from "@/lib/utils"
import { samplePatient, sampleDoctor, sampleOffice } from "@/lib/generators"

export type Row = { id: number } & Record<string, unknown>

export interface FieldDef {
  key: string
  label: string
  placeholder?: string
  hint?: string
  mono?: boolean
}

export interface DetailDef {
  key: string
  label: string
  format?: (value: unknown) => string
  mono?: boolean
}

/**
 * Deklaratywny opis zasobu REST. Każdy zasób ma ten sam zestaw endpointów:
 *   GET    {path}?{filter.param}=   lista (opcjonalnie filtrowana)
 *   GET    {path}/{id}              szczegóły
 *   POST   {path}                   utworzenie
 *   DELETE {path}/{id}              usunięcie
 * Dodanie nowego zasobu = nowy wpis w tablicy RESOURCES.
 */
export interface ResourceDef {
  key: string
  path: string
  title: string
  description: string
  /** biernik l.poj., np. „pacjenta” (Dodano pacjenta…) */
  accusative: string
  icon: LucideIcon
  columns: FieldDef[]
  formFields: FieldDef[]
  filter: { param: string; label: string; placeholder: string }
  details: DetailDef[]
  displayName: (row: Record<string, unknown>) => string
  sample: () => Record<string, string>
}

const GENDER: Record<string, string> = { MALE: "Mężczyzna", FEMALE: "Kobieta" }

export const RESOURCES: ResourceDef[] = [
  {
    key: "patients",
    path: "/patients",
    title: "Pacjenci",
    description: "Rejestr pacjentów przychodni. Data urodzenia, wiek i płeć są wyliczane z numeru PESEL.",
    accusative: "pacjenta",
    icon: Users,
    columns: [
      { key: "id", label: "ID", mono: true },
      { key: "firstName", label: "Imię" },
      { key: "lastName", label: "Nazwisko" },
      { key: "pesel", label: "PESEL", mono: true },
    ],
    formFields: [
      { key: "firstName", label: "Imię", placeholder: "Jan" },
      { key: "lastName", label: "Nazwisko", placeholder: "Kowalski" },
      { key: "pesel", label: "PESEL", placeholder: "54102715353", hint: "11 cyfr z poprawną sumą kontrolną (walidacja @PESEL)", mono: true },
    ],
    filter: { param: "pesel", label: "PESEL", placeholder: "Szukaj po PESEL…" },
    details: [
      { key: "id", label: "ID", mono: true },
      { key: "firstName", label: "Imię" },
      { key: "lastName", label: "Nazwisko" },
      { key: "pesel", label: "PESEL", mono: true },
      { key: "birthDate", label: "Data urodzenia", format: (v) => (v ? new Date(String(v)).toLocaleDateString("pl-PL") : "-") },
      { key: "age", label: "Wiek", format: (v) => plural(Number(v), "rok", "lata", "lat") },
      { key: "gender", label: "Płeć", format: (v) => GENDER[String(v)] ?? String(v) },
    ],
    displayName: (r) => `${r.firstName} ${r.lastName}`,
    sample: samplePatient,
  },
  {
    key: "doctors",
    path: "/doctors",
    title: "Lekarze",
    description: "Lekarze zatrudnieni w przychodni, identyfikowani numerem prawa wykonywania zawodu (PWZ).",
    accusative: "lekarza",
    icon: Stethoscope,
    columns: [
      { key: "id", label: "ID", mono: true },
      { key: "firstName", label: "Imię" },
      { key: "lastName", label: "Nazwisko" },
      { key: "pwz", label: "PWZ", mono: true },
      { key: "specialization", label: "Specjalizacja" },
    ],
    formFields: [
      { key: "firstName", label: "Imię", placeholder: "Anna" },
      { key: "lastName", label: "Nazwisko", placeholder: "Nowak" },
      { key: "pwz", label: "Numer PWZ", placeholder: "5425740", hint: "7 cyfr, pierwsza to cyfra kontrolna (walidacja @PWZ)", mono: true },
      { key: "specialization", label: "Specjalizacja", placeholder: "Kardiologia" },
    ],
    filter: { param: "pwz", label: "PWZ", placeholder: "Szukaj po numerze PWZ…" },
    details: [
      { key: "id", label: "ID", mono: true },
      { key: "firstName", label: "Imię" },
      { key: "lastName", label: "Nazwisko" },
      { key: "pwz", label: "Numer PWZ", mono: true },
      { key: "specialization", label: "Specjalizacja" },
    ],
    displayName: (r) => `${r.firstName} ${r.lastName}`,
    sample: sampleDoctor,
  },
  {
    key: "offices",
    path: "/offices",
    title: "Gabinety",
    description: "Gabinety lekarskie w przychodni, identyfikowane numerem.",
    accusative: "gabinet",
    icon: DoorOpen,
    columns: [
      { key: "id", label: "ID", mono: true },
      { key: "number", label: "Numer gabinetu", mono: true },
    ],
    formFields: [{ key: "number", label: "Numer gabinetu", placeholder: "0-1", mono: true }],
    filter: { param: "number", label: "numer", placeholder: "Szukaj po numerze gabinetu…" },
    details: [
      { key: "id", label: "ID", mono: true },
      { key: "number", label: "Numer gabinetu", mono: true },
    ],
    displayName: (r) => `nr ${r.number}`,
    sample: sampleOffice,
  },
]
