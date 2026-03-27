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
              <!-- <a-input v-model="model.taskType" :placeholder="$t('请输入任务类型')"  ></a-input> -->
              <j-dict-select-tag :placeholder="$t('请选择任务类型')" v-model="model.taskType" dictCode="operation"/>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('子任务单号')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="itemTaskNo">
              <a-input v-model="model.itemTaskNo" :placeholder="$t('请输入子任务单号')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('子任务类型')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="itemTaskType">
              <!-- <a-input v-model="model.itemTaskType" :placeholder="$t('请输入子任务类型')"  ></a-input> -->
              <j-dict-select-tag :placeholder="$t('请选择子任务类型')" v-model="model.itemTaskType" dictCode="operation"/>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('关联单号')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="linkNo">
              <a-input v-model="model.linkNo" :placeholder="$t('请输入关联单号')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('关联类型')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="linkType">
              <!-- <a-input v-model="model.linkType" :placeholder="$t('请输入关联类型')"  ></a-input> -->
              <j-dict-select-tag :placeholder="$t('请选择关联类型')" v-model="model.linkType" dictCode="link_type"/>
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
            <a-form-model-item :label="$t('维修区编码')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="rpAreaNo">
              <j-popup
                v-model="model.rpAreaNo"
                field="rpAreaNo"
                org-fields="rp_area_no,rp_area_name"
                dest-fields="rpAreaNo,rpAreaName"
                code="ot_mac_area"
                :multi="true"
                @input="popupCallback"
                />
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('维修区名称')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="rpAreaName">
              <a-input v-model="model.rpAreaName" :placeholder="$t('请输入维修区名称')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('设备编码')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="macNo">
              <j-popup
                v-model="model.macNo"
                field="macNo"
                org-fields="mac_no,mac_name"
                dest-fields="macNo,macName"
                code="base_device"
                :multi="true"
                @input="popupCallback"
                />
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('设备名称')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="macName">
              <a-input v-model="model.macName" :placeholder="$t('请输入设备名称')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('预计完成时长')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="taskStdTime">
              <a-input v-model="model.taskStdTime" :placeholder="$t('请输入预计完成时长')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('故障原因编码')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="macNgNo">
              <j-popup
                v-model="model.macNgNo"
                field="macNgNo"
                org-fields="mac_ng_no,mac_ng_desc"
                dest-fields="macNgNo,macNgDesc"
                code="ot_mac_ngreason"
                :multi="true"
                @input="popupCallback"
                />
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('故障原因描述')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="macNgDesc">
              <a-input v-model="model.macNgDesc" :placeholder="$t('请输入故障原因描述')"  ></a-input>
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
            <a-form-model-item :label="$t('状态')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="status">
              <!-- <a-input v-model="model.status" :placeholder="$t('请输入状态')"  ></a-input> -->
              <!-- <j-dict-select-tag v-model="model.status" dictCode="task_status" :placeholder="$t('请选择')" /> -->
              <j-dict-select-tag v-model="model.status" dictCode="jh_status" :placeholder="$t('请选择')" />
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('备注')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="remark">
              <a-textarea v-model="model.remark" rows="1" :placeholder="$t('请输入备注')" />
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
    name: 'OtMacTaskForm',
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
          add: "/ot/otMacTask/add",
          edit: "/ot/otMacTask/edit",
          queryById: "/ot/otMacTask/queryById"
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
