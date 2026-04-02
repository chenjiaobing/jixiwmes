<template>
  <a-spin :spinning="confirmLoading">
    <j-form-container :disabled="formDisabled">
      <a-form-model ref="form" :model="model" :rules="validatorRules" slot="detail">
        <a-row>
          <a-col :span="24">
            <a-form-model-item :label="$t('仓库代码')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="whNo">
              <j-search-select-tag v-model="model.whNo" dict="conf_wh,wh_name,warehouseCode" :placeholder="$t('请选择仓库代码')"  />
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item :label="$t('存储类型代码')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="storTypeNo">
              <j-popup
                v-model="model.storTypeNo"
                code="StorTypeNo"
                org-fields="stor_type_no"
                dest-fields="storTypeNo"
                field="storTypeNo"/>
              <!-- <j-search-select-tag v-model="model.storTypeNo" dict="conf_stor_type,stor_type_name,stor_type_no" :placeholder="$t('请选择存储类型代码')"  /> -->
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item :label="$t('仓位类型')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="binType">
              <j-search-select-tag v-model="model.binType" dict="conf_bin_type,bin_type_desc,bin_type" :placeholder="$t('请选择仓位类型')"  />
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item :label="$t('模板')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="tempNo">
              <a-input v-model="model.tempNo" :placeholder="$t('请输入模板')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item :label="$t('结构')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="binStru">
              <a-input v-model="model.binStru" :placeholder="$t('请输入结构')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item :label="$t('开始值')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="binStartNo">
              <a-input v-model="model.binStartNo" :placeholder="$t('请输入开始值')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item :label="$t('终止值')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="binEndNo">
              <a-input v-model="model.binEndNo" :placeholder="$t('请输入终止值')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item :label="$t('增量')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="binInc">
              <a-input v-model="model.binInc" :placeholder="$t('请输入增量')"  ></a-input>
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
    name: 'ConfBinFormedForm',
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
           whNo: [
              { required: true, message: '请输入仓库代码!'},
           ],
           storTypeNo: [
              { required: true, message: '请输入存储类型代码!'},
           ],
           binType: [
              { required: true, message: '请输入仓位类型!'},
           ],
        },
        url: {
          add: "/wmsConfig/confBinFormed/add",
          edit: "/wmsConfig/confBinFormed/edit",
          queryById: "/wmsConfig/confBinFormed/queryById"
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
    this.guidanceConfig = await loadGuidanceConfig('SRC_VIEWS_WMS_CONFIG_MODULES_CONFBINFORMEDFORM')
    
    // Keep original image loading logic
    getOperateList('src\views\wms\config\modules\ConfBinFormedForm.vue').then((res) => {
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