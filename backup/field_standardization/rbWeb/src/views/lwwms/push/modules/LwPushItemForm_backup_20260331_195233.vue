<template>
  <a-spin :spinning="confirmLoading">
    <j-form-container :disabled="formDisabled">
      <a-form-model ref="form" :model="model" :rules="validatorRules" slot="detail">
        <a-row>
          <a-col :span="8">
            <a-form-model-item label="识别码" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="smCode">
              <a-input v-model="model.smCode" placeholder="请输入识别码"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="功能码" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="gmCode">
              <a-input v-model="model.gmCode" placeholder="请输入功能码"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="过账日期" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="budat">
              <a-input v-model="model.budat" placeholder="请输入过账日期"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="凭证日期" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="bldat">
              <a-input v-model="model.bldat" placeholder="请输入凭证日期"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="项目号" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="zeile">
              <a-input v-model="model.zeile" placeholder="请输入项目号"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="移动类型" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="bwart">
              <a-input v-model="model.bwart" placeholder="请输入移动类型"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="移动标识" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="kzbew">
              <a-input v-model="model.kzbew" placeholder="请输入移动标识"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="物料编号" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="matnr">
              <a-input v-model="model.matnr" placeholder="请输入物料编号"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="工厂" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="werks">
              <a-input v-model="model.werks" placeholder="请输入工厂"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="存储地点" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="lgort">
              <a-input v-model="model.lgort" placeholder="请输入存储地点"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="基本数量" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="menge">
              <a-input v-model="model.menge" placeholder="请输入基本数量"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="单位" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="meins">
              <a-input v-model="model.meins" placeholder="请输入单位"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="特殊库存标识" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="sobkz">
              <a-input v-model="model.sobkz" placeholder="请输入特殊库存标识"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="采购订单号" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="ebeln">
              <a-input v-model="model.ebeln" placeholder="请输入采购订单号"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="采购订单行号" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="ebelp">
              <a-input v-model="model.ebelp" placeholder="请输入采购订单行号"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="生产订单号" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="procode">
              <a-input v-model="model.procode" placeholder="请输入生产订单号"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="生产订单行项目" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="proline">
              <a-input v-model="model.proline" placeholder="请输入生产订单行项目"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="订单编号" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="aufnr">
              <a-input v-model="model.aufnr" placeholder="请输入订单编号"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="预留" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="rsnum">
              <a-input v-model="model.rsnum" placeholder="请输入预留"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="预留行" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="rspos">
              <a-input v-model="model.rspos" placeholder="请输入预留行"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="SRM单号" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="srmdh">
              <a-input v-model="model.srmdh" placeholder="请输入SRM单号"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="成本中心" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="kostl">
              <a-input v-model="model.kostl" placeholder="请输入成本中心"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="收货/发货库存地点" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="umlgo">
              <a-input v-model="model.umlgo" placeholder="请输入收货/发货库存地点"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="状态" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="pushstatus">
              <a-input v-model="model.pushstatus" placeholder="请输入状态"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="回传信息" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="backmes">
              <a-input v-model="model.backmes" placeholder="请输入回传信息"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="回传状态" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="backstatus">
              <a-input v-model="model.backstatus" placeholder="请输入回传状态"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="回传物料凭证" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="backwlpz">
              <a-input v-model="model.backwlpz" placeholder="请输入回传物料凭证"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="回传年份" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="backyear">
              <a-input v-model="model.backyear" placeholder="请输入回传年份"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="类型" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="type">
              <a-input v-model="model.type" placeholder="请输入类型"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="系统" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="system">
              <a-input v-model="model.system" placeholder="请输入系统"  ></a-input>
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
    name: 'LwPushItemForm',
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
        },
        url: {
          add: "/push/lwPushItem/add",
          edit: "/push/lwPushItem/edit",
          queryById: "/push/lwPushItem/queryById"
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
    this.guidanceConfig = await loadGuidanceConfig('SRC_VIEWS_LWWMS_PUSH_MODULES_LWPUSHITEMFORM')
    
    // Keep original image loading logic
    getOperateList('src\views\lwwms\push\modules\LwPushItemForm.vue').then((res) => {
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