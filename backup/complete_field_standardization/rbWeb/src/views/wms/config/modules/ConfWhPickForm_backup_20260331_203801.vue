<template>
  <a-spin :spinning="confirmLoading">
    <j-form-container :disabled="formDisabled">
      <a-form-model ref="form" :model="model" :rules="validatorRules" slot="detail">
        <a-row>
          <a-col :span="24">
            <a-form-model-item :label="$t('工厂编号')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="factoryNo">
              <j-search-select-tag v-model="model.factoryNo" dict="conf_factory,factory_name,factory_no" :placeholder="$t('请选择')"  />
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item :label="$t('地点编号')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="addrNo">
              <j-search-select-tag v-model="model.addrNo" dict="conf_wh_addr,address,addr_no" :placeholder="$t('请选择')"  />
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item :label="$t('仓库代码')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="whNo">
              <j-search-select-tag v-model="model.whNo" dict="conf_wh,wh_name,warehouseCode" :placeholder="$t('请选择')"  />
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
    name: 'ConfWhPickForm',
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
           factoryNo: [
              { required: true, message: '请输入工厂编号!'},
           ],
            addrNo: [
              { required: true, message: '请输入地点编号!'},
           ],
           whNo: [
              { required: true, message: '请输入仓库代码!'},
           ],
        },
        url: {
          add: "/wmsConfig/confWhPick/add",
          edit: "/wmsConfig/confWhPick/edit",
          queryById: "/wmsConfig/confWhPick/queryById"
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
    this.guidanceConfig = await loadGuidanceConfig('SRC_VIEWS_WMS_CONFIG_MODULES_CONFWHPICKFORM')
    
    // Keep original image loading logic
    getOperateList('src\views\wms\config\modules\ConfWhPickForm.vue').then((res) => {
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