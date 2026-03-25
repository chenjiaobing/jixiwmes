<template>
  <!--流程业务表单-->
  <div class="form-main">
    <a-card :body-style="{padding: '24px 32px'}" :bordered="false">
      <a-form @submit="handleSubmit" :form="form">

        <a-row>
          <a-col :span="span">
            <a-form-item
              :label="$t('收货计划单号')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol">
              <a-input :disabled="disabled" v-decorator="['imNo']" name="imNo" />
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item
              :label="$t('订单类型')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol">
              <a-input :disabled="disabled" v-decorator="['orderType']" name="orderType" />
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item
              :label="$t('供应商代码')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol">
              <a-input :disabled="disabled" v-decorator="['suplyCode']" name="suplyCode" />
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item
              :label="$t('供应商名称')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol">
              <a-input :disabled="disabled" v-decorator="['suplyName']" name="suplyName" />
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item
              :label="$t('客户单号')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol">
              <a-input :disabled="disabled" v-decorator="['cusNo']" name="cusNo" />
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item
              :label="$t('月台编码')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol">
              <a-input :disabled="disabled" v-decorator="['platformCode']" name="platformCode" />
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item
              :label="$t('是否预约')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol">
              <a-input :disabled="disabled" v-decorator="['isYuyue']" name="isYuyue" />
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item
              :label="$t('预计到货时间')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol">
              <a-input :disabled="disabled" v-decorator="['expectTime']" name="expectTime" />
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item
              :label="$t('实际到货时间')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol">
              <a-input :disabled="disabled" v-decorator="['actTime']" name="actTime" />
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item
              :label="$t('司机')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol">
              <a-input :disabled="disabled" v-decorator="['driver']" name="driver" />
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item
              :label="$t('司机电话')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol">
              <a-input :disabled="disabled" v-decorator="['driverTel']" name="driverTel" />
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item
              :label="$t('车号')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol">
              <a-input :disabled="disabled" v-decorator="['carNo']" name="carNo" />
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item
              :label="$t('备注')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol">
              <a-input :disabled="disabled" v-decorator="['remark']" name="remark" />
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item
              :label="$t('是否盛具回空')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol">
              <a-input :disabled="disabled" v-decorator="['isEmptyContainer']" name="isEmptyContainer" />
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item
              :label="$t('优先级')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol">
              <a-input :disabled="disabled" v-decorator="['priority']" name="priority" />
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item
              :label="$t('仓库代码')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol">
              <a-input :disabled="disabled" v-decorator="['whNo']" name="whNo" />
            </a-form-item>
          </a-col>
        </a-row>
      </a-form>
      <!-- 子表单区域 -->
      <a-tabs v-model="activeKey" @change="handleChangeTabs">
        <a-tab-pane :tab="$t('入库详细表')" :key="refKeys[0]" :forceRender="true">
          <j-editable-table
            :ref="refKeys[0]"
            :loading="busiImInfoTable.loading"
            :columns="busiImInfoTable.columns"
            :dataSource="busiImInfoTable.dataSource"
            :maxHeight="300"
            :disabled="true"
            :rowNumber="true"
            :rowSelection="true"
            :actionButton="true"/>
        </a-tab-pane>
      </a-tabs>

      <a-form-item
        v-if="!disabled"
        :wrapperCol="{ span: 24 }"
        style="text-align: center"
      >
        <a-button type="primary" :disabled="disabled||btndisabled" @click="handleSubmit">{{ $t('保存') }}</a-button>
        <a-button style="margin-left: 8px" :disabled="disabled" @click="close">{{ $t('取消') }}</a-button>
      </a-form-item>
      <a-form-item
        v-if="task"
        :wrapperCol="{ span: 24 }"
        style="text-align: center"
      >
        <a-button type="primary" @click="passTask">{{ $t('通过') }}</a-button>
        <a-button style="margin-left: 8px" @click="backTask">{{ $t('驳回') }}</a-button>
      </a-form-item>
    </a-card>
  </div>
