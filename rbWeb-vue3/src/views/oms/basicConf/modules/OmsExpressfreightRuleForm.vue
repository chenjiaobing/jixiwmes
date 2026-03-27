<template>
  <a-spin :spinning="confirmLoading">
    <j-form-container :disabled="formDisabled">
      <template v-slot:detail>
<a-form-model ref="form" :model="model" :rules="validatorRules" >
        <a-row>
          <a-col :span="24">
            <a-form-model-item :label="$t('快递平台')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="omsExpressCode">
              <j-dict-select-tag  v-model="model.omsExpressCode" :placeholder="$t(请选择)" dictCode="delivery_platform"/>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item :label="$t('地区代码')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="omsAreaCode">
              <j-dict-select-tag  v-model="model.omsAreaCode" :placeholder="$t(请选择)" :dictCode="'oms_expressarea_rule,oms_administrative_region,oms_area_code,oms_suply_code='+ suply_no"/>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item :label="$t('重量')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="omsExpressWeight">
              <a-input v-model="model.omsExpressWeight" :placeholder="$t(请输入)"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item :label="$t('体积')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="omsExpressVolume">
              <a-input v-model="model.omsExpressVolume" :placeholder="$t(请输入)"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item :label="$t('运费')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="omsExpressFreight">
              <a-input v-model="model.omsExpressFreight" :placeholder="$t(请输入)"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item :label="$t('货币')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="omsCurrency">
              <a-input v-model="model.omsCurrency" :placeholder="$t(请输入)"  ></a-input>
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
  import { validateDuplicateValue, squareSqlKey } from '@/utils/util'

  export default {
    name: 'OmsExpressfreightRuleForm',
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
        suply_no: squareSqlKey(this.$store.getters.authSql.supplyAuthSql,'(',')'),
        model:{
         },
        labelCol: {
          xs: { span: 24 },
          sm: { span: 5 },
        },
        wrapperCol: {
          xs: { span: 24 },
          sm: { span: 16 },
        },
        confirmLoading: false,
        validatorRules: {
           omsExpressCode: [ { required: true, message: '请选择快递平台'}, ],
           omsAreaCode: [ { required: true, message: '请输入地区代码'}, ],
           omsExpressWeight: [ { required: true, message: '请输入重量'}, ],
           omsExpressFreight: [ { required: true, message: '请输入运费'}, ],
           omsCurrency: [ { required: true, message: '请输入货币'}, ],
        },
        url: {
          add: "/jeeoms/omsExpressfreightRule/add",
          edit: "/jeeoms/omsExpressfreightRule/edit",
          queryById: "/jeeoms/omsExpressfreightRule/queryById"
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
      add () {
        this.edit(this.modelDefault);
      },
      edit (record) {
        this.model = Object.assign({}, record);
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
