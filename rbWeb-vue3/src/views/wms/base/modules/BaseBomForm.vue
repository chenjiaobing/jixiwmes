<template>
   <a-spin :spinning="confirmLoading">
     <j-form-container :disabled="formDisabled">
       <!-- 主表单区域 -->
       <template v-slot:detail>
<a-form-model ref="form" :model="model" :rules="validatorRules" >
         <a-row>
          <a-col :xs="24" :sm="12">
            <a-form-model-item :label="$t('序号')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="seq">
              <a-input v-model="model.seq " :placeholder="$t('自动生成')" ></a-input>
            </a-form-model-item>
          </a-col>
           <a-col :xs="24" :sm="12">
             <a-form-model-item :label="$t('版本号')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="version">
               <a-input v-model="model.version" :placeholder="$t('版本号')" ></a-input>
             </a-form-model-item>
           </a-col>
           <a-col :xs="24" :sm="12">
             <a-form-model-item :label="$t('BOM类型')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="assemblyType">
               <!-- <a-input v-model="model.assemblyType" :placeholder="$t('BOM类型')" ></a-input> -->
              <j-dict-select-tag v-model="model.assemblyType" dictCode="assemby_type" placeholder="请选择" />
             </a-form-model-item>
           </a-col>
          <a-col :xs="24" :sm="12">
            <a-form-model-item :label="$t('物料件号')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="motherNo1">
              <j-popup
                v-model="model.motherNo1"
                field="motherNo1"
                org-fields="material_code,material_name,basic_unit,supply_no,supplier_name"
                dest-fields="motherNo1,wholeZhName,unit,wholeSupplyNo,wholeSupply"
                code="base_goods_sup"
                :multi="false"
                @input="popupCallback"
                :placeholder="$t('请选择')"
                />
            </a-form-model-item>
          </a-col>
          <a-col :xs="24" :sm="12">
            <a-form-model-item :label="$t('物料名称')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="wholeZhName">
              <a-input v-model="model.wholeZhName" :placeholder="$t('请输入物料名称')"  disabled></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :xs="24" :sm="12">
            <a-form-model-item :label="$t('单位')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="unit">
              <a-input v-model="model.unit" :placeholder="$t('请输入单位')" disabled></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :xs="24" :sm="12">
             <a-form-model-item :label="$t('供应商代码')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="wholeSupplyNo">
               <a-input v-model="model.wholeSupplyNo" :placeholder="$t('请输入供应商代码')" disabled></a-input>
             </a-form-model-item>
           </a-col>
           <a-col :xs="24" :sm="12">
             <a-form-model-item :label="$t('供应商名称')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="wholeSupply">
               <a-input v-model="model.wholeSupply" :placeholder="$t('请输入供应商名称')" disabled></a-input>
             </a-form-model-item>
           </a-col>


        </a-row>
      </a-form-model>
</template>
     </j-form-container>
      <!-- 子表单区域 -->
      <a-tabs v-model="activeKey" @change="handleChangeTabs">
        <a-tab-pane :tab="$t('BOM子件管理')" :key="refKeys[0]" :forceRender="true">
          <j-editable-table
            :ref="refKeys[0]"
            :loading="baseBomChildrenTable.loading"
            :columns="baseBomChildrenTable.columns"
            :dataSource="baseBomChildrenTable.dataSource"
            :maxHeight="300"
            :disabled="formDisabled"
            :rowNumber="true"
            :rowSelection="true"
            :actionButton="true"/>
        </a-tab-pane>
      </a-tabs>
    </a-spin>
</template>

