<template>
  <div>
    <!-- MG 类型登录界面 -->
    <div class="formBT" v-if="PROJECT_TYPE === 'MG'">
      <img src="@/assets/MGloso.png" alt="" class="MGloso">
      <img src="@/assets/Shipporotitle.png" alt="" class="Shipporotitle">
      <a-form
        :model="formData"
        :rules="validatorRules"
        ref="formRef"
        class="formBT_login"
        id="formLogin"
      >
        <a-form-item name="username">
          <a-input
            size="large"
            v-model:value="formData.username"
            type="text"
            :placeholder="t('Username')"
          >
          </a-input>
        </a-form-item>
        <a-form-item name="password" class="input">
          <a-input
            v-model:value="formData.password"
            size="large"
            type="password"
            autocomplete="false"
            :placeholder="t('Password')"
          >
          </a-input>
        </a-form-item>
        <a-form-item class="input">
          <a-list-item class="language-box2">
            <a-select
              size="small"
              v-model:value="currentLanguage"
              @change="handleLanguageChange"
              dropdown-class-name="language-box2-langValue"
            >
              <a-select-option value="zh">{{ t('中文') }}</a-select-option>
              <a-select-option value="en">{{ t('英文') }}</a-select-option>
            </a-select>
          </a-list-item>
        </a-form-item>
        <a-form-item>
          <a-button
            size="large"
            type="primary"
            html-type="submit"
            class="login-button"
            :loading="loginBtn"
            @click.stop.prevent="handleSubmit"
            :disabled="loginBtn"
          >{{ t('confirm') }}</a-button>
        </a-form-item>
      </a-form>
      <p>{{ Copyright || '' }}</p>
    </div>

    <!-- BDT 类型登录界面 -->
    <div class="formBT" v-else-if="PROJECT_TYPE === 'BDT'">
      <div class="dowImgBoy2">
        <div class="language-box1" @mouseenter="mouseenteDow" @mouseleave="mouseleaveDow" v-if="!BDTurl">
          <img src="@/assets/PDAdowImg.png" alt="">
        </div>
        <div class="dowImg2" v-show="dowFlag">
          <vue-qr
            :text="dowFlagImg"
            style="height: 200px; width: 200px"
            :margin="0"
            ondragstart="return false;"
          ></vue-qr>
        </div>
      </div>
      <h1 class="loginName2">{{ appStore.logoName }}</h1>
      <a-form
        :model="formData"
        :rules="validatorRules"
        ref="formRef"
        class="formBT_login"
        id="formLogin"
      >
        <a-form-item name="username">
          <a-input
            size="large"
            v-model:value="formData.username"
            type="text"
            :placeholder="t('Username')"
          >
          </a-input>
        </a-form-item>
        <a-form-item name="password" class="input">
          <a-input
            v-model:value="formData.password"
            size="large"
            type="password"
            autocomplete="false"
            :placeholder="t('Password')"
          >
          </a-input>
        </a-form-item>
        <a-form-item class="input">
          <a-list-item class="language-box2">
            <a-select
              size="small"
              v-model:value="currentLanguage"
              @change="handleLanguageChange"
              dropdown-class-name="language-box2-langValue"
            >
              <a-select-option value="zh">{{ t('中文') }}</a-select-option>
              <a-select-option value="en">{{ t('英文') }}</a-select-option>
            </a-select>
          </a-list-item>
        </a-form-item>
        <a-form-item>
          <a-button
            size="large"
            type="primary"
            html-type="submit"
            class="login-button"
            :loading="loginBtn"
            @click.stop.prevent="handleSubmit"
            :disabled="loginBtn"
          >{{ t('confirm') }}</a-button>
        </a-form-item>
      </a-form>
      <p>{{ Copyright || '' }}</p>
    </div>

    <!-- 默认登录界面 -->
    <div v-else>
      <div class="main2" v-if="!BDTurl">
        <a-list-item class="language-box">
          <a-select
            size="small"
            style="width: 80px"
            v-model:value="currentLanguage"
            @change="handleLanguageChange"
          >
            <a-select-option value="zh">{{ t('中文') }}</a-select-option>
            <a-select-option value="en">{{ t('英文') }}</a-select-option>
          </a-select>
        </a-list-item>
        <div class="dowImgBoy">
          <div class="language-box1" @mouseenter="mouseenteDow" @mouseleave="mouseleaveDow" v-if="!BDTurl">
            PDA下载
          </div>
          <div class="dowImg" v-show="dowFlag">
            <vue-qr
              :text="dowFlagImg"
              style="height: 200px; width: 200px"
              :margin="0"
              ondragstart="return false;"
            ></vue-qr>
          </div>
        </div>

        <a-form
          :model="formData"
          :rules="validatorRules"
          ref="formRef"
          class="user-layout-login"
          id="formLogin"
        >
          <a-form-item>
            <div class="title">{{ appStore.logoName }}</div>
          </a-form-item>
          <a-form-item name="username">
            <a-input
              size="large"
              v-model:value="formData.username"
              type="text"
              :placeholder="t('accountName')"
            >
              <template #prefix>
                <a-icon type="user" :style="{ color: 'rgba(0,0,0,.25)' }" />
              </template>
            </a-input>
          </a-form-item>

          <a-form-item name="password" class="input">
            <a-input
              v-model:value="formData.password"
              size="large"
              type="password"
              autocomplete="false"
              :placeholder="t('password')"
            >
              <template #prefix>
                <a-icon type="lock" :style="{ color: 'rgba(0,0,0,.25)' }" />
              </template>
            </a-input>
          </a-form-item>
          <a-form-item style="margin-top: 24px">
            <a-button
              size="large"
              type="primary"
              html-type="submit"
              class="login-button"
              :loading="loginBtn"
              @click.stop.prevent="handleSubmit"
              :disabled="loginBtn"
            >{{ t('confirm') }}</a-button>
          </a-form-item>
        </a-form>
      </div>
    </div>

    <!-- 加载界面 -->
    <div id="loader-wrapper" style="display: none;">
      <div id="loader"></div>
      <div class="loader-section section-left"></div>
      <div class="loader-section section-right"></div>
      <div class="load_title">{{ `正在加载 ${appStore.logoName}平台,请耐心等待` }}</div>
    </div>

    <!-- 两步验证码 -->
    <two-step-captcha
      v-if="requiredTwoStepCaptcha"
      :visible="stepCaptchaVisible"
      @success="stepCaptchaSuccess"
      @cancel="stepCaptchaCancel"
    ></two-step-captcha>

    <!-- 租户选择 -->
    <login-select-tenant ref="loginSelect" @success="loginSelectOk"></login-select-tenant>

    <!-- 第三方登录 -->
    <third-login ref="thirdLogin"></third-login>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, inject, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { message, notification } from 'ant-design-vue'
