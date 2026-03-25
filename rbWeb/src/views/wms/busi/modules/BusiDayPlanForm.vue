<template>
  <a-spin :spinning="confirmLoading">
    <j-form-container :disabled="formDisabled">
      <a-form-model ref="form" :model="model" :rules="validatorRules" slot="detail">
        <a-row>
          <!-- <a-col :span="span">
            <a-form-model-item :label="$t('ID')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="otherId">
              <a-input v-model="model.otherId" :placeholder="$t('请输入ID')"  ></a-input>
            </a-form-model-item>
          </a-col> -->
          <a-col :span="span">
            <a-form-model-item :label="$t('新车件')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="isShenhe">
              <j-dict-select-tag v-model="model.otherId" dictCode="is_xc" :placeholder="$t('请选择是否审核')" />
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('仓库代码')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="whCusCode">
              <!-- <a-input v-model="model.whCusCode" :placeholder="$t('请输入仓库代码')"  ></a-input> -->
              <j-search-select-tag v-model="model.whCusCode" dict="conf_wh,wh_name,wh_no" />
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('工厂')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="facName">
              <j-search-select-tag v-model="model.facName" dict="conf_factory,factory_name,factory_no" :placeholder="$t('请选择工厂')"/>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('采购计划号')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="planId">
              <a-input v-model="model.planId" :placeholder="$t('请输入采购计划号')" ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('物流单号')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="expressNo">
              <a-input v-model="model.expressNo" :placeholder="$t('请输入物流单号')" ></a-input>
            </a-form-model-item>
          </a-col>

          <a-col :span="span">
            <a-form-model-item :label="$t('物料件号')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="partCode">
              <!-- <a-input v-model="model.partCode" :placeholder="$t('请输入部品代码')"  ></a-input> -->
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
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('自编号')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="xkGoodsNo">
              <a-input v-model="model.xkGoodsNo" :placeholder="$t('请输入自编号')" disabled ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('供应商代码')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="supCusCode">
              <a-input v-model="model.supCusCode" :placeholder="$t('请输入供应商代码')" disabled></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('供应商名称')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="supCusName">
              <a-input v-model="model.supCusName" :placeholder="$t('请输入供应商名称')" disabled></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('物料名称')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="partName">
              <a-input v-model="model.partName" :placeholder="$t('请输入物料名称')" disabled ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('计量单位')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="meaUnit">
              <a-input v-model="model.meaUnit" :placeholder="$t('请输入计量单位')" disabled></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('来料类型')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="imGoodsType">
               <j-dict-select-tag type="list" v-model="model.imGoodsType" dictCode="im_Goods_Type" :placeholder="$t('请选择来料类型')" />
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('计划数量')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="num">
              <a-input v-model="model.num" :placeholder="$t('请输入计划数量')" ></a-input>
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
            <a-form-model-item :label="$t('需求日期')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="needTime">
              <j-date :placeholder="$t('请选择需求日期')" v-model="model.needTime"  style="width: 100%" />
            </a-form-model-item>
          </a-col> -->
          <a-col :span="span">
            <a-form-model-item :label="$t('货运代理')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="hyProxy">
              <j-dict-select-tag
                type="list"
                v-model="model.hyProxy"
                dictCode="hy_agent"
                @change="change"
                :triggerChange="true"
                :placeholder="$t('请选择货运代理')" />
            </a-form-model-item>
          </a-col>
          <a-col :span="span">
            <a-form-model-item :label="$t('货运代理名称')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="hyProxyName">
              <a-input :placeholder="$t('请选择货运代理名称')" v-model="model.hyProxyName" style="width: 100%" disabled/>
            </a-form-model-item>
          </a-col>
          <!-- <a-col :span="span">
            <a-form-model-item :label="$t('交货日期')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="arriTime">
              <j-date :placeholder="$t('请选择交货日期')"  v-model="model.arriTime" :show-time="false" date-format="YYYY-MM-DD HH:mm:ss" style="width: 100%" />
            </a-form-model-item>
          </a-col> -->
          <a-col :span="span">
            <a-form-model-item :label="$t('计划员')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="planMen">
              <a-input v-model="model.planMen" :placeholder="$t('请输入计划员')" ></a-input>
            </a-form-model-item>
          </a-col>
          <!-- <a-col :span="span">
            <a-form-model-item :label="$t('上线时间')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="dhTime">
              <j-time :placeholder="$t('请选择上线时间')" v-model="model.dhTime" :show-time="true" style="width: 100%" />
            </a-form-model-item>
          </a-col> -->
          <a-col :span="span">
            <a-form-model-item :label="$t('到货地点')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="facAddr">
              <a-input v-model="model.facAddr" :placeholder="$t('请输入到货地点')" ></a-input>
            </a-form-model-item>
          </a-col>
          <!-- <a-col :span="span">
            <a-form-model-item :label="$t('发料时间')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="faliaoDate">
              <j-date v-model="model.faliaoDate" :placeholder="$t('请选择发料时间')" style="width: 100%" />
            </a-form-model-item>
          </a-col> -->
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
              <a-input v-model="model.remark" :placeholder="$t('请输入备注')" ></a-input>
            </a-form-model-item>
          </a-col>
          <!-- <a-col :span="span"> -->
          <!-- <a-form-model-item :label="$t('计划类型')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="planType"> -->
          <!-- <a-input v-model="model.planType" :placeholder="$t('请输入计划类型')"  ></a-input> -->
          <!-- <j-dict-select-tag v-model="model.planType" :placeholder="$t('请选择计划类型')" dictCode="plan_type"/> -->
          <!-- </a-form-model-item> -->
          <!-- </a-col> -->
          <!-- <a-col :span="span">
            <a-form-model-item :label="$t('生产日期')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="proDate">
              <j-date :placeholder="$t('请选择生产日期')" v-model="model.proDate"  style="width: 100%" />
            </a-form-model-item>
          </a-col> -->
          <!-- <a-col :span="span">
            <a-form-model-item :label="$t('是否打印')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="isPrint">
              <j-dict-select-tag type="radio" v-model="model.isPrint" dictCode="is_select" :placeholder="$t('请选择是否打印')" />
            </a-form-model-item>
          </a-col> -->
          <!-- <a-col :span="span">
            <a-form-model-item :label="$t('是否拒绝')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="isRefuse">
              <j-dict-select-tag type="radio" v-model="model.isRefuse" dictCode="is_select" :placeholder="$t('请选择是否拒绝')" />
            </a-form-model-item>
          </a-col> -->
          <!-- <a-col :span="span">
            <a-form-model-item :label="$t('编号')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="noo">
              <a-input v-model="model.noo" :placeholder="$t('请输入编号')"  ></a-input>
            </a-form-model-item>
          </a-col> -->
          <!-- <a-col :span="span">
            <a-form-model-item :label="$t('序号')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="xuHao">
              <a-input v-model="model.xuHao" :placeholder="$t('请输入序号')"  ></a-input>
            </a-form-model-item>
          </a-col> -->

          <!-- <a-col :span="span">
            <a-form-model-item :label="$t('VMI岗位')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="vimPostt">
              <a-input v-model="model.vimPostt" :placeholder="$t('请输入VMI岗位')"  ></a-input>
            </a-form-model-item>
          </a-col> -->
          <!-- <a-col :span="span">
            <a-form-model-item :label="$t('条形码编码')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="barCode">
              <a-input v-model="model.barCode" :placeholder="$t('请输入条形码编码')"  ></a-input>
            </a-form-model-item>
          </a-col> -->

          <!-- <a-col :span="span">
            <a-form-model-item :label="$t('工位代码')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="staCode">
              <a-input v-model="model.staCode" :placeholder="$t('请输入工位代码')"  ></a-input>
            </a-form-model-item>
          </a-col> -->

          <!-- <a-col :span="span">
            <a-form-model-item :label="$t('包装标准量')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="pallStadNum">
              <a-input v-model="model.pallStadNum" :placeholder="$t('请输入包装标准量')"  ></a-input>
            </a-form-model-item>
          </a-col> -->
          <!-- <a-col :span="span">
            <a-form-model-item :label="$t('箱数')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="boxs">
              <a-input v-model="model.boxs" :placeholder="$t('请输入箱数')"  ></a-input>
            </a-form-model-item>
          </a-col> -->
          <!-- <a-col :span="span">
            <a-form-model-item :label="$t('起始箱数')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="startBoxs">
              <a-input v-model="model.startBoxs" :placeholder="$t('请输入起始箱数')"  ></a-input>
            </a-form-model-item>
          </a-col> -->
          <!-- <a-col :span="span">
            <a-form-model-item :label="$t('结束箱数')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="endBoxs">
              <a-input v-model="model.endBoxs" :placeholder="$t('请输入结束箱数')"  ></a-input>
            </a-form-model-item>
          </a-col> -->
          <!-- <a-col :span="span">
            <a-form-model-item :label="$t('拆包数量')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="unpackNum">
              <a-input v-model="model.unpackNum" :placeholder="$t('请输入拆包数量')"  ></a-input>
            </a-form-model-item>
          </a-col> -->
          <!-- <a-col :span="span">
            <a-form-model-item :label="$t('配送线路及物料类别')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="deliLine">
              <a-input v-model="model.deliLine" :placeholder="$t('请输入配送线路及物料类别')"  ></a-input>
            </a-form-model-item>
          </a-col> -->
          <!-- <a-col :span="span">
            <a-form-model-item :label="$t('包装型号')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="pallModel">
              <a-input v-model="model.pallModel" :placeholder="$t('请输入包装型号')"  ></a-input>
            </a-form-model-item>
          </a-col> -->
          <!-- <a-col :span="span">
            <a-form-model-item :label="$t('计划序号')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="planXu">
              <a-input v-model="model.planXu" :placeholder="$t('请输入计划序号')"  ></a-input>
            </a-form-model-item>
          </a-col> -->
          <!-- <a-col :span="span">
            <a-form-model-item :label="$t('分线工位代码')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="branLocaCode">
              <a-input v-model="model.branLocaCode" :placeholder="$t('请输入分线工位代码')"  ></a-input>
            </a-form-model-item>
          </a-col> -->
          <!-- <a-col :span="span">
            <a-form-model-item :label="$t('说明')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="explainDes">
              <a-input v-model="model.explainDes" :placeholder="$t('请输入说明')"  ></a-input>
            </a-form-model-item>
          </a-col> -->
          <!-- <a-col :span="span">
            <a-form-model-item :label="$t('备注')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="remark">
              <a-input v-model="model.remark" :placeholder="$t('请输入备注')"  ></a-input>
            </a-form-model-item>
          </a-col> -->
          <!-- <a-col :span="span">
            <a-form-model-item :label="$t('是否终止计划')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="isEndPlan">
              <j-dict-select-tag type="radio" v-model="model.isEndPlan" dictCode="is_select" :placeholder="$t('请选择是否终止计划')" />
            </a-form-model-item>
          </a-col> -->
          <!-- <a-col :span="span">
            <a-form-model-item :label="$t('是否无效')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="isInvalid">
              <j-dict-select-tag type="radio" v-model="model.isInvalid" dictCode="is_select" :placeholder="$t('请选择是否无效')" />
            </a-form-model-item>
          </a-col> -->
          <!-- <a-col :span="span">
            <a-form-model-item :label="$t('拒绝原因')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="refuReas">
              <a-input v-model="model.refuReas" :placeholder="$t('请输入拒绝原因')"  ></a-input>
            </a-form-model-item>
          </a-col> -->
          <!-- <a-col :span="span">
            <a-form-model-item :label="$t('打印时间')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="printTime">
              <j-date :placeholder="$t('请选择打印时间')"  v-model="model.printTime" :show-time="true" date-format="YYYY-MM-DD HH:mm:ss" style="width: 100%" />
            </a-form-model-item>
          </a-col> -->
          <!-- <a-col :span="span">
            <a-form-model-item :label="$t('收货地址')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="imAddr">
              <a-input v-model="model.imAddr" :placeholder="$t('请输入收货地址')"  ></a-input>
            </a-form-model-item>
          </a-col> -->
          <!-- <a-col :span="span">
            <a-form-model-item :label="$t('RDC岗位')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="rdcPostt">
              <a-input v-model="model.rdcPostt" :placeholder="$t('请输入RDC岗位')"  ></a-input>
            </a-form-model-item>
          </a-col> -->
          <!-- <a-col :span="span">
            <a-form-model-item :label="$t('生产线工段')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="proLineSect">
              <a-input v-model="model.proLineSect" :placeholder="$t('请输入生产线工段')"  ></a-input>
            </a-form-model-item>
          </a-col> -->
          <!-- <a-col :span="span">
            <a-form-model-item :label="$t('异常数量')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="abnorNum">
              <a-input v-model="model.abnorNum" :placeholder="$t('请输入异常数量')"  ></a-input>
            </a-form-model-item>
          </a-col> -->
        </a-row>
      </a-form-model>
    </j-form-container>
  </a-spin>
