<template>
  <a-spin :spinning="confirmLoading">
    <j-form-container :disabled="formDisabled">
      <template v-slot:detail>
<a-form-model ref="form" :model="model" :rules="validatorRules" >
        <a-row>
          <a-col :span="span">
            <a-form-model-item :label="$t('合同编号')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="contNo">
              <a-input v-model="model.contNo" :placeholder="$t('请输入合同编号')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('合同名称')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="contName">
              <a-input v-model="model.contName" :placeholder="$t('请输入合同名称')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('合同类型')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="contType">
              <j-search-select-tag v-model="model.contType" dict="cont_type,cont_type_name,cont_type" :placeholder="$t('请选择合同类型')" />
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('关联对象类型')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="contRelType">
              <j-search-select-tag v-model="model.contRelType" dict="cont_rel_type,cont_rel_type_name,cont_rel_type" :placeholder="$t('请选择关联对象类型')" />
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('对象编号')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="contRelNo">
              <a-input v-model="model.contRelNo" :placeholder="$t('请输入对象编号')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('对象名称')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="contRelName">
              <a-input v-model="model.contRelName" :placeholder="$t('请输入对象名称')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('联系方式')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="contLxfs">
              <a-input v-model="model.contLxfs" :placeholder="$t('请输入联系方式')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('合同到期日')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="contDualdate">
              <!-- <a-input v-model="model.contDualdate" :placeholder="$t('请输入合同到期日')"  ></a-input> -->
              <j-date :placeholder="$t('请选择合同到期日')"  v-model="model.contDualdate" :show-time="false" date-format="YYYY-MM-DD HH:mm:ss" style="width: 100%" />
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('附件')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="contAtta">
              <!-- <a-textarea v-model="model.contAtta" rows="1" :placeholder="$t('请输入附件')" /> -->
              <!-- <a-upload
                  name="file"
                  :multiple="false"
                  :action="minioUploadAction"
                  :headers="tokenHeader"
                  :showUploadList="false"
                  :beforeUpload="beforeUpload"
                  @change="handleChange">
                <a-button>
                 <a-icon type="upload"/>
                    请上传附件
                 </a-button>
            </a-upload> -->
            <j-upload v-model="model.contAtta" ></j-upload>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('预警规则')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="contRuleNo">
              <!-- <a-input v-model="model.contRuleNo" :placeholder="$t('请输入预警规则')"  ></a-input> -->
              <j-search-select-tag v-model="model.contRuleNo"
               dict="cont_yj_rule,cont_yj_name,cont_yj"
               :placeholder="$t('请选择预警规则')"></j-search-select-tag>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('状态')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="status">
              <!-- <a-input v-model="model.status" :placeholder="$t('请输入状态')"  ></a-input> -->
              <j-dict-select-tag type="list" v-model="model.status" dictCode="process_status" :placeholder="$t('请选择状态')" />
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
    name: 'ContMainForm',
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
          contNo: [
              { required: true, message: '请输入合同编号!'},
           ],
           contName: [
              { required: true, message: '请输入合同名称!'},
           ],
           contType: [
              { required: true, message: '请选择合同类型!'},
           ],
           contRelType: [
              { required: true, message: '请选择关联对象类型!'},
           ],
           contRelNo: [
              { required: true, message: '请输入对象编号!'},
           ],
           contRelName: [
              { required: true, message: '请输入对象名称!'},
           ],
           contLxfs: [
              { required: true, message: '请输入联系方式!'},
           ],
           contDualdate: [
              { required: true, message: '请输入合同到期日!'},
           ],
           contAtta: [
              { required: true, message: '请上传附件!'},
           ],
        },
        url: {
          add: "/cont/contMain/add",
          edit: "/cont/contMain/edit",
          queryById: "/cont/contMain/queryById"
        }
      }
    },
    computed: {
      formDisabled() {
        return this.disabled
      },
      minioUploadAction() {
        return window._CONFIG['domianURL'] + this.url.minioUpload;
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
      beforeUpload(file) {
        var fileType = file.type;
        if (fileType === 'image') {
          if (fileType.indexOf('image') < 0) {
            this.$message.warning('请上传图片');
            return false;
          }
        } else if (fileType === 'file') {
          if (fileType.indexOf('image') >= 0) {
            this.$message.warning('请上传文件');
            return false;
          }
        }
        return true
      },
      handleChange(info) {
        if (info.file.status === 'done') {
          if (info.file.response.success) {
            this.loadData()
            this.$message.success(`${info.file.name} 上传成功!`);
          } else {
            this.$message.error(`${info.file.response.message}`);
          }
        } else if (info.file.status === 'error') {
          this.$message.error(`${info.file.response.message}`);
        }
      },
    }
  }
</script>
