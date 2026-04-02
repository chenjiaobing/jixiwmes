<template>
  <a-spin :spinning="confirmLoading">
    <a-tabs v-model="activeKey" @change="handleChangeTabs">
      <a-tab-pane :tab="$t('主数据')" :key="refKeys[0]" :forceRender="true">
        <j-form-container :disabled="formDisabled">
          <!-- 主表单区域 -->
          <a-form-model ref="form" :model="model" :rules="validatorRules" slot="detail">
            <a-row>
              <a-col :span="span">
                <a-form-model-item :label="$t('单据类型')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="type">
                  <!-- <a-input v-model="model.type" :placeholder="$t('请输入')"></a-input> -->
                  <!-- <a-select disabled v-model="model.type">
                    <a-select-option value="QXZ"> 请选择 </a-select-option>
                    <a-select-option value="DJD"> 冻结单 </a-select-option>
                  </a-select> -->
                  <j-dict-select-tag
                    type="list"
                    v-model="model.type"
                    dictCode="dj_type"
                    :placeholder="$t('请输入')"
                  />
                </a-form-model-item>
              </a-col>
              <a-col hidden :span="span">
                <a-form-model-item :label="$t('工厂编码')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="factory">
                  <j-dict-select-tag
                    type="list"
                    v-model="model.factory"
                    dictCode="werks_type"
                    :placeholder="$t('请输入')"
                  />
                </a-form-model-item>
              </a-col>
              <a-col :span="span">
                <a-form-model-item :label="$t('出质人')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="query10">
                  <!-- <a-input v-model="model.query10" :placeholder="$t('请输入')"></a-input> -->
                  <j-dict-select-tag
                    type="list"
                    v-model="model.query10"
                    dictCode="need_dept"
                    :placeholder="$t('请输入')"
                  />
                </a-form-model-item>
              </a-col>
              <a-col :span="span">
                <a-form-model-item :label="$t('质权人')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="aenam">
                  <a-input v-model="model.aenam" :placeholder="$t('请输入')"></a-input>
                </a-form-model-item>
              </a-col>
              <a-col :span="span">
                <a-form-model-item :label="$t('冻结时间')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="bedat">
                  <j-date :placeholder="$t('请输入')" v-model="model.bedat" style="width: 100%" />
                </a-form-model-item>
              </a-col>
              <a-col :span="span">
                <a-form-model-item :label="$t('仓库')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="lgort">
                   <j-search-select-tag
                    v-model="model.lgort"
                    dict="conf_wh,wh_name,warehouseCode"
                    :placeholder="$t('请输入')"
                  />
                </a-form-model-item>
              </a-col>
              <a-col :span="span">
                <a-form-model-item :label="$t('附件')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="fileId">
                  <j-upload v-model="model.query09" :linkNo="linkNo"></j-upload>
                </a-form-model-item>
              </a-col>
              <a-col :span="span">
                <a-form-model-item :label="$t('原因')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="reason">
                  <a-textarea v-decorator="['reason']" v-model="model.reason" rows="1" :placeholder="$t('请输入')" />
                </a-form-model-item>
              </a-col>
              <a-col :span="span">
                <a-form-model-item hidden :label="$t('id')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="id">
                  <a-textarea v-decorator="['id']" v-model="model.id" rows="1" :placeholder="$t('请输入')" />
                </a-form-model-item>
              </a-col>
            </a-row>
          </a-form-model>
        </j-form-container>
      </a-tab-pane>
      <a-tab-pane :tab="$t('冻结解冻详细表')" :key="refKeys[1]" :forceRender="true">
        <j-editable-table
          :ref="refKeys[1]"
          :loading="busiOmInfoTable.loading"
          :columns="omType ? busiOmInfoTable.columns : busiOmInfoTable.columns1"
          :dataSource="busiOmInfoTable.dataSource"
          :maxHeight="300"
          :disabled="formDisabled"
          :rowNumber="true"
          :param="param"
          :rowSelection="true"
          :actionButton="true"
          @valueChange="valueChange"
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
  name: 'BusiOmForm',
  mixins: [JEditableTableModelMixin],
  components: {},
  data() {
    return {
      // Operation guidance config (initially empty, loaded from backend)
      guidanceConfig: {},
      imgUrl: '',
      param:{
        whNo:'',
        supplierCode:'',
        freezeStatus:''
      },
      linkNo:'',//附件ID
      labelCol: {
        xs: { span: 24 },
        sm: { span: 8 },
      },
      wrapperCol: {
        xs: { span: 24 },
        sm: { span: 16 },
      },
      span: '8',
      model: {
        type: 'DJD',
        factory: '1010',
      },
      param1: {
        supply_no1: this.$store.getters.authSql.supplyAuthSql,
      },
      param2: {
        supply_no1: " and vbs.suply_code = '-1' ",
      },
      param3: {
        supply_no1: " and bel_unit_no = '-1' ",
      },
      param4: {
        goods_no1: " and materialCode = '-1' ",
      },
      validatorRules: {
        bedat: [{ required: true, message: '请选择冻结审批时间!' }],
        lgort: [{ required: true, message: '请选择仓库!' }],
        type: [{ required: true, message: '请选择冻结类型!' }],
        // factory: [{ required: true, message: '请选择工厂!' }],
        aenam: [{ required: true, message: '请选择质权人!' }],
        query10: [{ required: true, message: '请选择出质人!' }],
      },
      // 新增时子表默认添加几行空数据
      addDefaultRowNum: 1,
      refKeys: ['form', 'busiOmInfo'],
      tableKeys: ['form', 'busiOmInfo'],
      activeKey: 'form',
      omType: false,
      // 出库明细表
      busiOmInfoTable: {
        loading: false,
        dataSource: [],
        columns: [
          {
            title: this.$t('物料编码'),
            key: 'materialCode',
            type: FormTypes.popup,
            popupCode: 'v_busi_stock',
            destFields: 'materialCode,materialName,unit,supplierCode,supplierName,linkNo,uniqueNo,batchNo,imGoodsType,stockNum',
            orgFields:
              'materialCode,materialName,unit,suply_code,suply_name,im_no,unique_no,produce_batch_no,use_type,stock_num',
            width: '200px',
            placeholder: this.$t('请输入'),
            defaultValue: '',
          },
          {
            title: this.$t('物料名称'),
            key: 'materialName',
            type: FormTypes.input,
            width: '200px',
            disabled: true,
            placeholder: this.$t('请输入'),
            defaultValue: '',
          },
          {
            title: this.$t('库存数量'),
            key: 'stockNum',
            type: FormTypes.hidden,
            width: '200px',
            placeholder: this.$t('请输入'),
            defaultValue: '',
            disabled: true,
          },
          {
            title: this.$t('计划数量'),
            key: 'planNum',
            type: FormTypes.input,
            width: '200px',
            placeholder: this.$t('请输入'),
            defaultValue: '',
            validateRules: [{ required: true, message: '${title}不能为空' }, { handler: this.validateStockNum }],
            // { handler: this.validateStockNum }
          },
          {
            title: this.$t('供应商代码'),
            key: 'supplierCode',
            type: FormTypes.input,
            disabled: true,
            width: '200px',
            placeholder: this.$t('请输入'),
            defaultValue: '',
          },
          {
            title: this.$t('供应商名称'),
            key: 'supplierName',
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
            disabled: true,
            placeholder: this.$t('请输入'),
            defaultValue: '',
          },
          {
            title: this.$t('单位'),
            key: 'unit',
            type: FormTypes.input,
            width: '200px',
            disabled: true,
            placeholder: this.$t('请输入'),
            defaultValue: '',
          },
          {
            title: this.$t('状态'),
            key: 'status',
            type: FormTypes.select,
            dictCode: 'out_status1',
            width: '200px',
            placeholder: '请选择${title}',
            defaultValue: '',
          },
          {
            title: this.$t('行项目号'),
            key: 'lineItemNo',
            type: FormTypes.input,
            width: '200px',
            placeholder: this.$t('请输入'),
            defaultValue: '',
          },
          {
            title: this.$t('库存唯一编号'),
            key: 'uniqueNo',
            type: FormTypes.input,
            width: '200px',
            disabled: true,
            placeholder: this.$t('请输入'),
            defaultValue: '',
            validateRules: [{ handler: this.validateUniqueNo }],
          },
          {
            title: this.$t('关联单号'),
            key: 'linkNo',
            type: FormTypes.input,
            width: '200px',
            disabled: true,
            placeholder: this.$t('请输入'),
            defaultValue: '',
          },
          {
            title: this.$t('特殊库存'),
            key: 'imGoodsType',
            type: FormTypes.input,
            // type: FormTypes.select,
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
        columns1: [
          {
            title: this.$t('物料编码'),
            key: 'materialCode',
            type: FormTypes.popup,
            popupCode: 'v_busi_stock_group_goods',
            destFields: 'materialCode,materialName,unit,supplierCode,supplierName,imGoodsType,qrcode',
            orgFields: 'materialCode,materialName,unit,suply_code,suply_name,use_type,stack_no',
            width: '200px',
            placeholder: this.$t('请输入'),
            defaultValue: '',
          },
          {
            title: this.$t('物料名称'),
            key: 'materialName',
            type: FormTypes.input,
            width: '200px',
            disabled: true,
            placeholder: this.$t('请输入'),
            defaultValue: '',
          },
          {
            title: this.$t('批次'),
            key: 'batchNo',
            type: FormTypes.input,
            width: '200px',
            disabled: false,
            placeholder: this.$t('请输入'),
            defaultValue: '',
          },
          {
            title: this.$t('库存数量'),
            key: 'stockNum',
            type: FormTypes.hidden,
            width: '200px',
            placeholder: this.$t('请输入'),
            defaultValue: '',
            disabled: true,
          },
          {
            title: this.$t('计划数量'),
            key: 'planNum',
            type: FormTypes.input,
            width: '200px',
            placeholder: this.$t('请输入'),
            defaultValue: '',
            validateRules: [{ required: true, message: '${title}不能为空' }, { handler: this.validateStockNum }],
            // { handler: this.validateStockNum }
          },
          {
            title: this.$t('供应商代码'),
            key: 'supplierCode',
            type: FormTypes.input,
            disabled: true,
            width: '200px',
            placeholder: this.$t('请输入'),
            defaultValue: '',
          },
          {
            title: this.$t('供应商名称'),
            key: 'supplierName',
            type: FormTypes.input,
            disabled: true,
            width: '200px',
            placeholder: this.$t('请输入'),
            defaultValue: '',
          },
          {
            title: this.$t('单位'),
            key: 'unit',
            type: FormTypes.input,
            width: '200px',
            disabled: true,
            placeholder: this.$t('请输入'),
            defaultValue: '',
          },
          {
            title: this.$t('状态'),
            key: 'status',
            type: FormTypes.select,
            dictCode: 'out_status1',
            width: '200px',
            placeholder: this.$t('请选择'),
            defaultValue: '',
          },
          {
            title: this.$t('行项目号'),
            key: 'lineItemNo',
            type: FormTypes.input,
            width: '200px',
            placeholder: this.$t('请输入'),
            defaultValue: '',
          },
          {
            title: this.$t('库存唯一编号'),
            key: 'uniqueNo',
            type: FormTypes.input,
            width: '200px',
            disabled: true,
            placeholder: this.$t('请输入'),
            defaultValue: '',
            validateRules: [{ handler: this.validateUniqueNo }],
          },
          {
            title: this.$t('关联单号'),
            key: 'linkNo',
            type: FormTypes.input,
            width: '200px',
            disabled: true,
            placeholder: this.$t('请输入'),
            defaultValue: '',
          },
          {
            title: this.$t('物料类型'),
            key: 'imGoodsType',
            type: FormTypes.input,
            dictCode: 'im_Goods_Type',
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
          {
            title: this.$t('箱码'),
            key: 'qrcode',
            type: FormTypes.input,
            width: '220px',
            disabled: true,
            placeholder: this.$t('请输入'),
            defaultValue: '',
          },
        ],
      },
      url: {
        add: '/document/lwDocument/djjdLwDocumentItem',
        edit: '/busi/busiOm/edit',
        busiOmInfo: {
          list: '/busi/busiOm/queryBusiOmInfoByMainId',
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
    flag: 0,
  },

  watch: {
    'model.outmType'(newVal, oldVal) {
      this.outmType(newVal)
    },
    'model.query10'(newVal, oldVal){
      this.setSuplyCode(newVal);
    },
    'model.lgort'(newVal, oldVal){
      this.setWhNo(newVal);
    },
    'model.type'(newVal, oldVal){
      this.setType(newVal);
    },
  },
  computed: {
    formDisabled() {
      return this.disabled
    },
    minioUploadAction() {
      return window._CONFIG['domianURL'] + this.url.minioUpload
    },
  }  },
  async mounted() {
    // Dynamically load operation guidance config
    this.guidanceConfig = await loadGuidanceConfig('SRC_VIEWS_LWWMS_DOCUMENT_MODULES_BUSIOMFORM')
    
    // Keep original image loading logic
    getOperateList('src\views\lwwms\document\modules\BusiOmForm.vue').then((res) => {
      this.imgUrl = res
    })
  },
  created() {},
  mounted() {},
  methods: {
    setType(cs){  //新增冻结解冻，根据选择仓库和出质人联动详情
      let that = this;
      if (cs == 'DJD'){
        that.param.freeze_status1 = " and vbs.FREEZE_STATUS IN ( 1, 2) "
      }else if(cs == 'JDD'){
        that.param.freeze_status1 = " and vbs.FREEZE_STATUS = 0 ";
      }
    },
    setSuplyCode(cs){  //新增冻结解冻，根据选择仓库和出质人联动详情
      let that = this;
      that.param.supply_no1 = " and vbs.SUPLY_CODE = '" + cs + "'";
    },
    setWhNo(cs){  //新增冻结解冻，根据选择仓库和出质人联动详情
      let that = this;
      that.param.wh_no1 = " and vbs.warehouseCode = '" + cs + "'";
    },
    addBefore() {
      this.model = {
        factory: '1010',
      }
      this.busiOmInfoTable.dataSource = []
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
          supply_no1: " and vbs.suply_code = '" + this.model.supplierCode + "' ",
        }
        this.param3 = {
          supply_no1: " and bel_unit_no = '" + this.model.supplierCode + "' ",
        }
        let params = { id: this.model.omNo }
        this.requestSubTableData(this.url.busiOmInfo.list, params, this.busiOmInfoTable)
      }
    },
    outmType() {
      if (this.model.outmType == '供应商') {
        this.param3 = {
          supply_no1: " and bel_unit_no = '" + this.model.supplierCode + "' ",
        }
      } else {
        this.param3 = {
          supply_no1: '',
        }
      }
    },
    validateStockNum(type, value, item, colume, callback, popup) {
      if (this.omType) {
        let { values } = popup.getValuesSync({ validate: false, rowIds: [item.id] })
        for (let val of values) {
          let num = new Number(val['stockNum'])
          if (num < value) {
            callback(false, '${title}不能大于' + val['stockNum'])
            return
          }
        }
      }
      callback(true)
    },
    validateUniqueNo(type, value, item, colume, callback, popup) {
      if (this.omType) {
        let { values } = popup.getValuesSync({ validate: false })
        let count = 0
        for (let val of values) {
          if (val['uniqueNo'] === value) {
            if (++count >= 2) {
              callback(false, '${title}不能重复')
              return
            }
          }
        }
      }
      callback(true)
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
        busiOmInfoList: allValues.tablesValue[1].values,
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
    beforeUpload(file) {
      var fileType = file.type
      if (fileType === 'image') {
        if (fileType.indexOf('image') < 0) {
          this.$message.warning('请上传图片')
          return false
        }
      } else if (fileType === 'file') {
        if (fileType.indexOf('image') >= 0) {
          this.$message.warning('请上传文件')
          return false
        }
      }
      return true
    },
    handleChange(info) {
      if (info.file.status === 'done') {
        if (info.file.response.success) {
          this.loadData()
          this.$message.success(`${info.file.name} 上传成功!`)
        } else {
          this.$message.error(`${info.file.response.message}`)
        }
      } else if (info.file.status === 'error') {
        this.$message.error(`${info.file.response.message}`)
      }
    },

    valueChange(pop) {
      let row = pop.row
      if (row.materialCode) {
        this.goodsNoChange1(row.materialCode)
      }
    },
    popupCallback(value, row) {
      if (row.supplierCode) {
        this.goodsNoChange(row.supplierCode)
      }
      this.model = Object.assign(this.model, row)
    },

    goodsNoChange1(materialCode) {
      this.param4 = {
        goods_no1: " and materialCode = '" + materialCode + "' ",
      }
    },
    goodsNoChange(supplierCode) {
      this.param2 = {
        supply_no1: " and vbs.suply_code = '" + supplierCode + "' ",
      }
      if (this.model.outmType == '供应商') {
        this.param3 = {
          supply_no1: " and bel_unit_no = '" + supplierCode + "' ",
        }
      } else {
        this.param3 = {
          supply_no1: '',
        }
      }
    },
  },
}
</script>

<style scoped>
</style>