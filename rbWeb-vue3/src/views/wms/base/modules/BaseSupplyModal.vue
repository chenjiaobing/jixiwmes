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
          <a-col :span="span" v-if="model.nowType == 'supply'" >
            <a-form-model-item
              :label="$t('主机厂编号')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="zjcNo"
            >
              <j-popup
                v-model="model.zjcNo"
                field="zjcNo"
                org-fields="supply_no,supply_zh_name"
                dest-fields="zjcNo,zjcName"
                code="busi_supply_zjc"
                :multi="true"
                @input="popupCallback"
                :placeholder="$t('请选择主机厂编号')"
              />
            </a-form-model-item>
          </a-col>
          <a-col :span="span"  v-if="model.nowType == 'supply'" >
            <a-form-model-item
              :label="$t('主机厂名称')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="zjcName"
            >
              <a-input v-model="model.zjcName" :placeholder="$t('请输入主机厂名称')" disabled></a-input>
            </a-form-model-item>
          </a-col> <!-- -->
          <a-col :span="span">
            <a-form-model-item
              :label="$t('类型')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="nowType"
            >
              <j-dict-select-tag
                type="list"
                v-model="model.nowType"
                @change="nowTypeChange"
                dictCode="supply_type"
                :placeholder="$t('请选择类型')"
                :triggerChange="true"
              />
            </a-form-model-item>
          </a-col><!--  -->

          <a-col :span="span">
            <a-form-model-item
              :label="$t('供应商属性')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="supplyAttr"
            >
              <!-- <j-dict-select-tag v-model="model.:nowType"$t(' placeholder')="请输入类型" /> -->
              <j-dict-select-tag
                type="list"
                v-model="model.supplyAttr"
                dictCode="supply_attr"
                :placeholder="$t('请选择供应商属性')"
                :triggerChange="true"
              />
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item
              :label="$t('供应商代码')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="supplyNo"
            >
              <a-input v-model="model.supplyNo" :placeholder="$t('请输入供应商代码')"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item
              :label="$t('供应商名称')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="supplyZhName"
            >
              <a-input v-model="model.supplyZhName" :placeholder="$t('请输入供应商名称')"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item
              :label="$t('合同号')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="contractNo"
            >
              <a-input v-model="model.contractNo" :placeholder="$t('请输入合同号')"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item
              :label="$t('营业执照号码')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="zhucehao"
            >
              <a-input v-model="model.zhucehao" :placeholder="$t('请输入营业执照号码')"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item
              :label="$t('营业执照')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="yyzz"
            >
              <j-upload v-model="model.yyzz"></j-upload>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('地址')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="addr">
              <a-input v-model="model.addr" :placeholder="$t('请输入地址')"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item
              :label="$t('联系人1')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="contacts1"
            >
              <a-input v-model="model.contacts1" :placeholder="$t('请输入联系人1')"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item
              :label="$t('手机1')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="phoneNum1"
            >
              <a-input v-model="model.phoneNum1" :placeholder="$t('请输入手机1')"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item
              :label="$t('座机1')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="landlineNum1"
            >
              <a-input v-model="model.landlineNum1" :placeholder="$t('请输入座机1')"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item
              :label="$t('联系人2')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="contacts2"
            >
              <a-input v-model="model.contacts2" :placeholder="$t('请输入联系人2')"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item
              :label="$t('手机2')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="phoneNum2"
            >
              <a-input v-model="model.phoneNum2" :placeholder="$t('请输入手机2')"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item
              :label="$t('座机2')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="landlineNum2"
            >
              <a-input v-model="model.landlineNum2" :placeholder="$t('请输入座机2')"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item
              :label="$t('邮箱')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="email"
            >
              <a-input v-model="model.email" :placeholder="$t('请输入邮箱')"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item
              :label="$t('备注')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="remark"
            >
              <a-input v-model="model.remark" :placeholder="$t('请输入备注')"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item
              :label="$t('供应商附件')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="supplyFileId"
            >
              <j-upload v-model="model.supplyFileId"></j-upload>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item
              :label="$t('账单主体')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="comfiNo"
            >
              <j-dict-select-tag
                type="list"
                v-model="model.comfiNo"
                dictCode="bms_fi_company,comfi_name,comfi_No"
                :placeholder="$t('请选择账单主体')"
              />
            </a-form-model-item>
          </a-col>


          <a-col :span="span">
            <a-form-model-item label="用户ID" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="attr2">
              <a-input v-model="model.attr2" placeholder="请输入用户ID" disabled ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item label="项目编号" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="attr3">
              <a-input v-model="model.attr3" placeholder="请输入项目编号"  disabled></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item label="合同签署验证码" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="attr4">
              <a-input v-model="model.attr4" placeholder="请输入合同签署验证码"  ></a-input>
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
  name: 'BaseSupplyModal',
  components: {},
  data() {
    return {
      title: '操作',
      width: 1280,
      visible: false,
      model: {
        nowType: 'supply',
        attr3: '001',
      },
      span: '6',
      labelCol: {
        xs: { span: 24 },
        sm: { span: 8 }
      },
      wrapperCol: {
        xs: { span: 24 },
        sm: { span: 14 }
      },

      confirmLoading: false,

      validatorRules: {
      attr1: [
                    { required: true, message: '请选择!'},
                  ],
        supplyAttr: [
            { required: true, message: '请输入供应商属性!'},
          ],
          supplyNo: [
            { required: true, message: '请输入供应商代码!'},
            { validator: (rule, value, callback) => validateDuplicateValue('base_supply', 'SUPPLY_NO', value, this.model.id, callback)},

          ],
          supplyZhName: [
            { required: true, message: '请输入供应商名称!'},
          ],
          contractNo: [
            { required: true, message: '请输入合同号!'},
            { validator: (rule, value, callback) => validateDuplicateValue('base_supply', 'contract_NO', value, this.model.id, callback)},

          ],
          addr: [
            { required: true, message: '请输入地址!'},
          ],
          contacts1: [
            { required: true, message: '请输入联系人1'},
          ],
          phoneNum1: [
            { required: true, message: '请输入手机1'},
          ],
        //  landlineNum1: [
        //     { required: true, message: '请输入座机1'},
        //  ],
        //  contacts2: [
        //     { required: true, message: '请输入联系人2'},
        //  ],
        //  phoneNum2: [
        //     { required: true, message: '请输入手机2'},
        //  ],
        //  landlineNum2: [
        //     { required: true, message: '请输入座机2'},
        //  ],
          email: [
            { required: true, message: '请输入邮箱'},
          ]
      },
      url: {
        add: '/base/baseSupply/add',
        edit: '/base/baseSupply/edit'
      },
      nowType: ''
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
    nowTypeChange(val) {
      console.log('我变了')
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
    },

    popupCallback(value, row) {
      this.model = Object.assign(this.model, row)
    }
  }
}
</script>
