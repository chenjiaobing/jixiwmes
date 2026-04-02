<template>
  <a-spin :spinning="confirmLoading">
    <j-form-container :disabled="formDisabled">
      <a-form-model ref="form" :model="model" :rules="validatorRules" slot="detail">
        <a-row>
          <a-col :span="12">
            <a-form-model-item :label="$t('仓库代码')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="whNo">
              <!-- <a-input v-model="model.whNo" :placeholder="$t('请选择仓库代码')"  ></a-input> -->
               <j-search-select-tag v-model="model.whNo" dict="conf_wh,wh_name,warehouseCode" :placeholder="$t('请选择仓库代码')"  />
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('存储类型代码')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="storTypeNo">
              <j-popup
                v-model="model.storTypeNo"
                code="StorTypeNo"
                org-fields="stor_type_no,stor_type_name"
                dest-fields="storTypeNo,storTypeNo_dictText"
                field="storTypeNo"
                @input="popupCallback"
                />
              <!-- <a-input v-model="model.storTypeNo" :placeholder="$t('请选择存储类型代码')"  ></a-input> -->
              <!-- <j-popup
                v-model="model.storTypeNo"
                code="StorTypeNo"
                org-fields="stor_type_no"
                dest-fields="storTypeNo"
                field="storTypeNo"/> -->
               <!-- <j-search-select-tag v-model="model.storTypeNo" dict="conf_stor_type,stor_type_name,stor_type_no"
               :placeholder="$t('请选择存储类型代码')"  /> -->
            </a-form-model-item>
          </a-col>

          <a-col :span="12">
            <a-form-model-item :label="$t('是否显示物料数量')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="matCount">
              <!-- <a-input-number v-model="model.matCount" :placeholder="$t('请输入物料数量')" style="width: 100%" /> -->
               <j-dict-select-tag type="radio" v-model="model.matCount" dictCode="is_select" :placeholder="$t('是否显示物料数量')" />
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('存储类型名称')" :labelCol="labelCol" :wrapperCol="wrapperCol">
              <a-input v-model="model.storTypeNo_dictText" :placeholder="$t('请输入')"  disabled></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('是否无仓位')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="noBin">
              <!-- <a-input-number v-model="model.noBin" :placeholder="$t('请输入仓位')" style="width: 100%" /> -->
               <j-dict-select-tag type="radio" v-model="model.noBin" dictCode="is_select" :placeholder="$t('是否无仓位')" />
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('是否显示物料号')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="matNo">
              <!-- <a-input-number v-model="model.matNo" :placeholder="$t('请输入物料号')" style="width: 100%" /> -->
              <j-dict-select-tag type="radio" v-model="model.matNo" dictCode="is_select" :placeholder="$t('是否显示物料号')" />
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('是否动碰盘')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="isMovePlate">
              <!-- <a-input-number v-model="model.noBin" :placeholder="$t('请输入仓位')" style="width: 100%" /> -->
               <j-dict-select-tag type="radio" v-model="model.isMovePlate" dictCode="is_select" :placeholder="$t('是否动碰盘')" />
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('盘点类型')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="chkType">
              <j-dict-select-tag type="list" v-model="model.chkType" dictCode="chk_type" :placeholder="$t('请选择盘点类型')" />
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('物料用途')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="goodsGroup">
              <j-search-select-tag v-model="model.goodsGroup" dict="goods_group" :placeholder="$t('请选择物料用途')" />
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('盘点周期(天)')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="chkCycle">
              <a-input v-model="model.chkCycle" :placeholder="$t('请输入盘点周期(天)')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('盘点人员组')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="chkUser">
              <j-search-select-tag v-model="model.chkUser" dict="v_busi_chk_user_group,conf_item,conf_item"
              :placeholder="$t('请选择盘点人员组')"  />
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('本次执行结果')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="curExecResult">
              <a-input v-model="model.curExecResult" :placeholder="$t('请输入本次执行结果')"  ></a-input>
            </a-form-model-item>
          </a-col>



          <a-col :span="12">
            <a-form-model-item :label="$t('下次执行时间')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="nextExecTime">
              <j-date :placeholder="$t('请选择下次执行时间')" v-model="model.nextExecTime" :show-time="false" date-format="YYYY-MM-DD HH:mm:ss" style="width: 100%" />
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
    name: 'ConfChkUnitForm',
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
        confirmLoading: false,
        validatorRules: {
        },
        url: {
          add: "/wmsConfig/confChkUnit/add",
          edit: "/wmsConfig/confChkUnit/edit",
          queryById: "/wmsConfig/confChkUnit/queryById"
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
    this.guidanceConfig = await loadGuidanceConfig('SRC_VIEWS_WMS_CONFIG_MODULES_CONFCHKUNITFORM')
    
    // Keep original image loading logic
    getOperateList('src\views\wms\config\modules\ConfChkUnitForm.vue').then((res) => {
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