</template>

<script>
  import { FormTypes, getRefPromise, VALIDATE_NO_PASSED } from '@/utils/JEditableTableUtil'
  import { JEditableTableModelMixin } from '@/mixins/JEditableTableModelMixin'
  import pick from 'lodash.pick'

  export default {
    name: 'ImForm',
    mixins: [JEditableTableModelMixin],
    components: {
    },
    props: {
      /* 全局禁用，可表示查看 */
      disabled: {
        type: Boolean,
        default: false,
        required: false
      },
      /* 流程数据 */
      processData: {
        type: Object,
        default: () => { return {} },
        required: false
      },
      /* 是否新增 */
      isNew: { type: Boolean, default: false, required: false },
      /* 是否处理流程 */
      task: { type: Boolean, default: false, required: false }
    },
    data () {
      return {
        span: 8,
        labelCol: { lg: { span: 6 }, sm: { span: 6 } },
        wrapperCol: { lg: { span: 10 }, sm: { span: 10 } },
        // 新增时子表默认添加几行空数据
        addDefaultRowNum: 1,
        refKeys: ['busiImInfo'],
        tableKeys: ['busiImInfo'],
        activeKey: 'busiImInfo',
        // 入库详细表
        busiImInfoTable: {
          loading: false,
          dataSource: [],
          columns: [
            // {
            //   title: this.$t('收货计划单号'),
            //   key: 'imNo',
            //   type: FormTypes.input,
            //   width:"200px",
            //   placeholder: '请输入${title}',
            //   defaultValue:'',
            // },
            {
              title: this.$t('物料件号'),
              key: 'goodsNo',
              type: FormTypes.popup,
              popupCode: 'base_goods_join_supply',
              destFields: 'goodsNo,goodsName,unit,mianjianType',
              orgFields: 'goods_no,goods_name,basic_unit,mianjian_type',
              width: '200px',
              placeholder: '请输入${title}',
              defaultValue: ''
            },
            // {
            //   title: this.$t('供应商代码'),
            //   key: 'suplyCode',
            //   type: FormTypes.sel_search,
            //   dictCode:"base_supply,supply_zh_name,supply_no",
            //   width:"200px",
            //   placeholder: '请选择${title}',
            //   defaultValue:'',
            // },
            {
              title: this.$t('物料名称'),
              key: 'goodsName',
              type: FormTypes.input,
              width: '200px',
              placeholder: '请输入${title}',
              defaultValue: '',
              disabled: true
            },
            {
              title: this.$t('物料单位'),
              key: 'unit',
              type: FormTypes.input,
              width: '200px',
              placeholder: '请输入${title}',
              defaultValue: '',
              disabled: true
            },
            {
              title: this.$t('计划数量'),
              key: 'planNum',
              type: FormTypes.input,
              width: '200px',
              placeholder: '请输入${title}',
              defaultValue: ''
            },
            {
              title: this.$t('已收数量'),
              key: 'ysNum',
              type: FormTypes.input,
              width: '200px',
              placeholder: '请输入${title}',
              defaultValue: ''
            },
            {
              title: this.$t('未收数量'),
              key: 'wsNum',
              type: FormTypes.input,
              width: '200px',
              placeholder: '请输入${title}',
              defaultValue: ''
            },
            {
              title: this.$t('来料类型'),
              key: 'imGoodsType',
              type: FormTypes.select,
              dictCode: 'im_Goods_Type',
              width: '200px',
              placeholder: '请输入${title}',
              defaultValue: ''
            },
            {
              title: this.$t('每箱数量'),
              key: 'boxNum',
              type: FormTypes.input,
              width: '200px',
              placeholder: '请输入${title}',
              defaultValue: ''
            },
            // {
            //   title: this.$t('实际数量'),
            //   key: 'actNum',
            //   type: FormTypes.input,
            //   width:"200px",
            //   placeholder: '请输入${title}',
            //   defaultValue:'',
            // },
            {
              title: this.$t('检验类型'),
              key: 'mianjianType',
              type: FormTypes.input,
              width: '200px',
              placeholder: '请输入${title}',
              defaultValue: ''
            },
            {
              title: this.$t('备注'),
              key: 'remark',
              type: FormTypes.input,
              width: '200px',
              placeholder: '请输入${title}',
              defaultValue: ''
            },
            {
              title: this.$t('生产批次'),
              key: 'batchNo',
              type: FormTypes.input,
              width: '200px',
              placeholder: '请输入${title}',
              defaultValue: '',
              validateRules: [{ required: true, message: '${title}不能为空' }]
            },
            {
              title: this.$t('是否退货'),
              key: 'isReturn',
              type: FormTypes.select,
              dictCode: 'is_select',
              width: '200px',
              placeholder: '请选择${title}',
              defaultValue: ''
            }
            // {
            //   title: this.$t('行项目号'),
            //   key: 'lineItemNo',
            //   type: FormTypes.input,
            //   width:"200px",
            //   placeholder: '请输入${title}',
            //   defaultValue:'',
            // },
          ]
        },
        url: {
          getForm: '/actBusiness/getForm',
          addApply: '/actBusiness/add',
          editForm: '/actBusiness/editForm',
          busiImInfo: {
            list: '/busi/busiIm/queryBusiImInfoByMainId'
          }
        },
        description: '流程表单demo，按例开发表单。需在 activitiMixin.js 中加入写好的表单',
        // form
        form: this.$form.createForm(this),
        /* 表单回显数据 */
        data: {},
        btndisabled: false
      }
    },
    created() {
      console.log('流程数据', this.processData)
      this.processData.tableName = 'busi_im'
      if (!this.isNew) {
        this.init()
      }
    },
    methods: {
      /* 回显数据 */
      init() {
        this.btndisabled = true
        const r = this.processData
        this.getAction(this.url.getForm, {
          tableId: r.tableId,
          tableName: r.tableName
        }).then((res) => {
          if (res.success) {
            const formData = res.result
            formData.tableName = r.tableName
            this.data = formData
            console.log('表单回显数据', this.data)
            this.$nextTick(() => {
              this.form.setFieldsValue(pick(this.data, 'imNo', 'orderType', 'suplyCode', 'suplyName', 'cusNo',
              'platformCode', 'isYuyue', 'expectTime', 'actTime', 'driver', 'driverTel', 'carNo', 'remark',
              'isEmptyContainer', 'priority', 'whNo', 'needTime', 'fileId'
              ))
            })
            this.btndisabled = false

            // 加载子表数据
            if (this.data.id) {
              const params = { id: this.data.imNo }
              this.requestSubTableData(this.url.busiImInfo.list, params, this.busiImInfoTable)
            }
          } else {
            this.$message.error(res.message)
          }
        })
      },
      // handler
      handleSubmit (e) {
        e.preventDefault()
        this.form.validateFields((err, values) => {
          if (!err) {
            const formData = Object.assign(this.data || {}, values)
            formData.procDefId = this.processData.id
            formData.procDeTitle = this.processData.name
            if (!formData.tableName)formData.tableName = this.processData.businessTable
            formData.filedNames = _.keys(values).join(',')
            console.log('formData', values)

            let url = this.url.addApply
            if (!this.isNew) {
              url = this.url.editForm
            }
            this.btndisabled = true
            this.postFormAction(url, formData).then((res) => {
              if (res.success) {
                this.$message.success('保存成功！')
                // todo 将表单的数据传给父组件
                this.$emit('afterSubmit', formData)
              } else {
                this.$message.error(res.message)
              }
            }).finally(() => {
              this.btndisabled = false
            })
          }
        })
      },
      close() {
        // todo 关闭后的回调
        this.$emit('close')
      },
      /* 通过审批 */
      passTask() {
        this.$emit('passTask')
      },
      /* 驳回审批 */
      backTask() {
        this.$emit('backTask')
      }
    }
  }
</script>
<style lang="less">
  .form-main{
  }
</style>
