<template>
  <a-spin :spinning="confirmLoading">
    <j-form-container :disabled="formDisabled">
      <template v-slot:detail>
<a-form-model ref="form" :model="model" :rules="validatorRules" >
        <a-row>
          <a-col :span="8">
            <a-form-model-item label="邮箱HOST" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="mailHost">
              <a-input v-model="model.mailHost" placeholder="请输入邮箱HOST"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="邮件账户" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="mailUser">
              <a-input v-model="model.mailUser" placeholder="请输入邮件账户"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="邮箱密码" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="mailPass">
              <a-input v-model="model.mailPass" placeholder="请输入邮箱密码"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="邮箱下载代理组" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="mailProtrol">
              <a-input v-model="model.mailProtrol" placeholder="请输入邮箱下载代理组"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="附件保存位置" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="savepath">
              <a-input v-model="model.savepath" placeholder="请输入附件保存位置"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="是否保存全部邮箱" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="allSave">
              <a-input v-model="model.allSave" placeholder="请输入是否保存全部邮箱"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="白名单邮箱" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="whiteMail">
              <a-input v-model="model.whiteMail" placeholder="请输入白名单邮箱"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="是否保存全部邮箱" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="allMail">
              <a-input v-model="model.allMail" placeholder="请输入是否保存全部邮箱"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="白名单文件后缀" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="whiteFile">
              <a-input v-model="model.whiteFile" placeholder="请输入白名单文件后缀"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="分组定义" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="configGroup">
              <a-input v-model="model.configGroup" placeholder="请输入分组定义"  ></a-input>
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
    name: 'BaseMailConfigForm',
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
          add: "/base/baseMailConfig/add",
          edit: "/base/baseMailConfig/edit",
          queryById: "/base/baseMailConfig/queryById"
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

