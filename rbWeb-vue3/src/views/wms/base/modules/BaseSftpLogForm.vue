<template>
  <a-spin :spinning="confirmLoading">
    <j-form-container :disabled="formDisabled">
      <template v-slot:detail>
<a-form-model ref="form" :model="model" :rules="validatorRules" >
        <a-row>
          <a-col :span="8">
            <a-form-model-item label="接收时间" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="createTime">
              <j-date placeholder="请选择接收时间"  v-model="model.createTime" :show-time="true" date-format="YYYY-MM-DD HH:mm:ss" style="width: 100%" />
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="分组定义" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="configGroup">
              <a-input v-model="model.configGroup" placeholder="请输入分组定义"  ></a-input>
            </a-form-model-item>
          </a-col>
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
            <a-form-model-item label="SFTP读取路径" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="sftpPath">
              <a-input v-model="model.sftpPath" placeholder="请输入SFTP读取路径"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="SFTP文件名称" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="sftpFile">
              <a-input v-model="model.sftpFile" placeholder="请输入SFTP文件名称"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="本地存储路径" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="localPath">
              <a-input v-model="model.localPath" placeholder="请输入本地存储路径"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="本地文件名称" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="localFile">
              <a-input v-model="model.localFile" placeholder="请输入本地文件名称"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="是否已经读取" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="isRead">
              <a-input v-model="model.isRead" placeholder="请输入是否已经读取"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="读取时间" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="readTime">
              <j-date placeholder="请选择读取时间" v-model="model.readTime"  style="width: 100%" />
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
    name: 'BaseSftpLogForm',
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
          add: "/base/baseSftpLog/add",
          edit: "/base/baseSftpLog/edit",
          queryById: "/base/baseSftpLog/queryById"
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

