<template>
  <a-spin :spinning="confirmLoading">
    <j-form-container :disabled="formDisabled">
      <!-- 主表单区域 -->
      <template v-slot:detail>
<a-form-model ref="form" :model="model" :rules="validatorRules" >
        <a-row>
          <a-col :span="span" >
            <a-form-model-item :label="$t('设备编号')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="macNo">
              <!-- <a-input v-model="model.macNo" placeholder="请输入设备编号" ></a-input> -->
              <j-popup
                v-model="model.macNo"
                field="macNo"
                org-fields="mac_no,mac_name"
                dest-fields="macNo,macName"
                code="base_device"
                :multi="false"
                @input="popupCallback"
                />
            </a-form-model-item>
          </a-col>
          <a-col :span="span" >
            <a-form-model-item :label="$t('设备名称')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="macName">
              <a-input v-model="model.macName" :placeholder="$t('请输入设备名称')" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span" >
            <a-form-model-item :label="$t('点检规则')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="macInspRule">
              <!-- <a-input v-model="model.macInspRule" :placeholder="$t('请输入点检规则')" ></a-input> -->
               <j-dict-select-tag type="list" v-model="model.macInspRule"  dictCode="insp_rule" :placeholder="$t('请选择点检规则')" />
            </a-form-model-item>
          </a-col>
          <a-col :span="span" >
            <a-form-model-item :label="$t('点检人')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="checkPeo">
              <a-input v-model="model.checkPeo" :placeholder="$t('请输入点检人')" ></a-input>
            </a-form-model-item>
          </a-col>
          <!-- <a-col :span="span">
            <a-form-model-item :label="$t('创建人')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="createBy">
              <a-input v-model="model.createBy" :placeholder="$t('请输入创建人')" style="width: 100%" />
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('创建日期')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="createTime">
              <j-date v-model="model.createTime" :placeholder="$t('请选择创建日期')" style="width: 100%" />
            </a-form-model-item>
          </a-col> -->
          <a-col :span="span" >
            <a-form-model-item :label="$t('备注')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="remark">
              <a-input v-model="model.remark" :placeholder="$t('请输入备注')" ></a-input>
            </a-form-model-item>
          </a-col>
        </a-row>
      </a-form-model>
</template>
    </j-form-container>
      <!-- 子表单区域 -->
    <a-tabs v-model="activeKey" @change="handleChangeTabs">
      <a-tab-pane :tab="$t('点检项目')" :key="refKeys[0]" :forceRender="true">
        <j-editable-table
          @valueChange="goodsChange"
          :ref="refKeys[0]"
          :loading="otInspRuleSonTable.loading"
          :columns="otInspRuleSonTable.columns"
          :dataSource="otInspRuleSonTable.dataSource"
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
    name: 'OtInspRuleForm',
    mixins: [JEditableTableModelMixin],
    components: {
    },
    data() {
      return {
        span:12,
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
           macNo: [
              { required: true, message: '请输入设备编号!'},
           ],
           macName: [
              { required: true, message: '请输入设备名称!'},
           ],
           macInspRule: [
              { required: true, message: '请输入点检规则!'},
           ],
        },
        refKeys: ['otInspRuleSon', ],
        tableKeys:['otInspRuleSon', ],
        activeKey: 'otInspRuleSon',
        // 点检项目
        otInspRuleSonTable: {
          loading: false,
          dataSource: [],
          columns: [
            // {
            //   title: this.$t('设备编号'),
            //   key: 'macNo',
            //   type: FormTypes.input,
            //   width:"200px",
            //   placeholder: '请输入${title}',
            //   defaultValue:'',
            // },
            {
              title: this.$t('点检项目编号'),
              key: 'routItemNo',
              type: FormTypes.popup,
              popupCode:"ot_mac_oper_item",
              destFields:"routItemNo,routItem",
              orgFields:"item_type_no,item_type_name",
              width:"200px",
              placeholder: this.$t('请输入点检项目编号'),
              defaultValue:'',
            },
            {
              title: this.$t('点检项目'),
              key: 'routItem',
              type: FormTypes.input,
              width:"200px",
              placeholder: this.$t('请输入点检项目'),
              defaultValue:'',
              disabled:true
            },
            {
              title: this.$t('备注'),
              key: 'remark',
              type: FormTypes.input,
              width:"200px",
              placeholder: this.$t('请输入备注'),
              defaultValue:'',
            },
          ]
        },
        url: {
          add: "/ot/otInspRule/add",
          edit: "/ot/otInspRule/edit",
          queryById: "/ot/otInspRule/queryById",
          otInspRuleSon: {
            list: '/ot/otInspRule/queryOtInspRuleSonByMainId'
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
        this.otInspRuleSonTable.dataSource=[]
      },
      goodsChange(item) {
        console.log(item,'我变了')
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
          this.requestSubTableData(this.url.otInspRuleSon.list, params, this.otInspRuleSonTable)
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
          otInspRuleSonList: allValues.tablesValue[0].values,
        }
      },
      validateError(msg) {
        this.$message.error(msg)
      },
      popupCallback(value,row) {
        this.model = Object.assign(this.model, row);
     },

    }
  }
</script>

<style scoped>
</style>
