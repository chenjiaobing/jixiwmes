<template>
  <a-spin :spinning="confirmLoading">
    <j-form-container :disabled="formDisabled">
      <template v-slot:detail>
<a-form-model ref="form" :model="model" :rules="validatorRules" >
        <a-row>
          <a-col :span="span">
            <a-form-model-item :label="$t('费用编号')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="costNo">
              <a-input v-model="model.costNo" :placeholder="$t('请输入费用编号')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('费用名称')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="costName">
              <a-input v-model="model.costName" :placeholder="$t('请输入费用名称')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('费用描述')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="costDesc">
              <a-input v-model="model.costDesc" :placeholder="$t('请输入费用描述')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('来源类型编号')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="costSNo">
              <j-search-select-tag @change="costSNoChange" v-model="model.costSNo" :placeholder="$t('请选择用户名称')"  dict="bms_cs_type,cost_s_name,cost_s_no" />
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('来源类型名称')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="costSName">
              <a-input v-model="model.costSName" :placeholder="$t('请输入来源类型名称')"  disabled ></a-input>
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
    name: 'BmsCostForm',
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
          sm: { span: 7 },
        },
        wrapperCol: {
          xs: { span: 24 },
          sm: { span: 16 },
        },
        confirmLoading: false,
        validatorRules: {
          costNo: [
            { required: true, message: '请输入费用编号!'},
         ],
         costName: [
            { required: true, message: '请输入费用名称!'},
         ],
        },
        url: {
          add: "/bms/bmsCost/add",
          edit: "/bms/bmsCost/edit",
          queryById: "/bms/bmsCost/queryById"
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
      costSNoChange(e,v) {
        this.model.costSName = v
      },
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
