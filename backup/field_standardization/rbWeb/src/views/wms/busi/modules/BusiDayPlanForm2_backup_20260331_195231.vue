<template>
  <a-spin :spinning="confirmLoading">
    <a-tabs v-model="activeKey">
        <a-tab-pane :tab="$t('主数据')" :key="refKeys[0]" :forceRender="true">
    <j-form-container :disabled="formDisabled">
      <a-form-model ref="form" :model="model" :rules="validatorRules" slot="detail">
        <a-row>
          <a-col :span="span">
            <a-form-model-item :label="$t('仓库代码')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="whCusCode">
              <j-search-select-tag v-model="model.whCusCode" dict="conf_wh,wh_name,wh_no"  />
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('工厂')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="facName">
              <j-search-select-tag v-model="model.facName" dict="conf_factory,factory_name,factory_no" :placeholder="$t('请选择工厂')"/>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('采购计划号')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="planId">
              <a-input v-model="model.planId" :placeholder="$t('请输入采购计划号')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('物流单号')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="expressNo">
              <a-input v-model="model.expressNo" :placeholder="$t('请输入物流单号')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <!-- <a-col :span="span">
            <a-form-model-item :label="$t('物料件号')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="partCode">
              <j-popup
                v-model="model.partCode"
                field="partCode"
                org-fields="goods_no,goods_name,goods_no_out,basic_unit,supply_no,supply_name"
                dest-fields="partCode,partName,xkGoodsNo,meaUnit,supCusCode,supCusName"
                code="base_goods_join_supply"
                :multi="false"
                @input="popupCallback"
              />
            </a-form-model-item>
          </a-col> -->
          <a-col :span="span">
            <a-form-model-item :label="$t('自编号')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="xkGoodsNo">
              <a-input v-model="model.xkGoodsNo" :placeholder="$t('请输入自编号')" disabled ></a-input>
            </a-form-model-item>
          </a-col>
          <!-- <a-col :span="span">
            <a-form-model-item :label="$t('物料名称')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="partName">
              <a-input v-model="model.partName" :placeholder="$t('请输入物料名称')" disabled ></a-input>
            </a-form-model-item>
          </a-col> -->
            <!-- <a-col :span="span">
            <a-form-model-item :label="$t('计量单位')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="meaUnit">
            <a-input v-model="model.meaUnit" :placeholder="$t('请输入计量单位')"  disabled></a-input>
            </a-form-model-item>
            </a-col> -->

          <a-col :span="span">
            <a-form-model-item :label="$t('供应商代码')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="supCusCode">
              <a-input v-model="model.supCusCode" :placeholder="$t('请输入供应商名称')"  disabled></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('供应商名称')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="supCusName">
              <a-input v-model="model.supCusName" :placeholder="$t('请输入供应商名称')"  disabled></a-input>
            </a-form-model-item>
          </a-col>

          <!-- <a-col :span="span">
            <a-form-model-item :label="$t('计划数量')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="num">
              <a-input v-model="model.num" :placeholder="$t('请输入计划数量')"  ></a-input>
            </a-form-model-item>
          </a-col> -->
          <a-col :span="span">
            <a-form-model-item :label="$t('货运代理')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="hyProxy">
              <j-dict-select-tag type="list" v-model="model.hyProxy" dictCode="hy_agent"
              @change="change" :triggerChange="true" :placeholder="$t('请选择货运代理')" />
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('货运代理名称')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="hyProxyName">
              <a-input :placeholder="$t('请选择货运代理名称')" v-model="model.hyProxyName"  style="width: 100%" disabled/>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('计划员')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="planMen">
              <a-input v-model="model.planMen" :placeholder="$t('请输入计划员')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('到货地点')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="facAddr">
              <a-input v-model="model.facAddr" :placeholder="$t('请输入到货地点')"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('上线日期')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="arriDate">
              <j-date v-model="model.arriDate" :placeholder="$t('请选择上线日期')" style="width: 100%"/>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('提前准备时间(时)')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="tqzbDate">
              <a-input :placeholder="$t('请选择提前准备时间(时)')" v-model="model.tqzbDate" style="width: 100%" />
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
          <!-- <a-col :span="span">
            <a-form-model-item :label="$t('备注')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="remark">
              <a-input v-model="model.remark" :placeholder="$t('请输入备注')"  ></a-input>
            </a-form-model-item>
          </a-col> -->
        </a-row>
      </a-form-model>
    </j-form-container>
    </a-tab-pane>
        <a-tab-pane :tab="$t('出库明细表')" :key="refKeys[1]" :forceRender="true">
          <j-editable-table
            :ref="refKeys[1]"
            :loading="busiOmInfoTable.loading"
            :columns="busiOmInfoTable.columns"
            :dataSource="busiOmInfoTable.dataSource"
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

  import { httpAction, getAction } from '@/api/manage'
