<template>
  <a-spin :spinning="confirmLoading">
    <j-form-container :disabled="formDisabled">
      <a-form-model ref="form" :model="model" :rules="validatorRules" slot="detail">
        <a-row>
          <a-col :span="span">
            <a-form-model-item :label="$t('物料件号')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="goodsNo">
              <j-popup
                v-model="model.goodsNo"
                field="goodsNo"
                org-fields="goods_no,goods_name,basic_unit"
                dest-fields="goodsNo,goodsName,taskUnit"
                code="base_goods"
                :multi="true"
                @input="popupCallback"
                />
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('物料名称')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="goodsName">
              <a-input v-model="model.goodsName" :placeholder="$t('请输入物料名称')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('供应商代码')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="suplyCode">
              <j-popup
                v-model="model.suplyCode"
                field="suplyCode"
                org-fields="supply_no,supply_zh_name"
                dest-fields="suplyCode,suplyName"
                code="base_supply"
                :multi="false"
                @input="popupCallback"
                />
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('供应商名称')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="suplyName">
              <a-input v-model="model.suplyName" :placeholder="$t('请输入供应商名称')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('存储类型编码')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="storTypeNo">
              <j-popup
                v-model="model.storTypeNo"
                field="storTypeNo"
                org-fields="stor_type_no,stor_type_name"
                dest-fields="storTypeNo,storTypeName"
                code="conf_stor_type"
                :multi="true"
                @input="popupCallback"
                />
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('存储类型名称')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="storTypeName">
              <a-input v-model="model.storTypeName" :placeholder="$t('请输入存储类型名称')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <!-- <a-col :span="span">
            <a-form-model-item :label="$t('供应商代码')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="suplyCode">
              <j-popup
                v-model="model.suplyCode"
                field="suplyCode"
                org-fields="supply_no,supply_zh_name"
                dest-fields="suplyCode,suplyName"
                code="base_supply"
                :multi="false"
                @input="popupCallback"
                />
            </a-form-model-item>
          </a-col> -->
          <!-- <a-col :span="span">
            <a-form-model-item :label="$t('供应商名称')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="suplyName">
              <a-input v-model="model.suplyName" :placeholder="$t('请输入供应商名称')"  ></a-input>
            </a-form-model-item>
          </a-col> -->
          <a-col :span="span">
            <a-form-model-item :label="$t('存储类型编码')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="storTypeNo">
              <j-popup
                v-model="model.storTypeNo"
                field="storTypeNo"
                org-fields="stor_type_no,stor_type_name"
                dest-fields="storTypeNo,storTypeName"
                code="conf_stor_type"
                :multi="true"
                @input="popupCallback"
                />
            </a-form-model-item>
          </a-col>
          <!-- <a-col :span="span">
            <a-form-model-item :label="$t('存储类型名称')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="storTypeName">
              <a-input v-model="model.storTypeName" :placeholder="$t('请输入存储类型名称')"  ></a-input>
            </a-form-model-item>
          </a-col> -->
          <a-col :span="span">
            <a-form-model-item :label="$t('是否虚拟件')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="isXuni">
              <!-- <a-input-number v-model="model.isXuni" :placeholder="$t('请输入是否虚拟件')" style="width: 100%" /> -->
              <j-dict-select-tag type="radio" v-model="model.isXuni" dictCode="is_select" :placeholder="$t('请选择是否是虚拟件')" />
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('库存类型')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="storageType">
              <!-- <a-input v-model="model.storageType" :placeholder="$t('请输入库存类型')"  ></a-input> -->
              <j-dict-select-tag type="list" v-model="model.storageType" dictCode="storage_type" :placeholder="$t('请选择库存类型')" />
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('排产类型')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="useType">
              <a-input v-model="model.useType" :placeholder="$t('请输入排产类型')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('BIN值')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="binv">
              <a-input v-model="model.binv" :placeholder="$t('请输入BIN值')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('库位编码')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="storageCode">
              <a-input v-model="model.storageCode" :placeholder="$t('请输入库位编码')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('库存数量')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="stockNum">
              <a-input-number v-model="model.stockNum" :placeholder="$t('请输入库存数量')" :disabled="true" style="width: 100%" />
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('可用数量')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="useableNum">
              <a-input-number v-model="model.useableNum" :placeholder="$t('请输入可用数量')" :disabled="true" style="width: 100%" />
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('单位')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="unit">
              <!-- <a-input v-model="model.unit" :placeholder="$t('请输入单位')"  ></a-input> -->
              <j-search-select-tag v-model="model.unit" dict="base_unit,unit,unit" :placeholder="$t('请选择单位')"  />
            </a-form-model-item>
          </a-col>
          <!-- <a-col :span="span"> -->
            <!-- <a-form-model-item :label="$t('冻结状态')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="freezeStatus"> -->
              <!-- <a-input v-model="model.freezeStatus" :placeholder="$t('请输入冻结状态')"  ></a-input> -->
              <!-- <j-dict-select-tag type="list" v-model="model.freezeStatus" dictCode="freeze_status" :placeholder="$t('请选择冻结状态')" />
            </a-form-model-item>
          </a-col> -->
          <!-- <a-col :span="span">
            <a-form-model-item :label="$t('可用类型')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="useType"> -->
              <!-- <a-input v-model="model.useType" :placeholder="$t('请输入可用类型')"  ></a-input> -->
              <!-- <j-dict-select-tag type="list" v-model="model.useType" dictCode="use_type" :placeholder="$t('请选择可用类型')" />
            </a-form-model-item>
          </a-col> -->
          <a-col :span="span">
            <a-form-model-item :label="$t('生产批次')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="produceBatchNo">
              <a-input v-model="model.produceBatchNo" :placeholder="$t('请输入生产批次')"  ></a-input>
            </a-form-model-item>
          </a-col>
  <a-col :span="span">
  <a-form-model-item :label="$t('生产日期')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="imBatchNo">
  <a-input v-model="model.imBatchNo" :placeholder="$t('请输入生产日期')"  ></a-input>
  </a-form-model-item>
  </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('载具码')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="stackNo">
              <a-input v-model="model.stackNo" :placeholder="$t('请输入载具码')"  ></a-input>
            </a-form-model-item>
          </a-col>

        </a-row>
      </a-form-model>
    </j-form-container>

      <a-form-model v-if="status == 1">
        <a-row>
          <a-col :span="24">
            <a-form-model-item :label="$t('调帐数量（正负整数）')" :labelCol="labelCol1" :wrapperCol="wrapperCol1" prop="changeStockNum">
              <a-input v-model="model.trimStockNum" :placeholder="$t('请输入调帐数量（正负整数）')" :disabled="status == 2 ? true:false" ></a-input>
            </a-form-model-item>
          </a-col>
        </a-row>
      </a-form-model>
  </a-spin>