<script>

  import { FormTypes,getRefPromise,VALIDATE_NO_PASSED } from '@/utils/JEditableTableUtil'
  import { JEditableTableModelMixin } from '@/mixins/JEditableTableModelMixin'
  import { validateDuplicateValue } from '@/utils/util'

  export default {
    name: 'BaseBomForm',
    mixins: [JEditableTableModelMixin],
    components: {
    },
    data() {
      return {
        labelCol: {
          xs: { span: 24 },
          sm: { span: 6 },
        },
        wrapperCol: {
          xs: { span: 24 },
          sm: { span: 16 },
        },
        labelCol2: {
          xs: { span: 24 },
          sm: { span: 3 },
        },
        wrapperCol2: {
          xs: { span: 24 },
          sm: { span: 20 },
        },
        model:{
        },
        validatorRules: {
          version: [
              { required: true, message: '请输入版本号!'},
           ],
           assemblyType: [
              { required: true, message: '请选择BOM类型!'},
           ],
           motherNo1: [
              { required: true, message: '请选择总成件号!'},
           ],
           motherNo2: [
              // { required: true, message: '请输入母件号2!'},
           ],
           motherNo3: [
              // { required: true, message: '请输入母件号3!'},
           ],
           wholeZhName: [
              { required: true, message: '请输入总成中文名称!'},
           ],
          //  wholeEnName: [
          //     { required: true, message: '请输入总成英文名称!'},
          //  ],
           unit: [
              { required: true, message: '请输入单位!'},
           ],
        },
        // 新增时子表默认添加几行空数据
        addDefaultRowNum: 1,
        refKeys: ['baseBomChildren', ],
        tableKeys:['baseBomChildren', ],
        activeKey: 'baseBomChildren',
        // BOM子件管理
        baseBomChildrenTable: {
          loading: false,
          dataSource: [],
          columns: [
            // {
            //   title: this.$t('序号'),
            //   key: 'seq',
            //   type: FormTypes.input,
            //   width:"200px",
            //   placeholder: '请输入${title}',
            //   defaultValue:'',
            // },
            {
              title: this.$t('子件号'),
              key: 'sonNo1',
              type: FormTypes.popup,
              popupCode:"base_goods_sup",
              destFields:"sonNo1,goodsZhName,unit,zjSupplyNo,zjSupply",
              orgFields:"material_code,material_name,basic_unit,supply_no,supplier_name",
              width:"200px",
              placeholder: '请输入${title}',
              defaultValue:'',
              validateRules: [{ required: true, message: '${title}不能为空' }],
            },
            {
              title: this.$t('物料中文名'),
              key: 'goodsZhName',
              type: FormTypes.input,
              width:"200px",
              placeholder: '请输入${title}',
              defaultValue:'',
              disabled:true
            },
            {
              title: this.$t('单位'),
              key: 'unit',
              type: FormTypes.input,
              width:"200px",
              placeholder: '请输入${title}',
              defaultValue:'',
              disabled:true
            },
            {
              title: this.$t('子件供应商代码'),
              key: 'zjSupplyNo',
              type: FormTypes.input,
              width:"200px",
              placeholder: '请输入${title}',
              defaultValue:'',
              disabled:true
            },
            {
              title: this.$t('子件供应商'),
              key: 'zjSupply',
              type: FormTypes.input,
              width:"200px",
              placeholder: '请输入${title}',
              defaultValue:'',
              disabled:true
            },
             {
              title: this.$t('数量'),
              key: 'bomNum',
              type: FormTypes.input,
              width:"200px",
              placeholder: '请输入${title}',
              defaultValue:'',
              validateRules: [{ required: true, message: '${title}不能为空' }],
            },
            // {
            //   // title: this.$t('子件号2'),
            //   title: this.$t('替代料1'),
            //   key: 'sonNo2',
            //   type: FormTypes.input,
            //   width:"200px",
            //   placeholder: '请输入${title}',
            //   defaultValue:'',
            // },
            // {
            //   // title: this.$t('子件号3'),
            //   title: this.$t('替代料2'),
            //   key: 'sonNo3',
            //   type: FormTypes.input,
            //   width:"200px",
            //   placeholder: '请输入${title}',
            //   defaultValue:'',
            // },
            // {
            //   title: this.$t('物料英文名'),
            //   key: 'goodsEnName',
            //   type: FormTypes.input,
            //   width:"170px",
            //   placeholder: '请输入${title}',
            //   defaultValue:'',
            // },

          ]
        },
        url: {
          add: "/base/baseBom/add",
          edit: "/base/baseBom/edit",
          baseBomChildren: {
            list: '/base/baseBom/queryBaseBomChildrenByMainId'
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
      formDisabled() {
        return this.disabled
      },
    },
    created () {
    },
    methods: {
     addBefore() {
            this.baseBomChildrenTable.dataSource=[]
      },
      getAllTable() {
        let values = this.tableKeys.map(key => getRefPromise(this, key))
        return Promise.all(values)
      },
      /** 调用完edit()方法之后会自动调用此方法 */
      editAfter() {
        this.$nextTick(() => {
        })
        // 加载子表数据
        if (this.model.id) {
          let params = { id: this.model.seq }
          this.requestSubTableData(this.url.baseBomChildren.list, params, this.baseBomChildrenTable)
        }
      },
      //校验所有一对一子表表单
    validateSubForm(allValues) {
        return new Promise((resolve,reject)=>{
          Promise.all([
          ]).then(() => {
            resolve(allValues)
          }).catch(e => {
            if (e.error === VALIDATE_NO_PASSED) {
              // 如果有未通过表单验证的子表，就自动跳转到它所在的tab
              this.activeKey = e.index == null ? this.activeKey : this.refKeys[e.index]
            } else {
              console.error(e)
            }
          })
        })
    },
      /** 整理成formData */
      classifyIntoFormData(allValues) {
        let main = Object.assign(this.model, allValues.formValue)

        return {
          ...main, // 展开
          baseBomChildrenList: allValues.tablesValue[0].values,
        }
      },
      validateError(msg) {
        this.$message.error(msg)
      },
     close() {
        this.visible = false
        this.$emit('close')
        this.$refs.form.clearValidate();
      },
     popupCallback(value,row) {
        this.model = Object.assign(this.model, row);
     },

    }
  }
</script>

<style scoped>
</style>
