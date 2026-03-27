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
            <a-form-model-item label="物料编码" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="matnr">
              <a-input v-model="model.matnr" placeholder="请输入物料件号" :disabled="true" ></a-input>
            </a-form-model-item>
          </a-col>
          <!-- <a-col :span="24">
            <a-form-model-item label="项目类别" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="pstyp">
              <a-input v-model="model.pstyp" placeholder="请输入项目类别" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="短文本" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="txet">
              <a-input v-model="model.txet" placeholder="请输入短文本" ></a-input>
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
          </a-col> -->
          <a-col :span="24">
            <a-form-model-item label="数量" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="menge">
              <a-input v-model="model.menge" placeholder="请输入数量"   ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="基本单位" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="lmein">
              <a-input v-model="model.lmein" placeholder="请输入基本单位" :disabled="true" ></a-input>
            </a-form-model-item>
          </a-col>
          <!-- <a-col :span="24">
            <a-form-model-item label="订单单位" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="meins">
              <a-input v-model="model.meins" placeholder="请输入订单单位" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="物料用途" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="matkl">
              <a-input v-model="model.matkl" placeholder="请输入物料用途" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="物料描述" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="maktx">
              <a-input v-model="model.maktx" placeholder="请输入物料描述" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="客户物料" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="cuswlname">
              <a-input v-model="model.cuswlname" placeholder="请输入客户物料" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="批次" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="charg">
              <a-input v-model="model.charg" placeholder="请输入批次" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="生产批次号" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="procharg">
              <a-input v-model="model.procharg" placeholder="请输入生产批次号" ></a-input>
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
            <a-form-model-item label="生产订单号" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="procode">
              <a-input v-model="model.procode" placeholder="请输入生产订单号" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="生产订单行项目" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="proline">
              <a-input v-model="model.proline" placeholder="请输入生产订单行项目" ></a-input>
            </a-form-model-item>
          </a-col> -->
          <a-col :span="24">
            <a-form-model-item label="箱规" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="scft">
              <a-input v-model="model.scft" placeholder="请输入箱规" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="行项目号" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="posnr">
              <a-input v-model="model.posnr" placeholder="请输入行项目号" ></a-input>
            </a-form-model-item>
          </a-col>
        </a-row>
      </a-form-model>
    </a-spin>
  </j-modal>
</template>

<script>

  import { httpAction } from '@/api/manage'
  import { validateDuplicateValue } from '@/utils/util'

  export default {
    name: "LwDocumentItemModal",
    components: {
    },
    props:{
      mainId:{
        type:String,
        required:false,
        default:''
      }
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
          add: "/document/lwDocument/addLwDocumentItem",
          edit: "/document/lwDocument/editLwDocumentItem",
        }

      }
    },
    created () {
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
            if(!this.model.id) {
              httpurl+=this.url.add;
              method = 'post';
            }else{
              httpurl+=this.url.edit;
               method = 'put';
            }
            this.model['otid'] = this.mainId
            httpAction(httpurl,this.model,method).then((res)=>{
              if(res.success) {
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

