<template>
  <a-spin :spinning="confirmLoading">
    <j-form-container :disabled="formDisabled">
      <!-- 主表单区域 -->
      <template v-slot:detail>
<a-form-model ref="form" :model="model" :rules="validatorRules" >
        <a-row>
          <a-col :span="24">
            <a-form-model-item label="发货物流" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="omsOrderCode">
              <j-search-select-tag
                type="list"
                v-model="model.omsExpressAccount"
                dict='oms_expressplatform_account,oms_express_account,oms_express_account'
                :placeholder="$t('请选择发货物流')"
              />
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="发货地址" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="formAdress">
              <a-input v-model="model.shipAddress" />
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="收货地址" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="omsOrderCode">
              <a-input v-model="model.omsAreaCode" />
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="区域" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="omsAreaCode">
              <a-input v-model="model.omsAreaCode" />
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="重量" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="omsExpressWeight">
              <a-input v-model="model.omsExpressWeight" />
            </a-form-model-item>
          </a-col>
          <a-col class="total" :span="24">
            <a-form-model-item label="预估总价" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="omsOrderCode">
              <span class="icon">$</span>
              <span class="line">10000</span>
            </a-form-model-item>
          </a-col>
        </a-row>
      </a-form-model>
</template>
    </j-form-container>
  </a-spin>
</template>

<script>
import { getAction } from '@/api/manage'
import { FormTypes, getRefPromise, VALIDATE_NO_PASSED } from '@/utils/JEditableTableUtil'
import { JEditableTableModelMixin } from '@/mixins/JEditableTableModelMixin'
import { validateDuplicateValue } from '@/utils/util'

export default {
  name: 'BusiOrderDealForm',
  mixins: [JEditableTableModelMixin],
  components: {},
  data() {
    return {
      labelCol: {
        xs: { span: 24 },
        sm: { span: 6 },
      },
      wrapperCol: {
        xs: { span: 24 },
        sm: { span: 16 },
      },
      labelCol2: {
        xs: { span: 24 },
        sm: { span: 3 },
      },
      wrapperCol2: {
        xs: { span: 24 },
        sm: { span: 20 },
      },
      model: {},
      // 新增时子表默认添加几行空数据
      addDefaultRowNum: 1,
      validatorRules: {},
      refKeys: ['omsOrderDealDetail'],
      tableKeys: ['omsOrderDealDetail'],
      activeKey: 'omsOrderDealDetail',
      url: {
        add: '/jeeoms/omsOrderDeal/add',
        edit: '/jeeoms/omsOrderDeal/edit',
        queryById: '/jeeoms/omsOrderDeal/queryById',
        omsOrderDealDetail: {
          list: '/jeeoms/omsOrderDeal/queryOmsOrderDealDetailByMainId',
        },
      },
    }
  },
  props: {
    //表单禁用
    disabled: {
      type: Boolean,
      default: false,
      required: false,
    },
  },
  computed: {
    formDisabled() {
      return this.disabled
    },
  },
  created() {},
  methods: {
    addBefore() {
      this.omsOrderDealDetailTable.dataSource = []
    },
    getAllTable() {
      let values = this.tableKeys.map((key) => getRefPromise(this, key))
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
          .catch((e) => {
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
        omsOrderDealDetailList: allValues.tablesValue[0].values,
      }
    },
    validateError(msg) {
      this.$message.error(msg)
    },
  },
}
</script>

<style lang="less" scoped>
.total {
  margin-top: 5px;
}
.icon,.line {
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

// .line {
//   font-size: 25px;
//   color: red;
// }
</style>
