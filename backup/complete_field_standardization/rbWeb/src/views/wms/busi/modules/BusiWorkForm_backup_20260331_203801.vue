<template>
  <a-spin :spinning="confirmLoading">
    <a-tabs v-model="activeKey" @change="handleChangeTabs">
      <a-tab-pane :tab="$t('主数据')" :key="refKeys[0]" :forceRender="true">
        <j-form-container :disabled="formDisabled">
          <!-- 主表单区域 -->
          <a-form-model ref="form" :model="model" :rules="validatorRules" slot="detail">
            <a-row>
              <!-- <a-col :span="span">
            <a-form-model-item :label="$t('加工编号')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="workNo">
              <a-input v-model="model.workNo" placeholder="请输入加工编号" ></a-input>
            </a-form-model-item>
          </a-col> -->
              <a-col :span="span">
                <a-form-model-item :label="$t('计划编号')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="planNo">
                  <a-input v-model="model.planNo" :placeholder="$t('请输入计划编号')"></a-input>
                </a-form-model-item>
              </a-col>
              <a-col :span="span">
                <a-form-model-item :label="$t('计划ID')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="planId">
                  <a-input v-model="model.planId" :placeholder="$t('请输入计划ID')"></a-input>
                </a-form-model-item>
              </a-col>
              <a-col :span="span">
                <a-form-model-item
                  :label="$t('计划生产时间')"
                  :labelCol="labelCol"
                  :wrapperCol="wrapperCol"
                  prop="planTime"
                >
                  <j-date :placeholder="$t('请选择计划生产时间')" v-model="model.planTime" style="width: 100%" />
                </a-form-model-item>
              </a-col>
              <a-col :span="span">
                <a-form-model-item :label="$t('生产线')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="workLine">
                  <!-- <a-input v-model="model.workLine" :placeholder="$t('请输入生产线')" ></a-input> -->
                  <j-dict-select-tag
                    type="list"
                    v-model="model.workLine"
                    dictCode="production_line"
                    :placeholder="$t('请选择生产线')"
                  />
                </a-form-model-item>
              </a-col>
              <a-col :span="span">
                <a-form-model-item :label="$t('班次')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="workClass">
                  <!-- <a-input v-model="model.workClass" :placeholder="$t('请输入班次')" ></a-input> -->
                  <j-dict-select-tag type="list" v-model="model.workClass" dictCode="bc" :placeholder="$t('请选择班次')" />
                </a-form-model-item>
              </a-col>
              <a-col :span="span">
                <a-form-model-item
                  :label="$t('加工车间')"
                  :labelCol="labelCol"
                  :wrapperCol="wrapperCol"
                  prop="workFarm"
                >
                  <!-- <a-input v-model="model.workFarm" :placeholder="$t('请输入加工车间')" ></a-input> -->
                  <j-dict-select-tag
                    type="list"
                    v-model="model.workFarm"
                    dictCode="process_workshop"
                    :placeholder="$t('请选择加工车间')"
                  />
                </a-form-model-item>
              </a-col>
              <a-col :span="span">
                <a-form-model-item :label="$t('加工数量')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="planNum">
                  <a-input-number v-model="model.planNum" :placeholder="$t('请输入加工数量')" style="width: 100%" />
                </a-form-model-item>
              </a-col>
              <a-col :span="span">
                <a-form-model-item
                  :label="$t('加工件号')"
                  :labelCol="labelCol"
                  :wrapperCol="wrapperCol"
                  prop="workGoodsNo"
                >
                  <j-popup
                    v-model="model.workGoodsNo"
                    field="workGoodsNo"
                    org-fields="mother_no1,whole_zh_name,unit,whole_supply_no,whole_supply,seq"
                    dest-fields="workGoodsNo,materialName,unit,supplierCode,supplierName,seq"
                    code="base_bom"
                    :multi="false"
                    @input="popupCallback"
                  />
                </a-form-model-item>
              </a-col>
              <a-col :span="span">
                <a-form-model-item
                  :label="$t('件号名称')"
                  :labelCol="labelCol"
                  :wrapperCol="wrapperCol"
                  prop="materialName"
                >
                  <a-input v-model="model.materialName" :placeholder="$t('请输入件号名称')" disabled></a-input>
                </a-form-model-item>
              </a-col>
              <a-col :span="span">
                <a-form-model-item :label="$t('单位')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="unit">
                  <a-input v-model="model.unit" :placeholder="$t('请输入单位')" disabled></a-input>
                </a-form-model-item>
              </a-col>
