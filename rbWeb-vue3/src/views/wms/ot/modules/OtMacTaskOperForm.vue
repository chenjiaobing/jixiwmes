<template>
  <a-spin :spinning="confirmLoading">
    <j-form-container :disabled="formDisabled">
      <template v-slot:detail>
<a-form-model ref="form" :model="model" :rules="validatorRules" >
        <a-row>
          <a-col :span="span">
            <a-form-model-item :label="$t('处理单号')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="operTaskNo">
              <a-input v-model="model.operTaskNo" :placeholder="$t('请输入处理单号')"  :disabled="flag"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('处理子单号')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="operITaskNo">
              <a-input v-model="model.operITaskNo" :placeholder="$t('请输入处理子单号')"  :disabled="flag"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('项目类型')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="itemTypeNo">
              <j-popup
                v-model="model.itemTypeNo"
                field="itemTypeNo"
                org-fields="item_type_no,item_type_name"
                dest-fields="itemTypeNo,itemTypeName"
                code="ot_mac_oper_item"
                :multi="true"
                :disabled="flag"
                @input="popupCallback"
                />
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('项目名称')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="itemTypeName">
              <a-input v-model="model.itemTypeName" :placeholder="$t('请输入项目名称')" :disabled="flag" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('项目费用')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="itemTypeCost">
              <a-input-number v-model="model.itemTypeCost" :placeholder="$t('请输入项目费用')"  style="width: 100%" />
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('任务单号')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="taskNo">
              <a-input v-model="model.taskNo" :placeholder="$t('请输入任务单号')" :disabled="flag" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('任务类型')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="taskType">
              <a-input v-model="model.taskType" :placeholder="$t('请输入任务类型')" :disabled="flag" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('子任务单号')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="itemTaskNo">
              <a-input v-model="model.itemTaskNo" :placeholder="$t('请输入子任务单号')" :disabled="flag" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('子任务类型')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="itemTaskType">
              <a-input v-model="model.itemTaskType" :placeholder="$t('请输入子任务类型')" :disabled="flag" ></a-input>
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
            <a-form-model-item :label="$t('备注')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="remark">
              <a-input v-model="model.remark" :placeholder="$t('请输入备注')" :disabled="flag" ></a-input>
            </a-form-model-item>
          </a-col>
           <a-col :span="span">
            <a-form-model-item :label="$t('请上传图片')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="attr1">
              <j-image-upload v-model="model.attr1"></j-image-upload>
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
    name: 'OtMacTaskOperForm',
    components: {
    },
    props: {
      //表单禁用
      disabled: {
        type: Boolean,
        default: false,
        required: false
      },
      flag: {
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
          sm: { span: 7 },
        },
        wrapperCol: {
          xs: { span: 24 },
          sm: { span: 16 },
        },
        confirmLoading: false,
        validatorRules: {
        },
        url: {
          add: "/ot/otMacTaskOper/add",
          edit: "/ot/otMacTaskOper/edit",
          queryById: "/ot/otMacTaskOper/queryById"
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
