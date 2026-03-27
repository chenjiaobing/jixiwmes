<template>
  <a-spin :spinning="confirmLoading">
    <j-form-container :disabled="formDisabled">
      <template v-slot:detail>
<a-form-model ref="form" :model="model" :rules="validatorRules" >
        <a-row>
          <a-col :span="24">
            <a-form-model-item :label="$t('存储类型代码')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="storTypeNo">
              <j-multi-select-tag type="list_multi" v-model="model.storTypeNo" dictCode="conf_stor_type,stor_type_name,stor_type_no" :placeholder="$t('请选择存储类型代码')" />
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item :label="$t('仓位类型')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="binType">
              <a-input v-model="model.binType" :placeholder="$t('请输入仓位类型')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item :label="$t('仓位类型说明')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="binTypeDesc">
              <a-input v-model="model.binTypeDesc" :placeholder="$t('请输入仓位类型说明')"  ></a-input>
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
    name: 'ConfBinTypeForm',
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
           storTypeNo: [
              { required: true, message: '请输入存储类型代码!'},
           ],
           binType: [
              { required: true, message: '请输入仓位类型!'},
             { validator: (rule, value, callback) => validateDuplicateValue('conf_bin_type', 'BIN_TYPE', value, this.model.id, callback)},

           ],
           binTypeDesc: [
              { required: true, message: '请输入仓位类型说明!'},
           ],
        },
        url: {
          add: "/wmsConfig/confBinType/add",
          edit: "/wmsConfig/confBinType/edit",
          queryById: "/wmsConfig/confBinType/queryById"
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
