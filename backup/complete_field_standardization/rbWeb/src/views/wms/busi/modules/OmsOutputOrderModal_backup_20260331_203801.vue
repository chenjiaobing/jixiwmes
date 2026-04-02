<template>
  <j-modal
    :title="title"
    :width="width"
    :visible="visible"
    :maskClosable="false"
    switchFullscreen
    @ok="handleOk"
    :okButtonProps="{ class:{'jee-hidden': disableSubmit} }"
    @cancel="close"
  >
    <!-- 主表单区域 -->
    <a-form-model ref="form" :model="OMSobj" :rules="validatorRules">
      <a-row>
        <a-col :span="12">
          <a-form-model-item
            label="发货账号"
            :labelCol="labelCol"
            :wrapperCol="wrapperCol"
            prop="omsShipmentsTrackingName"
          >
            <j-search-select-tag
              type="list"
              v-model="model.omsShipmentsTrackingName"
              dict="oms_expressplatform_account,oms_express_account,oms_express_account"
            />
          </a-form-model-item>
        </a-col>
        <a-col :span="12">
          <a-form-model-item
            label="收件人"
            :labelCol="labelCol"
            :wrapperCol="wrapperCol"
            prop="omsReceiverName"
          >
            <a-input v-model="model.omsReceiverName" />
          </a-form-model-item>
        </a-col>
        <a-col :span="12">
          <a-form-model-item
            label="联系方式"
            :labelCol="labelCol"
            :wrapperCol="wrapperCol"
            prop="omsReceiverPhone"
          >
            <a-input v-model="model.omsReceiverPhone" />
          </a-form-model-item>
        </a-col>
        <a-col :span="12">
          <a-form-model-item
            label="发货地址"
            :labelCol="labelCol"
            :wrapperCol="wrapperCol"
            prop="shipAddress"
          >
            <a-input v-model="OMSobj.shipAddress" />
          </a-form-model-item>
        </a-col>
        <a-col :span="12">
          <a-form-model-item
            label="收货地址"
            :labelCol="labelCol"
            :wrapperCol="wrapperCol"
            prop="omsReceiverAddr"
          >
            <a-input v-model="model.omsReceiverAddr" />
          </a-form-model-item>
        </a-col>
        <a-col :span="12">
          <a-form-model-item
            label="区域"
            :labelCol="labelCol"
            :wrapperCol="wrapperCol"
            prop="omsReceiverArea"
          >
            <j-search-select-tag
              type="list"
              v-model="model.omsReceiverArea"
              dict="oms_expressarea_rule,oms_administrative_region,oms_area_code"
            />
          </a-form-model-item>
        </a-col>
        <a-col :span="12">
          <a-form-model-item
            label="重量"
            :labelCol="labelCol"
            :wrapperCol="wrapperCol"
            prop="omsExpressWeight"
          >
            <a-input v-model="model.omsExpressWeight" />
          </a-form-model-item>
        </a-col>
        <a-col class="total" :span="12">
          <a-form-model-item
            label="预估总价"
            :labelCol="labelCol"
            :wrapperCol="wrapperCol"
            prop="omsOrderCode"
          >
            <span class="icon">$</span>
            <span class="line">{{totalPrice}}</span>
          </a-form-model-item>
        </a-col>
      </a-row>
    </a-form-model>
  </j-modal>
</template>

<script>
import OmsOutputOrderForm from './OmsOutputOrderForm'
import { getAction,postAction } from '@/api/manage'
import OperateGuidance from '@/components/OperateGuidance'
import { loadGuidanceConfig } from '@/config/operateGuidance'

export default {
  name: 'OmsOutputOrderModal',
  components: {
    OmsOutputOrderForm
  },
  data() {
    return {
      // Operation guidance config (initially empty, loaded from backend)
      guidanceConfig: {},
      imgUrl: '',
      title: '生成出库单',
      width: 800,
      visible: false,
      disableSubmit: false,
      model: {},
      labelCol: {
        xs: { span: 24 },
        sm: { span: 6 }
      },
      wrapperCol: {
        xs: { span: 24 },
        sm: { span: 16 }
      },
      validatorRules: {
        omsShipmentsTrackingName: [{ required: true, message: '请选择发货账号' }],
        whNo: [{ required: true, message: '请选择区域' }],
        omsExpressWeight: [{ required: true, message: '请输入重量' }]
      },
      OMSobj: {
        omsExpressWeight: 0
      },
      totalPrice: 0
    }
  },
  watch: {
    OMSobj: {
      handler(n, y) {
        if (n.omsExpressWeight && n.omsAreaCode && n.omsExpressAccount) {
          this.getPrice(n)
        }
      },
      deep: true
    }
  },
  methods: {
    show(e) {
      console.log('4444444444')
      this.visible = true
      this.model = e
      console.log(this.model,777)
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
          this.OMSobj.omsExpressWeight = res.result
        } else {
          this.OMSobj.omsExpressWeight = 0
        }
      })
    },
    // 获取价格
    getPrice(n) {
      getAction('/jeeoms/omsOrderDeal/expressCalculation', n).then(res => {
        if (res.success) {
          this.totalPrice = res.result
        } else {
          this.totalPrice = 0
        }
      })
    },
    // 推送至WMS，同时掉快递API生成快递单
    handleOk() {
      // this.$refs.form.validate(valid => {
        // if (valid) {
          let obj = {
            // ...this.model,
            id: this.model.id,
            omsShipmentsTrackingName: this.model.omsShipmentsTrackingName,
            omsReceiverAddr: this.model.omsReceiverAddr,
            omsReceiverPhone: this.model.omsReceiverPhone,
            omsReceiverAddr: this.model.omsReceiverAddr,
            omsExpressWeight: this.model.omsExpressWeight,
            omsReceiverName: this.model.omsReceiverName,
            omsReceiverArea: this.model.omsReceiverArea
          }
          postAction('/jeeoms/omsOrderDeal/editomsOrderDeliver', obj).then(res => {
            if (res.success) {
              this.close()
              this.$emit('ok')
              this.$message.success(res.message)
            } else {
              this.$message.warning(res.message)
            }
          })
        // }
      // })
    }
  }
}
</script>

<style lang="less" scoped>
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
</style>