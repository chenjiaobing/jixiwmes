<template>
  <a-spin :spinning="confirmLoading">
    <j-form-container :disabled="formDisabled">
      <template v-slot:detail>
<a-form-model ref="form" :model="model" :rules="validatorRules" >
        <a-row>
          <a-col :span="24">
            <a-form-model-item :label="$t('仓库代码')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="warehouseCode">
              <j-search-select-tag v-model="model.warehouseCode" dict="conf_wh,wh_name,warehouse_code" :placeholder="$t('请选择')"  />
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item :label="$t('存储类型代码')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="storTypeNo">
              <j-popup
                v-model="model.storTypeNo"
                code="StorTypeNo"
                org-fields="stor_type_no"
                dest-fields="storTypeNo"
                field="storTypeNo"/>
              <!-- <j-search-select-tag v-model="model.storTypeNo" dict="conf_stor_type,stor_type_name,stor_type_no" :placeholder="$t('请选择')"  /> -->
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item :label="$t('存储区编号')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="storAreaNo">
              <a-input v-model="model.storAreaNo" :placeholder="$t('请输入')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item :label="$t('存储区')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="storArea">
              <a-input v-model="model.storArea" :placeholder="$t('请输入')"  ></a-input>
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
    name: 'ConfStorAreaForm',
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
           storTypeNo: [
              { required: true, message: '请输入存储类型代码!'},
           ],
           storAreaNo: [
              { required: true, message: '请输入存储区编号!'},
             { validator: (rule, value, callback) => validateDuplicateValue('conf_stor_area', 'STOR_AREA_NO', value, this.model.id, callback)},

           ],
           storArea: [
              { required: true, message: '请输入存储区!'},

           ],
        },
        url: {
          add: "/wmsConfig/confStorArea/add",
          edit: "/wmsConfig/confStorArea/edit",
          queryById: "/wmsConfig/confStorArea/queryById"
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
