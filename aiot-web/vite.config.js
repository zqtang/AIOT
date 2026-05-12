import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import path from 'path'

// 配置Vite构建工具
export default defineConfig({
  // 使用Vue插件
  plugins: [vue()],

  // 配置路径别名
  resolve: {
    alias: {
      '@': path.resolve(__dirname, 'src')
    }
  },

  // 配置开发服务器
  server: {
    port: 3000,  // 开发服务器端口
    host: '0.0.0.0',  // 允许外部访问
    open: true,  // 自动打开浏览器

    // 配置代理解决跨域问题
    proxy: {
      // 代理API请求到后端服务器
      '/api': {
        target: 'http://localhost:8080',  // 后端服务地址
        changeOrigin: true,  // 修改请求Origin
        rewrite: (path) => path.replace(/^\/api/, '')  // 重写路径
      },
      // 代理WebSocket连接（如果需要）
      '/ws': {
        target: 'ws://localhost:8080',
        ws: true
      }
    }
  },

  // 生产环境构建配置
  build: {
    // 输出目录
    outDir: 'dist',
    // 关闭源代码映射以减小打包体积
    sourcemap: false,
    // 静态资源目录
    assetsDir: 'assets',
    // 代码分割配置
    rollupOptions: {
      output: {
        manualChunks: {
          // 将第三方库分离到单独的chunk
          'element-plus': ['element-plus'],
          'echarts': ['echarts']
        }
      }
    }
  }
})