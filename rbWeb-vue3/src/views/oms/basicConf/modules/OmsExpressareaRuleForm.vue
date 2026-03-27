<template>
  <a-spin :spinning="confirmLoading">
    <j-form-container :disabled="formDisabled">
      <template v-slot:detail>
<a-form-model ref="form" :model="model" :rules="validatorRules" >
        <a-row>
          <!-- <a-col :span="24">
            <a-form-model-item label="快递平台" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="omsExpressCode">
              <j-dict-select-tag  v-model="model.omsExpressCode" placeholder="请选择快递平台" dictCode="delivery_platform"/>
            </a-form-model-item>
          </a-col> -->
          <a-col :span="24">
            <a-form-model-item label="行政区域" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="omsAdministrativeRegion">
              <a-input v-model="model.omsAdministrativeRegion" placeholder="请输入行政区域"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="地区代码" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="omsAreaCode">
              <a-input v-model="model.omsAreaCode" placeholder="请输入地区代码"  ></a-input>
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
    name: 'OmsExpressareaRuleForm',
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
           omsExpressCode: [ { required: true, message: '请选择快递平台'}, ],
           omsAdministrativeRegion: [ { required: true, message: '请输入行政区域'}, ],
           omsAreaCode: [ { required: true, message: '请输入地区代码'}, ],
        },
        url: {
          add: "/jeeoms/omsExpressareaRule/add",
          edit: "/jeeoms/omsExpressareaRule/edit",
          queryById: "/jeeoms/omsExpressareaRule/queryById"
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
