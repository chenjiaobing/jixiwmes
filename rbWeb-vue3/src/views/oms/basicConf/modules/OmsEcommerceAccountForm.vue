<template>
  <a-spin :spinning="confirmLoading">
    <j-form-container :disabled="formDisabled">
      <template v-slot:detail>
<a-form-model ref="form" :model="model" :rules="validatorRules" >
        <a-row>
          <a-col :span="8">
            <a-form-model-item
              :label="$t('平台类型')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="omsPlatformType"
            >
              <j-dict-select-tag
                v-model="model.omsPlatformType"
                :placeholder="$t('请选择平台类型')"
                dictCode="shopping_website"
                @input="formTypeChange"
              />
            </a-form-model-item>
          </a-col>
          <a-col :span="8" v-for="(item, index) in ParamList" :key="index">
            <a-form-model-item :label="item.title" :labelCol="labelCol" :wrapperCol="wrapperCol" :prop="item.key">
              <a-input v-model="model[item.key]" :placeholder="$t('请输入')"></a-input>
            </a-form-model-item>
          </a-col>

          <a-col :span="8">
            <a-form-model-item
              :label="$t('账号')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="omsEcommerceCode"
            >
              <a-input v-model="model.omsEcommerceCode" :placeholder="$t('请输入')"></a-input>
            </a-form-model-item>
          </a-col>
          <!-- <a-col :span="8">
            <a-form-model-item :label="$t('账号类型')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="omsEcommerceType">
              <a-input v-model="model.omsEcommerceType" :placeholder="$t('请输入')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item :label="$t('appkey')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="omsAppkey">
              <a-input v-model="model.omsAppkey" :placeholder="$t('请输入')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item :label="$t('appsecret')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="omsAppsecret">
              <a-input v-model="model.omsAppsecret" :placeholder="$t('请输入')"  ></a-input>
            </a-form-model-item>
          </a-col> -->

          <a-col :span="8">
            <a-form-model-item :label="$t('token')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="oms_query1">
              <a-input v-model="model.oms_query1" :placeholder="$t('请输入')" disabled></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item :label="$t('过期时间')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="oms_query2">
              <a-input v-model="model.oms_query2" :placeholder="$t('请输入')" disabled></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item :label="$t('到期日')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="omsExpireTime">
              <j-date v-model="model.omsExpireTime" :placeholder="$t('请选择')" />
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item :label="$t('责任人')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="omsDuty">
              <a-input v-model="model.omsDuty" :placeholder="$t('请输入')"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item :label="$t('联系方式')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="omsDutyTel">
              <a-input v-model="model.omsDutyTel" :placeholder="$t('请输入')"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item
              :label="$t('是否需要确认')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="confirmStatus"
            >
              <j-dict-select-tag v-model="model.confirmStatus" :placeholder="$t('请选择')" dictCode="ifPushDefult" />
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item
              :label="$t('是否需要授权')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="omsQuery4"
            >
              <j-dict-select-tag v-model="model.omsQuery4" :placeholder="$t('请选择')" dictCode="ifPushDefult" />
            </a-form-model-item>
          </a-col>
        </a-row>
      </a-form-model>
</template>
    </j-form-container>
  </a-spin>
</template>

<script>
import { httpAction, getAction } from '@/api/manage'
import { validateDuplicateValue } from '@/utils/util'
import { cmpPos } from 'codemirror'

