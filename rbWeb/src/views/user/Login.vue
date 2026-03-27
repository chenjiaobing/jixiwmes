<template>
  <div>
    <div class="formBT" v-if="PROJECT_TYPE == 'MG'">
      <img src="@/assets/MGloso.png" alt="" class="MGloso">
      <img src="@/assets/Shipporotitle.png" alt="" class="Shipporotitle">
    <a-form :form="form" class="formBT_login" ref="formLogin" id="formLogin">
        <a-form-item>
          <a-input size="large"
            v-decorator="['username', validatorRules.username, { validator: this.handleUsernameOrEmail }]" type="text"
            :placeholder="$t('Username')">
          </a-input>
        </a-form-item>
        <a-form-item class="input">
          <a-input v-decorator="['password', validatorRules.password]" size="large" type="password" autocomplete="false"
            :placeholder="$t('Password')">
          </a-input>
        </a-form-item>
        <a-form-item class="input">
          <a-list-item class="language-box2">
            <a-select size="small" :defaultValue="$t('langValue')" @change="handleLanguageChange" dropdownClassName="language-box2-langValue">
              <a-select-option value="zh">{{ $t('中文') }}</a-select-option>
              <a-select-option value="en">{{ $t('英文') }}</a-select-option>
            </a-select>
          </a-list-item>
        </a-form-item>
        <a-form-item>
          <a-button size="large" type="primary" htmlType="submit" class="login-button" :loading="loginBtn"
            @click.stop.prevent="handleSubmit" :disabled="loginBtn">{{ $t('confirm') }}</a-button>
        </a-form-item>
      </a-form>
      <p>{{Copyright?Copyright:''}}</p>
    </div>

    <div class="formBT" v-else-if="PROJECT_TYPE == 'BDT'">
        <div class="dowImgBoy2">
          <div class="language-box1" @mouseenter="mouseenteDow" @mouseleave="mouseleaveDow" v-if="!BDTurl">
            <img src="@/assets/PDAdowImg.png" alt="">
          </div>
           <div class="dowImg2" v-show="dowFlag">
            <!-- <img src="@/assets/101.png" /> -->
            <vue-qr
                  :text="dowFlagImg"
                  style="height: 200px; width: 200px"
                  :margin="0"
                  ondragstart="return false;"
                ></vue-qr>
            </div>
        </div>
      <h1 class="loginName2">{{ $store.getters.logoName }}</h1>
      <a-form :form="form" class="formBT_login" ref="formLogin" id="formLogin">
        <a-form-item>
          <a-input size="large"
            v-decorator="['username', validatorRules.username, { validator: this.handleUsernameOrEmail }]" type="text"
            :placeholder="$t('Username')">
          </a-input>
        </a-form-item>
        <a-form-item class="input">
          <a-input v-decorator="['password', validatorRules.password]" size="large" type="password" autocomplete="false"
            :placeholder="$t('Password')">
          </a-input>
        </a-form-item>
        <a-form-item class="input">
          <a-list-item class="language-box2">
            <a-select size="small" :defaultValue="$t('langValue')" @change="handleLanguageChange" dropdownClassName="language-box2-langValue">
              <a-select-option value="zh">{{ $t('中文') }}</a-select-option>
              <a-select-option value="en">{{ $t('英文') }}</a-select-option>
            </a-select>
          </a-list-item>
        </a-form-item>
        <a-form-item>
          <a-button size="large" type="primary" htmlType="submit" class="login-button" :loading="loginBtn"
            @click.stop.prevent="handleSubmit" :disabled="loginBtn">{{ $t('confirm') }}</a-button>
        </a-form-item>
      </a-form>
      <p>{{Copyright?Copyright:''}}</p>
    </div>

    <div v-else>
      <div class="main2" v-if="!BDTurl">
        <a-list-item class="language-box">
          <a-select size="small" style="width: 80px" :defaultValue="$t('langValue')" @change="handleLanguageChange">
            <a-select-option value="zh">{{ $t('中文') }}</a-select-option>
            <a-select-option value="en">{{ $t('英文') }}</a-select-option>
          </a-select>
        </a-list-item>
        <div class="dowImgBoy">
          <div class="language-box1" @mouseenter="mouseenteDow" @mouseleave="mouseleaveDow" v-if="!BDTurl">
            PDA下载
          </div>
           <div class="dowImg" v-show="dowFlag">
            <!-- <img src="@/assets/101.png" /> -->
            <vue-qr
                  :text="dowFlagImg"
                  style="height: 200px; width: 200px"
                  :margin="0"
                  ondragstart="return false;"
                ></vue-qr>
            </div>
        </div>


        <a-form :form="form" class="user-layout-login" ref="formLogin" id="formLogin">
          <a-form-item>
            <div class="title">{{ $store.getters.logoName }}</div>
            <!-- <div class="title">Shipporo</div> -->
          </a-form-item>
          <a-form-item>
            <a-input size="large"
              v-decorator="['username', validatorRules.username, { validator: this.handleUsernameOrEmail }]" type="text"
              :placeholder="$t('accountName')">
              <a-icon slot="prefix" type="user" :style="{ color: 'rgba(0,0,0,.25)' }" />
            </a-input>
          </a-form-item>

          <a-form-item class="input">
            <a-input v-decorator="['password', validatorRules.password]" size="large" type="password" autocomplete="false"
              :placeholder="$t('password')">
              <a-icon slot="prefix" type="lock" :style="{ color: 'rgba(0,0,0,.25)' }" />
            </a-input>
          </a-form-item>
          <a-form-item style="margin-top: 24px">
            <a-button size="large" type="primary" htmlType="submit" class="login-button" :loading="loginBtn"
              @click.stop.prevent="handleSubmit" :disabled="loginBtn">{{ $t('confirm') }}</a-button>
          </a-form-item>
        </a-form>
      </div>
    </div>
    <div id="loader-wrapper" v-else>
      <div id="loader"></div>
      <div class="loader-section section-left"></div>
      <div class="loader-section section-right"></div>
      <div class="load_title">{{`正在加载 ${store.getters.logoName}平台,请耐心等待`}}</div>
    </div>
    <two-step-captcha v-if="requiredTwoStepCaptcha" :visible="stepCaptchaVisible" @success="stepCaptchaSuccess"
      @cancel="stepCaptchaCancel"></two-step-captcha>
    <login-select-tenant ref="loginSelect" @success="loginSelectOk"></login-select-tenant>
    <third-login ref="thirdLogin"></third-login>

  </div>