<a-col :span="span">
  <a-form-model-item :label="$t('收货仓库')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="attr2">
  <j-search-select-tag v-model="model.attr2" dict="conf_wh,wh_name,warehouseCode" :placeholder="$t('请选择收货仓库')" />
  </a-form-model-item>
  </a-col>
              <a-col :span="span">
                <a-form-model-item :label="$t('投料仓库')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="whNo">
                  <j-search-select-tag v-model="model.whNo" dict="conf_wh,wh_name,warehouseCode" :placeholder="$t('请选择投料仓库')" />
                </a-form-model-item>
              </a-col>
              <!-- <a-col :span="span">
                <a-form-model-item
                  :label="$t('完成数量')"
                  :labelCol="labelCol"
                  :wrapperCol="wrapperCol"
                  prop="conpleteNum"
                >
                  <a-input-number v-model="model.conpleteNum" :placeholder="$t('请输入完成数量')" style="width: 100%" />
                </a-form-model-item>
              </a-col> -->
              <!-- <a-col :span="span">
                <a-form-model-item
                  :label="$t('加工完成时间')"
                  :labelCol="labelCol"
                  :wrapperCol="wrapperCol"
                  prop="endTime"
                >
                  <j-date :placeholder="$t('请选择加工完成时间')" v-model="model.endTime" style="width: 100%" />
                </a-form-model-item>
              </a-col> -->
              <!-- <a-col :span="span">
                <a-form-model-item :label="$t('状态')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="status">
                  <j-dict-select-tag
                    type="list"
                    v-model="model.status"
                    dictCode="process_status"
                    :placeholder="$t('请选择状态')"
                  />
                </a-form-model-item>
              </a-col> -->
              <a-col :span="span">
                <a-form-model-item
                  :label="$t('加工类型')"
                  :labelCol="labelCol"
                  :wrapperCol="wrapperCol"
                  prop="workType"
                >
                  <!-- <a-input v-model="model.workType" :placeholder="$t('请输入加工类型')" ></a-input> -->
                  <j-dict-select-tag
                    type="list"
                    v-model="model.workType"
                    dictCode="process_type"
                    :placeholder="$t('请选择加工类型')"
                  />
                </a-form-model-item>
              </a-col>
              <a-col :span="span">
                <a-form-model-item :label="$t('优先级')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="priority">
                  <!-- <a-input v-model="model.priority" :placeholder="$t('请输入优先级')" ></a-input> -->
                  <j-dict-select-tag
                    type="list"
                    v-model="model.priority"
                    dictCode="priority_level"
                    :placeholder="$t('请选择优先级')"
                  />
                </a-form-model-item>
              </a-col>
              <!-- <a-col :span="span">
            <a-form-model-item :label="$t('创建人')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="createBy">
              <a-input v-model="model.createBy" ::placeholder="$t('$')t('请输入创建人')" style="width: 100%" />
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('创建日期')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="createTime">
              <j-date v-model="model.createTime" ::placeholder="$t('$')t('请选择创建日期')" style="width: 100%" />
            </a-form-model-item>
          </a-col> -->
              <a-col :span="span">
                <a-form-model-item :label="$t('备注')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="remark">
                  <a-textarea v-decorator="['remark']" rows="1" :placeholder="$t('请输入备注')" />
                </a-form-model-item>
              </a-col>
            </a-row>
          </a-form-model>
        </j-form-container>
      </a-tab-pane>
      <a-tab-pane :tab="$t('加工用料详细')" :key="refKeys[1]" :forceRender="true">
        <j-editable-table
          :ref="refKeys[1]"
          :loading="busiWorkInfoTable.loading"
          :columns="busiWorkInfoTable.columns"
          :dataSource="busiWorkInfoTable.dataSource"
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
import { getAction } from '@/api/manage'
import OperateGuidance from '@/components/OperateGuidance'
import { loadGuidanceConfig } from '@/config/operateGuidance'

