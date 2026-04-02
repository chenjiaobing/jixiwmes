<template>
   <a-spin :spinning="confirmLoading">
     <j-form-container :disabled="formDisabled">
       <!-- 主表单区域 -->
       <a-form-model ref="form" :model="model" :rules="validatorRules" slot="detail">
         <a-row>
          <!-- <a-col :span="span">
            <a-form-model-item :label="$t('检验单号')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="checkNo">
              <a-input v-model="model.checkNo" :placeholder="$t('请输入检验单号')" ></a-input>
            </a-form-model-item>
          </a-col> -->
          <a-col :span="span" >
            <a-form-model-item :label="$t('物料件号')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="goodsNo">
              <!-- <a-input v-model="model.goodsNo" :placeholder="$t('请输入物料件号')" ></a-input> -->
              <j-popup
                v-model="model.goodsNo"
                field="goodsNo"
                org-fields="goods_no,goods_name"
                dest-fields="goodsNo,goodsName"
                code="base_goods"
                :multi="false"
                @input="popupCallback"
                :placeholder="$t('请选择')"
                :disabled="flag"/>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('物料名称')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="goodsName">
              <a-input v-model="model.goodsName" :placeholder="$t('请输入物料名称')" :disabled="flag"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('检验结果')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="checkResult">
              <a-input v-model="model.checkResult" :placeholder="$t('请输入检验结果')" :disabled="flag"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('检验类型')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="checkType">
              <!-- <a-input v-model="model.checkType" :placeholder="$t('请输入检验类型')" ></a-input> -->
              <j-dict-select-tag v-model="model.checkType" dictCode="is_mianjian" :placeholder="$t('请选择检验类型')" :disabled="flag"/>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('检验数量')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="checkNum">
              <a-input-number v-model="model.checkNum" :placeholder="$t('请输入检验数量')" style="width: 100%" :disabled="flag"/>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('不良数量')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="ngNum">
              <a-input-number v-model="model.ngNum" :placeholder="$t('请输入不良数量')" :disabled="flag" style="width: 100%" />
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('收货数量')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="allNum">
              <a-input-number v-model="model.allNum" :placeholder="$t('请输入收货数量')" style="width: 100%" :disabled="flag"/>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('良品数量')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="imNum">
              <a-input-number v-model="model.imNum" :placeholder="$t('请输入良品数量')" style="width: 100%" :disabled="flag"/>
            </a-form-model-item>
          </a-col>
