<template>
   <a-spin :spinning="confirmLoading">
     <j-form-container >
       <!-- 主表单区域 -->
       <a-form-model ref="form" :model="model" :rules="validatorRules" slot="detail">
         <a-row>
          <a-col :span="span">
            <a-form-model-item :label="$t('物料件号')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="goodsNo">
              <a-input v-model="model.goodsNo" :placeholder="$t('请输入物料件号')" :disabled="formDisabled?formDisabled:flag"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('物料名称')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="goodsName">
              <a-input v-model="model.goodsName" :placeholder="$t('请输入物料名称')" :disabled="formDisabled?formDisabled:flag"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span" >
            <a-form-model-item :label="$t('供应商代码')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="suplyCode">
              <a-input v-model="model.suplyCode" :placeholder="$t('请输入供应商代码')" :disabled="formDisabled?formDisabled:flag"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span" >
            <a-form-model-item :label="$t('供应商名称')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="suplyName">
              <a-input v-model="model.suplyName" :placeholder="$t('请输入供应商名称')" :disabled="formDisabled?formDisabled:flag"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span" >
            <a-form-model-item :label="$t('存储类型代码')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="storTypeNo">
              <a-input v-model="model.storTypeNo" :placeholder="$t('请输入存储类型代码')" :disabled="formDisabled?formDisabled:flag"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span" >
            <a-form-model-item :label="$t('存储类型名称')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="storTypeName">
              <a-input v-model="model.storTypeName" :placeholder="$t('请输入存储类型名称')" :disabled="formDisabled?formDisabled:flag"></a-input>
            </a-form-model-item>
          </a-col>
          <!-- <a-col :span="span">
            <a-form-model-item :label="$t('异常编号')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="unnarmalNo">
              <a-input v-model="model.unnarmalNo" :placeholder="$t('请输入异常编号')" ></a-input>
            </a-form-model-item>
          </a-col> -->
          <!-- <a-col :span="span" >
            <a-form-model-item :label="$t('异常类型')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="unnarmalType">
              <a-input v-model="model.unnarmalType" :placeholder="$t('请输入异常类型')" :disabled="formDisabled?formDisabled:flag"></a-input>
            </a-form-model-item>
          </a-col> -->
          <a-col :span="span" >
            <a-form-model-item :label="$t('异常描述')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="unnarmalDesc">
              <a-input v-model="model.unnarmalDesc" :placeholder="$t('请输入异常描述')" :disabled="formDisabled?formDisabled:flag"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span" >
            <a-form-model-item :label="$t('上报人')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="reportUser">
              <a-input v-model="model.reportUser" :placeholder="$t('请输入上报人')" :disabled="formDisabled?formDisabled:flag"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('上报时间')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="reprtTime">
              <j-date :placeholder="$t('请选择上报时间')" v-model="model.reprtTime" style="width: 100%" :disabled="formDisabled?formDisabled:flag"/>
            </a-form-model-item>
          </a-col>
          <a-col :span="span" >
            <a-form-model-item :label="$t('审核人')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="approUser">
              <a-input v-model="model.approUser" :placeholder="$t('请输入审核人')" :disabled="formDisabled?formDisabled:flag"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span" >
            <a-form-model-item :label="$t('最后审核时间')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="approTime">
              <j-date :placeholder="$t('请选择最后审核时间')" v-model="model.approTime" style="width: 100%" :disabled="formDisabled?formDisabled:flag"/>
            </a-form-model-item>
          </a-col>
          <a-col :span="span" >
            <a-form-model-item :label="$t('状态')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="status">
              <!-- <a-input v-model="model.status" :placeholder="$t('请输入状态')" ></a-input> -->
              <j-dict-select-tag type="list" v-model="model.status" dictCode="unnormal_status" :placeholder="$t('请选择状态')" :disabled="formDisabled?formDisabled:flag"/>
            </a-form-model-item>
          </a-col>
          <!-- <a-col :span="24">
            <a-form-model-item :label="$t('处理结果')" :labelCol="labelCol2" :wrapperCol="wrapperCol2" prop="dealResult">
              <a-textarea v-decorator="['dealResult']" rows="1" :placeholder="$t('请输入处理结果')" />
            </a-form-model-item>
          </a-col> -->
          <a-col :span="span" >
            <a-form-model-item :label="$t('预计处理时长(分)')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="planHour">
              <a-input-number v-model="model.planHour" :placeholder="$t('请输入预计处理时长(分)')" style="width: 100%" :disabled="formDisabled?formDisabled:flag"/>
            </a-form-model-item>
          </a-col>
          <a-col :span="span" >
            <a-form-model-item :label="$t('实际处理时长(分)')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="sctHour">
              <a-input-number v-model="model.sctHour" :placeholder="$t('请输入实际处理时长(分)')" style="width: 100%" :disabled="formDisabled?formDisabled:flag" />
            </a-form-model-item>
          </a-col>
          <a-col :span="span" >
            <a-form-model-item :label="$t('优先级')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="priority">
              <!-- <a-input v-model="model.priority" :placeholder="$t('请输入优先级')" ></a-input> -->
              <j-dict-select-tag type="list" v-model="model.priority" dictCode="priority_level" :placeholder="$t('请选择优先级')" :disabled="formDisabled?formDisabled:flag"/>
            </a-form-model-item>
          </a-col>
          <a-col :span="span" >
            <a-form-model-item :label="$t('关联单号')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="linkNo">
              <a-input v-model="model.linkNo" :placeholder="$t('请输入关联单号')" :disabled="formDisabled?formDisabled:flag"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span" >
            <a-form-model-item :label="$t('关联类型')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="linkType">
              <a-input v-model="model.linkType" :placeholder="$t('请输入关联类型')" :disabled="formDisabled?formDisabled:flag"></a-input>
              <!-- <j-dict-select-tag type="list" v-model="model.linkType" dictCode="link_type" :placeholder="$t('请选择关联类型')" /> -->
            </a-form-model-item>
          </a-col>
          <a-col :span="span" >
            <a-form-model-item :label="$t('关联行项目号')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="linkLineItemNo">
              <a-input v-model="model.linkLineItemNo" :placeholder="$t('请输入关联行项目号')" :disabled="formDisabled?formDisabled:flag"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('创建人')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="createBy">
              <a-input v-model="model.createBy" :placeholder="$t('请输入创建人')" style="width: 100%" />
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('创建日期')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="createTime">
              <j-date v-model="model.createTime" :placeholder="$t('请选择创建日期')" style="width: 100%" />
            </a-form-model-item>
          </a-col>
          <a-col :span="span" >
            <a-form-model-item :label="$t('附件ID')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="fileId" >
              <!-- <a-input v-model="model.fileId" :placeholder="$t('请输入附件ID')" :disabled="flag"></a-input> -->
              <!-- <j-upload v-model="model.checkId" ></j-upload> -->
              <a-button type="primary" icon="plus" @click="handleDelete()"  :disabled="false">{{$t('查看')}}</a-button>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item :label="$t('备注')" :labelCol="labelCol2" :wrapperCol="wrapperCol2" prop="remark">
              <a-textarea v-model="model.remark" rows="1" :placeholder="$t('请输入备注')" />
            </a-form-model-item>
          </a-col>
        </a-row>
      </a-form-model>
     </j-form-container>
      <!-- 子表单区域 -->
      <a-tabs v-model="activeKey" @change="handleChangeTabs">
        <a-tab-pane :tab="$t('异常处理表')" :key="refKeys[0]" :forceRender="true">
          <j-editable-table
            :ref="refKeys[0]"
            :loading="busiUnnaomalDealTable.loading"
            :columns="busiUnnaomalDealTable.columns"
            :dataSource="busiUnnaomalDealTable.dataSource"
            :maxHeight="300"
            :disabled="formDisabled"
            :rowNumber="true"
            :rowSelection="true"
            :actionButton="true">
          </j-editable-table>
        </a-tab-pane>
      </a-tabs>
      <busi-attch-modal ref="modalForm1" />
    </a-spin>
