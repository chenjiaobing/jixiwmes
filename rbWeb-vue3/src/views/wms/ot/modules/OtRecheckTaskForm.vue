<template>
  <a-spin :spinning="confirmLoading">
    <j-form-container :disabled="formDisabled">
      <template v-slot:detail>
<a-form-model ref="form" :model="model" :rules="validatorRules" >
        <a-row>
          <a-col :span="span">
            <a-form-model-item :label="$t('任务单号')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="taskNo">
              <a-input v-model="model.taskNo" :placeholder="$t('请输入任务单号')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('任务类型')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="taskType">
              <a-input v-model="model.taskType" :placeholder="$t('请输入任务类型')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('子任务单号')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="itemTaskNo">
              <a-input v-model="model.itemTaskNo" :placeholder="$t('请输入子任务单号')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('子任务类型')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="itemTaskType">
              <a-input v-model="model.itemTaskType" :placeholder="$t('请输入子任务类型')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('关联单号')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="linkNo">
              <a-input v-model="model.linkNo" :placeholder="$t('请输入关联单号')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('关联类型')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="linkType">
              <a-input v-model="model.linkType" :placeholder="$t('请输入关联类型')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('关联行项目号')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="linkLineItemNo">
              <a-input v-model="model.linkLineItemNo" :placeholder="$t('请输入关联行项目号')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('请求人')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="reqUser">
              <a-input v-model="model.reqUser" :placeholder="$t('请输入请求人')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('请求人名称')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="reqUserName">
              <a-input v-model="model.reqUserName" :placeholder="$t('请输入请求人名称')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('操作人')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="operUser">
              <a-input v-model="model.operUser" :placeholder="$t('请输入操作人')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('操作人名称')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="operUserName">
              <a-input v-model="model.operUserName" :placeholder="$t('请输入操作人名称')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('计划开始时间')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="taskStartTime">
              <j-date :placeholder="$t('请选择计划开始时间')"  v-model="model.taskStartTime" :show-time="true" date-format="YYYY-MM-DD HH:mm:ss" style="width: 100%" />
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('计划结束时间')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="taskEndTime">
              <j-date :placeholder="$t('请选择计划结束时间')"  v-model="model.taskEndTime" :show-time="true" date-format="YYYY-MM-DD HH:mm:ss" style="width: 100%" />
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('源类型')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="sourceType">
              <a-input v-model="model.sourceType" :placeholder="$t('请输入源类型')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('源仓位')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="sourceStorage">
              <a-input v-model="model.sourceStorage" :placeholder="$t('请输入源仓位')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('盛具编码')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="containerCode">
              <a-input v-model="model.containerCode" :placeholder="$t('请输入盛具编码')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('供应商代码')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="supplierCode">
              <j-popup
                v-model="model.supplierCode"
                field="supplierCode"
                org-fields="supply_no,supply_zh_name"
                dest-fields="supplierCode,supplierName"
                code="base_supply"
                :multi="true"
                @input="popupCallback"
                />
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('供应商名称')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="supplierName">
              <a-input v-model="model.supplierName" :placeholder="$t('请输入供应商名称')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('物料件号')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="materialCode">
              <j-popup
                v-model="model.materialCode"
                field="materialCode"
                org-fields="material_code,material_name"
                dest-fields="materialCode,materialName"
                code="base_goods"
                :multi="true"
                @input="popupCallback"
                />
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('物料名称')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="materialName">
              <a-input v-model="model.materialName" :placeholder="$t('请输入物料名称')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('单位')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="unit">
              <a-input v-model="model.unit" :placeholder="$t('请输入单位')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('生产日期')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="imBatchNo">
              <a-input v-model="model.imBatchNo" :placeholder="$t('请输入生产日期')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('任务数量')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="taskNum">
              <a-input-number v-model="model.taskNum" :placeholder="$t('请输入任务数量')" style="width: 100%" />
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('稽核人')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="recheckUser">
              <a-input v-model="model.recheckUser" :placeholder="$t('请输入稽核人')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('稽核内容')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="recheckName">
              <a-input v-model="model.recheckName" :placeholder="$t('请输入稽核内容')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('稽核数量')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="recheckSum">
              <a-input-number v-model="model.recheckSum" :placeholder="$t('请输入稽核数量')" style="width: 100%" />
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('稽核编码')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="recheckNo">
              <!-- <j-search-select-tag v-model="model.recheckNo" dict="ot_recheck_item,recheckNo,recheckDesc,recheckRemark,recheck_no,recheck_desc,recheck_remark"  /> -->
             <a-input v-model="model.recheckNo" :placeholder="$t('请输入稽核编码')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('稽核描述')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="recheckDesc">
              <a-input v-model="model.recheckDesc" :placeholder="$t('请输入稽核描述')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('请上传图片')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="attr1">
              <j-image-upload v-model="model.attr1"></j-image-upload>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('稽核备注')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="recheckRemark">
              <a-input v-model="model.recheckRemark" :placeholder="$t('请输入稽核备注')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('状态')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="status">
              <!-- <a-input v-model="model.status" :placeholder="$t('请输入状态')"  ></a-input> -->
              <j-dict-select-tag v-model="model.status" dictCode="jh_status" :placeholder="$t('请选择')" />
            </a-form-model-item>
          </a-col>
          <!-- <a-col :span="span">
            <a-form-model-item ::label="$$t('t')('创建人')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="createBy">
              <a-input v-model="model.createBy" :placeholder="$t('请输入创建人')" style="width: 100%" />
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item ::label="$$t('t')('创建日期')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="createTime">
              <j-date v-model="model.createTime" :placeholder="$t('请选择创建日期')" style="width: 100%" />
            </a-form-model-item>
          </a-col> -->
        </a-row>
      </a-form-model>
