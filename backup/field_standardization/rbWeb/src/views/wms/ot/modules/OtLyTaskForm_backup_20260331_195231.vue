<template>
  <a-spin :spinning="confirmLoading">
    <j-form-container :disabled="formDisabled">
      <a-form-model ref="form" :model="model" :rules="validatorRules" slot="detail">
        <a-row>
          <a-col :span="span">
            <a-form-model-item :label="$t('任务单号')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="taskNo">
              <a-input v-model="model.taskNo" :placeholder="$t('请输入任务单号')"  :disabled="flag"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('任务类型')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="taskType">
              <a-input v-model="model.taskType" :placeholder="$t('请输入任务类型')" :disabled="flag" ></a-input>
            </a-form-model-item>
          </a-col>
          <!-- <a-col :span="span">
            <a-form-model-item :label="$t('子任务单号')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="itemTaskNo">
              <a-input v-model="model.itemTaskNo" :placeholder="$t('请输入子任务单号')"  :disabled="flag"></a-input>
            </a-form-model-item>
          </a-col> -->
          <!-- <a-col :span="span">
            <a-form-model-item :label="$t('子任务类型')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="itemTaskType">
              <a-input v-model="model.itemTaskType" :placeholder="$t('请输入子任务类型')"  :disabled="flag"></a-input>
            </a-form-model-item>
          </a-col> -->
          <a-col :span="span">
            <a-form-model-item :label="$t('关联单号')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="linkNo">
              <a-input v-model="model.linkNo" :placeholder="$t('请输入关联单号')" :disabled="flag" ></a-input>
            </a-form-model-item>
          </a-col>
          <!-- <a-col :span="span">
            <a-form-model-item :label="$t('关联类型')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="linkType">
              <a-input v-model="model.linkType" :placeholder="$t('请输入关联类型')"  :disabled="flag"></a-input>
            </a-form-model-item>
          </a-col> -->
          <!-- <a-col :span="span">
            <a-form-model-item :label="$t('关联行项目号')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="linkLineItemNo">
              <a-input v-model="model.linkLineItemNo" :placeholder="$t('请输入关联行项目号')" :disabled="flag" ></a-input>
            </a-form-model-item>
          </a-col> -->
          <!-- <a-col :span="span">
            <a-form-model-item :label="$t('请求人')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="reqUser">
              <a-input v-model="model.reqUser" :placeholder="$t('请输入请求人')"  :disabled="flag"></a-input>
            </a-form-model-item>
          </a-col> -->
          <!-- <a-col :span="span">
            <a-form-model-item :label="$t('请求人名称')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="reqUserName">
              <a-input v-model="model.reqUserName" :placeholder="$t('请输入请求人名称')" :disabled="flag" ></a-input>
            </a-form-model-item>
          </a-col> -->
          <!-- <a-col :span="span">
            <a-form-model-item :label="$t('操作人')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="operUser">
              <a-input v-model="model.operUser" :placeholder="$t('请输入操作人')" :disabled="flag" ></a-input>
            </a-form-model-item>
          </a-col> -->
          <!-- <a-col :span="span">
            <a-form-model-item :label="$t('操作人名称')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="operUserName">
              <a-input v-model="model.operUserName" :placeholder="$t('请输入操作人名称')" :disabled="flag" ></a-input>
            </a-form-model-item>
          </a-col> -->
          <!-- <a-col :span="span">
            <a-form-model-item :label="$t('供应商代码')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="suplyCode">
              <j-popup
                v-model="model.suplyCode"
                field="suplyCode"
                org-fields="supply_no,supply_zh_name"
                dest-fields="suplyCode,suplyName"
                code="base_supply"
                :multi="true"
                :disabled="flag"
                @input="popupCallback"
                />
            </a-form-model-item>
          </a-col> -->
          <!-- <a-col :span="span">
            <a-form-model-item :label="$t('供应商名称')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="suplyName">
              <a-input v-model="model.suplyName" :placeholder="$t('请输入供应商名称')" :disabled="flag" ></a-input>
            </a-form-model-item>
          </a-col> -->
          <a-col :span="span">
            <a-form-model-item :label="$t('物料件号')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="goodsNo">
              <j-popup
                v-model="model.goodsNo"
                field="goodsNo"
                org-fields="goods_no,goods_name"
                dest-fields="goodsNo,goodsName"
                code="base_goods"
                :multi="true"
                :disabled="flag"
                @input="popupCallback"
                />
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('物料名称')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="goodsName">
              <a-input v-model="model.goodsName" :placeholder="$t('请输入物料名称')" :disabled="flag" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('单位')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="unit">
              <a-input v-model="model.unit" :placeholder="$t('请输入单位')"  :disabled="flag"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('生产日期')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="imBatchNo">
              <a-input v-model="model.imBatchNo" :placeholder="$t('请输入生产日期')" :disabled="flag" ></a-input>
            </a-form-model-item>
          </a-col>
          <!-- <a-col :span="span">
            <a-form-model-item :label="$t('供应商总库存')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="supStock">
              <a-input-number v-model="model.supStock" :placeholder="$t('请输入供应商总库存')" :disabled="flag" style="width: 100%" />
            </a-form-model-item>
          </a-col> -->
          <!-- <a-col :span="span">
            <a-form-model-item :label="$t('批次数量')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="batchStock">
              <a-input-number v-model="model.batchStock" :placeholder="$t('请输入批次数量')" :disabled="flag" style="width: 100%" />
            </a-form-model-item>
          </a-col> -->
          <!-- <a-col :span="span">
            <a-form-model-item :label="$t('总数量')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="orderSum">
              <a-input-number v-model="model.orderSum" :placeholder="$t('请输入总数量')" :disabled="flag" style="width: 100%" />
            </a-form-model-item>
          </a-col> -->
          <a-col :span="span">
            <a-form-model-item :label="$t('不合格数量')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="ngNum">
              <a-input-number v-model="model.ngNum" :placeholder="$t('请输入不合格数量')" style="width: 100%" />
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('需回收数量')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="returnSum">
              <a-input-number v-model="model.returnSum" :placeholder="$t('请输入需回收数量')" style="width: 100%" />
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('责任单位编码')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="relDepNo">
              <j-popup
                v-model="model.relDepNo"
                field="relDepNo"
                org-fields="rel_dep_no,rel_dep_name"
                dest-fields="relDepNo,relDepName"
                code="ot_ly_reldep"
                :multi="true"
                @input="popupCallback"
                :placeholder="$t('请选择')"
                />
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('责任单位名称')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="relDepName">
              <a-input v-model="model.relDepName" :placeholder="$t('请输入责任单位名称')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('不良原因编码')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="ngNo">
              <j-search-select-tag v-model="model.ngNo" dict="ot_ly_ngreason,ngNo,ngDesc,ng_no,ng_desc" :placeholder="$t('请选择')" />
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('不良原因名称')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="ngDesc">
              <a-input v-model="model.ngDesc" :placeholder="$t('请输入不良原因名称')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('处理建议编码')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="operNo">
              <j-popup
                v-model="model.operNo"
                field="operNo"
                org-fields="oper_no,oper_desc"
                dest-fields="operNo,operDesc"
                code="ot_ly_oper"
                :multi="true"
                @input="popupCallback"
                :placeholder="$t('请选择')"
                />
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('处理建议名称')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="operDesc">
              <a-input v-model="model.operDesc" :placeholder="$t('请输入处理建议名称')" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('不合格描述')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="ngOperDesc">
              <a-input v-model="model.ngOperDesc" :placeholder="$t('请输入不合格描述')" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('状态')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="status">
              <!-- <a-input v-model="model.status" :placeholder="$t('请输入状态')"  ></a-input> -->
              <j-dict-select-tag v-model="model.status" dictCode="task_status" :disabled="flag" :placeholder="$t('请选择')" />
            </a-form-model-item>
          </a-col>
          <!-- <a-col :span="span">
            <a-form-model-item :label="$t('创建日期')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="createTime">
              <j-date :placeholder="$t('请选择')" v-model="model.createTime"  style="width: 100%" :disabled="flag"/>
            </a-form-model-item>
          </a-col> -->
          <a-col :span="span">
            <a-form-model-item :label="$t('确认收货数量')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="completeNum">
              <a-input-number v-model="model.completeNum" :placeholder="$t('请输入收货数量')" style="width: 100%" />
            </a-form-model-item>
          </a-col>
          <!-- <a-col :span="span">
            <a-form-model-item ::label="$$t('t')('创建人')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="createBy">
              <a-input v-model="model.createBy" ::placeholder="$t$t('('')请输入创建人')" style="width: 100%" />
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item ::label="$$t('t')('创建日期')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="createTime">
              <j-date v-model="model.createTime" ::placeholder="$t$t('('')请选择创建日期')" style="width: 100%" />
            </a-form-model-item>
          </a-col> -->
        </a-row>
      </a-form-model>
    </j-form-container>
  </a-spin>
