<template>
  <j-modal
    :maskClosable="false"
    :title="title"
    :width="width"
    :visible="visible"
    :confirmLoading="confirmLoading"
    switchFullscreen
    @ok="handleOk"
    @cancel="handleCancel"
    :cancelText="$t('关闭')"
  >
    <a-spin :spinning="confirmLoading">
      <a-form-model ref="form" :model="model" :rules="validatorRules">
        <a-row>
          <a-col :span="24">
            <a-form-model-item
              :label="$t('设备编号')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="macNo"
            >
              <a-input v-model="model.macNo" :placeholder="$t('请输入设备编号')"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item
              :label="$t('点检项目编号')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="checkItemNo"
            >
              <a-input v-model="model.checkItemNo" :placeholder="$t('请输入点检项目编号')"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item
              :label="$t('点检项目')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="checkItem"
            >
              <a-input v-model="model.checkItem" :placeholder="$t('请输入点检项目')"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item
              :label="$t('正常/不正常')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="isNormal"
            >
              <a-input v-model="model.isNormal" :placeholder="$t('请输入正常/不正常')"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item
              :label="$t('附件')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="checkId"
            >
              <j-upload v-model="model.checkId"></j-upload>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item
              :label="$t('描述')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="descrip"
            >
              <a-input v-model="model.descrip" :placeholder="$t('请输入描述')"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item
              :label="$t('是否删除')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="isDel"
            >
              <a-input-number v-model="model.isDel" :placeholder="$t('请输入是否删除')" style="width: 100%" />
            </a-form-model-item>
          </a-col>
        </a-row>
      </a-form-model>
    </a-spin>
  </j-modal>
</template>

<script>
import { httpAction } from '@/api/manage'
import { validateDuplicateValue } from '@/utils/util'

export default {
  name: 'OtInspRecordSonModal',
  components: {},
  props: {
    mainId: {
      type: String,
      required: false,
      default: ''
    }
  },
  data() {
    return {
      title: '操作',
      width: 780,
      visible: false,
      model: {},
      labelCol: {
        xs: { span: 24 },
        sm: { span: 5 }
      },
      wrapperCol: {
        xs: { span: 24 },
        sm: { span: 16 }
      },

      confirmLoading: false,
      validatorRules: {
        checkItemNo: [{ required: true, message: '请输入点检项目编号!' }],
        checkItem: [{ required: true, message: '请输入点检项目!' }],
        isNormal: [{ required: true, message: '请输入正常/不正常!' }]
      },
      url: {
        add: '/ot/otInspRecord/addOtInspRecordSon',
        edit: '/ot/otInspRecord/editOtInspRecordSon'
      }
    }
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
    close() {
      this.$emit('close')
      this.visible = false
      this.$refs.form.clearValidate()
    },
    handleOk() {
      const that = this
      // 触发表单验证
      this.$refs.form.validate(valid => {
        if (valid) {
          that.confirmLoading = true
          let httpurl = ''
          let method = ''
          if (!this.model.id) {
            httpurl += this.url.add
            method = 'post'
          } else {
            httpurl += this.url.edit
            method = 'put'
          }
          this.model['macNo'] = this.mainId
          httpAction(httpurl, this.model, method)
            .then(res => {
              if (res.success) {
                that.$message.success(res.message)
                that.$emit('ok')
              } else {
                that.$message.warning(res.message)
              }
            })
            .finally(() => {
              that.confirmLoading = false
              that.close()
            })
        } else {
          return false
        }
      })
    },
    handleCancel() {
      this.close()
    }
  }
}
</script>

