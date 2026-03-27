<template>
  <a-spin :spinning="confirmLoading">
    <j-form-container :disabled="formDisabled">
      <template v-slot:detail>
<a-form-model ref="form" :model="model" :rules="validatorRules" >
        <a-row>
          <a-col :span="8">
            <a-form-model-item label="分组定义" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="configGroup">
              <a-input v-model="model.configGroup" placeholder="请输入分组定义"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="收件邮箱" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="recMail">
              <a-input v-model="model.recMail" placeholder="请输入收件邮箱"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="发件邮箱" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="sendMail">
              <a-input v-model="model.sendMail" placeholder="请输入发件邮箱"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="邮件主题" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="mailTitle">
              <a-input v-model="model.mailTitle" placeholder="请输入邮件主题"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="接收时间" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="recTime">
              <j-date placeholder="请选择接收时间"  v-model="model.recTime" :show-time="true" date-format="YYYY-MM-DD HH:mm:ss" style="width: 100%" />
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="邮件正文" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="mailContent">
              <a-input v-model="model.mailContent" placeholder="请输入邮件正文"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="邮件附件" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="mailAttach">
              <a-input v-model="model.mailAttach" placeholder="请输入邮件附件"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="邮件ID" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="mailId">
              <a-input v-model="model.mailId" placeholder="请输入邮件ID"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="是否已经读取" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="isRead">
              <a-input v-model="model.isRead" placeholder="请输入是否已经读取"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="读取时间" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="readTime">
              <j-date placeholder="请选择读取时间"  v-model="model.readTime" :show-time="true" date-format="YYYY-MM-DD HH:mm:ss" style="width: 100%" />
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="读取耗时" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="readTotal">
              <a-input v-model="model.readTotal" placeholder="请输入读取耗时"  ></a-input>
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
    name: 'BaseMailLogForm',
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
          add: "/base/baseMailLog/add",
          edit: "/base/baseMailLog/edit",
          queryById: "/base/baseMailLog/queryById"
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

