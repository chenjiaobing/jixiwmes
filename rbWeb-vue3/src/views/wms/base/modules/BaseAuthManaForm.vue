<template>
  <a-spin :spinning="confirmLoading">
    <j-form-container :disabled="formDisabled">
      <template v-slot:detail>
<a-form-model ref="form" :model="model" :rules="validatorRules" >
        <a-row>
          <a-col :span="12">
            <a-form-model-item :label="$t('归属单位编号')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="belUnitNo">
              <j-popup
                v-model="model.belUnitNo"
                field="belUnitNo"
                org-fields="supply_no,supply_zh_name"
                dest-fields="belUnitNo,belUnitName"
                code="base_supply"
                :multi="false"
                @input="popupCallback"
                :placeholder="$t('请选择')"
                />
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('归属单位名称')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="belUnitName">
              <a-input v-model="model.belUnitName" :placeholder="$t('请输入归属单位名称')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <!-- <a-col :span="12">
            <a-form-model-item :label="$t('授权人编号')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="authNo">
              <a-input v-model="model.authNo" :placeholder="$t('请输入授权人编号')"  ></a-input>
            </a-form-model-item>
          </a-col> -->
          <a-col :span="12">
            <a-form-model-item :label="$t('授权人姓名')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="authName">
              <a-input v-model="model.authName" :placeholder="$t('请输入授权人姓名')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('类型')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="authType">
              <!-- <a-input v-model="model.authType" :placeholder="$t('请输入类型')"  ></a-input> -->
               <j-dict-select-tag type="list" v-model="model.authType"  dictCode="auth_type" :placeholder="$t('请选择类型')" />
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('联系方式')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="contact">
              <a-input v-model="model.contact" :placeholder="$t('请输入联系方式')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('身份证')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="idCard">
              <a-input v-model="model.idCard" :placeholder="$t('请输入身份证')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <!-- <a-col :span="12">
            <a-form-model-item :label="$t('身份证照片')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="photo">
              <j-image-upload isMultiple  v-model="model.photo" ></j-image-upload>
              <j-image-upload v-model="model.photo"  ></j-image-upload>
            </a-form-model-item>
          </a-col> -->
          <a-col :span="12">
            <a-form-model-item :label="$t('授权业务')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="authBusi">
              <!-- <a-input v-model="model.authBusi" :placeholder="$t('请输入授权业务')"  ></a-input> -->
              <j-multi-select-tag
                v-model="model.authBusi"
                dictCode="auth_business"
                :placeholder="$t('请选择授权业务')">
              </j-multi-select-tag>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('授权日期')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="authDate">
              <j-date :placeholder="$t('请选择授权日期')"  v-model="model.authDate" :show-time="true" date-format="YYYY-MM-DD HH:mm:ss" style="width: 100%" />
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('授权到期日')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="authExpi">
              <j-date :placeholder="$t('请选择授权到期日')"  v-model="model.authExpi" :show-time="true" date-format="YYYY-MM-DD HH:mm:ss" style="width: 100%" />
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('附件')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="authAtta">
              <!-- <a-input v-model="model.authAtta" :placeholder="$t('请输入附件')"  ></a-input> -->
              <j-upload v-model="model.authAtta" :text="text"></j-upload>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('备注')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="remark">
              <a-input v-model="model.remark" :placeholder="$t('请输入备注')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <!-- <a-col :span="12">
            <a-form-model-item :label="$t('是否删除')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="isDel">
              <a-input-number v-model="model.isDel" :placeholder="$t('请输入是否删除')" style="width: 100%" />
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
    name: 'BaseAuthManaForm',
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
         text:this.$t('点击上传授权委托书'),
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
           belUnit: [
              { required: true, message: '请输入归属单位!'},
           ],
           belUnitNo: [
              { required: true, message: '请输入归属单位编号!'},
           ],
           belUnitName: [
              { required: true, message: '请输入归属单位名称!'},
           ],
           authNo: [
              { required: true, message: '请输入授权人编号!'},
           ],
           authName: [
              { required: true, message: '请输入授权人姓名!'},
           ],
           authType: [
              { required: true, message: '请输入类型!'},
           ],
           contact: [
              { required: true, message: '请输入联系方式!'},
           ],
           idCard: [
              { required: true, message: '请输入身份证!'},
           ],
           photo: [
              { required: true, message: '请输入身份证照片!'},
           ],
           authBusi: [
              { required: true, message: '请输入授权业务!'},
           ],
           authDate: [
              { required: true, message: '请输入授权日期!'},
           ],
           authExpi: [
              { required: true, message: '请输入授权到期日!'},
           ],
           authAtta: [
              { required: true, message: '请上传附件!'},
           ],
        },
        url: {
          add: "/base/baseAuthMana/add",
          edit: "/base/baseAuthMana/edit",
          queryById: "/base/baseAuthMana/queryById"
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
