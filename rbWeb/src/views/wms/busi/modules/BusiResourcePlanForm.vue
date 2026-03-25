<template>
  <a-spin :spinning="confirmLoading">
    <j-form-container :disabled="formDisabled">
      <a-form-model ref="form" :model="model" :rules="validatorRules" slot="detail">
        <a-row>
          <!-- <a-col :span="12">
            <a-form-model-item :label="$t('资源类型')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="resourceType">
              <j-dict-select-tag type="list" v-model="model.resourceType" dictCode="resource_type" :placeholder="$t('请选择资源类型')" />
            </a-form-model-item>
          </a-col> -->
          <a-col :span="12">
            <a-form-model-item :label="$t('计划时间')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="beginTime">
              <j-date
                :placeholder="$t('请选择计划时间')"
                v-model="model.beginTime"
                style="width: 100%"
                :show-time="false"
                date-format="YYYY-MM-DD HH:mm:ss"/>
            </a-form-model-item>
          </a-col>
          <!-- <a-col :span="12">
            <a-form-model-item :label="$t('计划结束时间')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="endTime">
              <j-date :placeholder="$t('请选择计划结束时间')" v-model="model.endTime"  style="width: 100%" />
            </a-form-model-item>
          </a-col> -->
          <a-col :span="12">
            <a-form-model-item :label="$t('计划使用数量')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="planNum">
              <a-input-number v-model="model.planNum" :placeholder="$t('请输入计划使用数量')" style="width: 100%" />
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('状态')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="status">
              <!-- <a-input v-model="model.status" :placeholder="$t('请输入状态')"  ></a-input> -->
              <j-dict-select-tag type="list" v-model="model.status" dictCode="resource_status" :placeholder="$t('请选择状态')" />
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('关联单号')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="linkNo">
              <a-input v-model="model.linkNo" :placeholder="$t('请输入关联单号')" ></a-input>
            </a-form-model-item>
          </a-col>
          <!-- <a-col :span="12"> -->
          <!-- <a-form-model-item :label="$t('关联类型')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="linkType"> -->
          <!-- <a-input v-model="model.linkType" :placeholder="$t('请输入关联类型')"  ></a-input> -->
          <!-- <j-dict-select-tag type="list" v-model="model.linkType" dictCode="link_type" :placeholder="$t('请选择关联类型')" />
            </a-form-model-item>
          </a-col> -->
          <a-col :span="12">
            <a-form-model-item :label="$t('关联行项目号')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="linkLineItemNo">
              <a-input v-model="model.linkLineItemNo" :placeholder="$t('请输入关联行项目号')" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('创建人')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="createBy">
              <a-input v-model="model.createBy" :placeholder="$t('请输入创建人')" style="width: 100%" />
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('创建日期')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="createTime">
              <j-date v-model="model.createTime" :placeholder="$t('请选择创建日期')" style="width: 100%" />
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('备注')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="remark">
              <a-textarea v-model="model.remark" rows="1" :placeholder="$t('请输入备注')" />
            </a-form-model-item>
          </a-col>
        </a-row>
      </a-form-model>
    </j-form-container>
  </a-spin>
</template>

<script>

  import { httpAction, getAction } from '@/api/manage'
  import { validateDuplicateValue } from '@/utils/util'

  export default {
    name: 'BusiResourcePlanForm',
    components: {
    },
    props: {
      // 表单禁用
      disabled: {
        type: Boolean,
        default: false,
        required: false
      }
    },
    data () {
      return {
        model: {
         },
        labelCol: {
          xs: { span: 24 },
          sm: { span: 6 }
        },
        wrapperCol: {
          xs: { span: 24 },
          sm: { span: 16 }
        },
        confirmLoading: false,
        validatorRules: {
          resourceType: [
              { required: true, message: '请选择资源类型!' }
           ],
           beginTime: [
              { required: true, message: '请选择计划开始时间!' }
           ],
           endTime: [
              { required: true, message: '请选择计划结束时间!' }
           ],
           planNum: [
              { required: true, message: '请输入计划使用数量!' }
           ],
           status: [
              { required: true, message: '请选择状态!' }
           ],
           linkNo: [
              { required: true, message: '请输入关联单号!' }
           ],
           linkType: [
              { required: true, message: '请选择关联类型!' }
           ],
           linkLineItemNo: [
              { required: true, message: '请选择关联行项目号!' }
           ]
        },
        url: {
          add: '/busi/busiResourcePlan/add',
          edit: '/busi/busiResourcePlan/edit',
          queryById: '/busi/busiResourcePlan/queryById'
        }
      }
    },
    computed: {
      formDisabled() {
        return this.disabled
      }
    },
    created () {
       // 备份model原始值
      this.modelDefault = JSON.parse(JSON.stringify(this.model))
    },
    methods: {
      add () {
        this.edit(this.modelDefault)
      },
      edit (record) {
        this.model = Object.assign({}, record)
        this.visible = true
      },
      submitForm () {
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
            httpAction(httpurl, this.model, method).then((res) => {
              if (res.success) {
                that.$message.success(res.message)
                that.$emit('ok')
              } else {
                that.$message.warning(res.message)
              }
            }).finally(() => {
              that.confirmLoading = false
            })
          }
        })
      }
    }
  }
</script>
