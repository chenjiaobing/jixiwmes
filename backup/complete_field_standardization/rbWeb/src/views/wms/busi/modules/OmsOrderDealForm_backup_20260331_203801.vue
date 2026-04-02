<template>
  <a-spin :spinning="confirmLoading">
    <j-form-container :disabled="formDisabled">
      <!-- 主表单区域 -->
      <a-form-model ref="form" :model="model" :rules="validatorRules" slot="detail">
        <a-row>
          <!-- <a-col :span="8">
            <a-form-model-item
              label="订单编号"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="omsOrderCode"
            >
              <a-input v-model="model.omsOrderCode" placeholder="请输入订单编号"></a-input>
            </a-form-model-item>
          </a-col> -->
          <a-col :span="8">
            <a-form-model-item
              label="仓库"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="whNo"
            >
              <j-search-select-tag v-model="model.whNo" dict="conf_wh,wh_name,warehouseCode" :placeholder="$t('请选择仓库')" />
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item
              label="电商平台"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="omsCommercePlatform"
            >
              <a-input v-model="model.omsCommercePlatform" placeholder="请输入电商平台"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item
              label="三方订单号"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="omsThirdpartyorderCode"
            >
              <a-input v-model="model.omsThirdpartyorderCode" placeholder="请输入三方订单号"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item
              label="订单类型"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="omsOrderType"
            >
              <a-input v-model="model.omsOrderType" placeholder="请输入订单类型"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item
              label="下单时间"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="omsOrderTime"
            >
              <a-input v-model="model.omsOrderTime" placeholder="请输入下单时间"></a-input>
            </a-form-model-item>
          </a-col>
          <!-- <a-col :span="8" >
            <a-form-model-item label="下载时间" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="omsDownloadTime">
              <a-input v-model="model.omsDownloadTime" placeholder="请输入下载时间" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8" >
            <a-form-model-item label="处理人账号" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="omsHandlerAccount">
              <a-input v-model="model.omsHandlerAccount" placeholder="请输入处理人账号" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8" >
            <a-form-model-item label="处理人" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="omsHandlerName">
              <a-input v-model="model.omsHandlerName" placeholder="请输入处理人" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8" >
            <a-form-model-item label="分派人账号" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="omsTaskAccount">
              <a-input v-model="model.omsTaskAccount" placeholder="请输入分派人账号" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8" >
            <a-form-model-item label="分派人" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="omsTaskName">
              <a-input v-model="model.omsTaskName" placeholder="请输入分派人" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8" >
            <a-form-model-item label="客户编码" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="omsCustomerCode">
              <a-input v-model="model.omsCustomerCode" placeholder="请输入客户编码" ></a-input>
            </a-form-model-item>
          </a-col>-->
          <a-col :span="8">
            <a-form-model-item
              label="供应商名称"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="omsCustomerName"
            >
              <a-input v-model="model.omsCustomerName" placeholder="请输入供应商名称"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item
              label="客户账号"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="omsCustomerAccount"
            >
              <a-input v-model="model.omsCustomerAccount" placeholder="请输入客户账号"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item
              label="收件人"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="omsReceiverName"
            >
              <a-input v-model="model.omsReceiverName" placeholder="请输入收件人"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item
              label="收件人电话"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="omsReceiverPhone"
            >
              <a-input v-model="model.omsReceiverPhone" placeholder="请输入收件人电话"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item
              label="收件人详细地址"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="omsReceiverAddr"
            >
              <a-input v-model="model.omsReceiverAddr" placeholder="请输入收件人详细地址"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item
              label="收货人国家"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="omsReceiverCountry"
            >
              <a-input v-model="model.omsReceiverCountry" placeholder="请输入收货人国家"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item
              label="收货人省份"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="omsReceiverProvince"
            >
              <a-input v-model="model.omsReceiverProvince" placeholder="请输入收货人省份"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item
              label="收货人城市"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="omsReceiverCity"
            >
              <a-input v-model="model.omsReceiverCity" placeholder="请输入收货人城市"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item
              label="收货人地区"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="omsReceiverArea"
            >
              <a-input v-model="model.omsReceiverArea" placeholder="请输入收货人地区"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item
              label="原订单号"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="omsOriginalorderNumber"
            >
              <a-input v-model="model.omsOriginalorderNumber" placeholder="请输入原订单号"></a-input>
            </a-form-model-item>
          </a-col>
          <!-- <a-col :span="8" >
            <a-form-model-item label="订单总数" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="omsOrderTotal">
              <a-input v-model="model.omsOrderTotal" placeholder="请输入订单总数" ></a-input>
            </a-form-model-item>
          </a-col>-->
          <!-- <a-col :span="8" >
            <a-form-model-item label="订单总额" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="omsOrderAmount">
              <a-input v-model="model.omsOrderAmount" placeholder="请输入订单总额" ></a-input>
            </a-form-model-item>
          </a-col>-->
          <a-col :span="8">
            <a-form-model-item
              label="订单状态"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="omsOrderStatus"
            >
              <a-input v-model="model.omsOrderStatus" placeholder="请输入订单状态"></a-input>
            </a-form-model-item>
          </a-col>
          <!-- <a-col :span="8" >
            <a-form-model-item label="付款状态" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="omsPaymentStatus">
              <a-input v-model="model.omsPaymentStatus" placeholder="请输入付款状态" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8" >
            <a-form-model-item label="付款金额" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="omsPaymentAmount">
              <a-input v-model="model.omsPaymentAmount" placeholder="请输入付款金额" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8" >
            <a-form-model-item label="退款状态" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="omsRefundStatus">
              <a-input v-model="model.omsRefundStatus" placeholder="请输入退款状态" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8" >
            <a-form-model-item label="退款金额" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="omsRefundAmount">
              <a-input v-model="model.omsRefundAmount" placeholder="请输入退款金额" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8" >
            <a-form-model-item label="退货状态" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="omsSalereturnStatus">
              <a-input v-model="model.omsSalereturnStatus" placeholder="请输入退货状态" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8" >
            <a-form-model-item label="退货快递单号" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="omsSalereturnTrackingNumber">
              <a-input v-model="model.omsSalereturnTrackingNumber" placeholder="请输入退货快递单号" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8" >
            <a-form-model-item label="退货快递商" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="omsSalereturnTrackingName">
              <a-input v-model="model.omsSalereturnTrackingName" placeholder="请输入退货快递商" ></a-input>
            </a-form-model-item>
          </a-col>-->
          <a-col :span="8">
            <a-form-model-item
              label="结算币种"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="omsSettlementCurrency"
            >
              <a-input v-model="model.omsSettlementCurrency" placeholder="请输入结算币种"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item
              label="发货状态"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="omsShipmentsStatus"
            >
              <a-input v-model="model.omsShipmentsStatus" placeholder="请输入发货状态"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item
              label="发货时间"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="omsShipmentsTime"
            >
              <a-input v-model="model.omsShipmentsTime" placeholder="请输入发货时间"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item
              label="发货人"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="omsShipmentsPerson"
            >
              <a-input v-model="model.omsShipmentsPerson" placeholder="请输入发货人"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item
              label="发货快递单号"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="omsShipmentsTrackingNumber"
            >
              <a-input v-model="model.omsShipmentsTrackingNumber" placeholder="请输入发货快递单号"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item
              label="发货快递商"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="omsShipmentsTrackingName"
            >
              <a-input v-model="model.omsShipmentsTrackingName" placeholder="请输入发货快递商"></a-input>
            </a-form-model-item>
          </a-col>
          <!-- <a-col :span="8" >
            <a-form-model-item label="合单标志" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="omsMergeorderMark">
              <a-input v-model="model.omsMergeorderMark" placeholder="请输入合单标志" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8" >
            <a-form-model-item label="拆单标志" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="omsApartorderMark">
              <a-input v-model="model.omsApartorderMark" placeholder="请输入拆单标志" ></a-input>
            </a-form-model-item>
          </a-col>-->
          <a-col :span="8">
            <a-form-model-item
              label="快递备注"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="omsExpressRemark"
            >
              <a-input v-model="model.omsExpressRemark" placeholder="请输入快递备注"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item
              label="单据备注"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="omsOrderRemark"
            >
              <a-input v-model="model.omsOrderRemark" placeholder="请输入单据备注"></a-input>
            </a-form-model-item>
          </a-col>
        </a-row>
      </a-form-model>
    </j-form-container>
    <!-- 子表单区域 -->
    <j-editable-table
      :ref="refKeys[0]"
      :loading="omsOrderDealDetailTable.loading"
      :columns="omsOrderDealDetailTable.columns"
      :dataSource="omsOrderDealDetailTable.dataSource"
      :maxHeight="300"
      :disabled="formDisabled"
      :rowNumber="true"
      :rowSelection="true"
      :actionButton="true"
    />
  </a-spin>