</template>

<script>

  import { httpAction, getAction } from '@/api/manage'
import OperateGuidance from '@/components/OperateGuidance'
import { loadGuidanceConfig } from '@/config/operateGuidance'
  import { validateDuplicateValue } from '@/utils/util'

  export default {
    name: 'BusiStockForm',
    components: {
    },
    props: {
      //表单禁用
      disabled: {
        type: Boolean,
        default: false,
        required: false
      },
      status:{
        type: Number,
        default: 1,
        required: false
      },
    },
    data () {
      return {
        model:{
         },
        span:'12',
        labelCol: {
          xs: { span: 24 },
          sm: { span: 10 },
        },
        wrapperCol: {
          xs: { span: 24 },
          sm: { span: 14 },
        },
        labelCol1: {
          xs: { span: 24 },
          sm: { span: 10 },
        },
        wrapperCol1: {
          xs: { span: 24 },
          sm: { span: 14 },
        },
        confirmLoading: false,
        validatorRules: {
        },
        url: {
          add: "/busi/busiStock/add",
          edit: "/busi/busiStock/changeStockNum",
          edit1: "/busi/busiStock/changeStock",
          queryById: "/busi/busiStock/queryById"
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
    this.guidanceConfig = await loadGuidanceConfig('SRC_VIEWS_WMS_BUSI_MODULES_BUSISTOCKFORM')
    
    // Keep original image loading logic
    getOperateList('src\views\wms\busi\modules\BusiStockForm.vue').then((res) => {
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
        record.trimStockNum = 0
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
            if(!this.model.goodsNo){
              httpurl+=this.url.add;
              method = 'post';
            }else{
              if(this.status == 1){
                httpurl+=this.url.edit;
                method = 'put';
              }else{
                httpurl+=this.url.edit1;
                method = 'post';
              }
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
      popupCallback(value,row){
        this.model = Object.assign(this.model, row);
     },
    }
  }
</script>