</template>

<script>
//import md5 from "md5"
import api from '@/api'
import TwoStepCaptcha from '@/components/tools/TwoStepCaptcha'
import { mapActions } from 'vuex'
import { timeFix } from '@/utils/util'
import Vue from 'vue'
import { ACCESS_TOKEN, ENCRYPTED_STRING } from '@/store/mutation-types'
import { putAction, postAction, getAction } from '@/api/manage'
import { encryption, getEncryptedString } from '@/utils/encryption/aesEncrypt'
import store from '@/store/'
import { USER_INFO } from '@/store/mutation-types'
import ThirdLogin from './third/ThirdLogin'
import LoginSelectTenant from './LoginSelectTenant'
import { setup } from '@/components/lang/locale'
import { updateTheme, updateColorWeak, colorList } from '@/components/tools/setting'
import config from '@/defaultSettings'
import { mixin, mixinDevice } from '@/utils/mixin.js'
import { ajaxGetDictItems } from '@/api/api'
import {initDictOptions, filterDictText} from '@/components/dict/JDictSelectUtil'
export default {
  components: {
    LoginSelectTenant,
    TwoStepCaptcha,
    ThirdLogin,
  },
  inject: ['reload'], //注入reload方法
  mixins: [mixin, mixinDevice],
  data() {
    return {
      customActiveKey: 'tab1',
      loginBtn: false,
      // login type: 0 email, 1 username, 2 telephone
      loginType: 0,
      requiredTwoStepCaptcha: false,
      stepCaptchaVisible: false,
      form: this.$form.createForm(this),
      encryptedString: {
        key: '',
        iv: '',
      },
      state: {
        time: 60,
        smsSendBtn: false,
      },
      validatorRules: {
        // username:{rules: [{ required: true, message: '请输入用户名!'},{validator: this.handleUsernameOrEmail}]},
        username: {
          rules: [{ required: true, message: this.$t('accountName') + '!' }, { validator: this.handleUsernameOrEmail }],
        },
        // password:{rules: [{ required: true, message: '请输入密码!',validator: 'click'}]},
        password: { rules: [{ required: true, message: this.$t('password') + '!', validator: 'click' }] },
        mobile: { rules: [{ validator: this.validateMobile }] },
        // captcha:{rule: [{ required: true, message: '请输入验证码!'}]},
        captcha: { rule: [{ required: true, message: this.$t('code') + '!' }] },
        // inputCode:{rules: [{ required: true, message: '请输入验证码!'}]}
        inputCode: { rules: [{ required: true, message: this.$t('code') + '!' }] },
      },
      verifiedCode: '',
      inputCodeContent: '',
      inputCodeNull: true,
      currentUsername: '',
      currdatetime: '',
      randCodeImage: '',
      requestCodeSuccess: false,
      BDTurl: '',
      dowFlag: false,
      dowFlagImg:"",
      Copyright:''
    }
  },
  created() {
    this.currdatetime = new Date().getTime()
    Vue.ls.remove(ACCESS_TOKEN)
    this.getRouterData()
    // this.handleChangeCheckCode();
    // update-begin- --- author:scott ------ date:20190805 ---- for:密码加密逻辑暂时注释掉，有点问题
    //this.getEncrypte();
    // update-end- --- author:scott ------ date:20190805 ---- for:密码加密逻辑暂时注释掉，有点问题
  },
  mounted() {
    this.singleStepLogin()
    this.initDictConfig()
  },
  destroyed() {
    if (this.languageType) {
      this.handleLanguageChange(this.languageType)
    }
  },
  methods: {
    initDictConfig() {
        //初始化字典 - 性别
        initDictOptions('Copyright').then((res) => {
          if (res.success) {
            this.Copyright = res.result[0].value;
          }
        });
        getAction(`/sys/dict/getDictText/${'version_info'}/${'path'}`).then(res=>{
          console.log(res.result,'----');
          this.dowFlagImg = res.result
        })
      },
    //根据字典Code, 初始化字典数组
    GetDictItems(dictCode) {
      ajaxGetDictItems(dictCode, null).then((res) => {
        if (res.success) {
          window.open(res.result[0].title, '_self')
        }
      })
    },
    singleStepLogin() {
      console.log(this);
      // 第三方跳转后直接跳过输入账号密码过程，通过唯一码获取用户后直接登录
      const BDTcodeUrl = store.state.user.BDTcodeUrl
      if (!BDTcodeUrl.code || !BDTcodeUrl.languageType) return
      let lang = BDTcodeUrl.languageType
      if (BDTcodeUrl.languageType == 'cn') {
        lang = 'zh'
      }
      this.BDTurl = BDTcodeUrl.url
      this.languageType = lang
      getAction('/busi/callinginterface/getCodeUser', { code: BDTcodeUrl.code }).then((res) => {
        if (res.success) {
          this.form.setFieldsValue({
            username: res.result.employeeCode,
            password: '123456',
          })
          this.handleSubmit()
        } else {
          this.$message.error(this.$t(res.message))
          this.GetDictItems('loginWEB')
        }
      }).catch((err) => {
        this.GetDictItems('loginWEB')
      })
    },
    handleLanguageChange(lang) {
      window.localStorage.setItem('Language', lang)
      this.$store.dispatch('setLanguage', lang)
      this.$i18n.locale = lang
      setup(lang)
      this.reload()
      this.$message.success(this.$t('操作成功'))
    },
    ...mapActions(['Login', 'Logout', 'PhoneLogin']),
    // handler
    handleUsernameOrEmail(rule, value, callback) {
      const regex = /^([a-zA-Z0-9_-])+@([a-zA-Z0-9_-])+((\.[a-zA-Z0-9_-]{2,3}){1,2})$/
      if (regex.test(value)) {
        this.loginType = 0
      } else {
        this.loginType = 1
      }
      callback()
    },
    handleTabClick(key) {
      this.customActiveKey = key
      // this.form.resetFields()
    },
    handleSubmit() {
      let that = this
      let loginParams = {}
      that.loginBtn = true
      // 使用账户密码登录
      if (that.customActiveKey === 'tab1') {
        that.form.validateFields(
          ['username', 'password', 'inputCode', 'rememberMe'],
          { force: true },
          (err, values) => {
            if (!err) {
              loginParams.username = values.username
              loginParams.password = values.password
              loginParams.remember_me = values.rememberMe
              loginParams.captcha = that.inputCodeContent
              loginParams.checkKey = that.currdatetime
              // 登录接口
              that
                .Login(loginParams)
                .then((res) => {
                  // start 根据状态展示不同的系统界面
                  if (this.primaryColor == config.primaryColor) {
                    this.$store.dispatch('ToggleColor', '#F2F5F8')
                    updateTheme('#F2F5F8')
                  } else {
                    this.$store.dispatch('ToggleColor', this.primaryColor)
                    updateTheme(this.primaryColor)
                  }
                  let System = 'WMS'
                  let sysRoles = []
                  res.result.userInfo.sysRoles.map((item, index) => {
                    sysRoles.push(item.roleCode)
                  })
                  if (sysRoles.includes('OMS')) {
                    System = 'OMS'
                  }
                  // if (System == 'OMS') {
                  //   this.$store.dispatch('ToggleColor', '#9155fd')
                  //   updateTheme('#9155fd')
                  // } else {
                  //   if (this.primaryColor !== config.primaryColor && this.primaryColor != '#9155fd') {
                  //     this.$store.dispatch('ToggleColor', this.primaryColor)
                  //     updateTheme(this.primaryColor)
                  //   } else {
                  //     this.$store.dispatch('ToggleColor', config.primaryColor)
                  //     updateTheme(config.primaryColor)
                  //   }
                  // }
                  that.$store.dispatch('setSystemPattern', System)
                  window.localStorage.setItem('SystemPattern', System)
                  // end
                  console.log(12312)
                  that.$refs.loginSelect.show(res.result)
                })
                .catch((err) => {
                  console.log(err, '--------------------');
                  that.requestFailed(err)
                })
            } else {
              that.loginBtn = false
            }
          }
        )
        // 使用手机号登录
      } else {
        that.form.validateFields(['mobile', 'captcha', 'rememberMe'], { force: true }, (err, values) => {
          if (!err) {
            loginParams.mobile = values.mobile
            loginParams.captcha = values.captcha
            loginParams.remember_me = values.rememberMe
            that
              .PhoneLogin(loginParams)
              .then((res) => {
                console.log(res.result)
                this.$refs.loginSelect.show(res.result)
              })
              .catch((err) => {
                that.requestFailed(err)
              })
          }
        })
      }
    },
    getCaptcha(e) {
      e.preventDefault()
      let that = this
      this.form.validateFields(['mobile'], { force: true }, (err, values) => {
        if (!values.mobile) {
          that.cmsFailed('请输入手机号')
        } else if (!err) {
          this.state.smsSendBtn = true
          let interval = window.setInterval(() => {
            if (that.state.time-- <= 0) {
              that.state.time = 60
              that.state.smsSendBtn = false
              window.clearInterval(interval)
            }
          }, 1000)

          const hide = this.$message.loading('验证码发送中..', 0)
          let smsParams = {}
          smsParams.mobile = values.mobile
          smsParams.smsmode = '0'
          postAction('/sys/sms', smsParams)
            .then((res) => {
              if (!res.success) {
                setTimeout(hide, 0)
                this.cmsFailed(res.message)
              }
              console.log(res)
              setTimeout(hide, 500)
            })
            .catch((err) => {
              setTimeout(hide, 1)
              clearInterval(interval)
              that.state.time = 60
              that.state.smsSendBtn = false
              this.requestFailed(err)
            })
        }
      })
    },
    stepCaptchaSuccess() {
      this.loginSuccess()
    },
    stepCaptchaCancel() {
      this.Logout().then(() => {
        this.loginBtn = false
        this.stepCaptchaVisible = false
      })
    },
    handleChangeCheckCode() {
      this.currdatetime = new Date().getTime()
      getAction(`/sys/randomImage/${this.currdatetime}`)
        .then((res) => {
          if (res.success) {
            this.randCodeImage = res.result
            this.requestCodeSuccess = true
          } else {
            this.$message.error(res.message)
            this.requestCodeSuccess = false
          }
        })
        .catch(() => {
          this.requestCodeSuccess = false
        })
    },
    loginSuccess() {
      let url = this.BDTurl ? this.BDTurl : '/dashboard/analysis'
      this.$router.push({ path: '/dashboard/analysis' }).catch(() => {
        console.log('登录跳转首页出错,这个错误从哪里来的')
      })
      this.$notification.success({
        message: '欢迎',
        description: `${timeFix()}，欢迎回来`,
      })
    },
    cmsFailed(err) {
      console.log(12312312);
      this.$notification['error']({
        // message: "登录失败",
        message: this.$t('fail'),
        description: err,
        duration: 4,
      })
    },
    requestFailed(err) {
      this.$notification['error']({
        // message: '登录失败',
        message: this.$t('fail'),
        // description: ((err.response || {}).data || {}).message || err.message || "请求出现错误，请稍后再试",
        description: ((err.response || {}).data || {}).message || err.message || this.$t('error-request'),
        duration: 4,
      })
      this.loginBtn = false
    },
    validateMobile(rule, value, callback) {
      if (!value || new RegExp(/^1([38][0-9]|4[579]|5[0-3,5-9]|6[6]|7[0135678]|9[89])\d{8}$/).test(value)) {
        callback()
      } else {
        callback('您的手机号码格式不正确!')
      }
    },
    validateInputCode(rule, value, callback) {
      if (!value || this.verifiedCode == this.inputCodeContent) {
        callback()
      } else {
        callback('您输入的验证码不正确!')
      }
    },
    generateCode(value) {
      this.verifiedCode = value.toLowerCase()
    },
    inputCodeChange(e) {
      this.inputCodeContent = e.target.value
    },
    loginSelectOk() {
      this.loginSuccess()
    },
    getRouterData() {
      this.$nextTick(() => {
        if (this.$route.params.username) {
          this.form.setFieldsValue({
            username: this.$route.params.username,
          })
        }
      })
    },
    //获取密码加密规则
    getEncrypte() {
      var encryptedString = Vue.ls.get(ENCRYPTED_STRING)
      if (encryptedString == null) {
        getEncryptedString().then((data) => {
          this.encryptedString = data
        })
      } else {
        this.encryptedString = encryptedString
      }
    },
    mouseenteDow() {
      // console.log('鼠标移入了')
      this.dowFlag = true
    },
    mouseleaveDow() {
      // console.log('鼠标移出了')
      this.dowFlag = false
    }

  },
}
</script>

