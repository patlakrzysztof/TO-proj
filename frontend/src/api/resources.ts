import { api } from "@/api/client"
import type { ResourceDef, Row } from "@/lib/resources"

export function listUrl(def: ResourceDef, filter?: string) {
  return filter && def.filter ? `${def.path}?${def.filter.param}=${encodeURIComponent(filter)}` : def.path
}

export const resourceApi = {
  list: (def: ResourceDef, filter?: string) => api<Row[]>("GET", listUrl(def, filter)),
  get: (def: ResourceDef, id: number | string) => api<Row>("GET", `${def.path}/${id}`),
  create: (def: ResourceDef, body: Record<string, unknown>) => api<Row>("POST", def.path, body),
  remove: (def: ResourceDef, id: number | string) => api<void>("DELETE", `${def.path}/${id}`),
}
