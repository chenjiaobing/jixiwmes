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
    cancelText="关闭">
    <a-spin :spinning="confirmLoading">
      <a-form-model ref="form" :model="model" :rules="validatorRules">
        <a-row>

          <a-col :span="24">
            <a-form-model-item :label="$t('物料件号')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="sonNo1">
              <j-popup
                v-model="model.sonNo1"
                field="sonNo1"
                org-fields="goods_no,goods_name,basic_unit,supply_no,supply_name"
                dest-fields="sonNo1,goodsZhName,unit,zjSupplyNo,zjSupply"
                code="base_goods_sup"
                :multi="false"
                @input="popupCallback"
              />
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item :label="$t('物料名称')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="goodsZhName">
              <a-input v-model="model.goodsZhName" :placeholder="$t('请输入物料名称')" disabled></a-input>
            </a-form-model-item>
          </a-col>

          <a-col :span="24">
            <a-form-model-item :label="$t('数量')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="bomNum">
              <a-input v-model="model.bomNum" :placeholder="$t('请输入数量')" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item :label="$t('来料类型')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="sonNo3">
              <j-search-select-tag
                v-model="model.sonNo3"
                dict="im_Goods_Type"
                :placeholder="$t('请选择来料类型')"
              >
              </j-search-select-tag>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item :label="$t('单位')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="unit">
              <a-input v-model="model.unit" :placeholder="$t('请输入单位')" disabled></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item :label="$t('供应商代码')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="zjSupplyNo">
              <a-input v-model="model.zjSupplyNo" :placeholder="$t('请输入供应商代码')" disabled></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item :label="$t('供应商名称')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="zjSupply">
              <a-input v-model="model.zjSupply" :placeholder="$t('请输入供应商名称')" disabled></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item :label="$t('工位')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="vspvb">
              <a-input v-model="model.vspvb" :placeholder="$t('请输入工位')" ></a-input>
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
    name: 'BaseBomChildrenModal',
    components: {
    },
    props: {
      mainId: {
        type: String,
        required: false,
        default: ''
      }
    },
    data () {
      return {
        title: '操作',
        width: 800,
        visible: false,
        model: {
        },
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
           sonNo1: [
              { required: true, message: '请输入物料件号!' }
           ],
          bomNum: [
            { required: true, message: '请输入数量!' }
          ]
        },
        url: {
          add: '/base/baseBom/addBaseBomChildren',
          edit: '/base/baseBom/editBaseBomChildren'
        }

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
      close () {
        this.$emit('close')
        this.visible = false
        this.$refs.form.clearValidate()
      },
      handleOk () {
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
            this.model.seq = this.mainId
            httpAction(httpurl, this.model, method).then((res) => {
              if (res.success) {
                that.$message.success(res.message)
                that.$emit('ok')
              } else {
                that.$message.warning(res.message)
              }
            }).finally(() => {
              that.confirmLoading = false
              that.close()
            })
          } else {
             return false
          }
        })
      },
      handleCancel () {
        this.close()
      },
      popupCallback(value, row) {
       this.model = Object.assign(this.model, row)
      }

    }
  }
</script>
