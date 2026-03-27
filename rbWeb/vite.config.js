import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import vueJsx from '@vitejs/plugin-vue-jsx'
import { fileURLToPath } from 'url'

// https://vitejs.dev/config/
export default defineConfig({
  plugins: [vue(), vueJsx()],
  esbuild: {
    loader: {
      '.js': 'jsx'
    },
    include: /\.(js|vue)$/,
    exclude: /node_modules/
  },
  resolve: {
    alias: {
      '@': fileURLToPath(new URL('./src', import.meta.url)),
      '@api': fileURLToPath(new URL('./src/api', import.meta.url)),
      '@assets': fileURLToPath(new URL('./src/assets', import.meta.url)),
      '@comp': fileURLToPath(new URL('./src/components', import.meta.url)),
      '@views': fileURLToPath(new URL('./src/views', import.meta.url)),
      '@layout': fileURLToPath(new URL('./src/layout', import.meta.url)),
      '@static': fileURLToPath(new URL('./src/static', import.meta.url)),
      '@mobile': fileURLToPath(new URL('./src/modules/mobile', import.meta.url))
    }
  },
  optimizeDeps: {
    include: ['vue', 'ant-design-vue', 'axios', 'echarts', 'vxe-table', 'v-viewer', 'vue-ls']
  },
  server: {
    port: 3000,
    proxy: {
      '/base-boot': {
        target: 'http://localhost:9999', // 请求本地 base-boot 后台项目
        ws: false,
        changeOrigin: true
      }
    }
  },
  build: {
    outDir: 'dist',
    assetsDir: 'static',
    sourcemap: false,
    rollupOptions: {
      output: {
        manualChunks: {
          'ant-design-vue': ['ant-design-vue'],
          'echarts': ['echarts'],
          'vxe-table': ['vxe-table']
        }
      }
    }
  },
  css: {
    preprocessorOptions: {
      less: {
        modifyVars: {
          'primary-color': '#5D5FEF',
          'font-color': '#282837',
          'background-color': '#F2F5F8',
          'border-color': '#DBDBDC',
          'link-color': '#5D5FEF',
          'border-radius-base': '10px'
        },
        javascriptEnabled: true
      }
    }
  }
})
