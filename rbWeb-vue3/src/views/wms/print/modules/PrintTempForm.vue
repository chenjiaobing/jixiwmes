<template>
  <a-spin :spinning="confirmLoading">
    <j-form-container :disabled="formDisabled">
      <!-- 主表单区域 -->
      <template v-slot:detail>
<a-form-model ref="form" :model="model" :rules="validatorRules" >
        <a-row>
          <a-col :span="span">
            <a-form-model-item
              :label="$t('模板编号')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="tempNo"
            >
              <a-input v-model="model.tempNo" :placeholder="$t('请输入模板编号')"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item
              :label="$t('模板名称')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="tempName"
            >
              <a-input v-model="model.tempName" :placeholder="$t('请输入模板名称')"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item
              :label="$t('模板类型')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="tempType"
            >
              <j-search-select-tag :placeholder="$t('请选择模板类型')" v-model="model.tempType" :dictOptions="tempTypeOptions" />
              <!-- <j-dict-select-tag :placeholder="$t('请选择模板类型')" v-model="model.tempType" dictCode="print_type" /> -->
            </a-form-model-item>
          </a-col>
          <!-- <a-col :span="span">
            <a-form-model-item
              :label="$t('前端或后台')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="serverClient"
            >
              <a-input v-model="model.serverClient" :placeholder="$t('请输入前端或后台')"></a-input>
            </a-form-model-item>
          </a-col> -->
          <a-col :span="span">
            <a-form-model-item
              :label="$t('模板附件')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="tempAtta"
            >
              <j-upload v-model="model.tempAtta" :number="1"></j-upload>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item
              :label="$t('主表SQL')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="dataApi"
            >
              <a-textarea v-model="model.dataApi" :placeholder="$t('请输入数据API')" />
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item
              :label="$t('模板数据')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="tempData"
            >
            <!-- disabled -->
              <a-textarea v-model="model.tempData" :placeholder="$t('请输入模板数据')" />
            </a-form-model-item>
          </a-col>
          <a-col :span="span" >
            <a-form-model-item :label="$t('子表SQL')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="dataApiDetails">
              <a-input v-model="model.dataApiDetails" :placeholder="$t('请输入子表SQL')" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span" >
            <a-form-model-item :label="$t('主表参数1')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="param1">
              <a-input v-model="model.param1" :placeholder="$t('请输入参数1')" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span" >
            <a-form-model-item :label="$t('主表参数2')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="param2">
              <a-input v-model="model.param2" :placeholder="$t('请输入参数2')" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span" >
            <a-form-model-item :label="$t('主表参数3')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="param3">
              <a-input v-model="model.param3" :placeholder="$t('请输入参数3')" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span" >
            <a-form-model-item :label="$t('主表参数4')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="param4">
              <a-input v-model="model.param4" :placeholder="$t('请输入参数4')" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span" >
            <a-form-model-item :label="$t('主表参数5')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="param5">
              <a-input v-model="model.param5" :placeholder="$t('请输入参数5')" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span" >
            <a-form-model-item :label="$t('子表参数6')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="param6">
              <a-input v-model="model.param6" :placeholder="$t('请输入参数6')" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span" >
            <a-form-model-item :label="$t('子表参数7')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="param7">
              <a-input v-model="model.param7" :placeholder="$t('请输入参数7')" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span" >
            <a-form-model-item :label="$t('子表参数8')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="param8">
              <a-input v-model="model.param8" :placeholder="$t('请输入参数8')" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span" >
            <a-form-model-item :label="$t('子表参数9')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="param9">
              <a-input v-model="model.param9" :placeholder="$t('请输入参数9')" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span" >
            <a-form-model-item :label="$t('子表参数10')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="param10">
              <a-input v-model="model.param10" :placeholder="$t('请输入参数10')" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span" >
            <a-form-model-item :label="$t('主末尾sql')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="endsql">
              <a-input v-model="model.endsql" :placeholder="$t('请输入主末尾sql')" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span" >
            <a-form-model-item :label="$t('子末尾sql')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="endsql2">
              <a-input v-model="model.endsql2" :placeholder="$t('请输入子末尾sql')" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span" >
            <a-form-model-item :label="$t('标记为不打印')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="attr1">
              <j-dict-select-tag type="list" v-model="model.attr1" dictCode="is_select" :placeholder="$t('请选择')" />
            </a-form-model-item>
          </a-col>
        </a-row>
      </a-form-model>
</template>
    </j-form-container>
    <!-- 子表单区域 -->
    <j-editable-table
      :ref="refKeys[0]"
      :loading="printTempDetailTable.loading"
      :columns="printTempDetailTable.columns"
      :dataSource="printTempDetailTable.dataSource"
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
  name: 'PrintTempForm',
  mixins: [JEditableTableModelMixin],
  components: {},
  data() {
    return {
      tempTypeOptions:[
        { text: '标签', value: '1' },
        { text: '单据', value: '2' },
        { text: '文件打印', value: '3' },
        { text: '命令行', value: '4' },
      ],
      span:12,
      labelCol: {
        xs: { span: 24 },
        sm: { span: 6 }
      },
      wrapperCol: {
        xs: { span: 24 },
        sm: { span: 16 }
      },
      model: {},
      // 新增时子表默认添加几行空数据
      addDefaultRowNum: 1,
      validatorRules: {},
      refKeys: ['printTempDetail'],
      tableKeys: ['printTempDetail'],
      activeKey: 'printTempDetail',
      // 打印子表
      printTempDetailTable: {
        loading: false,
        dataSource: [],
        columns: [
          {
            title: this.$t('标题'),
            key: 'title',
            type: FormTypes.input,
            width: '200px',
            placeholder: this.$t('请输入'),
            defaultValue: ''
          },
          {
            title: this.$t('键名'),
            key: 'printKey',
            type: FormTypes.input,
            width: '200px',
            placeholder: this.$t('请输入'),
            defaultValue: ''
          },
          {
            title: this.$t('标签类型'),
            key: 'bqUse',
            type: FormTypes.select,
            options: [
              // 下拉选项
              { title: this.$t('文本'), value: 'text' },
              { title: this.$t('二维码'), value: 'qrCode' },
              { title: this.$t('条形码'), value: 'barcode' },
              { title: this.$t('标题'), value: 'TabTitle' },
              { title: this.$t('主表详情'), value: 'TabMainCon' },
              { title: this.$t('表头'), value: 'TabHea' },
              { title: this.$t('表内容'), value: 'TabCon' },
              { title: this.$t('页脚'), value: 'TabFoo' },
            ],
            width: '200px',
            placeholder: this.$t('请输入'),
            defaultValue: ''
          },
          {
            title: this.$t('样式'),
            key: 'vueStyle',
            type: FormTypes.input,
            // disabled: true,
            width: '200px',
            placeholder: this.$t('请输入'),
            defaultValue: ''
          },
          {
            title: this.$t('备注'),
            key: 'remark',
            type: FormTypes.input,
            width: '200px',
            placeholder: this.$t('请输入'),
            defaultValue: ''
          }
        ]
      },
      url: {
        add: '/print/printTemp/add',
        edit: '/print/printTemp/edit',
        queryById: '/print/printTemp/queryById',
        printTempDetail: {
          list: '/print/printTemp/queryPrintTempDetailByMainId'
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
      this.printTempDetailTable.dataSource = []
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
        this.requestSubTableData(this.url.printTempDetail.list, params, this.printTempDetailTable)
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
        printTempDetailList: allValues.tablesValue[0].values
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