</template>
    </j-form-container>
  </a-spin>
</template>

<script>

  import { httpAction, getAction } from '@/api/manage'
  import { validateDuplicateValue } from '@/utils/util'

  export default {
    name: 'OtRecheckTaskForm',
    components: {
    },
    props: {
      //表单禁用
      disabled: {
        type: Boolean,
        default: false,
        required: false
      }
    },
    data () {
      return {
        model:{
         },
        span:12,
        labelCol: {
          xs: { span: 24 },
          sm: { span: 8 },
        },
        wrapperCol: {
          xs: { span: 24 },
          sm: { span: 15 },
        },
        confirmLoading: false,
        validatorRules: {
        },
        url: {
          add: "/ot/otRecheckTask/add",
          edit: "/ot/otRecheckTask/edit",
          queryById: "/ot/otRecheckTask/queryById"
        }
      }
    },
    computed: {
      formDisabled() {
        return this.disabled
      },
    },
    created () {
       //备份model原始值
      this.modelDefault = JSON.parse(JSON.stringify(this.model));
    },
    methods: {
      add () {
        this.edit(this.modelDefault);
      },
      edit (record) {
        this.model = Object.assign({}, record);
        this.visible = true;
      },
      submitForm () {
        const that = this;
        // 触发表单验证
        this.$refs.form.validate(valid => {
          if (valid) {
            that.confirmLoading = true;
            let httpurl = '';
            let method = '';
            if(!this.model.id) {
              httpurl+=this.url.add;
              method = 'post';
            }else{
              httpurl+=this.url.edit;
               method = 'put';
            }
            httpAction(httpurl,this.model,method).then((res)=>{
              if(res.success) {
                that.$message.success(res.message);
                that.$emit('ok');
              }else{
                that.$message.warning(res.message);
              }
            }).finally(() => {
              that.confirmLoading = false;
            })
          }

        })
      },
      popupCallback(value,row) {
         this.model = Object.assign(this.model, row);
      },
    }
  }
</script>
