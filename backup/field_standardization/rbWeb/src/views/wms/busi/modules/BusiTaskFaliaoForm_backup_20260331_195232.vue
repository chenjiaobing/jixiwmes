<template>
  <a-spin :spinning="confirmLoading">
    <j-form-container :disabled="formDisabled">
      <a-form-model ref="form" :model="model" :rules="validatorRules" slot="detail">
        <a-row>
          <a-col :span="24">
            <a-form-item class="top-info">
              <span>{{ $t('任务信息') }}</span>
            </a-form-item>
          </a-col>
          <!-- <div v-show="flag"> -->
          <a-col :span="span">
            <a-form-item :label="$t('任务单号')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="taskNo">
              <a-input v-model="model.taskNo" :placeholder="$t('请输入')"></a-input>
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item :label="$t('任务类型')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="taskType">
              <!-- <a-input v-model="model.taskType" placeholder="请输入任务类型"  ></a-input> -->
              <j-dict-select-tag v-model="model.taskType" dictCode="operation" :placeholder="$t('请选择')" />
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item :label="$t('关联单号名称')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="linkName">
              <a-input v-model="model.linkName" :placeholder="$t('请输入')"></a-input>
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item :label="$t('供应商代码')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="suplyCode">
              <j-popup
                v-model="model.suplyCode"
                field="suplyCode"
                org-fields="supply_no,supply_zh_name"
                dest-fields="suplyCode,suplyName"
                code="base_supply"
                :multi="false"
                @input="popupCallback"
              />
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item :label="$t('物料件号')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="goodsNo">
              <j-popup
                v-model="model.goodsNo"
                field="goodsNo"
                org-fields="goods_no,goods_name,basic_unit"
                dest-fields="goodsNo,goodsName,taskUnit"
                code="base_goods"
                :multi="true"
                @input="popupCallback"
              />
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item :label="$t('物料名称')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="goodsName">
              <a-input v-model="model.goodsName" :placeholder="$t('请输入')"></a-input>
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item :label="$t('载具码')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="stackNo">
              <a-input v-model="model.stackNo" :placeholder="$t('请输入载具码')"></a-input>
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item :label="$t('供应商名称')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="suplyName">
              <a-input v-model="model.suplyName" :placeholder="$t('请输入供应商名称')"></a-input>
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item :label="$t('源类型')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="sourceType">
              <j-dict-select-tag
                v-model="model.sourceType"
                dictCode="conf_stor_type,stor_type_name,stor_type_no"
                :placeholder="$t('请选择')"
                :disabled="formDisabled"
              />
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item :label="$t('源仓位')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="sourceStorage">
              <a-input v-model="model.sourceStorage" placeholder="请输入源仓位"></a-input>
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item :label="$t('目标类型')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="tarType">
              <j-dict-select-tag
                v-model="model.tarType"
                dictCode="conf_stor_type,stor_type_name,stor_type_no"
                :placeholder="$t('请选择')"
                :disabled="formDisabled"
              />
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item :label="$t('目标仓位')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="tarStorage">
              <a-input v-model="model.tarStorage" placeholder="请输入目标仓位"></a-input>
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item :label="$t('任务数量')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="taskNum">
              <a-input-number v-model="model.taskNum" :placeholder="$t('请输入')" style="width: 100%" />
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item :label="$t('任务单位')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="taskUnit">
              <a-input v-model="model.taskUnit" placeholder="请输入任务单位"></a-input>
              <!-- <j-search-select-tag v-model="model.taskUnit" dict="conf_mat_stor_type_marked,mat_stor_type_desc,mat_stor_type_no" :placeholder="$t('请选择')" /> -->
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item :label="$t('已完成数量')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="completeNum">
              <a-input-number v-model="model.completeNum" :placeholder="$t('请输入')" style="width: 100%" />
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item :label="$t('单位是否转换')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="isChange">
              <j-dict-select-tag
                type="radio"
                v-model="model.isChange"
                dictCode="is_select"
                :placeholder="$t('请选择')"
              />
            </a-form-item>
          </a-col>
          <!-- </div> -->
        </a-row>
        <a-row>
          <a-col :span="24">
            <a-form-item class="top-info">
              <span>{{ $t('班次时间') }}</span>
            </a-form-item>
          </a-col>
          <!-- <div v-show="flag1"> -->
          <a-col :span="span">
            <a-form-item :label="$t('班次')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="workClass">
              <!-- <a-input v-model="model.workClass" placeholder="请输入班次"  ></a-input> -->
              <j-dict-select-tag type="list" v-model="model.workClass" dictCode="bc" :placeholder="$t('请选择')" />
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item :label="$t('请求人')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="reqUser">
              <j-popup
                v-model="model.reqUser"
                field="reqUser"
                org-fields="user_no,user_name,work_class"
                dest-fields="reqUser,userName,workClass1"
                code="base_user"
                :multi="false"
                @input="popupCallback"
              />
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item :label="$t('请求时间')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="reqTime">
              <j-date
                :placeholder="$t('请选择')"
                v-model="model.reqTime"
                style="width: 100%"
                :show-time="false"
                date-format="YYYY-MM-DD HH:mm:ss"
              />
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item :label="$t('操作人')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="operUser">
              <j-popup
                v-model="model.operUser"
                field="operUser"
                org-fields="user_no,user_name,work_class"
                dest-fields="operUser,userName,workClass"
                code="base_user"
                :multi="false"
                @input="popupCallback"
              />
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item :label="$t('最后操作时间')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="operTime">
              <j-date
                :placeholder="$t('请选择')"
                v-model="model.operTime"
                style="width: 100%"
                :show-time="false"
                date-format="YYYY-MM-DD HH:mm:ss"
              />
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item
              :label="$t('标准工时（秒）')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="standardHour"
            >
              <a-input-number v-model="model.standardHour" :placeholder="$t('请输入')" style="width: 100%" />
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item :label="$t('处理时限')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="limitHour">
              <a-input-number v-model="model.limitHour" :placeholder="$t('请输入')" style="width: 100%" />
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item :label="$t('任务优先级')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="priority">
              <!-- <a-input v-model="model.priority" placeholder="请输入任务优先级"  ></a-input>  -->
              <j-dict-select-tag v-model="model.priority" dictCode="priority_level" :placeholder="$t('请选择')" />
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item :label="$t('审核人')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="approUser">
              <a-input v-model="model.approUser" :placeholder="$t('请输入')"></a-input>
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item :label="$t('最后审核时间')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="approTime">
              <j-date
                :placeholder="$t('请选择')"
                v-model="model.approTime"
                style="width: 100%"
                :show-time="false"
                date-format="YYYY-MM-DD HH:mm:ss"
              />
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item :label="$t('处理状态')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="dealStatus">
              <!-- <a-input v-model="model.dealStatus" placeholder="请输入处理状态"  ></a-input> -->
              <j-dict-select-tag v-model="model.dealStatus" dictCode="deal_status" :placeholder="$t('请选择')" />
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item :label="$t('是否异常单')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="isUnnormal">
              <!-- <a-input-number v-model="model.isUnnormal" placeholder="请输入是否异常单" style="width: 100%" /> -->
              <j-dict-select-tag
                type="radio"
                v-model="model.isUnnormal"
                dictCode="is_select"
                :placeholder="$t('请选择')"
              />
            </a-form-item>
          </a-col>
          <!-- </div> -->
        </a-row>
        <a-row>
          <a-col :span="24">
            <a-form-item class="top-info">
              <span>{{ $t('批次关联') }}</span>
            </a-form-item>
          </a-col>
          <!-- <div v-show="flag2"> -->
          <a-col :span="span">
            <a-form-item :label="$t('生产批次')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="produceBatchNo">
              <a-input v-model="model.produceBatchNo" :placeholder="$t('请输入')" :disabled="true"></a-input>
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item :label="$t('生产日期')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="imBatchNo">
              <a-input v-model="model.imBatchNo" :placeholder="$t('请输入')" :disabled="true"></a-input>
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item :label="$t('附件ID')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="fileId">
              <a-input v-model="model.fileId" :placeholder="$t('请输入')" :disabled="true"></a-input>
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item :label="$t('任务状态')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="taskStatus">
              <!-- <a-input v-model="model.taskStatus" placeholder="请输入任务状态"  ></a-input> -->
              <j-dict-select-tag
                v-model="model.taskStatus"
                dictCode="task_status"
                :placeholder="$t('请选择')"
                :disabled="true"
              />
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item :label="$t('关联单号')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="linkNo">
              <a-input v-model="model.linkNo" :placeholder="$t('请输入')" :disabled="true"></a-input>
            </a-form-item>
          </a-col>
          <!-- <a-col :span="span">
              <a-form-item :label="$t('关联类型')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="linkType"> -->
          <!-- <a-input v-model="model.linkType" placeholder="请输入关联类型"  ></a-input> -->
          <!-- <j-search-select-tag v-model="model.linkType" dict="conf_mat_stor_type_marked,mat_stor_type_desc,mat_stor_type_no" :placeholder="$t('请选择')"  />
              </a-form-item>
            </a-col> -->
          <a-col :span="span">
            <a-form-item
              :label="$t('关联行项目号')"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="linkLineItemNo"
            >
              <a-input v-model="model.linkLineItemNo" :placeholder="$t('请输入')" :disabled="true"></a-input>
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item :label="$t('备注')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="remark">
              <a-textarea v-model="model.remark" rows="1" :placeholder="$t('请输入')" />
            </a-form-item>
          </a-col>
          <!-- </div> -->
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
  name: 'BusiTaskFaliaoForm',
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
        sm: { span: 8 },
      },
      wrapperCol: {
        xs: { span: 24 },
        sm: { span: 16 },
      },
      span: 8,
      confirmLoading: false,
      validatorRules: {
        taskNo: [{ required: true, message: '请输入任务单号!' }],
      },
      url: {
        add: '/busi/busiTaskIm/add',
        edit: '/busi/busiTaskIm/edit',
        queryById: '/busi/busiTaskIm/queryById',
      },
      // flag:true,
      // flag1:false,
      // flag2:false
    }
  },
  computed: {
    formDisabled() {
      // if(this.disabled){
      //   this.flag = this.disabled
      //   this.flag1 = this.disabled
      //   this.flag2 = this.disabled
      // }
      return this.disabled
    },
  }  },
  async mounted() {
    // Dynamically load operation guidance config
    this.guidanceConfig = await loadGuidanceConfig('SRC_VIEWS_WMS_BUSI_MODULES_BUSITASKFALIAOFORM')
    
    // Keep original image loading logic
    getOperateList('src\views\wms\busi\modules\BusiTaskFaliaoForm.vue').then((res) => {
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
      // 触发表单验证
      this.$refs.form.validate(async (valid) => {
        if (!valid) return
        this.confirmLoading = true
        const httpurl = this.model.id ? this.url.edit : this.url.add
        const method = this.model.id ? 'put' : 'post'

        try {
          const res = await getAction(this.url.queryById, { id: this.model.id })
          if (res.success) {
            console.log(999)
            if (res.result.completeNum > 0) {
              if (res.result.completeNum === 'ywc') {
                this.$message.error('该任务单已执行完成，不能修改！')
              } else {
                this.$message.error('该任务单正在进行中，不能修改！')
              }
            } else {
              const actionRes = await httpAction(httpurl, this.model, method)
              if (actionRes.success) {
                this.$message.success(actionRes.message)
                this.$emit('ok')
              } else {
                this.$message.warning(actionRes.message)
              }
            }
          }
        } catch (error) {
          console.error(error)
        } finally {
          this.confirmLoading = false
        }
      })
    },
    popupCallback(value, row) {
      this.model = Object.assign(this.model, row)
    },
  },
}
</script>
<style lang="less" scoped>
.top-info {
  padding: 0 10px;
}
</style>