</template>

<script>
import { getAction } from '@/api/manage'
import OperateGuidance from '@/components/OperateGuidance'
import { loadGuidanceConfig } from '@/config/operateGuidance'
import { FormTypes, getRefPromise, VALIDATE_NO_PASSED } from '@/utils/JEditableTableUtil'
import { JEditableTableModelMixin } from '@/mixins/JEditableTableModelMixin'
import { validateDuplicateValue } from '@/utils/util'

export default {
  name: 'BusiOrderDealForm',
  mixins: [JEditableTableModelMixin],
  components: {},
  data() {
    return {
      // Operation guidance config (initially empty, loaded from backend)
      guidanceConfig: {},
      imgUrl: '',
      labelCol: {
        xs: { span: 24 },
        sm: { span: 6 }
      },
      wrapperCol: {
        xs: { span: 24 },
        sm: { span: 16 }
      },
      labelCol2: {
        xs: { span: 24 },
        sm: { span: 3 }
      },
      wrapperCol2: {
        xs: { span: 24 },
        sm: { span: 20 }
      },
      model: {},
      // 新增时子表默认添加几行空数据
      addDefaultRowNum: 1,
      validatorRules: {},
      refKeys: ['omsOrderDealDetail'],
      tableKeys: ['omsOrderDealDetail'],
      activeKey: 'omsOrderDealDetail',
      // 拆单合单主表
      omsOrderDealDetailTable: {
        loading: false,
        dataSource: [],
        columns: [
          {
            title: '订单编号',
            key: 'omsOrderCode',
            type: FormTypes.input,
            width: '200px',
            placeholder: '请输入${title}',
            defaultValue: ''
          },
          {
            title: '物料编码',
            key: 'omsGoodsCode',
            type: FormTypes.input,
            width: '200px',
            placeholder: '请输入${title}',
            defaultValue: ''
          },
          {
            title: '物料名称',
            key: 'omsGoodsName',
            type: FormTypes.input,
            width: '200px',
            placeholder: '请输入${title}',
            defaultValue: ''
          },
          {
            title: '物料分类',
            key: 'omsGoodsType',
            type: FormTypes.input,
            width: '200px',
            placeholder: '请输入${title}',
            defaultValue: ''
          },
          {
            title: '下单数量',
            key: 'omsBuyorderNumber',
            type: FormTypes.input,
            width: '200px',
            placeholder: '请输入${title}',
            defaultValue: ''
          },
          {
            title: '计划需求数量',
            key: 'omsShipmentsNumber',
            type: FormTypes.input,
            width: '200px',
            placeholder: '请输入${title}',
            defaultValue: ''
          },
          {
            title: '退货数量',
            key: 'omsSalesreturnNumber',
            type: FormTypes.input,
            width: '200px',
            placeholder: '请输入${title}',
            defaultValue: ''
          },
          {
            title: '物料规格',
            key: 'omsGoodsSpecification',
            type: FormTypes.input,
            width: '200px',
            placeholder: '请输入${title}',
            defaultValue: ''
          },
          {
            title: '是否赠品',
            key: 'omsWhetherGift',
            type: FormTypes.input,
            width: '200px',
            placeholder: '请输入${title}',
            defaultValue: ''
          },
          {
            title: '物料包装',
            key: 'omsGoodsPackage',
            type: FormTypes.input,
            width: '200px',
            placeholder: '请输入${title}',
            defaultValue: ''
          },
          {
            title: '包装体积',
            key: 'omsPackageVolume',
            type: FormTypes.input,
            width: '200px',
            placeholder: '请输入${title}',
            defaultValue: ''
          },
          {
            title: '物料重量',
            key: 'omsGoodsWeight',
            type: FormTypes.input,
            width: '200px',
            placeholder: '请输入${title}',
            defaultValue: ''
          }
        ]
      },
      url: {
        add: '/jeeoms/omsOrderDeal/add',
        edit: '/jeeoms/omsOrderDeal/edit',
        queryById: '/jeeoms/omsOrderDeal/queryById',
        omsOrderDealDetail: {
          list: '/jeeoms/omsOrderDeal/queryOmsOrderDealDetailByMainId'
        }
      }
    }
  },
  props: {
    //表单禁用
    disabled: {
      type: Boolean,
      default: false,
      required: false
    }
  },
  computed: {
    formDisabled() {
      return this.disabled
    }
  }  },
  async mounted() {
    // Dynamically load operation guidance config
    this.guidanceConfig = await loadGuidanceConfig('SRC_VIEWS_WMS_BUSI_MODULES_OMSORDERDEALFORM')
    
    // Keep original image loading logic
    getOperateList('src\views\wms\busi\modules\OmsOrderDealForm.vue').then((res) => {
      this.imgUrl = res
    })
  },
  created() {},
  methods: {
    addBefore() {
      this.omsOrderDealDetailTable.dataSource = []
    },
    getAllTable() {
      let values = this.tableKeys.map(key => getRefPromise(this, key))
      return Promise.all(values)
    },
    /** 调用完edit()方法之后会自动调用此方法 */
    editAfter() {
      this.$nextTick(() => {})
      // 加载子表数据
      if (this.model.id) {
        let params = { id: this.model.id }
        this.requestSubTableData(this.url.omsOrderDealDetail.list, params, this.omsOrderDealDetailTable)
      }
    },
    //校验所有一对一子表表单
    validateSubForm(allValues) {
      return new Promise((resolve, reject) => {
        Promise.all([])
          .then(() => {
            resolve(allValues)
          })
          .catch(e => {
            if (e.error === VALIDATE_NO_PASSED) {
              // 如果有未通过表单验证的子表，就自动跳转到它所在的tab
              this.activeKey = e.index == null ? this.activeKey : this.refKeys[e.index]
            } else {
              console.error(e)
            }
          })
      })
    },
    /** 整理成formData */
    classifyIntoFormData(allValues) {
      let main = Object.assign(this.model, allValues.formValue)
      return {
        ...main, // 展开
        omsOrderDealDetailList: allValues.tablesValue[0].values
      }
    },
    validateError(msg) {
      this.$message.error(msg)
    }
  }
}
</script>

<style scoped>
</style>