<template>
  <a-spin :spinning="confirmLoading">
    <j-form-container :disabled="formDisabled">
      <a-form-model ref="form" :model="model" :rules="validatorRules" slot="detail">
        <a-row>

          <a-col :span="12">
            <a-form-model-item :label="$t('任务单号')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="taskNo">
              <a-input v-model="model.taskNo" :placeholder="$t('请输入任务单号')" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('存储类型编码')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="stortypeno">
              <j-dict-select-tag v-model="model.stortypeno" dictCode="conf_stor_type,stor_type_name,stor_type_no" :placeholder="$t('请选择')" :disabled="formDisabled" />

            </a-form-model-item>
          </a-col>

          <a-col :span="12">
            <a-form-model-item :label="$t('物料件号')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="goodsno">
              <a-input v-model="model.goodsno" :placeholder="$t('请输入物料件号')" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('物料名称')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="goodsname">
              <a-input v-model="model.goodsname" :placeholder="$t('请输入物料名称')" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('仓位编码')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="goodsbinno">
              <a-input v-model="model.goodsbinno" :placeholder="$t('请输入仓位编码')" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('批次')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="batch">
              <a-input v-model="model.batch" :placeholder="$t('请输入批次')" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('库存数量')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="stocknum">
              <a-input v-model="model.stocknum" :placeholder="$t('请输入库存数量')" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('单位')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="unit">
              <a-input v-model="model.unit" :placeholder="$t('请输入单位')" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('库位编码')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="storagecode">
              <a-input v-model="model.storagecode" :placeholder="$t('请输入库位编码')" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('载具码')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="stackno">
              <!-- <j-dict-select-tag type="list" v-model="model.stackno" dictCode="" :placeholder="$t('请选择载具码')" /> -->
              <a-input v-model="model.stackno" :placeholder="$t('请输入载具码')" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('状态')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="status">
              <j-dict-select-tag type="list" v-model="model.status" dictCode="task_status" :placeholder="$t('请选择状态')" />
            </a-form-model-item>
          </a-col>
          <!-- <a-col :span="12">
            <a-form-model-item :label="$t('创建人')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="createBy">
              <a-input v-model="model.createBy" :placeholder="$t('请输入创建人')" style="width: 100%" />
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('创建日期')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="createTime">
              <j-date v-model="model.createTime" :placeholder="$t('请选择创建日期')" style="width: 100%" />
            </a-form-model-item>
          </a-col> -->
          <!-- <a-col :span="12">
            <a-form-model-item :label="$t('是否删除')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="isDel">
              <a-input-number v-model="model.isDel" :placeholder="$t('请输入是否删除')" style="width: 100%" />
            </a-form-model-item>
          </a-col> -->
        </a-row>
      </a-form-model>
    </j-form-container>
  </a-spin>
</template>

<script>

  import { httpAction, getAction } from '@/api/manage'
  import { validateDuplicateValue } from '@/utils/util'

  export default {
    name: 'BusiPandianCmpreForm',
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
           stortypename: [
              { required: true, message: '请输入存储类型名称!' }
           ],
           goodsno: [
              { required: true, message: '请输入 物料件号!' }
           ],
           goodsname: [
              { required: true, message: '请输入 物料名称!' }
           ],
           goodsbinno: [
              { required: true, message: '请输入仓位编码!' }
           ],
           batch: [
              { required: true, message: '请输入批次!' }
           ],
           stocknum: [
              { required: true, message: '请输入库存数量!' }
           ],
           unit: [
              { required: true, message: '请输入单位!' }
           ],
           storagecode: [
              { required: true, message: '请输入库位编码!' }
           ],
           stackno: [
              { required: true, message: '请输入载具码!' }
           ],
           status: [
              { required: true, message: '请输入状态!' }
           ],
           isDel: [
              { required: true, message: '请输入是否删除!' }
           ]
        },
        url: {
          add: '/busi/busiPandianCmpre/add',
          edit: '/busi/busiPandianCmpre/edit',
          queryById: '/busi/busiPandianCmpre/queryById'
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