</template>

<script>

  import { httpAction, getAction } from '@/api/manage'
import OperateGuidance from '@/components/OperateGuidance'
import { loadGuidanceConfig } from '@/config/operateGuidance'
  import { validateDuplicateValue } from '@/utils/util'

  export default {
    name: 'OtLyTaskForm',
    components: {
    },
    props: {
      //表单禁用
      disabled: {
        type: Boolean,
        default: false,
        required: false
      },
      flag: {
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
          sm: { span: 16 },
        },
        confirmLoading: false,
        validatorRules: {
        },
        url: {
          add: "/ot/otLyTask/add",
          edit: "/ot/otLyTask/edit",
          queryById: "/ot/otLyTask/queryById"
        }
      }
    },
    computed: {
      formDisabled(){
        return this.disabled
      },
    }  },
  async mounted() {
    // Dynamically load operation guidance config
    this.guidanceConfig = await loadGuidanceConfig('SRC_VIEWS_WMS_OT_MODULES_OTLYTASKFORM')
    
    // Keep original image loading logic
    getOperateList('src\views\wms\ot\modules\OtLyTaskForm.vue').then((res) => {
      this.imgUrl = res
    })
  },
  created() {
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
            if(!this.model.id){
              httpurl+=this.url.add;
              method = 'post';
            }else{
              httpurl+=this.url.edit;
               method = 'put';
            }
            httpAction(httpurl,this.model,method).then((res)=>{
              if(res.success){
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
      popupCallback(value,row){
         this.model = Object.assign(this.model, row);
      },
    }
  }
</script>