export default {
  name: 'BusiWorkForm',
  mixins: [JEditableTableModelMixin],
  components: {},
  data() {
    return {
      // Operation guidance config (initially empty, loaded from backend)
      guidanceConfig: {},
      imgUrl: '',
      labelCol: {
        xs: { span: 24 },
        sm: { span: 8 },
      },
      wrapperCol: {
        xs: { span: 24 },
        sm: { span: 15 },
      },
      span: '6',
      model: {
        status: '未完成',
      },
      validatorRules: {
        workNo: [{ required: true, message: '请输入加工编号!' }],
        planNo: [{ required: true, message: '请输入计划编号!' }],
        planId: [{ required: true, message: '请输入计划ID!' }],
        planTime: [{ required: true, message: '请选择计划生产时间!' }],
        workLine: [{ required: true, message: '请选择生产线!' }],
        workClass: [{ required: true, message: '请选择班次!' }],
        workFarm: [{ required: true, message: '请选择加工车间!' }],
        workGoodsNo: [{ required: true, message: '请选择加工件号!' }],
        planNum: [{ required: true, message: '请输入加工数量!' }],
        endTime: [{ required: true, message: '请选择加工完成时间!' }],
        workType: [{ required: true, message: '请选择加工类型!' }],
        whNo: [{ required: true, message: '请选择加工类型!' }],
      },
      // 新增时子表默认添加几行空数据
      addDefaultRowNum: 1,
      refKeys: ['form','busiWorkInfo'],
      tableKeys: ['form','busiWorkInfo'],
      activeKey: 'form',
      // 加工用料详细
      busiWorkInfoTable: {
        loading: false,
        dataSource: [],
        columns: [
          // {
          //   title: '加工编号',
          //   key: 'workNo',
          //   type: FormTypes.input,
          //   width:"200px",
          //   placeholder: '请输入${title}',
          //   defaultValue:'',
          // },
          {
            title: this.$t('物料件号'),
            key: 'materialCode',
            type: FormTypes.popup,
            popupCode: 'base_goods_sup',
            destFields: 'materialCode,materialName,unit,supplierCode,supplierName',
            orgFields: 'materialCode,materialName,basic_unit,supply_no,supply_name',
            width: '200px',
            placeholder: '请输入${title}',
            defaultValue: '',
            validateRules: [{ required: true, message: '${title}不能为空' }],
          },
          {
            title: this.$t('物料名称'),
            key: 'materialName',
            type: FormTypes.input,
            width: '200px',
            placeholder: '请输入${title}',
            defaultValue: '',
            validateRules: [{ required: true, message: '${title}不能为空' }],
          },
          {
            title: this.$t('单位'),
            key: 'unit',
            type: FormTypes.input,
            width: '200px',
            placeholder: '请输入${title}',
            defaultValue: '',
            validateRules: [{ required: true, message: '${title}不能为空' }],
          },
          {
            title: this.$t('单个耗材'),
            key: 'attr1',
            type: FormTypes.input,
            width: '200px',
            placeholder: '请输入${title}',
            defaultValue: '',
            validateRules: [{ required: false, message: '${title}不能为空' }],
          },
          {
            title: this.$t('计划数量'),
            key: 'planNum',
            type: FormTypes.input,
            width: '200px',
            placeholder: '请输入${title}',
            defaultValue: '',
            validateRules: [{ required: true, message: '${title}不能为空' }],
          },
          {
            title: this.$t('完成数量'),
            key: 'completeNum',
            type: FormTypes.input,
            width: '200px',
            placeholder: '请输入${title}',
            defaultValue: '',
            validateRules: [{ required: true, message: '${title}不能为空' }],
          },
          {
            title: this.$t('供应商代码'),
            key: 'supplierCode',
            type: FormTypes.popup,
            popupCode: 'base_supply',
            destFields: 'supplierCode,supplierName',
            orgFields: 'supply_no,supply_zh_name',
            width: '200px',
            placeholder: '请输入${title}',
            defaultValue: '',
            validateRules: [{ required: false, message: '${title}不能为空' }],
            className: 'title',
          },
          {
            title: this.$t('供应商名称'),
            key: 'supplierName',
            type: FormTypes.input,
            width: '200px',
            placeholder: '请输入${title}',
            defaultValue: '',
            validateRules: [{ required: false, message: '${title}不能为空' }],
          },
          {
            title: this.$t('预留项目'),
            key: 'attr2',
            type: FormTypes.input,
            width:"200px",
            placeholder: '请输入${title}',
            defaultValue:'',
            validateRules: [{ required: true, message: '${title}不能为空' }],
          },
        ],
      },
      url: {
        add: '/busi/busiWork/add',
        edit: '/busi/busiWork/edit',
        bomSonList: '/base/baseBom/queryBaseBomChildrenByMainId',
        busiWorkInfo: {
          list: '/busi/busiWork/queryBusiWorkInfoByMainId',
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
    this.guidanceConfig = await loadGuidanceConfig('SRC_VIEWS_WMS_BUSI_MODULES_BUSIWORKFORM')
    
    // Keep original image loading logic
    getOperateList('src\views\wms\busi\modules\BusiWorkForm.vue').then((res) => {
      this.imgUrl = res
    })
  },
  created() {},
  methods: {
    addBefore() {
      this.busiWorkInfoTable.dataSource = []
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
        let params = { id: this.model.workNo }
        this.requestSubTableData(this.url.busiWorkInfo.list, params, this.busiWorkInfoTable)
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
        busiWorkInfoList: allValues.tablesValue[1].values,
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
      if (!this.model.planNum) {
        this.$message.error('请先输入加工数量！')
        return
      }
      console.log(this.model.planNum, '计划数量')
      console.log(row, '999000')
      this.model = Object.assign(this.model, row)
      if (row.seq) {
        let params = { id: row.seq }
        this.requestSubTableData1(this.url.bomSonList, params, this.busiWorkInfoTable)
      }
    },

    /** 查询某个tab的数据 */
    requestSubTableData1(url, params, tab) {
      console.log('1231232131')
      tab.loading = true
      getAction(url, params)
        .then((res) => {
          let { result } = res
          let dataSource = []
          if (result) {
            if (Array.isArray(result)) {
              dataSource = result
            } else if (Array.isArray(result.records)) {
              dataSource = result.records
            }
          }
          console.log(dataSource, '数据')
          let dataSource1 = []
          dataSource.forEach((item) => {
            let obj = {}
            obj.materialCode = item.sonNo1
            obj.materialName = item.goodsZhName
            obj.unit = item.unit
            obj.supplierCode = item.zjSupplyNo
            obj.supplierName = item.zjSupply
            obj.planNum = item.bomNum * this.model.planNum
            obj.attr1 = item.bomNum
            dataSource1.push(obj)
          })

          tab.dataSource = dataSource1
          typeof success === 'function' ? success(res) : ''
        })
        .finally(() => {
          tab.loading = false
        })
    },
  },
}
</script>

<style scoped>
</style>