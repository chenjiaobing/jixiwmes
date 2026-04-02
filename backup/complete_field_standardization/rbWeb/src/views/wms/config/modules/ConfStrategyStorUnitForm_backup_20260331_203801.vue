<template>
  <a-spin :spinning="confirmLoading">
    <j-form-container :disabled="formDisabled">
      <a-form-model ref="form" :model="model" :rules="validatorRules" slot="detail">
        <a-row>
          <a-col :span="24">
            <a-form-model-item label="仓库代码" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="whNo">
              <j-search-select-tag v-model="model.whNo" dict="conf_wh,wh_name,warehouseCode"  />
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="作业流程编号" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="matStorTypeNo">
              <j-search-select-tag v-model="model.matStorTypeNo" dict="conf_mat_stor_type_marked,mat_stor_type_desc,mat_stor_type_no"  />
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="1" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="storUnit1">
              <a-input v-model="model.storUnit1" placeholder="请输入1"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="2" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="storUnit2">
              <a-input v-model="model.storUnit2" placeholder="请输入2"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="3" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="storUnit3">
              <a-input v-model="model.storUnit3" placeholder="请输入3"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="4" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="storUnit4">
              <a-input v-model="model.storUnit4" placeholder="请输入4"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="5" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="storUnit5">
              <a-input v-model="model.storUnit5" placeholder="请输入5"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="6" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="storUnit6">
              <a-input v-model="model.storUnit6" placeholder="请输入6"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="7" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="storUnit7">
              <a-input v-model="model.storUnit7" placeholder="请输入7"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="8" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="storUnit8">
              <a-input v-model="model.storUnit8" placeholder="请输入8"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="9" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="storUnit9">
              <a-input v-model="model.storUnit9" placeholder="请输入9"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="10" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="storUnit10">
              <a-input v-model="model.storUnit10" placeholder="请输入10"  ></a-input>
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
    name: 'ConfStrategyStorUnitForm',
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
           matStorTypeNo: [
              { required: true, message: '请输入作业流程编号!'},
           ],
        },
        url: {
          add: "/wmsConfig/confStrategyStorUnit/add",
          edit: "/wmsConfig/confStrategyStorUnit/edit",
          queryById: "/wmsConfig/confStrategyStorUnit/queryById"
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
    this.guidanceConfig = await loadGuidanceConfig('SRC_VIEWS_WMS_CONFIG_MODULES_CONFSTRATEGYSTORUNITFORM')
    
    // Keep original image loading logic
    getOperateList('src\views\wms\config\modules\ConfStrategyStorUnitForm.vue').then((res) => {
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