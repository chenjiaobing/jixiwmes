<template>
  <a-spin :spinning="confirmLoading">
    <j-form-container :disabled="formDisabled">
      <a-form-model ref="form" :model="model" :rules="validatorRules" slot="detail">
        <a-row>
          <a-col :span="span">
            <a-form-model-item :label="$t('仓库')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="whNo">
              <j-search-select-tag v-model="model.whNo" dict="conf_wh,wh_name,warehouseCode" :placeholder="$t('请选择')"  />
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('存储类型')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="storTypeNo">
              <j-popup
                v-model="model.storTypeNo"
                code="StorTypeNo"
                org-fields="stor_type_no"
                dest-fields="storTypeNo"
                field="storTypeNo"/>
              <!-- <j-search-select-tag v-model="model.storTypeNo" dict="conf_stor_type,stor_type_name,stor_type_no" :placeholder="$t('请选择')"  /> -->
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item label="1" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="giOrderBy1">
              <a-input v-model="model.giOrderBy1" :placeholder="$t('请输入1')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item label="2" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="giOrderBy2">
              <a-input v-model="model.giOrderBy2" :placeholder="$t('请输入2')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item label="3" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="giOrderBy3">
              <a-input v-model="model.giOrderBy3" :placeholder="$t('请输入3')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item label="4" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="giOrderBy4">
              <a-input v-model="model.giOrderBy4" :placeholder="$t('请输入4')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item label="5" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="giOrderBy5">
              <a-input v-model="model.giOrderBy5" :placeholder="$t('请输入5')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item label="6" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="giOrderBy6">
              <a-input v-model="model.giOrderBy6" :placeholder="$t('请输入6')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item label="7" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="giOrderBy7">
              <a-input v-model="model.giOrderBy7" :placeholder="$t('请输入7')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item label="8" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="giOrderBy8">
              <a-input v-model="model.giOrderBy8" :placeholder="$t('请输入8')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item label="9" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="giOrderBy9">
              <a-input v-model="model.giOrderBy9" :placeholder="$t('请输入9')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item label="10" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="giOrderBy10">
              <a-input v-model="model.giOrderBy10" :placeholder="$t('请输入10')"  ></a-input>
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
    name: 'ConfStrategyGiOrderByForm',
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
          sm: { span: 14 },
        },
        labelCol2: {
          xs: { span: 24 },
          sm: { span: 10 },
        },
        wrapperCol2: {
          xs: { span: 24 },
          sm: { span: 14 },
        },
        span:'12',
        confirmLoading: false,
        validatorRules: {
           whNo: [
              { required: true, message: '请输入仓库代码!'},
           ],
           storTypeNo: [
              { required: true, message: '请输入存储类型代码!'},
           ],
        },
        url: {
          add: "/wmsConfig/confStrategyGiOrderBy/add",
          edit: "/wmsConfig/confStrategyGiOrderBy/edit",
          queryById: "/wmsConfig/confStrategyGiOrderBy/queryById"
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
    this.guidanceConfig = await loadGuidanceConfig('SRC_VIEWS_WMS_CONFIG_MODULES_CONFSTRATEGYGIORDERBYFORM')
    
    // Keep original image loading logic
    getOperateList('src\views\wms\config\modules\ConfStrategyGiOrderByForm.vue').then((res) => {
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