<style lang="less" scoped>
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
    ::v-deep  .ant-select-dropdown{
      min-width: 10% !important;
    }
    ::v-deep .ant-select-selection--single {
      height: 50px;
      border-radius: 40px;
      background: rgba(102, 104, 106, 0.2);
      overflow: hidden;

      .ant-select-selection__rendered {
        height: 100%;
        display: flex;
        align-items: center;
        justify-content: center;
      }

      .ant-select-selection-selected-value {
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


// .language-box1 {
//   text-align: center;
//   border: 1px solid #d9d9d9;
//   border-radius: 10px;
//   background-color: #fff;
//   width: 60px;
//   position: fixed;
//   left: 1300px;
//   top: 20px;
// }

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
.dowImgBoy{
  text-align: center;
  border: 1px solid #d9d9d9;
  border-radius: 10px;
  font-size: 12px;
  background-color: #fff;
  padding:3px 5px;
  box-sizing: border-box;
  position: fixed;
  left: 1300px;
  top: 20px;
}
.dowImgBoy2{
  text-align: center;
  border-radius: 10px;
  font-size: 12px;
  padding:3px 5px;
  box-sizing: border-box;
  position: absolute;
  right: 50px;
  top: 20px;
  .language-box1{
    width: 30px;
    height: 30px;
    img{
      width: 100%;
      height: 100%;
    }
  }
  .dowImg2{
    position: absolute;
    top: 50px;
    right: 10px;
  }
}
.ant-select-selection *{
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
.language-box2-langValue{
  min-width: auto;
  width: 380px !important;
}
</style>