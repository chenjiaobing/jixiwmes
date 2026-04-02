<template>
  <a-spin :spinning="confirmLoading">
    <j-form-container :disabled="formDisabled">
      <a-form-model ref="form" :model="model" :rules="validatorRules" slot="detail">
        <a-row>
          <a-col :span="span">
            <a-form-model-item label="外部UUID" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="docnr">
              <a-input v-model="model.docnr" placeholder="请输入外部UUID"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item label="扫描点" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="dtype">
              <a-input v-model="model.dtype" placeholder="请输入扫描点"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item label="订单号" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="aufnr">
              <a-input v-model="model.aufnr" placeholder="请输入订单号"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item label="工厂" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="werks">
              <a-input v-model="model.werks" placeholder="请输入工厂"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item label="发出库位" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="lgofr">
              <a-input v-model="model.lgofr" placeholder="请输入发出库位"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item label="接收库位" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="lgoto">
              <a-input v-model="model.lgoto" placeholder="请输入接收库位"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item label="物料编码" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="matnr">
              <a-input v-model="model.matnr" placeholder="请输入物料件号"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item label="数量" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="menge">
              <a-input v-model="model.menge" placeholder="请输入数量"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item label="记账日期" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="budat">
              <a-input v-model="model.budat" placeholder="请输入记账日期"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item label="序列号" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="sernr">
              <a-input v-model="model.sernr" placeholder="请输入序列号"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item label="发动机型号" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="zzfdjxh">
              <a-input v-model="model.zzfdjxh" placeholder="请输入发动机型号"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item label="发动机编号" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="zzfdjbh">
              <a-input v-model="model.zzfdjbh" placeholder="请输入发动机编号"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item label="批次号" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="zzpbatch">
              <a-input v-model="model.zzpbatch" placeholder="请输入批次号"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item label="生产日期" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="hgzrq">
              <a-input v-model="model.hgzrq" placeholder="请输入生产日期"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item label="特殊需求" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="ztsxq">
              <a-input v-model="model.ztsxq" placeholder="请输入特殊需求"  ></a-input>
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
    name: 'BusiGdScanLogForm',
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
        span:12,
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
        },
        url: {
          add: "/busi/busiGdScanLog/add",
          edit: "/busi/busiGdScanLog/edit",
          queryById: "/busi/busiGdScanLog/queryById"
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
    this.guidanceConfig = await loadGuidanceConfig('SRC_VIEWS_WMS_BUSI_MODULES_BUSIGDSCANLOGFORM')
    
    // Keep original image loading logic
    getOperateList('src\views\wms\busi\modules\BusiGdScanLogForm.vue').then((res) => {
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