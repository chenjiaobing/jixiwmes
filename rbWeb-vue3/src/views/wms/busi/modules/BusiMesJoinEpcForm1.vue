<template>
  <a-spin :spinning="confirmLoading">
    <j-form-container :disabled="formDisabled">
      <template v-slot:detail>
<a-form-model ref="form" :model="model" :rules="validatorRules" >
        <a-row>
          <a-col :span="8">
            <a-form-model-item label="MES号" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="mesNo">
              <a-input v-model="model.mesNo" placeholder="请输入MES号" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="生产日期" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="attr2">
              <a-input v-model="model.attr2" placeholder="请输入生产日期"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="排序" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="seq">
              <a-input-number v-model="model.seq" placeholder="请输入seq" ></a-input-number>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item label="VIN" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="vin">
              <a-input v-model="model.vin" placeholder="请输入vin" ></a-input>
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
    name: 'BusiMesJoinEpcForm',
    components: {
    },
    props: {
      //表单禁用
      disabled: {
        type: Boolean,
        default: false,
        required: false
      },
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
          mesNo: [
              { required: true, message: '请输入mes计划号!'},
           ],
          attr2: [
              { required: true, message: '请输入生产日期!'},
           ],
          seq: [
              { required: true, message: '请输入排序!'},
           ],
          vin: [
              { required: true, message: '请输入vin!'},
           ],
        },
        url: {
          add: "/busi/busiMesJoinEpc/add1",
          edit: "/busi/busiMesJoinEpc/edit",
          queryById: "/busi/busiMesJoinEpc/queryById"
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
    },
    methods: {
      add () {
        this.edit();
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
            if(this.model.attr2.length != 8) {
              this.$message.warning("请输入8位日期:如19970101")
              return
            }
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
