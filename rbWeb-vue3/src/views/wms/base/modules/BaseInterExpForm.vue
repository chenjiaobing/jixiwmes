<template>
  <a-spin :spinning="confirmLoading">
    <j-form-container :disabled="formDisabled">
      <template v-slot:detail>
<a-form-model ref="form" :model="model" :rules="validatorRules" >
        <a-row>
          <a-col :span="8">
            <a-form-model-item label="中文关键字" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="cnMsg">
              <a-input v-model="model.cnMsg" placeholder="请输入中文关键字"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="语言1" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="lan1">
              <a-input v-model="model.lan1" placeholder="请输入语言1"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="翻译1" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="exp1">
              <a-input v-model="model.exp1" placeholder="请输入翻译1"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="语言2" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="lan2">
              <a-input v-model="model.lan2" placeholder="请输入语言2"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="翻译2" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="exp2">
              <a-input v-model="model.exp2" placeholder="请输入翻译2"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="语言3" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="lan3">
              <a-input v-model="model.lan3" placeholder="请输入语言3"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="翻译3" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="exp3">
              <a-input v-model="model.exp3" placeholder="请输入翻译3"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="语言4" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="lan4">
              <a-input v-model="model.lan4" placeholder="请输入语言4"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="翻译4" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="exp4">
              <a-input v-model="model.exp4" placeholder="请输入翻译4"  ></a-input>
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
    name: 'BaseInterExpForm',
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
        },
        url: {
          add: "/jeewl/baseInterExp/add",
          edit: "/jeewl/baseInterExp/edit",
          queryById: "/jeewl/baseInterExp/queryById"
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

