<template>
  <j-modal
    :title="title"
    :width="width"
    :visible="visible"
    :maskClosable="false"
    switchFullscreen
    :cancel-button-props="{ props: { loading: loading1 } }"
    @cancel="close"
  >
    <a-spin :spinning="loading1">
      <!-- 主表单区域 -->
      <a-form-model ref="form" :model="OMSobj" :rules="validatorRules">
        <a-row>
          <a-col :span="12">
            <a-form-model-item
              :label="$t('发货账号')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="omsExpressAccount"
            >
              <j-search-select-tag
                type="list"
                v-model="OMSobj.omsExpressAccount"
                :dict="'oms_expressplatform_account,oms_express_account,oms_express_account,oms_suply_code='+ suply_no"
                @change="chooseExpressAccount"
              />
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item
              :label="$t('收件人')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="omsReceiverName"
            >
              <a-input v-model="model.omsReceiverName" />
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item
              :label="$t('联系方式')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="omsReceiverPhone"
            >
              <a-input v-model="model.omsReceiverPhone" />
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item
              :label="$t('收货地址')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="omsReceiverAddr"
            >
              <a-input v-model="model.omsReceiverAddr" />
            </a-form-model-item>
          </a-col>
          <a-col :span="12" v-show="omsExpressCode">
            <a-form-model-item
              :label="omsExpressCode == 'Fedex'? 'Fedex Home Delivery' : 'UPS Home Delivery'"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="homeDelivery"
            >
              <j-dict-select-tag
                type="list"
                v-model="OMSobj.homeDelivery"
                :dictCode="omsExpressCode == 'Fedex' ? 'fedex_home_delivery' : 'ups_home_delivery'"
                :placeholder="$t('请选择')"
              />
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item
              :label="$t('重量')+ '('+ this.$store.state.app.weightUnit+')'"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="omsExpressWeight"
            >
              <a-input v-model="OMSobj.omsExpressWeight" disabled/>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('包裹尺寸长')+ '('+ this.$store.state.app.lengthUnit+')'" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="DimensionsLong" >
              <a-input v-model="OMSobj.DimensionsLong" />
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('包裹尺寸宽')+ '('+ this.$store.state.app.lengthUnit+')'" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="DimensionsWide" >
              <a-input v-model="OMSobj.DimensionsWide" />
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('包裹尺寸高')+ '('+ this.$store.state.app.lengthUnit+')'" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="DimensionsHigh" >
              <a-input v-model="OMSobj.DimensionsHigh" />
            </a-form-model-item>
          </a-col>
          <a-col class="total" :span="12">
            <a-form-model-item
              label="预估总价"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="omsShippingAmount"
            >
              <span class="icon">$</span>
              <span class="line">{{ totalPrice }}</span>
            </a-form-model-item>
          </a-col>
        </a-row>
      </a-form-model>
    </a-spin>
    <template #footer>
      <a-button key="back" @click="close">{{ $t('取消') }}</a-button>
      <a-button type="primary" :loading="loading1" @click="CheckEstimatedPrices">{{ $t('查询预估价格') }}</a-button>
      <a-button type="primary" :loading="loading1" @click="handleOk">下快递单并推送WMS</a-button>
    </template>
  </j-modal>
</template>

<script>
import { getAction } from '@/api/manage'
import { squareSqlKey, changeUnit } from '@/utils/util'

