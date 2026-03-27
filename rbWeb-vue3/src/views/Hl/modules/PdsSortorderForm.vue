
<template>
  <a-spin :spinning="confirmLoading">
    <j-form-container :disabled="formDisabled">
      <!-- 主表单区域 -->
      <template v-slot:detail>
<a-form-model ref="form" :model="model" :rules="validatorRules" >
        <a-row>
          <a-col :span="8" >
            <a-form-model-item label="订单编码" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="ordercode">
              <a-input v-model="model.ordercode" placeholder="请输入订单编码" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8" >
            <a-form-model-item label="公司编码" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="companyid">
              <a-input v-model="model.companyid" placeholder="请输入公司编码" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8" >
            <a-form-model-item label="订单日期" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="orderdate">
              <j-date placeholder="请选择订单日期" v-model="model.orderdate" style="width: 100%" />
            </a-form-model-item>
          </a-col>
          <a-col :span="8" >
            <a-form-model-item label="批次任务" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="taskcode">
              <a-input v-model="model.taskcode" placeholder="请输入批次任务" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8" >
            <a-form-model-item label="送货线路编码" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="linecode">
              <a-input v-model="model.linecode" placeholder="请输入送货线路编码" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8" >
            <a-form-model-item label="送货线路名称" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="linename">
              <a-input v-model="model.linename" placeholder="请输入送货线路名称" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8" >
            <a-form-model-item label="送货线路顺序" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="lineseqno">
              <a-input v-model="model.lineseqno" placeholder="请输入送货线路顺序" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8" >
            <a-form-model-item label="零售户编码" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="customercode">
              <a-input v-model="model.customercode" placeholder="请输入零售户编码" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8" >
            <a-form-model-item label="零售户名称" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="customername">
              <a-input v-model="model.customername" placeholder="请输入零售户名称" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8" >
            <a-form-model-item label="订单送货顺序" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="customerseqno">
              <a-input v-model="model.customerseqno" placeholder="请输入订单送货顺序" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8" >
            <a-form-model-item label="送货地址" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="distaddress">
              <a-input v-model="model.distaddress" placeholder="请输入送货地址" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8" >
            <a-form-model-item label="收获电话" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="distphone">
              <a-input v-model="model.distphone" placeholder="请输入收获电话" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8" >
            <a-form-model-item label="法人名称" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="distmanager">
              <a-input v-model="model.distmanager" placeholder="请输入法人名称" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8" >
            <a-form-model-item label="内管公司编码" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="companyidng">
              <a-input v-model="model.companyidng" placeholder="请输入内管公司编码" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8" >
            <a-form-model-item label="许可证编码" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="licensecode">
              <a-input v-model="model.licensecode" placeholder="请输入许可证编码" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8" >
            <a-form-model-item label="签收人" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="receiver">
              <a-input v-model="model.receiver" placeholder="请输入签收人" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8" >
            <a-form-model-item label="配送区域编码" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="regionid">
              <a-input v-model="model.regionid" placeholder="请输入配送区域编码" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8" >
            <a-form-model-item label="配送区域名称" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="regionname">
              <a-input v-model="model.regionname" placeholder="请输入配送区域名称" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8" >
            <a-form-model-item label="配送区域顺序" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="regionseq">
              <a-input v-model="model.regionseq" placeholder="请输入配送区域顺序" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8" >
            <a-form-model-item label="送货部编码" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="deliveryid">
              <a-input v-model="model.deliveryid" placeholder="请输入送货部编码" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8" >
            <a-form-model-item label="送货部顺序" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="deliveryseq">
              <a-input v-model="model.deliveryseq" placeholder="请输入送货部顺序" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8" >
            <a-form-model-item label="送货员" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="deliveryman">
              <a-input v-model="model.deliveryman" placeholder="请输入送货员" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8" >
            <a-form-model-item label="送货车牌号" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="deliverycar">
              <a-input v-model="model.deliverycar" placeholder="请输入送货车牌号" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8" >
            <a-form-model-item label="配送单编码" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="distno">
              <a-input v-model="model.distno" placeholder="请输入配送单编码" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8" >
            <a-form-model-item label="配送日期" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="distributedate">
              <a-input v-model="model.distributedate" placeholder="请输入配送日期" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8" >
            <a-form-model-item label="包装码" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="packbarcode">
              <a-input v-model="model.packbarcode" placeholder="请输入包装码" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="8" >
            <a-form-model-item label="订单订购数量" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="orderqty">
              <a-input-number v-model="model.orderqty" placeholder="请输入订单订购数量" style="width: 100%" />
            </a-form-model-item>
          </a-col>
        </a-row>
      </a-form-model>
