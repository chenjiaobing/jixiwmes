<template>
  <a-spin :spinning="confirmLoading">
    <j-form-container :disabled="formDisabled">
      <a-form-model ref="form" :model="model" :rules="validatorRules" slot="detail">
        <a-row>
          <a-col :span="12">
            <a-form-model-item :label="$t('仓库')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="whNo">
               <j-search-select-tag v-model="model.whNo" dict="conf_wh,wh_name,warehouseCode" :placeholder="$t('请选择仓库')" />
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('供应商代码')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="supplyNo">
              <!-- <a-input v-model="model.supplyNo" :placeholder="$t('请输入供应商代码')" ></a-input> -->
              <j-popup
                v-model="model.supplyNo"
                field="supplyNo"
                org-fields="supply_no,supply_zh_name"
                dest-fields="supplyNo,supplyName"
                code="base_supply"
                :multi="false"
                :param="param1"
                @input="popupCallback"
                :placeholder="$t('请选择')"
                />
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('供应商名称')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="supplyName">
              <a-input v-model="model.supplyName" :placeholder="$t('请输入供应商名称')" disabled ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('物料件号')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="materialCode">
              <j-popup
                v-model="model.materialCode"
                field="materialCode"
                org-fields="materialCode,materialName,goods_type,mat_stor_type_desc"
                dest-fields="materialCode,materialName,goodsType,goodsTypeDesc"
                code="base_goods"
                :multi="false"
                :placeholder="$t('请选择')"
                @input="popupCallback"
                :disabled="flag"
                />
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('物料名称')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="materialName">
              <a-input v-model="model.materialName" :placeholder="$t('请输入物料名称')" :disabled="flag" disabled></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('流程分类')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="goodsType">
              <a-input v-model="model.goodsType" :placeholder="$t('请输入流程分类')" :disabled="flag" disabled></a-input>
              <!-- <j-popup
                v-model="model.goodsType"
                field="goodsType"
                org-fields="mat_stor_type_desc,mat_stor_type_no"
                dest-fields="goodsTypeDesc,goodsType"
                code="conf_mat_stor_type_marked"
                :multi="false"
                @input="popupCallback"
                :placeholder="$t('请选择')"
              /> -->
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('流程分类描述')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="goodsTypeDesc">
              <a-input v-model="model.goodsTypeDesc" :placeholder="$t('请输入流程分类描述')" disabled></a-input>
            </a-form-model-item>
          </a-col>
<!--          <a-col :span="12">-->
<!--            <a-form-model-item :label="$t('供应商物料编码')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="supplyGoodsNo">-->
<!--              <a-input v-model="model.supplyGoodsNo" :placeholder="$t('请输入供应商物料编码')" :disabled="flag" ></a-input>-->
<!--            </a-form-model-item>-->
<!--          </a-col>-->
          <a-col :span="12">
            <a-form-model-item :label="$t('堆码层数')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="dmNum">
              <a-input v-model="model.dmNum" :placeholder="$t('请输入堆码层数')" :disabled="flag" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('堆码每层箱数')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="dmBoxNum">
              <a-input v-model="model.dmBoxNum" :placeholder="$t('请输入堆码每层箱数')" :disabled="flag" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('每箱数量')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="eachDBoxNum">
              <a-input v-model="model.eachDBoxNum" :placeholder="$t('请输入每箱数量')"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('检验类型')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="mianjianType">
              <j-dict-select-tag type="select" v-model="model.mianjianType" dictCode="is_mianjian"
        :placeholder="$t('请选择检验类型')" :disabled="flag"/>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item :label="$t('是否带板')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="isStack">
              <j-dict-select-tag type="radio" v-model="model.isStack" dictCode="is_select"
               :placeholder="$t('请选择是否带板')" :disabled="flag"/>
            </a-form-model-item>
          </a-col>
<!--          <a-col :span="12">-->
<!--            <a-form-model-item :label="$t('有效开始时间')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="actStartDate">-->
<!--              <j-date :placeholder="$t('请选择有效开始时间')"  v-model="model.actStartDate"-->
<!--               :show-time="true" date-format="YYYY-MM-DD HH:mm:ss"-->
<!--                style="width: 100%" :disabled="flag" />-->
<!--            </a-form-model-item>-->
<!--          </a-col>-->
<!--          <a-col :span="12">-->
<!--            <a-form-model-item :label="$t('有效结束时间')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="actEndDate">-->
<!--              <j-date :placeholder="$t('请选择有效结束时间')"  v-model="model.actEndDate" -->
<!--              :show-time="true" date-format="YYYY-MM-DD HH:mm:ss" style="width: 100%" :disabled="flag"/>-->
<!--            </a-form-model-item>-->
<!--          </a-col>-->
          <a-col :span="12">
            <a-form-model-item :label="$t('物料供应商附件')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="goodsSupplyFileId">
              <!-- <a-input v-model="model.goodsSupplyFileId" :placeholder="$t('请输入物料供应商附件')"  ></a-input> -->
              <j-upload v-model="model.goodsSupplyFileId" :disabled="flag"></j-upload>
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
    name: 'BaseGoodsSupplyForm',
    components: {
    },
    props: {
      //表单禁用
      disabled: {
        type: Boolean,
        default: false,
        required: false
      },
      flag: {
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
          sm: { span: 15 },
        },
        param1:{
          supply_no1: this.$store.getters.authSql.supplyAuthSql
          },
        confirmLoading: false,
        validatorRules: {
          whNo: [ { required: true, message: '${title}不能为空'}, ],
          materialCode: [ { required: true, message: '${title}不能为空'}, ],
          supplyNo: [ { required: true, message: '${title}不能为空'}, ],
          dmNum: [ { required: true, message: '${title}不能为空'}, ],
          dmBoxNum: [ { required: true, message: '${title}不能为空'}, ],
          eachDBoxNum: [ { required: true, message: '${title}不能为空'}, ],
          isStack: [ { required: true, message: '${title}不能为空'}, ],

        },
        url: {
          add: "/base/baseGoodsSupply/add",
          edit: "/base/baseGoodsSupply/edit",
          queryById: "/base/baseGoodsSupply/queryById"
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
    this.guidanceConfig = await loadGuidanceConfig('SRC_VIEWS_WMS_BASE_MODULES_BASEGOODSSUPPLYFORM')
    
    // Keep original image loading logic
    getOperateList('src\views\wms\base\modules\BaseGoodsSupplyForm.vue').then((res) => {
      this.imgUrl = res
    })
  },
  created() {
       //备份model原始值
      this.modelDefault = JSON.parse(JSON.stringify(this.model));
      console.log(this.$store.getters.authSql.supplyAuthSql,"sql")
    },
    methods: {
      add () {
        this.edit(this.modelDefault);
      },
      edit (record) {
        this.model = Object.assign({}, record);
        this.visible = true;
      },
      submitForm (flag) {
        const that = this;
        // 触发表单验证
        this.$refs.form.validate(valid => {
          if (valid || flag) {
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
      popupCallback(value,row){
         this.model = Object.assign(this.model, row);
      },
    }
  }
</script>