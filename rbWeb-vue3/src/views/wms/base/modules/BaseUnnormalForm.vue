<template>
  <a-spin :spinning="confirmLoading">
    <j-form-container :disabled="formDisabled">
      <template v-slot:detail>
<a-form-model ref="form" :model="model" :rules="validatorRules" >
        <a-row>
          <a-col :span="12">
            <a-form-model-item :label="$t('异常名称')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="unnormalName">
              <a-input v-model="model.unnormalName" :placeholder="$t('请输入异常名称')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('任务类型')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="taskType">
              <j-dict-select-tag type="list" v-model="model.taskType" dictCode="operation" :placeholder="$t('请选择任务类型')" />
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('异常说明')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="unnormalDesc">
              <a-textarea v-model="model.unnormalDesc" rows="1" :placeholder="$t('请输入异常说明')" />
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
    name: 'BaseUnnormalForm',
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
              { required: true, message: '请输入异常编号!'},
             { validator: (rule, value, callback) => validateDuplicateValue('base_unnormal', 'unnormal_no', value, this.model.id, callback)},

           ],
           unnormalName: [
              { required: true, message: '请输入异常名称!'},
           ],
           taskType: [
              { required: true, message: '请输入任务类型不能为空!'},
           ],
        },
        url: {
          add: "/base/baseUnnormal/add",
          edit: "/base/baseUnnormal/edit",
          queryById: "/base/baseUnnormal/queryById"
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
