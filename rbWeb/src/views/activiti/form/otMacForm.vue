<template>
  <!--流程业务表单-->
  <div class="form-main">
    <a-card :body-style="{padding: '24px 32px'}" :bordered="false">
      <a-form @submit="handleSubmit" :form="form">

        <a-row>

          <a-col :span="span">
            <a-form-item
              :label="$t('任务单号')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol">
              <a-input :disabled="disabled" v-decorator="['taskNo']" name="taskNo" />
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item
              :label="$t('任务类型')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol">
              <a-input :disabled="disabled" v-decorator="['taskType']" name="taskType" />
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item
              :label="$t('子任务单号')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol">
              <a-input :disabled="disabled" v-decorator="['itemTaskNo']" name="itemTaskNo" />
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item
              :label="$t('子任务类型')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol">
              <a-input :disabled="disabled" v-decorator="['itemTaskType']" name="itemTaskType" />
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item
              :label="$t('关联单号')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol">
              <a-input :disabled="disabled" v-decorator="['linkNo']" name="linkNo" />
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item
              :label="$t('关联类型')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol">
              <a-input :disabled="disabled" v-decorator="['linkType']" name="linkType" />
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item
              :label="$t('关联行项目号')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol">
              <a-input :disabled="disabled" v-decorator="['linkLineItemNo']" name="linkLineItemNo" />
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item
              :label="$t('请求人')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol">
              <a-input :disabled="disabled" v-decorator="['reqUser']" name="reqUser" />
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item
              :label="$t('请求人名称')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol">
              <a-input :disabled="disabled" v-decorator="['reqUserName']" name="reqUserName" />
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item
              :label="$t('操作人')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol">
              <a-input :disabled="disabled" v-decorator="['operUser']" name="operUser" />
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item
              :label="$t('操作人名称')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol">
              <a-input :disabled="disabled" v-decorator="['operUserName']" name="operUserName" />
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item
              :label="$t('计划开始时间')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol">
              <a-input :disabled="disabled" v-decorator="['taskStartTime']" name="taskStartTime" />
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item
              :label="$t('计划结束时间')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol">
              <a-input :disabled="disabled" v-decorator="['taskEndTime']" name="taskEndTime" />
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item
              :label="$t('维修区编码')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol">
              <a-input :disabled="disabled" v-decorator="['rpAreaNo']" name="rpAreaNo" />
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item
              :label="$t('维修区名称')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol">
              <a-input :disabled="disabled" v-decorator="['rpAreaName']" name="rpAreaName" />
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item
              :label="$t('设备编码')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol">
              <a-input :disabled="disabled" v-decorator="['macNo']" name="macNo" />
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item
              :label="$t('设备名称')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol">
              <a-input :disabled="disabled" v-decorator="['macName']" name="macName" />
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item
              :label="$t('预计完成时长')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol">
              <a-input :disabled="disabled" v-decorator="['taskStdTime']" name="taskStdTime" />
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item
              :label="$t('故障原因编码')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol">
              <a-input :disabled="disabled" v-decorator="['macNgNo']" name="macNgNo" />
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item
              :label="$t('故障原因描述')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol">
              <a-input :disabled="disabled" v-decorator="['macNgDesc']" name="macNgDesc" />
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
              :label="$t('状态')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol">
              <a-input :disabled="disabled" v-decorator="['status']" name="status" />
            </a-form-item>
          </a-col>
        </a-row>
      </a-form>
      <!-- 子表单区域 -->
      <a-tabs v-model="activeKey" @change="handleChangeTabs">
        <a-tab-pane :tab="$t('维修处理信息')" :key="refKeys[0]" :forceRender="true">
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
  import pick from 'lodash.pick'
  import { FormTypes, getRefPromise, VALIDATE_NO_PASSED } from '@/utils/JEditableTableUtil'
  import { JEditableTableModelMixin } from '@/mixins/JEditableTableModelMixin'

  export default {
    name: 'OtMacForm',
    mixins: [JEditableTableModelMixin],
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
        url: {
          getForm: '/actBusiness/getForm',
          addApply: '/actBusiness/add',
          editForm: '/actBusiness/editForm',
          busiImInfo: {
            list: '/ot/otMacTask/queryOtMacTaskOperByMainId'
          }
        },
        // 新增时子表默认添加几行空数据
        addDefaultRowNum: 1,
        refKeys: ['otMacTaskOper'],
        tableKeys: ['otMacTaskOper'],
        activeKey: 'otMacTaskOper',
        // 维修处理表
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
              title: this.$t('项目类型'),
              key: 'itemTypeNo_dictText',
              type: FormTypes.input,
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
              title: this.$t('项目名称'),
              key: 'itemTypeName',
              type: FormTypes.input,
              width: '200px',
              placeholder: '请输入${title}',
              defaultValue: '',
              disabled: true
            },
            {
              title: this.$t('项目费用'),
              key: 'itemTypeCost',
              type: FormTypes.input,
              width: '200px',
              placeholder: '请输入${title}',
              defaultValue: '',
              disabled: true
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
              title: this.$t('任务单号'),
              key: 'taskNo',
              type: FormTypes.input,
              width: '200px',
              placeholder: '请输入${title}',
              defaultValue: ''
            }
          ]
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
      this.processData.tableName = 'ot_mac_task'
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
              this.form.setFieldsValue(pick(this.data, 'taskNo', 'taskType', 'itemTaskNo', 'itemTaskType', 'linkNo',
              'linkType', 'linkLineItemNo', 'reqUser', 'reqUserName', 'operUser', 'operUserName', 'taskStartTime',
              'taskEndTime', 'rpAreaNo', 'rpAreaName', 'macNo', 'macName', 'taskStdTime', 'macNgNo', 'macNgDesc',
              'remark', 'status'))
            })
            this.btndisabled = false
            // 加载子表数据
            if (this.data.id) {
              const params = { id: this.data.taskNo }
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
