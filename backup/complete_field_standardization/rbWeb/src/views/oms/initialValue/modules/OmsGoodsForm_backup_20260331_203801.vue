<template>
  <a-spin :spinning="confirmLoading">
    <j-form-container :disabled="formDisabled">
      <!-- 主表单区域 -->
      <a-form-model ref="form" :model="model" :rules="validatorRules" slot="detail">
        <a-row>
          <a-col :span="8">
            <a-form-model-item :label="$t('仓库')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="whNo">
              <j-search-select-tag v-model="model.whNo" dict="conf_wh,wh_name,warehouseCode" :placeholder="$t('请选择仓库')" />
            </a-form-model-item>
          </a-col>
          <a-col :span="8" >
            <a-form-model-item label="物料名称" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="omsGoodsName">
              <a-input v-model="model.omsGoodsName" placeholder="请输入物料名称" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8" >
            <a-form-model-item label="物料编码" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="omsGoodsCode">
              <a-input v-model="model.omsGoodsCode" placeholder="请输入物料件号" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item :label="$t('有效期（天）')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="actDay">
              <a-input v-model="model.actDay" :placeholder="$t('请输入有效期（天）')"></a-input>
            </a-form-model-item>
          </a-col>
          <!-- <a-col :span="8" >
            <a-form-model-item label="物料型号" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="omsGoodsType">
              <a-input v-model="model.omsGoodsType" placeholder="请输入物料型号" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8" >
            <a-form-model-item label="物料规格" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="omsGoodsSize">
              <a-input v-model="model.omsGoodsSize" placeholder="请输入物料规格" ></a-input>
            </a-form-model-item>
          </a-col> -->
          <!-- <a-col :span="8" >
            <a-form-model-item label="物料颜色" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="omsGoodsColour">
              <a-input v-model="model.omsGoodsColour" placeholder="请输入物料颜色" ></a-input>
            </a-form-model-item>
          </a-col> -->
          <!-- <a-col :span="8" >
            <a-form-model-item label="物料品牌" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="omsGoodsBrand">
              <a-input v-model="model.omsGoodsBrand" placeholder="请输入物料品牌" ></a-input>
            </a-form-model-item>
          </a-col> -->
          <!-- <a-col :span="8" >
            <a-form-model-item label="单位" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="omsGoodsUnit">
              <a-input v-model="model.omsGoodsUnit" placeholder="请输入单位" ></a-input>
            </a-form-model-item>
          </a-col> -->

          <a-col :span="8">
            <a-form-model-item :label="$t('基本单位')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="omsGoodsUnit">
              <j-popup
                v-model="model.omsGoodsUnit"
                field="omsGoodsUnit"
                org-fields="unit"
                dest-fields="omsGoodsUnit"
                code="base_unit"
                :multi="false"
                :placeholder="$t('请选择')"
              />
            </a-form-model-item>
          </a-col>
          <!-- <a-col :span="8" >
            <a-form-model-item label="物料描述" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="omsGoodsDetail">
              <a-input v-model="model.omsGoodsDetail" placeholder="请输入物料描述" ></a-input>
            </a-form-model-item>
          </a-col> -->
          <a-col :span="8">
            <a-form-model-item :label="$t('物料分类')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="omsGoodsType">
              <j-popup
                v-model="model.omsGoodsType"
                field="omsGoodsType"
                org-fields="mat_stor_type_desc,mat_stor_type_no"
                dest-fields="omsGoodsDetail,omsGoodsType"
                code="conf_mat_stor_type_marked"
                :multi="false"
                @input="popupCallback"
                :placeholder="$t('请选择')"
              />
            </a-form-model-item>
          </a-col>
          <a-col :span="8">
            <a-form-model-item :label="$t('物料分类描述')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="omsGoodsDetail">
              <a-input v-model="model.omsGoodsDetail" :placeholder="$t('请输入物料分类描述')" disabled></a-input>
            </a-form-model-item>
          </a-col>

          <a-col :span="8">
            <a-form-model-item :label="$t('检验类型')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="mianjianType">
              <j-search-select-tag v-model="model.mianjianType" dict="is_mianjian" :placeholder="$t('请选择检验类型')" />
            </a-form-model-item>
          </a-col>
          <!-- <a-col :span="8" >
            <a-form-model-item label="供应商代码" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="omsSupCode">
              <a-input v-model="model.omsSupCode" placeholder="请输入供应商代码" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8" >
            <a-form-model-item label="供应商名称" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="omsSupName">
              <a-input v-model="model.omsSupName" placeholder="请输入供应商名称" ></a-input>
            </a-form-model-item>
          </a-col> -->
          <!-- <a-col :span="8" >
            <a-form-model-item label="客户编码" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="omsCusCode">
              <a-input v-model="model.omsCusCode" placeholder="请输入客户编码" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8" >
            <a-form-model-item label="供应商名称" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="omsCusName">
              <a-input v-model="model.omsCusName" placeholder="请输入供应商名称" ></a-input>
            </a-form-model-item>
          </a-col> -->
          <a-col :span="8" >
            <a-form-model-item :label="$t('长')+ '('+ this.$store.state.app.lengthUnit+')'" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="omsLongs">
              <a-input v-model="model.omsLongs" placeholder="请输入长" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8" >
            <a-form-model-item :label="$t('宽')+ '('+ this.$store.state.app.lengthUnit+')'" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="omsWidths">
              <a-input v-model="model.omsWidths" placeholder="请输入宽" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8" >
            <a-form-model-item :label="$t('高')+ '('+ this.$store.state.app.lengthUnit+')'" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="omsHeighs">
              <a-input v-model="model.omsHeighs" placeholder="请输入高" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8" >
            <a-form-model-item :label="$t('净重')+ '('+ this.$store.state.app.weightUnit+')'" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="omsSuttle">
              <a-input v-model="model.omsSuttle" placeholder="请输入净重" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8" >
            <a-form-model-item :label="$t('毛重')+ '('+ this.$store.state.app.weightUnit+')'" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="omsSuttle">
              <a-input v-model="model.omsRoughWeight" placeholder="请输入净重" ></a-input>
            </a-form-model-item>
          </a-col>
          <!-- <a-col :span="8" >
            <a-form-model-item label="仓库物料编码" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="warehouseCode">
              <a-input v-model="model.warehouseCode" placeholder="请输入仓库物料编码" ></a-input>
            </a-form-model-item>
          </a-col> -->
          <!-- <a-col :span="8" >
            <a-form-model-item label="重量" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="omsRoughWeight">
              <a-input v-model="model.omsRoughWeight" placeholder="请输入重量" ></a-input>
            </a-form-model-item>
          </a-col> -->
        </a-row>
      </a-form-model>
    </j-form-container>
      <!-- 子表单区域 -->
        <!-- <j-editable-table
          :ref="refKeys[0]"
          :loading="omsGoodsConfigTable.loading"
          :columns="omsGoodsConfigTable.columns"
          :dataSource="omsGoodsConfigTable.dataSource"
          :param="param1"
          :maxHeight="300"
          :disabled="formDisabled"
          :rowNumber="true"
          :rowSelection="true"
          :actionButton="true"/> -->
  </a-spin>
