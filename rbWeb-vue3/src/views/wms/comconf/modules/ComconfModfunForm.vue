<template>
  <a-spin :spinning="confirmLoading">
    <j-form-container :disabled="formDisabled">
      <template v-slot:detail>
<a-form-model ref="form" :model="model" :rules="validatorRules" >
        <a-row>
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
            <a-form-model-item :label="$t('功能编号')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="funNo">
              <a-input v-model="model.funNo" :placeholder="$t('请输入功能编号')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('功能名称')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="funName">
              <a-input v-model="model.funName" :placeholder="$t('请输入功能名称')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('图标地址')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="iconUrl">
              <a-input v-model="model.iconUrl" :placeholder="$t('请输入图标地址')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('数据获取方式')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="dataGetType">
              <a-input v-model="model.dataGetType" :placeholder="$t('请输入数据获取方式')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('数据地址')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="dataApiSql">
              <a-input v-model="model.dataApiSql" :placeholder="$t('请输入数据地址')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('跳转URL')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="forwardUrl">
              <a-input v-model="model.forwardUrl" :placeholder="$t('请输入跳转URL')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('跳转方式')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="forwardType">
              <a-input v-model="model.forwardType" :placeholder="$t('请输入跳转方式')"  ></a-input>
            </a-form-model-item>
          </a-col>

          <a-col :span="span">
            <a-form-model-item :label="$t('备注')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="remark">
              <a-input v-model="model.remark" :placeholder="$t('请输入备注')"  ></a-input>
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
    name: 'ComconfModfunForm',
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
          sm: { span: 8 },
        },
        wrapperCol: {
          xs: { span: 24 },
          sm: { span: 15 },
        },
        confirmLoading: false,
        validatorRules: {
        },
        url: {
          add: "/comconf/comconfModfun/add",
          edit: "/comconf/comconfModfun/edit",
          queryById: "/comconf/comconfModfun/queryById"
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
