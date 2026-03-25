<template>
  <!--流程业务表单-->
  <div class="form-main">
    <a-card :body-style="{padding: '24px 32px'}" :bordered="false">
      <a-form @submit="handleSubmit" :form="form">

        <a-row>

          <a-col :span="span">
            <a-form-item
              :label="$t('合同编号')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol">
              <a-input :disabled="disabled" v-decorator="['contNo']" name="contNo" />
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item
              :label="$t('合同名称')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol">
              <a-input :disabled="disabled" v-decorator="['contName']" name="contName" />
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item
              :label="$t('合同类型')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol">
              <a-input :disabled="disabled" v-decorator="['contType']" name="contType" />
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item
              :label="$t('关联对象类型')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol">
              <a-input :disabled="disabled" v-decorator="['contRelType']" name="contRelType" />
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item
              :label="$t('对象编号')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol">
              <a-input :disabled="disabled" v-decorator="['contRelNo']" name="contRelNo" />
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item
              :label="$t('对象名称')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol">
              <a-input :disabled="disabled" v-decorator="['contRelName']" name="contRelName" />
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item
              :label="$t('联系方式')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol">
              <a-input :disabled="disabled" v-decorator="['contLxfs']" name="contLxfs" />
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item
              :label="$t('合同到期日')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol">
              <a-input :disabled="disabled" v-decorator="['contDualdate']" name="contDualdate" />
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item
              :label="$t('附件')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol">
              <j-upload v-decorator="['contAtta']" name="contAtta" :disabled="true"></j-upload>
              <!-- <a-input :disabled="disabled"   /> -->
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item
              :label="$t('预警规则')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol">
              <a-input :disabled="disabled" v-decorator="['contRuleNo']" name="contRuleNo" />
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
    name: 'ContractForm',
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
      this.processData.tableName = 'cont_main'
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
              this.form.setFieldsValue(pick(this.data, 'contNo', 'contName', 'contType',
              'contRelType', 'contRelNo', 'contRelName', 'contLxfs', 'contDualdate', 'contAtta',
              'contRuleNo', 'status'))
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