import { useUserStore } from '@/stores/user'
import useAppStore from '@/stores/app'
import { timeFix } from '@/utils/util'
import { ACCESS_TOKEN, USER_INFO } from '@/store/mutation-types'
import { postAction, getAction } from '@/api/manage'
import TwoStepCaptcha from '@/components/tools/TwoStepCaptcha.vue'
import ThirdLogin from './third/ThirdLogin.vue'
import LoginSelectTenant from './LoginSelectTenant.vue'
import { setup as setupI18n } from '@/components/lang/locale'
import { updateTheme } from '@/components/tools/setting'
import config from '@/defaultSettings'
import { ajaxGetDictItems } from '@/api/api'

// 组件引用
const LoginSelectTenantComp = LoginSelectTenant
const TwoStepCaptchaComp = TwoStepCaptcha
const ThirdLoginComp = ThirdLogin

// 注入 reload 方法
const reload = inject('reload')

// 路由
const router = useRouter()

// 状态管理
const userStore = useUserStore()
const appStore = useAppStore()

// i18n
const { t } = useI18n()

// 响应式数据
const formRef = ref(null)
const loginBtn = ref(false)
const loginType = ref(0)
const requiredTwoStepCaptcha = ref(false)
const stepCaptchaVisible = ref(false)
const BDTurl = ref('')
const dowFlag = ref(false)
const dowFlagImg = ref('')
const Copyright = ref('')
const languageType = ref('')
const currentUsername = ref('')
const currdatetime = ref(Date.now())
const randCodeImage = ref('')
const requestCodeSuccess = ref(false)

// 表单数据
const formData = reactive({
  username: '',
  password: '',
  rememberMe: false
})

// 当前语言
const currentLanguage = ref(localStorage.getItem('Language') || 'zh')

// 处理用户名或邮箱验证
const handleUsernameOrEmail = (rule, value) => {
  const regex = /^([a-zA-Z0-9_-])+@([a-zA-Z0-9_-])+((\.[a-zA-Z0-9_-]{2,3}){1,2})$/
  if (regex.test(value)) {
    loginType.value = 0
  } else {
    loginType.value = 1
  }
  return Promise.resolve()
}

// 表单验证规则
const validatorRules = reactive({
  username: [
    { required: true, message: t('accountName') + '!', trigger: 'blur' },
    { validator: handleUsernameOrEmail, trigger: 'blur' }
  ],
  password: [
    { required: true, message: t('password') + '!', trigger: 'blur' }
  ]
})

