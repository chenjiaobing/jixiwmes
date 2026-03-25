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
              :label="$t('关联单号')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol">
              <a-input :disabled="disabled" v-decorator="['linkNo']" name="linkNo" />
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
              :label="$t('单位')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol">
              <a-input :disabled="disabled" v-decorator="['unit']" name="unit" />
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item
              :label="$t('生产日期')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol">
              <a-input :disabled="disabled" v-decorator="['imBatchNo']" name="imBatchNo" />
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item
              :label="$t('不合格数量')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol">
              <a-input :disabled="disabled" v-decorator="['ngNum']" name="ngNum" />
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item
              :label="$t('需回收数量')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol">
              <a-input :disabled="disabled" v-decorator="['returnSum']" name="returnSum" />
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item
              :label="$t('责任单位编码')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol">
              <a-input :disabled="disabled" v-decorator="['relDepNo']" name="relDepNo" />
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item
              :label="$t('责任单位名称')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol">
              <a-input :disabled="disabled" v-decorator="['relDepName']" name="relDepName" />
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item
              :label="$t('不良原因编码')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol">
              <a-input :disabled="disabled" v-decorator="['ngNo']" name="ngNo" />
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item
              :label="$t('不良原因名称')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol">
              <a-input :disabled="disabled" v-decorator="['ngDesc']" name="ngDesc" />
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item
              :label="$t('处理建议编码')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol">
              <a-input :disabled="disabled" v-decorator="['operNo']" name="operNo" />
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item
              :label="$t('处理建议名称')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol">
              <a-input :disabled="disabled" v-decorator="['operDesc']" name="operDesc" />
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item
              :label="$t('不合格描述')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol">
              <a-input :disabled="disabled" v-decorator="['ngOperDesc']" name="ngOperDesc" />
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
          <a-col :span="span">
            <a-form-item
              :label="$t('确认收货数量')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol">
              <a-input :disabled="disabled" v-decorator="['completeNum']" name="completeNum" />
            </a-form-item>
          </a-col>
        </a-row>

        <a-form-item
          v-if="disabled"
          :wrapperCol="{ span: 24 }"
          style="text-align: center"
        >
          <a-button type="primary" @click="handleSubmit">{{ $t('保存') }}</a-button>
          <!-- <a-button style="margin-left: 8px" :disabled="disabled" @click="close">{{$t('取消')}}</a-button> :disabled="disabled||btndisabled" -->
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
    name: 'LyForm',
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
        btndisabled: false
      }
    },
    created() {
      console.log('流程数据', this.processData)
      console.log('流程数据', this.isNew)
      this.processData.tableName = 'ot_ly_task'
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
              this.form.setFieldsValue(pick(this.data, 'taskNo', 'taskType', 'linkNo',
              'goodsNo', 'goodsName', 'unit', 'imBatchNo', 'ngNum', 'returnSum',
              'relDepNo', 'relDepName', 'ngNo', 'ngDesc', 'operNo', 'operDesc',
              'ngOperDesc', 'status', 'completeNum'))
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

            if (!formData.unnormalNum) {
                formData.unnormalNum = 0
            }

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
