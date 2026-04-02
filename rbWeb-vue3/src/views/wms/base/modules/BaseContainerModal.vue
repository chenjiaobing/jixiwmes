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
    cancelText="关闭">
    <a-spin :spinning="confirmLoading">
      <a-form-model ref="form" :model="model" :rules="validatorRules">
        <a-row>
          <a-col :xs="24" :sm="12">
            <a-form-model-item :label="$t('所有者代码')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="ownerNo">
              <!-- <j-search-select-tag v-model="model.ownerNo" dict="base_supply,supply_no,supply_zh_name" :placeholder="请选择所有者代码"/> -->
              <j-popup
                v-model="model.ownerNo"
                field="ownerNo"
                org-fields="supply_no,supply_zh_name"
                dest-fields="ownerNo,ownerName"
                code="base_supply"
                :multi="false"
                @input="popupCallback"
                :placeholder="$t('请选择')"
                />
            </a-form-model-item>
          </a-col>
          <a-col :xs="24" :sm="12">
            <a-form-model-item :label="$t('所有者名称')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="ownerName">
              <a-input v-model="model.ownerName" :placeholder="$t('请输入所有者名称')" disabled></a-input>
              <!-- <j-search-select-tag v-model="model.containerType" dict="base_supply,supply_no,supply_zh_name" :placeholder="$t('请选择所有者名称')"/> -->
            </a-form-model-item>
          </a-col>
            <a-col :xs="24" :sm="12">
            <a-form-model-item :label="$t('盛具类别')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="containerLb">
              <j-dict-select-tag v-model="model.containerLb" dictCode="container_lb" :placeholder="$t('请选择盛具类别')" />
            </a-form-model-item>
          </a-col>
          <a-col :xs="24" :sm="12">
            <a-form-model-item :label="$t('盛具名称')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="containerType">
              <!-- <j-popup
                v-model="model.containerType"
                field="containerType"
                org-fields="container_type"
                dest-fields="containerType"
                code="base_container"
                :multi="false"
                @input="popupCallback"
                /> -->
                 <a-input v-model="model.containerType" :placeholder="$t('请输入盛具名称')" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :xs="24" :sm="12">
            <a-form-model-item :label="$t('长(cm)')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="longs">
              <a-input-number v-model="model.longs" :placeholder="$t('请输入盛具长(cm)')" style="width: 100%" />
            </a-form-model-item>
          </a-col>
          <a-col :xs="24" :sm="12">
            <a-form-model-item :label="$t('宽(cm)')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="widths">
              <a-input-number v-model="model.widths" :placeholder="$t('请输入盛具宽(cm)')" style="width: 100%" />
            </a-form-model-item>
          </a-col>
          <a-col :xs="24" :sm="12">
            <a-form-model-item :label="$t('高(cm)')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="heighs">
              <a-input-number v-model="model.heighs" :placeholder="$t('请输入盛具高(cm)')" style="width: 100%" />
            </a-form-model-item>
          </a-col>
          <a-col :xs="24" :sm="12">
            <a-form-model-item :label="$t('生命周期(月)')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="useLimit">
              <a-input-number v-model="model.useLimit" :placeholder="$t('请输入生命周期(月)')" style="width: 100%" />
            </a-form-model-item>
          </a-col>
          <a-col :xs="24" :sm="12">
            <a-form-model-item :label="$t('容积(cm³)')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="volume">
              <a-input v-model="model.volume" :placeholder="$t('请输入容积(cm³)')" ></a-input>
            </a-form-model-item>
          </a-col>
          <!-- <a-col :xs="24" :sm="12">
            <a-form-model-item :label="$t('容量')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="capacity">
              <a-input v-model="model.capacity" :placeholder="$t('请输入容量')" ></a-input>
            </a-form-model-item>
          </a-col> -->
          <a-col :xs="24" :sm="12">
            <a-form-model-item :label="$t('自重(kg)')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="ownWeight">
              <a-input v-model="model.ownWeight" :placeholder="$t('请输入自重(kg)')" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :xs="24" :sm="12">
            <a-form-model-item :label="$t('自身体积(cm³)')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="ownVolume">
              <a-input v-model="model.ownVolume" :placeholder="$t('请输入自身体积(cm³)')" ></a-input>
            </a-form-model-item>
          </a-col>


          <a-col :xs="24" :sm="12">
            <a-form-model-item :label="$t('存储类型')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="storeType">
           <j-popup
                v-model="model.storeType"
                field="storeType"
                org-fields="stor_type_no,stor_type_name"
                dest-fields="storeType,storTypeName"
                code="conf_stor_type"
                :multi="false"
                :placeholder="$t('请选择')"
                @input="popupCallback"
                />
            </a-form-model-item>
          </a-col>
          <a-col :xs="24" :sm="12">
            <a-form-model-item :label="$t('存放区域')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="storageArea">
             <j-popup
               v-model="model.storageArea"
               field="storageArea"
               org-fields="bin_no"
               dest-fields="storageArea"
               code="base_bin_by_store_type_pop"
               :multi="true"
               :param="param1"
               @input="popupCallback"
               />
            </a-form-model-item>
          </a-col>
          <a-col :xs="24" :sm="12">
            <a-form-model-item :label="$t('库存上限')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="maxStock">
              <a-input v-model="model.maxStock" :placeholder="$t('请输入库存上限')"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :xs="24" :sm="12">
            <a-form-model-item :label="$t('库存下限')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="minStock">
              <a-input v-model="model.minStock" :placeholder="$t('请输入库存下限')"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :xs="24" :sm="12">
            <a-form-model-item :label="$t('备注')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="remark">
              <a-input v-model="model.remark" :placeholder="$t('请输入备注')" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :xs="24" :sm="12">
            <a-form-model-item :label="$t('耗材区分')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="containerGenre">
              <j-dict-select-tag v-model="model.containerGenre" dictCode="container_Genre" :placeholder="$t('请选择耗材区分')" />
            </a-form-model-item>
          </a-col>
          <a-col :xs="24" :sm="12">
            <a-form-model-item :label="$t('是否生成库存')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="containerSta">
              <j-dict-select-tag v-model="model.containerSta" dictCode="if_Store" :placeholder="$t('请选择是否生成库存')" />
            </a-form-model-item>
          </a-col>
          <a-col :xs="24" :sm="12">
             <a-form-model-item :label="$t('库存')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="containerNumber">
              <a-input v-model="model.containerNumber" :placeholder="$t('请输入库存')" ></a-input>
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
    name: "BaseContainerModal",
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
          sm: { span: 8 },
        },
        wrapperCol: {
          xs: { span: 24 },
          sm: { span: 16 },
        },

        confirmLoading: false,
        validatorRules: {
        },
        url: {
          add: "/base/baseContainer/add",
          edit: "/base/baseContainer/edit",
        },

        param1:{
          stor_type_no: " and goods_stor_type_no = ''  "
          },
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

      materialCodeChange(storeType) {
        this.param1 = {
          stor_type_no : " and goods_stor_type_no = '" + storeType + "' "
        }
      },
      popupCallback(value,row) {
        if(row.storeType) {
          this.materialCodeChange(row.storeType)
        }
        this.model = Object.assign(this.model, row);
     },

    }
  }
</script>