<!--          <a-col :span="span">-->
<!--            <a-form-model-item :label="$t('退货数量')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="backNum">-->
<!--              <a-input-number v-model="model.backNum" :placeholder="$t('请输入退货数量')" style="width: 100%" />-->
<!--            </a-form-model-item>-->
<!--          </a-col>-->
          <a-col :span="span">
            <a-form-model-item :label="$t('确认人')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="confirmUser">
              <a-input v-model="model.confirmUser" :placeholder="$t('请输入确认人')" :disabled="flag"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('确认时间')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="confirmTime">
              <j-date :placeholder="$t('请选择确认时间')" v-model="model.confirmTime" style="width: 100%" :disabled="flag"/>
            </a-form-model-item>
          </a-col>
          <!-- <a-col :span="span">
            <a-form-model-item :label="$t('状态')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="status">
              <j-search-select-tag v-model="model.status" dict="conf_mat_stor_type_marked,mat_stor_type_desc,mat_stor_type_no" :placeholder="$t('请选择状态')"  />
            </a-form-model-item>
          </a-col> -->
          <a-col :span="span">
            <a-form-model-item :label="$t('生产批次')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="produceBatchNo">
              <a-input v-model="model.produceBatchNo" :placeholder="$t('请输入生产批次')" :disabled="flag"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('生产日期')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="imBatchNo">
              <a-input v-model="model.imBatchNo" :placeholder="$t('请输入生产日期')" :disabled="flag"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('优先级')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="priority">
              <!-- <a-input v-model="model.priority" :placeholder="$t('请输入优先级')" ></a-input> -->
              <j-dict-select-tag v-model="model.priority" dictCode="priority_level" :placeholder="$t('请选择优先级')" :disabled="flag"/>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('关联单号')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="linkNo">
              <a-input v-model="model.linkNo" :placeholder="$t('请输入关联单号')" :disabled="flag"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('关联类型')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="linkType">
              <a-input v-model="model.linkType" :placeholder="$t('请输入关联类型')" :disabled="flag"></a-input>
              <!-- <j-search-select-tag v-model="model.linkType" dict="conf_mat_stor_type_marked,mat_stor_type_desc,mat_stor_type_no" :placeholder="$t('请选择关联类型')"  /> -->
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('关联行项目号')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="linkLineItemNo">
              <a-input v-model="model.linkLineItemNo" :placeholder="$t('请输入关联行项目号')" :disabled="flag"></a-input>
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
            <a-col :span="span">
            <a-form-model-item :label="$t('备注')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="remark">
              <a-textarea v-decorator="['remark']" rows="1" :placeholder="$t('请输入备注')" :disabled="flag"/>
            </a-form-model-item>
          </a-col>
        </a-row>
      </a-form-model>
     </j-form-container>
      <!-- 子表单区域 -->
      <a-tabs v-model="activeKey" @change="handleChangeTabs">
        <a-tab-pane :tab="$t('检验明细')" :key="refKeys[0]" :forceRender="true">
          <j-editable-table
            :ref="refKeys[0]"
            :loading="busiCheckInfoTable.loading"
            :columns="busiCheckInfoTable.columns"
            :dataSource="busiCheckInfoTable.dataSource"
            :maxHeight="300"
            :disabled="formDisabled?formDisabled:flag"
            :rowNumber="true"
            :rowSelection="true"
            :actionButton="true">
            <template v-slot:action="props">
                <a-button type="primary" icon="plus" @click="handleDelete(props)" :disabled="false">{{$t('查看')}}</a-button>
            </template>
            <!-- <template v-slot:action="props"> @ok="modalFormOk"
                <a-button type="primary" icon="plus" @click="tiaozhuan(props)" :disabled="false">查看</a-button>
            </template> -->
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
  import { JeecgListMixin } from '@/mixins/JeecgListMixin'

  export default {
    name: 'BusiCheckLogForm',
    mixins: [JEditableTableModelMixin,JeecgListMixin],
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
          sm: { span: 7 },
        },
        wrapperCol: {
          xs: { span: 24 },
          sm: { span: 16 },
        },
        span:'8',
        model:{
        },
        validatorRules: {
        },
        disableMixinCreated: true,
        // 新增时子表默认添加几行空数据
        addDefaultRowNum: 1,
        refKeys: ['busiCheckInfo', ],
        tableKeys:['busiCheckInfo', ],
        activeKey: 'busiCheckInfo',
        // 检验明细
        busiCheckInfoTable: {
          loading: false,
          dataSource: [],
          columns: [
            {
              title: this.$t('检验单号'),
              key: 'checkNo',
              type: FormTypes.input,
              width:"200px",
              placeholder: '请输入${title}',
              defaultValue:'',
            },
            {
              title: this.$t('检验项目'),
              key: 'checkItem',
              type: FormTypes.sel_search,
              dictCode:"base_checkitem,check_name,check_code",
              width:"200px",
              placeholder: '请选择${title}',
              defaultValue:'',
            },
            // {
            //   title: this.$t('检验结果'),
            //   key: 'checkResult',
            //   type: FormTypes.input,
            //   width:"200px",
            //   placeholder: '请输入${title}',
            //   defaultValue:'',
            // },
            {
              title: this.$t('不良描述'),
              key: 'ngDesc',
              type: FormTypes.input,
              width:"200px",
              placeholder: '请输入${title}',
              defaultValue:'',
            },
            {
              title: this.$t('不良数量'),
              key: 'ngNum',
              type: FormTypes.input,
              width:"200px",
              placeholder: '请输入${title}',
              defaultValue:'',
            },
            {
              title: this.$t('检验人'),
              key: 'checkUser',
              type: FormTypes.input,
              width:"200px",
              placeholder: '请输入${title}',
              defaultValue:'',
            },
            {
              title: this.$t('检验时间'),
              key: 'chexkTime',
              type: FormTypes.datetime,
              width:"200px",
              placeholder: '请输入${title}',
              defaultValue:'',
            },
            {
              title: this.$t('附件ID'),
              key: 'action',
              type: FormTypes.slot,
              slotName: 'action',
              width:"200px",
            },
            {
              title: this.$t('行项目号'),
              key: 'lineItemNo',
              type: FormTypes.input,
              width:"200px",
              placeholder: '请输入${title}',
              defaultValue:'',
            },
            {
              title: this.$t('关联单号'),
              key: 'linkNo',
              type: FormTypes.input,
              width:"200px",
              placeholder: '请输入${title}',
              defaultValue:'',
            },
            {
              title: this.$t('关联类型'),
              key: 'linkType',
              type: FormTypes.select,
              width:"200px",
              placeholder: '请选择${title}',
              defaultValue:'',
            },
            {
              title: this.$t('关联行项目号'),
              key: 'linkLineItemNo',
              type: FormTypes.input,
              width:"200px",
              placeholder: '请输入${title}',
              defaultValue:'',
            },
          ]
        },
        url: {
          add: "/busi/busiCheckLog/add",
          edit: "/busi/busiCheckLog/edit",
          busiCheckInfo: {
            list: '/busi/busiCheckLog/queryBusiCheckInfoByMainId'
          },
        },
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
    this.guidanceConfig = await loadGuidanceConfig('SRC_VIEWS_WMS_BUSI_MODULES_BUSICHECKLOGFORM')
    
    // Keep original image loading logic
    getOperateList('src\views\wms\busi\modules\BusiCheckLogForm.vue').then((res) => {
      this.imgUrl = res
    })
  },
  created() {
    },
    methods: {
     addBefore(){
      // console.log('我被调用了')
      this.busiCheckInfoTable.dataSource=[]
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
        // console.log('我被调用了')
        if (this.model.id) {
          let params = { id: this.model.checkNo }
          this.requestSubTableData(this.url.busiCheckInfo.list, params, this.busiCheckInfoTable)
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
          busiCheckInfoList: allValues.tablesValue[0].values,
        }
      },
      validateError(msg){
        this.$message.error(msg)
      },
      close() {
        this.visible = false
        this.$emit('close')
        this.$refs.form.clearValidate();

        this.busiCheckInfoTable.dataSource=[]
      },
      popupCallback(value,row){
        this.model = Object.assign(this.model, row);
      },
    //   tiaozhuan(item,record){
    //     console.log(item,record,'我被点击了')
    //     this.$refs.modalForm1.edit();
    //     this.$refs.modalForm1.title="附件ID";
    //     this.$refs.modalForm1.disableSubmit = true;
    // },
    handleDelete(props) {
      // 参数解释
      // props.index ：当前行的下标
      // props.text ：当前值，可能是defaultValue定义的值，也可能是从dataSource中取出的值
      // props.rowId ：当前选中行的id，如果是新增行则是临时id
      // props.column ：当前操作的列
      // props.getValue ：这是一个function，执行后可以获取当前行的所有值（禁止在template中使用）
      //                  例：const value = props.getValue()
      // props.target ：触发当前事件的实例，可直接调用该实例内的方法（禁止在template中使用）
      //                  例：target.add()

      // 使用实例：删除当前操作的行
      let { rowId, target } = props
      let value = props.getValue()
      // console.log(value,"选中的值")
      this.$refs.modalForm1.edit(value,'1');
      this.$refs.modalForm1.title="附件ID";
      this.$refs.modalForm1.disableSubmit = false;
  }
    }
  }
</script>

<style scoped>
</style>