<template>
  <a-spin :spinning="confirmLoading">
    <j-form-container :disabled="formDisabled">
      <!-- 主表单区域 -->
      <a-form-model ref="form" :model="model" :rules="validatorRules" slot="detail">
        <a-row>
          <!-- <a-col :span="8">
            <a-form-model-item label="订单编号" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="omsOrderCode">
              <a-input v-model="model.omsOrderCode" :placeholder="$t('请输入')"></a-input>
            </a-form-model-item>
          </a-col>-->
          <a-col :span="8">
            <a-form-model-item :label="$t('仓库')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="whNo">
               <j-search-select-tag v-model="model.whNo" dict="conf_wh,wh_name,warehouseCode" ::placeholder="$t('请输入')" />
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item
              :label="$t('电商平台')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="omsCommercePlatform"
            >
              <j-dict-select-tag :disabled="isEdit"  v-model="model.omsCommercePlatform" :placeholder="$t('请输入')" dictCode="shopping_website"/>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item
              :label="$t('三方订单号')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="omsThirdpartyorderCode"
            >
              <a-input :disabled="isEdit" v-model="model.omsThirdpartyorderCode" :placeholder="$t('请输入')"></a-input>
            </a-form-model-item>
          </a-col>
          <!-- <a-col :span="8">
            <a-form-model-item
              :label="$t('订单类型')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="omsOrderType"
            >
              <a-input v-model="model.omsOrderType" :placeholder="$t('请输入')"></a-input>
            </a-form-model-item>
          </a-col> -->
          <a-col :span="8">
            <a-form-model-item
              :label="$t('下单时间')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="omsOrderTime"
            >
              <j-date :disabled="isEdit" v-model="model.omsOrderTime" ::placeholder="$t('请选择')" />
            </a-form-model-item>
          </a-col>
          <!-- <a-col :span="8">
            <a-form-model-item :label="$t('下载时间')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="omsDownloadTime">
              <a-input v-model="model.omsDownloadTime" :placeholder="$t('请输入')"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item
              :label="$t('处理人账号')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="omsHandlerAccount"
            >
              <a-input v-model="model.omsHandlerAccount" :placeholder="$t('请输入')"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item :label="$t('处理人')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="omsHandlerName">
              <a-input v-model="model.omsHandlerName" :placeholder="$t('请输入')"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item :label="$t('分派人账号')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="omsTaskAccount">
              <a-input v-model="model.omsTaskAccount" :placeholder="$t('请输入')"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item :label="$t('分派人')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="omsTaskName">
              <a-input v-model="model.omsTaskName" :placeholder="$t('请输入')"></a-input>
            </a-form-model-item>
          </a-col>-->
          <!-- <a-col :span="8">
            <a-form-model-item :label="$t('客户编码')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="omsCustomerCode">
              <a-input v-model="model.omsCustomerCode" :placeholder="$t('请输入')"></a-input>
            </a-form-model-item>
          </a-col>-->
          <!-- <a-col :span="8">
            <a-form-model-item
              :label="$t('供应商名称')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="omsCustomerName"
            >
              <a-input :disabled="isEdit" v-model="model.omsCustomerName" :placeholder="$t('请输入')"></a-input>
            </a-form-model-item>
          </a-col> -->
          <!-- <a-col :span="8">
            <a-form-model-item :label="$t('客户账号')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="omsCustomerAccount">
              <a-input v-model="model.omsCustomerAccount" :placeholder="$t('请输入')"></a-input>
            </a-form-model-item>
          </a-col>-->
          <a-col :span="8">
            <a-form-model-item
              :label="$t('收件人')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="omsReceiverName"
            >
              <a-input :disabled="isEdit" v-model="model.omsReceiverName" :placeholder="$t('请输入')"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item
              :label="$t('收件人电话')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="omsReceiverPhone"
            >
              <a-input  v-model="model.omsReceiverPhone" :placeholder="$t('请输入')"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item
              :label="$t('收货人国家')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="omsReceiverCountry"
            >
              <a-input v-model="model.omsReceiverCountry" :placeholder="$t('请输入')"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item
              :label="$t('收货人所在州')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="omsReceiverProvince"
            >
              <a-input v-model="model.omsReceiverProvince" :placeholder="$t('请输入')"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item
              :label="$t('收货人所在市')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="omsReceiverCity"
            >
              <a-input v-model="model.omsReceiverCity" :placeholder="$t('请输入')"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item
              :label="$t('收货人所在地区')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="omsReceiverArea"
            >
              <a-input v-model="model.omsReceiverArea" :placeholder="$t('请输入')"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item
              :label="$t('收件人详细地址')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="omsReceiverAddr"
            >
              <a-input v-model="model.omsReceiverAddr" :placeholder="$t('请输入')"></a-input>
            </a-form-model-item>
          </a-col>
             <a-col :span="8">
            <a-form-model-item
              :label="$t('收件人详细地址2')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="omsReceiverAddrt"
            >
              <a-input v-model="model.omsReceiverAddrt" :placeholder="$t('请输入')"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item
              :label="$t('收件人详细地址3')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="omsReceiverAddrs"
            >
              <a-input v-model="model.omsReceiverAddrs" :placeholder="$t('请输入')"></a-input>
            </a-form-model-item>
          </a-col>
          <!-- <a-col :span="8">
            <a-form-model-item
              :label="$t('原订单号')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="omsOriginalorderNumber"
            >
              <a-input v-model="model.omsOriginalorderNumber" :placeholder="$t('请输入')"></a-input>
            </a-form-model-item>
          </a-col> -->
          <!-- <a-col :span="8">
            <a-form-model-item :label="$t('订单总数')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="omsOrderTotal">
              <a-input v-model="model.omsOrderTotal" :placeholder="$t('请输入')"></a-input>
            </a-form-model-item>
          </a-col>-->
          <a-col :span="8">
            <a-form-model-item
              :label="$t('订单总额')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="omsOrderAmount"
            >
              <a-input v-model="model.omsOrderAmount" :placeholder="$t('请输入')"></a-input>
            </a-form-model-item>
          </a-col>
          <!-- <a-col :span="8">
            <a-form-model-item :label="$t('订单状态')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="omsOrderStatus">
              <a-input v-model="model.omsOrderStatus" :placeholder="$t('请输入')"></a-input>
            </a-form-model-item>
          </a-col>-->
          <a-col :span="8">
            <a-form-model-item
              :label="$t('付款状态')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="omsPaymentStatus"
            >
              <a-input :disabled="isEdit" v-model="model.omsPaymentStatus" :placeholder="$t('请输入')"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item
              :label="$t('付款金额')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="omsPaymentAmount"
            >
              <a-input v-model="model.omsPaymentAmount" :placeholder="$t('请输入')"></a-input>
            </a-form-model-item>
          </a-col>
          <!-- <a-col :span="8">
            <a-form-model-item :label="$t('退款状态')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="omsRefundStatus">
              <a-input v-model="model.omsRefundStatus" :placeholder="$t('请输入')"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item :label="$t('退款金额')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="omsRefundAmount">
              <a-input v-model="model.omsRefundAmount" :placeholder="$t('请输入')"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item
              :label="$t('退货状态')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="omsSalereturnStatus"
            >
              <a-input v-model="model.omsSalereturnStatus" :placeholder="$t('请输入')"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item
              :label="$t('退货快递单号')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="omsSalereturnTrackingNumber"
            >
              <a-input v-model="model.omsSalereturnTrackingNumber" :placeholder="$t('请输入')"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item
              :label="$t('退货快递商')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="omsSalereturnTrackingName"
            >
              <a-input v-model="model.omsSalereturnTrackingName" :placeholder="$t('请输入')"></a-input>
            </a-form-model-item>
          </a-col>-->
          <a-col :span="8">
            <a-form-model-item
              :label="$t('结算币种')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="omsSettlementCurrency"
            >
              <a-input v-model="model.omsSettlementCurrency" :placeholder="$t('请输入')"></a-input>
            </a-form-model-item>
          </a-col>

          <a-col :span="8">
            <a-form-model-item
              :label="$t('邮政编码')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="omsShipToZipCode"
            >
              <a-input v-model="model.omsShipToZipCode" :placeholder="$t('请输入')"></a-input>
            </a-form-model-item>
          </a-col>

          <a-col :span="8">
            <a-form-model-item
              :label="$t('运输状态')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="omsransport"
            >
              <a-input v-model="model.omsransport " :placeholder="$t('请输入')"></a-input>
            </a-form-model-item>
          </a-col>

          <a-col :span="8">
            <a-form-model-item
              :label="$t('邮箱')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="omsmailbox"
            >
              <a-input v-model="model.omsmailbox" :placeholder="$t('请输入')"></a-input>
            </a-form-model-item>
          </a-col>

          <!-- <a-col :span="8">
            <a-form-model-item :label="$t('发货状态')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="omsShipmentsStatus">
              <a-input v-model="model.omsShipmentsStatus" :placeholder="$t('请输入')"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item :label="$t('发货时间')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="omsShipmentsTime">
              <a-input v-model="model.omsShipmentsTime" :placeholder="$t('请输入')"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item :label="$t('发货人')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="omsShipmentsPerson">
              <a-input v-model="model.omsShipmentsPerson" :placeholder="$t('请输入')"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item
              :label="$t('发货快递单号')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="omsShipmentsTrackingNumber"
            >
              <a-input v-model="model.omsShipmentsTrackingNumber" :placeholder="$t('请输入')"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item
              :label="$t('发货快递商')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="omsShipmentsTrackingName"
            >
              <a-input v-model="model.omsShipmentsTrackingName" :placeholder="$t('请输入')"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item :label="$t('合单标志')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="omsMergeorderMark">
              <a-input v-model="model.omsMergeorderMark" :placeholder="$t('请输入')"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item :label="$t('拆单标志')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="omsApartorderMark">
              <a-input v-model="model.omsApartorderMark" :placeholder="$t('请输入')"></a-input>
            </a-form-model-item>
          </a-col>-->
          <a-col :span="8">
            <a-form-model-item
              :label="$t('快递备注')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="omsExpressRemark"
            >
              <a-input v-model="model.omsExpressRemark" :placeholder="$t('请输入')"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item
              :label="$t('单据备注')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="omsOrderRemark"
            >
              <a-input v-model="model.omsOrderRemark" :placeholder="$t('请输入')"></a-input>
            </a-form-model-item>

          </a-col>
          <a-col :span="8">
            <a-form-model-item
              :label="$t('发货快递单号')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="omsShipmentsTrackingNumber"
            >
              <a-input v-model="model.omsShipmentsTrackingNumber" :placeholder="$t('请输入')"></a-input>
            </a-form-model-item>
          </a-col>
        </a-row>
      </a-form-model>
    </j-form-container>
    <!-- 子表单区域 -->
    <j-editable-table
      :ref="refKeys[0]"
      :loading="omsSaleOrdersDetailTable.loading"
      :columns="omsSaleOrdersDetailTable.columns"
      :dataSource="omsSaleOrdersDetailTable.dataSource"
      :maxHeight="300"
      :disabled="formDisabled"
      :param="param1"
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
import { validateDuplicateValue, replaceSqlKey} from '@/utils/util'

