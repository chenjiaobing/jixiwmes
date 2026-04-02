<template>
  <j-modal
    :title="title"
    :width="width"
    :visible="visible"
    :confirmLoading="confirmLoading"
    switchFullscreen
    @ok="handleOk"
    @cancel="handleCancel"
    cancelText="关闭">
    <a-spin :spinning="confirmLoading">
      <a-form-model ref="form" :model="model" :rules="validatorRules">
        <a-row>
          <a-col :span="24">
            <a-form-model-item label="单号" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="ordercode">
              <a-input v-model="model.ordercode" placeholder="请输入单号" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="行项目" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="line">
              <a-input v-model="model.line" placeholder="请输入行项目" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="工厂" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="werks">
              <a-input v-model="model.werks" placeholder="请输入工厂" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="库存地点" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="lgort">
              <a-input v-model="model.lgort" placeholder="请输入库存地点" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="交货日期" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="deliverydate">
              <a-input v-model="model.deliverydate" placeholder="请输入交货日期" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="工厂日历" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="shopcal">
              <a-input v-model="model.shopcal" placeholder="请输入工厂日历" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="收货方" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="ship">
              <a-input v-model="model.ship" placeholder="请输入收货方" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="售达方" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="sold">
              <a-input v-model="model.sold" placeholder="请输入售达方" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="统计货币" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="stwae">
              <a-input v-model="model.stwae" placeholder="请输入统计货币" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="更改日期" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="aedat">
              <a-input v-model="model.aedat" placeholder="请输入更改日期" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="更改人" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="aenam">
              <a-input v-model="model.aenam" placeholder="请输入更改人" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="装货点" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="lstel">
              <a-input v-model="model.lstel" placeholder="请输入装货点" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="运输组" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="tragr">
              <a-input v-model="model.tragr" placeholder="请输入运输组" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="交货状态" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="cmgst">
              <a-input v-model="model.cmgst" placeholder="请输入交货状态" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="总览状态" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="lfstk">
              <a-input v-model="model.lfstk" placeholder="请输入总览状态" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="交货类型" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="lfart">
              <a-input v-model="model.lfart" placeholder="请输入交货类型" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="采购订单号" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="ebeln">
              <a-input v-model="model.ebeln" placeholder="请输入采购订单号" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="采购订单行项目" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="ebelp">
              <a-input v-model="model.ebelp" placeholder="请输入采购订单行项目" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="凭证类型" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="bsart">
              <a-input v-model="model.bsart" placeholder="请输入凭证类型" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="公司代码" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="bukrs">
              <a-input v-model="model.bukrs" placeholder="请输入公司代码" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="采购组织" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="ekorg">
              <a-input v-model="model.ekorg" placeholder="请输入采购组织" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="采购组" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="ekgrp">
              <a-input v-model="model.ekgrp" placeholder="请输入采购组" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="供应商代码" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="lifnr">
              <a-input v-model="model.lifnr" placeholder="请输入供应商代码" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="供应商名称" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="lifnrname">
              <a-input v-model="model.lifnrname" placeholder="请输入供应商名称" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="项目类别" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="pstyp">
              <a-input v-model="model.pstyp" placeholder="请输入项目类别" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="删除标识" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="loekz">
              <a-input v-model="model.loekz" placeholder="请输入删除标识" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="生产订单号" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="procode">
              <a-input v-model="model.procode" placeholder="请输入生产订单号" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="生产订单行项目" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="proline">
              <a-input v-model="model.proline" placeholder="请输入生产订单行项目" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="关联单号" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="asscode">
              <a-input v-model="model.asscode" placeholder="请输入关联单号" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="关联行项目" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="assline">
              <a-input v-model="model.assline" placeholder="请输入关联行项目" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="原因信息" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="reason">
              <a-input v-model="model.reason" placeholder="请输入原因信息" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="订单状态" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="statusorder">
              <a-input v-model="model.statusorder" placeholder="请输入订单状态" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="类型" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="type">
              <a-input v-model="model.type" placeholder="请输入类型" ></a-input>
            </a-form-model-item>
          </a-col>
        </a-row>
      </a-form-model>
    </a-spin>
  </j-modal>
</template>

<script>

  import { httpAction } from '@/api/manage'
import OperateGuidance from '@/components/OperateGuidance'
import { loadGuidanceConfig } from '@/config/operateGuidance'
  import { validateDuplicateValue } from '@/utils/util'

  export default {
    name: "LwDocumentModal",
    components: {
    },
    data () {
      return {
        title:"操作",
        width:800,
        visible: false,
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
          add: "/document/lwDocument/add",
          edit: "/document/lwDocument/edit",
        }

      }
    }  },
  async mounted() {
    // Dynamically load operation guidance config
    this.guidanceConfig = await loadGuidanceConfig('SRC_VIEWS_LWWMS_DOCUMENT_MODULES_LWDOCUMENTMODAL')
    
    // Keep original image loading logic
    getOperateList('src\views\lwwms\document\modules\LwDocumentModal.vue').then((res) => {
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
      close () {
        this.$emit('close');
        this.visible = false;
        this.$refs.form.clearValidate();
      },
      handleOk () {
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
              that.close();
            })
          }else{
             return false
          }
        })
      },
      handleCancel () {
        this.close()
      },


    }
  }
</script>