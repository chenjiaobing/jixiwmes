<template>
  <a-spin :spinning="confirmLoading">
    <j-form-container :disabled="formDisabled">
      <template v-slot:detail>
<a-form-model ref="form" :model="model" :rules="validatorRules" >
        <a-row>
          <a-col :span="span">
            <a-form-model-item :label="$t('用户编号')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="appuserCode">
              <j-popup
                v-model="model.appuserCode"
                field="appuserCode"
                org-fields="username,realname"
                dest-fields="appuserCode,appuserName"
                code="sys_user"
                :multi="false"
                @input="popupCallback"
                />
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('用户名称')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="appuserName">
              <a-input v-model="model.appuserName" :placeholder="$t('请输入用户名称')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('角色id')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="approleId">
              <j-popup
                v-model="model.approleId"
                field="approleId"
                org-fields="id,approle_code,approle_name"
                dest-fields="approleId,approleCode,approleName"
                code="wms_app_role"
                :multi="true"
                @input="popupCallback"
                />
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('角色编号')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="approleCode">
              <a-input v-model="model.approleCode" :placeholder="$t('请输入角色编号')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('角色名称')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="approleName">
              <a-input v-model="model.approleName" :placeholder="$t('请输入角色名称')"  ></a-input>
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
    name: 'WmsAppUserForm',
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
          sm: { span: 5 },
        },
        wrapperCol: {
          xs: { span: 24 },
          sm: { span: 16 },
        },
        confirmLoading: false,
        validatorRules: {
        },
        url: {
          add: "/wmsapp/wmsAppUser/add",
          edit: "/wmsapp/wmsAppUser/edit",
          queryById: "/wmsapp/wmsAppUser/queryById"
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
