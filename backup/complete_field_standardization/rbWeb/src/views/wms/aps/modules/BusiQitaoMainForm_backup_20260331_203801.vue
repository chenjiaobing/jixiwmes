<template>
  <a-spin :spinning="confirmLoading">
    <j-form-container :disabled="formDisabled">
      <!-- 主表单区域 -->
      <a-form-model ref="form" :model="model" :rules="validatorRules" slot="detail">
        <a-row>
          <a-col :span="span">
            <a-form-model-item :label="$t('物料件号')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="materialCode">
              <j-popup
                v-model="model.materialCode"
                field="materialCode"
                org-fields="mother_no1,whole_zh_name,unit,seq"
                dest-fields="materialCode,materialName,unit,seq"
                code="base_bom_all"
                :multi="false"
                @input="popupCallback"
              />
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('物料名称')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="materialName">
              <a-input v-model="model.materialName" :placeholder="$t('请输入物料名称')"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('数量')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="plannum">
              <a-input v-model="model.plannum" :placeholder="$t('请输入数量')"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('编号')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="qtmNo">
              <a-input v-model="model.qtmNo" :placeholder="$t('请输入编号')"></a-input>
            </a-form-model-item>
          </a-col>

          <a-col :span="span">
            <a-form-model-item :label="$t('序号')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="seq">
              <a-input v-model="model.seq" :placeholder="$t('请输入序号')"></a-input>
            </a-form-model-item>
          </a-col>

          <a-col :span="span">
            <a-form-model-item :label="$t('状态')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="status">
              <j-dict-select-tag type="list" v-model="model.status" dictCode="qt_status" :placeholder="$t('请选择状态')" />
            </a-form-model-item>
          </a-col>

          <a-col :span="span">
            <a-form-model-item :label="$t('齐套数量')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="qtnum">
              <a-input v-model="model.qtnum" :placeholder="$t('请输入齐套数量')"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('不齐套数量')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="bqtnum">
              <a-input v-model="model.bqtnum" :placeholder="$t('请输入不齐套数量')"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('单位')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="unit">
              <a-input v-model="model.unit" :placeholder="$t('请输入单位')"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('备注')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="remark">
              <a-input v-model="model.remark" :placeholder="$t('请输入备注')"></a-input>
            </a-form-model-item>
          </a-col>
  <a-col :span="span">
  <a-form-model-item :label="$t('计算优先级')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="remark">
  <a-input v-model="model.attr1" :placeholder="$t('请输入')"></a-input>
  </a-form-model-item>
  </a-col>
        </a-row>
      </a-form-model>
    </j-form-container>
    <!-- 子表单区域 -->
    <a-tabs v-model="activeKey" @change="handleChangeTabs">
      <a-tab-pane :tab="$t('需求详情')" :key="refKeys[0]" :forceRender="true">
        <j-editable-table
          :ref="refKeys[0]"
          :loading="busiQitaoItem1Table.loading"
          :columns="busiQitaoItem1Table.columns"
          :dataSource="busiQitaoItem1Table.dataSource"
          :maxHeight="300"
          :disabled="formDisabled"
          :rowNumber="true"
          :rowSelection="true"
          :actionButton="true"
        />
      </a-tab-pane>
      <a-tab-pane :tab="$t('齐套详情')" :key="refKeys[1]" :forceRender="true">
        <j-editable-table
          :ref="refKeys[1]"
          :loading="busiQitaoItem2Table.loading"
          :columns="busiQitaoItem2Table.columns"
          :dataSource="busiQitaoItem2Table.dataSource"
          :maxHeight="300"
          :disabled="formDisabled"
          :rowNumber="true"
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