export default {
  name: 'OmsSaleOrdersForm',
  mixins: [JEditableTableModelMixin],
  components: {},
  data() {
    return {
      // Operation guidance config (initially empty, loaded from backend)
      guidanceConfig: {},
      imgUrl: '',
      isEdit:false,
      dictOptions: [
        {
          text: '是',
          value: '1'
        },
        {
          text: '否',
          value: '2'
        }
      ],
      labelCol: {
        xs: { span: 24 },
        sm: { span: 12 }
      },
      wrapperCol: {
        xs: { span: 24 },
        sm: { span: 12 }
      },
      param1:{
        supply_no1:replaceSqlKey(this.$store.getters.authSql.supplyAuthSql,'supply_no','oms_supply_code')
        },
      model: {},
      // 新增时子表默认添加几行空数据
      addDefaultRowNum: 1,
      validatorRules: {
        whNo:[ { required: true, message: '请选择仓库'}, ],
        omsDocumentType:[ { required: true, message: '请选择单据类型'}, ],
        omsCommercePlatform:[ { required: true, message: '请选择电商平台'}, ],
        omsDocumentType:[ { required: true, message: '请选择单据类型'}, ],
        omsCustomerName:[ { required: true, message: '请输入供应商名称'}, ],
        omsReceiverName:[ { required: true, message: '请输入收件人名称'}, ],
        omsReceiverPhone:[ { required: true, message: '请输入收件人电话'}, ],
        omsReceiverAddr:[ { required: true, message: '请输入收件人详细地址'}, ],
        omsReceiverAddr2:[ { required: true, message: '请输入收件人详细地址2'}, ],
        omsReceiverAddr3:[ { required: true, message: '请输入收件人详细地址3'}, ],
        omsShipToZipCode:[ { required: true, message: '邮政编码'}, ],
        // omsransport:[ { required: true, message: '运输状态'}, ],
        omsmailbox:[ { required: true, message: '邮箱'}, ],
        omsReceiverCountry:[ { required: true, message: '请输入收件人国家'}, ],
        omsReceiverProvince:[ { required: true, message: '请输入收件人省份'}, ],
        omsReceiverCity:[ { required: true, message: '请输入收件人城市'}, ],
        // omsReceiverArea:[ { required: true, message: '请输入收件人地区'}, ],
      },
      refKeys: ['omsSaleOrdersDetail'],
      tableKeys: ['omsSaleOrdersDetail'],
      activeKey: 'omsSaleOrdersDetail',
      // oms_sale_orders_detail
      omsSaleOrdersDetailTable: {
        loading: false,
        dataSource: [],
        columns: [
          {
            title: this.$t('物料编码'),
            key: 'omsGoodsCode',
            type: FormTypes.popup,
            popupCode: 'oms_goods',
            destFields: 'omsGoodsCode,omsGoodsName,omsGoodsUnit,mianjianType',
            orgFields: 'oms_goods_code,oms_goods_name,oms_goods_unit,mianjian_type',
            width: '200px',
            placeholder: this.$t('请输入') + ' ${title}',
            validateRules: [{ required: true, message: '${title}不能为空' }],
          },
          {
            title: this.$t('物料名称'),
            key: 'omsGoodsName',
            type: FormTypes.input,
            disabled: true,
            width: '200px',
            placeholder: this.$t('请输入') + ' ${title}',
            defaultValue: '',
            validateRules: [{ required: true, message: '${title}不能为空' }],
          },
          {
            title: this.$t('单位'),
            key: 'omsGoodsUnit',
            type: FormTypes.input,
            width: '200px',
            placeholder: this.$t('请输入') + ' ${title}',
            disabled: true,
            defaultValue: '',
            validateRules: [{ required: true, message: '${title}不能为空' }],
          },
          {
            title: this.$t('计划数量'),
            key: 'omsBuyorderNumber',
            type: FormTypes.input,
            width: '200px',
            placeholder: this.$t('请输入') + ' ${title}',
            defaultValue: '',
            validateRules: [{ required: true, message: '${title}不能为空' }],
          },
          {
            title: this.$t('计划需求数量'),
            key: 'omsShipmentsNumber',
            type: FormTypes.input,
            disabled: true,
            width: '200px',
            placeholder: this.$t('请输入') + ' ${title}',
            defaultValue: ''
          },
          {
            title: this.$t('是否赠品'),
            key: 'omsWhetherGift',
            type: FormTypes.select,
            dictCode: 'is_open',
            width: '200px',
            placeholder: this.$t('请输入') + ' ${title}',
            defaultValue: 'N'
          },
          // {
          //     title: $t(this.$t)('检验类型'),
          //     key: 'mianjianType',
          //     type: FormTypes.input,
          //     disabled: true,
          //     width:"200px",
          //     placeholder: '请选择${title}',
          //     defaultValue:'',
          // },
          // {
          //   title: $t(this.$t)('每箱数量'),
          //   key: 'boxNum',
          //   type: FormTypes.input,
          //   width:"200px",
          //   placeholder: this.$t('请输入') + ' ${title}',
          //   defaultValue:'',
          // },
          // {
          //   title: this.$t('退货数量'),
          //   key: 'omsSalesreturnNumber',
          //   type: FormTypes.input,
          //   width: '200px',
          //   placeholder: this.$t('请输入') + ' ${title}',
          //   defaultValue: ''
          // },
          // {
          //   title: this.$t('物料规格'),
          //   key: 'omsGoodsSpecification',
          //   type: FormTypes.input,
          //   width: '200px',
          //   placeholder: this.$t('请输入') + ' ${title}',
          //   defaultValue: ''
          // },

          // {
          //   title: this.$t('物料包装'),
          //   key: 'omsGoodsPackage',
          //   type: FormTypes.input,
          //   width: '200px',
          //   placeholder: this.$t('请输入') + ' ${title}',
          //   defaultValue: ''
          // },
          // {
          //   title: this.$t('包装体积'),
          //   key: 'omsPackageVolume',
          //   type: FormTypes.input,
          //   width: '200px',
          //   placeholder: this.$t('请输入') + ' ${title}',
          //   defaultValue: ''
          // },
          // {
          //   title: this.$t('物料重量'),
          //   key: 'omsGoodsWeight',
          //   type: FormTypes.input,
          //   width: '200px',
          //   placeholder: this.$t('请输入') + ' ${title}',
          //   defaultValue: ''
          // }
        ]
      },
      url: {
        add: '/jeeoms/omsSaleOrders/add',
        edit: '/jeeoms/omsSaleOrders/edit',
        queryById: '/jeeoms/omsSaleOrders/queryById',
        omsSaleOrdersDetail: {
          list: '/jeeoms/omsSaleOrders/queryOmsSaleOrdersDetailByMainId'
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
    this.guidanceConfig = await loadGuidanceConfig('SRC_VIEWS_OMS_OUTPUT_MODULES_OMSSALEORDERSFORM')
    
    // Keep original image loading logic
    getOperateList('src\views\oms\outPut\modules\OmsSaleOrdersForm.vue').then((res) => {
      this.imgUrl = res
    })
  },
  created() {

  },
  methods: {
    addBefore() {
      this.omsSaleOrdersDetailTable.dataSource = []
    },
    getAllTable() {
      let values = this.tableKeys.map(key => getRefPromise(this, key))
      return Promise.all(values)
    },
    /** 调用完add()方法之后会自动调用此方法 */
    addAfter(){
      this.isEdit = false
    },
    /** 调用完edit()方法之后会自动调用此方法 */
    editAfter() {
      this.$nextTick(() => {})
      // 加载子表数据
      this.isEdit = true
      if (this.model.id) {
        let params = { id: this.model.id }
        this.requestSubTableData(this.url.omsSaleOrdersDetail.list, params, this.omsSaleOrdersDetailTable)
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
        omsOrderType:'01',
        omsSaleOrdersDetailList: allValues.tablesValue[0].values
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