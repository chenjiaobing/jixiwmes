<template>
  <a-spin :spinning="confirmLoading">
    <j-form-container :disabled="formDisabled">
      <template v-slot:detail>
<a-form-model ref="form" :model="model" :rules="validatorRules" >
        <a-row>
          <a-col :xs="24" :sm="12">
            <a-form-model-item :label="$t('类型')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="type">
              <j-dict-select-tag v-model="model.type" dictCode="container_type" :placeholder="$t('请选择类型')" />
            </a-form-model-item>
          </a-col>
          <a-col :xs="24" :sm="12">
            <a-form-model-item :label="$t('客户类型')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="custType">
              <j-dict-select-tag
                v-model="model.custType"
                dictCode="client_property"
                :placeholder="$t('请选择客户类型')"
              />
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item label="客户编码" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="custNo">
              <a-input v-model="model.custNo" :placeholder="$t('请输入客户编码')"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item label="制单人" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="creator">
              <a-input v-model="model.creator" :placeholder="$t('请输入制单人')"></a-input>
            </a-form-model-item> </a-col
          ><a-col :span="12">
            <a-form-model-item label="审核人" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="auditor">
              <a-input v-model="model.auditor" :placeholder="$t('请输入审核人')"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :xs="24" :sm="12">
            <a-form-model-item
              :label="$t('盛具类型')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="containerType"
            >
              <j-dict-select-tag
                v-model="model.containerType"
                dictCode="container_lb"
                :placeholder="$t('请选择盛具类型')"
              />
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item label="盛具编码	" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="containerNo">
              <a-input v-model="model.containerNo" :placeholder="$t('请输入盛具编码	')"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item label="数量" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="capacity">
              <a-input-number v-model="model.num" :placeholder="$t('请输入数量')"></a-input-number>
            </a-form-model-item>
          </a-col>
          <a-col :xs="24" :sm="12">
            <a-form-model-item
              :label="$t('	盛具状态')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="containerStatus"
            >
              <j-dict-select-tag
                v-model="model.containerStatus"
                dictCode="container_status"
                :placeholder="$t('请选择盛具状态')"
              />
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('是否启用')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="status">
              <j-dict-select-tag
                type="radio"
                v-model="model.status"
                dictCode="is_select"
                :placeholder="$t('请选择是否启用')"
              />
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('备注')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="remark">
              <a-textarea v-model="model.remark" rows="3" :placeholder="$t('备注')" />
            </a-form-model-item>
          </a-col>
        </a-row>
      </a-form-model>
</template>
    </j-form-container>
  </a-spin>
</template>

<script>
import { httpActions, getActions } from '@/api/addManage'
import { validateDuplicateValue } from '@/utils/util'

export default {
  name: 'BusiVehiclContaForm',
  components: {},
  props: {
    //表单禁用
    disabled: {
      type: Boolean,
      default: false,
      required: false,
    },
  },
  data() {
    return {
      model: {},
      labelCol: {
        xs: { span: 24 },
        sm: { span: 5 },
      },
      wrapperCol: {
        xs: { span: 24 },
        sm: { span: 16 },
      },
      confirmLoading: false,
      validatorRules: {
        unnormalNo: [
          { required: true, message: '请输入异常编号!' },
          {
            validator: (rule, value, callback) =>
              validateDuplicateValue('base_unnormal', 'unnormal_no', value, this.model.id, callback),
          },
        ],
        unnormalName: [{ required: true, message: '请输入异常名称!' }],
        taskType: [{ required: true, message: '请输入任务类型不能为空!' }],
      },
      url: {
        add: '/components/base-container-record/save',
        edit: '/components/base-container-record/updateById',
        queryById: '/components/base-container-record/selectById',
      },
    }
  },
  computed: {
    formDisabled() {
      return this.disabled
    },
  },
  created() {
    //备份model原始值
    this.modelDefault = JSON.parse(JSON.stringify(this.model))
  },
  methods: {
    add() {
      this.edit(this.modelDefault)
    },
    edit(record) {
      this.model = Object.assign({}, record)
      this.visible = true
    },
    submitForm() {
      const that = this
      // 触发表单验证
      this.$refs.form.validate((valid) => {
        if (valid) {
          that.confirmLoading = true
          let httpurl = ''
          let method = ''
          if (!this.model.id) {
            const createBy = JSON.parse(localStorage.getItem('pro__Login_Userinfo'))
            this.model.workNo = createBy.value.workNo
            httpurl += this.url.add
            method = 'post'
          } else {
            httpurl += this.url.edit
            method = 'put'
          }
          httpActions(httpurl, this.model, method)
            .then((res) => {
              if (res.code === 200) {
                that.$message.success(res.message)
                that.$emit('ok')
              } else {
                that.$message.warning(res.message)
              }
            })
            .finally(() => {
              that.confirmLoading = false
            })
        }
      })
    },
    popupCallback(value, row) {
      if (row.storeType) {
        this.materialCodeChange(row.storeType)
      }
      this.model = Object.assign(this.model, row)
    },
  },
}
</script>

