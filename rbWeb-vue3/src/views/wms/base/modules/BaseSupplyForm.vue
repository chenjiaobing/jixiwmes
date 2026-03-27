<template>
  <a-spin :spinning="confirmLoading">
    <j-form-container :disabled="formDisabled">
      <template v-slot:detail>
<a-form-model ref="form" :model="model" :rules="validatorRules" >
        <a-row>
          <a-col :span="12">
            <a-form-model-item label="账单主体" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="attr1">
              <j-search-select-tag v-model="model.attr1" dict="bms_fi_company,comfi_name,comfi_no" placeholder="请选择账单主体" />
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item label="供应商属性" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="supplyAttr">
              <a-input v-model="model.supplyAttr" placeholder="请输入供应商属性"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item label="供应商代码" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="supplyNo">
              <a-input v-model="model.supplyNo" placeholder="请输入供应商代码"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item label="供应商名称" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="supplyZhName">
              <a-input v-model="model.supplyZhName" placeholder="请输入供应商名称"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item label="合同号" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="contractNo">
              <a-input v-model="model.contractNo" placeholder="请输入合同号"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item label="地址" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="addr">
              <a-input v-model="model.addr" placeholder="请输入地址"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item label="联系人" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="contacts1">
              <a-input v-model="model.contacts1" placeholder="请输入联系人"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item label="手机" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="phoneNum1">
              <a-input v-model="model.phoneNum1" placeholder="请输入手机"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item label="座机" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="landlineNum1">
              <a-input v-model="model.landlineNum1" placeholder="请输入座机"  ></a-input>
            </a-form-model-item>
          </a-col>

          <a-col :span="12">
            <a-form-model-item label="邮箱" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="email">
              <a-input v-model="model.email" placeholder="请输入邮箱"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item label="备注" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="remark">
              <a-input v-model="model.remark" placeholder="请输入备注"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item label="供应商附件" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="supplyFileId">
              <!-- <a-input v-model="model.supplyFileId" placeholder="请输入供应商附件"  ></a-input> -->
                <j-upload v-model="model.supplyFileId" ></j-upload>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item label="营业执照" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="yyzz">
              <j-image-upload v-model="model.yyzz" ></j-image-upload>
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
    name: 'BaseSupplyForm',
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
        attr1: [
                      { required: true, message: '请选择!'},
                   ],
          supplyAttr: [
              { required: true, message: '请输入供应商属性!'},
           ],
           supplyNo: [
              { required: true, message: '请输入供应商代码!'},
             { validator: (rule, value, callback) => validateDuplicateValue('base_supply', 'SUPPLY_NO', value, this.model.id, callback)},

           ],
           supplyZhName: [
              { required: true, message: '请输入供应商名称!'},
           ],
           contractNo: [
              { required: true, message: '请输入合同号!'},
             { validator: (rule, value, callback) => validateDuplicateValue('base_supply', 'contract_NO', value, this.model.id, callback)},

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
           ]
        },
        url: {
          add: "/base/baseSupply/add",
          edit: "/base/baseSupply/edit",
          queryById: "/base/baseSupply/queryById"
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
      uploadChange(type) {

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
