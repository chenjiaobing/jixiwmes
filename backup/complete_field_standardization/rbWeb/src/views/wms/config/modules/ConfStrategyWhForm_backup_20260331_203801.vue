<template>
  <a-spin :spinning="confirmLoading">
    <j-form-container :disabled="formDisabled">
      <a-form-model ref="form" :model="model" :rules="validatorRules" slot="detail">
        <a-row>
          <a-col :span="span">
            <a-form-model-item :label="$t('仓库代码')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="whNo">
              <j-search-select-tag v-model="model.whNo" dict="conf_wh,wh_name,warehouseCode" :placeholder="$t('请选择')"  />
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('操作')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="taskOp">
                <j-dict-select-tag type="list" v-model="model.taskOp" dictCode="operation" :placeholder="$t('请选择')" />
              <!-- <a-input v-model="model.taskOp" placeholder="请选择"  ></a-input> -->
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('作业流程编号')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="matStorTypeNo">
              <j-search-select-tag v-model="model.matStorTypeNo" dict="conf_mat_stor_type_marked,mat_stor_type_desc,mat_stor_type_no" :placeholder="$t('请选择')"  />
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('库存类型')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="stockType">
              <!-- <a-input v-model="model.stockType" placeholder="请选择"  ></a-input> -->
               <j-dict-select-tag type="list" v-model="model.stockType" dictCode="stack_type" :placeholder="$t('请选择')" />
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('优先级')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="priority">
              <j-dict-select-tag v-model="model.priority" dictCode="priority_level"  :placeholder="$t('请选择')" />
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item label="关联(出/入库)订单类型" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="storType1">
              <!-- <a-input v-model="model.storType1" placeholder="请选择"  ></a-input> -->
              <j-popup
                v-model="model.storType1"
                code="StorTypeNo"
                org-fields="stor_type_no"
                dest-fields="storType1"
                field="storType1"/>
              <!-- <j-search-select-tag v-model="model.storType1" dict="conf_stor_type,stor_type_name,stor_type_no"  /> -->
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item label="2" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="storType2">
              <!-- <a-input v-model="model.storType2" placeholder="请选择"  ></a-input> -->
              <j-popup
                v-model="model.storType2"
                code="StorTypeNo"
                org-fields="stor_type_no"
                dest-fields="storType2"
                field="storType2"/>
              <!-- <j-search-select-tag v-model="model.storType2" dict="conf_stor_type,stor_type_name,stor_type_no"  /> -->
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item label="3" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="storType3">
              <!-- <a-input v-model="model.storType3" placeholder="请选择"  ></a-input> -->
               <j-popup
                v-model="model.storType3"
                code="StorTypeNo"
                org-fields="stor_type_no"
                dest-fields="storType3"
                field="storType3"/>
              <!-- <j-search-select-tag v-model="model.storType3" dict="conf_stor_type,stor_type_name,stor_type_no"  /> -->
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item label="4" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="storType4">
              <!-- <a-input v-model="model.storType4" placeholder="请选择"  ></a-input> -->
              <j-popup
                v-model="model.storType4"
                code="StorTypeNo"
                org-fields="stor_type_no"
                dest-fields="storType4"
                field="storType4"/>
              <!-- <j-search-select-tag v-model="model.storType4" dict="conf_stor_type,stor_type_name,stor_type_no"  /> -->
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item label="5" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="storType5">
              <!-- <a-input v-model="model.storType5" placeholder="请选择"  ></a-input> -->
              <j-popup
                v-model="model.storType5"
                code="StorTypeNo"
                org-fields="stor_type_no"
                dest-fields="storType5"
                field="storType5"/>
              <!-- <j-search-select-tag v-model="model.storType5" dict="conf_stor_type,stor_type_name,stor_type_no"  /> -->
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item label="6" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="storType6">
              <!-- <a-input v-model="model.storType6" placeholder="请选择"  ></a-input> -->
              <j-popup
                v-model="model.storType6"
                code="StorTypeNo"
                org-fields="stor_type_no"
                dest-fields="storType6"
                field="storType6"/>
              <!-- <j-search-select-tag v-model="model.storType6" dict="conf_stor_type,stor_type_name,stor_type_no"  /> -->
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item label="7" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="storType7">
              <!-- <a-input v-model="model.storType7" placeholder="请选择"  ></a-input> -->
              <j-popup
                v-model="model.storType7"
                code="StorTypeNo"
                org-fields="stor_type_no"
                dest-fields="storType7"
                field="storType7"/>
              <!-- <j-search-select-tag v-model="model.storType7" dict="conf_stor_type,stor_type_name,stor_type_no"  /> -->
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item label="8" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="storType8">
              <!-- <a-input v-model="model.storType8" placeholder="请选择"  ></a-input> -->
              <j-popup
                v-model="model.storType8"
                code="StorTypeNo"
                org-fields="stor_type_no"
                dest-fields="storType8"
                field="storType8"/>
              <!-- <j-search-select-tag v-model="model.storType8" dict="conf_stor_type,stor_type_name,stor_type_no"  /> -->
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item label="9" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="storType9">
              <!-- <a-input v-model="model.storType9" placeholder="请选择"  ></a-input> -->
              <j-popup
                v-model="model.storType9"
                code="StorTypeNo"
                org-fields="stor_type_no"
                dest-fields="storType9"
                field="storType9"/>
              <!-- <j-search-select-tag v-model="model.storType9" dict="conf_stor_type,stor_type_name,stor_type_no"  /> -->
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item label="10" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="storType10">
              <!-- <a-input v-model="model.storType10" placeholder="请选择"  ></a-input> -->
              <j-popup
                v-model="model.storType10"
                code="StorTypeNo"
                org-fields="stor_type_no"
                dest-fields="storType10"
                field="storType10"/>
              <!-- <j-search-select-tag v-model="model.storType10" dict="conf_stor_type,stor_type_name,stor_type_no"  /> -->
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('订单类型')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="orderType">
              <j-multi-select-tag
                v-model="model.orderType"
                dictCode="order_type_all"
                :placeholder="$t('请选择')">
             </j-multi-select-tag>
              <!-- <a-input v-model="model.taskOp" placeholder="请选择"  ></a-input> -->
            </a-form-model-item>
          </a-col>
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
    name: 'ConfStrategyWhForm',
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
          sm: { span: 10 },
        },
        wrapperCol: {
          xs: { span: 24 },
          sm: { span: 14 },
        },
        span:'12',
        confirmLoading: false,
        validatorRules: {
           whNo: [
              { required: true, message: '请输入仓库代码!'},
           ],
           taskOp: [
              { required: true, message: '请选择操作!'},
           ],
           matStorTypeNo: [
              { required: true, message: '请输入作业流程编号!'},
           ],
           stockType: [
              { required: true, message: '请选择库存类型!'},
           ],
        },
        url: {
          add: "/wmsConfig/confStrategyWh/add",
          edit: "/wmsConfig/confStrategyWh/edit",
          queryById: "/wmsConfig/confStrategyWh/queryById"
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
    this.guidanceConfig = await loadGuidanceConfig('SRC_VIEWS_WMS_CONFIG_MODULES_CONFSTRATEGYWHFORM')
    
    // Keep original image loading logic
    getOperateList('src\views\wms\config\modules\ConfStrategyWhForm.vue').then((res) => {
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
    }
  }
</script>