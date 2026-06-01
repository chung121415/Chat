import { fileURLToPath, URL } from 'node:url'

import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import vueDevTools from 'vite-plugin-vue-devtools'

// https://vite.dev/config/
export default defineConfig({
  plugins: [
    vue(),
    vueDevTools(),
  ],
  resolve: {
    alias: {
      '@': fileURLToPath(new URL('./src', import.meta.url))
    },
  },

  // *** PHẦN ĐÃ ĐƯỢC THÊM VÀ CHỈNH SỬA ĐỂ KHẮC PHỤC LỖI GLOBAL ***
  optimizeDeps: {
    esbuildOptions: {
      // Định nghĩa biến 'global' và trỏ nó tới 'globalThis'
      // Đây là bước polyfill cần thiết cho các thư viện cũ như sockjs-client
      define: {
        global: 'globalThis'
      },
    },
  },
  // *************************************************************
})
