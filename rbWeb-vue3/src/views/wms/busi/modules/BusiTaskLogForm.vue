<template>
  <a-spin :spinning="confirmLoading">
    <j-form-container :disabled="formDisabled">
      <template v-slot:detail>
<a-form-model ref="form" :model="model" :rules="validatorRules" >
        <a-row>
          <a-col :span="12">
            <a-form-model-item :label="$t('任务单号')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="taskNo">
              <a-input v-model="model.taskNo" :placeholder="$t('请输入任务单号')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item label="操作类型" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="operType">
              <!-- <a-input v-model="model.operType" placeholder="请输入操作类型"  ></a-input> -->
              <j-search-select-tag v-model="model.operType" dict="conf_mat_stor_type_marked,mat_stor_type_desc,mat_stor_type_no" placeholder="请选择操作类型"  />
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item label="发生数量" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="operNum">
              <a-input-number v-model="model.operNum" placeholder="请输入发生数量" style="width: 100%" />
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('操作人')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="operUser">
              <a-input v-model="model.operUser" placeholder="请输入操作人"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item label="操作时间" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="operTime">
              <j-date placeholder="请选择操作时间" v-model="model.operTime"  style="width: 100%" />
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item label="是否异常" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="isUnnormal">
              <!-- <a-input-number v-model="model.isUnnormal" placeholder="请输入是否异常" style="width: 100%" /> -->
              <j-dict-select-tag type="radio" v-model="model.isUnnormal" dictCode="is_select" placeholder="请选择是否异常" />
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item label="设备类型" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="macType">
              <!-- <a-input v-model="model.macType" placeholder="请输入设备类型"  ></a-input> -->
              <j-search-select-tag v-model="model.macType" dict="conf_mat_stor_type_marked,mat_stor_type_desc,mat_stor_type_no" placeholder="请选择设备类型"  />
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item label="设备编号" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="macNo">
              <a-input v-model="model.macNo" placeholder="请输入设备编号"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item label="条码类型" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="markType">
              <!-- <a-input v-model="model.markType" placeholder="请输入条码类型"  ></a-input> -->
              <j-search-select-tag v-model="model.markType" dict="conf_mat_stor_type_marked,mat_stor_type_desc,mat_stor_type_no" placeholder="请选择条码类型"  />
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item label="条码编号" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="markNo">
              <a-input v-model="model.markNo" placeholder="请输入条码编号"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('生产批次')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="produceBatchNo">
              <a-input v-model="model.produceBatchNo" placeholder="请输入生产批次"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('生产日期')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="imBatchNo">
              <a-input v-model="model.imBatchNo" placeholder="请输入生产日期"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('源仓位')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="sourceStorage">
              <!-- <a-input v-model="model.sourceStorage" placeholder="请输入源仓位"  ></a-input> -->
              <j-search-select-tag v-model="model.sourceStorage" dict="conf_mat_stor_type_marked,mat_stor_type_desc,mat_stor_type_no" placeholder="请选择源仓位"  />
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('目标仓位')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="tarStorage">
              <!-- <a-input v-model="model.tarStorage" placeholder="请输入目标仓位"  ></a-input> -->
              <j-search-select-tag v-model="model.tarStorage" dict="conf_mat_stor_type_marked,mat_stor_type_desc,mat_stor_type_no" placeholder="请选择目标仓位"  />
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('班次')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="workClass">
              <!-- <a-input v-model="model.workClass" placeholder="请输入班次"  ></a-input> -->
              <j-dict-select-tag type="list" v-model="model.workClass" dictCode="bc" placeholder="请选择班次" />
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('关联单号')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="linkNo">
              <a-input v-model="model.linkNo" placeholder="请输入关联单号"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('关联类型')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="linkType">
              <!-- <a-input v-model="model.linkType" placeholder="请输入关联类型"  ></a-input> -->
              <j-search-select-tag v-model="model.linkType" dict="conf_mat_stor_type_marked,mat_stor_type_desc,mat_stor_type_no" placeholder="请选择关联类型"  />
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('关联行项目号')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="linkLineItemNo">
              <a-input v-model="model.linkLineItemNo" placeholder="请输入关联行项目号"  ></a-input>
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
    name: 'BusiTaskLogForm',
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
           taskNo: [
              { required: true, message: '请输入任务单号!'},
           ],
        },
        url: {
          add: "/busi/busiTaskLog/add",
          edit: "/busi/busiTaskLog/edit",
          queryById: "/busi/busiTaskLog/queryById"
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
