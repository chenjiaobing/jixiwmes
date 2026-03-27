import { createI18n } from 'vue-i18n' // 引入vue-i18n多语言包
import zh from './zh-CN.json'
import en from './en-US.json'
import ja from './ja_JP.json'

const DEFAULT_LANG = 'zh' // 默认语言为中文
const LOCALE_KEY = 'Language' // localStorage来存放的key

const locales = { // 引入zh.json以及en.json
    zh,
    en,
    ja,
}

const i18n = createI18n({
    legacy: false, // 使用 Composition API 模式
    locale: DEFAULT_LANG, // 语言标识
    messages: locales, // 语言包
    globalInjection: true, // 全局注入 $t 方法
})

export const setup = lang => { //切换语言的函数
    if(lang == undefined){
        lang = window.localStorage.getItem(LOCALE_KEY)
        if ( locales[lang] == undefined ) {
            lang = DEFAULT_LANG
        }
    }
    window.localStorage.setItem(LOCALE_KEY, lang)
    Object.keys(locales).forEach(item => {
        document.body.classList.remove(`lang-${item}`)
    })
    document.body.classList.add(`lang-${lang}`)
    document.body.setAttribute('lang', lang)

    i18n.global.locale.value = lang
}

setup()
export default i18n