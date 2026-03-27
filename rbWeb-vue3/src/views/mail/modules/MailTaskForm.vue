<template xmlns="">
  <a-spin :spinning="confirmLoading">
    <j-form-container :disabled="formDisabled">
      <template v-slot:detail>
<a-form-model ref="form" :model="model" :rules="validatorRules" >
        <a-row>
          <a-col :span="8">
            <a-form-model-item label="任务代码" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="teskCode">
              <a-input v-model="model.teskCode" placeholder="请输入任务代码"  ></a-input>
            </a-form-model-item>
          </a-col>request_com_time
          <a-col :span="8">
            <a-form-model-item label="任务名称" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="taskName">
              <a-input v-model="model.taskName" placeholder="请输入任务名称"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="是否在线报表" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="isOnline">
              <j-dict-select-tag type="list" v-model="model.isOnline" dictCode="yn" placeholder="请选择是否在线报表" />
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="报表id" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="reportId">
              <a-input v-model="model.reportId" placeholder="请输入报表id"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="附件导出链接" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="linkUrl">
              <a-input v-model="model.linkUrl" placeholder="请输入附件导出链接"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="邮件标题" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="mailTitle">
              <a-input v-model="model.mailTitle" placeholder="请输入邮件标题"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="参数" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="params">
              <a-input v-model="model.params" placeholder="请输入参数"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="附件名称" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="attachName">
              <a-input v-model="model.attachName" placeholder="请输入附件名称"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="接收邮箱" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="toMail">
              <a-input v-model="model.toMail" placeholder="请输入接收邮箱"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="抄送邮箱" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="ccMail">
              <a-input v-model="model.ccMail" placeholder="请输入抄送邮箱"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="是否启用" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="isAble">
              <j-dict-select-tag type="list" v-model="model.isAble" dictCode="yn" placeholder="请选择是否启用" />
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="任务分组" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="taskGroup">
              <a-input v-model="model.taskGroup" placeholder="请输入任务分组"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="邮件内容" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="mailContent">
              <a-textarea  placeholder="请输入邮件内容"  v-model="model.mailContent" rows="4"  />
              <!--<a-input v-model="model.mailContent" placeholder="请输入邮件内容"  ></a-input>-->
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
    name: 'MailTaskForm',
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
          add: "/sys/mailTask/add",
          edit: "/sys/mailTask/edit",
          queryById: "/sys/mailTask/queryById"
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

