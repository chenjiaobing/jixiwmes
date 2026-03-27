<template>
  <a-spin :spinning="confirmLoading">
    <j-form-container :disabled="formDisabled">
      <template v-slot:detail>
<a-form-model ref="form" :model="model" :rules="validatorRules" >
        <a-row>
          <a-col :span="8">
            <a-form-model-item label="快递平台" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="omsExpressCode">
              <j-dict-select-tag  v-model="model.omsExpressCode" placeholder="请选择快递平台" dictCode="delivery_platform" @input="formTypeChange"/>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="账号" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="omsExpressAccount">
              <a-input v-model="model.omsExpressAccount" placeholder="请输入账号"  ></a-input>
            </a-form-model-item>
          </a-col>
          <!-- <a-col :span="8">
            <a-form-model-item label="账号类型" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="omsAccountType">
              <a-input v-model="model.omsAccountType" placeholder="请输入账号类型"  ></a-input>
            </a-form-model-item>
          </a-col> -->
          <a-col :span="8" v-for="(item,index) in ParamList" :key="index">
            <a-form-model-item :label="item.title" :labelCol="labelCol" :wrapperCol="wrapperCol" :prop="item.key">
              <a-input v-model="model[item.key]" :placeholder="$t('请输入')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <!-- <a-col :span="8">
            <a-form-model-item label="身份认证IP" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="omsTokenUrl">
              <a-input v-model="model.omsTokenUrl" placeholder="请输入身份认证IP"  ></a-input>
            </a-form-model-item>
          </a-col> -->
          <!-- <a-col :span="8">
            <a-form-model-item label=" 地址验证IP" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="omsAddrUrl">
              <a-input v-model="model.omsAddrUrl" placeholder="请输入地址验证IP"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="请求头认证参数" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="omsGrantType">
              <a-input v-model="model.omsGrantType" placeholder="请输入请求头认证参数"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="下单地址IP" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="omsPickupUrl">
              <a-input v-model="model.omsPickupUrl" placeholder="请输入下单地址IP"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="omsAppkey" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="omsAppkey">
              <a-input v-model="model.omsAppkey" placeholder="请输入appkey"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="omsAppsecret" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="omsAppsecret">
              <a-input v-model="model.omsAppsecret" placeholder="请输入appsecret"  ></a-input>
            </a-form-model-item>
          </a-col> -->
          <a-col :span="8">
            <a-form-model-item label="到期日" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="omsDueDate">
              <j-date v-model="model.omsDueDate" :placeholder="$t('请选择到期日')" />
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="责任人" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="omsDutyOfficer">
              <a-input v-model="model.omsDutyOfficer" placeholder="请输入责任人"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="联系方式" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="omsExpressTel">
              <a-input v-model="model.omsExpressTel" placeholder="请输入联系方式"  ></a-input>
            </a-form-model-item>
          </a-col>
          <!-- <a-col :span="8">
            <a-form-model-item label="所属客户编码" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="omsCustomerCode">
              <a-input v-model="model.omsCustomerCode" placeholder="请输入所属客户编码"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="所属客户" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="omsCustomerName">
              <a-input v-model="model.omsCustomerName" placeholder="请输入所属客户"  ></a-input>
            </a-form-model-item>
          </a-col> -->
          <a-col :span="8">
            <a-form-model-item label="折扣率%" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="omsDiscountRate">
              <a-input v-model="model.omsDiscountRate" placeholder="请输入折扣率"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="取整规则" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="omsRoundingRule">
              <j-dict-select-tag  v-model="model.omsRoundingRule" placeholder="请选择取整规则" dictCode="omsRoundingRule"/>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="平台重量单位" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="unitOfMeasurement">
              <j-dict-select-tag  v-model="model.unitOfMeasurement" placeholder="请选择平台重量单位" dictCode="weight_unit"/>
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

  export default {
    name: 'OmsExpressplatformAccountForm',
    components: {
    },
    props: {
      //表单禁用
      disabled: {
        type: Boolean,
        default: false,
        required: false
      }
    },
    data () {
      return {
        ParamList:[],
        Param:{
          Fedex:[
            // {
            //   title:'accountNumber',
            //   key:'accountNumber',
            // },
            {
              title:'meterNumber',
              key:'omsMeterNumber',
            },
            {
              title:'omsKey',
              key:'omsKey',
            },
            {
              title:'password',
              key:'omsPassword',
            },
            {
              title:'parentKey',
              key:'omsParentKey',
            },
            {
              title:'parentPassword',
              key:'omsParentPassword',
            }
          ],
          UPS:[
            // {
            //   title:'身份认证IP',
            //   key:'omsTokenUrl',
            // },{
            //   title:'地址验证IP',
            //   key:'omsAddrUrl',
            // },{
            //   title:'请求头认证参数',
            //   key:'omsGrantType',
            // },{
            //   title:'下单地址IP',
            //   key:'omsPickupUrl',
            // },
            {
              title:'Client ID',
              key:'omsAppkey',
            },{
              title:'Client Secret',
              key:'omsAppsecret',
            }]
        },
        model:{
         },
        labelCol: {
          xs: { span: 24 },
          sm: { span: 6 },
        },
        wrapperCol: {
          xs: { span: 24 },
          sm: { span: 16 },
        },
        confirmLoading: false,
        validatorRules: {
           omsExpressCode: [ { required: true, message: '请选择快递平台'}, ],
           omsExpressAccount: [ { required: true, message: '请输入账号'}, ],
           omsAccountType: [ { required: true, message: '请输入账号类型'}, ],
           omsAppkey: [ { required: true, message: '请输入appkey'}, ],
           omsAppsecret: [ { required: true, message: '请输入appsecret'}, ],
           omsDiscountRate: [ { required: true, message: '请输入折扣率'}, ],
           omsRoundingRule: [ { required: true, message: '请选择取整规则'}, ],
           omsTokenUrl: [ { required: true, message: '请输入身份认证IP'}, ],
           omsAddrUrl: [ { required: true, message: '请输入地址验证IP'}, ],
           omsGrantType: [ { required: true, message: '请输入请求头认证参数'}, ],
           omsPickupUrl: [ { required: true, message: '请输入下单地址IP'}, ],
           omsAppkey: [ { required: true, message: '请输入appkey'}, ],
           omsAppsecret: [ { required: true, message: '请输入appsecret'}, ],
        },
        url: {
          add: "/jeeoms/omsExpressplatformAccount/add",
          edit: "/jeeoms/omsExpressplatformAccount/edit",
          queryById: "/jeeoms/omsExpressplatformAccount/queryById"
        }
      }
    },
    computed: {
      formDisabled() {
        return this.disabled
      },
    },
    created () {
       //备份model原始值
      this.modelDefault = JSON.parse(JSON.stringify(this.model));
    },
    methods: {
      formTypeChange(e) {
        this.ParamList = [] // 选择前先重置
        switch  (e) {
          case 'Fedex':
            console.log('1');
            this.ParamList = this.Param.Fedex
            break;
          case 'UPS':
            console.log('2');
            this.ParamList = this.Param.UPS
          default:
            break;
        }
      },
      add () {
        this.edit(this.modelDefault);
      },
      edit (record) {
        this.model = Object.assign({}, record);
        console.log(this.model);
        if(this.model.omsExpressCode) {
          this.formTypeChange(this.model.omsExpressCode)
        }
        this.visible = true;
      },
      submitForm () {
        const that = this;
        // 触发表单验证
        this.$refs.form.validate(valid => {
          if (valid) {
            that.confirmLoading = true;
            let httpurl = '';
            let method = '';
            if(!this.model.id) {
              httpurl+=this.url.add;
              method = 'post';
            }else{
              httpurl+=this.url.edit;
               method = 'put';
            }
            this.model.omsAccountType = "express"
            httpAction(httpurl,this.model,method).then((res)=>{
              if(res.success) {
                that.$message.success(res.message);
                that.$emit('ok');
              }else{
                that.$message.warning(res.message);
              }
            }).finally(() => {
              that.confirmLoading = false;
            })
          }
         
        })
      },
    }
  }
</script>