</template>

<script>

  import { httpAction, getAction } from '@/api/manage'
  import { validateDuplicateValue } from '@/utils/util'
  import { UI_CACHE_DB_DICT_DATA } from '@/store/mutation-types'
  import Vue from 'vue'
  import { axios } from '@/utils/request'

  export default {
    name: 'BusiDayPlanForm',
    components: {
    },
    props: {
      // 表单禁用
      disabled: {
        type: Boolean,
        default: false,
        required: false
      }
    },
    data () {
      return {
        model: {
          hyProxy: undefined,
          hyProxyName: ''
         },
         span: '12',
        labelCol: {
          xs: { span: 24 },
          sm: { span: 6 }
        },
        wrapperCol: {
          xs: { span: 24 },
          sm: { span: 14 }
        },
        confirmLoading: false,
        validatorRules: {
           whCusCode: [
              { required: true, message: '请输入仓库代码!' }
           ],
           num: [
              { required: true, message: '请输入计划数量!' }
           ],
           partCode: [
              { required: true, message: '请选择物料件号!' }
           ],
           tqzbDate: [
              { required: true, message: '请输入提前准备时间!' }
           ],
           arriDate: [
              { required: true, message: '请选择上线时间!' }
           ]
        },
        url: {
          add: '/busi/busiDayPlan/add',
          edit: '/busi/busiDayPlan/edit',
          queryById: '/busi/busiDayPlan/queryById'
        }
      }
    },
    computed: {
      formDisabled() {
        return this.disabled
      }
    },
    created () {
       // 备份model原始值
      this.modelDefault = JSON.parse(JSON.stringify(this.model))
    },
    methods: {
      change(val) {
        console.log(val, '我被改变了')
        if (val == '') {
          this.model.hyProxyName = ''
          return
        }
        // console.log('我变化了',this.model.hyProxy,val)
        this.model.hyProxy = val
        const obj = Vue.ls.get(UI_CACHE_DB_DICT_DATA)
        obj.hy_agent1.forEach(item => {
          console.log(item.text)
          console.log(this.model.hyProxy)
          if (item.text == this.model.hyProxy) {
            this.model.hyProxyName = item.value
          }
        })
      },
      add () {
        this.edit(this.modelDefault)
      },
      edit (record) {
        this.model = Object.assign({}, record)
        this.visible = true
      },
      submitForm () {
        const that = this
        // 触发表单验证
        this.$refs.form.validate(valid => {
          if (valid) {
            that.confirmLoading = true
            let httpurl = ''
            let method = ''
            if (!this.model.id) {
              httpurl += this.url.add
              method = 'post'
            } else {
              httpurl += this.url.edit
               method = 'put'
            }
            // console.log(this.model.arriDate,89899889898989)
            httpAction(httpurl, this.model, method).then((res) => {
              if (res.success) {
                that.$message.success(res.message)
                that.$emit('ok')
              } else {
                that.$message.warning(res.message)
              }
            }).finally(() => {
              that.confirmLoading = false
            })
          }
        })
      },
      popupCallback(value, row) {
        this.model = Object.assign(this.model, row)
     }
    }
  }
</script>
