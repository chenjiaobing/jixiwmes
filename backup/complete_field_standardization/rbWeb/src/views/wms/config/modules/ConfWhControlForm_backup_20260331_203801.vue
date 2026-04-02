<template>
  <a-spin :spinning="confirmLoading">
    <j-form-container :disabled="formDisabled">
      <a-form-model ref="form" :model="model" :rules="validatorRules" slot="detail">
        <a-row>
          <a-col :span="12">
            <a-form-model-item :label="$t('仓库代码')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="whNo">
              <j-search-select-tag v-model="model.whNo" dict="conf_wh,wh_name,warehouseCode" :placeholder="$t('请选择')"  />
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('是否第三方仓')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="isActSps">
              <j-dict-select-tag type="list" v-model="model.isDsf" dictCode="is_select" :placeholder="$t('请选择')"/>
            </a-form-model-item>
          </a-col>
        </a-row>

        <a-row>
          <div class="info-title">{{$t('重量/计量单位')}}</div>
          <a-col :span="12">
            <a-form-model-item :label="$t('重量单位')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="weightUnit">
              <!-- <j-search-select-tag v-model="model.weightUnit" dict="base_unit,unit_text,unit"  /> -->
              <j-popup
                v-model="model.weightUnit"
                field="weightUnit"
                org-fields="unit"
                dest-fields="weightUnit"
                code="base_unit"
                :multi="false"
                @input="popupCallback"
                :placeholder="$t('请选择')"
                />
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('体积单位')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="volumeUnit">
              <!-- <j-search-select-tag v-model="model.volumeUnit" dict="base_unit,unit_text,unit"  /> -->
              <j-popup
                v-model="model.volumeUnit"
                field="volumeUnit"
                org-fields="unit"
                dest-fields="volumeUnit"
                code="base_unit"
                :multi="false"
                @input="popupCallback"
                :placeholder="$t('请选择')"
                />
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('第一缺省单位')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="defalutUnit">
              <j-dict-select-tag type="list" v-model="model.defalutUnit" dictCode="wh_defalut_unit" :placeholder="$t('请选择第一缺省单位')" />
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('第二缺省单位')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="secondUnit">
              <j-dict-select-tag type="list" v-model="model.secondUnit" dictCode="wh_defalut_unit" :placeholder="$t('请选择第二缺省单位')" />
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('时间单位/绩效数据')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="timeUnit">
              <!-- <j-search-select-tag v-model="model.timeUnit" dict="base_unit,unit_text,unit"  /> -->
              <j-popup
                v-model="model.timeUnit"
                field="timeUnit"
                org-fields="unit"
                dest-fields="timeUnit"
                code="base_unit"
                :multi="false"
                @input="popupCallback"
                :placeholder="$t('请选择')"
                />
            </a-form-model-item>
          </a-col>
          </a-row>

          <a-row>
            <div class="info-title">{{$t('冻结逻辑')}}</div>
          <a-col :span="12">
            <a-form-model-item :label="$t('冻结方式')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="frozenType">
              <j-dict-select-tag type="list" v-model="model.frozenType" dictCode="wh_frozen_type" :placeholder="$t('请选择冻结方式')" />
            </a-form-model-item>
          </a-col>
          </a-row>

          <a-row>
            <div class="info-title">{{$t('通知/消息')}}</div>
          <a-col :span="12">
            <a-form-model-item :label="$t('容量检查')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="capMsgType">
              <j-dict-select-tag type="list" v-model="model.capMsgType" dictCode="wh_msg" :placeholder="$t('请选择容量检查')" />
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('批量数据（RT）')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="batchMsgType">
              <j-dict-select-tag type="list" v-model="model.batchMsgType" dictCode="wh_msg" :placeholder="$t('请选择批量数据（RT）')" />
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('作业数据')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="opMsgType">
              <j-dict-select-tag type="list" v-model="model.opMsgType" dictCode="wh_msg" :placeholder="$t('请选择作业数据')" />
            </a-form-model-item>
          </a-col>
          </a-row>

          <a-row>
            <div class="info-title">{{$t('多重处理')}}</div>
          <a-col :span="12">
            <a-form-model-item :label="$t('部分分拣')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="pickType">
              <j-dict-select-tag type="list" v-model="model.pickType" dictCode="wh_pick" :placeholder="$t('请选择部分分拣')" />
            </a-form-model-item>
          </a-col>
        </a-row>

        <a-row>
            <div class="info-title">{{$t('入库审批')}}</div>
          <a-col :span="12">
            <a-form-model-item :label="$t('理货审批')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="tallyType">
              <j-dict-select-tag type="list" v-model="model.tallyType" dictCode="is_select" :placeholder="$t('请选择理货审批')" @change="changeTally" />
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('批次倒挂')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="pcFuchsia">
              <j-dict-select-tag type="list" v-model="model.pcFuchsia" dictCode="is_select" :placeholder="$t('请选择批次倒挂')"/>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('是否启用SPS')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="isActSps">
              <j-dict-select-tag type="list" v-model="model.isActSps" dictCode="is_select" :placeholder="$t('请选择')"/>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('SPS启用双人拣货')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="isDouble">
              <j-dict-select-tag type="list" v-model="model.isDouble" dictCode="is_select" :placeholder="$t('请选择')"/>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('sps亮灯个数')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="numd">
              <a-input type="list" v-model="model.numd" :placeholder="$t('请输入')"/>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('sps每次分拣车数')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="attr5">
              <a-input type="list" v-model="model.attr5" :placeholder="$t('请输入')"/>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('是否启用第三方控制数量')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="isActDsf">
              <j-dict-select-tag type="list" v-model="model.isActDsf" dictCode="is_select" :placeholder="$t('请选择')"/>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('扫码控制数量')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="ewnCount">
              <a-input v-model="model.ewnCount" :placeholder="$t('请输入扫码控制数量')"></a-input>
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
    name: 'ConfWhControlForm',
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
          sm: { span: 13},
        },
        confirmLoading: false,
        validatorRules: {
           whNo: [
              { required: true, message: '请输入仓库代码!'},
             { validator: (rule, value, callback) => validateDuplicateValue('conf_wh_control', 'WH_NO', value, this.model.id, callback)},

           ],
        },
        url: {
          add: "/wmsConfig/confWhControl/add",
          edit: "/wmsConfig/confWhControl/edit",
          queryById: "/wmsConfig/confWhControl/queryById"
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
    this.guidanceConfig = await loadGuidanceConfig('SRC_VIEWS_WMS_CONFIG_MODULES_CONFWHCONTROLFORM')
    
    // Keep original image loading logic
    getOperateList('src\views\wms\config\modules\ConfWhControlForm.vue').then((res) => {
      this.imgUrl = res
    })
  },
  created() {
       //备份model原始值
      this.modelDefault = JSON.parse(JSON.stringify(this.model));
    },
    methods: {
      changeTally(e) {
        console.log(e,78979);


      },
      popupCallback(){

      },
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
<style scoped>
.info-title{
  background-color: rgb(167,223,255);
  padding: 5px 8px;
  margin-bottom: 10px;
  color: black;
  font-weight: bold;
}
</style>