<template>
  <a-spin :spinning="confirmLoading">
    <j-form-container :disabled="formDisabled">
      <!-- 主表单区域 -->
      <template v-slot:detail>
<a-form-model ref="form" :model="model" :rules="validatorRules" >
        <a-row>
          <a-col :span="8">
            <a-form-model-item
              :label="$t('平台账号')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="omsOrderplatformCode"
            >
              <a-input v-model="model.omsOrderplatformCode" :placeholder="$t('请输入平台账号')"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item
              :label="$t('平台类型')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="omsOrderplatformType"
            >
              <a-input v-model="model.omsOrderplatformType" :placeholder="$t('请输入平台类型')"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item
              :label="$t('转换方法')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="omsConvertWay"
            >
              <a-input v-model="model.omsConvertWay" :placeholder="$t('请输入转换方法')"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item
              :label="$t('订单主键字段')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="omsOrderId"
            >
              <a-input v-model="model.omsOrderId" :placeholder="$t('请输入订单主键字段')"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item
              :label="$t('主键重复覆盖')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="omsKeyOverwrites"
            >
            <j-dict-select-tag type="radio" v-model="model.omsKeyOverwrites" dictCode="is_select" :placeholder="$t('请输入主键重复是否覆盖')"/>
            </a-form-model-item>
          </a-col>
          
          <a-col :span="8">
            <a-form-model-item
              :label="$t('主表名')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="primarySurface"
            >
              <a-input v-model="model.primarySurface" :placeholder="$t('请输入主表名')"></a-input>
            </a-form-model-item>
          </a-col>
          
          <a-col :span="8">
            <a-form-model-item
              :label="$t('子表名')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="sonSurface"
            >
              <a-input v-model="model.sonSurface" :placeholder="$t('请输入子表名')"></a-input>
            </a-form-model-item>
          </a-col>
        </a-row>
      </a-form-model>
</template>
    </j-form-container>
    <!-- 子表单区域 -->
    <j-editable-table
      :ref="refKeys[0]"
      :loading="omsOrderdownloadConfigDetailTable.loading"
      :columns="omsOrderdownloadConfigDetailTable.columns"
      :dataSource="omsOrderdownloadConfigDetailTable.dataSource"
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
import { FormTypes, getRefPromise, VALIDATE_NO_PASSED } from '@/utils/JEditableTableUtil'
import { JEditableTableModelMixin } from '@/mixins/JEditableTableModelMixin'
import { validateDuplicateValue } from '@/utils/util'

export default {
  name: 'OmsOrderdownloadConfigForm',
  mixins: [JEditableTableModelMixin],
  components: {},
  data() {
    return {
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
      model: {
        omsKeyOverwrites:1
      },
      // 新增时子表默认添加几行空数据
      addDefaultRowNum: 1,
      validatorRules: {},
      refKeys: ['omsOrderdownloadConfigDetail'],
      tableKeys: ['omsOrderdownloadConfigDetail'],
      activeKey: 'omsOrderdownloadConfigDetail',
      // oms_orderdownload_config_detail
      omsOrderdownloadConfigDetailTable: {
        loading: false,
        dataSource: [],
        columns: [
          {
            title: this.$t('字段对应订单表类型'),
            key: 'omsOrderType',
            type: FormTypes.select,
            options: [
              // 下拉选项
              { title: this.$t('主表'), value: '1' },
              { title: this.$t('子表'), value: '2' },
              { title: this.$t('子表列表KEY'), value: '3' },
            ],
            defaultValue: '1',
            width: '200px',
            defaultValue: ''
          },
          {
            title: this.$t('系统字段'),
            key: 'omsSystem',
            type: FormTypes.input,
            width: '200px',
            defaultValue: ''
          },
          {
            title: this.$t('平台字段'),
            key: 'omsPlatform',
            type: FormTypes.input,
            width: '200px',
            defaultValue: ''
          },
          {
            title: this.$t('字段转换字典'),
            key: 'omsConvertDict',
            type: FormTypes.input,
            width: '200px',
            defaultValue: ''
          },
          {
            title: this.$t('list名'),
            key: 'gather',
            type: FormTypes.input,
            width: '200px',
            defaultValue: ''
          }
        ]
      },
      url: {
        add: '/base/omsOrderdownloadConfig/add',
        edit: '/base/omsOrderdownloadConfig/edit',
        queryById: '/base/omsOrderdownloadConfig/queryById',
        omsOrderdownloadConfigDetail: {
          list: '/base/omsOrderdownloadConfig/queryOmsOrderdownloadConfigDetailByMainId'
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
  },
  created() {},
  methods: {
    addBefore() {
      this.omsOrderdownloadConfigDetailTable.dataSource = []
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
        this.requestSubTableData(
          this.url.omsOrderdownloadConfigDetail.list,
          params,
          this.omsOrderdownloadConfigDetailTable
        )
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
        omsOrderdownloadConfigDetailList: allValues.tablesValue[0].values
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
