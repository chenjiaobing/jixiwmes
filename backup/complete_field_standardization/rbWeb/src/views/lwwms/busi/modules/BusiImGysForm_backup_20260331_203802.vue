<template>
   <a-spin :spinning="confirmLoading">
      <a-tabs v-model="activeKey" @change="handleChangeTabs">
        <a-tab-pane :tab="$t('主数据')" :key="refKeys[0]" :forceRender="true">
          <j-form-container :disabled="formDisabled">
       <!-- 主表单区域 -->
       <a-form-model ref="form" :model="model" :rules="validatorRules" slot="detail">
         <a-row>
          <!-- <a-col :span="span">
            <a-form-model-item :label="$t('收货计划单号')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="imNo">
              <a-input v-model="model.imNo" :placeholder="$t('请输入收货计划单号')" ></a-input>
            </a-form-model-item>
          </a-col> -->
          <a-col :span="span" v-if="$store.state.app.systemPattern != 'WMS'">
            <a-form-model-item :label="$t('oms单号')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="omsOrderid">
              <a-input v-model="model.omsOrderid" :placeholder="$t('请输入oms单号')" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('仓库')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="whNo">
               <j-search-select-tag v-model="model.whNo" dict="conf_wh,wh_name,warehouseCode" :placeholder="$t('请选择')" :disabled="isDisabled" />
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('订单类型')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="orderType">
               <j-dict-select-tag type="list" v-model="model.orderType" dictCode="order_type" :placeholder="$t('请选择')" />
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('货物来源')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="shPlace">
               <j-dict-select-tag type="list" v-model="model.shPlace" dictCode="sh_place" :placeholder="$t('请选择')" />
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item  :label="$t('供应商')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="supplyCode">
              <j-popup
                v-model="model.supplyCode"
                field="supplyCode"
                org-fields="supply_code,supply_name"
                dest-fields="supplyCode,supplyName"
                code="base_supply_by_code"
                :multi="false"
                @input="popupCallback"
                :param="param1"
                @change="changeSupplyCode"
                :placeholder="$t('请输入')"
                />
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('供应商名称')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="supplyName">
              <a-input v-model="model.supplyName" :placeholder="$t('请输入')" disabled></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span" v-if="$store.state.app.systemPattern != 'WMS'">
            <a-form-model-item :label="$t('理货维度')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="tallyType">
              <j-dict-select-tag type="list" v-model="model.tallyType" dictCode="tallyType" :placeholder="$t('请选择')" />
            </a-form-model-item>
          </a-col>
          <!-- <a-col :span="span" v-if="$store.state.app.systemPattern != 'WMS'">
            <a-form-model-item :label="$t('计划数')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="tallyNumber">
              <a-input v-model="model.tallyNumber" :placeholder="$t('请输入')"></a-input>
            </a-form-model-item>
          </a-col> -->
          <a-col :span="span">
            <a-form-model-item :label="$t('预计到货时间')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="expectTime">
              <j-date :placeholder="$t('请选择')" v-model="model.expectTime" style="width: 100%" />
            </a-form-model-item>
          </a-col>
          <a-col :span="span" v-if="status == 0">
            <a-form-model-item :label="$t('采购订单')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="cusNo">
              <a-input v-model="model.cusNo" :placeholder="$t('请输入')"  disabled></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span" v-if="status == 1">
            <a-form-model-item :label="$t('收货订单号')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="imNo">
              <a-input v-model="model.imNo" :placeholder="$t('请输入')" ></a-input>
            </a-form-model-item>
          </a-col>
          <!-- <a-col :span="span">
            <a-form-model-item :label="$t('门区')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="platformCode">
               <j-search-select-tag v-model="model.platformCode" dict="conf_door,door_name,door_no" :placeholder="$t('请选择')" />
            </a-form-model-item>
          </a-col> -->
          <!-- <a-col :span="span">
            <a-form-model-item :label="$t('是否预约')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="isYuyue">
              <j-dict-select-tag type="radio" v-model="model.isYuyue"  dictCode="is_select" :placeholder="$t('请选择')" />
            </a-form-model-item>
          </a-col> -->
          <!-- <a-col :span="span">
            <a-form-model-item :label="$t('实际到货时间')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="actTime">
              <j-date :placeholder="$t('请选择')" v-model="model.actTime" style="width: 100%" />
            </a-form-model-item>
          </a-col> -->
          <a-col :span="span">
            <a-form-model-item :label="$t('司机姓名')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="driver">
              <j-popup
                v-model="model.driver"
                field="driver"
                org-fields="driver,car_no,driver_tel"
                dest-fields="driver,carNo,driverTel"
                code="base_car"
                :multi="false"
                @input="popupCallback"
                :placeholder="$t('请输入')"
                />
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('司机电话')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="driverTel">
              <a-input v-model="model.driverTel" :placeholder="$t('请输入')" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('车牌号')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="carNo">
              <a-input v-model="model.carNo" :placeholder="$t('请输入')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <!-- <a-col :span="span">
            <a-form-model-item :label="$t('是否盛具回空')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="isEmptyContainer">
              <j-dict-select-tag type="radio" v-model="model.isEmptyContainer"  dictCode="is_select" :placeholder="$t('请选择')" />
            </a-form-model-item>
          </a-col> -->
          <a-col :span="span">
            <a-form-model-item :label="$t('优先级')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="priority">
               <j-dict-select-tag type="list" v-model="model.priority" dictCode="priority_level" :placeholder="$t('请选择')" />
            </a-form-model-item>
          </a-col>

             <a-col :span="span">
            <a-form-model-item :label="$t('附件')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="fileId">
            <j-upload bizPath="ocr"  v-model="model.fileId" text='上传' @responseChange='responseChange'></j-upload>
            </a-form-model-item>
          </a-col>

          <a-col :span="span">
            <a-form-model-item :label="$t('入库月台')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="platformCode">
               <j-dict-select-tag type="list" v-model="model.platformCode" dictCode="conf_door,door_name,door_no" :placeholder="$t('请选择')" />
            </a-form-model-item>
          </a-col>



            <a-col :span="span">
            <a-form-model-item :label="$t('备注')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="remark">
              <a-textarea v-model="model.remark" rows="1" :placeholder="$t('请输入')" />
            </a-form-model-item>
          </a-col>

          <!-- <a-col :span="span">
            <a-form-model-item :label="$t('推荐仓位类型')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="areaTo">
               <j-dict-select-tag type="list" v-model="model.areaTo" dictCode="base_bin_binType" :placeholder="$t('请选择')" />
            </a-form-model-item>
          </a-col>

