<template>
  <a-spin :spinning="confirmLoading">
    <j-form-container :disabled="formDisabled">
      <template v-slot:detail>
<a-form-model ref="form" :model="model" :rules="validatorRules" >
        <a-row>
          <a-col :span="12">
            <a-form-model-item :label="$t('车牌号')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="carNo">
              <a-input v-model="model.carNo" :placeholder="$t('请输入车牌号')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('供应商代码')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="supplyNo">
              <!-- <j-search-select-tag v-model="model.supplyNo" dict="base_supply,supply_no,supply_no"  /> -->
              <j-popup
                v-model="model.supplyNo"
                field="supplyNo"
                org-fields="supply_no,supply_zh_name"
                dest-fields="supplyNo,supplierName"
                code="base_supply"
                :placeholder="$t('请选择')"
                :multi="false"
                @input="popupCallback"
                />
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('供应商名称')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="supplierName">
              <!-- <j-search-select-tag v-model="model.supplierName" dict="base_supply,supply_no,supply_no"  /> -->
               <a-input v-model="model.supplierName" :placeholder="$t('请输入供应商名称')" disabled></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('司机姓名')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="driver">
              <a-input v-model="model.driver" :placeholder="$t('请输入司机姓名')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('司机电话')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="driverTel">
              <a-input v-model="model.driverTel" :placeholder="$t('请输入司机电话')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('车型')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="carType">
              <!-- <a-input v-model="model.carType" :placeholder="$t('请输入车型')"  ></a-input> -->
              <j-dict-select-tag type="list" v-model="model.carType" dictCode="car_type" :placeholder="$t('请选择车型')" />
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('体积(m³)')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="volume">
              <a-input-number v-model="model.volume" :placeholder="$t('请输入体积')" style="width: 45%" ></a-input-number>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('容积(m³)')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="capacity">
              <a-input-number v-model="model.capacity" :placeholder="$t('请输入容积')" style="width: 45%" ></a-input-number>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('长(m)')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="longs">
              <a-input-number v-model="model.longs" :placeholder="$t('请输入长')"  style="width: 45%"></a-input-number>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('宽(m)')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="widths">
              <a-input-number v-model="model.widths" :placeholder="$t('请输入宽')"  style="width: 45%"></a-input-number>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('高(m)')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="heighs">
              <a-input-number v-model="model.heighs" :placeholder="$t('请输入高')" style="width: 45%" ></a-input-number>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('备注')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="remark">
              <a-input v-model="model.remark" :placeholder="$t('请输入备注')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('附件')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="carFileId">
              <j-upload v-model="model.carFileId" ></j-upload>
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
    name: 'BaseCarForm',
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
          sm: { span: 16 },
        },
        confirmLoading: false,
        validatorRules: {
           carNo: [
              { required: true, message: '请输入车牌号!'},
             { validator: (rule, value, callback) => validateDuplicateValue('base_car', 'car_No', value, this.model.id, callback)},

           ],
           supplyNo: [
              { required: true, message: '请选择供应商代码!'},
           ],
           supplierName: [
              { required: true, message: '请输入供应商名称!'},
           ],
           driver: [
              { required: true, message: '请输入司机姓名!'},
           ],
           driverTel: [
              { required: true, message: '请输入司机电话!'},
           ],
           carType: [
              { required: true, message: '请输入车型!'},
           ],
           volume: [
              { required: true, message: '请输入体积!'},
           ],
           capacity: [
              { required: true, message: '请输入容积!'},
           ],
           longs: [
              { required: true, message: '请输入长!'},
           ],
           widths: [
              { required: true, message: '请输入宽!'},
           ],
           heighs: [
              { required: true, message: '请输入高!'},
           ],
        },
        url: {
          add: "/base/baseCar/add",
          edit: "/base/baseCar/edit",
          queryById: "/base/baseCar/queryById"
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
      popupCallback(value,row) {
        this.model = Object.assign(this.model, row);
     },
    }
  }
</script>