export default {
  name: 'BusiQitaoMainForm',
  mixins: [JEditableTableModelMixin],
  components: {},
  data() {
    return {
      // Operation guidance config (initially empty, loaded from backend)
      guidanceConfig: {},
      imgUrl: '',
      span: 12,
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
      validatorRules: {},
      // 新增时子表默认添加几行空数据
      addDefaultRowNum: 1,
      refKeys: ['busiQitaoItem1', 'busiQitaoItem2'],
      tableKeys: ['busiQitaoItem1', 'busiQitaoItem2'],
      activeKey: 'busiQitaoItem1',
      // 需求详情
      busiQitaoItem1Table: {
        loading: false,
        dataSource: [],
        columns: [
          {
            title: this.$t('齐套编号'),
            key: 'qtmNo',
            type: FormTypes.input,
            width: '200px',
            placeholder: this.$t('请输入'),
            defaultValue: '',
          },
          {
            title: this.$t('齐套状态'),
            key: 'qtStatus',
            type: FormTypes.select,
             width: '200px',
            placeholder: this.$t('请输入'),
            defaultValue: '',
          },
          {
            title: this.$t('物料件号'),
            key: 'materialCode',
            type: FormTypes.input,
            width: '200px',
            placeholder: this.$t('请输入'),
            defaultValue: '',
          },
          {
            title: this.$t('物料名称'),
            key: 'materialName',
            type: FormTypes.input,
            width: '200px',
            placeholder: this.$t('请输入'),
            defaultValue: '',
          },
          {
            title: this.$t('供应商'),
            key: 'supplierCode',
            type: FormTypes.input,
            width: '200px',
            placeholder: this.$t('请输入'),
            defaultValue: '',
          },
          {
            title: this.$t('供应商名称'),
            key: 'supplierName',
            type: FormTypes.input,
            width: '200px',
            placeholder: this.$t('请输入'),
            defaultValue: '',
          },
          {
            title: this.$t('单个需求量'),
            key: 'unitNum',
            type: FormTypes.input,
            width: '200px',
            placeholder: this.$t('请输入'),
            defaultValue: '',
          },
          {
            title: this.$t('总需求量'),
            key: 'totalNum',
            type: FormTypes.input,
            width: '200px',
            placeholder: this.$t('请输入'),
            defaultValue: '',
          },


          {
            title: this.$t('占用数量'),
            key: 'zyNum',
            type: FormTypes.input,
            width: '200px',
            placeholder: this.$t('请输入'),
            defaultValue: '',
          },
          {
            title: this.$t('套数'),
            key: 'qtNum',
            type: FormTypes.input,
            width: '200px',
            placeholder: this.$t('请输入'),
            defaultValue: '',
          },
          {
            title: this.$t('单位'),
            key: 'unit',
            type: FormTypes.input,
            width: '200px',
            placeholder: this.$t('请输入'),
            defaultValue: '',
          },
          {
            title: this.$t('需求编号'),
            key: 'xuqiuId',
            type: FormTypes.input,
            width: '200px',
            placeholder: this.$t('请输入'),
            defaultValue: '',
          },
        ],
      },
      // 齐套详情
      busiQitaoItem2Table: {
        loading: false,
        dataSource: [],
        columns: [
          {
            title: this.$t('齐套编号'),
            key: 'qtmNo',
            type: FormTypes.input,
            width: '200px',
            placeholder: this.$t('请输入'),
            defaultValue: '',
          },
          {
            title: this.$t('齐套状态'),
            key: 'qtStatus',
            type: FormTypes.select,
            width: '200px',
            placeholder: this.$t('请输入'),
            defaultValue: '',
          },
          {
            title: this.$t('物料件号'),
            key: 'materialCode',
            type: FormTypes.input,
            width: '200px',
            placeholder: this.$t('请输入'),
            defaultValue: '',
          },
          {
            title: this.$t('物料名称'),
            key: 'materialName',
            type: FormTypes.input,
            width: '200px',
            placeholder: this.$t('请输入'),
            defaultValue: '',
          },
          {
            title: this.$t('存储类型编码'),
            key: 'storTypeNo',
            type: FormTypes.input,
            width: '200px',
            placeholder: this.$t('请输入'),
            defaultValue: '',
          },
          {
            title: this.$t('存储类型描述'),
            key: 'storTypeName',
            type: FormTypes.input,
            width: '200px',
            placeholder: this.$t('请输入'),
            defaultValue: '',
          },
          {
            title: this.$t('库存类型'),
            key: 'storageType',
            type: FormTypes.input,
            width: '200px',
            placeholder: this.$t('请输入'),
            defaultValue: '',
          },
          {
            title: this.$t('储位'),
            key: 'storageCode',
            type: FormTypes.input,
            width: '200px',
            placeholder: this.$t('请输入'),
            defaultValue: '',
          },
          {
            title: this.$t('托盘号'),
            key: 'stackNo',
            type: FormTypes.input,
            width: '200px',
            placeholder: this.$t('请输入'),
            defaultValue: '',
          },
          {
            title: this.$t('供应商'),
            key: 'supplierCode',
            type: FormTypes.input,
            width: '200px',
            placeholder: this.$t('请输入'),
            defaultValue: '',
          },
          {
            title: this.$t('供应商名称'),
            key: 'supplierName',
            type: FormTypes.input,
            width: '200px',
            placeholder: this.$t('请输入'),
            defaultValue: '',
          },
          {
            title: this.$t('仓库代码'),
            key: 'whNo',
            type: FormTypes.input,
            width: '200px',
            placeholder: this.$t('请输入'),
            defaultValue: '',
          },
          {
            title: this.$t('库存数量'),
            key: 'stockNum',
            type: FormTypes.input,
            width: '200px',
            placeholder: this.$t('请输入'),
            defaultValue: '',
          },
          {
            title: this.$t('可用数量'),
            key: 'useableNum',
            type: FormTypes.input,
            width: '200px',
            placeholder: this.$t('请输入'),
            defaultValue: '',
          },
          {
            title: this.$t('单个需求量'),
            key: 'unitNum',
            type: FormTypes.input,
            width: '200px',
            placeholder: this.$t('请输入'),
            defaultValue: '',
          },
          {
            title: this.$t('总需求量'),
            key: 'totalNum',
            type: FormTypes.input,
            width: '200px',
            placeholder: this.$t('请输入'),
            defaultValue: '',
          },
          {
            title: this.$t('齐套数量'),
            key: 'qtNum',
            type: FormTypes.input,
            width: '200px',
            placeholder: this.$t('请输入'),
            defaultValue: '',
          },
          {
            title: this.$t('单位'),
            key: 'unit',
            type: FormTypes.input,
            width: '200px',
            placeholder: this.$t('请输入'),
            defaultValue: '',
          },
          {
            title: this.$t('需求编号'),
            key: 'xuqiuId',
            type: FormTypes.input,
            width: '200px',
            placeholder: this.$t('请输入'),
            defaultValue: '',
          },
        ],
      },
      url: {
        add: '/aps/busiQitaoMain/add',
        edit: '/aps/busiQitaoMain/edit',
        busiQitaoItem1: {
          list: '/aps/busiQitaoMain/queryBusiQitaoItem1ByMainId',
        },
        busiQitaoItem2: {
          list: '/aps/busiQitaoMain/queryBusiQitaoItem2ByMainId',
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
    this.guidanceConfig = await loadGuidanceConfig('SRC_VIEWS_WMS_APS_MODULES_BUSIQITAOMAINFORM')
    
    // Keep original image loading logic
    getOperateList('src\views\wms\aps\modules\BusiQitaoMainForm.vue').then((res) => {
      this.imgUrl = res
    })
  },
  created() {},
  methods: {
    addBefore() {
      this.busiQitaoItem1Table.dataSource = []
      this.busiQitaoItem2Table.dataSource = []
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
        this.requestSubTableData(this.url.busiQitaoItem1.list, params, this.busiQitaoItem1Table)
        this.requestSubTableData(this.url.busiQitaoItem2.list, params, this.busiQitaoItem2Table)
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
        busiQitaoItem1List: allValues.tablesValue[0].values,
        busiQitaoItem2List: allValues.tablesValue[1].values,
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