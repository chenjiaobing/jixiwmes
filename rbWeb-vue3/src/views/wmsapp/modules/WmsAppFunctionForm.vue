<template>
  <a-spin :spinning="confirmLoading">
    <j-form-container :disabled="formDisabled">
      <template v-slot:detail>
<a-form-model ref="form" :model="model" :rules="validatorRules" >
        <a-row>
          <a-col :span="span">
            <a-form-model-item :label="$t('app模块编号')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="appmodelCode">
              <a-input v-model="model.appmodelCode" :placeholder="$t('请输入app模块编号')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('app模块名称')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="appmodelName">
              <a-input v-model="model.appmodelName" :placeholder="$t('请输入app模块名称')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('app模块排序')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="appmodelSort">
              <a-input v-model="model.appmodelSort" :placeholder="$t('请输入app模块排序')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('类型')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="type">
              <a-input v-model="model.type" :placeholder="$t('请输入类型')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('路径')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="route">
              <a-input v-model="model.route" :placeholder="$t('请输入路径')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('图片')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="picture">
              <!-- <a-input v-model="model.picture" placeholder="请输入图片"  ></a-input> -->
              <j-image-upload v-model="model.picture"  ></j-image-upload>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('是否禁用')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="ifBind">
              <j-dict-select-tag type="radio" v-model="model.ifBind" dictCode="is_select" :placeholder="$t('请选择是否禁用')" />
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
    name: 'WmsAppFunctionForm',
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
        span:12,
        labelCol: {
          xs: { span: 24 },
          sm: { span: 10 },
        },
        wrapperCol: {
          xs: { span: 24 },
          sm: { span: 13 },
        },
        confirmLoading: false,
        validatorRules: {
        },
        url: {
          add: "/wmsapp/wmsAppFunction/add",
          edit: "/wmsapp/wmsAppFunction/edit",
          queryById: "/wmsapp/wmsAppFunction/queryById"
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
