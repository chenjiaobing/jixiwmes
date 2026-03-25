<template>
  <!--流程业务表单-->
  <div class="form-main">
    <a-card :body-style="{padding: '24px 32px'}" :bordered="false">
      <a-form @submit="handleSubmit" :form="form">

        <a-row>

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
              :label="$t('是否虚拟件')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol">
              <a-input :disabled="disabled" v-decorator="['isXuni']" name="isXuni" />
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item
              :label="$t('库位编码')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol">
              <a-input :disabled="disabled" v-decorator="['storageCode']" name="storageCode" />
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item
              :label="$t('库存数量')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol">
              <a-input :disabled="disabled" v-decorator="['stockNum']" name="stockNum" />
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item
              :label="$t('可用数量')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol">
              <a-input :disabled="disabled" v-decorator="['useableNum']" name="useableNum" />
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item
              :label="$t('冻结状态')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol">
              <a-input :disabled="disabled" v-decorator="['freezeStatus']" name="freezeStatus" />
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item
              :label="$t('收货批次')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol">
              <a-input :disabled="disabled" v-decorator="['useType']" name="useType" />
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
              :label="$t('单位')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol">
              <a-input :disabled="disabled" v-decorator="['unit']" name="unit" />
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item
              :label="$t('库存类型')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol">
              <a-input :disabled="disabled" v-decorator="['storageType']" name="storageType" />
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
              :label="$t('冻结类型')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol">
              <a-input :disabled="disabled" v-decorator="['freezeType']" name="freezeType" />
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
              :label="$t('冻结时间')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol">
              <a-input :disabled="disabled" v-decorator="['freezeTime']" name="freezeTime" />
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item
              :label="$t('冻结人')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol">
              <a-input :disabled="disabled" v-decorator="['freezeUser']" name="freezeUser" />
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item
              :label="$t('解冻时间')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol">
              <a-input :disabled="disabled" v-decorator="['jdTime']" name="jdTime" />
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item
              :label="$t('解冻人')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol">
              <a-input :disabled="disabled" v-decorator="['jdUser']" name="jdUser" />
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item
              :label="$t('解冻原因')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol">
              <a-input :disabled="disabled" v-decorator="['jdDesc']" name="jdDesc" />
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item
              :label="$t('解冻备注')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol">
              <a-input :disabled="disabled" v-decorator="['jdRemark']" name="jdRemark" />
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
              :label="$t('存储类型代码')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol">
              <a-input :disabled="disabled" v-decorator="['storTypeNo']" name="storTypeNo" />
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item
              :label="$t('存储类型名称')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol">
              <a-input :disabled="disabled" v-decorator="['storTypeName']" name="storTypeName" />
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
    name: 'StockFreezeForm',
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
      this.processData.tableName = 'busi_stock_freeze'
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
              this.form.setFieldsValue(pick(this.data, 'goodsNo', 'goodsName', 'isXuni', 'storageCode', 'stockNum',
              'useableNum', 'freezeStatus', 'useType', 'produceBatchNo', 'unit', 'storageType', 'stackNo', 'freezeType',
              'remark', 'freezeTime', 'freezeUser', 'jdTime', 'jdUser', 'jdDesc', 'jdRemark', 'suplyCode',
              'suplyName', 'storTypeNo', 'storTypeName'))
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
