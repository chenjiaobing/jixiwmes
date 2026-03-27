import * as dayjs from "dayjs";

// Vue 3 中全局过滤器已被移除，改为导出函数供组件使用
// 或者在 main.js 中使用 app.config.globalProperties 注册

export function NumberFormat(value) {
  if (!value) {
    return '0'
  }
  let intPartFormat = value.toString().replace(/(\d)(?=(?:\d{3})+$)/g, '$1,') //将整数部分逢三一断
  return intPartFormat
}

export function dayjsFilter(dataStr, pattern = 'YYYY-MM-DD HH:mm:ss') {
  return dayjs(dataStr).format(pattern)
}

export function momentFilter(dataStr, pattern = 'YYYY-MM-DD HH:mm:ss') {
  return dayjs(dataStr).format(pattern)
}

/** 字符串超长截取省略号显示 */
export function ellipsis(value, vlength = 25) {
  if(!value){
    return "";
  }
  console.log('vlength: '+ vlength);
  if (value.length > vlength) {
    return value.slice(0, vlength) + '...'
  }
  return value
}

// 默认导出所有过滤器函数
export default {
  NumberFormat,
  dayjs: dayjsFilter,
  moment: momentFilter,
  ellipsis
}
