<template>
  <a-spin :spinning="confirmLoading">
    <j-form-container :disabled="formDisabled">
      <a-form-model ref="form" :model="model" :rules="validatorRules" slot="detail">
        <!-- <a-row>
          <a-col :span="span">
            <a-form-model-item :label="$t('仓库')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="whNo">
              <j-search-select-tag v-model="model.whNo" dict="conf_wh,wh_name,warehouseCode" :placeholder="$t('请选择仓库')" />
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('存储类型')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="goodsStorTypeNo">
              <j-popup
                v-model="model.goodsStorTypeNo"
                code="StorTypeNo"
                org-fields="stor_type_no"
                dest-fields="goodsStorTypeNo"
                field="goodsStorTypeNo"/>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('库位编码')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="binNo">
              <a-input v-model="model.binNo" :placeholder="$t('请输入库位编码')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('库位条码')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="binBarCode">
              <a-input v-model="model.binBarCode" :placeholder="$t('请输入库位条码')"  ></a-input>
            </a-form-model-item>
          </a-col>
        </a-row> -->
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
    name: 'BaseGoodsForm',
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
          sm: { span: 9 },
        },
        wrapperCol: {
          xs: { span: 24 },
          sm: { span: 15 },
        },
        span:'8',
        confirmLoading: false,
        validatorRules: {
          whNo: [
              { required: true, message: '请选择仓库!'},
           ],
           goodsStorTypeNo: [
              { required: true, message: '请选择存储类型!'},
           ],
           binNo: [
              { required: true, message: '请输入库位编码!'},
             { validator: (rule, value, callback) => validateDuplicateValue('base_bin', 'bin_No', value, this.model.id, callback)},

           ],
           binBarCode: [
              { required: true, message: '请输入库位条码!'},
             { validator: (rule, value, callback) => validateDuplicateValue('base_bin', 'bin_Bar_Code', value, this.model.id, callback)},

           ],
           binType: [
              { required: true, message: '请选择库位类型!'},
           ],
           binAttr: [
              { required: true, message: '请输入库位属性!'},
           ],
            prodAttr: [
              { required: true, message: '请输入产品属性!'},
           ],
           maxWeight: [
              { required: true, message: '请输入最大重量!'},
           ],
           maxTray: [
              { required: true, message: '请输入最大托盘数!'},
           ],
           longs: [
              { required: true, message: '请输入长(cm)!'},
           ],
           widths: [
              { required: true, message: '请输入宽(cm)!'},
           ],
           heighs: [
              { required: true, message: '请输入高(cm)!'},
           ],
           maxVolume: [
              { required: true, message: '请输入最大体积!'},
           ],
           stopUsing: [
              { required: true, message: '请选择是否停用!'},
           ],
          //  moveLine: [
          //     { required: true, message: '请输入动线!'},
          //  ],
          //  rfid: [
          //     { required: true, message: '请输入电子标签ID!'},
          //    { validator: (rule, value, callback) => validateDuplicateValue('base_bin', 'rfid', value, this.model.id, callback)},

          //  ],
           minBatch: [
              { required: false, message: '请输入最小批量!'},
           ],
           maxBatch: [
              { required: false, message: '请输入最大批量!'},
           ],
           grEntrance: [
              { required: false, message: '请输入入库口!'},
           ],
           giExit: [
              { required: false, message: '请输入出库口!'},
           ],
           binGroup: [
              { required: false, message: '请输入仓位组别!'},
           ],
           axisX: [
              { required: false, message: '请输入X坐标!'},
           ],
           axisY: [
              { required: false, message: '请输入Y坐标!'},
           ],
           axisZ: [
              { required: false, message: '请输入Z坐标!'},
           ],
           axisZ: [
              { required: false, message: '请输入Z坐标!'},
           ],
           gpsId: [
              { required: false, message: '请输入定位id!'},
           ],
           axisX0: [
              { required: false, message: '请输入X0坐标!'},
           ],
           axisY0: [
              { required: false, message: '请输入Y0坐标!'},
           ],
           axisZ0: [
              { required: false, message: '请输入Z0坐标!'},
           ],
           axisX1: [
              { required: false, message: '请输入X1坐标!'},
           ],
           axisY1: [
              { required: false, message: '请输入Y1坐标!'},
           ],
           axisZ1: [
              { required: false, message: '请输入Z1坐标!'},
           ],
        },
        url: {
          add: "/base/baseBin/add",
          edit: "/base/baseBin/edit",
          queryById: "/base/baseBin/queryById"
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
    this.guidanceConfig = await loadGuidanceConfig('SRC_VIEWS_LWWMS_BOX_MODULES_BASEGOODSFORM')
    
    // Keep original image loading logic
    getOperateList('src\views\lwwms\box\modules\BaseGoodsForm.vue').then((res) => {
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