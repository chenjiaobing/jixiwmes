<template>
  <a-spin :spinning="confirmLoading">
    <j-form-container :disabled="formDisabled">
      <template v-slot:detail>
<a-form-model ref="form" :model="model" :rules="validatorRules" >
        <a-row>
          <a-col :span="12">
            <a-form-model-item label="盛具类型" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="containerType">
              <a-input v-model="model.containerType" :placeholder="$t('请输入盛具类型')"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item label="盛具编码" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="containerNo">
              <a-input v-model="model.containerNo" :placeholder="$t('请输入盛具编码')"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item label="RFID" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="rfid">
              <a-input v-model="model.rfid" :placeholder="$t('请输入RFID')"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :xs="24" :sm="12">
            <a-form-model-item :label="$t('流转区域')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="flowArea">
              <j-dict-select-tag
                v-model="model.flowArea"
                dictCode="flow_area"
                :placeholder="$t('请选择流转区域')"
              />
            </a-form-model-item>
          </a-col>
          <a-col :xs="24" :sm="12">
            <a-form-model-item :label="$t('所有者代码')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="ownerNo">
              <!-- <j-search-select-tag v-model="model.ownerNo" dict="base_supply,supply_no,supply_zh_name" :placeholder="请选择所有者代码"/> -->
              <j-popup
                v-model="model.ownerNo"
                field="ownerNo"
                org-fields="supply_no,supply_zh_name"
                dest-fields="ownerNo,ownerName"
                code="base_supply"
                :multi="false"
                @input="popupCallback"
                :placeholder="$t('请选择')"
              />
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item label="所有者名称" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="ownerName">
              <a-input v-model="model.ownerName" :placeholder="$t('请输入所有者名称	')" disabled></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :xs="24" :sm="12">
            <a-form-model-item :label="$t('长(cm)')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="longs">
              <a-input-number v-model="model.longs" :placeholder="$t('请输入盛具长(cm)')" style="width: 100%" />
            </a-form-model-item>
          </a-col>
          <a-col :xs="24" :sm="12">
            <a-form-model-item :label="$t('宽(cm)')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="widths">
              <a-input-number v-model="model.widths" :placeholder="$t('请输入盛具宽(cm)')" style="width: 100%" />
            </a-form-model-item>
          </a-col>
          <a-col :xs="24" :sm="12">
            <a-form-model-item :label="$t('高(cm)')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="heighs">
              <a-input-number v-model="model.heighs" :placeholder="$t('请输入盛具高(cm)')" style="width: 100%" />
            </a-form-model-item>
          </a-col>
          <a-col :xs="24" :sm="12">
            <a-form-model-item
              :label="$t('生命周期(月)')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="useLimit"
            >
              <a-input-number v-model="model.useLimit" :placeholder="$t('请输入生命周期(月)')" style="width: 100%" />
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item label="容积" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="volume">
              <a-input v-model="model.volume" :placeholder="$t('请输入容积')"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item label="容量" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="capacity">
              <a-input v-model="model.capacity" :placeholder="$t('请输入容量')"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item label="自重" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="ownWeight">
              <a-input v-model="model.ownWeight" :placeholder="$t('请输入自重')"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item label="自身体积	" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="ownVolume">
              <a-input v-model="model.ownVolume" :placeholder="$t('请输入自身体积')"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :xs="24" :sm="12">
            <a-form-model-item :label="$t('存储类型')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="storeType">
              <j-popup
                v-model="model.storeType"
                field="storeType"
                org-fields="stor_type_no,stor_type_name"
                dest-fields="storeType,storTypeName"
                code="conf_stor_type"
                :multi="false"
                :placeholder="$t('请选择')"
                @input="popupCallback"
              />
            </a-form-model-item>
          </a-col>
          <a-col :xs="24" :sm="12">
            <a-form-model-item :label="$t('盛具类别')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="containerLb">
              <j-dict-select-tag
                v-model="model.containerLb"
                dictCode="container_lb"
                :placeholder="$t('请选择盛具类别')"
              />
            </a-form-model-item>
          </a-col>
          <a-col :xs="24" :sm="12">
            <a-form-model-item label="存放区域" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="storageArea">
              <j-popup
                v-model="model.storageArea"
                field="storageArea"
                org-fields="bin_no"
                dest-fields="storageArea"
                code="base_bin_by_store_type_pop"
                :multi="true"
                :param="param1"
                @input="popupCallback"
              />
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item label="价值" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="price">
              <a-input v-model="model.price" :placeholder="$t('请输入价值')"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('是否使用')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="isUse">
              <j-dict-select-tag
                type="radio"
                v-model="model.isUse"
                dictCode="is_select"
                :placeholder="$t('请选择是否使用')"
              />
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item label="当前位置" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="nowAddr">
              <a-input v-model="model.nowAddr" :placeholder="$t('请输入当前位置')"></a-input>
            </a-form-model-item> </a-col
          ><a-col :span="12">
            <a-form-model-item label="最小库存" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="minStock">
              <a-input v-model="model.minStock" :placeholder="$t('请输入最小库存')"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item label="最大库存" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="maxStock">
              <a-input v-model="model.maxStock" :placeholder="$t('请输入最大库存')"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item label="耗材区分" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="containerGenre">
              <a-input v-model="model.containerGenre" :placeholder="$t('请输入长')"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('生成库存')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="ownVolume">
              <j-dict-select-tag
                type="radio"
                v-model="model.ownVolume"
                dictCode="is_select"
                :placeholder="$t('请选择是否生成库存')"
              />
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item label="库存" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="stock">
              <a-input v-model="model.stock" :placeholder="$t('请输入库存')"></a-input>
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
  name: 'BaseUnnormalForm',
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
        add: '/components/base-container/save',
        edit: '/components/base-container/updateById',
        queryById: '/components/base-container/selectById',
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
    popupCallback(value,row) {
        if(row.storeType) {
          this.materialCodeChange(row.storeType)
        }
        this.model = Object.assign(this.model, row);
     },
  },
}
</script>

