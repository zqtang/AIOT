// Element Plus全中文配置插件
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import zhCn from 'element-plus/dist/locale/zh-cn.mjs'

// 导出Element Plus插件配置
export default (app) => {
  // 使用Element Plus，并设置中文语言包
  app.use(ElementPlus, { locale: zhCn })
}