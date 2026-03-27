<template>
  <a-spin :spinning="confirmLoading">
    <j-form-container :disabled="formDisabled">
      <!-- 主表单区域 -->
      <template v-slot:detail>
<a-form-model ref="form" :model="model" :rules="validatorRules" >
        <a-row>
          <a-col :span="8">
            <a-form-model-item
              :label="$t('标题')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="omsTitile"
            >
              <a-input v-model="model.omsTitile" :placeholder="$t('请输入')"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item
              :label="$t('主表sql')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="omsSql"
            >
              <a-input v-model="model.omsSql" :placeholder="$t('请输入')"></a-input>
            </a-form-model-item>
          </a-col>
          <!-- <a-col :span="8">
            <a-form-model-item
              :label="$t('key')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="omsKey"
            >
              <a-input v-model="model.omsKey" :placeholder="$t('请输入')"></a-input>
            </a-form-model-item>
          </a-col> -->
          <a-col :span="8">
            <a-form-model-item
              :label="$t('类型')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="omsType"
            >
              <a-input v-model="model.omsType" :placeholder="$t('请输入')"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item
              :label="$t('是否禁用')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="omsStatus"
            >
             <j-dict-select-tag
                type="radio"
                v-model="model.omsStatus"
                dictCode="is_select"
                :placeholder="$t('请选择是否启用序列号')"
              />
            </a-form-model-item>
          </a-col>
        </a-row>
      </a-form-model>
</template>
    </j-form-container>
    <!-- 子表单区域 -->
    <j-editable-table
      :ref="refKeys[0]"
      :loading="omsFrontPageDetailTable.loading"
      :columns="omsFrontPageDetailTable.columns"
      :dataSource="omsFrontPageDetailTable.dataSource"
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
  name: 'OmsFrontPageForm',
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
      model: {},
      // 新增时子表默认添加几行空数据
      addDefaultRowNum: 1,
      validatorRules: {},
      refKeys: ['omsFrontPageDetail'],
      tableKeys: ['omsFrontPageDetail'],
      activeKey: 'omsFrontPageDetail',
      // oms_front_page_detail
      omsFrontPageDetailTable: {
        loading: false,
        dataSource: [],
        columns: [
          {
            title: this.$t('标题'),
            key: 'omsTitile',
            type: FormTypes.input,
            width: '200px',
            placeholder: '请输入${title}',
            defaultValue: ''
          },
          {
            title: this.$t('子表sql'),
            key: 'omsSql',
            type: FormTypes.input,
            width: '200px',
            placeholder: '请输入${title}',
            defaultValue: ''
          },
          // {
          //   title: this.$t('key'),
          //   key: 'omsKey',
          //   type: FormTypes.input,
          //   width: '200px',
          //   placeholder: '请输入${title}',
          //   defaultValue: ''
          // },
          {
            title: this.$t('图片'),
            key: 'omsPic',
            type: FormTypes.image,
            width: '200px',
            placeholder: '请输入${title}',
            defaultValue: ''
          },
          // {
          //   title: this.$t('主表id'),
          //   key: 'omsPid',
          //   type: FormTypes.input,
          //   width: '200px',
          //   placeholder: '请输入${title}',
          //   defaultValue: ''
          // }
        ]
      },
      url: {
        add: '/jeeoms/omsFrontPage/add',
        edit: '/jeeoms/omsFrontPage/edit',
        queryById: '/jeeoms/omsFrontPage/queryById',
        omsFrontPageDetail: {
          list: '/jeeoms/omsFrontPage/queryOmsFrontPageDetailByMainId'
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
      this.omsFrontPageDetailTable.dataSource = []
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
        this.requestSubTableData(this.url.omsFrontPageDetail.list, params, this.omsFrontPageDetailTable)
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
        omsFrontPageDetailList: allValues.tablesValue[0].values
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
