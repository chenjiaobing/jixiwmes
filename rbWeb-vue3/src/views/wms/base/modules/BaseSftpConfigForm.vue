<template>
  <a-spin :spinning="confirmLoading">
    <j-form-container :disabled="formDisabled">
      <template v-slot:detail>
<a-form-model ref="form" :model="model" :rules="validatorRules" >
        <a-row>
          <a-col :span="8">
            <a-form-model-item label="IP地址" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="sftpIp">
              <a-input v-model="model.sftpIp" placeholder="请输入IP地址"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="SFTP端口号" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="sftpPort">
              <a-input v-model="model.sftpPort" placeholder="请输入SFTP端口号"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="用户" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="sftpUser">
              <a-input v-model="model.sftpUser" placeholder="请输入用户"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="密码" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="sftpPass">
              <a-input v-model="model.sftpPass" placeholder="请输入密码"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="SFTP读取路径" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="sftpPath">
              <a-input v-model="model.sftpPath" placeholder="请输入SFTP读取路径"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="本地存储路径" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="localPath">
              <a-input v-model="model.localPath" placeholder="请输入本地存储路径"  ></a-input>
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
    name: 'BaseSftpConfigForm',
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
          add: "/base/baseSftpConfig/add",
          edit: "/base/baseSftpConfig/edit",
          queryById: "/base/baseSftpConfig/queryById"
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
