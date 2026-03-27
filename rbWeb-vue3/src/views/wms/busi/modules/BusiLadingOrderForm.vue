<template>
  <a-spin :spinning="confirmLoading">
    <j-form-container :disabled="formDisabled">
      <template v-slot:detail>
<a-form-model ref="form" :model="model" :rules="validatorRules" >
        <a-row>
          <a-col :span="12">
            <a-form-model-item label="客户编码" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="customerCode">
              <a-input v-model="model.customerCode" placeholder="请输入客户编码"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item label="派送单号" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="dispatchCode">
              <a-input v-model="model.dispatchCode" placeholder="请输入派送单号"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item label="派送类型" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="dispatchType">
              <a-input v-model="model.dispatchType" placeholder="请输入派送类型"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item label="收件人" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="acceptMan">
              <a-input v-model="model.acceptMan" placeholder="请输入收件人"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item label="收件人详细地址" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="acceptManAddress">
              <a-input v-model="model.acceptManAddress" placeholder="请输入收件人详细地址"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item label="收件人城市" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="acceptManCity">
              <a-input v-model="model.acceptManCity" placeholder="请输入收件人城市"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item label="收件人区县" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="acceptManCounty">
              <a-input v-model="model.acceptManCounty" placeholder="请输入收件人区县"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item label="收件人电话" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="acceptManPhone">
              <a-input v-model="model.acceptManPhone" placeholder="请输入收件人电话"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item label="收件人省份" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="acceptManProvince">
              <a-input v-model="model.acceptManProvince" placeholder="请输入收件人省份"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item label="供应商名称" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="customerName">
              <a-input v-model="model.customerName" placeholder="请输入供应商名称"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item label="提派时间" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="dispatchDate">
              <a-input v-model="model.dispatchDate" placeholder="请输入提派时间"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item label="派送司机名称" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="driverName">
              <a-input v-model="model.driverName" placeholder="请输入派送司机名称"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item label="派送司机电话" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="driverPhone">
              <a-input v-model="model.driverPhone" placeholder="请输入派送司机电话"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item label="自提时间" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="ladingDate">
              <a-input v-model="model.ladingDate" placeholder="请输入自提时间"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item label="自提证件号" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="ladingIdcard">
              <a-input v-model="model.ladingIdcard" placeholder="请输入自提证件号"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item label="自提人姓名" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="ladingMan">
              <a-input v-model="model.ladingMan" placeholder="请输入自提人姓名"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item label="自提人电话" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="ladingManPhone">
              <a-input v-model="model.ladingManPhone" placeholder="请输入自提人电话"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item label="车牌号" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="truckCode">
              <a-input v-model="model.truckCode" placeholder="请输入车牌号"  ></a-input>
            </a-form-model-item>
          </a-col>
        </a-row>
      </a-form-model>
</template>
    </j-form-container>
  </a-spin>
</template>

<script>

  import { httpAction, getAction } from '@/api/manage'
  import { validateDuplicateValue } from '@/utils/util'

  export default {
    name: 'BusiLadingOrderForm',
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
          sm: { span: 8 },
        },
        wrapperCol: {
          xs: { span: 24 },
          sm: { span: 16 },
        },
        confirmLoading: false,
        validatorRules: {
        },
        url: {
          add: "/busi/busiLadingOrder/add",
          edit: "/busi/busiLadingOrder/edit",
          queryById: "/busi/busiLadingOrder/queryById"
        }
      }
    },
    computed: {
      formDisabled() {
        return this.disabled
      },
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
      submitForm () {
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
            httpAction(httpurl,this.model,method).then((res)=>{
              if(res.success) {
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
