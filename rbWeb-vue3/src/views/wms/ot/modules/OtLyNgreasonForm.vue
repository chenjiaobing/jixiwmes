<template>
  <a-spin :spinning="confirmLoading">
    <j-form-container :disabled="formDisabled">
      <template v-slot:detail>
<a-form-model ref="form" :model="model" :rules="validatorRules" >
        <a-row>
          <a-col :span="span">
            <a-form-model-item :label="$t('领用类型')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="ngNo">
              <a-input v-model="model.attr5" :placeholder="$t('请输入不良原因编码')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('不良原因编码')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="ngNo">
              <a-input v-model="model.ngNo" :placeholder="$t('请输入不良原因编码')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('不良原因名称')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="ngDesc">
              <a-input v-model="model.ngDesc" :placeholder="$t('请输入不良原因名称')"  ></a-input>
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
    name: 'OtLyNgreasonForm',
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
          add: "/ot/otLyNgreason/add",
          edit: "/ot/otLyNgreason/edit",
          queryById: "/ot/otLyNgreason/queryById"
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
