import react from '@vitejs/plugin-react'
import { defineConfig } from 'vite'

export default defineConfig({
  plugins: [react()],
  // Em desenvolvimento, /api vai para o Spring; em produção quem faz isso é o nginx.
  server: { proxy: { '/api': 'http://localhost:8080' } },
})
