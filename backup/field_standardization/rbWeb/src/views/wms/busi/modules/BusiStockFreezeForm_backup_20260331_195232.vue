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
                org-fields="goods_no,goods_name"
                dest-fields="goodsNo,goodsName"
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
              <a-input v-model="model.suplyCode" :placeholder="$t('请输入供应商代码')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('供应商名称')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="suplyName">
              <a-input v-model="model.suplyName" :placeholder="$t('请输入供应商名称')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('存储类型代码')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="storTypeNo">
              <a-input v-model="model.storTypeNo" :placeholder="$t('请输入存储类型代码')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('存储类型名称')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="storTypeName">
              <a-input v-model="model.storTypeName" :placeholder="$t('请输入存储类型名称')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('是否虚拟件')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="isXuni">
              <j-dict-select-tag type="radio" v-model="model.isXuni" dictCode="is_select" :placeholder="$t('请选择是否虚拟件')" />
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('库位编码')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="storageCode">
              <!-- <j-popup
                v-model="model.storageCode"
                field="storageCode"
                org-fields=""
                dest-fields=""
                code=""
                :multi="true"
                @input="popupCallback"
                />-->
              <a-input v-model="model.storageCode" :placeholder="$t('请输入库位编码')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('库存数量')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="stockNum">
              <a-input-number v-model="model.stockNum" :placeholder="$t('请输入库存数量')" style="width: 100%" />
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('可用数量')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="useableNum">
              <a-input-number v-model="model.useableNum" :placeholder="$t('请输入可用数量')" style="width: 100%" />
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('冻结状态')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="freezeStatus">
              <j-dict-select-tag type="list" v-model="model.freezeStatus" dictCode="freeze_status" :placeholder="$t('请选择冻结状态')" />
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('物料类型')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="useType">
              <a-input v-model="model.useType" :placeholder="$t('请输入物料类型')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('原厂批次')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="produceBatchNo">
              <a-input v-model="model.produceBatchNo" :placeholder="$t('请输入原厂批次')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('单位')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="unit">
              <!-- <j-popup
                v-model="model.unit"
                field="unit"
                org-fields=""
                dest-fields=""
                code=""
                :multi="true"
                @input="popupCallback"
                /> -->
                <j-search-select-tag v-model="model.unit" dict="base_unit,unit,unit" :placeholder="$t('请选择单位')"  />
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('库存类型')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="storageType">
              <j-dict-select-tag type="list" v-model="model.storageType" dictCode="storage_type" :placeholder="$t('请选择库存类型')" />
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('载具码')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="stackNo">
              <a-input v-model="model.stackNo" :placeholder="$t('请输入载具码')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('冻结类型')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="freezeType">
              <j-dict-select-tag type="list" v-model="model.freezeType" :placeholder="$t('请选择冻结类型')" />
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('冻结时间')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="freezeTime">
              <j-date :placeholder="$t('请选择冻结时间')"  v-model="model.freezeTime" :show-time="true" date-format="YYYY-MM-DD HH:mm:ss" style="width: 100%" />
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('冻结人')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="freezeUser">
              <a-input v-model="model.freezeUser" :placeholder="$t('请输入冻结人')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('解冻时间')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="jdTime">
              <j-date :placeholder="$t('请选择解冻时间')"  v-model="model.jdTime" :show-time="true" date-format="YYYY-MM-DD HH:mm:ss" style="width: 100%" />
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('解冻人')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="jdUser">
              <a-input v-model="model.jdUser" :placeholder="$t('请输入解冻人')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('解冻原因')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="jdDesc">
              <a-input v-model="model.jdDesc" :placeholder="$t('请输入解冻原因')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('解冻备注')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="jdRemark">
              <a-input v-model="model.jdRemark" :placeholder="$t('请输入解冻备注')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <!-- <a-col :span="span">
            <a-form-model-item :label="$t('创建人')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="createBy">
              <a-input v-model="model.createBy" :placeholder="$t('请输入创建人')" style="width: 100%" />
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('创建日期')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="createTime">
              <j-date v-model="model.createTime" :placeholder="$t('请选择创建日期')" style="width: 100%" />
            </a-form-model-item>
          </a-col> -->
          <a-col :span="span">
            <a-form-model-item :label="$t('备注')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="remark">
              <a-input v-model="model.remark" :placeholder="$t('请输入备注')"  ></a-input>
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
    name: 'BusiStockFreezeForm',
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
        span:'12',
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
          add: "/busi/busiStockFreeze/add",
          edit: "/busi/busiStockFreeze/edit",
          queryById: "/busi/busiStockFreeze/queryById"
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
    this.guidanceConfig = await loadGuidanceConfig('SRC_VIEWS_WMS_BUSI_MODULES_BUSISTOCKFREEZEFORM')
    
    // Keep original image loading logic
    getOperateList('src\views\wms\busi\modules\BusiStockFreezeForm.vue').then((res) => {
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
      popupCallback(value,row){
         this.model = Object.assign(this.model, row);
      },
    }
  }
</script>