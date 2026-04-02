<template>
  <a-spin :spinning="confirmLoading">
    <a-tabs v-model="activeKey" @change="handleChangeTabs">
      <a-tab-pane :tab="$t('主数据')" :key="refKeys[0]" :forceRender="true">
        <j-form-container :disabled="formDisabled">
          <!-- 主表单区域 -->
          <a-form-model ref="form" :model="model" :rules="validatorRules" slot="detail">
            <a-row>
              <a-col :xs="24" :sm="12" v-if="activeAdd">
                <a-form-model-item :label="$t('采购单号')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="poNo">
                  <a-input v-model="model.poNo" :readOnly="true" :placeholder="$t('自动带出采购单号')"></a-input>
                </a-form-model-item>
              </a-col>
              <a-col :xs="24" :sm="12">
                <a-form-model-item :label="$t('仓库')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="whNo">
                  <j-search-select-tag v-model="model.whNo" @change="whNoChange" dict="conf_wh,wh_name,warehouseCode" :placeholder="$t('请选择仓库')" />
                </a-form-model-item>
              </a-col>
              <a-col :xs="24" :sm="12">
                <a-form-model-item
                  :label="$t('供应商代码')"
                  :labelCol="labelCol"
                  :wrapperCol="wrapperCol"
                  prop="supplyCode"
                >
                  <j-popup
                    v-model="model.supplyCode"
                    field="supplyCode"
                    org-fields="supply_code,supply_name,contacts1,phone_num1,addr"
                    dest-fields="supplyCode,supplyName,contacts,phoneNum,addr"
                    code="base_supply_pop"
                    :multi="false"
                    :param="param1"
                    @input="popupCallback"
                    :placeholder="$t('请选择')"
                  />
                </a-form-model-item>
              </a-col>
              <a-col :xs="24" :sm="12">
                <a-form-model-item
                  :label="$t('供应商名称')"
                  :labelCol="labelCol"
                  :wrapperCol="wrapperCol"
                  prop="supplyName"
                >
                  <a-input v-model="model.supplyName" :placeholder="$t('请输入供应商名称')" disabled></a-input>
                </a-form-model-item>
              </a-col>
              <a-col :xs="24" :sm="12">
                <a-form-model-item :label="$t('采购员')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="poCgy">
                  <j-dict-select-tag type="list" v-model="model.poCgy" dictCode="PO_cgy" :placeholder="$t('请选择采购员')" />
                </a-form-model-item>
              </a-col>
              <a-col :xs="24" :sm="12">
                <a-form-model-item :label="$t('计划到货时间')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="planTime">
                  <j-date
                  :placeholder="$t('请选择计划到货时间')"
                    v-model="model.planTime"
                    style="width: 100%"
                    :show-time="true"
                    date-format="YYYY-MM-DD HH:mm:ss"
                  />
                </a-form-model-item>
              </a-col>
              <a-col :xs="24" :sm="12" v-if="activeAdd">
                <a-form-model-item :label="$t('联系人')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="contacts">
                  <a-input v-model="model.contacts" :placeholder="$t('请输入联系人')"></a-input>
                </a-form-model-item>
              </a-col>
              <a-col :xs="24" :sm="12" v-if="activeAdd">
                <a-form-model-item :label="$t('手机')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="phoneNum">
                  <a-input v-model="model.phoneNum" :placeholder="$t('请输入手机')"></a-input>
                </a-form-model-item>
              </a-col>
              <a-col :xs="24" :sm="12" v-if="activeAdd">
                <a-form-model-item :label="$t('地址')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="addr">
                  <a-input v-model="model.addr" :placeholder="$t('请输入地址')"></a-input>
                </a-form-model-item>
              </a-col>

              <a-col :xs="24" :sm="12">
                <a-form-model-item :label="$t('备注')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="remark">
                  <a-input v-model="model.remark" :placeholder="$t('请输入备注')"></a-input>
                </a-form-model-item>
              </a-col>
              <a-col :xs="24" :sm="12">
                <a-form-model-item :label="$t('附件')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="poFileId">
                  <j-upload v-model="model.poFileId"></j-upload>
                </a-form-model-item>
              </a-col>
            </a-row>
          </a-form-model>
        </j-form-container>
      </a-tab-pane>
      <a-tab-pane :tab="$t('采购订单详情')" :key="refKeys[1]" :forceRender="true">
        <j-editable-table
          :ref="refKeys[1]"
          :loading="busiPoITable.loading"
          :columns="busiPoITable.columns"
          :dataSource="busiPoITable.dataSource"
          :maxHeight="300"
          :disabled="formDisabled"
          :rowNumber="true"
          :param="param2"
          :rowSelection="true"
          :actionButton="true"
        />
      </a-tab-pane>
    </a-tabs>
  </a-spin>
</template>

<script>
import { FormTypes, getRefPromise, VALIDATE_NO_PASSED } from '@/utils/JEditableTableUtil'
import { JEditableTableModelMixin } from '@/mixins/JEditableTableModelMixin'
import { validateDuplicateValue } from '@/utils/util'
import { type } from 'jquery';

