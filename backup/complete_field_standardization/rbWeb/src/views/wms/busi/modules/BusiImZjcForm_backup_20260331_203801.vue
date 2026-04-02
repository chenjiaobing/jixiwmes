<template>
  <a-spin :spinning="confirmLoading">
    <a-tabs v-model="activeKey" @change="handleChangeTabs">
      <a-tab-pane :tab="$t('主数据')" :key="refKeys[0]" :forceRender="true">
        <j-form-container :disabled="formDisabled">
          <!-- 主表单区域 -->
          <a-form-model ref="form" :model="model" :rules="validatorRules" slot="detail">
            <a-row>
              <!-- <a-col :span="span">
            <a-form-model-item :label="$t('收货计划单号')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="imNo">
              <a-input v-model="model.imNo" :placeholder="$t('请输入收货计划单号')" ></a-input>
            </a-form-model-item>
          </a-col> -->
              <a-col :span="span">
                <a-form-model-item :label="$t('仓库')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="whNo">
                   <j-search-select-tag
                    v-model="model.whNo"
                    dict="conf_wh,wh_name,warehouseCode"
                    :placeholder="$t('请选择仓库')"
                  />
                </a-form-model-item>
              </a-col>
              <a-col :span="span">
                <a-form-model-item
                  :label="$t('入库类型')"
                  :labelCol="labelCol"
                  :wrapperCol="wrapperCol"
                  prop="orderType"
                >
                  <!-- <a-input v-model="model.orderType" :placeholder="$t('请输入订单类型')" ></a-input> -->
                   <j-dict-select-tag
                    type="list"
                    v-model="model.orderType"
                    dictCode="order_type"
                    :placeholder="$t('请选择订单类型')"
                  />
                </a-form-model-item>
              </a-col>
              <a-col :span="span">
                <a-form-model-item label="货物来源" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="shPlace">
                  <!-- <a-input v-model="model.orderType" placeholder="请输入订单类型" ></a-input> -->
                   <j-dict-select-tag
                    type="list"
                    v-model="model.shPlace"
                    dictCode="sh_place"
                    placeholder="请选择货物来源"
                    disabled
                  >
                  </j-dict-select-tag>
                </a-form-model-item>
              </a-col>
              <a-col :span="span">
                <a-form-model-item label="供应商" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="supplierCode">
                  <!--  <j-search-select-tag v-model="model.supplierCode" dict="base_supply,supply_zh_name,supply_no" placeholder="请选择供应商" /> -->
                  <j-popup
                    v-model="model.supplierCode"
                    field="supplierCode"
                    org-fields="supply_no,supply_zh_name"
                    dest-fields="supplierCode,supplierName"
                    code="base_supply_by_code"
                    :multi="false"
                    @input="popupCallback"
                    :param="param1"
                    @change="changeSuplyCode"
                    :placeholder="$t('请输入')"
                  />
                </a-form-model-item>
              </a-col>
              <a-col :span="span">
                <a-form-model-item
                  :label="$t('供应商名称')"
                  :labelCol="labelCol"
                  :wrapperCol="wrapperCol"
                  prop="supplierName"
                >
                  <a-input v-model="model.supplierName" :placeholder="$t('请输入供应商名称')" disabled></a-input>
                </a-form-model-item>
              </a-col>
              <a-col :span="span">
                <a-form-model-item
                  :label="$t('理货维度')"
                  :labelCol="labelCol"
                  :wrapperCol="wrapperCol"
                  prop="tallyType"
                >
                  <j-dict-select-tag
                    type="list"
                    v-model="model.tallyType"
                    dictCode="tallyType"
                    placeholder="请选择理货维度"
                  />
                </a-form-model-item>
              </a-col>
              <a-col :span="span">
                <a-form-model-item label="预计到货时间" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="expectTime">
                  <j-date placeholder="请选择预计到货时间" v-model="model.expectTime" style="width: 100%" />
                </a-form-model-item>
              </a-col>
              <a-col :span="span" v-if="status == 0">
                <a-form-model-item :label="$t('采购订单')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="cusNo">
                  <a-input v-model="model.cusNo" :placeholder="$t('请输入采购订单')" disabled></a-input>
                </a-form-model-item>
              </a-col>
              <a-col :span="span" v-if="status == 1">
                <a-form-model-item :label="$t('收货订单号')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="imNo">
                  <a-input v-model="model.imNo" :placeholder="$t('请输入收货订单号')"></a-input>
                </a-form-model-item>
              </a-col>
              <a-col :span="span">
                <a-form-model-item
                  :label="$t('门区')"
                  :labelCol="labelCol"
                  :wrapperCol="wrapperCol"
                  prop="platformCode"
                >
                   <j-search-select-tag
                    v-model="model.platformCode"
                    dict="conf_door,door_name,door_no"
                    :placeholder="$t('请选择门区')"
                  />
                </a-form-model-item>
              </a-col>
              <!-- <a-col :span="span">
            <a-form-model-item :label="$t('是否预约')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="isYuyue">
              <j-dict-select-tag type="radio" v-model="model.isYuyue"  dictCode="is_select" :placeholder="$t('请选择是否预约')" />
            </a-form-model-item>
          </a-col> -->
              <!-- <a-col :span="span">
            <a-form-model-item :label="$t('实际到货时间')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="actTime">
              <j-date :placeholder="$t('请选择实际到货时间')" v-model="model.actTime" style="width: 100%" />
            </a-form-model-item>
          </a-col> -->
              <a-col :span="span">
                <a-form-model-item :label="$t('司机姓名')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="driver">
                  <j-popup
                    v-model="model.driver"
                    field="driver"
                    org-fields="driver,car_no,driver_tel"
                    dest-fields="driver,carNo,driverTel"
                    code="base_car"
                    :multi="false"
                    @input="popupCallback"
                    :placeholder="$t('请输入')"
                  />
                </a-form-model-item>
              </a-col>
              <a-col :span="span">
                <a-form-model-item
                  :label="$t('司机电话')"
                  :labelCol="labelCol"
                  :wrapperCol="wrapperCol"
                  prop="driverTel"
                >
                  <a-input v-model="model.driverTel" :placeholder="$t('请输入司机电话')"></a-input>
                </a-form-model-item>
              </a-col>
              <a-col :span="span">
                <a-form-model-item :label="$t('车牌号')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="carNo">
                  <a-input v-model="model.carNo" :placeholder="$t('请输入车牌号')"></a-input>
                </a-form-model-item>
              </a-col>
              <!-- <a-col :span="span">
            <a-form-model-item :label="$t('是否盛具回空')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="isEmptyContainer">
              <j-dict-select-tag type="radio" v-model="model.isEmptyContainer"  dictCode="is_select" :placeholder="$t('请选择是否盛具回空')" />
            </a-form-model-item>
          </a-col> -->
              <a-col :span="span">
                <a-form-model-item label="优先级" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="priority">
                   <j-dict-select-tag
                    type="list"
                    v-model="model.priority"
                    dictCode="priority_level"
                    placeholder="请选择优先级"
                  />
                  <!-- <a-input v-model="model.priority" placeholder="请输入优先级"></a-input> -->
                </a-form-model-item>
              </a-col>

              <a-col :span="span">
                <a-form-model-item :label="$t('附件')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="fileId">
                  <!-- <a-input v-model="model.macFileId" :placeholder="$t('请输入附件')"  ></a-input> -->
                  <!-- <a-upload
                  name="file"
                  :multiple="false"
                  :action="minioUploadAction"
                  :headers="tokenHeader"
                  :showUploadList="false"
                  :beforeUpload="beforeUpload"
                  @change="handleChange">
                <a-button>
                 <a-icon type="upload"/>
                    请上传附件
                 </a-button>
            </a-upload> -->
                  <j-upload v-model="model.fileId"></j-upload>
                </a-form-model-item>
              </a-col>
              <a-col :span="span">
                <a-form-model-item :label="$t('备注')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="remark">
                  <a-textarea v-model="model.remark" rows="1" :placeholder="$t('请输入备注')" />
                </a-form-model-item>
              </a-col>
            </a-row>
          </a-form-model>
        </j-form-container>
      </a-tab-pane>
      <a-tab-pane :tab="$t('入库详细表')" :key="refKeys[1]" :forceRender="true">
        <j-editable-table
          @valueChange="goodsChange"
          :ref="refKeys[1]"
          :loading="busiImInfoTable.loading"
          :columns="busiImInfoTable.columns"
          :dataSource="busiImInfoTable.dataSource"
          :maxHeight="300"
          :disabled="formDisabled"
          :rowNumber="true"
          :rowSelection="true"
          :param="param2"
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
  name: 'BusiImForm',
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
        sm: { span: 14 },
      },
      param1: {
        supply_no1: this.$store.getters.authSql.supplyAuthSql,
      },
      param2: {
        supply_no1: " and supply_no = '-1' ",
      },
      span: '6',

      validatorRules: {
        whNo: [{ required: true, message: '请选择仓库!' }],
        orderType: [{ required: true, message: '请选择订单类型!' }],
        shPlace: [{ required: true, message: '请选择货物来源!' }],
        supplierCode: [{ required: true, message: '请选择供应商!' }],
        supplierName: [{ required: true, message: '请输入供应商名称!' }],
        tallyType: [{ required: false, message: '请选择理货维度!' }],
        //  cusNo: [
        //     { required: true, message: '请输入采购订单!'},
        //  ],
        //  platformCode: [
        //     { required: true, message: '请选择门区!'},
        //  ],
        isYuyue: [{ required: true, message: '请选择是否预约!' }],
        expectTime: [{ required: true, message: '请选择预计到货时间!' }],
        actTime: [{ required: true, message: '请选择实际到货时间!' }],
        //  driver: [
        //     { required: true, message: '请选择司机姓名!'},
        //  ],
        //  driverTel: [
        //     { required: true, message: '请输入司机电话!'},
        //  ],
        //  carNo: [
        //     { required: true, message: '请输入车牌号!'},
        //  ],
        isEmptyContainer: [{ required: true, message: '请选择是否盛具回空!' }],
        //  priority: [
        //     { required: true, message: '请选择优先级!'},
        //  ],
      },
      // 新增时子表默认添加几行空数据
      addDefaultRowNum: 1,
      refKeys: ['form','busiImInfo'],
      tableKeys: ['form','busiImInfo'],
      activeKey: 'form',
      // 入库详细表
      busiImInfoTable: {
        loading: false,
        dataSource: [],
        columns: [
          // {
          //   title: '收货计划单号',
          //   key: 'imNo',
          //   type: FormTypes.input,
          //   width:"200px",
          //   placeholder: '请输入${title}',
          //   defaultValue:'',
          // },
          // {
          //   title: '采购订单号',
          //   key: 'attr5',
          //   type: FormTypes.input,
          //   width:"200px",
          //   placeholder: '请输入${title}',
          //   defaultValue:'',
          // },
          {
            title: this.$t('物料件号'),
            key: 'materialCode',
            type: FormTypes.popup,
            popupCode: 'base_goods_join_supply',
            destFields: 'materialCode,materialName,unit,mianjianType',
            orgFields: 'materialCode,materialName,basic_unit,mianjian_type',
            width: '180px',
            placeholder: '请输入${title}',
            defaultValue: '',
          },
          // {
          //   title: this.$t('供应商代码'),
          //   key: 'supplierCode',
          //   type: FormTypes.sel_search,
          //   dictCode:"base_supply,supply_zh_name,supply_no",
          //   width:"180px",
          //   placeholder: '请选择${title}',
          //   defaultValue:'',
          // },
          {
            title: this.$t('物料名称'),
            key: 'materialName',
            type: FormTypes.input,
            width: '180px',
            placeholder: '请输入${title}',
            defaultValue: '',
            disabled: true,
          },
          {
            title: this.$t('生产批次'),
            key: 'batchNo',
            type: FormTypes.input,
            width: '180px',
            placeholder: '请输入${title}',
            defaultValue: '',
            validateRules: [{ required: true, message: '${title}不能为空' }],
          },
          {
            title: this.$t('生产日期'),
            key: 'productionTime',
            type: FormTypes.date,
            width: '180px',
            placeholder: '请输入${title}',
            defaultValue: '',
          },
          {
            title: this.$t('计划数量'),
            key: 'planNum',
            type: FormTypes.input,
            width: '180px',
            placeholder: '请输入${title}',
            defaultValue: '',
            validateRules: [{ required: true, message: '${title}不能为空' }],
          },
          {
            title: this.$t('来料类型'),
            key: 'imGoodsType',
            type: FormTypes.select,
            dictCode: 'im_Goods_Type',
            width: '180px',
            placeholder: '请选择${title}',
            defaultValue: 'lcj',
            validateRules: [{ required: true, message: '${title}不能为空' }],
          },
          {
            title: this.$t('每箱数量'),
            key: 'boxNum',
            type: FormTypes.input,
            width: '180px',
            placeholder: '请输入${title}',
            defaultValue: '',
          },
          {
            title: this.$t('每托数量'),
            key: 'stockNum',
            type: FormTypes.input,
            width: '180px',
            placeholder: '请输入${title}',
            defaultValue: '',
          },
          {
            title: this.$t('箱数'),
            key: 'boxCount',
            type: FormTypes.input,
            width: '180px',
            placeholder: '请输入${title}',
            defaultValue: '',
            validateRules: [{ required: false, message: '${title}不能为空' }],
          },
          {
            title: this.$t('托数'),
            key: 'stockCount',
            type: FormTypes.input,
            width: '180px',
            placeholder: '请输入${title}',
            defaultValue: '',
            validateRules: [{ required: false, message: '${title}不能为空' }],
          },
          {
            title: this.$t('物料单位'),
            key: 'unit',
            type: FormTypes.input,
            width: '180px',
            placeholder: '请输入${title}',
            defaultValue: '',
            disabled: true,
          },
          // {
          //   title: this.$t('实际数量'),
          //   key: 'actNum',
          //   type: FormTypes.input,
          //   width:"180px",
          //   placeholder: '请输入${title}',
          //   defaultValue:'',
          // },
          {
            title: this.$t('检验类型'),
            key: 'mianjianType',
            // type: FormTypes.input,
            type: FormTypes.select,
            dictCode: 'is_mianjian',
            width: '180px',
            placeholder: '请选择${title}',
            defaultValue: '',
          },
          {
            title: this.$t('备注'),
            key: 'remark',
            type: FormTypes.input,
            width: '180px',
            placeholder: '请输入${title}',
            defaultValue: '',
          },
          {
            title: this.$t('是否退货'),
            key: 'isReturn',
            type: FormTypes.select,
            dictCode: 'is_select',
            width: '180px',
            placeholder: '请选择${title}',
            defaultValue: '',
          },
          // {
          //   title: this.$t('是否盛具回空'),
          //   key: 'isEmptyContainer',
          //   type: FormTypes.select,
          //   dictCode:"is_select",
          //   width:"180px",
          //   placeholder: '请选择${title}',
          //   defaultValue:'',
          // },
        ],
      },
      url: {
        add: '/busi/busiIm/add',
        edit: '/busi/busiIm/edit',
        busiImInfo: {
          list: '/busi/busiIm/queryBusiImInfoByMainId',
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
    this.guidanceConfig = await loadGuidanceConfig('SRC_VIEWS_WMS_BUSI_MODULES_BUSIIMZJCFORM')
    
    // Keep original image loading logic
    getOperateList('src\views\wms\busi\modules\BusiImZjcForm.vue').then((res) => {
      this.imgUrl = res
    })
  },
  created() {
    console.log(this.$store.getters.authSql.supplyAuthSql, 'sql')
  },
  methods: {
    changeSuplyCode() {
      console.log('我变了')
    },

    addBefore() {
      ;(this.model = {
        priority: '0',
        shPlace: 'zjc',
      }),
        (this.busiImInfoTable.dataSource = [])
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
          supply_no1: " and supply_no = '" + this.model.supplierCode + "' ",
        }
        let params = { id: this.model.imNo }
        this.requestSubTableData(this.url.busiImInfo.list, params, this.busiImInfoTable)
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
        busiImInfoList: allValues.tablesValue[1].values,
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
    goodsNoChange(supplierCode) {
      this.param2 = {
        supply_no1: " and supply_no = '" + supplierCode + "' ",
      }
    },
    goodsChange(item) {
      console.log(item, '我变了')
    },
    popupCallback(value, row) {
      if (row.supplierCode) {
        this.goodsNoChange(row.supplierCode)
      }
      this.model = Object.assign(this.model, row)
    },
    // beforeUpload(file) {
    //   var fileType = file.type;
    //   if (fileType === 'image') {
    //     if (fileType.indexOf('image') < 0) {
    //       this.$message.warning('请上传图片');
    //       return false;
    //     }
    //   } else if (fileType === 'file') {
    //     if (fileType.indexOf('image') >= 0) {
    //       this.$message.warning('请上传文件');
    //       return false;
    //     }
    //   }
    //   return true
    // },
    // handleChange(info) {
    //   if (info.file.status === 'done') {
    //     if (info.file.response.success) {
    //       this.loadData()
    //       this.$message.success(`${info.file.name} 上传成功!`);
    //     } else {
    //       this.$message.error(`${info.file.response.message}`);
    //     }
    //   } else if (info.file.status === 'error') {
    //     this.$message.error(`${info.file.response.message}`);
    //   }
    // },
  },
}
</script>

<style scoped>
</style>