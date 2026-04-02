<template>
  <a-spin :spinning="confirmLoading">
    <j-form-container :disabled="formDisabled">
      <a-form-model ref="form" :model="model" :rules="validatorRules" slot="detail">

          <a-row>
          <a-col :span="12" class="my_col">
            <a-form-model-item :label="$t('仓库代码')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="whNo">
              <j-search-select-tag v-model="model.whNo" dict="conf_wh,wh_name,warehouseCode" :placeholder="$t('请选择')"  />
            </a-form-model-item>
          </a-col>
          <a-col :span="12" class="my_col">
            <a-form-model-item :label="$t('存储类型代码')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="storTypeNo">
              <a-input v-model="model.storTypeNo" :placeholder="$t('请输入')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12" class="my_col">
            <a-form-model-item :label="$t('存储类型名称')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="storTypeName">
              <a-input v-model="model.storTypeName" :placeholder="$t('请输入')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12" class="my_col">
            <a-form-model-item :label="$t('流程类型')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="actType">
              <j-dict-select-tag type="list" v-model="model.actType" dictCode="stor_act_type" :placeholder="$t('请选择')" />
            </a-form-model-item>
          </a-col>
          <a-col :span="12" class="my_col">
            <a-form-model-item :label="$t('存储类型是标识点')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="logicStorTypeIs">
              <j-dict-select-tag type="radio" v-model="model.logicStorTypeIs" dictCode="is_select"/>
            </a-form-model-item>
          </a-col>
          <a-col :span="12" class="my_col">
            <a-form-model-item :label="$t('是否启用容器管理')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="conManIs">
              <j-dict-select-tag type="radio" v-model="model.conManIs" dictCode="is_select" :placeholder="$t('请选择是否启用容器管理')" />
            </a-form-model-item>
          </a-col>
          <a-col :span="12" class="my_col">
            <a-form-model-item :label="$t('长')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="attr1">
              <a-input v-model="model.attr1" :placeholder="$t('请输入')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12" class="my_col">
            <a-form-model-item :label="$t('宽')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="attr2">
              <a-input v-model="model.attr2" :placeholder="$t('请输入')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12" class="my_col">
            <a-form-model-item :label="$t('X')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="attr3">
              <a-input v-model="model.attr3" :placeholder="$t('请输入')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12" class="my_col">
            <a-form-model-item :label="$t('Y')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="attr4">
              <a-input v-model="model.attr4" :placeholder="$t('请输入')"  ></a-input>
            </a-form-model-item>
          </a-col>
          </a-row>
          <hr/>
          <a-row>
          <a-col :span="12" class="title">
            <a-form-model-item :label="$t('入库策略')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="dfType">
              <j-dict-select-tag type="list" v-model="model.dfType" dictCode="stor_df_type" :placeholder="$t('请选择')" />
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('库存类型')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="dfType">
              <j-dict-select-tag type="list" v-model="model.stockType" dictCode="stack_type" :placeholder="$t('请选择')" />
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('是否更改仓位')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="chkGrBin">
              <j-dict-select-tag type="list" v-model="model.chkGrBin" dictCode="stor_chk_gr_bin" :placeholder="$t('请选择')" />
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('混储')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="mixedStor">
              <j-dict-select-tag type="list" v-model="model.mixedStor" dictCode="stor_mixed_type" :placeholder="$t('请选择')" />
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('禁止托盘重用')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="attr1">
              <j-dict-select-tag type="list" v-model="model.attr1" dictCode="is_select" :placeholder="$t('请选择')" />
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('增加库存')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="addStock">
              <j-dict-select-tag type="list" v-model="model.addStock" dictCode="stor_add_type" :placeholder="$t('请选择')" />
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('能力检测方法')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="chkOlType">
              <j-dict-select-tag type="list" v-model="model.chkOlType" dictCode="stor_chk_ol_type" :placeholder="$t('请选择')" />
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('入库冻结')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="grFrozenType">
              <j-dict-select-tag type="list" v-model="model.grFrozenType" dictCode="stor_gi_gr_frozen" :placeholder="$t('请选择')" />
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('是否需要入库确认')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="chkGr">
              <j-dict-select-tag type="radio" v-model="model.chkGr" dictCode="is_select" :placeholder="$t('请选择')" />
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('保留过量交货')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="ovAllow">
              <j-dict-select-tag type="radio" v-model="model.ovAllow" dictCode="is_select" :placeholder="$t('请选择')" />
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('作业能力')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="opAbility">
              <j-dict-select-tag type="radio" v-model="model.opAbility" dictCode="is_select" :placeholder="$t('请选择')" />
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('容器检测激活')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="conChk">
              <j-dict-select-tag type="radio" v-model="model.conChk" dictCode="is_select" :placeholder="$t('请选择')" />
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('存储区检测激活')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="stoAreaChk">
              <j-dict-select-tag type="radio" v-model="model.stoAreaChk" dictCode="is_select" :placeholder="$t('请选择')" />
            </a-form-model-item>
          </a-col>
            <a-col :span="12">
              <a-form-model-item :label="$t('是否分区原则')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="attr1">
                <j-dict-select-tag type="radio" v-model="model.attr1" dictCode="is_select" :placeholder="$t('请选择')" />
              </a-form-model-item>
            </a-col>
            <a-col :span="12">
              <a-form-model-item :label="$t('是否均布原则')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="attr2">
                <j-dict-select-tag type="radio" v-model="model.attr2" dictCode="is_select" :placeholder="$t('请选择')" />
              </a-form-model-item>
            </a-col>
          <!-- <a-col :span="12">
            <a-form-model-item :label="$t('下一存储类型')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="logicStorType">
              <j-dict-select-tag type="list" v-model="model.logicStorType" dictCode="conf_stor_type,stor_type_name,stor_type_no" :placeholder="$t('请选择')" />
            </a-form-model-item>

          </a-col> -->
          <a-col :span="12">
            <a-form-model-item :label="$t('下一存储类型')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="logicStorType">
              <j-popup
                v-model="model.logicStorType"
                code="StorTypeNo"
                org-fields="stor_type_no,stor_type_name"
                dest-fields="logicStorType,logicStorType_dictText"
                field="logicStorType"
                @input="popupCallback"
                />
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('当前入库任务类型')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="imTaskType">
              <j-dict-select-tag type="list" v-model="model.imTaskType" dictCode="operation" :placeholder="$t('请选择')" />
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('存储类型名称')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="logicStorType">
              <a-input v-model="model.logicStorType_dictText" :placeholder="$t('请输入')"  disabled></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('入库触发事件类型')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="grTrgEvent">
              <j-dict-select-tag type="list" v-model="model.grTrgEvent" dictCode="stor_gr_trg_event" :placeholder="$t('请选择')" />
            </a-form-model-item>
          </a-col>
          </a-row>
          <hr/>
          <a-row>
            <a-col :span="12" class="title">
            <a-form-model-item :label="$t('出库策略')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="movingType">
              <j-dict-select-tag type="list" v-model="model.movingType" dictCode="stor_moving_type" :placeholder="$t('请选择')" />
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('需要出库确认')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="giConfirm">
              <j-dict-select-tag type="radio" v-model="model.giConfirm" dictCode="is_select" :placeholder="$t('请选择')" />
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('允许负库存')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="lossStock">
              <j-dict-select-tag type="radio" v-model="model.lossStock" dictCode="is_select" :placeholder="$t('请选择')" />
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('全出库激活')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="qckAct">
              <j-dict-select-tag type="radio" v-model="model.qckAct" dictCode="is_select" :placeholder="$t('请选择')" />
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('返回库存到相同仓位')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="returnSameBin">
              <j-dict-select-tag type="radio" v-model="model.returnSameBin" dictCode="is_select" :placeholder="$t('请选择')" />
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('执行零库存检查')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="zeroStockChk">
              <j-dict-select-tag type="radio" v-model="model.zeroStockChk" dictCode="is_select" :placeholder="$t('请选择')" />
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('整个存储单元数量')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="allGi">
              <j-dict-select-tag type="radio" v-model="model.allGi" dictCode="is_select" :placeholder="$t('请选择')" />
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('存储单元整数转移')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="allGiMove">
              <j-dict-select-tag type="radio" v-model="model.allGiMove" dictCode="is_select" :placeholder="$t('请选择')" />
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('是否散盘优先')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="attr3">
              <j-dict-select-tag type="radio" v-model="model.attr3" dictCode="is_select" :placeholder="$t('请选择')" />
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('是否先入先出')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="attr4">
              <j-dict-select-tag type="radio" v-model="model.attr4" dictCode="is_select" :placeholder="$t('请选择')" />
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('出库冻结')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="giFrozen">
              <j-dict-select-tag type="list" v-model="model.giFrozen" dictCode="stor_gi_gr_frozen" :placeholder="$t('请选择')" />
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('当前出库任务类型')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="omTaskType">
              <j-dict-select-tag type="list" v-model="model.omTaskType" dictCode="operation" :placeholder="$t('请选择')" />
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('下一捡配点存储类型')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="pickStorType">
              <j-popup
                v-model="model.pickStorType"
                code="StorTypeNo"
                org-fields="stor_type_no,stor_type_name"
                dest-fields="pickStorType,pickStorType_dictText"
                field="pickStorType"
                @input="popupCallback"/>
              <!-- <j-search-select-tag v-model="model.pickStorType" dict="conf_stor_type,stor_type_name,stor_type_no" :placeholder="$t('请选择')"  /> -->
            </a-form-model-item>
          </a-col>

          <a-col :span="12">

            <a-form-model-item :label="$t('退回存储类型')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="returnStorType">
              <j-popup
                v-model="model.returnStorType"
                code="StorTypeNo"
                org-fields="stor_type_no,stor_type_name"
                dest-fields="returnStorType,returnStorType_dictText"
                field="returnStorType"
                @input="popupCallback"/>
              <!-- <j-search-select-tag v-model="model.returnStorType" dict="conf_stor_type,stor_type_name,stor_type_no" :placeholder="$t('请选择')"  /> -->
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('捡配点存储类型名称')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="logicStorType">
              <a-input v-model="model.pickStorType_dictText" :placeholder="$t('请输入')"  disabled></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('退回存储类型名称')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="logicStorType">
              <a-input v-model="model.returnStorType_dictText" :placeholder="$t('请输入')"  disabled></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12" >
            <a-form-model-item :label="$t('出库触发事件类型')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="giTrgEvent">
              <j-dict-select-tag type="list" v-model="model.giTrgEvent" dictCode="stor_gi_gr_trg_event" :placeholder="$t('请选择')" />
            </a-form-model-item>
          </a-col>
          <a-col :span="12" class="my_col">
            <a-form-model-item :label="$t('排序条件')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="attr5">
              <a-input v-model="model.attr5" :placeholder="$t('请输入')"  ></a-input>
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
    name: 'ConfStorTypeForm',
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
          logicStorTypeIs:0,
          conManIs:0
         },
        labelCol: {
          xs: { span: 12 },
          sm: { span: 10 },
        },
        wrapperCol: {
          xs: { span: 12 },
          sm: { span: 12 },
        },
        confirmLoading: false,
        validatorRules: {
           whNo: [
              { required: true, message: '请输入仓库代码!'},
           ],
           storTypeNo: [
              { required: true, message: '请输入存储类型代码!'},

           ],
           storTypeName: [
              { required: true, message: '请输入存储类型名称!'},
           ],
        },
        url: {
          add: "/wmsConfig/confStorType/add",
          edit: "/wmsConfig/confStorType/edit",
          queryById: "/wmsConfig/confStorType/queryById"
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
    this.guidanceConfig = await loadGuidanceConfig('SRC_VIEWS_WMS_CONFIG_MODULES_CONFSTORTYPEFORM')
    
    // Keep original image loading logic
    getOperateList('src\views\wms\config\modules\ConfStorTypeForm.vue').then((res) => {
      this.imgUrl = res
    })
  },
  created() {
       //备份model原始值
      this.modelDefault = JSON.parse(JSON.stringify(this.model));
    },
    methods: {
      popupCallback(value,row){
        this.model = Object.assign(this.model, row);
      },
      add () {
        this.edit(this.modelDefault);
      },
      edit (record) {
        this.model = Object.assign({}, record);
        this.model.logicStorTypeIs = new String(this.model.logicStorTypeIs)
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
<style lang="less" scoped>
::v-deep .title .ant-form-item-label  > label{
    color:red;
    // font-size: 15px;
    font-weight: bold;
}
.my_col{
  // width: 360px;
}
</style>