import OperateGuidance from '@/components/OperateGuidance'
import { loadGuidanceConfig } from '@/config/operateGuidance'
  import { validateDuplicateValue } from '@/utils/util'
  import { UI_CACHE_DB_DICT_DATA } from "@/store/mutation-types"
  import Vue from 'vue'
  import { axios } from '@/utils/request'
  import { FormTypes,getRefPromise,VALIDATE_NO_PASSED } from '@/utils/JEditableTableUtil'

  export default {
    name: 'BusiDayPlanForm',
    components: {
    },
    props: {
      //表单禁用
      disabled: {
        type: Boolean,
        default: false,
        required: false
      }
    },
    data () {
      return {
        model:{
          hyProxy:undefined,
          hyProxyName:''
         },
        refKeys: ["form",'busiImInfo', ],
        tableKeys:["form",'busiImInfo', ],
        activeKey: 'form',
         span:'8',
        labelCol: {
          xs: { span: 24 },
          sm: { span: 6 },
        },
        wrapperCol: {
          xs: { span: 24 },
          sm: { span: 14 },
        },
        confirmLoading: false,
        validatorRules: {
        },
        busiOmInfoTable:{
          loading: false,
          dataSource: [],
          columns: [
            {
              title: this.$t('物料件号'),
              key: 'partCode',
              type: FormTypes.popup,
              popupCode:"base_goods_join_supply",
              destFields:"partCode,goodsName,unit,mianjianType",
              orgFields:"goods_no,goods_name,basic_unit,mianjian_type",
              width:"200px",
              placeholder: this.$t('请输入物料件号'),
              defaultValue:'',
            },
            {
              title: this.$t('物料名称'),
              key: 'partName',
              type: FormTypes.input,
              width:"200px",
              placeholder: this.$t('请输入物料名称'),
              defaultValue:'',
              disabled:true
            },
            {
              title: this.$t('物料单位'),
              key: 'meaUnit',
              type: FormTypes.input,
              width:"200px",
              placeholder: this.$t('请输入物料单位'),
              defaultValue:'',
              disabled:true
            },
            {
              title: this.$t('计划数量'),
              key: 'num',
              type: FormTypes.input,
              width:"200px",
              placeholder: this.$t('请输入计划数量'),
              defaultValue:'',
              validateRules: [{ required: true, message: '计划数量不能为空' }],
            },
            {
              title: this.$t('备注'),
              key: 'remark',
              type: FormTypes.input,
              width:"200px",
              placeholder: this.$t('请输入备注'),
              defaultValue:'',
            },
          ],

        },
        url: {
          add: "/busi/busiDayPlan/add",
          edit: "/busi/busiDayPlan/edit",
          queryById: "/busi/busiDayPlan/queryById"
        }
      }
    },
    computed: {
      formDisabled(){
        return this.disabled
      },
    }  },
  async mounted() {
    // Dynamically load operation guidance config
    this.guidanceConfig = await loadGuidanceConfig('SRC_VIEWS_WMS_BUSI_MODULES_BUSIDAYPLANFORM2')
    
    // Keep original image loading logic
    getOperateList('src\views\wms\busi\modules\BusiDayPlanForm2.vue').then((res) => {
      this.imgUrl = res
    })
  },
  created() {
       //备份model原始值
      this.modelDefault = JSON.parse(JSON.stringify(this.model))

    },
    methods: {
      change(val){
        console.log(val,'我被改变了')
        if(val == ''){
          this.model.hyProxyName = ''
          return
        }
        // console.log('我变化了',this.model.hyProxy,val)
        this.model.hyProxy = val
        const obj = Vue.ls.get(UI_CACHE_DB_DICT_DATA);
        obj.hy_agent1.forEach(item =>{
          console.log(item.text,)
          console.log(this.model.hyProxy)
          if(item.text == this.model.hyProxy){
            this.model.hyProxyName = item.value
          }
        })
      },
      add () {
        this.edit(this.modelDefault);
      },
      edit (record) {
        if(record.id){
          getAction('/busi/busiDayPlan/list',{omsOrderid:record.omsOrderid}).then(res=>{
            this.model = res.result.records[0]
            this.busiOmInfoTable.dataSource = res.result.records
          })
        }else{
          this.model = Object.assign({}, record);
        }
        this.visible = true;
      },
      submitForm () {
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
            // console.log(this.model.arriDate,89899889898989)
            httpAction(httpurl,this.model,method).then((res)=>{
              if(res.success){
                that.$message.success(res.message);
                that.$emit('ok');
              }else{
                that.$message.warning(res.message);
              }
            }).finally(() => {
              that.confirmLoading = false;
            })
          }

        })
      },
      popupCallback(value,row){
        this.model = Object.assign(this.model, row);
     },
    }
  }
</script>