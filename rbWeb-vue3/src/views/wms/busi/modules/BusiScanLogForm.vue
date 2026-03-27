<template>
  <a-spin :spinning="confirmLoading">
    <j-form-container :disabled="formDisabled">
      <template v-slot:detail>
<a-form-model ref="form" :model="model" :rules="validatorRules" >
        <a-row>
          <a-col :span="12">
            <a-form-model-item :label="$t('扫描类型')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="scanType">
              <!-- <a-input v-model="model.scanType" :placeholder="$t('请输入扫描类型')"  ></a-input> -->
              <j-dict-select-tag type="list" v-model="model.scanType" dictCode="scan_type" :placeholder="$t('请选择扫描类型')" />
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('标签类型')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="markType">
              <!-- <a-input v-model="model.markType" :placeholder="$t('请输入标签类型')"  ></a-input> -->
              <j-dict-select-tag type="list" v-model="model.markType" dictCode="tag_type" :placeholder="$t('请选择标签类型')" />
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('标签编码')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="markNo">
              <a-input v-model="model.markNo" :placeholder="$t('请输入标签编码')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('硬件设备ID')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="macId">
              <a-input v-model="model.macId" :placeholder="$t('请输入硬件设备ID')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('操作结果')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="operResult">
              <!-- <a-input v-model="model.operResult" :placeholder="$t('请输入操作结果')"  ></a-input> -->
              <j-dict-select-tag type="list" v-model="model.operResult" dictCode="operate_result" :placeholder="$t('请选择操作结果')" />
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('关联单号')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="linkNo">
              <a-input v-model="model.linkNo" :placeholder="$t('请输入关联单号')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('关联类型')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="linkType">
              <!-- <a-input v-model="model.linkType" :placeholder="$t('请输入关联类型')"  ></a-input> -->
              <j-dict-select-tag type="list" v-model="model.linkType" dictCode="link_type" :placeholder="$t('请选择关联类型')" />
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('关联行项目号')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="linkLineItemNo">
              <a-input v-model="model.linkLineItemNo" :placeholder="$t('请输入关联行项目号')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('创建人')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="createBy">
              <a-input v-model="model.createBy" :placeholder="$t('请输入创建人')" style="width: 100%" />
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('创建日期')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="createTime">
              <j-date v-model="model.createTime" :placeholder="$t('请选择创建日期')" style="width: 100%" />
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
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
    name: 'BusiScanLogForm',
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
          sm: { span: 6 },
        },
        wrapperCol: {
          xs: { span: 24 },
          sm: { span: 16 },
        },
        confirmLoading: false,
        validatorRules: {
        },
        url: {
          add: "/busi/busiScanLog/add",
          edit: "/busi/busiScanLog/edit",
          queryById: "/busi/busiScanLog/queryById"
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
