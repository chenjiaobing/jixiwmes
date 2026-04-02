<template>
  <a-spin :spinning="confirmLoading">
    <j-form-container :disabled="formDisabled">
      <a-form-model ref="form" :model="model" :rules="validatorRules" slot="detail">
        <a-row>
          <a-col :span="12">
            <a-form-model-item :label="$t('物料件号')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="goodsNo">
              <a-input v-model="model.goodsNo" :placeholder="$t('请输入物料件号')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('物料名称')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="goodsName">
              <a-input v-model="model.goodsName" :placeholder="$t('请输入物料名称')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('是否虚拟件')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="isXuni">
              <!-- <a-input-number v-model="model.isXuni" :placeholder="$t('请输入是否虚拟件')" style="width: 100%" /> -->
              <j-dict-select-tag type="radio" v-model="model.isXuni" dictCode="is_select" :placeholder="$t('请选择是否是虚拟件')" />
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('库存类型')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="storageType">
              <!-- <a-input v-model="model.storageType" :placeholder="$t('请输入库存类型')"  ></a-input> -->
              <j-dict-select-tag type="list" v-model="model.storageType" dictCode="storage_type" :placeholder="$t('请选择库存类型')" />
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('库位编码')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="storageCode">
              <a-input v-model="model.storageCode" :placeholder="$t('请输入库位编码')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('库存数量')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="stockNum">
              <a-input-number v-model="model.stockNum" :placeholder="$t('请输入库存数量')" style="width: 100%" />
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('可用数量')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="useableNum">
              <a-input-number v-model="model.useableNum" :placeholder="$t('请输入可用数量')" style="width: 100%" />
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('单位')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="unit">
              <a-input v-model="model.unit" :placeholder="$t('请输入单位')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <!-- <a-col :span="12"> -->
            <!-- <a-form-model-item :label="$t('冻结状态')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="freezeStatus"> -->
              <!-- <a-input v-model="model.freezeStatus" :placeholder="$t('请输入冻结状态')"  ></a-input> -->
              <!-- <j-dict-select-tag type="list" v-model="model.freezeStatus" dictCode="freeze_status" :placeholder="$t('请选择冻结状态')" /> -->
            <!-- </a-form-model-item> -->
          <!-- </a-col> -->
          <!-- <a-col :span="12"> -->
            <!-- <a-form-model-item :label="$t('可用类型')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="useType"> -->
              <!-- <a-input v-model="model.useType" :placeholder="$t('请输入可用类型')"  ></a-input> -->
               <!-- <j-dict-select-tag type="list" v-model="model.useType" dictCode="use_type" :placeholder="$t('请选择可用类型')" />
            </a-form-model-item>
          </a-col> -->
          <a-col :span="12">
            <a-form-model-item :label="$t('生产批次')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="produceBatchNo">
              <a-input v-model="model.produceBatchNo" :placeholder="$t('请输入生产批次')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('载具码')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="stackNo">
              <a-input v-model="model.stackNo" :placeholder="$t('请输入载具码')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('备份时间')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="bakTime">
              <j-date :placeholder="$t('请选择备份时间')" v-model="model.bakTime"  style="width: 100%" />
            </a-form-model-item>
          </a-col>
          <!-- <a-col :span="12">
            <a-form-model-item :label="$t('备份日期')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="bakDate">
              <a-input v-model="model.bakDate" :placeholder="$t('请输入备份日期')"  ></a-input>
            </a-form-model-item>
          </a-col> -->
          <!-- <a-col :span="12">
            <a-form-model-item :label="$t('创建人')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="createBy">
              <a-input v-model="model.createBy" :placeholder="$t('请输入创建人')" style="width: 100%" />
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('创建日期')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="createTime">
              <j-date v-model="model.createTime" :placeholder="$t('请选择创建日期')" style="width: 100%" />
            </a-form-model-item>
          </a-col> -->
          <a-col :span="12">
            <a-form-model-item :label="$t('备份人')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="bakUser">
              <a-input v-model="model.bakUser" :placeholder="$t('请输入备份人')"  ></a-input>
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
    name: 'BusiGoodsAuditForm',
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
          add: "/busi/busiStockHis/add",
          edit: "/busi/busiStockHis/edit",
          queryById: "/busi/busiStockHis/queryById"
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
    this.guidanceConfig = await loadGuidanceConfig('SRC_VIEWS_WMS_BUSI_MODULES_BUSIGOODSAUDITFORM')
    
    // Keep original image loading logic
    getOperateList('src\views\wms\busi\modules\BusiGoodsAuditForm.vue').then((res) => {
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