</template>

<script>

  import { FormTypes,getRefPromise,VALIDATE_NO_PASSED } from '@/utils/JEditableTableUtil'
  import { JEditableTableModelMixin } from '@/mixins/JEditableTableModelMixin'
  import { validateDuplicateValue } from '@/utils/util'
  import BusiAttchModal from '../modules/BusiAttchModal'

  export default {
    name: 'BusiUnnormalForm',
    mixins: [JEditableTableModelMixin],
    components: {
      BusiAtt
      OperateGuidance,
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
        span:'8',
        model:{
        },
        validatorRules: {
        },
        // 新增时子表默认添加几行空数据
        addDefaultRowNum: 1,
        refKeys: ['busiUnnaomalDeal', ],
        tableKeys:['busiUnnaomalDeal', ],
        activeKey: 'busiUnnaomalDeal',
        // 异常处理表
        busiUnnaomalDealTable: {
          loading: false,
          dataSource: [],
          columns: [
            // {
            //   title: '异常编号',
            //   key: 'unnarmalNo',
            //   type: FormTypes.input,
            //   width:"200px",
            //   placeholder: '请输入${title}',
            //   defaultValue:'',
            // },
            // {
            //   title: '处理人',
            //   key: 'dealUser',
            //   type: FormTypes.input,
            //   width:"200px",
            //   placeholder: '请输入${title}',
            //   defaultValue:'',
            // },
            // {
            //   title: '处理时间',
            //   key: 'dealTime',
            //   type: FormTypes.datetime,
            //   width:"200px",
            //   placeholder: '请输入${title}',
            //   defaultValue:'',
            // },
            {
              title: this.$t('处理结果'),
              key: 'dealResult',
              // type: FormTypes.input,
              type: FormTypes.select,
              dictCode:"deal_result",
              width:"200px",
              placeholder: '请输入${title}',
              defaultValue:'',
              validateRules: [{ required: true, message: '${title}不能为空' }],
            },
            {
              title: this.$t('处理备注'),
              key: 'dealRemark',
              type: FormTypes.input,
              width:"200px",
              placeholder: '请输入${title}',
              defaultValue:'',
            },
            {
              title: this.$t('是否转交上级'),
              key: 'isUpper',
              // type: FormTypes.input,
              // type: FormTypes.checkbox,
              // type: FormTypes.radio,
              // width:"200px",
              // placeholder: '请输入${title}',
              // defaultValue:'',
              type: FormTypes.select,
              dictCode:"is_select",
              width:"200px",
              placeholder: '请选择${title}',
              defaultValue:'',
            },
            // {
            //   title: this.$t('处理时长()分)',
            //   key: 'dealHour',
            //   type: FormTypes.input,
            //   width:"200px",
            //   placeholder: '请输入${title}',
            //   defaultValue:'',
            // },
            // {
            //   title: this.$t('转交人'),
            //   key: 'upperUser',
            //   type: FormTypes.input,
            //   width:"200px",
            //   placeholder: '请输入${title}',
            //   defaultValue:'',
            // },
            {
              title: this.$t('附件ID'),
              key: 'fileId',
              type: FormTypes.file,
              token:true,
              responseName:"message",
              width:"200px",
              placeholder: '请输入${title}',
              defaultValue:'',
            },
          ]
        },
        url: {
          add: "/busi/busiUnnormal/add",
          edit: "/busi/busiUnnormal/edit",
          busiUnnaomalDeal: {
            list: '/busi/busiUnnormal/queryBusiUnnaomalDealByMainId'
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
      },
      flag: {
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
    this.guidanceConfig = await loadGuidanceConfig('SRC_VIEWS_WMS_BUSI_MODULES_BUSIUNNORMALFORM')
    
    // Keep original image loading logic
    getOperateList('src\views\wms\busi\modules\BusiUnnormalForm.vue').then((res) => {
      this.imgUrl = res
    })
  },
  created() {
    },
    methods: {
     addBefore(){
            this.busiUnnaomalDealTable.dataSource=[]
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
          let params = { id: this.model.unnarmalNo }
          this.requestSubTableData(this.url.busiUnnaomalDeal.list, params, this.busiUnnaomalDealTable)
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
          busiUnnaomalDealList: allValues.tablesValue[0].values,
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
      popupCallback(value,row){
        this.model = Object.assign(this.model, row);
     },
     handleDelete() {
      this.$refs.modalForm1.edit(this.model,'2');
      this.$refs.modalForm1.title="附件ID";
      this.$refs.modalForm1.disableSubmit = false;
  }

    }
  }
</script>

<style scoped>
</style>