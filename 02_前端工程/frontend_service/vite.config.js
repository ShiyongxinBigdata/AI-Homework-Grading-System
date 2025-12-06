import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import path from 'path'

// https://vitejs.dev/config/
export default defineConfig({
  plugins: [vue()],
  resolve: {
    alias: {
      '@': path.resolve(__dirname, 'src')
    }
  },
  server: {
    host: '0.0.0.0', // 允许局域网访问，方便手机测试
    port: 3000,
    proxy: {
      '/api': {
        target: 'http://localhost:8900', // 后端地址
        changeOrigin: true,
        // rewrite: (path) => path.replace(/^\/api/, '') // 如果后端 context-path 已经是 /api，则不需要 rewrite
        // 我们后端配置了 server.servlet.context-path: /api，所以请求 http://localhost:8900/api/auth/login 是对的
        // 所以这里不需要 rewrite，或者如果前端发 /api/auth/login，代理转发给 target/api/auth/login
        // 等等，如果 target 是 http://localhost:8900，那么 /api/auth/login -> http://localhost:8900/api/auth/login。这是对的。
      },
      // 代理上传的文件资源 (后端有 context-path /api)
      '/uploads': {
        target: 'http://localhost:8900/api',
        changeOrigin: true
      }
    }
  }
})