export default {
  name: 'OmsEcommerceAccountForm',
  components: {},
  props: {
    //表单禁用
    disabled: {
      type: Boolean,
      default: false,
      required: false,
    },
  },
  data() {
    return {
      ParamList: [],
      Param: {
        eBay: [
          {
            title: 'appid',
            key: 'appid',
          },
          {
            title: 'devid',
            key: 'devid',
          },
          {
            title: 'certid',
            key: 'certid',
          },
          {
            title: 'runame',
            key: 'runame',
          },
          // {
          //   title:'environmenturl',
          //   key:'omsQuery5',
          // },
          // {
          //   title:'prefixUrl',
          //   key:'omsQuery6',
          // },
          // {
          //   title:'middleUrl',
          //   key:'omsQuery7',
          // },
          // {
          //   title:'serverUrl',
          //   key:'omsQuery8',
          // },
        ],
        Walmart: [
          {
            title: 'clientSecret',
            key: 'clientSecret',
          },
          {
            title: 'clientId',
            key: 'clientId',
          },
          {
            title: 'SellerID',
            key: 'SellerID',
          },
          // {
          //   title:'accountname',
          //   key:'omsQuery3',
          // },
          // {
          //   title:'sellerID',
          //   key:'omsQuery4',
          // },
          // {
          //   title:'serviceURL',
          //   key:'omsQuery5',
          // },
          // {
          //   title:'svcName',
          //   key:'omsQuery6',
          // },
          // {
          //   title:'tokenAPIURL',
          //   key:'omsQuery7',
          // },
          // {
          //   title:'grantFeed',
          //   key:'omsQuery8',
          // },
          // {
          //   title:'orderAPIURL',
          //   key:'omsQuery9',
          // }
        ],
        amazon: [
          {
            title: 'clientId',
            key: 'clientId',
          },
          {
            title: 'clientSecret',
            key: 'clientSecret',
          },
          {
            title: 'runame',
            key: 'runame',
          },
        ],
        Newegg: [
          {
            title: 'SecretKey',
            key: 'omsAppkey',
          },
          {
            title: 'Authorization',
            key: 'omsAppsecret',
          },
        ],
      },
      model: {},
      labelCol: {
        xs: { span: 24 },
        sm: { span: 10 },
      },
      wrapperCol: {
        xs: { span: 24 },
        sm: { span: 14 },
      },
      confirmLoading: false,
      validatorRules: {
        omsPlatformType: [{ required: true, message: '请选择平台类型' }],
        omsEcommerceCode: [{ required: true, message: '请输入账号' }],
        omsEcommerceType: [{ required: true, message: '请输入账号类型' }],
        confirmStatus: [{ required: true, message: '请选择' }],
        omsQuery4: [{ required: true, message: '请选择' }],
        omsAppkey: [{ required: true, message: '请输入appkey' }],
        appsecret: [{ required: true, message: '请输入appsecret' }],
        omsQuery1: [{ required: true, message: '请输入' }],
        omsQuery2: [{ required: true, message: '请输入' }],
        omsQuery3: [{ required: true, message: '请输入' }],
        omsQuery4: [{ required: true, message: '请输入' }],
        omsQuery5: [{ required: true, message: '请输入' }],
        omsQuery6: [{ required: true, message: '请输入' }],
        omsQuery7: [{ required: true, message: '请输入' }],
        omsQuery8: [{ required: true, message: '请输入' }],
        omsQuery9: [{ required: true, message: '请输入' }],
        omsQuery10: [{ required: true, message: '请输入' }],
        certid: [{ required: true, message: '请输入certid' }],
      },
      url: {
        add: '/jeeoms/omsEcommerceAccount/add',
        edit: '/jeeoms/omsEcommerceAccount/edit',
        queryById: '/jeeoms/omsEcommerceAccount/queryById',
      },
    }
  },
  computed: {
    formDisabled() {
      return this.disabled
    },
  },
  created() {
    //备份model原始值
    this.modelDefault = JSON.parse(JSON.stringify(this.model))
  },
  methods: {
    formTypeChange(e) {
      this.ParamList = [] // 选择前先重置
      // console.log(e,'============');
      // console.log(e == 'ebay')
      switch (e) {
        case 'eBay':
          console.log('1')
          this.ParamList = this.Param.eBay
          break
        case 'Walmart':
          console.log('2')
          this.ParamList = this.Param.Walmart
          break
        case 'amazon':
          console.log('3')
          this.ParamList = this.Param.amazon
          break
        case 'Magneto':
          console.log('4')
          this.ParamList = this.Param.Magneto
        case 'Newegg':
          console.log('5')
          this.ParamList = this.Param.Newegg
        default:
          break
      }
    },
    add() {
      this.edit(this.modelDefault)
    },
    edit(record) {
      console.log(record, '===========')
      this.model = Object.assign({}, record)
      if (this.model.omsPlatformType) {
        this.formTypeChange(this.model.omsPlatformType)
      }
      this.visible = true
    },
    submitForm() {
      const that = this
      // 触发表单验证
      this.$refs.form.validate((valid) => {
        if (valid) {
          that.confirmLoading = true
          let httpurl = ''
          let method = ''
          if (!this.model.id) {
            httpurl += this.url.add
            method = 'post'
          } else {
            httpurl += this.url.edit
            method = 'put'
          }
          httpAction(httpurl, this.model, method)
            .then((res) => {
              if (res.success) {
                that.$message.success(res.message)
                that.$emit('ok')
              } else {
                that.$message.warning(res.message)
              }
            })
            .finally(() => {
              that.confirmLoading = false
            })
        }
      })
    },

    reset() {
      this.ParamList = []
    },
  },
}
</script>