</template>

<script>
  import { changeUnit } from '@/utils/util'
  import { FormTypes,getRefPromise,VALIDATE_NO_PASSED } from '@/utils/JEditableTableUtil'
  import { JEditableTableModelMixin } from '@/mixins/JEditableTableModelMixin'
  import { validateDuplicateValue,replaceSqlKey} from '@/utils/util'
  import { httpAction,getAction } from '@/api/manage'
import OperateGuidance from '@/components/OperateGuidance'
import { loadGuidanceConfig } from '@/config/operateGuidance'

  export default {
    name: 'OmsGoodsForm',
    mixins: [JEditableTableModelMixin],
    components: {
    }  },
  async mounted() {
    // Dynamically load operation guidance config
    this.guidanceConfig = await loadGuidanceConfig('SRC_VIEWS_OMS_INITIALVALUE_MODULES_OMSGOODSFORM')
    
    // Keep original image loading logic
    getOperateList('src\views\oms\initialValue\modules\OmsGoodsForm.vue').then((res) => {
      this.imgUrl = res
    })
  },
  created() {
      console.log(replaceSqlKey(this.$store.getters.authSql.supplyAuthSql,'supply_no','oms_supply_code'),'999');
    },
    data() {
      return {
      // Operation guidance config (initially empty, loaded from backend)
      guidanceConfig: {},
      imgUrl: '',
        labelCol: {
          xs: { span: 24 },
          sm: { span: 8 },
        },
        wrapperCol: {
          xs: { span: 24 },
          sm: { span: 16 },
        },
        model:{
        },
        param1:{
          supply_no1:replaceSqlKey(this.$store.getters.authSql.supplyAuthSql,'supply_no','oms_supply_code')
        },
        // 新增时子表默认添加几行空数据
        addDefaultRowNum: 1,
        validatorRules: {
           whNo: [ { required: true, message: '请选择仓库'}, ],
           omsGoodsName: [ { required: true, message: '请输入物料名称'}, ],
           omsGoodsCode: [ { required: true, message: '请输入物料件号'}, ],
           actDay: [ { required: true, message: '请输入有效期（天）'}, ],
           omsGoodsUnit: [ { required: true, message: '请选择基本单位'}, ],
           omsGoodsType: [ { required: true, message: '请选择物料分类'}, ],
           omsGoodsDetail: [ { required: true, message: '请输入物料分类描述'}, ],
           omsRoughWeight: [ { required: true, message: '请输入重量'}, ],
           mianjianType: [ { required: true, message: '请选择检验类型'}, ],
        },
        refKeys: ['omsGoodsConfig', ],
        tableKeys:['omsGoodsConfig', ],
        activeKey: 'omsGoodsConfig',
        // oms_goods_config
        omsGoodsConfigTable: {
          loading: false,
          dataSource: [],
          columns: [
            {
            title: '物料编码',
            key: 'omsGoodsConfigCode',
            type: FormTypes.popup,
            popupCode: 'oms_goods',
            destFields: 'omsGoodsConfigCode,omsGoodsName',
            orgFields: 'oms_goods_code,oms_goods_name',
            width: '200px',
            placeholder: '请输入${title}',
            validateRules: [{ required: true, message: '${title}不能为空' }],
          },
            {
              title: '物料名称',
              key: 'omsGoodsName',
              type: FormTypes.input,
              width:"200px",
              placeholder: '请输入${title}',
              defaultValue:'',
            },
            // {
            //   title: '拆合标志',
            //   key: 'omsDisassemblySign',
            //   type: FormTypes.input,
            //   width:"200px",
            //   placeholder: '请输入${title}',
            //   defaultValue:'',
            // },
            {
              title: '拆分数量',
              key: 'omsGoodsNum',
              type: FormTypes.input,
              width:"200px",
              placeholder: '请输入${title}',
              defaultValue:'',
              validateRules: [{ required: true, message: '${title}不能为空' }],
            },
            {
              title: '堆码层数',
              key: 'dmNum',
              type: FormTypes.input,
              width:"200px",
              placeholder: '请输入${title}',
              defaultValue:'',
              validateRules: [{ required: true, message: '${title}不能为空' }],
            },
            {
              title: '每层箱数',
              key: 'dmBoxNum',
              type: FormTypes.input,
              width:"200px",
              placeholder: '请输入${title}',
              defaultValue:'',
              validateRules: [{ required: true, message: '${title}不能为空' }],
            },
            {
              title: '每箱数量',
              key: 'eachDBoxNum',
              type: FormTypes.input,
              width:"200px",
              placeholder: '请输入${title}',
              defaultValue:'',
              validateRules: [{ required: true, message: '${title}不能为空' }],
            },
          ]
        },
        url: {
          add: "/jeeoms/omsGoods/add",
          edit: "/jeeoms/omsGoods/edit",
          queryById: "/jeeoms/omsGoods/queryById",
          omsGoodsConfig: {
            list: '/jeeoms/omsGoods/queryOmsGoodsConfigByMainId'
          },
        }
      }
    },
    props: {
      //表单禁用
      disabled: {
        type: Boolean,
        default: false,
        required: false
      }
    },
    computed: {
      formDisabled(){
        return this.disabled
      },
    }  },
  async mounted() {
    // Dynamically load operation guidance config
    this.guidanceConfig = await loadGuidanceConfig('SRC_VIEWS_OMS_INITIALVALUE_MODULES_OMSGOODSFORM')
    
    // Keep original image loading logic
    getOperateList('src\views\oms\initialValue\modules\OmsGoodsForm.vue').then((res) => {
      this.imgUrl = res
    })
  },
  created() {
    },
    methods: {
      addBefore(){
        this.omsGoodsConfigTable.dataSource=[]
      },
      getAllTable() {
        let values = this.tableKeys.map(key => getRefPromise(this, key))
        return Promise.all(values)
      },
      handleOk2 () {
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
      /** 调用完edit()方法之后会自动调用此方法 */
      editAfter() {
        this.$nextTick(() => {
        })
        let that = this
        // 加载子表数据
        if (this.model.id) {
          // 单位换算
          let lengthUnit = this.$store.state.app.lengthUnit
          let weightUnit = this.$store.state.app.weightUnit
          this.model.omsLongs = changeUnit(that.model.omsLongs,'CM',lengthUnit,)
          this.model.omsWidths = changeUnit(that.model.omsWidths,'CM',lengthUnit)
          this.model.omsHeighs = changeUnit(that.model.omsHeighs,'CM',lengthUnit)
          this.model.omsSuttle = changeUnit(that.model.omsSuttle,'CM',weightUnit)
          let params = { id: this.model.id }
          this.requestSubTableData(this.url.omsGoodsConfig.list, params, this.omsGoodsConfigTable)
        }
      },
      close() {
        this.visible = false
        this.$emit('close')
        console.log(this.model,'close')
      },

      //校验所有一对一子表表单
      validateSubForm(allValues){
          // return new Promise((resolve,reject)=>{
          //   Promise.all([
          //   ]).then(() => {
          //     resolve(allValues)
          //   }).catch(e => {
          //     if (e.error === VALIDATE_NO_PASSED) {
          //       // 如果有未通过表单验证的子表，就自动跳转到它所在的tab
          //       this.activeKey = e.index == null ? this.activeKey : this.refKeys[e.index]
          //     } else {
          //       console.error(e)
          //     }
          //   })
          // })
          return new Promise()
      },
      /** 整理成formData */
      classifyIntoFormData(allValues) {
        let lengthUnit = this.$store.state.app.lengthUnit
        let weightUnit = this.$store.state.app.weightUnit
        this.model.omsLongs = changeUnit(this.model.omsLongs,lengthUnit,'CM')
        this.model.omsWidths = changeUnit(this.model.omsWidths,lengthUnit,'CM')
        this.model.omsHeighs = changeUnit(this.model.omsHeighs,lengthUnit,'CM')
        this.model.omsSuttle = changeUnit(this.model.omsSuttle,weightUnit,'CM')
        let main = Object.assign(this.model, allValues.formValue)
        return {
          ...main, // 展开
          omsGoodsConfigList: allValues.tablesValue[0].values,
        }
      },
      validateError(msg){
        this.$message.error(msg)
      },
    popupCallback(value, row) {
      this.model = Object.assign(this.model, row)
    },
    }
  }
</script>

<style scoped>
</style>