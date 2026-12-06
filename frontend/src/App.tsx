import { useEffect, useState } from "react"
import { BookOpen, Database, HeartPulse } from "lucide-react"
import { Button } from "@/components/ui/button"
import { Tabs, TabsContent, TabsList, TabsTrigger } from "@/components/ui/tabs"
import { RequestLog } from "@/components/RequestLog"
import { ResourcePage } from "@/components/ResourcePage"
import { RESOURCES } from "@/lib/resources"

// The active tab lives in the #hash. Paths like /patients belong to the API, so they are not used as routes.
function useHashTab(defaultTab: string) {
  const read = () => {
    const h = window.location.hash.replace("#", "")
    return RESOURCES.some((r) => r.key === h) ? h : defaultTab
  }
  const [tab, setTab] = useState(read)
  useEffect(() => {
    const onHash = () => setTab(read())
    window.addEventListener("hashchange", onHash)
    return () => window.removeEventListener("hashchange", onHash)
  }, [])
  const change = (t: string) => {
    window.location.hash = t
    setTab(t)
  }
  return [tab, change] as const
}

export default function App() {
  const [tab, setTab] = useHashTab(RESOURCES[0].key)

  return (
    <div className="min-h-screen">
      <header className="sticky top-0 z-30 border-b bg-white/80 backdrop-blur">
        <div className="mx-auto flex h-16 max-w-7xl items-center justify-between px-4 sm:px-6">
          <div className="flex items-center gap-3">
            <div className="rounded-lg bg-primary p-2 text-primary-foreground shadow-sm">
              <HeartPulse className="size-5" />
            </div>
            <div className="leading-tight">
              <h1 className="font-semibold">Clinic</h1>
              <p className="text-xs text-muted-foreground">REST API panel · Object-Oriented Technologies</p>
            </div>
          </div>
          <nav className="flex gap-1">
            <Button variant="ghost" size="sm" asChild>
              <a href="/swagger-ui/index.html" target="_blank" rel="noreferrer">
                <BookOpen /> <span className="hidden sm:inline">Swagger UI</span>
              </a>
            </Button>
            <Button variant="ghost" size="sm" asChild>
              <a href="/h2-console" target="_blank" rel="noreferrer">
                <Database /> <span className="hidden sm:inline">H2 Console</span>
              </a>
            </Button>
          </nav>
        </div>
      </header>

      <main className="mx-auto grid max-w-7xl gap-6 px-4 py-6 sm:px-6 lg:grid-cols-[minmax(0,1fr)_22rem]">
        <Tabs value={tab} onValueChange={setTab} className="min-w-0 gap-4">
          <TabsList className="h-10">
            {RESOURCES.map((r) => (
              <TabsTrigger key={r.key} value={r.key} className="px-4">
                <r.icon /> {r.title}
              </TabsTrigger>
            ))}
          </TabsList>
          {RESOURCES.map((r) => (
            <TabsContent key={r.key} value={r.key}>
              <ResourcePage def={r} />
            </TabsContent>
          ))}
        </Tabs>

        <aside className="min-w-0 lg:pt-14">
          <RequestLog />
        </aside>
      </main>
    </div>
  )
}
