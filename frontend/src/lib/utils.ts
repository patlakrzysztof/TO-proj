import { clsx, type ClassValue } from "clsx"
import { twMerge } from "tailwind-merge"

export function cn(...inputs: ClassValue[]) {
  return twMerge(clsx(inputs))
}

/** plural(3, "record", "records") → "3 records" */
export function plural(n: number, one: string, many: string) {
  return `${n} ${n === 1 ? one : many}`
}

export function capitalize(s: string) {
  return s.charAt(0).toUpperCase() + s.slice(1)
}
