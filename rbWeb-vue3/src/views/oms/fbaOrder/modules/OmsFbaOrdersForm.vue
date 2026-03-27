<template>
  <a-spin :spinning="confirmLoading">
    <j-form-container :disabled="formDisabled">
      <!-- 主表单区域 -->
      <template v-slot:detail>
<a-form-model ref="form" :model="model" :rules="validatorRules" >
        <a-row>
          <a-col :span="24" >
            <a-form-model-item label="订单编号" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="omsOrderCode">
              <a-input v-model="model.omsOrderCode" placeholder="请输入订单编号" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24" >
            <a-form-model-item label="物料编码" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="omsGoodsCode">
              <a-input v-model="model.omsGoodsCode" placeholder="请输入物料件号" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24" >
            <a-form-model-item label="物料名称" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="omsGoodsName">
              <a-input v-model="model.omsGoodsName" placeholder="请输入物料名称" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24" >
            <a-form-model-item label="物料分类" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="omsGoodsType">
              <a-input v-model="model.omsGoodsType" placeholder="请输入物料分类" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24" >
            <a-form-model-item label="下单数量" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="omsBuyorderNumber">
              <a-input v-model="model.omsBuyorderNumber" placeholder="请输入下单数量" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24" >
            <a-form-model-item label="计划需求数量" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="omsShipmentsNumber">
              <a-input v-model="model.omsShipmentsNumber" placeholder="请输入计划需求数量" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24" >
            <a-form-model-item label="退货数量" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="omsSalesreturnNumber">
              <a-input v-model="model.omsSalesreturnNumber" placeholder="请输入退货数量" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24" >
            <a-form-model-item label="物料规格" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="omsGoodsSpecification">
              <a-input v-model="model.omsGoodsSpecification" placeholder="请输入物料规格" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24" >
            <a-form-model-item label="是否赠品" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="omsWhetherGift">
              <a-input v-model="model.omsWhetherGift" placeholder="请输入是否赠品" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24" >
            <a-form-model-item label="物料包装" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="omsGoodsPackage">
              <a-input v-model="model.omsGoodsPackage" placeholder="请输入物料包装" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24" >
            <a-form-model-item label="包装体积" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="omsPackageVolume">
              <a-input v-model="model.omsPackageVolume" placeholder="请输入包装体积" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24" >
            <a-form-model-item label="物料重量" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="omsGoodsWeight">
              <a-input v-model="model.omsGoodsWeight" placeholder="请输入物料重量" ></a-input>
            </a-form-model-item>
          </a-col>
        </a-row>
      </a-form-model>
</template>
    </j-form-container>
      <!-- 子表单区域 -->
    <a-tabs v-model="activeKey" @change="handleChangeTabs">
      <a-tab-pane tab="oms_fba_orders_detail" :key="refKeys[0]" :forceRender="true">
        <j-editable-table
          :ref="refKeys[0]"
          :loading="omsFbaOrdersDetailTable.loading"
          :columns="omsFbaOrdersDetailTable.columns"
          :dataSource="omsFbaOrdersDetailTable.dataSource"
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

  import { getAction } from '@/api/manage'
  import { FormTypes,getRefPromise,VALIDATE_NO_PASSED } from '@/utils/JEditableTableUtil'
  import { JEditableTableModelMixin } from '@/mixins/JEditableTableModelMixin'
  import { validateDuplicateValue } from '@/utils/util'

  export default {
    name: 'OmsFbaOrdersForm',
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
        // 新增时子表默认添加几行空数据
        addDefaultRowNum: 1,
        validatorRules: {
        },
        refKeys: ['omsFbaOrdersDetail', ],
        tableKeys:['omsFbaOrdersDetail', ],
        activeKey: 'omsFbaOrdersDetail',
        // oms_fba_orders_detail
        omsFbaOrdersDetailTable: {
          loading: false,
          dataSource: [],
          columns: [
            {
              title: '订单编号',
              key: 'omsOrderCode',
              type: FormTypes.input,
              width:"200px",
              placeholder: '请输入${title}',
              defaultValue:'',
            },
            {
              title: '物料编码',
              key: 'omsGoodsCode',
              type: FormTypes.input,
              width:"200px",
              placeholder: '请输入${title}',
              defaultValue:'',
            },
            {
              title: '物料名称',
              key: 'omsGoodsName',
              type: FormTypes.input,
              width:"200px",
              placeholder: '请输入${title}',
              defaultValue:'',
            },
            {
              title: '物料分类',
              key: 'omsGoodsType',
              type: FormTypes.input,
              width:"200px",
              placeholder: '请输入${title}',
              defaultValue:'',
            },
            {
              title: '下单数量',
              key: 'omsBuyorderNumber',
              type: FormTypes.input,
              width:"200px",
              placeholder: '请输入${title}',
              defaultValue:'',
            },
            {
              title: '计划需求数量',
              key: 'omsShipmentsNumber',
              type: FormTypes.input,
              width:"200px",
              placeholder: '请输入${title}',
              defaultValue:'',
            },
            {
              title: '退货数量',
              key: 'omsSalesreturnNumber',
              type: FormTypes.input,
              width:"200px",
              placeholder: '请输入${title}',
              defaultValue:'',
            },
            {
              title: '物料规格',
              key: 'omsGoodsSpecification',
              type: FormTypes.input,
              width:"200px",
              placeholder: '请输入${title}',
              defaultValue:'',
            },
            {
              title: '是否赠品',
              key: 'omsWhetherGift',
              type: FormTypes.input,
              width:"200px",
              placeholder: '请输入${title}',
              defaultValue:'',
            },
            {
              title: '物料包装',
              key: 'omsGoodsPackage',
              type: FormTypes.input,
              width:"200px",
              placeholder: '请输入${title}',
              defaultValue:'',
            },
            {
              title: '包装体积',
              key: 'omsPackageVolume',
              type: FormTypes.input,
              width:"200px",
              placeholder: '请输入${title}',
              defaultValue:'',
            },
            {
              title: '物料重量',
              key: 'omsGoodsWeight',
              type: FormTypes.input,
              width:"200px",
              placeholder: '请输入${title}',
              defaultValue:'',
            },
          ]
        },
        url: {
          add: "/jeeoms/omsFbaOrders/add",
          edit: "/jeeoms/omsFbaOrders/edit",
          queryById: "/jeeoms/omsFbaOrders/queryById",
          omsFbaOrdersDetail: {
            list: '/jeeoms/omsFbaOrders/queryOmsFbaOrdersDetailByMainId'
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
        this.omsFbaOrdersDetailTable.dataSource=[]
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
          let params = { id: this.model.id }
          this.requestSubTableData(this.url.omsFbaOrdersDetail.list, params, this.omsFbaOrdersDetailTable)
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
          omsFbaOrdersDetailList: allValues.tablesValue[0].values,
        }
      },
      validateError(msg) {
        this.$message.error(msg)
      },

    }
  }
</script>

<style scoped>
</style>