</template>
    </j-form-container>
      <!-- 子表单区域 -->
    <a-tabs v-model="activeKey" @change="handleChangeTabs">
      <a-tab-pane tab="pds_sortorderdtl" :key="refKeys[0]" :forceRender="true">
        <j-editable-table
          :ref="refKeys[0]"
          :loading="pdsSortorderdtlTable.loading"
          :columns="pdsSortorderdtlTable.columns"
          :dataSource="pdsSortorderdtlTable.dataSource"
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
    name: 'PdsSortorderForm',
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
           ordercode: [
              { required: true, message: '请输入订单编码!'},
           ],
           companyid: [
              { required: true, message: '请输入公司编码!'},
           ],
           orderdate: [
              { required: true, message: '请输入订单日期!'},
           ],
           linecode: [
              { required: true, message: '请输入送货线路编码!'},
           ],
           linename: [
              { required: true, message: '请输入送货线路名称!'},
           ],
           lineseqno: [
              { required: true, message: '请输入送货线路顺序!'},
           ],
           customercode: [
              { required: true, message: '请输入零售户编码!'},
           ],
           customername: [
              { required: true, message: '请输入零售户名称!'},
           ],
           customerseqno: [
              { required: true, message: '请输入订单送货顺序!'},
           ],
           distmanager: [
              { required: true, message: '请输入法人名称!'},
           ],
           regionid: [
              { required: true, message: '请输入配送区域编码!'},
           ],
           regionname: [
              { required: true, message: '请输入配送区域名称!'},
           ],
           regionseq: [
              { required: true, message: '请输入配送区域顺序!'},
           ],
           deletemark: [
              { required: true, message: '请输入删除标识（0 正常，1 删除）!'},
           ],
        },
        refKeys: ['pdsSortorderdtl', ],
        tableKeys:['pdsSortorderdtl', ],
        activeKey: 'pdsSortorderdtl',
        // pds_sortorderdtl
        pdsSortorderdtlTable: {
          loading: false,
          dataSource: [],
          columns: [
            {
              title: '卷烟编码',
              key: 'itemid',
              type: FormTypes.input,
              width:"200px",
              placeholder: '请输入${title}',
              defaultValue:'',
              validateRules: [{ required: true, message: '${title}不能为空' }],
            },
            {
              title: '数量',
              key: 'qty',
              type: FormTypes.inputNumber,
              width:"200px",
              placeholder: '请输入${title}',
              defaultValue:'',
              validateRules: [{ required: true, message: '${title}不能为空' }],
            },
            {
              title: '金额',
              key: 'atm',
              type: FormTypes.inputNumber,
              width:"200px",
              placeholder: '请输入${title}',
              defaultValue:'',
            },
            {
              title: '送货线路编码',
              key: 'linecode',
              type: FormTypes.input,
              width:"200px",
              placeholder: '请输入${title}',
              defaultValue:'',
              validateRules: [{ required: true, message: '${title}不能为空' }],
            },
            {
              title: '订单编号',
              key: 'ordercode',
              type: FormTypes.input,
              width:"200px",
              placeholder: '请输入${title}',
              defaultValue:'',
              validateRules: [{ required: true, message: '${title}不能为空' }],
            },
            {
              title: '批次任务',
              key: 'taskcode',
              type: FormTypes.input,
              width:"200px",
              placeholder: '请输入${title}',
              defaultValue:'',
            },
            {
              title: '卷烟名称',
              key: 'itemname',
              type: FormTypes.input,
              width:"200px",
              placeholder: '请输入${title}',
              defaultValue:'',
              validateRules: [{ required: true, message: '${title}不能为空' }],
            },
            {
              title: '原始物料编码',
              key: 'orgitemcode',
              type: FormTypes.input,
              width:"200px",
              placeholder: '请输入${title}',
              defaultValue:'',
            },
            {
              title: '明细行号',
              key: 'num',
              type: FormTypes.input,
              width:"200px",
              placeholder: '请输入${title}',
              defaultValue:'',
              validateRules: [{ required: true, message: '${title}不能为空' }],
            },
          ]
        },
        url: {
          add: "/Hl/pdsSortorder/add",
          edit: "/Hl/pdsSortorder/edit",
          queryById: "/Hl/pdsSortorder/queryById",
          pdsSortorderdtl: {
            list: '/Hl/pdsSortorder/queryPdsSortorderdtlByMainId'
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
        this.pdsSortorderdtlTable.dataSource=[]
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
          let params = { id: this.model.ordercode }
          this.requestSubTableData(this.url.pdsSortorderdtl.list, params, this.pdsSortorderdtlTable)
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
          pdsSortorderdtlList: allValues.tablesValue[0].values,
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
