<template>
  <a-spin :spinning="confirmLoading">
    <j-form-container :disabled="formDisabled">
      <template v-slot:detail>
<a-form-model ref="form" :model="model" :rules="validatorRules" >
        <a-row>
          <a-col :span="span">
            <a-form-model-item label="处理单号" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="operTaskNo">
              <a-input v-model="model.operTaskNo" placeholder="请输入处理单号"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item label="处理子单号" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="operITaskNo">
              <a-input v-model="model.operITaskNo" placeholder="请输入处理子单号"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item label="盛具ID" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="containerId">
              <a-input v-model="model.containerId" placeholder="请输入盛具ID"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item label="盛具编码" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="containerCode">
              <a-input v-model="model.containerCode" placeholder="请输入盛具编码"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item label="任务数量" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="taskNum">
              <a-input-number v-model="model.taskNum" placeholder="请输入任务数量" style="width: 100%" />
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item label="任务单号" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="taskNo">
              <j-popup
                v-model="model.taskNo"
                field="taskNo"
                org-fields="task_no,task_type,item_task_no,item_task_type,source_type,source_storage,tar_type,tar_storage,container_type"
                dest-fields="taskNo,taskType,itemTaskNo,itemTaskType,sourceType,sourceStorage,tarType,tarStorage,containerType"
                code="ot_cont_task"
                :multi="true"
                @input="popupCallback"
                />
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item label="任务类型" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="taskType">
              <a-input v-model="model.taskType" placeholder="请输入任务类型"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item label="子任务单号" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="itemTaskNo">
              <a-input v-model="model.itemTaskNo" placeholder="请输入子任务单号"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item label="子任务类型" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="itemTaskType">
              <a-input v-model="model.itemTaskType" placeholder="请输入子任务类型"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item label="源类型" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="sourceType">
              <a-input v-model="model.sourceType" placeholder="请输入源类型"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item label="源仓位" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="sourceStorage">
              <a-input v-model="model.sourceStorage" placeholder="请输入源仓位"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item label="目标类型" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="tarType">
  <j-dict-select-tag v-model="model.tarType" dictCode="conf_stor_type,stor_type_name,stor_type_no" :placeholder="$t('请选择')"  :disabled="formDisabled" />
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item label="目标仓位" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="bakTime">
              <j-date placeholder="请选择目标仓位"  v-model="model.bakTime" :show-time="true" date-format="YYYY-MM-DD HH:mm:ss" style="width: 100%" />
            </a-form-model-item>
          </a-col>
          <!-- <a-col :span="span">
            <a-form-model-item :label="$t('创建人')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="createBy">
              <a-input v-model="model.createBy" :placeholder="$t('请输入创建人')" style="width: 100%" />
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('创建日期')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="createTime">
              <j-date v-model="model.createTime" :placeholder="$t('请选择创建日期')" style="width: 100%" />
            </a-form-model-item>
          </a-col> -->
          <a-col :span="span">
            <a-form-model-item label="备注" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="remark">
              <a-textarea v-model="model.remark" rows="1" placeholder="请输入备注" />
            </a-form-model-item>
          </a-col>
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
    name: 'OtContTaskOperForm',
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
          sm: { span: 16 },
        },
        confirmLoading: false,
        validatorRules: {
        },
        url: {
          add: "/ot/otContTaskOper/add",
          edit: "/ot/otContTaskOper/edit",
          queryById: "/ot/otContTaskOper/queryById"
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
