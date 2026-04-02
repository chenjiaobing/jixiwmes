<template>
  <a-spin :spinning="confirmLoading">
    <a-tabs v-model="activeKey" @change="handleChangeTabs">
      <a-tab-pane :tab="$t('主数据')" :key="refKeys[0]" :forceRender="true">
        <j-form-container :disabled="formDisabled">
          <!-- 主表单区域 -->
          <a-form-model ref="form" :model="model" :rules="validatorRules" slot="detail">
            <a-row>
              <a-col :xs="24" :sm="12">
                <a-form-model-item
                  :label="$t('供应商代码')"
                  :labelCol="labelCol"
                  :wrapperCol="wrapperCol"
                  prop="supplyNo"
                >
                  <j-popup
                    v-model="model.supplyNo"
                    field="supplyNo"
                    org-fields="supply_no,supply_zh_name"
                    dest-fields="supplyNo,supplyZhName"
                    code="base_supply"
                    :multi="true"
                    @input="popupCallback"
                    :placeholder="$t('请选择')"
                  />
                </a-form-model-item>
              </a-col>
              <a-col :xs="24" :sm="12">
                <a-form-model-item
                  :label="$t('中文名称')"
                  :labelCol="labelCol"
                  :wrapperCol="wrapperCol"
                  prop="supplyZhName"
                >
                  <a-input v-model="model.supplyZhName" :placeholder="$t('请输入中文名称')" disabled></a-input>
                </a-form-model-item>
              </a-col>
              <a-col :xs="24" :sm="12">
                <a-form-model-item
                  :label="$t('签约仓位数量')"
                  :labelCol="labelCol"
                  :wrapperCol="wrapperCol"
                  prop="binSum"
                >
                  <a-input-number v-model="model.binSum" :placeholder="$t('请输入签约仓位数量')" style="width: 100%" :disabled="true" />
                </a-form-model-item>
              </a-col>
              <a-col :xs="24" :sm="12">
                <a-form-model-item :label="$t('备注')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="remark">
                  <a-input v-model="model.remark" :placeholder="$t('请输入备注')"></a-input>
                </a-form-model-item>
              </a-col>
            </a-row>
          </a-form-model>
        </j-form-container>
      </a-tab-pane>
      <a-tab-pane :tab="$t('供应商固定仓位')" :key="refKeys[1]" :forceRender="true">
        <j-editable-table
          :ref="refKeys[1]"
          :loading="baseSupBinItemTable.loading"
          :columns="baseSupBinItemTable.columns"
          :dataSource="baseSupBinItemTable.dataSource"
          :maxHeight="300"
          :disabled="formDisabled"
          :rowNumber="true"
          :rowSelection="true"
          :actionButton="true"
          @added="insertedM"
          @deleted="delM"
        />
      </a-tab-pane>
    </a-tabs>
  </a-spin>
</template>

<script>
import { FormTypes, getRefPromise, VALIDATE_NO_PASSED } from '@/utils/JEditableTableUtil'
import { JEditableTableModelMixin } from '@/mixins/JEditableTableModelMixin'
import { validateDuplicateValue } from '@/utils/util'

export default {
  name: 'BaseSupBinForm',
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
      model: {},
      validatorRules: {
        supplyNo: [
          { required: true, message: '请输入供应商代码!' },
          {
            validator: (rule, value, callback) =>
              validateDuplicateValue('base_sup_bin', 'supply_no', value, this.model.id, callback),
          },
        ],
      },
      // 新增时子表默认添加几行空数据
      addDefaultRowNum: 1,
      refKeys: ["form",'baseSupBinItem'],
      tableKeys: ["form",'baseSupBinItem'],
      activeKey: 'form',
      // 供应商固定仓位
      baseSupBinItemTable: {
        loading: false,
        dataSource: [],
        columns: [
          {
            title: this.$t('存储类型代码'),
            key: 'storeTypeNo',
            type: FormTypes.popup,
            popupCode: 'conf_stor_type',
            orgFields: 'stor_type_no,stor_type_name',
            destFields: 'storeTypeNo,storTypeName',
            width: '200px',
            placeholder: this.$t('请输入'),
            defaultValue: '',
          },
          {
            title: this.$t('仓库代码'),
            key: 'whNo',
            type: FormTypes.input,
            disabled: true,
            width: '200px',
            placeholder: this.$t('请输入'),
            defaultValue: '',
          },
          {
            title: this.$t('库位编码'),
            key: 'binNo',
            type: FormTypes.popup,
            popupCode: 'base_bin_pop',
            destFields: 'whNo,binNo,binBarCode,rfid,gpsId',
            orgFields: 'warehouseCode,bin_no,bin_bar_code,rfid,gps_id',
            width: '200px',
            placeholder: this.$t('请输入'),
            defaultValue: '',
          },
          {
            title: this.$t('库位条码'),
            key: 'binBarCode',
            type: FormTypes.input,
            disabled: true,
            width: '200px',
            placeholder: this.$t('请输入'),
            defaultValue: '',
          },
          {
            title: this.$t('电子标签ID'),
            key: 'rfid',
            type: FormTypes.input,
            disabled: true,
            width: '200px',
            placeholder: this.$t('请输入'),
            defaultValue: '',
          },
          {
            title: this.$t('定位id'),
            key: 'gpsId',
            type: FormTypes.input,
            disabled: true,
            width: '200px',
            placeholder: this.$t('请输入'),
            defaultValue: '',
          },

          {
            title: this.$t('warehouseCode'),
            key: 'warehouseCode',
            type: 'hidden',
          },

          {
            title: this.$t('bin_no'),
            key: 'bin_no',
            type: 'hidden',
          },

          {
            title: this.$t('bin_bar_code'),
            key: 'bin_bar_code',
            type: 'hidden',
          },

          {
            title: this.$t('gps_id'),
            key: 'gps_id',
            type: 'hidden',
          },
        ],
      },
      url: {
        add: '/base/baseSupBin/add',
        edit: '/base/baseSupBin/edit',
        baseSupBinItem: {
          list: '/base/baseSupBin/queryBaseSupBinItemByMainId',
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
  }  },
  async mounted() {
    // Dynamically load operation guidance config
    this.guidanceConfig = await loadGuidanceConfig('SRC_VIEWS_WMS_BASE_MODULES_BASESUPBINFORM')
    
    // Keep original image loading logic
    getOperateList('src\views\wms\base\modules\BaseSupBinForm.vue').then((res) => {
      this.imgUrl = res
    })
  },
  created() {},
  methods: {
    addBefore() {
      this.baseSupBinItemTable.dataSource = []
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
        let params = { id: this.model.supplyNo }
        this.requestSubTableData(this.url.baseSupBinItem.list, params, this.baseSupBinItemTable)
      }
    },
    insertedM(that){
      if(this.model.binSum){
        this.model.binSum = that.target.rows.length
      }else{
        this.model.binSum = 1
      }
    },
    delM(item,that){
      this.model.binSum = that.rows.length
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
        baseSupBinItemList: allValues.tablesValue[1].values,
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
      this.model = Object.assign(this.model, row)
    },
  },
}
</script>

<style scoped>
</style>