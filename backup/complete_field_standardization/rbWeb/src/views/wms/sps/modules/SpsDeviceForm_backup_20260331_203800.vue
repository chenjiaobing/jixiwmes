<template>
  <a-spin :spinning="confirmLoading">
    <j-form-container :disabled="formDisabled">
      <a-form-model ref="form" :model="model" :rules="validatorRules" slot="detail">
        <a-row>
          <a-col :span="8">
            <a-form-model-item label="仓库代码" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="wareCode">
              <j-search-select-tag v-model="model.attr1" dict="conf_wh,wh_name,warehouseCode" placeholder="请选择仓库代码"/>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="设备类型" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="deviceType">
              <j-dict-select-tag
                type="list"
                v-model="model.deviceType"
                dictCode="device_type"
                placeholder="请选择设备类型"
              />
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="设备编号" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="deviceNo">
              <a-input v-model="model.deviceNo" placeholder="请输入设备编号"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="设备名称" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="deviceName">
              <a-input v-model="model.deviceName" placeholder="请输入设备名称"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="设备状态" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="isOnline">
              <j-dict-select-tag
                type="list"
                v-model="model.isOnline"
                dictCode="device_status"
                placeholder="请选择设备状态"
              />
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="设备电量" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="deviceq">
              <a-input v-model="model.deviceq" placeholder="请输入设备电量"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8" v-if="deviceTypeFlag">
            <a-form-model-item
              label="当前站点"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="devicePosition"
            >
              <j-popup
                v-model="model.devicePosition"
                field="devicePosition"
                org-fields="station_name"
                dest-fields="devicePosition"
                code="agv_addr_pop"
                :multi="true"
                @input="popupCallback"
              />
            </a-form-model-item>
          </a-col>
          <a-col  :span="8" v-else>
            <a-form-model-item
              label="当前位置"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="devicePosition"
            >
              <j-popup
                v-model="model.devicePosition"
                field="devicePosition"
                org-fields="warehouseCode,bin_no,bin_bar_code,rfid,gps_id"
                dest-fields="whNo,devicePosition,binBarCode,rfid,gpsId"
                code="base_bin_pop"
                :multi="true"
                @input="popupCallback"
              />
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="设备说明" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="deviceDesc">
              <a-input v-model="model.deviceDesc" placeholder="请输入设备说明"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col v-if="!deviceTypeMspFlag" :span="8">
            <a-form-model-item label="亮灯命令" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="onLight">
              <a-input v-model="model.onLight" placeholder="请输入亮灯命令"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col v-if="!deviceTypeMspFlag" :span="8">
            <a-form-model-item label="网关" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="wgIp">
              <a-input v-model="model.wgIp" placeholder="请输入网关"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col v-if="!deviceTypeMspFlag" :span="8">
            <a-form-model-item label="标签ID" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="bqId">
              <a-input v-model="model.bqId" placeholder="请输入标签ID"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col v-if="!deviceTypeMspFlag" :span="8">
            <a-form-model-item label="第一行内容Y坐标" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="lineCont1">
              <a-input v-model="model.lineCont1" placeholder="请输入第一行内容Y坐标"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col v-if="!deviceTypeMspFlag" :span="8">
            <a-form-model-item label="第二行内容Y坐标" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="lineCont2">
              <a-input v-model="model.lineCont2" placeholder="第二行内容Y坐标"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col v-if="!deviceTypeMspFlag" :span="8">
            <a-form-model-item label="第三行内容Y坐标" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="lineCont3">
              <a-input v-model="model.lineCont3" placeholder="第三行内容Y坐标"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col v-if="!deviceTypeMspFlag" :span="8">
            <a-form-model-item label="第四行内容Y坐标" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="lineCont4">
              <a-input v-model="model.lineCont4" placeholder="第四行内容Y坐标"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col v-if="!deviceTypeMspFlag" :span="8">
            <a-form-model-item label="第五行内容Y坐标" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="lineCont5">
              <a-input v-model="model.lineCont5" placeholder="第五行内容Y坐标"></a-input>
            </a-form-model-item>
          </a-col>
        </a-row>
      </a-form-model>
    </j-form-container>
  </a-spin>
</template>

<script>
import { httpAction, getAction } from '@/api/manage'
import OperateGuidance from '@/components/OperateGuidance'
import { loadGuidanceConfig } from '@/config/operateGuidance'
import { validateDuplicateValue } from '@/utils/util'

export default {
  name: 'SpsDeviceForm',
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
      // Operation guidance config (initially empty, loaded from backend)
      guidanceConfig: {},
      imgUrl: '',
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
      validatorRules: {},
      url: {
        add: '/sps/spsDevice/add',
        edit: '/sps/spsDevice/edit',
        queryById: '/sps/spsDevice/queryById',
      },
      deviceTypeFlag: true,
      deviceTypeMspFlag: true,
    }
  },
  computed: {
    formDisabled() {
      return this.disabled
    },
  },
  watch: {
    'model.deviceType': {
      immediate: true,
      handler(val) {
        this.deviceTypeChange(val)
      },
    },
  }  },
  async mounted() {
    // Dynamically load operation guidance config
    this.guidanceConfig = await loadGuidanceConfig('SRC_VIEWS_WMS_SPS_MODULES_SPSDEVICEFORM')
    
    // Keep original image loading logic
    getOperateList('src\views\wms\sps\modules\SpsDeviceForm.vue').then((res) => {
      this.imgUrl = res
    })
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
    deviceTypeChange(val) {
      if (val === 'agv' || val === 'tdm') {
        this.deviceTypeFlag = true
        this.deviceTypeMspFlag = true
      }else if (val === 'msp') {
        this.deviceTypeMspFlag = false
        this.deviceTypeFlag = false
      }else {
        this.deviceTypeMspFlag = true
        this.deviceTypeFlag = false
      }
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
          httpAction(httpurl, this.model, method)
            .then((res) => {
              if (res.success) {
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
      this.model = Object.assign(this.model, row)
    },
  },
}
</script>