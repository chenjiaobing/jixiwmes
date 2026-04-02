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
                  :label="$t('检验编码')"
                  :labelCol="labelCol"
                  :wrapperCol="wrapperCol"
                  prop="checkCode"
                >
                  <a-input v-model="model.checkCode" :placeholder="$t('请输入检验编码')"></a-input>
                </a-form-model-item>
              </a-col>
              <a-col :xs="24" :sm="12">
                <a-form-model-item
                  :label="$t('检验名称')"
                  :labelCol="labelCol"
                  :wrapperCol="wrapperCol"
                  prop="checkName"
                >
                  <a-input v-model="model.checkName" :placeholder="$t('请输入检验名称')"></a-input>
                </a-form-model-item>
              </a-col>
              <a-col :xs="24" :sm="12">
                <a-form-model-item
                  :label="$t('检验类型')"
                  :labelCol="labelCol"
                  :wrapperCol="wrapperCol"
                  prop="checkType"
                >
                  <j-dict-select-tag
                    type="list"
                    v-model="model.checkType"
                    dictCode="operation"
                    :placeholder="$t('请选择检验类型')"
                  />
                </a-form-model-item>
              </a-col>
              <a-col :xs="24" :sm="12">
                <a-form-model-item :label="$t('物料用途')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="gtypeName">
                  <j-search-select-tag
                    :placeholder="$t('请选择')"
                    v-model="model.gtypeName"
                    dict="conf_mat_stor_type_marked,mat_stor_type_desc,mat_stor_type_no"
                  />
                </a-form-model-item>
              </a-col>
              <!-- <a-col :xs="24" :sm="12">
            <a-form-model-item :label="$t('物料件号')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="goodsNo">
              <j-popup
                v-model="model.goodsNo"
                field="goodsNo"
                org-fields="goods_no,goods_name,basic_unit"
                dest-fields="goodsNo,goodsName,taskUnit"
                code="base_goods"
                :multi="true"
                @input="popupCallback"
                />
            </a-form-model-item>
          </a-col> -->
              <a-col :xs="24" :sm="12">
                <a-form-model-item :label="$t('是否通用')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="isAll">
                  <j-dict-select-tag
                    type="radio"
                    v-model="model.isAll"
                    dictCode="is_select"
                    :placeholder="$t('请选择是否通用')"
                  />
                </a-form-model-item>
              </a-col>
              <a-col :xs="24" :sm="12">
                <a-form-model-item
                  :label="$t('是否有效')"
                  :labelCol="labelCol"
                  :wrapperCol="wrapperCol"
                  prop="isActive"
                >
                  <j-dict-select-tag
                    type="radio"
                    v-model="model.isActive"
                    dictCode="is_select"
                    :placeholder="$t('请选择是否有效')"
                  />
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
      <a-tab-pane :tab="$t('不良说明')" :key="refKeys[1]" :forceRender="true">
        <j-editable-table
          :ref="refKeys[1]"
          :loading="baseCheckDescTable.loading"
          :columns="baseCheckDescTable.columns"
          :dataSource="baseCheckDescTable.dataSource"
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
  name: 'BaseCheckitemForm',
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
        checkCode: [
          { required: true, message: '请输入检验编码!' },
           { validator: (rule, value, callback) => validateDuplicateValue('base_checkitem', 'check_Code', value, this.model.id, callback)},
        ],
        checkName: [{ required: true, message: '请输入检验名称!' }],
        checkType: [{ required: true, message: '请输入检验类型!' }],
        gtypeName: [{ required: true, message: '请输入物料分类!' }],
        goodsNo: [{ required: true, message: '请输入物料件号!' }],
        isAll: [{ required: true, message: '请输入是否通用!' }],
        isActive: [{ required: true, message: '请输入是否有效!' }],
      },
      // 新增时子表默认添加几行空数据
      addDefaultRowNum: 1,
      refKeys: ['form','baseCheckDesc'],
      tableKeys: ['form', 'baseCheckDesc'],
      activeKey: 'form',
      // 不良说明
      baseCheckDescTable: {
        loading: false,
        dataSource: [],
        columns: [
          {
            title: this.$t('不良原因'),
            key: 'checkName',
            type: FormTypes.input,
            width: '200px',
            placeholder: this.$t('请输入'),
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
        ],
      },
      url: {
        add: '/base/baseCheckitem/add',
        edit: '/base/baseCheckitem/edit',
        baseCheckDesc: {
          list: '/base/baseCheckitem/queryBaseCheckDescByMainId',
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
    this.guidanceConfig = await loadGuidanceConfig('SRC_VIEWS_WMS_BASE_MODULES_BASECHECKITEMFORM')
    
    // Keep original image loading logic
    getOperateList('src\views\wms\base\modules\BaseCheckitemForm.vue').then((res) => {
      this.imgUrl = res
    })
  },
  created() {},
  methods: {
    addBefore() {
      this.baseCheckDescTable.dataSource = []
    },
    getAllTable() {
      let values = this.tableKeys.map((key) => getRefPromise(this, key))
      console.log(values)
      return Promise.all(values)
    },
    /** 调用完edit()方法之后会自动调用此方法 */
    editAfter() {
      this.$nextTick(() => {})
      // 加载子表数据
      if (this.model.id) {
        let params = { id: this.model.checkCode }
        this.requestSubTableData(this.url.baseCheckDesc.list, params, this.baseCheckDescTable)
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
        baseCheckDescList: allValues.tablesValue[1].values,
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