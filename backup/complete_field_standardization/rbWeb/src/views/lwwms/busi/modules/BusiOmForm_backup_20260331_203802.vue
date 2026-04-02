<template>
  <a-spin :spinning="confirmLoading">
    <a-tabs v-model="activeKey" @change="handleChangeTabs">
      <a-tab-pane :tab="$t('主数据')" :key="refKeys[0]" :forceRender="true">
        <j-form-container :disabled="formDisabled">
          <!-- 主表单区域 -->
          <a-form-model ref="form" :model="model" :rules="validatorRules" slot="detail">
            <a-row>
              <!-- <a-col :span="span">
            <a-form-model-item :label="$t('出库单号')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="omNo">
              <a-input v-model="model.omNo" :placeholder="$t('请输入')" ></a-input>
            </a-form-model-item>
          </a-col> -->
              <a-col :span="span">
                <a-form-model-item
                  :label="$t('出库类型')"
                  :labelCol="labelCol"
                  :wrapperCol="wrapperCol"
                  prop="outmType"
                >
                   <j-dict-select-tag
                    type="list"
                    v-model="model.outmType"
                    dictCode="out_type"
                    :placeholder="$t('请输入')"
                  />
                </a-form-model-item>
              </a-col>
              <a-col v-if="!omType" :span="span">
                <a-form-model-item :label="$t('订单类型')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="omType">
                   <j-dict-select-tag
                    type="list"
                    v-model="model.omType"
                    dictCode="order_types"
                    :placeholder="$t('请输入')"
                  />
                </a-form-model-item>
              </a-col>
              <a-col v-if="omType" :span="span">
                <a-form-model-item :label="$t('订单类型')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="omType">
                  <!-- <a-input v-model="model.omType" :placeholder="$t('请输入')" ></a-input> -->
                   <j-dict-select-tag
                    type="list"
                    v-model="model.omType"
                    dictCode="order_type_fxck"
                    :placeholder="$t('请输入')"
                  />
                </a-form-model-item>
              </a-col>
              <a-col v-if="!omType" :span="span">
                <a-form-model-item
                  :label="$t('需求部门')"
                  :labelCol="labelCol"
                  :wrapperCol="wrapperCol"
                  prop="needDept"
                >
                  <j-search-select-tag placeholder="请选择" v-model="model.needDept" dict="need_dept">
                  </j-search-select-tag>
                </a-form-model-item>
              </a-col>
              <a-col v-if="omType" :span="span">
                <a-form-model-item
                  :label="$t('供应商代码')"
                  :labelCol="labelCol"
                  :wrapperCol="wrapperCol"
                  prop="supplierCode"
                >
                  <j-popup
                    v-model="model.supplierCode"
                    field="supplierCode"
                    org-fields="supply_no,supply_zh_name"
                    dest-fields="supplierCode,supplierName"
                    code="base_supply_by_code"
                    :multi="false"
                    @input="popupCallback"
                    :param="param1"
                    :placeholder="$t('请输入')"
                  />
                </a-form-model-item>
              </a-col>
              <a-col v-if="omType" :span="span">
                <a-form-model-item
                  :label="$t('供应商名称')"
                  :labelCol="labelCol"
                  :wrapperCol="wrapperCol"
                  prop="supplierName"
                >
                  <a-input v-model="model.supplierName" :placeholder="$t('请输入供应商名称')" disabled></a-input>
                </a-form-model-item>
              </a-col>
              <a-col v-if="omType" :span="span">
                <a-form-model-item :label="$t('授权人')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="idCard">
                  <j-popup
                    v-model="model.idCard"
                    field="idCard"
                    org-fields="id_card,auth_name"
                    dest-fields="idCard,authName"
                    code="base_auth_mana_by_supply"
                    :multi="false"
                    @input="popupCallback"
                    :param="param3"
                    :placeholder="$t('请输入')"
                  />
                </a-form-model-item>
              </a-col>
              <a-col v-if="omType" :span="span">
                <a-form-model-item
                  :label="$t('授权人名称')"
                  :labelCol="labelCol"
                  :wrapperCol="wrapperCol"
                  prop="authName"
                >
                  <a-input v-model="model.authName" :placeholder="$t('请输入')" disabled></a-input>
                </a-form-model-item>
              </a-col>
              <a-col :span="span">
                <a-form-model-item
                  :label="$t('要求交货时间')"
                  :labelCol="labelCol"
                  :wrapperCol="wrapperCol"
                  prop="endTime"
                >
                  <j-date :placeholder="$t('请输入')" v-model="model.endTime" style="width: 100%" />
                </a-form-model-item>
              </a-col>
              <a-col :span="span">
                <a-form-model-item
                  :label="$t('发料时间')"
                  :labelCol="labelCol"
                  :wrapperCol="wrapperCol"
                  prop="planTime"
                >
                  <j-date :placeholder="$t('请输入')" v-model="model.planTime" style="width: 100%" />
                </a-form-model-item>
              </a-col>
              <a-col :span="span">
                <a-form-model-item :label="$t('仓库')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="whNo">
                   <j-search-select-tag
                    v-model="model.whNo"
                    dict="conf_wh,wh_name,warehouseCode"
                    :placeholder="$t('请输入')"
                    :disabled="isDisabled"
                  />
                </a-form-model-item>
              </a-col>
              <a-col :span="span">
                <a-form-model-item :label="$t('优先级')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="priority">
                  <j-dict-select-tag
                    type="list"
                    v-model="model.priority"
                    dictCode="priority_level"
                    :placeholder="$t('请输入')"
                  />
                </a-form-model-item>
              </a-col>
              <a-col :span="span">
                <a-form-model-item :label="$t('目标库区')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="attr1">
                  <j-dict-select-tag
                    type="list"
                    v-model="model.attr1"
                    dictCode="attr1_binType"
                    :placeholder="$t('请输入')"
                  />
                </a-form-model-item>
              </a-col>
              <a-col :span="span">
                <a-form-model-item :label="$t('计划编号')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="planNo">
                  <a-input v-model="model.planNo" :placeholder="$t('请输入')"></a-input>
                </a-form-model-item>
              </a-col>
              <a-col :span="span">
                <a-form-model-item
                  :label="$t('计划行项目')"
                  :labelCol="labelCol"
                  :wrapperCol="wrapperCol"
                  prop="planId"
                >
                  <a-input v-model="model.planId" :placeholder="$t('请输入')"></a-input>
                </a-form-model-item>
              </a-col>
              <a-col :span="span">
                <a-form-model-item :label="$t('发料储位')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="attr3">
                  <a-input v-model="model.attr3" :placeholder="$t('请输入')"></a-input>
                </a-form-model-item>
              </a-col>
              <a-col :span="span">
                <a-form-model-item
                  :label="$t('预包数量')"
                  :labelCol="labelCol"
                  :wrapperCol="wrapperCol"
                  prop="numberOfPrepackages"
                >
                  <a-input v-model="model.numberOfPrepackages" :placeholder="$t('请输入')"></a-input>
                </a-form-model-item>
              </a-col>
              <a-col :span="span">
                <a-form-model-item :label="$t('车型')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="motorcyCle">
                  <a-input v-model="model.motorcyCle" :placeholder="$t('请输入')"></a-input>
                </a-form-model-item>
              </a-col>
              <a-col :span="span">
                <a-form-model-item :label="$t('车牌号')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="carNumber">
                  <a-input v-model="model.carNumber" :placeholder="$t('请输入')"></a-input>
                </a-form-model-item>
              </a-col>
              <a-col :span="span">
                <a-form-model-item :label="$t('联系方式')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="contAct">
                  <a-input v-model="model.contAct" :placeholder="$t('请输入')"></a-input>
                </a-form-model-item>
              </a-col>
              <!-- <a-col :span="span">
            <a-form-model-item :label="$t('下达人')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="planUser">
              <a-input v-model="model.planUser" :placeholder="$t('请输入')" ></a-input>
            </a-form-model-item>
          </a-col> -->

              <!-- <a-col :span="span">
            <a-form-model-item :label="$t('打印次数')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="printNum">
              <a-input v-model="model.printNum" :placeholder="$t('请输入')" ></a-input> -->
              <!-- <j-dict-select-tag type="list" v-model="model.priority" dictCode="priority_level" :placeholder="$t('请输入')" /> -->
              <!-- </a-form-model-item>
          </a-col> -->

              <a-col :span="span">
                <a-form-model-item :label="$t('附件')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="fileId">
                  <!-- <a-input v-model="model.macFileId" :placeholder="$t('请输入')"  ></a-input> -->
                  <!-- <a-upload
                  name="file"
                  :multiple="false"
                  :action="minioUploadAction"
                  :headers="tokenHeader"
                  :showUploadList="false"
                  :beforeUpload="beforeUpload"
                  @change="handleChange">
                <a-button>
                 <a-icon type="upload"/>
                    请上传附件
                 </a-button>
            </a-upload> -->
                  <j-upload v-model="model.fileId" :linkNo="model.id"></j-upload>
                </a-form-model-item>
              </a-col>
              <a-col :span="span">
                <a-form-model-item :label="$t('备注')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="remark">
                  <a-textarea v-decorator="['remark']" rows="1" :placeholder="$t('请输入')" />
                </a-form-model-item>
              </a-col>
              <a-col :span="span">
                <a-form-model-item hidden :label="$t('id')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="id">
                  <a-textarea v-decorator="['id']" v-model="model.id" rows="1" :placeholder="$t('请输入')" />
                </a-form-model-item>
              </a-col>
            </a-row>
          </a-form-model>
        </j-form-container>
      </a-tab-pane>
      <!--
        钢贸
        :param="param"
        其它
        :param="!omType ? param4 : param2"
      -->
      <a-tab-pane :tab="$t('出库明细表')" :key="refKeys[1]" :forceRender="true">
        <j-editable-table
          :ref="refKeys[1]"
          :loading="busiOmInfoTable.loading"
          :columns="omType ? busiOmInfoTable.columns : busiOmInfoTable.columns1"
          :dataSource="busiOmInfoTable.dataSource"
          :maxHeight="300"
          :disabled="formDisabled"
          :rowNumber="true"
          :param="!omType ? param4 : param2"
          :rowSelection="isEdit"
          :actionButton="true"
          @valueChange="valueChange"
        />
      </a-tab-pane>
    </a-tabs>
  </a-spin>
