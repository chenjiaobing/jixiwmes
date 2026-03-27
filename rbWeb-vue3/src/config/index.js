/** init domain config */
//设置全局API_BASE_URL
const API_BASE_URL = import.meta.env.VITE_APP_API_BASE_URL || '/base-boot'
window._CONFIG['domianURL'] = API_BASE_URL
//单点登录地址
window._CONFIG['casPrefixUrl'] = import.meta.env.VITE_APP_CAS_BASE_URL
window._CONFIG['onlinePreviewDomainURL'] =  import.meta.env.VITE_APP_ONLINE_BASE_URL
window._CONFIG['staticDomainURL'] = import.meta.env.VITE_APP_API_STATIC_DOMAIN_URL + '/sys/common/static'
window._CONFIG['staticDomainURL9000'] = import.meta.env.VITE_APP_API_STATIC_DOMAIN_URL9000
window._CONFIG['pdfDomainURL'] = API_BASE_URL + '/sys/common/pdf/pdfPreviewIframe'

console.log(import.meta.env);

// 将配置存储到 window 对象，供全局访问
window._CONFIG['API_BASE_URL'] = API_BASE_URL
window._CONFIG['PROJECT_TYPE'] = import.meta.env.VITE_APP_PROJECT_TYPE
window._CONFIG['PROJECT_WATERMARK'] = import.meta.env.VITE_APP_PROJECT_WATERMARK

// 导出配置供其他模块使用
export const PROJECT_TYPE = import.meta.env.VITE_APP_PROJECT_TYPE
export const PROJECT_WATERMARK = import.meta.env.VITE_APP_PROJECT_WATERMARK
export { API_BASE_URL }
