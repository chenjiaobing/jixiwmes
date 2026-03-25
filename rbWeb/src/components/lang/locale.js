import { createI18n } from 'vue-i18n'

const DEFAULT_LANG = 'zh'
const LOCALE_KEY = 'Language'

// 导入语言包
const locales = {
  zh: () => import('./zh-CN.json'),
  en: () => import('./en-US.json'),
  ja: () => import('./ja_JP.json')
}

// 创建i18n实例
const i18n = createI18n({
  legacy: false, // 使用组合式API
  locale: DEFAULT_LANG,
  fallbackLocale: DEFAULT_LANG,
  messages: {}
})

// 加载语言包
const loadLocaleMessages = async (lang) => {
  if (!i18n.global.messages[lang]) {
    const messages = await locales[lang]()
    i18n.global.setLocaleMessage(lang, messages.default || messages)
  }
}

export const setup = async (lang) => {
  // 在此判断lang的值，如果未定义，则从localStorage获取
  if (lang == undefined) {
    lang = window.localStorage.getItem(LOCALE_KEY)
    if (!locales[lang]) {
      lang = DEFAULT_LANG
    }
  }
  
  // 若lang有值，那么存入localStorage中
  window.localStorage.setItem(LOCALE_KEY, lang)
  
  // 切换body的lang类
  Object.keys(locales).forEach(item => {
    document.body.classList.remove(`lang-${item}`)
  })
  document.body.classList.add(`lang-${lang}`)
  document.body.setAttribute('lang', lang)
  
  // 加载语言包并设置当前语言
  await loadLocaleMessages(lang)
  i18n.global.locale.value = lang
}

// 初始化调用
setup()

export default i18n