export default {
  name: 'BusiPoHForm',
  mixins: [JEditableTableModelMixin],
  components: {},
  data() {
    return {
      // Operation guidance config (initially empty, loaded from backend)
      guidanceConfig: {},
      imgUrl: '',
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
      param1: {
        supply_no1: this.$store.getters.authSql.supplyAuthSql,
      },
      param2: {
        supply_no1: " and supply_no = '-1' ",
      },
      model: {},
      validatorRules: {
        supplyCode: [{ required: true, message: '请选择供应商代码!' }],
        whNo: [{ required: true, message: '请选择仓库!' }],
        supplyName: [{ required: true, message: '请输入供应商名称!' }],
        planTime: [{ required: true, message: '请选择计划到货时间!' }],
        poOrg: [{ required: true, message: '请选择采购组织!' }],
        poGroup: [{ required: true, message: '请选择采购组!' }],
        poCgy: [{ required: true, message: '请选择采购员!' }],
      },
      // 新增时子表默认添加几行空数据
      addDefaultRowNum: 1,
      refKeys: ['form', 'busiPoI'],
      tableKeys: ['form', 'busiPoI'],
      activeKey: 'form',
      // 采购订单详情
      busiPoITable: {
        loading: false,
        dataSource: [],
        columns: [
          {
            title: this.$t('物料件号'),
            key: 'materialCode',
            type: FormTypes.popup,
            popupCode: 'base_goods_join_supply',
            destFields: 'materialCode,materialName,unit,mianjianType',
            orgFields: 'materialCode,materialName,basic_unit,mianjian_type',
            width: '200px',
            placeholder: this.$t('请输入'),
            // defaultValue:"base_goods",
            defaultValue: '',
          },
          {
            title: this.$t('物料名称'),
            key: 'materialName',
            type: FormTypes.input,
            disabled: true,
            width: '200px',
            placeholder: this.$t('请输入'),
            defaultValue: '',
          },
          {
            title: this.$t('订单数量'),
            key: 'poNum',
            type: FormTypes.input,
            width: '200px',
            placeholder: this.$t('请输入'),
            defaultValue: '',
          },
          {
            title: this.$t('单位'),
            key: 'unit',
            type: FormTypes.input,
            disabled: true,
            width: '200px',
            placeholder: this.$t('请输入'),
            defaultValue: '',
          },
          {
            title: this.$t('批次'),
            key: 'batchNo',
            type: FormTypes.input,
            width: '200px',
            placeholder: this.$t('请输入'),
            defaultValue: '',
          },
          {
            title: this.$t('是否退货'),
            key: 'isReturn',
            type: FormTypes.select,
            dictCode: 'is_select',
            width: '200px',
            placeholder: this.$t('请选择'),
            defaultValue: '',
          },
          {
            title: this.$t('状态'),
            key: 'status',
            type: FormTypes.select,
            dictCode: 'po_item_status',
            width: '200px',
            placeholder: this.$t('请选择'),
            defaultValue: '',
          },
          {
            title: this.$t('备注'),
            key: 'remark',
            type: FormTypes.input,
            width: '200px',
            placeholder: this.$t('请输入'),
            defaultValue: '',
          },

          {
            title: this.$t('materialCode'),
            key: 'materialCode',
            type: 'hidden',
          },

          {
            title: this.$t('materialName'),
            key: 'materialName',
            type: 'hidden',
          },
        ],
      },
      url: {
        add: '/busi/busiPoH/add',
        edit: '/busi/busiPoH/edit',
        busiPoI: {
          list: '/busi/busiPoH/queryBusiPoIByMainId',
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
    status: {
      type: Number,
      default: 0,
      required: false,
    },
    //wjy 2024-5-13  将采购订单新增中某些不是必填项的先隐藏起来
    activeAdd:{
      type:Boolean,
      default:true,
      required: false
    }
  },
  computed: {
    formDisabled() {
      return this.disabled
    },
  }  },
  async mounted() {
    // Dynamically load operation guidance config
    this.guidanceConfig = await loadGuidanceConfig('SRC_VIEWS_WMS_BUSI_MODULES_BUSIPOHFORM')
    
    // Keep original image loading logic
    getOperateList('src\views\wms\busi\modules\BusiPoHForm.vue').then((res) => {
      this.imgUrl = res
    })
  },
  created() {},
  methods: {
    add() {
      // 从 Vuex Store 获取当前登录用户信息，自动填充采购员字段
      const username = this.$store.state.user.username
      if (username) {
        this.model.poCgy = username
      }
      
      // 调用父类方法
      JEditableTableModelMixin.methods.add.call(this)
      
      this.$nextTick(() => {
        // 初始化子表数据
        this.busiPoITable.dataSource = []
      })
    },
    addBefore() {
      this.busiPoITable.dataSource = []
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
        this.param2 = {
          supply_no1: " and supply_no = '" + this.model.supplyCode + "' ",
        }
        let params = { id: this.model.poNo }
        this.requestSubTableData(this.url.busiPoI.list, params, this.busiPoITable)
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
        busiPoIList: allValues.tablesValue[1].values,
      }
    },
    validateError(msg) {
      this.$message.error(msg)
    },
    close() {
      this.visible = false
      this.$emit('close')
      this.$refs.form.clearValidate()
    },
    popupCallback(value, row) {
      if (row.supplyCode) {
        this.goodsNoChange(row.supplyCode)
      }
      this.model = Object.assign(this.model, row)
    },
    whNoChange(val){
      this.param2 = {
        supply_no1: " and bgs.warehouseCode = '" + val + "' " + " and supply_no = '" + this.model.supplyCode + "' ",
      }
    },
    goodsNoChange(supplierCode) {
      this.param2 = {
        supply_no1: " and bgs.warehouseCode = '" + this.model.whNo + "' " + " and supply_no = '" + supplierCode + "' ",
      }
    },
  },
}
</script>

<style scoped>
</style>