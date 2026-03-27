<template>
  <a-spin :spinning="confirmLoading">
    <j-form-container :disabled="formDisabled">
      <template v-slot:detail>
<a-form-model ref="form" :model="model" :rules="validatorRules" >
        <a-row>
          <a-col :span="span">
            <a-form-model-item label="任务单号" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="taskNo">
              <a-input v-model="model.taskNo" placeholder="请输入任务单号"  ></a-input>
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
            <a-form-model-item label="关联单号" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="linkNo">
              <a-input v-model="model.linkNo" placeholder="请输入关联单号"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item label="关联类型" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="linkType">
              <a-input v-model="model.linkType" placeholder="请输入关联类型"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item label="关联行项目号" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="linkLineItemNo">
              <a-input v-model="model.linkLineItemNo" placeholder="请输入关联行项目号"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item label="请求人" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="reqUser">
              <a-input v-model="model.reqUser" placeholder="请输入请求人"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item label="请求人名称" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="reqUserName">
              <a-input v-model="model.reqUserName" placeholder="请输入请求人名称"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item label="操作人" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="operUser">
              <a-input v-model="model.operUser" placeholder="请输入操作人"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item label="操作人名称" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="operUserName">
              <a-input v-model="model.operUserName" placeholder="请输入操作人名称"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item label="盛具类型" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="containerType">
              <a-input v-model="model.containerType" placeholder="请输入盛具类型"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item label="任务数量" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="taskNum">
              <a-input-number v-model="model.taskNum" placeholder="请输入任务数量" style="width: 100%" />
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
              <a-input v-model="model.tarType" placeholder="请输入目标类型"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item label="目标仓位" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="tarStorage">
              <a-input v-model="model.tarStorage" placeholder="请输入目标仓位"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item label="状态" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="status">
              <!-- <a-input v-model="model.status" placeholder="请输入状态"  ></a-input> -->
              <j-dict-select-tag v-model="model.status" dictCode="task_status" placeholder="请选择" />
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
    name: 'OtContTaskForm',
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
          add: "/ot/otContTask/add",
          edit: "/ot/otContTask/edit",
          queryById: "/ot/otContTask/queryById"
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
    }
  }
</script>
