// src/icons.js

// 使用按需加载的方式引入图标
import { CloseOutline, MehOutline, SmileOutline } from '@ant-design/icons'

// 集中管理需要导出的图标
const icons = {
  SmileOutline,
  MehOutline,
  CloseOutline
  // 可以在这里继续添加其他图标
}

// 批量导出所有图标
export const { SmileOutline, MehOutline, CloseOutline } = icons

// 或者直接导出整个对象
export default icons