export default {
  name: 'OmsOutputOrderModal',
  components: {
  },

  data() {
    return {
      title: '生成出库单',
      suply_no: squareSqlKey(this.$store.getters.authSql.supplyAuthSql, '(', ')'),
      spinning: false,
      width: 1000,
      visible: false,
      disableSubmit: false,
      loading1: false,
      model: {},
      batchList: [],
      labelCol: {
        xs: { span: 24 },
        sm: { span: 8 }
      },
      wrapperCol: {
        xs: { span: 24 },
        sm: { span: 16 }
      },
      validatorRules: {
        omsExpressAccount: [{ required: true, message: '' }],
        homeDelivery: [{ required: true, message: '' }],
        omsExpressWeight: [{ required: true, message: '' }],
        DimensionsLong: [{ required: true, message: '' }],
        DimensionsWide: [{ required: true, message: '' }],
        DimensionsHigh: [{ required: true, message: '' }]
      },
      OMSobj: {
        omsExpressWeight: 0
      },
      totalPrice: 0,
      weightUnit: '',
      isHomeDelivery: false,
      omsExpressCode: ''
    }
  },
  created() {
    console.log(squareSqlKey(this.$store.getters.authSql.supplyAuthSql, '(', ')'), 67867867868678)
  },
  methods: {
    CheckEstimatedPrices() {
      const that = this
      this.$refs.form.validate(valid => {
        if (valid) {
          that.loading1 = true
          const data = {
            omsDealOrder: that.model.omsOrderCode,
            DimensionUnit: that.$store.state.app.lengthUnit,
            weightUnit: that.weightUnit,
            ...that.OMSobj
          }
          console.log(data)
          getAction('/jeeoms/omsOrderDeal/expressCalculation', data).then(res => {
            that.loading1 = false
            if (res.success) {
              that.totalPrice = res.result
            } else {
              that.totalPrice = 0
            }
          }).catch(() => {
            that.loading1 = false
          })
        }
      })
    },
    chooseExpressAccount(e) {
      this.getAccount(e)
    },
    getAccount(omsExpressAccount) {
      getAction('/jeeoms/omsExpressplatformAccount/list', { omsExpressAccount }).then(res => {
        const accountItems = res.result.records[0]
        this.omsExpressCode = accountItems.omsExpressCode
      })
    },
    show(e) {
      if (e.length) {
        this.batchList = e
        this.model = e[0]
      } else {
        this.model = e
      }
      this.weightUnit = this.$store.state.app.weightUnit
      this.visible = true
      this.getWeight()
    },
    close() {
      this.model = {}
      this.OMSobj = {
        omsExpressWeight: 0
      }
      this.visible = false
      this.totalPrice = 0
    },
    // 获取重量
    getWeight() {
      getAction('/jeeoms/omsOrderDeal/weightofthisorder', { id: this.model.id }).then(res => {
        if (res.success) {
          this.OMSobj.omsExpressWeight = changeUnit(res.result, 'KG', this.weightUnit)
        } else {
          this.OMSobj.omsExpressWeight = 0
        }
      })
    },
    // 推送至WMS，同时掉快递API生成快递单
    handleOk() {
      // console.log(this.model,'434343432');
      // return
      const that = this
      let url = ''
      const param = null
      let obj = {
        omsExpressAccount: that.OMSobj.omsExpressAccount,
        omsAreaCode: that.OMSobj.omsAreaCode,
        omsExpressWeight: that.OMSobj.omsExpressWeight,
        omsShipToZipCode: that.model.omsShipToZipCode,
        omsShipToStateCode: that.model.omsShipToStateCode,
        omsReceiverAddr: that.model.omsReceiverAddr,
        homeDelivery: that.OMSobj.homeDelivery,
        DimensionsLong: that.OMSobj.DimensionsLong,
        DimensionsWide: that.OMSobj.DimensionsWide,
        DimensionsHigh: that.OMSobj.DimensionsHigh,
        DimensionUnit: that.$store.state.app.lengthUnit,
        weightUnit: that.weightUnit
      }
      this.$refs.form.validate(valid => {
        if (valid) {
          if (this.batchList.length) {
            const idArr = []
            this.batchList.map((item, index) => {
              idArr.push(item.id)
            })
            obj = {
              ...this.model,
              ...obj,
              ids: idArr.join(',')
            }
            url = '/jeeoms/omsOrderDeal/addBusiOmlist'
          } else {
            obj = {
              ...this.model,
              ...obj,
              id: that.model.id
            }
            url = '/jeeoms/omsOrderDeal/addBusiOm'
          }

          that.loading1 = true
          that.spinning = true
          getAction(url, obj).then(res => {
            if (res.success) {
              this.$emit('ok')
              this.$message.success(res.message)
              that.loading1 = false
              that.spinning = false
              that.close()
            } else {
              this.$message.warning(res.message)
              that.loading1 = false
              that.spinning = false
            }
          })
        }
      })
    }
  }
}
</script>

<style lang="less">
.total {
  margin-top: 5px;
}
.icon,
.line {
  font-size: 25px;
  color: rgb(249, 57, 57);
  font-weight: 600;
}

.number {
  font-size: 20px;
  font-size: 500;
}

.detail {
  // font-size: 20px;
  margin-left: 20px;
  font-weight: 500;
}

.example {
  text-align: center;
  background: rgba(0, 0, 0, 0.05);
  border-radius: 4px;
  margin-bottom: 20px;
  padding: 30px 50px;
  margin: 20px 0;
}
</style>