<!--           <a-col :span="span">-->
<!--             <a-form-model-item :label="$t('识别结果（测试）')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="remark">-->
<!--               <a-textarea  :placeholder="$t('')" :value="content" />-->
<!--             </a-form-model-item>-->
<!--           </a-col>-->

        </a-row>
      </a-form-model>
     </j-form-container>
        </a-tab-pane>
        <a-tab-pane :tab="$t('入库详细表')" :key="refKeys[1]" :forceRender="true">
          <j-editable-table
            :ref="refKeys[1]"
            :loading="busiImInfoTable.loading"
            :columns="busiImInfoTable.columns"
            :dataSource="busiImInfoTable.dataSource"
            :maxHeight="300"
            :disabled="formDisabled"
            :rowNumber="true"
            :rowSelection="true"
            :param="param2"
            :actionButton="true"/>
        </a-tab-pane>
      </a-tabs>
    </a-spin>
</template>

<script>
  import { getAction } from '@/api/manage'
import OperateGuidance from '@/components/OperateGuidance'
import { loadGuidanceConfig } from '@/config/operateGuidance'
  import { FormTypes,getRefPromise,VALIDATE_NO_PASSED } from '@/utils/JEditableTableUtil'
  import { JEditableTableModelMixin } from '@/mixins/JEditableTableModelMixin'
  import { validateDuplicateValue } from '@/utils/util'

  export default {
    name: 'BusiImForm',
    mixins: [JEditableTableModelMixin],
    components: {
    },
    data() {
      return {
      // Operation guidance config (initially empty, loaded from backend)
      guidanceConfig: {},
      imgUrl: '',
        isDisabled:false,
        // imagesUrl: 'http://172.10.50.235:5000/',//接口地址
        // content: "", //结果展示
        // loading: false, //加载样式

        labelCol: {
          xs: { span: 24 },
          sm: { span: 10 },
        },
        wrapperCol: {
          xs: { span: 24 },
          sm: { span: 14 },
        },
        param1:{
          supply_no1:this.$store.getters.authSql.supplyAuthSql
          },
        param2:{
          supply_no1 : " and supply_no = '-1' "
          },
        span:'8',
        validatorRules: {
          whNo: [
              { required: true, message: '请选择仓库!'},
           ],
           orderType: [
              { required: true, message: '请选择订单类型!'},
           ],
          //  shPlace: [
          //     { required: true, message: '请选择货物来源!'},
          //  ],
           supplyCode: [
              { required: true, message: '请选择供应商!'},
           ],
           supplyName: [
              { required: true, message: '请输入供应商名称!'},
           ],
           tallyType: [
              { required: false, message: '请选择理货维度!'},
           ],
          //  cusNo: [
          //     { required: true, message: '请输入采购订单!'},
          //  ],
          //  platformCode: [
          //     { required: true, message: '请选择门区!'},
          //  ],
           isYuyue: [
              { required: true, message: '请选择是否预约!'},
           ],
           expectTime: [
              { required: true, message: '请选择预计到货时间!'},
           ],
           actTime: [
              { required: true, message: '请选择实际到货时间!'},
           ],
          //  driver: [
          //     { required: true, message: '请选择司机姓名!'},
          //  ],
          //  driverTel: [
          //     { required: true, message: '请输入司机电话!'},
          //  ],
          //  carNo: [
          //     { required: true, message: '请输入车牌号!'},
          //  ],
           isEmptyContainer: [
              { required: true, message: '请选择是否盛具回空!'},
           ],
          //  priority: [
          //     { required: true, message: '请选择优先级!'},
          //  ],
        },
        // 新增时子表默认添加几行空数据
        addDefaultRowNum: 1,
        refKeys: ["form",'busiImInfo', ],
        tableKeys:["form",'busiImInfo', ],
        activeKey: 'form',
        // 入库详细表
        busiImInfoTable: {
          loading: false,
          dataSource: [],
          columns: [
            // {
            //   title: '收货计划单号',
            //   key: 'imNo',
            //   type: FormTypes.input,
            //   width:"200px",
            //   placeholder: '请输入${title}',
            //   defaultValue:'',
            // },
            // {
            //   title: '采购订单号',
            //   key: 'attr5',
            //   type: FormTypes.input,
            //   width:"200px",
            //   placeholder: '请输入${title}',
            //   defaultValue:'',
            // },
            {
              title: this.$t('物料件号'),
              key: 'materialCode',
              type: FormTypes.popup,
              popupCode:"base_goods_join_supply",
              destFields:"materialCode,materialName,unit,mianjianType",
              orgFields:"materialCode,materialName,basic_unit,mianjian_type",
              width:"180px",
              placeholder: this.$t('请输入'),
              defaultValue:'',
            },
            {
              title: this.$t('bin值'),
              key: 'binv',
              type: FormTypes.input,
              width:"180px",
              placeholder: this.$t('请输入'),
              defaultValue:'',
            },
            // {
            //   title: this.$t('供应商代码'),
            //   key: 'supplierCode',
            //   type: FormTypes.sel_search,
            //   dictCode:"base_supply,supply_zh_name,supply_no",
            //   width:"180px",
            //   placeholder: this.$t('请选择'),
            //   defaultValue:'',
            // },
            {
              title: this.$t('物料名称'),
              key: 'materialName',
              type: FormTypes.input,
              width:"180px",
              placeholder: this.$t('请输入'),
              defaultValue:'',
              disabled:true
            },
            {
              title: this.$t('生产批次'),
              key: 'batchNo',
              type: FormTypes.input,
              width:"180px",
              placeholder: this.$t('请输入'),
              defaultValue:'',
              validateRules: [{ required: true, message: '${title}不能为空' }],
            },
            {
              title: this.$t('生产日期'),
              key: 'productionTime',
              type: FormTypes.date,
              width:"100px",
              placeholder: this.$t('请输入'),
              defaultValue:'',
              validateRules: [{ required: true, message: '${title}不能为空' }],
            },
            {
              title: this.$t('计划数量'),
              key: 'planNum',
              type: FormTypes.input,
              width:"100px",
              placeholder: this.$t('请输入'),
              defaultValue:'',
              validateRules: [{ required: true, message: '${title}不能为空' }],
            },
            {
              title: this.$t('码垛口'),
              key: 'imCrenel',
              type: FormTypes.select,
              dictCode:"is_im_Crenel",
              width:"120px",
              placeholder: this.$t('请选择'),
              defaultValue:'自动口',
            },
            {
              title: this.$t('储位类型'),
              key: 'imBinType',
              type: FormTypes.select,
              dictCode:"base_bin_binType",
              width:"100px",
              placeholder: this.$t('请选择'),
              defaultValue:'H',
            },
            {
              title: this.$t('每箱数量'),
              key: 'boxNum',
              type: FormTypes.input,
              width:"100px",
              placeholder: this.$t('请输入'),
              defaultValue:'',
            },
            {
              title: this.$t('每托数量'),
              key: 'stockNum',
              type: FormTypes.input,
              width:"100px",
              placeholder: this.$t('请输入'),
              defaultValue:'',
            },
            {
              title: this.$t('箱数'),
              key: 'boxCount',
              type: FormTypes.input,
              width:"100px",
              placeholder: this.$t('请输入'),
              defaultValue:'',
              validateRules: [{ required: false, message: '${title}不能为空' }],
            },
            {
              title: this.$t('托数'),
              key: 'stockCount',
              type: FormTypes.input,
              width:"100px",
              placeholder: this.$t('请输入'),
              defaultValue:'',
              validateRules: [{ required: false, message: '${title}不能为空' }],
            },
            {
              title: this.$t('物料单位'),
              key: 'unit',
              type: FormTypes.input,
              width:"100px",
              placeholder: this.$t('请输入'),
              defaultValue:'',
              disabled:true
            },
            // {
            //   title: this.$t('实际数量'),
            //   key: 'actNum',
            //   type: FormTypes.input,
            //   width:"180px",
            //   placeholder: this.$t('请输入'),
            //   defaultValue:'',
            // },
            {
              title: this.$t('检验类型'),
              key: 'mianjianType',
              // type: FormTypes.input,
              type: FormTypes.select,
              dictCode: 'is_mianjian',
              width:"100px",
              placeholder: this.$t('请选择'),
              defaultValue:'',
            },
            {
              title: this.$t('备注'),
              key: 'remark',
              type: FormTypes.input,
              width:"180px",
              placeholder: this.$t('请输入'),
              defaultValue:'',
            },
            {
              title: this.$t('是否退货'),
              key: 'isReturn',
              type: FormTypes.select,
              dictCode:"is_select",
              width:"100px",
              placeholder: this.$t('请选择'),
              defaultValue:'',
            },
            // {
            //   title: this.$t('是否盛具回空'),
            //   key: 'isEmptyContainer',
            //   type: FormTypes.select,
            //   dictCode:"is_select",
            //   width:"180px",
            //   placeholder: this.$t('请选择'),
            //   defaultValue:'',
            // },
          ]
        },
        url: {
          add: "/busi/busiIm/add",
          edit: "/busi/busiIm/edit",
          busiImInfo: {
            list: '/busi/busiIm/queryBusiImInfoByMainId'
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
      status:{
        type:Number,
        default: 0,
        required: false
      },

    },
    computed: {
      formDisabled(){
        return this.disabled
      },
      minioUploadAction() {
        return window._CONFIG['domianURL'] + this.url.minioUpload;
      },
    }  },
  async mounted() {
    // Dynamically load operation guidance config
    this.guidanceConfig = await loadGuidanceConfig('SRC_VIEWS_LWWMS_BUSI_MODULES_BUSIIMGYSFORM')
    
    // Keep original image loading logic
    getOperateList('src\views\lwwms\busi\modules\BusiImGysForm.vue').then((res) => {
      this.imgUrl = res
    })
  },
  created() {
      console.log(this.$store.state.app.systemPattern,"aaaaaaaa")
      console.log(this.$store.getters.authSql.supplyAuthSql,"sql")
    },
    methods: {
      // /*图像上传过程函数*/
      // onUploadProgress() {
      //   this.loading = true; //loading效果
      // },
      // /*图像上传成功回调函数*/
      // onUploadSuccess(res, file) {
      //   this.contents = "";
      //   this.content = res; //接口返回的数据
      //   this.loading = false; //loading效果
      // },
      // /*图像上传失败回调函数*/
      // onUploadError() {
      //   Message.error("图像上传失败");
      //   this.loading = false; //loading效果
      // },
      responseChange(e){
        if(e){
          this.model = {...e.result}
          this.busiImInfoTable.dataSource = e.result.busiImInfoList
        }
      },
      /* 根据图片获取最新识别数据 */
      getPicData(){
        let num = this.form.getFieldValue('num')
        let isauto = this.autoPrint ? '1' : '0'
        let url = '/ocr/api/getOcrData?imgpath=' + this.imgpath + '&ocrno=' + this.ocrVal + '&num=' + num + '&isauto=' + isauto
        postAction(url).then(res=>{
          if (res.success){
            if (this.autoPrint){
              if (res.message === 'OK'){
                this.$message.success('打印请求已发送')
              }else{
                this.$message.error(res.message)
              }
            }
            this.form.resetFields();
            this.$nextTick(() => {
              this.nowImgId = res.result.id
              this.picInfo = res.result
              this.form.setFieldsValue({
                supplierName:res.result.supplierName,
                mpn:res.result.mpn,
                lotNo:res.result.lotNo,
                cycle:res.result.cycle,
                qty:res.result.num,
                num:1,
                ledbin:res.ledbin,
                led:res.led
              })
            });
            // this.$nextTick(()=>{
            //   if (this.picInfo.materNo && this.picInfo.batchNo.length === 10 && this.isNumber(this.picInfo.batchNo)){
            //     this.print()
            //   }
            // })
          }else{
            this.form.resetFields();
            this.nowImgId = ''
            this.picInfo = {}
            this.form.setFieldsValue({
              supplierName:'',
              mpn:'',
              lotNo:'',
              cycle:'',
              qty:'',
              num:1,
              ledbin:'',
              led:'0'
            })
            this.$message.error(res.message)
          }
        })
      },

    changeSupplyCode(){
      console.log("我变了")
    },

     addBefore(){
       this.model = {
         priority:'0',
       },
            this.busiImInfoTable.dataSource=[]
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
          this.param2 = {
            supply_no1 : " and supply_no = '" + this.model.supplyCode + "' "
          }
          let params = { id: this.model.imNo }
          this.requestSubTableData(this.url.busiImInfo.list, params, this.busiImInfoTable)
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
          busiImInfoList: allValues.tablesValue[1].values,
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
      goodsNoChange(supplierCode){
        this.param2 = {
          supply_no1 : " and supply_no = '" + supplierCode + "' "
        }
      },
      goodsChange(item){
        console.log(item,'我变了')
      },
      popupCallback(value,row){
        if(row.supplyCode){
          this.goodsNoChange(row.supplyCode)
        }
        this.model = Object.assign(this.model, row);
      },
      // beforeUpload(file) {
      //   var fileType = file.type;
      //   if (fileType === 'image') {
      //     if (fileType.indexOf('image') < 0) {
      //       this.$message.warning('请上传图片');
      //       return false;
      //     }
      //   } else if (fileType === 'file') {
      //     if (fileType.indexOf('image') >= 0) {
      //       this.$message.warning('请上传文件');
      //       return false;
      //     }
      //   }
      //   return true
      // },
      // handleChange(info) {
      //   if (info.file.status === 'done') {
      //     if (info.file.response.success) {
      //       this.loadData()
      //       this.$message.success(`${info.file.name} 上传成功!`);
      //     } else {
      //       this.$message.error(`${info.file.response.message}`);
      //     }
      //   } else if (info.file.status === 'error') {
      //     this.$message.error(`${info.file.response.message}`);
      //   }
      // },
    }
  }
</script>

<style scoped>
</style>