// 项目类型 (从环境变量获取)
const PROJECT_TYPE = computed(() => import.meta.env.VITE_PROJECT_TYPE || '')

// 语言切换
const handleLanguageChange = (lang) => {
  localStorage.setItem('Language', lang)
  appStore.setLanguage(lang)
  // @ts-ignore
  window.$i18n.locale = lang
  setupI18n(lang)
  reload()
  message.success(t('操作成功'))
}

// 处理登录提交
const handleSubmit = async () => {
  if (!formRef.value) return

  try {
    loginBtn.value = true
    await formRef.value.validate()

    // 登录参数
    const loginParams = {
      username: formData.username,
      password: formData.password,
      remember_me: formData.rememberMe
    }

    // 调用登录接口
    const res = await userStore.Login(loginParams)

    // 主题更新
    if (appStore.color === config.primaryColor) {
      appStore.toggleColor('#F2F5F8')
      updateTheme('#F2F5F8')
    } else {
      appStore.toggleColor(appStore.color)
      updateTheme(appStore.color)
    }

    // 系统类型处理
    let System = 'WMS'
    const sysRoles = res.result.userInfo.sysRoles.map(item => item.roleCode)
    if (sysRoles.includes('OMS')) {
      System = 'OMS'
    }

    appStore.setSystemPattern(System)
    localStorage.setItem('SystemPattern', System)

    // 显示租户选择
    if (loginSelectRef.value) {
      loginSelectRef.value.show(res.result)
    }
  } catch (err) {
    console.error('登录失败:', err)
    notification.error({
      message: t('fail'),
      description: err.message || t('error-request'),
      duration: 4
    })
    loginBtn.value = false
  }
}

// 登录成功处理
const loginSuccess = () => {
  const url = BDTurl.value ? BDTurl.value : '/dashboard/analysis'
  router.push({ path: '/dashboard/analysis' }).catch(() => {
    console.log('登录跳转首页出错')
  })
  notification.success({
    message: '欢迎',
    description: `${timeFix()}，欢迎回来`
  })
}

// 单步登录处理
const singleStepLogin = () => {
  // 第三方跳转后直接跳过输入账号密码过程，通过唯一码获取用户后直接登录
  const BDTcodeUrl = userStore.BDTcodeUrl
  // 先检查BDTcodeUrl是否存在，再访问其属性
  if (!BDTcodeUrl || !BDTcodeUrl.code || !BDTcodeUrl.languageType) return

  let lang = BDTcodeUrl.languageType
  if (BDTcodeUrl.languageType === 'cn') {
    lang = 'zh'
  }

  BDTurl.value = BDTcodeUrl.url
  languageType.value = lang

  getAction('/busi/callinginterface/getCodeUser', { code: BDTcodeUrl.code }).then((res) => {
    if (res.success) {
      formData.username = res.result.employeeCode
      formData.password = '123456'
      handleSubmit()
    } else {
      message.error(t(res.message))
      getDictItems('loginWEB')
    }
  }).catch(() => {
    getDictItems('loginWEB')
  })
}

// 获取字典项
const getDictItems = (dictCode) => {
  ajaxGetDictItems(dictCode, null).then((res) => {
    if (res.success) {
      window.open(res.result[0].title, '_self')
    }
  })
}

// 初始化字典配置 - 延迟加载，避免阻塞页面渲染
const initDictConfig = () => {
  // 延迟初始化版权信息，优先保证页面快速渲染
  setTimeout(() => {
    getAction('/sys/dict/getDictItems/alternate_unit').then(res => {
      if (res.success && res.result) {
        Copyright.value = res.result[0]?.value || ''
      }
    }).catch(() => {
      // 使用默认版权信息
      Copyright.value = ''
    })
  }, 500)

  // 延迟获取下载链接
  setTimeout(() => {
    getAction('/sys/dict/getDictText/version_info/path').then(res => {
      if (res.success) {
        dowFlagImg.value = res.result
      }
    }).catch(() => {
      // 下载链接获取失败不影响登录功能
      console.log('下载链接获取失败')
    })
  }, 1000)
}

// 两步验证码成功
const stepCaptchaSuccess = () => {
  loginSuccess()
}

// 两步验证码取消
const stepCaptchaCancel = () => {
  userStore.Logout().then(() => {
    loginBtn.value = false
    stepCaptchaVisible.value = false
  })
}

// 租户选择成功
const loginSelectOk = () => {
  loginSuccess()
}

// 鼠标移入下载区域
const mouseenteDow = () => {
  dowFlag.value = true
}

// 鼠标移出下载区域
const mouseleaveDow = () => {
  dowFlag.value = false
}

