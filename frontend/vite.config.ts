import path from "node:path"
import { defineConfig } from "vite"
import react from "@vitejs/plugin-react"
import tailwindcss from "@tailwindcss/vite"

const backend = "http://localhost:8080"

export default defineConfig({
  plugins: [react(), tailwindcss()],
  resolve: {
    alias: { "@": path.resolve(import.meta.dirname, "./src") },
  },
  build: { chunkSizeWarningLimit: 800 },
  server: {
    proxy: {
      "/patients": backend,
      "/doctors": backend,
      "/offices": backend,
      "/shifts": backend,
      "/swagger-ui": backend,
      "/v3": backend,
      "/h2-console": backend,
    },
  },
})
