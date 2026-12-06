import { StrictMode } from "react"
import { createRoot } from "react-dom/client"
import { QueryCache, QueryClient, QueryClientProvider } from "@tanstack/react-query"
import { Toaster } from "sonner"
import { TooltipProvider } from "@/components/ui/tooltip"
import { notifyError } from "@/lib/notify"
import App from "./App"
import "./index.css"

const queryClient = new QueryClient({
  // Błędy zapytań GET pokazujemy jako toast, chyba że komponent obsługuje je sam (meta.silent).
  queryCache: new QueryCache({
    onError: (err, query) => {
      if (!query.meta?.silent) notifyError(err)
    },
  }),
  defaultOptions: {
    queries: { retry: false, refetchOnWindowFocus: false },
    mutations: { retry: false },
  },
})

createRoot(document.getElementById("root")!).render(
  <StrictMode>
    <QueryClientProvider client={queryClient}>
      <TooltipProvider delayDuration={300}>
        <App />
        <Toaster richColors closeButton position="top-right" toastOptions={{ classNames: { description: "whitespace-pre-line font-mono text-xs" } }} />
      </TooltipProvider>
    </QueryClientProvider>
  </StrictMode>,
)
