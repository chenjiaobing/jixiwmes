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
              :label="$t('行项目号')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol">
              <a-input :disabled="disabled" v-decorator="['lineItemNo']" name="lineItemNo" />
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item
              :label="$t('关联单号名称')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol">
              <a-input :disabled="disabled" v-decorator="['linkName']" name="linkName" />
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item
              :label="$t('源类型')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol">
              <a-input :disabled="disabled" v-decorator="['sourceType']" name="sourceType" />
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item
              :label="$t('源仓位')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol">
              <a-input :disabled="disabled" v-decorator="['sourceStorage']" name="sourceStorage" />
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item
              :label="$t('目标类型')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol">

              <j-dict-select-tag v-model="model.tarType" dictCode="conf_stor_type,stor_type_name,stor_type_no" :placeholder="$t('请选择')" :disabled="formDisabled" />

            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item
              :label="$t('目标仓位')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol">
              <a-input :disabled="disabled" v-decorator="['tarStorage']" name="tarStorage" />
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item
              :label="$t('任务数量')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol">
              <a-input :disabled="disabled" v-decorator="['taskNum']" name="taskNum" />
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item
              :label="$t('任务单位')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol">
              <a-input :disabled="disabled" v-decorator="['taskUnit']" name="taskUnit" />
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item
              :label="$t('已完成数量')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol">
              <a-input :disabled="disabled" v-decorator="['completeNum']" name="completeNum" />
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item
              :label="$t('单位是否转换')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol">
              <a-input :disabled="disabled" v-decorator="['isChange']" name="isChange" />
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item
              :label="$t('班次')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol">
              <a-input :disabled="disabled" v-decorator="['workClass']" name="workClass" />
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
              :label="$t('请求时间')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol">
              <a-input :disabled="disabled" v-decorator="['reqTime']" name="reqTime" />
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
              :label="$t('最后操作时间')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol">
              <a-input :disabled="disabled" v-decorator="['operTime']" name="operTime" />
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item
              :label="$t('标准工时(分)')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol">
              <a-input :disabled="disabled" v-decorator="['standardHour']" name="standardHour" />
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item
              :label="$t('处理时限（分）')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol">
              <a-input :disabled="disabled" v-decorator="['limitHour']" name="limitHour" />
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item
              :label="$t('任务优先级')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol">
              <a-input :disabled="disabled" v-decorator="['priority']" name="priority" />
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item
              :label="$t('审核人')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol">
              <a-input :disabled="disabled" v-decorator="['approUser']" name="approUser" />
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item
              :label="$t('最后审核时间')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol">
              <a-input :disabled="disabled" v-decorator="['approTime']" name="approTime" />
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item
              :label="$t('处理状态')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol">
              <a-input :disabled="disabled" v-decorator="['dealStatus']" name="dealStatus" />
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item
              :label="$t('是否异常单')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol">
              <a-input :disabled="disabled" v-decorator="['isUnnormal']" name="isUnnormal" />
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item
              :label="$t('生产批次')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol">
              <a-input :disabled="disabled" v-decorator="['produceBatchNo']" name="produceBatchNo" />
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item
              :label="$t('收货批次')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol">
              <a-input :disabled="disabled" v-decorator="['imBatchNo']" name="imBatchNo" />
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item
              :label="$t('附件ID')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol">
              <a-input :disabled="disabled" v-decorator="['fileId']" name="fileId" />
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
              :label="$t('任务状态')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol">
              <a-input :disabled="disabled" v-decorator="['taskStatus']" name="taskStatus" />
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
              :label="$t('载具码')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol">
              <a-input :disabled="disabled" v-decorator="['stackNo']" name="stackNo" />
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item
              :label="$t('是否越库')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol">
              <a-input :disabled="disabled" v-decorator="['isYueku']" name="isYueku" />
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item
              :label="$t('物料件号')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol">
              <a-input :disabled="disabled" v-decorator="['goodsNo']" name="goodsNo" />
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item
              :label="$t('物料名称')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol">
              <a-input :disabled="disabled" v-decorator="['goodsName']" name="goodsName" />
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
              :label="$t('复核数量')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol">
              <a-input :disabled="disabled" v-decorator="['confirmNum']" name="confirmNum" />
            </a-form-item>
          </a-col>
        </a-row>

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
      </a-form>
    </a-card>
  </div>
</template>

<script>
  import pick from 'lodash.pick'

  export default {
    name: 'BusipandianForm',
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
          editForm: '/actBusiness/editForm'
        },
        description: '流程表单demo，按例开发表单。需在 activitiMixin.js 中加入写好的表单',
        // form
        form: this.$form.createForm(this),
        /* 表单回显数据 */
        data: {},
        btndisabled: false,
        formDisabled: true,
        model: {}
      }
    },
    created() {
      console.log('流程数据', this.processData)
      this.processData.tableName = 'busi_task_pandian'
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
              this.form.setFieldsValue(pick(this.data, 'taskNo', 'taskType', 'lineItemNo', 'linkName', 'sourceType',
              'sourceStorage', 'tarType', 'tarStorage', 'taskNum', 'taskUnit', 'completeNum', 'isChange', 'workClass',
              'reqUser', 'reqTime', 'operUser', 'operTime', 'standardHour', 'limitHour', 'priority', 'approUser',
              'approTime', 'dealStatus', 'isUnnormal', 'produceBatchNo', 'imBatchNo', 'fileId', 'remark',
              'taskStatus', 'linkNo', 'linkType', 'linkLineItemNo', 'stackNo', 'isYueku', 'goodsNo',
              'goodsName', 'whNo', 'suplyCode', 'suplyName', 'confirmNum'))
            })
            this.btndisabled = false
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
