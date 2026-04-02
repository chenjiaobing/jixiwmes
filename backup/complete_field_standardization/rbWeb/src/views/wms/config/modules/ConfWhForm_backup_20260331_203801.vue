<template>
  <a-spin :spinning="confirmLoading">
    <j-form-container :disabled="formDisabled">
      <a-form-model ref="form" :model="model" :rules="validatorRules" slot="detail">
        <a-row>
          <a-col :xs="24" :sm="12">
            <a-form-model-item :label="$t('仓库代码')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="whNo">
              <a-input v-model="model.whNo" :placeholder="$t('请输入仓库代码')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :xs="24" :sm="12">
            <a-form-model-item :label="$t('仓库名称')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="whName">
              <a-input v-model="model.whName" :placeholder="$t('请输入仓库名称')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :xs="24" :sm="12">
            <a-form-model-item :label="$t('波次配置')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="bcNo">
              <j-search-select-tag v-model="model.bcNo" dict="conf_wave,bc_name,bc_no" :placeholder="$t('请选择')"  />
            </a-form-model-item>
          </a-col>
          <a-col :xs="24" :sm="12">
            <a-form-model-item :label="$t('长(CM)')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="attr1">
              <a-input v-model="model.attr1" :placeholder="$t('请输入长')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :xs="24" :sm="12">
            <a-form-model-item :label="$t('宽(CM)')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="attr2">
              <a-input v-model="model.attr2" :placeholder="$t('请输入宽')"  ></a-input>
            </a-form-model-item>
          </a-col>

            <a-col :xs="24" :sm="12">
            <a-form-model-item :label="$t('储位数量')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="storageNumber">
              <a-input v-model="model.storageNumber" :placeholder="$t('请输入储位数量')"  ></a-input>
            </a-form-model-item>
          </a-col>
            <a-col :xs="24" :sm="12">
            <a-form-model-item :label="$t('联系人')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="contacts">
              <a-input v-model="model.contacts" :placeholder="$t('请输入联系人')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :xs="24" :sm="12">
            <a-form-model-item :label="$t('手机号')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="phoneNumber">
              <a-input v-model="model.phoneNumber" :placeholder="$t('请输入手机号码')"  ></a-input>
            </a-form-model-item>
          </a-col>
            <a-col :xs="24" :sm="12">
            <a-form-model-item :label="$t('国家代码')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="countryCode">
              <a-input v-model="model.countryCode" :placeholder="$t('请输入国家代码')"  ></a-input>
            </a-form-model-item>
          </a-col>
            <a-col :xs="24" :sm="12">
            <a-form-model-item :label="$t('省代码')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="stateOrProvinceCode">
              <a-input v-model="model.stateOrProvinceCode" :placeholder="$t('请输入省代码')"  ></a-input>
            </a-form-model-item>
          </a-col>
            <a-col :xs="24" :sm="12">
            <a-form-model-item :label="$t('城市')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="city">
              <a-input v-model="model.city" :placeholder="$t('请输入城市')"  ></a-input>
            </a-form-model-item>
          </a-col>
            <a-col :xs="24" :sm="12">
            <a-form-model-item :label="$t('区域')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="zoneCode">
              <a-input v-model="model.zoneCode" :placeholder="$t('请输入区域')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :xs="24" :sm="12">
            <a-form-model-item :label="$t('详细地址')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="address">
              <a-input v-model="model.address" :placeholder="$t('请输入地址')"  ></a-input>
            </a-form-model-item>
          </a-col>
            <a-col :xs="24" :sm="12">
            <a-form-model-item :label="$t('邮政编码')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="postalCode">
              <a-input v-model="model.postalCode" :placeholder="$t('请输入区域代码')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :xs="24" :sm="12">
            <a-form-model-item :label="$t('下架扫描SN')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="attr2">
              <j-dict-select-tag type="list" v-model="model.attr3" dictCode="is_select" :placeholder="$t('请选择')"/>
            </a-form-model-item>
          </a-col>
          <a-col :xs="24" :sm="12">
            <a-form-model-item :label="$t('附件')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="storeFileId">
              <j-upload v-model="model.storeFileId" ></j-upload>
            </a-form-model-item>
          </a-col>
        </a-row>
      </a-form-model>
    </j-form-container>
  </a-spin>
</template>

<script>

  import { httpAction, getAction } from '@/api/manage'
import OperateGuidance from '@/components/OperateGuidance'
import { loadGuidanceConfig } from '@/config/operateGuidance'
  import { validateDuplicateValue } from '@/utils/util'

  export default {
    name: 'ConfWhForm',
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
          sm: { span: 8 },
        },
        wrapperCol: {
          xs: { span: 24 },
          sm: { span: 14 },
        },
        confirmLoading: false,
        validatorRules: {
           whNo: [
              { required: true, message: '请输入仓库代码!'},
             { validator: (rule, value, callback) => validateDuplicateValue('conf_wh', 'WH_NO', value, this.model.id, callback)},

           ],
           whName: [
              { required: true, message: '请输入仓库名称!'},
           ],
           bcNo: [
              { required: true, message: '请选择波次配置!'},
           ],
        },
        url: {
          add: "/wmsConfig/confWh/add",
          edit: "/wmsConfig/confWh/edit",
          queryById: "/wmsConfig/confWh/queryById"
        }
      }
    },
    computed: {
      formDisabled(){
        return this.disabled
      },
    }  },
  async mounted() {
    // Dynamically load operation guidance config
    this.guidanceConfig = await loadGuidanceConfig('SRC_VIEWS_WMS_CONFIG_MODULES_CONFWHFORM')
    
    // Keep original image loading logic
    getOperateList('src\views\wms\config\modules\ConfWhForm.vue').then((res) => {
      this.imgUrl = res
    })
  },
  created() {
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
            if(!this.model.id){
              httpurl+=this.url.add;
              method = 'post';
            }else{
              httpurl+=this.url.edit;
               method = 'put';
            }
            httpAction(httpurl,this.model,method).then((res)=>{
              if(res.success){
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