<template>
   <a-spin :spinning="confirmLoading">
     <j-form-container :disabled="formDisabled">
       <!-- 主表单区域 -->
       <a-form-model ref="form" :model="model" :rules="validatorRules" slot="detail">
         <a-row>
          <a-col :xs="24" :sm="12">
            <a-form-model-item :label="$t('流程编号')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="flowNo">
              <a-input v-model="model.flowNo" :placeholder="$t('请输入流程编号')" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :xs="24" :sm="12">
            <a-form-model-item :label="$t('流程类型')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="flowType">
              <j-dict-select-tag type="list" v-model="model.flowType"  dictCode="operation" :placeholder="$t('请选择流程类型')" />
            </a-form-model-item>
          </a-col>
          <a-col :xs="24" :sm="12">
            <a-form-model-item :label="$t('流程名称')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="flowName">
              <a-input v-model="model.flowName" :placeholder="$t('请输入流程名称')" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :xs="24" :sm="12">
            <a-form-model-item :label="$t('流程描述')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="flowDesc">
              <a-input v-model="model.flowDesc" :placeholder="$t('请输入流程描述')" ></a-input>
            </a-form-model-item>
          </a-col>
          <!-- <a-col :xs="24" :sm="12">
            <a-form-model-item label="物料分类" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="gtypeCode">
              <j-search-select-tag v-model="model.gtypeCode" dict="conf_mat_stor_type_marked,mat_stor_type_desc,mat_stor_type_no" placeholder="请选择物料分类" />
            </a-form-model-item>
          </a-col> -->
          <!-- <a-col :xs="24" :sm="12">
            <a-form-model-item label="物料件号" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="goodsNo">
              <j-search-select-tag v-model="model.goodsNo" dict="base_goods,goods_name,goods_no" placeholder="请选择物料件号" />
            </a-form-model-item>
          </a-col> -->
          <!-- <a-col :xs="24" :sm="12">
            <a-form-model-item label="仓库代码" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="wareCode">
              <j-search-select-tag v-model="model.wareCode" dict="conf_wh,wh_name,wh_no" placeholder="请选择仓库代码"/>
            </a-form-model-item>
          </a-col> -->
          <!-- <a-col :xs="24" :sm="12">
            <a-form-model-item label="库区编码" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="areaCode">
              <j-search-select-tag v-model="model.areaCode" dict="conf_stor_type,stor_type_name,stor_type_no" placeholder="请选择库区编码"/>
            </a-form-model-item>
          </a-col> -->
          <!-- <a-col :xs="24" :sm="12">
            <a-form-model-item label="库区名称" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="areaName">
              <a-input v-model="model.areaName" placeholder="请输入库区名称" ></a-input>
            </a-form-model-item>
          </a-col> -->
          <!-- <a-col :xs="24" :sm="12">
            <a-form-model-item label="供应商代码" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="suplyCode">
              <j-search-select-tag v-model="model.suplyCode" dict="base_supply,supply_zh_name,supply_no" placeholder="请选择供应商代码"/>
            </a-form-model-item>
          </a-col> -->
        </a-row>
      </a-form-model>
     </j-form-container>
      <!-- 子表单区域 -->
      <a-tabs v-model="activeKey" @change="handleChangeTabs">
        <a-tab-pane :tab="$t('流程配置子')" :key="refKeys[0]" :forceRender="true">
          <j-editable-table
            :ref="refKeys[0]"
            :loading="pzFlowTaskTable.loading"
            :columns="pzFlowTaskTable.columns"
            :dataSource="pzFlowTaskTable.dataSource"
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
    name: 'PzFlowForm',
    mixins: [JEditableTableModelMixin],
    components: {
    },
    data() {
      return {
      // Operation guidance config (initially empty, loaded from backend)
      guidanceConfig: {},
      imgUrl: '',
        labelCol: {
          xs: { span: 24 },
          sm: { span: 9 },
        },
        wrapperCol: {
          xs: { span: 24 },
          sm: { span: 14 },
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
          flowNo: [
              { required: true, message: '请输入流程编号!'},
           ],
           flowName: [
              { required: true, message: '请输入流程名称!'},
           ],
           flowDesc: [
              { required: true, message: '请输入流程描述!'},
           ],
        },
        // 新增时子表默认添加几行空数据
        addDefaultRowNum: 1,
        refKeys: ['pzFlowTask', ],
        tableKeys:['pzFlowTask', ],
        activeKey: 'pzFlowTask',
        // 流程配置子
        pzFlowTaskTable: {
          loading: false,
          dataSource: [],
          columns: [
            {
              title: this.$t('序号'),
              key: 'seq',
              type: FormTypes.input,
              width:"200px",
              placeholder: this.$t('请输入序号'),
              defaultValue:'',
            },
            {
              title: this.$t('任务编码'),
              key: 'taskCode',
              type: FormTypes.input,
              width:"200px",
              placeholder: this.$t('请输入任务编码'),
              defaultValue:'',
            },
            {
              title: this.$t('任务名称'),
              key: 'taskName',
              type: FormTypes.input,
              width:"200px",
              placeholder: this.$t('请输入任务名称'),
              defaultValue:'',
            },
            {
              title: this.$t('括号内描述'),
              key: 'describe',
              type: FormTypes.input,
              width:"200px",
              placeholder: this.$t('请输入括号内描述'),
              defaultValue:'',
            },
          ]
        },
        url: {
          add: "/pz/pzFlow/add",
          edit: "/pz/pzFlow/edit",
          pzFlowTask: {
            list: '/pz/pzFlow/queryPzFlowTaskByMainId'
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
    this.guidanceConfig = await loadGuidanceConfig('SRC_VIEWS_WMS_PZ_MODULES_PZFLOWFORM')
    
    // Keep original image loading logic
    getOperateList('src\views\wms\pz\modules\PzFlowForm.vue').then((res) => {
      this.imgUrl = res
    })
  },
  created() {
    },
    methods: {
     addBefore(){
            this.pzFlowTaskTable.dataSource=[]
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
        if (this.model.flowNo) {
          let params = { id: this.model.flowNo }
          this.requestSubTableData(this.url.pzFlowTask.list, params, this.pzFlowTaskTable)
        }
      },
      //校验所有一对一子表表单
    validateSubForm(allValues){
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
          pzFlowTaskList: allValues.tablesValue[0].values,
        }
      },
      validateError(msg){
        this.$message.error(msg)
      },
     close() {
        this.visible = false
        this.$emit('close')
        this.$refs.form.clearValidate();
      },

    }
  }
</script>

<style scoped>
</style>