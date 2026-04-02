<template>
  <a-spin :spinning="confirmLoading">
    <j-form-container :disabled="formDisabled">
      <template v-slot:detail>
<a-form-model ref="form" :model="model" :rules="validatorRules" >
        <a-row>
          <a-col :span="24">
            <a-form-model-item :label="$t('仓库代码')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="warehouseCode">
              <j-search-select-tag v-model="model.warehouseCode" dict="conf_wh,wh_name,warehouse_code" :placeholder="$t('请选择仓库代码')"  />
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item :label="$t('存储单元标识编号')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="binUnitTypeNo">
              <a-input v-model="model.binUnitTypeNo" :placeholder="$t('请输入存储单元标识编号')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item :label="$t('存储单元标识')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="binUnitTypeDesc">
              <a-input v-model="model.binUnitTypeDesc" :placeholder="$t('请输入存储单元标识')"  ></a-input>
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
    name: 'ConfMatStorUnitMarkedForm',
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
           warehouseCode: [
              { required: true, message: '请输入仓库代码!'},
           ],
           binUnitTypeNo: [
              { required: true, message: '请输入存储单元标识编号!'},
             { validator: (rule, value, callback) => validateDuplicateValue('conf_mat_stor_unit_marked', 'bin_unit_type_no', value, this.model.id, callback)},

           ],
           binUnitTypeDesc: [
              { required: true, message: '请输入描述!'},
           ],
        },
        url: {
          add: "/wmsConfig/confMatStorUnitMarked/add",
          edit: "/wmsConfig/confMatStorUnitMarked/edit",
          queryById: "/wmsConfig/confMatStorUnitMarked/queryById"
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
