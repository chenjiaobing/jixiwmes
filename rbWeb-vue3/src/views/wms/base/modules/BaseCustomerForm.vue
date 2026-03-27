<template>
  <a-spin :spinning="confirmLoading">
    <j-form-container :disabled="formDisabled">
      <template v-slot:detail>
<a-form-model ref="form" :model="model" :rules="validatorRules" >
        <a-row>
          <a-col :span="12">
            <a-form-model-item :label="$t('客户属性')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="cusAttr">
              <!-- <a-input v-model="model.cusAttr" :placeholder="$t('请输入客户属性')"  ></a-input> -->
              <j-dict-select-tag
                type="list"
                v-model="model.cusAttr"
                dictCode="client_property"
                :placeholder="$t('请选择客户属性')"
              />
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('客户编码')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="cusNo">
              <a-input v-model="model.cusNo" :placeholder="$t('请输入客户编码')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('供应商名称')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="cusZhName">
              <a-input v-model="model.cusZhName" :placeholder="$t('请输入供应商名称')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('合同号')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="contractNo">
              <a-input v-model="model.contractNo" :placeholder="$t('请输入合同号')"  ></a-input>
            </a-form-model-item>
          </a-col>

          <a-col :span="12">
            <a-form-model-item :label="$t('地址')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="addr">
              <a-input v-model="model.addr" :placeholder="$t('请输入地址')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('邮箱')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="email">
              <a-input v-model="model.email" :placeholder="$t('请输入邮箱')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('联系人1')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="contacts1">
              <a-input v-model="model.contacts1" :placeholder="$t('请输入联系人1')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('手机1')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="phoneNum1">
              <a-input v-model="model.phoneNum1" :placeholder="$t('请输入手机1')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('座机1')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="landlineNum1">
              <a-input v-model="model.landlineNum1" :placeholder="$t('请输入座机1')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('联系人2')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="contacts2">
              <a-input v-model="model.contacts2" :placeholder="$t('请输入联系人2')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('手机2')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="phoneNum2">
              <a-input v-model="model.phoneNum2" :placeholder="$t('请输入手机2')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('座机2')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="landlineNum2">
              <a-input v-model="model.landlineNum2" :placeholder="$t('请输入座机2')"  ></a-input>
            </a-form-model-item>
          </a-col>
  <a-col :span="12">
  <a-form-model-item :label="$t('备注')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="remark">
  <a-input v-model="model.remark" :placeholder="$t('请输入备注')"  ></a-input>
  </a-form-model-item>
  </a-col>



          <a-col :span="12">
            <a-form-model-item :label="$t('客户附件')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="supplyFileId">
              <!-- <a-input v-model="model.supplyFileId" :placeholder="$t('请输入客户附件')"  ></a-input> -->
              <!-- <a-upload
                  name="file"
                  :multiple="false"
                  :action="minioUploadAction"
                  :headers="tokenHeader"
                  :showUploadList="false"
                  :beforeUpload="beforeUpload"
                  @change="handleChange">
                <a-button>
                 <a-icon type="upload"/>
                    请上传客户附件
                 </a-button>
            </a-upload> -->
            <j-upload v-model="model.supplyFileId" ></j-upload>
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
    name: 'BaseCustomerForm',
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
          cusAttr: [
              { required: true, message: '请输入客户属性!'},
           ],
           cusNo: [
              { required: true, message: '请输入客户编码!'},
             { validator: (rule, value, callback) => validateDuplicateValue('base_customer', 'cus_No', value, this.model.id, callback)},

           ],
           cusZhName: [
              { required: true, message: '请输入供应商名称!'},
           ],
           contractNo: [
              { required: true, message: '请输入合同号!'},
           ],
           yyzz: [
              { required: true, message: '请上传营业执照!'},
           ],
           addr: [
              { required: true, message: '请输入地址!'},
           ],
           contacts1: [
              { required: true, message: '请输入联系人1'},
           ],
           phoneNum1: [
              { required: true, message: '请输入手机1'},
           ],
          //  landlineNum1: [
          //     { required: true, message: '请输入座机1'},
          //  ],
          //  contacts2: [
          //     { required: true, message: '请输入联系人2'},
          //  ],
          //  phoneNum2: [
          //     { required: true, message: '请输入手机2'},
          //  ],
          //  landlineNum2: [
          //     { required: true, message: '请输入座机2'},
          //  ],
           email: [
              { required: true, message: '请输入邮箱'},
           ],
           supplyFileId: [
              { required: true, message: '请上传客户附件'},
           ],
        },
        url: {
          add: "/base/baseCustomer/add",
          edit: "/base/baseCustomer/edit",
          queryById: "/base/baseCustomer/queryById"
        }
      }
    },
    computed: {
      formDisabled() {
        return this.disabled
      },
      uploadAction() {
        return window._CONFIG['domianURL'] + this.url.upload;
      },
      minioUploadAction() {
        return window._CONFIG['domianURL'] + this.url.minioUpload;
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
      beforeUpload(file) {
        var fileType = file.type;
        if (fileType === 'image') {
          if (fileType.indexOf('image') < 0) {
            this.$message.warning('请上传图片');
            return false;
          }
        } else if (fileType === 'file') {
          if (fileType.indexOf('image') >= 0) {
            this.$message.warning('请上传文件');
            return false;
          }
        }
        return true
      },
      handleChange(info) {
        if (info.file.status === 'done') {
          if (info.file.response.success) {
            this.loadData()
            this.$message.success(`${info.file.name} 上传成功!`);
          } else {
            this.$message.error(`${info.file.response.message}`);
          }
        } else if (info.file.status === 'error') {
          this.$message.error(`${info.file.response.message}`);
        }
      },
    }
  }
</script>
