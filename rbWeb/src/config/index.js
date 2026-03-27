/** init domain config */
import Vue from 'vue'
//设置全局API_BASE_URL
Vue.prototype.API_BASE_URL = process.env.VUE_APP_API_BASE_URL
window._CONFIG['domianURL'] = Vue.prototype.API_BASE_URL
//单点登录地址
window._CONFIG['casPrefixUrl'] = process.env.VUE_APP_CAS_BASE_URL
window._CONFIG['onlinePreviewDomainURL'] =  process.env.VUE_APP_ONLINE_BASE_URL
window._CONFIG['staticDomainURL'] = process.env.VUE_APP_API_STATIC_DOMAIN_URL + '/sys/common/static'
window._CONFIG['staticDomainURL9000'] = process.env.VUE_APP_API_STATIC_DOMAIN_URL9000
window._CONFIG['pdfDomainURL'] = Vue.prototype.API_BASE_URL+ '/sys/common/pdf/pdfPreviewIframe'

console.log(process.env);
Vue.prototype.PROJECT_TYPE = process.env.VUE_APP_PROJECT_TYPE
Vue.prototype.PROJECT_WATERMARK = process.env.VUE_APP_PROJECT_WATERMARK
