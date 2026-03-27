<template>
  <a-spin :spinning="confirmLoading">
    <j-form-container :disabled="formDisabled">
      <template v-slot:detail>
<a-form-model ref="form" :model="model" :rules="validatorRules" >
        <a-row>
          <a-col :span="12">
            <a-form-model-item :label="$t('快递单号')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="omsExpressCode">
              <a-input v-model="model.omsExpressCode" :placeholder="$t('请输入')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('更新时间')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="omsExpressupdateTime">
              <j-date :placeholder="$t('请选择')" v-model="model.omsExpressupdateTime"></j-date>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('快递更新状态')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="omsExpressupdateStatus">
              <a-input v-model="model.omsExpressupdateStatus" :placeholder="$t('请输入')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('快递更新详情')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="omsExpressupdateDetail">
              <a-input v-model="model.omsExpressupdateDetail" :placeholder="$t('请输入')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('快递员')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="omsExpresser">
              <a-input v-model="model.omsExpresser" :placeholder="$t('请输入')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('联系方式')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="omsExpresserTel">
              <a-input v-model="model.omsExpresserTel" :placeholder="$t('请输入')"  ></a-input>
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
    name: 'OmsPlatformexpressDetailForm',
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
           omsExpressCode: [ { required: true, message: '请输入快递单号'}, ],
        },
        url: {
          add: "/jeeoms/omsPlatformexpressDetail/add",
          edit: "/jeeoms/omsPlatformexpressDetail/edit",
          queryById: "/jeeoms/omsPlatformexpressDetail/queryById"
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
