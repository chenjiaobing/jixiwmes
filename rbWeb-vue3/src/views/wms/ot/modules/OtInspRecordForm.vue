<template>
  <a-spin :spinning="confirmLoading">
    <j-form-container :disabled="formDisabled">
      <!-- 主表单区域 -->
      <template v-slot:detail>
<a-form-model ref="form" :model="model" :rules="validatorRules" >
        <a-row>
          <a-col :span="span" >
            <a-form-model-item :label="$t('设备编号')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="macNo">
              <a-input v-model="model.macNo" :placeholder="$t('请输入设备编号')" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span" >
            <a-form-model-item :label="$t('设备名称')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="macName">
              <a-input v-model="model.macName" :placeholder="$t('请输入设备名称')" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span" >
            <a-form-model-item :label="$t('点检单号')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="checkNo">
              <a-input v-model="model.checkNo" :placeholder="$t('请输入点检单号')" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span" >
            <a-form-model-item :label="$t('点检时间')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="checkTime">
              <j-date :placeholder="$t('请选择点检时间')" v-model="model.checkTime" style="width: 100%" />
            </a-form-model-item>
          </a-col>
          <a-col :span="span" >
            <a-form-model-item :label="$t('点检状态')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="checkStatus">
              <!-- <a-input v-model="model.checkStatus" :placeholder="$t('请输入点检状态')" ></a-input> -->
              <j-dict-select-tag v-model="model.checkStatus" dictCode="dj_status" :placeholder="$t('请选择')" />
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
          <!-- <a-col :span="span" >
            <a-form-model-item label="是否删除" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="isDel">
              <a-input-number v-model="model.isDel" placeholder="请输入是否删除" style="width: 100%" />
            </a-form-model-item>
          </a-col> -->
        </a-row>
      </a-form-model>
</template>
    </j-form-container>
      <!-- 子表单区域 -->
    <a-tabs v-model="activeKey" @change="handleChangeTabs">
      <a-tab-pane :tab="$t('点检项目')" :key="refKeys[0]" :forceRender="true">
        <j-editable-table
          :ref="refKeys[0]"
          :loading="otInspRecordSonTable.loading"
          :columns="otInspRecordSonTable.columns"
          :dataSource="otInspRecordSonTable.dataSource"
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
    name: 'OtInspRecordForm',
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
              { required: true, message: this.$t('请输入设备编号!')},
           ],
           macName: [
              { required: true, message: this.$t('请输入设备名称!')},
           ],
           checkNo: [
              { required: true, message: this.$t('请输入点检单号!')},
           ],
           checkTime: [
              { required: true, message: this.$t('请输入点检时间!')},
           ],
           checkStatus: [
              { required: true, message: this.$t('请输入点检状态!')},
           ],
           checkPeo: [
              { required: true, message: this.$t('请输入点检人!')},
           ],
        },
        refKeys: ['otInspRecordSon', ],
        tableKeys:['otInspRecordSon', ],
        activeKey: 'otInspRecordSon',
        // 点检项目
        otInspRecordSonTable: {
          loading: false,
          dataSource: [],
          columns: [
            {
              title: this.$t('设备编号'),
              key: 'macNo',
              type: FormTypes.input,
              width:"200px",
              placeholder: this.$t('请输入设备编号'),
              defaultValue:'',
            },
            {
              title: this.$t('点检项目编号'),
              key: 'checkItemNo',
              type: FormTypes.input,
              width:"200px",
              placeholder: this.$t('请输入点检项目编号'),
              defaultValue:'',
              validateRules: [{ required: true, message: '${title}不能为空' }],
            },
            {
              title: this.$t('点检项目'),
              key: 'checkItem',
              type: FormTypes.input,
              width:"200px",
              placeholder: this.$t('请输入点检项目'),
              defaultValue:'',
              validateRules: [{ required: true, message: '${title}不能为空' }],
            },
            {
              title: this.$t('正常/不正常'),
              key: 'isNormal',
              type: FormTypes.input,
              width:"200px",
              placeholder: this.$t('请输入正常/不正常'),
              defaultValue:'',
              // validateRules: [{ required: true, message: '${title}不能为空' }],
            },
            {
              title: this.$t('附件'),
              key: 'checkId',
              type: FormTypes.file,
              token:true,
              responseName:"message",
              width:"200px",
              placeholder: this.$t('请选择文件'),
              defaultValue:'',
            },
            {
              title: this.$t('描述'),
              key: 'descrip',
              type: FormTypes.input,
              width:"200px",
              placeholder: this.$t('请输入描述'),
              defaultValue:'',
            },
            // {
            //   title: '是否删除',
            //   key: 'isDel',
            //   type: FormTypes.inputNumber,
            //   width:"200px",
            //   placeholder: '请输入${title}',
            //   defaultValue:'',
            // },
          ]
        },
        url: {
          add: "/ot/otInspRecord/add",
          edit: "/ot/otInspRecord/edit",
          queryById: "/ot/otInspRecord/queryById",
          otInspRecordSon: {
            list: '/ot/otInspRecord/queryOtInspRecordSonByMainId'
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
        this.otInspRecordSonTable.dataSource=[]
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
          this.requestSubTableData(this.url.otInspRecordSon.list, params, this.otInspRecordSonTable)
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
          otInspRecordSonList: allValues.tablesValue[0].values,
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
