<template>
  <a-spin :spinning="confirmLoading">
    <j-form-container :disabled="formDisabled">
      <a-form-model ref="form" :model="model" :rules="validatorRules" slot="detail">
        <a-row>
          <a-col :span="span">
            <a-form-model-item :label="$t('默认仓库')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="whNo">
              <j-multi-select-tag
                v-model="model.whNo"
                dictCode="conf_wh,wh_name,warehouseCode"
                :placeholder="$t('请选择默认仓库')">
             </j-multi-select-tag>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('波次名称')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="bcName">
              <a-input v-model="model.bcName" :placeholder="$t('请输入波次名称')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('是否秒杀')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="isSeckill">
              <j-dict-select-tag type="radio" v-model="model.isSeckill" dictCode="is_select" :placeholder="$t('请选择相同仓库')" />
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('备注1')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="remark1">
              <a-textarea v-model="model.remark1" rows="1" :placeholder="$t('请输入备注1')" />
            </a-form-model-item>
          </a-col>
          </a-row>
        <a-row>
          <div class="info-title">{{$t('合并条件')}}</div>
          <a-col :span="span">
            <a-form-model-item :label="$t('相同仓库')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="sameCangku">
              <j-dict-select-tag type="radio" v-model="model.sameCangku" dictCode="is_select" :placeholder="$t('请选择相同仓库')" />
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('相同的优先级')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="sameYouxianji">
              <j-dict-select-tag type="radio" v-model="model.sameYouxianji" dictCode="is_select" :placeholder="$t('请选择相同的优先级')" />
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('相同的载具')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="sameZaiju">
              <j-dict-select-tag type="radio" v-model="model.sameZaiju" dictCode="is_select" :placeholder="$t('请选择相同的载具')" />
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('相同的库存类型')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="sameCangku">
              <j-dict-select-tag type="radio" v-model="model.sameImGoodsType" dictCode="is_select" :placeholder="$t('请选择相同的库存类型')" />
            </a-form-model-item>
          </a-col>
        </a-row>
        <a-row>
          <a-col :span="span">
            <a-form-model-item :label="$t('相同的序列')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="sameXulie">
              <j-dict-select-tag type="radio" v-model="model.sameXulie" dictCode="is_select" :placeholder="$t('请选择相同的序列')" />
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('相同班次')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="sameBanci">
              <j-dict-select-tag type="radio" v-model="model.sameBanci" dictCode="is_select" :placeholder="$t('请选择相同班次')" />
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('相同的物流')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="sameWuliu">
              <j-dict-select-tag type="radio" v-model="model.sameWuliu" dictCode="is_select" :placeholder="$t('请选择相同的物流')" />
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('相同的订单类型')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="sameWuliu">
              <j-dict-select-tag type="radio" v-model="model.sameTypeOfOrder" dictCode="is_select" :placeholder="$t('请选择')" />
            </a-form-model-item>
          </a-col>
        </a-row>
        <a-row>
          <a-col :span="span">
            <a-form-model-item :label="$t('相同的店铺/工位')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="sameShop">
              <j-dict-select-tag type="radio" v-model="model.sameShop" dictCode="is_select" :placeholder="$t('请选择相同的店铺/工位')" />
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('区分一单一品/一单多品')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="orderOne">
              <j-dict-select-tag type="radio" v-model="model.orderOne" dictCode="is_select" :placeholder="$t('请选择区分一单一品/一单多品')" />
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('相同标记')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="sameBiaoji">
              <j-dict-select-tag type="radio" v-model="model.sameBiaoji" dictCode="is_select" :placeholder="$t('请选择相同标记')" />
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('相同通道')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="sameTongdao">
              <j-dict-select-tag type="radio" v-model="model.sameTongdao" dictCode="is_select" :placeholder="$t('请选择相同通道')" />
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('相同物料用途')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="sameGoodsGroup">
              <j-dict-select-tag type="radio" v-model="model.sameGoodsGroup" dictCode="is_select" :placeholder="$t('请选择物料用途')" />
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('相同供应商')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="supCus">
              <j-dict-select-tag type="radio" v-model="model.supCus" dictCode="is_select" :placeholder="$t('请选择供应商')" />
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('相同平台')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="platform">
              <j-dict-select-tag type="radio" v-model="model.platform" dictCode="is_select" :placeholder="$t('请选择平台')" />
            </a-form-model-item>
          </a-col>
        </a-row>
        <a-row>
          <div class="info-title">{{$t('排除条件')}}</div>
          <a-col :span="span">
            <a-form-model-item :label="$t('无物流单号')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="paichuWwldh">
              <j-dict-select-tag type="radio" v-model="model.paichuWwldh" dictCode="is_select" :placeholder="$t('请选择无物流单号')" />
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('无计划单号')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="paichuWjhdh">
              <j-dict-select-tag type="radio" v-model="model.paichuWjhdh" dictCode="is_select" :placeholder="$t('请选择无计划单号')" />
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('单订单货品种类超过')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="paichuHpzl">
              <a-input-number v-model="model.paichuHpzl" :placeholder="$t('请输入货品种类超过')" style="width: 100%" />
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('单订单货品总数超过')" :labelCol="labelCol1" :wrapperCol="wrapperCol1" prop="paichuHpzs">
              <a-input-number v-model="model.paichuHpzs" :placeholder="$t('请输入货品总数超过')" style="width: 100%" />
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('同货品订单数小于等于')" :labelCol="labelCol1" :wrapperCol="wrapperCol1" prop="paichuXthpdds">
              <a-input-number v-model="model.paichuXthpdds" :placeholder="$t('请输入相同货品的订单数小于等于')" style="width: 100%" />
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('物料分类')" :labelCol="labelCol1" :wrapperCol="wrapperCol1" prop="paichuSpfl" >
              <!-- <j-multi-select-tag type="checkbox" class="categoryList"
               v-model="model.paichuSpfl"
               dictCode="conf_mat_stor_type_marked,mat_stor_type_desc,mat_stor_type_no"
              :placeholder="$t('请选择物料分类')" /> -->
              <j-popup
                v-model="model.paichuSpfl"
                field="paichuSpfl"
                org-fields="mat_stor_type_desc,mat_stor_type_no"
                dest-fields="paichuSpfl,mat_stor_type_no"
                code="conf_mat_stor_type_marked"
                :multi="true"
                @input="popupCallback"
                />
            </a-form-model-item>
          </a-col>

        </a-row>
        <a-row>
          <div class="info-title">{{$t('波次容量')}}</div>
          <a-col :span="span">
            <a-form-model-item :label="$t('一单一品订单数')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="rongliangDanpin">
              <a-input-number v-model="model.rongliangDanpin" :placeholder="$t('请输入一单一品订单数')" style="width: 100%" />
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('一单多品订单数')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="rongliangDuopin">
              <a-input-number v-model="model.rongliangDuopin" :placeholder="$t('请输入一单多品订单数')" style="width: 100%" />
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
  import { JEditableTableModelMixin } from '@/mixins/JEditableTableModelMixin'

  export default {
    name: 'ConfWaveForm',
    mixins: [JEditableTableModelMixin],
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
          sm: { span: 10 },
        },
        wrapperCol: {
          xs: { span: 24 },
          sm: { span: 13},
        },
        labelCol1: {
          xs: { span: 24 },
          sm: { span: 10 },
        },
        wrapperCol1: {
          xs: { span: 24 },
          sm: { span: 13},
        },
        span:12,
        confirmLoading: false,
        validatorRules: {
           whNo: [
              { required: true, message: '请输入仓库代码!'},
              // { validator: (rule, value, callback) => validateDuplicateValue('conf_wave', 'warehouseCode', value, this.model.id, callback)},
           ],
           bcName: [
              { required: true, message: '请输入波次名称!'},
              // { validator: (rule, value, callback) => validateDuplicateValue('conf_wave', 'warehouseCode', value, this.model.id, callback)},
           ],
           isSeckill:[{ required: true, message: ' '},]
        },
        url: {
          add: "/wmsConfig/confWave/add",
          edit: "/wmsConfig/confWave/edit",
          queryById: "/wmsConfig/confWave/queryById"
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
    this.guidanceConfig = await loadGuidanceConfig('SRC_VIEWS_WMS_CONFIG_MODULES_CONFWAVEFORM')
    
    // Keep original image loading logic
    getOperateList('src\views\wms\config\modules\ConfWaveForm.vue').then((res) => {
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
                that.$emit('ok',res.result);
              }else{
                that.$message.warning(res.message);
              }
            }).finally(() => {
              that.confirmLoading = false;
            })
          }

        })
      },
      popupCallback(value,row){
        this.model = Object.assign(this.model, row);
     },
    }
  }
</script>
<style scoped>

.info-title{
  background-color: rgb(167,223,255);
  padding: 5px 8px;
  margin-bottom: 10px;
  color: black;
  font-weight: bold;
}
.categoryList{
  padding-left: 2px;
  width: 350px;
}
</style>