<template>
  <a-spin :spinning="confirmLoading">
    <j-form-container :disabled="formDisabled">
      <a-form-model ref="form" :model="model" :rules="validatorRules" slot="detail">
        <a-row>
          <a-col :span="12">
            <a-form-model-item :label="$t('物料件号')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="goodsNo">
              <!-- <j-search-select-tag v-model="model.goodsNo" dict="base_goods,goods_name,goods_no" :placeholder="$t('请选择物料件号')" /> -->
              <j-popup
                v-model="model.goodsNo"
                field="goodsNo"
                org-fields="goods_no,goods_name,basic_unit"
                dest-fields="goodsNo,goodsName,taskUnit"
                code="base_goods"
                :multi="false"
                @input="popupCallback"
                />
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('物料名称')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="goodsName">
              <a-input v-model="model.goodsName" :placeholder="$t('请输入物料名称')" disabled ></a-input>
            </a-form-model-item>
          </a-col>
          <!-- <a-col :span="12">
            <a-form-model-item :label="$t('物料分类')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="gtypeName">
              <a-input v-model="model.gtypeName" :placeholder="$t('请输入物料分类')"  ></a-input>
            </a-form-model-item>
          </a-col> -->
          <a-col :span="12">
            <a-form-model-item :label="$t('物料分类')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="gtypeCode">
              <!-- <a-input v-model="model.gtypeCode" :placeholder="$t('请输入物料分类')"  ></a-input> -->
              <j-search-select-tag v-model="model.gtypeCode" dict="conf_mat_stor_type_marked,mat_stor_type_desc,mat_stor_type_no"  :placeholder="$t('请选择物料分类')" />
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('操作类型')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="flowType">
              <j-dict-select-tag v-model="model.flowType" dictCode="operation" :placeholder="$t('请选择操作类型')" />
            </a-form-model-item>
          </a-col>
         <!--  <a-col :span="12">
            <a-form-model-item :label="$t('基础数量')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="baseNum">
              <a-input v-model="model.baseNum" :placeholder="$t('请输入基础数量')"  ></a-input>
            </a-form-model-item>
          </a-col> -->
          <a-col :span="12">
            <a-form-model-item :label="$t('标准工时（秒）')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="standardHour">
              <a-input-number v-model="model.standardHour" :placeholder="$t('请输入标准工时（秒）')" style="width: 100%" />
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('最短工时（秒）')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="minHour">
              <a-input-number v-model="model.minHour" :placeholder="$t('请输入最短工时（秒）')" style="width: 100%" />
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
    name: 'BaseWorkTimeForm',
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
          sm: { span: 7 },
        },
        wrapperCol: {
          xs: { span: 24 },
          sm: { span: 12 },
        },
        confirmLoading: false,
        validatorRules: {
          // goodsNo: [
          //     { required: true, message: '请选择物料件号!'},
          //   { validator: (rule, value, callback) => validateDuplicateValue('base_work_time', 'goods_No', value, this.model.id, callback)},

          // ],
          //  goodsName: [
          //     { required: true, message: '请选择物料名称!'},
          //  ],
           gtypeCode: [
              { required: true, message: '请选择物料分类!'},
            //  { validator: (rule, value, callback) => validateDuplicateValue('base_work_time', 'gtype_Code', value, this.model.id, callback)},

           ],
           flowType: [
              { required: true, message: '请选择操作类型!'},
           ],
           standardHour: [
              { required: true, message: '请输入标准工时（秒）!'},
           ],
           minHour: [
              { required: true, message: '请输入最短工时（秒）!'},
           ],
        },
        url: {
          add: "/base/baseWorkTime/add",
          edit: "/base/baseWorkTime/edit",
          queryById: "/base/baseWorkTime/queryById"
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
    this.guidanceConfig = await loadGuidanceConfig('SRC_VIEWS_WMS_BASE_MODULES_BASEWORKTIMEFORM')
    
    // Keep original image loading logic
    getOperateList('src\views\wms\base\modules\BaseWorkTimeForm.vue').then((res) => {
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