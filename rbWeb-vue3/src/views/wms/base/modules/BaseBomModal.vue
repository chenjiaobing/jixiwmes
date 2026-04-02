<template>
  <j-modal
    :maskClosable="false"
    :title="title"
    :width="width"
    :visible="visible"
    :confirmLoading="confirmLoading"
    switchFullscreen
    @ok="handleOk"
    @cancel="handleCancel"
    :cancelText="$t('关闭')">
    <a-spin :spinning="confirmLoading">
      <a-form-model ref="form" :model="model" :rules="validatorRules">
        <a-row>
           <a-col :xs="24" :sm="12">
             <a-form-model-item :label="$t('BOM类型')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="assemblyType">
               <!-- <a-input v-model="model.assemblyType" :placeholder="$t('BOM类型')" ></a-input> -->
              <j-dict-select-tag v-model="model.assemblyType" dictCode="assemby_type" :placeholder="$t('请选择')" />
             </a-form-model-item>
           </a-col>
          <a-col :xs="24" :sm="12">
            <a-form-model-item :label="$t('物料件号')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="motherNo1">
              <j-popup
                v-model="model.motherNo1"
                field="motherNo1"
                org-fields="material_code,material_name,basic_unit,supply_no,supplier_name"
                dest-fields="motherNo1,wholeZhName,unit,wholeSupplyNo,wholeSupply"
                code="base_goods_sup"
                :multi="false"
                @input="popupCallback"
                :placeholder="$t('请选择')"
                />
            </a-form-model-item>
          </a-col>
          <a-col :xs="24" :sm="12">
            <a-form-model-item :label="$t('物料名称')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="wholeZhName">
              <a-input v-model="model.wholeZhName" :placeholder="$t('请输入物料名称')" disabled></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :xs="24" :sm="12">
            <a-form-model-item :label="$t('单位')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="unit">
              <a-input v-model="model.unit" :placeholder="$t('请输入单位')" disabled></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :xs="24" :sm="12">
             <a-form-model-item :label="$t('供应商代码')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="wholeSupplyNo">
               <a-input v-model="model.wholeSupplyNo" :placeholder="$t('请输入供应商代码')" disabled></a-input>
             </a-form-model-item>
           </a-col>
           <a-col :xs="24" :sm="12">
             <a-form-model-item :label="$t('供应商名称')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="wholeSupply">
               <a-input v-model="model.wholeSupply" :placeholder="$t('请输入供应商名称')" disabled></a-input>
             </a-form-model-item>
           </a-col>

        </a-row>
      </a-form-model>
    </a-spin>
  </j-modal>
</template>

<script>

  import { httpAction } from '@/api/manage'
  import { validateDuplicateValue } from '@/utils/util'

  export default {
    name: "BaseBomModal",
    components: {
    },
    data () {
      return {
        title:"操作",
        width:800,
        visible: false,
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
           motherNo1: [
              { required: true, message: '请输入母件号1!'},
           ],
        },
        url: {
          add: "/base/baseBom/add",
          edit: "/base/baseBom/edit",
        }

      }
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
      close () {
        this.$emit('close');
        this.visible = false;
        this.$refs.form.clearValidate();
      },
      handleOk () {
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
              that.close();
            })
          }else{
             return false
          }
        })
      },
      handleCancel () {
        this.close()
      },
      popupCallback(value,row) {
        this.model = Object.assign(this.model, row);
      },


    }
  }
</script>
