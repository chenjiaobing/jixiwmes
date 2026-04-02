<template>
  <a-spin :spinning="confirmLoading">
    <j-form-container :disabled="formDisabled">
      <a-form-model ref="form" :model="model" :rules="validatorRules" slot="detail">
        <a-row>
          <a-col :span="8">
            <a-form-model-item label="出入库类型" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="stype">
              <j-dict-select-tag type="list" v-model="model.stype" dictCode="stype" placeholder="请选择出入库类型" />
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="单据类型" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="orderType">
              <j-dict-select-tag type="list" v-model="model.orderType" dictCode="order_type_all" placeholder="请选择单据类型" />
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="单据编号" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="orderNo">
              <a-input v-model="model.orderNo" placeholder="请输入单据编号"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="供应商代码" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="suplyCode">
              <j-popup
                v-model="model.suplyCode"
                field="suplyCode"
                org-fields="supply_no,supply_zh_name"
                dest-fields="suplyCode,suplyName"
                code="base_supply_by_code"
                :multi="true"
                @input="popupCallback"
                />
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="供应商名称" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="suplyName">
              <a-input v-model="model.suplyName" placeholder="请输入供应商名称"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="客户号" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="cusNo">
              <a-input v-model="model.cusNo" placeholder="请输入客户号"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="记录时间" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="dateTime">
              <j-date placeholder="请选择记录时间"  v-model="model.dateTime" :show-time="true" date-format="YYYY-MM-DD HH:mm:ss" style="width: 100%" />
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="车牌号" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="carNo">
              <a-input v-model="model.carNo" placeholder="请输入车牌号"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="货物来源" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="shPlace">
              <j-dict-select-tag type="list" v-model="model.shPlace" dictCode="sh_place" placeholder="请选择货物来源" />
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="需求部门" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="needDept">
              <j-dict-select-tag type="list" v-model="model.needDept" dictCode="need_dept" placeholder="请选择需求部门" />
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="出库类型" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="outmType">
              <j-dict-select-tag type="list" v-model="model.outmType" dictCode="out_type" placeholder="请选择出库类型" />
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="仓库代码" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="whno">
              <j-dict-select-tag type="list" v-model="model.whno" dictCode="conf_wh,wh_name,wh_no" placeholder="请选择仓库代码" />
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="物料件号" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="goodsNo">
              <j-popup
                v-model="model.goodsNo"
                field="goodsNo"
                org-fields="goods_no,goods_name,basic_unit,mianjian_type"
                dest-fields="goodsNo,goodsName,unit,mianjianType"
                code="base_goods_join_supply"
                :multi="true"
                @input="popupCallback"
                />
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="物料名称" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="goodsName">
              <a-input v-model="model.goodsName" placeholder="请输入物料名称"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="计划数量" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="planNum">
              <a-input-number v-model="model.planNum" placeholder="请输入计划数量" style="width: 100%" />
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="存储类型代码" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="storTypeNo">
              <a-input v-model="model.storTypeNo" placeholder="请输入存储类型代码"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="仓位" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="binNo">
              <j-popup
                v-model="model.binNo"
                field="binNo"
                org-fields="bin_no,goods_stor_type_no"
                dest-fields="binNo,storTypeNo"
                code="base_bin_by_store_type_pop"
                :multi="true"
                @input="popupCallback"
                />
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="盛具码" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="stackNo">
              <a-input v-model="model.stackNo" placeholder="请输入盛具码"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="备注" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="remark">
              <a-textarea v-model="model.remark" rows="4" placeholder="请输入备注" />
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
    name: 'BusiImOmLogForm',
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
        },
        url: {
          add: "/busi/busiImOmLog/add",
          edit: "/busi/busiImOmLog/edit",
          queryById: "/busi/busiImOmLog/queryById"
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
    this.guidanceConfig = await loadGuidanceConfig('SRC_VIEWS_WMS_BUSI_MODULES_BUSIIMOMLOGFORM')
    
    // Keep original image loading logic
    getOperateList('src\views\wms\busi\modules\BusiImOmLogForm.vue').then((res) => {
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