</template>

<script>
import { FormTypes, getRefPromise, VALIDATE_NO_PASSED } from '@/utils/JEditableTableUtil'
import { JEditableTableModelMixin } from '@/mixins/JEditableTableModelMixin'
import { validateDuplicateValue } from '@/utils/util'
import { getAction, postAction, getOperateList, httpAction } from '@/api/manage'
import OperateGuidance from '@/components/OperateGuidance'
import { loadGuidanceConfig } from '@/config/operateGuidance'

export default {
  name: 'BusiOmForm',
  mixins: [JEditableTableModelMixin],
  components: {},
  data() {
    return {
      // Operation guidance config (initially empty, loaded from backend)
      guidanceConfig: {},
      imgUrl: '',
      isEdit: true,
      isDisabled: false,
      param: {
        whNo: '',
        supplierCode: '',
        freezeStatus: '',
      },
      labelCol: {
        xs: { span: 24 },
        sm: { span: 8 },
      },
      wrapperCol: {
        xs: { span: 24 },
        sm: { span: 16 },
      },
      span: '8',
      model: {
        status: '1',
      },
      param1: {
        supply_no1: this.$store.getters.authSql.supplyAuthSql,
      },
      param2: {
        supply_no1: " and vbs.suply_code = '-1' ",
      },
      param3: {
        supply_no1: " and bel_unit_no = '-1' ",
      },
      param4: {
        goods_no1: " and materialCode = '-1' ",
      },
      validatorRules: {
        omNo: [{ required: true, message: '请输入出库单号!' }],
        //  planNo: [
        //     { required: true, message: '请输入计划编号!'},
        //  ],
        //  planId: [
        //     { required: true, message: '请输入计划行项目!'},
        //  ],
        endTime: [{ required: true, message: '请选择要求交货时间!' }],
        supplierCode: [{ required: true, message: '请选择供应商!' }],
        whNo: [{ required: true, message: '请选择仓库!' }],
        priority: [{ required: true, message: '请选择优先级!' }],
        planTime: [{ required: true, message: '请选择下达时间!' }],
        //  planUser: [
        //     { required: true, message: '请输入下达人!'},
        //  ],
        omType: [{ required: true, message: '请选择计划类型!' }],
        outmType: [{ required: false, message: '请选择出库类型!' }],
        idCard: [{ required: true, message: '请选择授权人!' }],
        authName: [{ required: true, message: '请选择授权人名称!' }],
      },
      // 新增时子表默认添加几行空数据
      addDefaultRowNum: 1,
      refKeys: ['form', 'busiOmInfo'],
      tableKeys: ['form', 'busiOmInfo'],
      activeKey: 'form',
      omType: false,
      // 出库明细表
      busiOmInfoTable: {
        loading: false,
        dataSource: [],
        dataSource2: [],
        columns: [
          // {
          //   title: '出库单号',
          //   key: 'omNo',
          //   type: FormTypes.input,
          //   width:"200px",
          //   placeholder: this.$t('请输入'),
          //   defaultValue:'',
          // },
          // {
          //   title: this.$t('物料编码'),
          //   key: 'materialCode',
          //   type: FormTypes.popup,
          //   popupCode: 'v_busi_stock',
          //   destFields: 'materialCode,materialName,unit,supplierCode,supplierName,linkNo,uniqueNo,batchNo,imGoodsType,stockNum',
          //   orgFields:
          //     'materialCode,materialName,unit,suply_code,suply_name,im_no,unique_no,produce_batch_no,use_type,stock_num',
          //   width: '200px',
          //   placeholder: this.$t('请输入'),
          //   defaultValue: '',
          //   disabled: false,
          // },
          {
            title: this.$t('物料编码'),
            key: 'materialCode',
            type: FormTypes.input,
            width: '200px',
            disabled: false,
            placeholder: this.$t('请输入'),
            defaultValue: '',
          },
          {
            title: this.$t('物料名称'),
            key: 'materialName',
            type: FormTypes.input,
            width: '200px',
            disabled: true,
            placeholder: this.$t('请输入'),
            defaultValue: '',
          },
          {
            title: this.$t('库存数量'),
            key: 'stockNum',
            type: FormTypes.hidden,
            width: '200px',
            placeholder: this.$t('请输入'),
            defaultValue: '',
            disabled: true,
          },
          {
            title: this.$t('计划数量'),
            key: 'planNum',
            type: FormTypes.input,
            width: '200px',
            placeholder: this.$t('请输入'),
            defaultValue: '',
            validateRules: [{ required: true, message: '${title}不能为空' }, { handler: this.validateStockNum }],
            // { handler: this.validateStockNum }
          },
          {
            title: this.$t('供应商代码'),
            key: 'supplierCode',
            type: FormTypes.input,
            disabled: false,
            width: '200px',
            placeholder: this.$t('请输入'),
            defaultValue: '',
          },
          {
            title: this.$t('供应商名称'),
            key: 'supplierName',
            type: FormTypes.input,
            disabled: false,
            width: '200px',
            placeholder: this.$t('请输入'),
            defaultValue: '',
          },
          {
            title: this.$t('批次'),
            key: 'batchNo',
            type: FormTypes.input,
            width: '200px',
            disabled: true,
            placeholder: this.$t('请输入'),
            defaultValue: '',
          },
          {
            title: this.$t('单位'),
            key: 'unit',
            type: FormTypes.input,
            width: '200px',
            disabled: true,
            placeholder: this.$t('请输入'),
            defaultValue: '',
          },
          // {
          //   title: this.$t('完成数量'),
          //   key: 'completeNum',
          //   type: FormTypes.input,
          //   width: '200px',
          //   placeholder: this.$t('请输入'),
          //   defaultValue: '',
          // },
          {
            title: this.$t('状态'),
            key: 'status',
            type: FormTypes.select,
            dictCode: 'out_status1',
            width: '200px',
            placeholder: '请选择${title}',
            defaultValue: '',
          },
          {
            title: this.$t('行项目号'),
            key: 'lineItemNo',
            type: FormTypes.input,
            width: '200px',
            placeholder: this.$t('请输入'),
            defaultValue: '',
          },
          {
            title: this.$t('库存唯一编号'),
            key: 'uniqueNo',
            type: FormTypes.input,
            width: '200px',
            disabled: true,
            placeholder: this.$t('请输入'),
            defaultValue: '',
            validateRules: [{ handler: this.validateUniqueNo }],
          },
          {
            title: this.$t('关联单号'),
            key: 'linkNo',
            type: FormTypes.input,
            width: '200px',
            disabled: true,
            placeholder: this.$t('请输入'),
            defaultValue: '',
          },
          {
            title: this.$t('特殊库存'),
            key: 'imGoodsType',
            type: FormTypes.input,
            // type: FormTypes.select,
            width: '200px',
            placeholder: this.$t('请输入'),
            defaultValue: '',
          },

          {
            title: this.$t('备注'),
            key: 'remark',
            type: FormTypes.input,
            width: '200px',
            placeholder: this.$t('请输入'),
            defaultValue: '',
          },
        ],
        columns1: [
          // {
          //   title: this.$t('物料编码'),
          //   key: 'materialCode',
          //   type: FormTypes.popup,
          //   popupCode: 'v_busi_stock_group_goods',
          //   destFields: 'materialCode,materialName,unit,supplierCode,supplierName,imGoodsType',
          //   orgFields:
          //     'materialCode,materialName,unit,suply_code,suply_name,use_type',
          //   width: '300px',
          //   placeholder: this.$t('请输入'),
          //   disabled: false,
          // },
          {
            title: this.$t('物料编码'),
            key: 'materialCode',
            type: FormTypes.input,
            width: '300px',
            disabled: false,
            placeholder: this.$t('请输入'),
            defaultValue: '',
          },
          {
            title: this.$t('物料名称'),
            key: 'materialName',
            type: FormTypes.input,
            width: '300px',
            disabled: false,
            placeholder: this.$t('请输入'),
            defaultValue: '',
          },
          {
            title: this.$t('批次'),
            key: 'batchNo',
            type: FormTypes.input,
            width: '200px',
            disabled: false,
            placeholder: this.$t('请输入'),
            defaultValue: '',
          },
          /*    {
            title: this.$t('批次'),
            key: 'batchNo',
            type: FormTypes.popup,
            popupCode: 'v_busi_stock_group_batch',
            destFields: 'batchNo',
            orgFields:'im_batch_no',
            width: '200px',
            placeholder: this.$t('请输入'),
            multi: true,
            defaultValue: '',
          },*/
          {
            title: this.$t('库存数量'),
            key: 'stockNum',
            type: FormTypes.hidden,
            width: '200px',
            placeholder: this.$t('请输入'),
            defaultValue: '',
            disabled: true,
          },
          {
            title: this.$t('计划数量'),
            key: 'planNum',
            type: FormTypes.input,
            width: '200px',
            placeholder: this.$t('请输入'),
            defaultValue: '',
            validateRules: [{ required: true, message: '${title}不能为空' }, { handler: this.validateStockNum }],
            // { handler: this.validateStockNum }
          },
          {
            title: this.$t('物料类型'),
            key: 'imGoodsType',
            type: FormTypes.input,
            type: FormTypes.select,
            disabled: true,
            dictCode: 'im_Goods_Type',
            width: '200px',
            placeholder: this.$t('请输入'),
            defaultValue: '',
          },
          {
            title: this.$t('供应商代码'),
            key: 'supplierCode',
            type: FormTypes.input,
            disabled: false,
            width: '200px',
            placeholder: this.$t('请输入'),
            defaultValue: '',
          },
          {
            title: this.$t('供应商名称'),
            key: 'supplierName',
            type: FormTypes.input,
            disabled: false,
            width: '200px',
            placeholder: this.$t('请输入'),
            defaultValue: '',
          },
          {
            title: this.$t('单位'),
            key: 'unit',
            type: FormTypes.input,
            width: '200px',
            disabled: true,
            placeholder: this.$t('请输入'),
            defaultValue: '',
          },
          // {
          //   title: this.$t('完成数量'),
          //   key: 'completeNum',
          //   type: FormTypes.input,
          //   width: '200px',
          //   placeholder: this.$t('请输入'),
          //   defaultValue: '',
          // },
          {
            title: this.$t('状态'),
            key: 'status',
            type: FormTypes.select,
            dictCode: 'out_status1',
            width: '200px',
            placeholder: this.$t('请选择'),
            defaultValue: '',
          },
          {
            title: this.$t('行项目号'),
            key: 'lineItemNo',
            type: FormTypes.input,
            width: '200px',
            placeholder: this.$t('请输入'),
            defaultValue: '',
          },
          {
            title: this.$t('库存唯一编号'),
            key: 'uniqueNo',
            type: FormTypes.input,
            width: '200px',
            disabled: true,
            placeholder: this.$t('请输入'),
            defaultValue: '',
            validateRules: [{ handler: this.validateUniqueNo }],
          },
          {
            title: this.$t('关联单号'),
            key: 'linkNo',
            type: FormTypes.input,
            width: '200px',
            disabled: true,
            placeholder: this.$t('请输入'),
            defaultValue: '',
          },
          {
            title: this.$t('备注'),
            key: 'remark',
            type: FormTypes.input,
            width: '200px',
            placeholder: this.$t('请输入'),
            defaultValue: '',
          },
          {
            title: this.$t('已生成数量'),
            key: 'genNum',
            type: FormTypes.input,
            width: '200px',
            placeholder: this.$t('请输入'),
            defaultValue: '',
          },
          {
            title: this.$t('预留行项目'),
            key: 'attr2',
            type: FormTypes.input,
            width: '200px',
            placeholder: this.$t('请输入'),
            defaultValue: '',
          },
          {
            title: this.$t('工单'),
            key: 'attr3',
            type: FormTypes.input,
            width: '200px',
            placeholder: this.$t('请输入'),
            defaultValue: '',
          },
          {
            title: this.$t('预留项目'),
            key: 'attr4',
            type: FormTypes.input,
            width: '200px',
            placeholder: this.$t('请输入'),
            defaultValue: '',
          },
        ],
      },
      url: {
        add: '/busi/busiOm/add',
        edit: '/busi/busiOm/edit',
        busiOmInfo: {
          list: '/busi/busiOm/queryBusiOmInfoByMainId',
        },
      },
      user: {},
    }
  },
  props: {
    //表单禁用
    disabled: {
      type: Boolean,
      default: false,
      required: true,
    },
    flag: 0,
  },

  watch: {
    'model.outmType'(newVal, oldVal) {
      this.outmType(newVal)
    },
  },
  computed: {
    formDisabled() {
      return this.disabled
    },
    minioUploadAction() {
      return window._CONFIG['domianURL'] + this.url.minioUpload
    },
  }  },
  async mounted() {
    // Dynamically load operation guidance config
    this.guidanceConfig = await loadGuidanceConfig('SRC_VIEWS_LWWMS_BUSI_MODULES_BUSIOMFORM')
    
    // Keep original image loading logic
    getOperateList('src\views\lwwms\busi\modules\BusiOmForm.vue').then((res) => {
      this.imgUrl = res
    })
  },
  created() {},
  mounted() {},
  methods: {
    addBefore() {
      this.isEdit = true
      this.$nextTick(() => {
        this.$set(this.busiOmInfoTable.columns[0], 'disabled', false)
        this.$set(this.busiOmInfoTable.columns1[0], 'disabled', false)
      })
      this.busiOmInfoTable.dataSource = []
      this.busiOmInfoTable.dataSource2 = []
    },
    getAllTable() {
      let values = this.tableKeys.map((key) => getRefPromise(this, key))
      return Promise.all(values)
    },
    editBefore(e) {
      if (e.id) {
        this.isEdit = false
        // this.$nextTick(()=>{
        //   this.$set(this.busiOmInfoTable.columns[0],"disabled",true)
        //   this.$set(this.busiOmInfoTable.columns1[0],"disabled",true)
        // })
      }
    },
    /** 调用完edit()方法之后会自动调用此方法 */
    editAfter() {
      this.$nextTick(() => {})
      // 加载子表数据
      if (this.model.id) {
        this.param2 = {
          supply_no1: " and vbs.suply_code = '" + this.model.supplierCode + "' ",
        }
        this.param3 = {
          supply_no1: " and bel_unit_no = '" + this.model.supplierCode + "' ",
        }
        let params = { id: this.model.omNo }

        this.requestSubTableData(this.url.busiOmInfo.list, params, this.busiOmInfoTable)
      }
    },
    outmType() {
      if (this.model.outmType == '供应商') {
        this.param3 = {
          supply_no1: " and bel_unit_no = '" + this.model.supplierCode + "' ",
        }
      } else {
        this.param3 = {
          supply_no1: '',
        }
      }
    },
    validateStockNum(type, value, item, colume, callback, popup) {
      if (this.omType) {
        let { values } = popup.getValuesSync({ validate: false, rowIds: [item.id] })
        for (let val of values) {
          let num = new Number(val['stockNum'])
          if (num < value) {
            callback(false, '${title}不能大于' + val['stockNum'])
            return
          }
        }
      }
      callback(true)
    },
    validateUniqueNo(type, value, item, colume, callback, popup) {
      if (this.omType) {
        let { values } = popup.getValuesSync({ validate: false })
        let count = 0
        for (let val of values) {
          if (val['uniqueNo'] === value) {
            if (++count >= 2) {
              callback(false, '${title}不能重复')
              return
            }
          }
        }
      }
      callback(true)
    },
    //校验所有一对一子表表单
    validateSubForm(allValues) {
      return new Promise((resolve, reject) => {
        Promise.all([])
          .then(() => {
            resolve(allValues)
          })
          .catch((e) => {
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
        busiOmInfoList: allValues.tablesValue[1].values,
      }
    },
    validateError(msg) {
      this.$message.error(msg)
    },
    close() {
      this.visible = false
      this.$emit('close')
      this.$refs.form.clearValidate()
    },
    beforeUpload(file) {
      var fileType = file.type
      if (fileType === 'image') {
        if (fileType.indexOf('image') < 0) {
          this.$message.warning('请上传图片')
          return false
        }
      } else if (fileType === 'file') {
        if (fileType.indexOf('image') >= 0) {
          this.$message.warning('请上传文件')
          return false
        }
      }
      return true
    },
    handleChange(info) {
      if (info.file.status === 'done') {
        if (info.file.response.success) {
          this.loadData()
          this.$message.success(`${info.file.name} 上传成功!`)
        } else {
          this.$message.error(`${info.file.response.message}`)
        }
      } else if (info.file.status === 'error') {
        this.$message.error(`${info.file.response.message}`)
      }
    },

    valueChange(pop) {
      let row = pop.row
      if (row.materialCode) {
        this.goodsNoChange1(row.materialCode)
      }
    },
    popupCallback(value, row) {
      if (row.supplierCode) {
        this.goodsNoChange(row.supplierCode)
      }
      this.model = Object.assign(this.model, row)
    },

    goodsNoChange1(materialCode) {
      this.param4 = {
        goods_no1: " and materialCode = '" + materialCode + "' ",
      }
    },
    goodsNoChange(supplierCode) {
      this.param2 = {
        supply_no1: " and vbs.suply_code = '" + supplierCode + "' ",
      }
      if (this.model.outmType == '供应商') {
        this.param3 = {
          supply_no1: " and bel_unit_no = '" + supplierCode + "' ",
        }
      } else {
        this.param3 = {
          supply_no1: '',
        }
      }
    },
  },
}
</script>

<style scoped>
</style>