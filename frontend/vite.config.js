import vue from '@vitejs/plugin-vue'
import { defineConfig, loadEnv } from 'vite'

export default defineConfig(({ mode }) => {
  const env = loadEnv(mode, process.cwd(), '')
  const target = env.API_TARGET || (mode === 'demo' ? 'http://127.0.0.1:8089' : 'http://127.0.0.1:8088')
  const proxy = { '/api': { target, changeOrigin: true, rewrite: path => path.slice(4) } }
  return {
    plugins: [vue()],
    server: { host: '127.0.0.1', port: 5188, proxy },
    preview: { host: '127.0.0.1', proxy },
  }
})
