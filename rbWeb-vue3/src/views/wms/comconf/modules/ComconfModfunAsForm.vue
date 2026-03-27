<template>
  <a-spin :spinning="confirmLoading">
    <j-form-container :disabled="formDisabled">
      <template v-slot:detail>
<a-form-model ref="form" :model="model" :rules="validatorRules" >
        <a-row>

          <a-col :span="span">
            <a-form-model-item :label="$t('用户名')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="userName">
              <a-input v-model="model.userName" />
            </a-form-model-item>
          </a-col>

          <a-col :span="span">
            <a-form-model-item :label="$t('模块编号')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="moduleNo">
              <a-input v-model="model.moduleNo" :placeholder="$t('请输入模块编号')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('模块名称')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="moduleName">
              <a-input v-model="model.moduleName" :placeholder="$t('请输入模块名称')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('功能类型')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="funType">
              <a-input v-model="model.funType" :placeholder="$t('请输入功能类型')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('功能序号')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="funNo">
              <a-input v-model="model.funNo" :placeholder="$t('请输入功能序号')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('功能名称')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="funName">
              <a-input v-model="model.funName" :placeholder="$t('请输入功能名称')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('参数')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="paraValue">
              <a-input v-model="model.paraValue" :placeholder="$t('请输入参数')"  ></a-input>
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
    name: 'ComconfModfunAsForm',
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
        span:'12',
        labelCol: {
          xs: { span: 24 },
          sm: { span: 7 },
        },
        wrapperCol: {
          xs: { span: 24 },
          sm: { span: 16 },
        },
        confirmLoading: false,
        validatorRules: {
        },
        url: {
          add: "/comconf/comconfModfunAs/add",
          edit: "/comconf/comconfModfunAs/edit",
          queryById: "/comconf/comconfModfunAs/queryById"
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
