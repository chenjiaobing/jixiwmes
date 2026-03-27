<template>
  <a-spin :spinning="confirmLoading">
    <j-form-container :disabled="false">
      <template v-slot:detail>
<a-form-model ref="form" :model="model" :rules="validatorRules" >
        <a-row>
          <!-- <a-col :span="12"> -->
            <!-- <a-form-model-item :label="$t('附件类型')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="fileType">
              <a-input v-model="model.fileType" :placeholder="$t('请输入附件类型')"  ></a-input> -->
              <!-- <j-search-select-tag v-model="model.fileType" dict="conf_mat_stor_type_marked,mat_stor_type_desc,mat_stor_type_no" :placeholder="$t('请选择附件类型')"  /> -->
            <!-- </a-form-model-item>
          </a-col> -->
          <!-- <a-col :span="12">
            <a-form-model-item :label="$t('附件名称')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="fileName">
              <a-input v-model="model.fileName" :placeholder="$t('请输入附件名称')"  ></a-input>
            </a-form-model-item>
          </a-col> -->
          <a-col :span="span">
            <a-form-model-item :label="$t('附件地址')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="fileAddr">
              <!-- <a-input v-model="model.fileAddr" :placeholder="$t('请输入文件类型')"  ></a-input> -->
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
                    请上传附件地址
                 </a-button>
            </a-upload> -->
            <j-upload v-model="model.fileAddr" ></j-upload>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('关联行项目号')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="linkLineItemNo" v-if="status == '0'">
              <a-input v-model="model.linkLineItemNo" :placeholder="$t('请输入关联行项目号')"  :disabled="true"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('关联单号')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="linkNo">
              <a-input v-model="model.linkNo" :placeholder="$t('请输入关联单号')"  :disabled="true"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('关联类型')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="linkType">
              <a-input v-model="model.linkType" :placeholder="$t('请输入关联类型')" :disabled="true" ></a-input>
              <!-- <j-search-select-tag v-model="model.linkType" dict="conf_mat_stor_type_marked,mat_stor_type_desc,mat_stor_type_no" :placeholder="$t('请选择关联类型')"  /> -->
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
    name: 'BusiAttchForm',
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
         attchNO:'',
         attchLineNo:'',
         attchType:'',
         status:0,
         span:12,
        labelCol: {
          xs: { span: 24 },
          sm: { span: 7 },
        },
        wrapperCol: {
          xs: { span: 24 },
          sm: { span: 12 },
        },
        imgArr:[],
        confirmLoading: false,
        validatorRules: {
           linkNo: [
              { required: true, message: '请输入关联单号!'},
           ],
        },
        url: {
          add: "/busi/busiAttch/add",
          edit: "/busi/busiAttch/edit",
          queryById: "/busi/busiAttch/queryById",
          list: "/busi/busiAttch/list"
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
      edit (record,type) {
        const that = this;
        if(type == 2) {
          that.attchNO = record.unnarmalNo,
          that.attchType = record.unnarmalType
          that.status = 1
        }
        if(type == 1) {
          that.attchNO = record.linkNo,
          that.attchLineNo = record.lineItemNo,
          that.attchType = record.linkType
        }
        if(type) {
        getAction(this.url.list,{
            linkNo: that.attchNO,
            linkLineItemNo: that.attchLineNo,
            linkType: that.attchType
          }).then((res)=>{
              if(res.success) {
                let arr = res.result.records
                if(arr && arr.length > 0) {
                  that.model = Object.assign({}, arr[0]);
                  that.visible = true;
                }else{
                  let item = {
                    linkNo: that.attchNO,
                    linkLineItemNo: that.attchLineNo,
                    linkType:that.attchType
                  }
                  that.model = Object.assign({}, item);
                  that.visible = true;
                }
              }else{
                that.$message.warning(res.message);
              }
            }).finally(() => {
              that.confirmLoading = false;
            })
        }else{
          this.model = Object.assign({}, record);
          this.visible = true;
        }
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
