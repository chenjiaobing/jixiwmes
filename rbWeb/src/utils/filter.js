import dayjs from 'dayjs'

/** 数字格式化，每三位加逗号 */
export const numberFormat = function (value) {
  if (!value) {
    return '0'
  }
  const intPartFormat = value.toString().replace(/(\d)(?=(?:\d{3})+$)/g, '$1,') // 将整数部分逢三一断
  return intPartFormat
}

/** 日期格式化 */
export const dayjsFormat = function(dataStr, pattern = 'YYYY-MM-DD HH:mm:ss') {
  return dayjs(dataStr).format(pattern)
}

/** 日期格式化（兼容旧的moment命名） */
export const momentFormat = function(dataStr, pattern = 'YYYY-MM-DD HH:mm:ss') {
  return dayjs(dataStr).format(pattern)
}

/** 字符串超长截取省略号显示 */
export const ellipsis = function (value, vlength = 25) {
  if (!value) {
    return ''
  }
  if (value.length > vlength) {
    return value.slice(0, vlength) + '...'
  }
  return value
}

// 导出所有过滤器，方便在组件中统一导入
export default {
  numberFormat,
  dayjsFormat,
  momentFormat,
  ellipsis
}
