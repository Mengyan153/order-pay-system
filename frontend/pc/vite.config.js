import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import { resolve } from 'node:path'
import { fileURLToPath } from 'node:url'

const root = fileURLToPath(new URL('.', import.meta.url))
export default defineConfig({
  root,
  envDir: resolve(root, '..'),
  publicDir: resolve(root, '../public'),
  plugins: [vue()],
  server: {
    host: '127.0.0.1', port: 5196, strictPort: true,
    fs: { allow: [resolve(root, '..')] },
    proxy: { '/api': { target: process.env.API_TARGET || 'http://127.0.0.1:8098',
      changeOrigin: true, rewrite: path => path.slice(4) } },
  },
  build: {
    outDir: resolve(root, '../../output/pc-web'),
    rollupOptions: { input: { client: resolve(root, 'index.html'), admin: resolve(root, 'admin.html') } },
  },
})
