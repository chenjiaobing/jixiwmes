<template>
  <a-spin :spinning="confirmLoading">
    <j-form-container :disabled="formDisabled">
      <a-form-model ref="form" :model="model" :rules="validatorRules" slot="detail">
        <a-row>
          <a-col :span="span">
            <a-form-model-item :label="$t('仓库')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="whNo">
              <j-search-select-tag v-model="model.whNo" dict="conf_wh,wh_name,warehouseCode" :placeholder="$t('请选择')"  />
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('存储单元')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="binUnitTypeNo">
              <j-search-select-tag v-model="model.binUnitTypeNo" dict="conf_mat_stor_unit_marked,bin_unit_type_desc,bin_unit_type_no" :placeholder="$t('请选择')"  />
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('仓位类型1')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="bin1">
              <a-input v-model="model.bin1" :placeholder="$t('请输入1')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('仓位类型2')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="bin2">
              <a-input v-model="model.bin2" :placeholder="$t('请输入2')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('仓位类型3')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="bin3">
              <a-input v-model="model.bin3" :placeholder="$t('请输入3')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('仓位类型4')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="bin4">
              <a-input v-model="model.bin4" :placeholder="$t('请输入4')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('仓位类型5')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="bin5">
              <a-input v-model="model.bin5" :placeholder="$t('请输入5')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('仓位类型6')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="bin6">
              <a-input v-model="model.bin6" :placeholder="$t('请输入6')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('仓位类型7')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="bin7">
              <a-input v-model="model.bin7" :placeholder="$t('请输入7')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('仓位类型8')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="bin8">
              <a-input v-model="model.bin8" :placeholder="$t('请输入8')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('仓位类型9')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="bin9">
              <a-input v-model="model.bin9" :placeholder="$t('请输入9')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('仓位类型10')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="bin10">
              <a-input v-model="model.bin10" :placeholder="$t('请输入10')"  ></a-input>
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
    name: 'ConfStrategyBinTypeForm',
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
          sm: { span: 10 },
        },
        wrapperCol: {
          xs: { span: 24 },
          sm: { span: 14 },
        },
        span:'12',
        confirmLoading: false,
        validatorRules: {
           whNo: [
              { required: true, message: '请输入仓库代码!'},
           ],
           binUnitTypeNo: [
              { required: true, message: '请输入存储单元标识编号!'},
           ],
        },
        url: {
          add: "/wmsConfig/confStrategyBinType/add",
          edit: "/wmsConfig/confStrategyBinType/edit",
          queryById: "/wmsConfig/confStrategyBinType/queryById"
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
    this.guidanceConfig = await loadGuidanceConfig('SRC_VIEWS_WMS_CONFIG_MODULES_CONFSTRATEGYBINTYPEFORM')
    
    // Keep original image loading logic
    getOperateList('src\views\wms\config\modules\ConfStrategyBinTypeForm.vue').then((res) => {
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