// 组件引用
const loginSelectRef = ref(null)
const thirdLoginRef = ref(null)

// 生命周期
onMounted(() => {
  // 初始化字典
  initDictConfig()

  // 单步登录处理
  singleStepLogin()

  // 清除旧的 access token
  localStorage.removeItem(ACCESS_TOKEN)
})
</script>

<style lang="less">
.formBT {
  width: 380px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-direction: column;
  padding: 45px 39px 10px 39px;
  box-sizing: content-box;

  .MGloso {
    width: 105px;
    height: 62.74px;
  }

  .Shipporotitle {
    width: 80%;
    height: 60px;
    margin: 10px auto 0px;
  }

  .formBT_login {
    width: 100%;
    margin: 10px 0;
  }

  input {
    height: 50px;
    border-radius: 40px;
    padding: 0 20px;
  }

  p {
    font-weight: 400;
    font-size: 16px;
    line-height: 43px;
    color: #999C9F;
    margin-top: 40px;
  }

  .login-button {
    background: linear-gradient(270deg, #1AE4CC 0%, #5D5FEF 100%);
    width: 100%;
    height: 50px;
    border-radius: 40px;
  }

  .title {
    font-size: 38px;
  }

  .ant-form-item {
    margin-top: 20px;
  }

  .language-box2 {
    width: 100%;
    height: 100%;
    padding: 0 !important;
    border-radius: 40px;

    :deep(.ant-select-dropdown) {
      min-width: 10% !important;
    }

    :deep(.ant-select-selector) {
      height: 50px !important;
      border-radius: 40px;
      background: rgba(102, 104, 106, 0.2);
      overflow: hidden;

      .ant-select-selection-item {
        line-height: 50px;
        text-align: center;
        font-size: 16px;
        font-weight: 700;
      }
    }
  }
}

.BDTcode {
  width: 100vw;
  height: 100vh;
  background: #fff;
  position: fixed;
  top: 0;
  left: 0;

  h1 {
    position: absolute;
    top: 50%;
    left: 50%;
    transform: translate(-50%, -50%);
    color: hsla(0, 0%, 100%, 0.3);
    font: 900 800% Baskerville, 'Palatino Linotype', Palatino, serif;
  }

  @keyframes loading {
    from {
      max-width: 0;
    }
  }

  h1:before {
    content: attr(data-content);
    position: absolute;
    overflow: hidden;
    max-width: 4em;
    color: #2194ff;
    animation: loading 10s linear;
  }
}

.language-box {
  width: 100px;
  position: fixed;
  left: 1400px;
  top: 6px;
}

.input {
  margin-top: 8px;
}

.title {
  text-align: center;
  font-size: 30px;
  font-family: Source Han Sans CN;
  font-weight: 500;
  color: #345193;
  padding: 20px 0;
}

.user-layout-login {
  label {
    font-size: 14px;
  }

  .getCaptcha {
    display: block;
    width: 100%;
    height: 40px;
  }

  .forge-password {
    font-size: 14px;
  }

  button.login-button {
    padding: 0 15px;
    font-size: 16px;
    height: 40px;
    width: 100%;
    border-radius: 10px;
  }

  .user-login-other {
    text-align: left;
    margin-top: 24px;
    line-height: 22px;

    .item-icon {
      font-size: 24px;
      color: rgba(0, 0, 0, 0.2);
      margin-left: 16px;
      vertical-align: middle;
      cursor: pointer;
      transition: color 0.3s;

      &:hover {
        color: #1890ff;
      }
    }

    .register {
      float: right;
    }
  }
}

.dowImgBoy {
  text-align: center;
  border: 1px solid #d9d9d9;
  border-radius: 10px;
  font-size: 12px;
  background-color: #fff;
  padding: 3px 5px;
  box-sizing: border-box;
  position: fixed;
  left: 1300px;
  top: 20px;
}

.dowImgBoy2 {
  text-align: center;
  border-radius: 10px;
  font-size: 12px;
  padding: 3px 5px;
  box-sizing: border-box;
  position: absolute;
  right: 50px;
  top: 20px;

  .language-box1 {
    width: 30px;
    height: 30px;

    img {
      width: 100%;
      height: 100%;
    }
  }

  .dowImg2 {
    position: absolute;
    top: 50px;
    right: 10px;
  }
}

.ant-select-selection * {
  width: 100%;
}

.dowImg {
  position: absolute;
  top: 50px;
  left: 10px;
}
</style>

<style>
.valid-error .ant-select-selection__placeholder {
  color: #f5222d;
}

.language-box2-langValue {
  min-width: auto;
  width: 380px !important;
}
</style>
