<template>
  <a-spin :spinning="confirmLoading">
    <j-form-container :disabled="formDisabled">
      <template v-slot:detail>
<a-form-model ref="form" :model="model" :rules="validatorRules" >
        <a-row>
          <a-col :span="span">
            <a-form-model-item :label="$t('用户')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="printUser">
              <a-input v-model="model.printUser" :placeholder="$t('请输入用户')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('模板编号')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="tempNo">
              <a-input v-model="model.tempNo" :placeholder="$t('请输入模板编号')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('打印份数')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="printCopy">
              <a-input-number v-model="model.printCopy" :placeholder="$t('请输入打印份数')" style="width: 100%" />
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('打印时间')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="printTime">
              <j-date :placeholder="$t('请选择打印时间')"  v-model="model.printTime" :show-time="true" date-format="YYYY-MM-DD HH:mm:ss" style="width: 100%" />
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('打印状态')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="printStatus">
              <a-input v-model="model.printStatus" :placeholder="$t('请输入打印状态')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('打印地址')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="prtintUrl">
              <a-textarea v-model="model.prtintUrl" rows="1" :placeholder="$t('请输入打印地址')" />
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('数据JSON')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="printData">
              <a-textarea v-model="model.printData" rows="1" :placeholder="$t('请输入数据JSON')" />
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('重打标识')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="printCopyFlag">
              <a-input v-model="model.printCopyFlag" :placeholder="$t('请输入重打标识')"  ></a-input>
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
    name: 'PrintLogForm',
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
        },
        url: {
          add: "/print/printLog/add",
          edit: "/print/printLog/edit",
          queryById: "/print/printLog/queryById"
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
