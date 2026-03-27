import { defineConfig, loadEnv } from 'vite'
import vue from '@vitejs/plugin-vue'
import vueJsx from '@vitejs/plugin-vue-jsx'
import legacy from '@vitejs/plugin-legacy'
import Components from 'unplugin-vue-components/vite'
import AutoImport from 'unplugin-auto-import/vite'
import viteCompression from 'vite-plugin-compression'
import path from 'path'

// 配置Vue 3兼容模式
const vueConfig = {
  template: {
    compilerOptions: {
      // 不要将任何元素视为原生 HTML 元素
      isCustomElement: () => false,
      // 配置Vue 3兼容模式
      compatConfig: {
        MODE: 2
      }
    }
  }
}

// https://vitejs.dev/config/
export default defineConfig(({ mode }) => {
  const env = loadEnv(mode, process.cwd())
  
  return {
    base: './',
    define: {
      // 为了兼容 @jeecg/antd-online-mini 插件
      'Vue': 'window.Vue'
    },
    plugins: [
      vue(vueConfig),
      vueJsx(),
      // 为 @jeecg/antd-online-mini 插件注入 Vue 对象
      {
        name: 'inject-vue',
        transform(code, id) {
          if (id.includes('@jeecg/antd-online-mini')) {
            return {
              code: `import * as Vue from 'vue'; window.Vue = Vue; ${code}`,
              map: null
            };
          }
          return null;
        }
      },
      // 浏览器兼容性支持
      legacy({
        targets: ['> 1%', 'last 2 versions', 'not dead'],
        additionalLegacyPolyfills: ['regenerator-runtime/runtime']
      }),
      // 自动导入组件
      Components({
        dirs: ['src/components'],
        extensions: ['vue'],
        deep: true,
        dts: 'src/types/components.d.ts'
      }),
      // 自动导入 Vue 和 Pinia API
      AutoImport({
        imports: ['vue', 'pinia'],
        dts: 'src/types/auto-imports.d.ts'
      }),
      // Gzip 压缩
      viteCompression({
        threshold: 10240
      })
    ],
    resolve: {
      alias: {
        '@': path.resolve(__dirname, 'src'),
        '@api': path.resolve(__dirname, 'src/api'),
        '@assets': path.resolve(__dirname, 'src/assets'),
        '@comp': path.resolve(__dirname, 'src/components'),
        '@views': path.resolve(__dirname, 'src/views'),
        '@layout': path.resolve(__dirname, 'src/layout'),
        '@static': path.resolve(__dirname, 'src/static'),
        '@mobile': path.resolve(__dirname, 'src/modules/mobile')
      },
      extensions: ['.js', '.jsx', '.json', '.vue']
    },
    server: {
      port: 3000,
      force: true,
      proxy: {
        '/base-boot': {
          target: 'http://localhost:9999',
          ws: false,
          changeOrigin: true
        }
      }
    },
    build: {
      outDir: 'dist',
      assetsDir: 'static',
      sourcemap: false,
      chunkSizeWarningLimit: 1500,
      rollupOptions: {
        output: {
          manualChunks: {
            'vendor-vue': ['vue', 'vue-router', 'pinia'],
            'vendor-antd': ['ant-design-vue'],
            'vendor-echarts': ['echarts'],
            'vendor-three': ['three']
          }
        }
      },
      cssCodeSplit: true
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
          javascriptEnabled: true,
          additionalData: `@import "${path.resolve(__dirname, 'public/color.less')}";`
        }
      }
    },
    optimizeDeps: {
      include: [
        'vue',
        'vue-router',
        'pinia',
        'ant-design-vue',
        'axios',
        'dayjs',
        'echarts',
        'lodash.get',
        'lodash.pick'
      ],
      exclude: [
        'src/components/ETable/ETable.vue',
        'src/components/jeecg/JSuperQuery.vue',
        'src/components/jeecg/JSuperQuery2.vue'
      ]
    }
  }
})
