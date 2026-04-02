<template>
  <a-spin :spinning="confirmLoading">
    <j-form-container :disabled="formDisabled">
      <a-form-model ref="form" :model="model" :rules="validatorRules" slot="detail">
        <a-row>
          <!-- <a-col :span="span">
            <a-form-model-item :label="$t('排班顺序')" :labelCol="labelCol" :wrapperCol="wrapperCol"  prop="seq">
              <a-input v-model="model.seq" :placeholder="$t('请输入排班顺序')" disabled ></a-input>
            </a-form-model-item>
          </a-col> -->
          <a-col :span="span">
            <a-form-model-item :label="$t('仓库代码')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="whNo">
              <j-search-select-tag
                v-model="model.whNo"
                dict="conf_wh,wh_name,warehouseCode"
                :placeholder="$t('请选择仓库代码')"
                disabled
              />
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('MES计划编号')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="mesNo">
              <a-input v-model="model.mesNo" :placeholder="$t('请输入MES计划编号')" disabled></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('VSN编码')" :labelCol="labelCol" :wrapperCol="wrapperCol">
              <j-popup
                v-model="model.vsnCode"
                field="vsnCode"
                org-fields="mother_no1,whole_zh_name,whole_supply_no,whole_supply,unit"
                dest-fields="vsnCode,fulfilProd,supplierCode,supplierName,unit"
                code="base_bom"
                :multi="false"
                disabled
                @input="popupCallback"
              />
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('VSN名称')" :labelCol="labelCol" :wrapperCol="wrapperCol">
              <a-input v-model="model.fulfilProd" :placeholder="$t('请输入VSN名称')" disabled></a-input>
            </a-form-model-item>
          </a-col>
          <!-- <a-col :span="span">
            <a-form-model-item :label="$t('供应商代码')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="supplierCode">
              <a-input v-model="model.supplierCode" :placeholder="$t('请输入供应商代码')" disabled></a-input>
            </a-form-model-item>
          </a-col>
         <a-col :span="span">
            <a-form-model-item :label="$t('供应商名称')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="supplierName">
              <a-input v-model="model.supplierName" :placeholder="$t('请输入供应商名称')" disabled></a-input>
            </a-form-model-item>
          </a-col> -->
          <!-- <a-col :span="span">
            <a-form-model-item :label="$t('单位')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="unit">
                <a-input v-model="model.unit" :placeholder="$t('请输入单位')" disabled></a-input>
            </a-form-model-item>
          </a-col> -->
          <!-- <a-col :span="span">
            <a-form-model-item :label="$t('计划编号')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="planNo">
              <a-input v-model="model.planNo" :placeholder="$t('请输入计划编号')"  ></a-input>
            </a-form-model-item>
          </a-col> -->
          <!-- <a-col :span="span">
            <a-form-model-item :label="$t('计划ID')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="planId">
              <a-input v-model="model.planId" :placeholder="$t('请输入计划ID')"  ></a-input>
            </a-form-model-item>
          </a-col> -->
          <!-- <a-col :span="span">
            <a-form-model-item :label="$t('计划类型')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="planType">
              <j-dict-select-tag v-model="model.planType" :placeholder="$t('请选择计划类型')" dictCode="plan_type"/>
            </a-form-model-item>
          </a-col> -->
          <!-- <a-col :span="span">
            <a-form-model-item :label="$t('单据方向')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="planDire">
              <a-input v-model="model.planDire" :placeholder="$t('请输入单据方向')"  ></a-input>
            </a-form-model-item>
          </a-col> -->
          <a-col :span="span">
            <a-form-model-item :label="$t('计划数量')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="planNum">
              <a-input-number
                v-model="model.planNum"
                :placeholder="$t('请输入计划数量')"
                style="width: 100%"
                disabled
              />
            </a-form-model-item>
          </a-col>
          <!-- <a-col :span="span">
            <a-form-model-item :label="$t('生产线')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="workLine">
              <a-input v-model="model.workLine" :placeholder="$t('请输入生产线')"  ></a-input>
            </a-form-model-item>
          </a-col> -->
          <a-col :span="span">
            <a-form-model-item :label="$t('生产时间')" :labelCol="labelCol" :wrapperCol="wrapperCol">
              <j-date
                :placeholder="$t('请选择生产时间')"
                v-model="model.planTime"
                :show-time="true"
                date-format="YYYY-MM-DD HH:mm:ss"
                style="width: 100%"
                disabled
              />
            </a-form-model-item>
          </a-col>
          <!-- <a-col :span="span">
            <a-form-model-item :label="$t('计划人')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="planUser">
              <a-input v-model="model.planUser" :placeholder="$t('请输入计划人')"  ></a-input>
            </a-form-model-item>
          </a-col> -->
          <a-col :span="span">
            <a-form-model-item :label="$t('需求日期')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="needDate">
              <a-input v-model="model.needDate" :placeholder="$t('请输入需求日期')"></a-input>
            </a-form-model-item>
          </a-col>
          <!-- <a-col :span="span">
            <a-form-model-item :label="$t('状态')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="status">
              <j-dict-select-tag type="list" v-model="model.status"  dictCode="shangxian_status" :placeholder="$t('请选择状态')" />
            </a-form-model-item>
          </a-col> -->
          <!-- <a-col :span="span">
            <a-form-model-item :label="$t('关联计划编号')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="linkPlanNo">
              <a-input v-model="model.linkPlanNo" :placeholder="$t('请输入关联计划编号')"  ></a-input>
            </a-form-model-item>
          </a-col> -->
          <!-- <a-col :span="span">
            <a-form-model-item :label="$t('优先级')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="priority">
              <j-dict-select-tag type="list" v-model="model.priority" dictCode="priority_level" :placeholder="$t('请选择优先级')" />
            </a-form-model-item>
          </a-col> -->
          <a-col :span="span">
            <a-form-model-item :label="$t('班次')" :labelCol="labelCol" :wrapperCol="wrapperCol">
              <j-dict-select-tag type="list" v-model="model.workClass" dictCode="bc" :placeholder="$t('请选择班次')" />
            </a-form-model-item>
          </a-col>
          <a-col v-if="model.status != '已上线'" :span="span">
            <a-form-model-item :label="$t('本次上线数量')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="theNum">
              <a-input-number v-model="model.theNum" :placeholder="$t('请输入本次上线数量')" style="width: 100%" />
            </a-form-model-item>
          </a-col>
          <!-- <a-col :span="span">
            <a-form-model-item :label="$t('实际数量')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="actualNum">
              <a-input-number v-model="model.actualNum" :placeholder="$t('请输入实际数量')" style="width: 100%" />
            </a-form-model-item>
          </a-col> -->
          <!-- <a-col :span="span">
            <a-form-model-item :label="$t('是否虚拟件')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="isXuni">
              <j-dict-select-tag type="radio" v-model="model.isXuni" dictCode="is_select" :placeholder="$t('请选择是否虚拟件')" />
            </a-form-model-item>
          </a-col> -->
          <!-- <a-col :span="span">
            <a-form-model-item :label="$t('工位')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="workSeat">
              <a-input v-model="model.workSeat" :placeholder="$t('请输入工位')"  ></a-input>
            </a-form-model-item>
          </a-col> -->
          <a-col :span="span">
            <a-form-model-item :label="$t('提前准备时间(小时)')" :labelCol="labelCol" :wrapperCol="wrapperCol">
              <a-input v-model="model.beforePlanDate" :placeholder="$t('请输入提前准备时间(小时)')"></a-input>
            </a-form-model-item>
          </a-col>
          <!-- <a-col :span="span">
            <a-form-model-item :label="$t('创建日期')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="createTime">
              <j-date v-model="model.createTime" :placeholder="$t('请选择创建日期')" style="width: 100%" />
            </a-form-model-item>
          </a-col> -->
          <!-- <a-col :span="span">
            <a-form-model-item :label="$t('是否逆向')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="isReverse">
              <j-dict-select-tag type="radio" v-model="model.isReverse" dictCode="is_select" :placeholder="$t('请选择是否逆向')" />
            </a-form-model-item>
          </a-col> -->
          <!-- <a-col :span="span">
            <a-form-model-item :label="$t('产线消耗数量')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="cxxhNum">
              <a-input-number v-model="model.cxxhNum" :placeholder="$t('请输入产线消耗数量')" style="width: 100%" />
            </a-form-model-item>
          </a-col> -->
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
  name: 'BusiPlanForm',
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
      model: {
        isXuni: 0,
        isReverse: 0,
        status: '未上线',
      },
      span: '12',
      labelCol: {
        xs: { span: 24 },
        sm: { span: 10 },
      },
      wrapperCol: {
        xs: { span: 24 },
        sm: { span: 14 },
      },
      confirmLoading: false,
      validatorRules: {
        seq: [{ required: true, message: '请输入排班顺序!' }],
        mesNo: [{ required: true, message: '请输入MES计划编号!' }],
        vsnCode: [{ required: true, message: '请输入VSN编码!' }],
        fulfilProd: [{ required: true, message: '请输入VSN名称!' }],
        supplierCode: [{ required: true, message: '请输入供应商代码!' }],
        supplierName: [{ required: true, message: '请输入供应商名称!' }],
        unit: [{ required: true, message: '请输入单位!' }],
        planType: [{ required: true, message: '请输入计划类型!' }],
        planType: [{ required: true, message: '请输入计划类型!' }],
        planNum: [{ required: true, message: '请输入计划数量!' }],
        theNum: [{ required: true, message: '请输入本次上线数量!' }],
        workLine: [{ required: true, message: '请输入生产线!' }],
        workClass: [{ required: true, message: '请输入班次!' }],
        planTime: [{ required: true, message: '请输入生产时间!' }],
        status: [{ required: true, message: '请输入状态!' }],
        priority: [{ required: true, message: '请输入优先级!' }],
        whNo: [{ required: true, message: '请输入仓库代码!' }],
        beforePlanDate: [{ required: true, message: '请输入提前准备时间(小时)!' }],
      },
      url: {
        add: '/busi/busiPlan/add',
        edit: '/busi/busiPlan/edit',
        queryById: '/busi/busiPlan/queryById',
      },
    }
  },
  computed: {
    formDisabled() {
      return this.disabled
    },
  }  },
  async mounted() {
    // Dynamically load operation guidance config
    this.guidanceConfig = await loadGuidanceConfig('SRC_VIEWS_WMS_BUSI_MODULES_BUSIPLANFORM')
    
    // Keep original image loading logic
    getOperateList('src\views\wms\busi\modules\BusiPlanForm.vue').then((res) => {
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