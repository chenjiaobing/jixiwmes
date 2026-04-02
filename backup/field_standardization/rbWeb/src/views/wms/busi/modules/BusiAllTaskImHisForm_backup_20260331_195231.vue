<template>
  <a-spin :spinning="confirmLoading">
    <j-form-container>
      <a-form-model ref="form" :model="model" :rules="validatorRules" slot="detail">
        <a-row>
          <a-col :span="24">
          <a-form-item class="top-info">
            <span>{{$t('任务信息')}}</span>
          </a-form-item>
          </a-col>
          <!-- <div v-show="flag"> -->
          <a-col :span="span">
            <a-form-item :label="$t('任务单号')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="taskNo">
              <a-input v-model="model.taskNo" :placeholder="$t('请输入')" :disabled="formDisabled" ></a-input>
            </a-form-item>
          </a-col>
          <a-col :span="span" >
            <a-form-item :label="$t('供应商代码')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="suplyCode">
              <j-popup
                v-model="model.suplyCode"
                field="suplyCode"
                org-fields="supply_no,supply_zh_name"
                dest-fields="suplyCode,suplyName"
                code="base_supply"
                :disabled="formDisabled"
                :multi="false"
                @input="popupCallback"
              />
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item :label="$t('供应商名称')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="suplyName">
              <a-input v-model="model.suplyName" :placeholder="$t('请输入供应商名称')" :disabled="formDisabled" ></a-input>
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item :label="$t('物料件号')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="goodsNo">
              <j-popup
                v-model="model.goodsNo"
                field="goodsNo"
                org-fields="goods_no,goods_name,basic_unit"
                dest-fields="goodsNo,goodsName,taskUnit"
                code="base_goods"
                :disabled="formDisabled"
                :multi="true"
                @input="popupCallback"
              />
            </a-form-item>
          </a-col>
          <a-col :span="span" >
            <a-form-item :label="$t('物料名称')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="goodsName">
              <a-input v-model="model.goodsName" :placeholder="$t('请输入')" :disabled="formDisabled" ></a-input>
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item :label="$t('载具码')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="stackNo">
              <a-input v-model="model.stackNo" :placeholder="$t('请输入载具码')" :disabled="formDisabled" ></a-input>
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item :label="$t('任务类型')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="taskType">
              <!-- <a-input v-model="model.taskType" :placeholder="$t('请输入任务类型')"  ></a-input> -->
              <j-dict-select-tag v-model="model.taskType" dictCode="operation" :placeholder="$t('请选择')"  :disabled="formDisabled"/>
            </a-form-item>
          </a-col>
          <!-- <a-col :span="span">
            <a-form-item :label="$t('关联单号名称')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="linkName">
              <a-input v-model="model.linkName" :placeholder="$t('请输入')"  :disabled="formDisabled"></a-input>
            </a-form-item>
          </a-col> -->
          <a-col :span="span">
            <a-form-item :label="$t('源类型')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="sourceType">
              <!-- <a-input v-model="model.sourceType" :placeholder="$t('请输入源类型')"  ></a-input> -->
              <j-search-select-tag v-model="model.sourceType"
              dict="conf_mat_stor_type_marked,mat_stor_type_desc,mat_stor_type_no"
               :placeholder="$t('请选择')"
               :disabled="formDisabled"/>
            </a-form-item>
          </a-col>
            <a-col :span="span">
              <a-form-item :label="$t('源仓位')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="sourceStorage">
                <!-- <a-input v-model="model.sourceStorage" :placeholder="$t('请输入源仓位')"  ></a-input> -->
                <j-search-select-tag v-model="model.sourceStorage"
                dict="conf_mat_stor_type_marked,mat_stor_type_desc,mat_stor_type_no"
                 :placeholder="$t('请选择')"
                 :disabled="formDisabled"/>
              </a-form-item>
            </a-col>
            <a-col :span="span">
              <a-form-item :label="$t('目标类型')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="tarType">
  <j-dict-select-tag v-model="model.tarType" dictCode="conf_stor_type,stor_type_name,stor_type_no" :placeholder="$t('请选择')"  :disabled="formDisabled" />

              </a-form-item>
            </a-col>
            <a-col :span="span">
              <a-form-item :label="$t('目标仓位')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="tarStorage">
                <!-- <a-input v-model="model.tarStorage" :placeholder="$t('请输入目标仓位')"  ></a-input> -->
                <j-search-select-tag v-model="model.tarStorage"
                dict="conf_mat_stor_type_marked,mat_stor_type_desc,mat_stor_type_no"
                 :placeholder="$t('请选择')"
                 :disabled="formDisabled"/>
              </a-form-item>
            </a-col>
            <a-col :span="span">
              <a-form-item :label="$t('任务数量')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="taskNum">
                <a-input-number v-model="model.taskNum" :placeholder="$t('请输入')" style="width: 100%" :disabled="formDisabled"/>
              </a-form-item>
            </a-col>
            <a-col :span="span">
              <a-form-item :label="$t('任务单位')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="taskUnit">
                <!-- <a-input v-model="model.taskUnit" :placeholder="$t('请输入任务单位')"  ></a-input> -->
                <j-search-select-tag v-model="model.taskUnit"
                dict="conf_mat_stor_type_marked,mat_stor_type_desc,mat_stor_type_no"
                :placeholder="$t('请选择')"
                :disabled="formDisabled"/>
              </a-form-item>
            </a-col>
            <a-col :span="span">
              <a-form-item :label="$t('已完成数量')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="completeNum">
                <a-input-number v-model="model.completeNum" :placeholder="$t('请输入')" style="width: 100%" :disabled="formDisabled"/>
              </a-form-item>
            </a-col>
          <a-col :span="span">
            <a-form-item :label="$t('特殊库存')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="imGoodsType">
              <a-input v-model="model.imGoodsType" :placeholder="$t('请输入特殊库存')" :disabled="formDisabled" ></a-input>
            </a-form-item>
          </a-col>
            <a-col :span="span">
              <a-form-item :label="$t('单位是否转换')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="isChange">
                <j-dict-select-tag type="radio" v-model="model.isChange" dictCode="is_select" :placeholder="$t('请选择')" :disabled="formDisabled"/>
              </a-form-item>
            </a-col>
          <!-- </div> -->
        </a-row>
        <a-row>
          <a-col :span="24">
          <a-form-item class="top-info">
            <span>{{$t('班次时间')}}</span>
          </a-form-item>
          </a-col>
          <!-- <div v-show="flag1"> -->
            <a-col :span="span">
              <a-form-item :label="$t('班次')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="workClass">
                <!-- <a-input v-model="model.workClass" :placeholder="$t('请输入班次')"  ></a-input> -->
                <j-dict-select-tag type="list" v-model="model.workClass" dictCode="bc" :placeholder="$t('请选择')" :disabled="formDisabled"/>
              </a-form-item>
            </a-col>
            <a-col :span="span">
              <a-form-item :label="$t('请求人')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="reqUser">
                <a-input v-model="model.reqUser" :placeholder="$t('请输入')" :disabled="formDisabled" ></a-input>
              </a-form-item>
            </a-col>
            <a-col :span="span">
              <a-form-item :label="$t('请求时间')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="reqTime">
                <j-date :placeholder="$t('请选择')" v-model="model.reqTime"  style="width: 100%"
                :disabled="formDisabled"
                :show-time="false" date-format="YYYY-MM-DD HH:mm:ss"/>
              </a-form-item>
            </a-col>
            <a-col :span="span">
              <a-form-item :label="$t('操作人')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="operUser">
                <a-input v-model="model.operUser" :placeholder="$t('请输入')"  :disabled="formDisabled"></a-input>
              </a-form-item>
            </a-col>
            <a-col :span="span">
              <a-form-item :label="$t('最后操作时间')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="operTime">
                <j-date :placeholder="$t('请选择')" v-model="model.operTime"  style="width: 100%"
                :disabled="formDisabled"
                :show-time="false" date-format="YYYY-MM-DD HH:mm:ss"/>
              </a-form-item>
            </a-col>
            <a-col :span="span">
              <a-form-item :label="$t('标准工时（秒）')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="standardHour">
                <a-input-number v-model="model.standardHour" :placeholder="$t('请输入')" style="width: 100%" :disabled="formDisabled"/>
              </a-form-item>
            </a-col>
            <a-col :span="span">
              <a-form-item :label="$t('处理时限')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="limitHour">
                <a-input-number v-model="model.limitHour" :placeholder="$t('请输入')" style="width: 100%" :disabled="formDisabled"/>
              </a-form-item>
            </a-col>
            <a-col :span="span">
              <a-form-item :label="$t('任务优先级')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="priority">
                <!-- <a-input v-model="model.priority" :placeholder="$t('请输入任务优先级')"  ></a-input> -->
                <j-dict-select-tag v-model="model.priority" dictCode="priority_level" :placeholder="$t('请选择')" :disabled="formDisabled"/>
              </a-form-item>
            </a-col>
            <a-col :span="span">
              <a-form-item :label="$t('审核人')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="approUser">
                <a-input v-model="model.approUser" :placeholder="$t('请输入')" :disabled="formDisabled" ></a-input>
              </a-form-item>
            </a-col>
            <a-col :span="span">
              <a-form-item :label="$t('最后审核时间')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="approTime">
                <j-date :placeholder="$t('请选择')" v-model="model.approTime"  style="width: 100%" :disabled="formDisabled"
                :show-time="false" date-format="YYYY-MM-DD HH:mm:ss"/>
              </a-form-item>
            </a-col>
            <a-col :span="span">
              <a-form-item :label="$t('处理状态')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="dealStatus">
                 <a-input v-model="model.dealStatus" :placeholder="$t('请输入处理状态')"  ></a-input>
  <!--  <j-dict-select-tag v-model="model.dealStatus" dictCode="deal_status" :placeholder="$t('请选择')" :disabled="formDisabled"/>-->
              </a-form-item>
            </a-col>

  <a-col :span="span">
  <a-form-item :label="$t('凭证号')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="dealStatus">
  <a-input v-model="model.omsOrderid" :placeholder="$t('请输入凭证号')"  ></a-input>
  <!--  <j-dict-select-tag v-model="model.dealStatus" dictCode="deal_status" :placeholder="$t('请选择')" :disabled="formDisabled"/>-->
  </a-form-item>
  </a-col>
            <a-col :span="span">
              <a-form-item :label="$t('是否异常单')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="isUnnormal">
                <!-- <a-input-number v-model="model.isUnnormal" :placeholder="$t('请输入是否异常单')" style="width: 100%" /> -->
                <j-dict-select-tag type="radio" v-model="model.isUnnormal" dictCode="is_select" :placeholder="$t('请选择')" :disabled="formDisabled"/>
              </a-form-item>
            </a-col>
          <!-- </div> -->
        </a-row>
        <a-row>
          <a-col :span="24">
          <a-form-item class="top-info">
            <span>{{$t('批次关联')}}</span>
          </a-form-item>
          </a-col>
          <!-- <div v-show="flag2"> -->
          <a-col :span="span">
            <a-form-item :label="$t('生产批次')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="produceBatchNo">
              <a-input v-model="model.produceBatchNo" :placeholder="$t('请输入')"  :disabled="formDisabled"></a-input>
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item :label="$t('生产日期')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="imBatchNo">
              <a-input v-model="model.imBatchNo" :placeholder="$t('请输入')" :disabled="formDisabled" ></a-input>
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item :label="$t('附件ID')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="fileId">
              <!-- <a-input v-model="model.fileId" :placeholder="$t('请输入')" :disabled="formDisabled" ></a-input> -->
              <a-button type="primary" icon="plus" @click="checkFile()"  :disabled="false">{{$t('查看')}}</a-button>
            </a-form-item>
          </a-col>
          <a-col :span="span">
            <a-form-item :label="$t('任务状态')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="taskStatus">
              <!-- <a-input v-model="model.taskStatus" :placeholder="$t('请输入任务状态')"  ></a-input> -->
              <j-dict-select-tag v-model="model.taskStatus" dictCode="task_status" :placeholder="$t('请选择')" :disabled="formDisabled"/>
            </a-form-item>
          </a-col>
            <a-col :span="span">
              <a-form-item :label="$t('预约单号')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="linkNo">
                <a-input v-model="model.linkNo" :placeholder="$t('请输入')" :disabled="formDisabled" ></a-input>
              </a-form-item>
            </a-col>
            <!-- <a-col :span="span">
              <a-form-item :label="$t('关联类型')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="linkType"> -->
                <!-- <a-input v-model="model.linkType" :placeholder="$t('请输入关联类型')"  ></a-input> -->
                <!-- <j-search-select-tag v-model="model.linkType"
                 dict="conf_mat_stor_type_marked,mat_stor_type_desc,mat_stor_type_no"
                 :placeholder="$t('请选择')" :disabled="formDisabled" />
              </a-form-item>
            </a-col> -->
            <a-col :span="span">
              <a-form-item :label="$t('关联行项目号')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="linkLineItemNo">
                <a-input v-model="model.linkLineItemNo" :placeholder="$t('请输入')" :disabled="formDisabled" ></a-input>
              </a-form-item>
            </a-col>
            <!-- <a-col :span="span">
            <a-form-item :label="$t('备份时间')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="bakTime">
              <j-date :placeholder="$t('请选择')" v-model="model.bakTime"  style="width: 100%" :disabled="formDisabled"
              :show-time="false" date-format="YYYY-MM-DD HH:mm:ss"/>
            </a-form-item>
          </a-col> -->
            <a-col :span="span">
              <a-form-item :label="$t('备注')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="remark">
                <a-textarea v-model="model.remark" rows="1" :placeholder="$t('请输入')" :disabled="formDisabled"/>
              </a-form-item>
            </a-col>
          <!-- </div> -->
        </a-row>
        <j-modal
    :maskClosable="false"
      :visible="visible1"
      :title="$t('附件ID')"
      :ok-text="$t('确认')"
      :cancel-text="$t('取消')"
      @ok="handleOk"
      @cancel="handleCancel"
    >
    <a-form-item :label="$t('附件ID')" :labelCol="labelCol1" :wrapperCol="wrapperCol1" prop="fileId">
         <j-upload v-model="model.fileId" ></j-upload>
    </a-form-item>
    </j-modal>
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
    name: 'BusiAllTaskImHisForm',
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
          sm: { span: 8 },
        },
        wrapperCol: {
          xs: { span: 24 },
          sm: { span: 16 },
        },
        span:8,
        visible1: false,
        confirmLoading: false,
        validatorRules: {
           taskNo: [
              { required: true, message: '请输入任务单号!'},
           ],
        },
        url: {
          add: "/busi/busiTaskImHis/add",
          edit: "/busi/busiTaskImHis/edit",
          queryById: "/busi/busiTaskImHis/queryById",
          imList:'/busi/busiTaskIm/list'
        },
      }
    },
    computed: {
      formDisabled(){

        return this.disabled
      },
    }  },
  async mounted() {
    // Dynamically load operation guidance config
    this.guidanceConfig = await loadGuidanceConfig('SRC_VIEWS_WMS_BUSI_MODULES_BUSIALLTASKIMHISFORM')
    
    // Keep original image loading logic
    getOperateList('src\views\wms\busi\modules\BusiAllTaskImHisForm.vue').then((res) => {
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
      checkFile() {
         this.visible1 = true
         console.log(this.model,'567890')
         getAction('/busi/busiIm/list', {
          imNo: this.model.linkNo
         }).then(res => {
        if (res.success) {
          this.model.fileId = res.result.records[0].fileId
          // console.log(res.result.records,'我是入库预约的数据')
        } else {
          this.$message.error(res.message)
        }
      })
    },
    handleOk(){
      this.visible1 = false
      },
      handleCancel(){
        this.visible1 = false
      }
    }
  }
</script>
<style lang="less" scoped>
  .top-info{
    padding:0 10px;
  }
</style>