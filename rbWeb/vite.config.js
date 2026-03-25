import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import { resolve } from 'path'
import compression from 'vite-plugin-compression'

const timeStamp = new Date().getTime()
const isProduction = process.env.NODE_ENV === 'production'

// https://vitejs.dev/config/
export default defineConfig({
  plugins: [
    vue(),
    isProduction && compression({
      algorithm: 'gzip',
      test: /\.js$|\.html$|\.json$|\.css/,
      threshold: 10240,
      minRatio: 0.8
    })
  ].filter(Boolean),
  resolve: {
    alias: {
      '@': resolve(__dirname, 'src'),
      '@api': resolve(__dirname, 'src/api'),
      '@assets': resolve(__dirname, 'src/assets'),
      '@comp': resolve(__dirname, 'src/components'),
      '@views': resolve(__dirname, 'src/views'),
      '@layout': resolve(__dirname, 'src/layout'),
      '@static': resolve(__dirname, 'src/static'),
      '@mobile': resolve(__dirname, 'src/modules/mobile')
    }
  },
  css: {
    preprocessorOptions: {
      less: {
        modifyVars: {
          /* less 变量覆盖，用于自定义 ant design 主题 */
          'primary-color': '#5D5FEF',
          'font-color': '#282837',
          'background-color': '#F2F5F8',
          'border-color': '#DBDBDC',
          'link-color': '#5D5FEF',
          'border-radius-base': '10px'
        },
        javascriptEnabled: true,
        additionalData: `@import "${resolve(__dirname, 'public/color.less')}";`
      }
    },
    devSourcemap: true
  },
  server: {
    port: 3000,
    open: true,
    host: '0.0.0.0',
    proxy: {
      '/base-boot': {
        target: 'http://wms.nbjixi.com:9999',
        ws: false,
        changeOrigin: true,
        rewrite: (path) => path.replace(/^\/base-boot/, '')
      }
    }
  },
  build: {
    outDir: 'dist',
    sourcemap: false,
    minify: 'terser',
    terserOptions: {
      compress: {
        drop_console: isProduction
      }
    },
    rollupOptions: {
      output: {
        entryFileNames: `js/[name].${timeStamp}.js`,
        chunkFileNames: `js/[name].${timeStamp}.js`,
        assetFileNames: `css/[name].${timeStamp}.css`,
        manualChunks: (id) => {
          if (id.includes('node_modules')) {
            const packageName = id.match(/[\\/]node_modules[\\/](.*?)([\\/]|$)/)[1]
            return `npm.${packageName.replace('@', '')}`
          }
        }
      }
    }
  }
})
