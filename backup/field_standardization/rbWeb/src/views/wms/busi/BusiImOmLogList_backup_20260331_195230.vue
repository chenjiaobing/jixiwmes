<template>
  <a-card :bordered="false">
    <!-- 查询区域 -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter.native="searchQuery">
        <a-row :gutter="24">
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item label="出入库类型">
              <j-dict-select-tag placeholder="请选择出入库类型" v-model="queryParam.stype" dictCode="stype" />
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item label="单据类型">
              <j-dict-select-tag placeholder="请选择单据类型" v-model="queryParam.orderType" dictCode="order_type_all" />
            </a-form-item>
          </a-col>

          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item label="供应商代码">
              <j-popup placeholder="请选择供应商代码" v-model="queryParam.suplyCode" code="base_supply_by_code"
                org-fields="supply_no,supply_zh_name" dest-fields="suplyCode,suplyName"
                :field="getPopupField('suplyCode,suplyName')" :multi="true" />
            </a-form-item>
          </a-col>
          <template v-if="toggleSearchStatus">
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item label="供应商名称">
                <a-input placeholder="请输入供应商名称" v-model="queryParam.suplyName"></a-input>
              </a-form-item>
            </a-col>
            <!--            <a-col :xl="6" :lg="7" :md="8" :sm="24">-->
            <!--              <a-form-item label="客户号">-->
            <!--                <a-input placeholder="请输入客户号" v-model="queryParam.cusNo"></a-input>-->
            <!--              </a-form-item>-->
            <!--            </a-col>-->
            <!--            <a-col :xl="6" :lg="7" :md="8" :sm="24">-->
            <!--              <a-form-item label="车牌号">-->
            <!--                <a-input placeholder="请输入车牌号" v-model="queryParam.carNo"></a-input>-->
            <!--              </a-form-item>-->
            <!--            </a-col>-->
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item label="需求部门">
                <j-dict-select-tag placeholder="请选择需求部门" v-model="queryParam.needDept" dictCode="need_dept" />
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item label="出库类型">
                <j-dict-select-tag placeholder="请选择出库类型" v-model="queryParam.outmType" dictCode="out_type" />
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item label="仓库代码">
                <j-dict-select-tag placeholder="请选择仓库代码" v-model="queryParam.whno" dictCode="conf_wh,wh_name,wh_no" />
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item label="物料件号">
                <j-popup placeholder="请选择物料件号" v-model="queryParam.goodsNo" code="base_goods_join_supply"
                  org-fields="goods_no,goods_name,basic_unit,mianjian_type"
                  dest-fields="goodsNo,goodsName,unit,mianjianType"
                  :field="getPopupField('goodsNo,goodsName,unit,mianjianType')" :multi="true" />
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item label="物料名称">
                <a-input placeholder="请输入物料名称" v-model="queryParam.goodsName"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item label="仓位">
                <a-input placeholder="请选择仓位" v-model="queryParam.binNo"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item label="存储类型">
                <a-input placeholder="请输入存储类型" v-model="queryParam.storTypeNo"></a-input>
              </a-form-item>
            </a-col>
            <!--            <a-col :xl="6" :lg="7" :md="8" :sm="24">-->
            <!--              <a-form-item label="盛具码">-->
            <!--                <a-input placeholder="请输入盛具码" v-model="queryParam.stackNo"></a-input>-->
            <!--              </a-form-item>-->
            <!--            </a-col>-->
          </template>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <span style="float: left;overflow: hidden;" class="table-page-search-submitButtons">
              <a-button type="primary" @click="searchQuery" icon="search">查询</a-button>
              <a-button type="primary" @click="searchReset" icon="reload" style="margin-left: 8px">重置</a-button>
              <a @click="handleToggleSearch" style="margin-left: 8px">
                {{ toggleSearchStatus ? '收起' : '展开' }}
                <a-icon :type="toggleSearchStatus ? 'up' : 'down'" />
              </a>
            </span>
          </a-col>
        </a-row>
      </a-form>
    </div>
    <!-- 查询区域-END -->

    <!-- 操作按钮区域 -->
    <div class="table-operator">
      <a-button @click="handleAdd" type="primary" icon="plus">新增</a-button>
      <a-button @click="handleAdd1" type="primary" icon="plus">集配区出库</a-button>
      <a-button type="primary" icon="download" @click="handleExportXls('busi_im_om_log')">导出</a-button>
      <a-upload name="file" :showUploadList="false" :multiple="false" :headers="tokenHeader" :action="importExcelUrl"
        @change="handleImportExcel">
        <a-button type="primary" icon="import">导入</a-button>
      </a-upload>
      <!-- 高级查询区域 -->
      <j-super-query :fieldList="superFieldList" ref="superQueryModal"
        @handleSuperQuery="handleSuperQuery"></j-super-query>
      <a-dropdown v-if="selectedRowKeys.length > 0">
        <a-menu slot="overlay">
          <a-menu-item key="1" @click="batchDel"><a-icon type="delete" />删除</a-menu-item>
        </a-menu>
        <a-button style="margin-left: 8px"> 批量操作 <a-icon type="down" /></a-button>
      </a-dropdown>
    </div>

    <!-- table区域-begin -->
    <div>
      <div class="ant-alert ant-alert-info" style="margin-bottom: 16px;">
        <i class="anticon anticon-info-circle ant-alert-icon"></i> 已选择 <a style="font-weight: 600">{{
    selectedRowKeys.length
  }}</a>项
        <a style="margin-left: 24px" @click="onClearSelected">清空</a>
      </div>

      <e-table headingCode="BusiImOmLogList" ref="table" size="middle" bordered rowKey="id" :columns="columns"
        :dataSource="dataSource" :pagination="ipagination" :loading="loading"
        :rowSelection="{ selectedRowKeys: selectedRowKeys, onChange: onSelectChange }" class="j-table-force-nowrap"
        @change="handleTableChange">

        <template slot="htmlSlot" slot-scope="text">
          <div v-html="text"></div>
        </template>

        <template slot="imgSlot" slot-scope="text">
          <span v-if="!text" style="font-size: 12px;font-style: italic;">无图片</span>
          <img v-else :src="getImgView(text)" height="25px" alt=""
            style="max-width:80px;font-size: 12px;font-style: italic;" />
        </template>

        <template slot="fileSlot" slot-scope="text">
          <span v-if="!text" style="font-size: 12px;font-style: italic;">无文件</span>
          <a-button v-else :ghost="true" type="primary" icon="download" size="small" @click="downloadFile(text)">
            下载
          </a-button>
        </template>

        <span slot="action" slot-scope="text, record">
          <a @click="handleEdit(record)">编辑</a>

          <a-divider type="vertical" />
          <a-dropdown>
            <a class="ant-dropdown-link">更多 <a-icon type="down" /></a>
            <a-menu slot="overlay">
              <a-menu-item>
                <a @click="handleDetail(record)">详情</a>
              </a-menu-item>
              <a-menu-item>
                <a-popconfirm title="确定删除吗?" @confirm="() => handleDelete(record.id)">
                  <a>删除</a>
                </a-popconfirm>
              </a-menu-item>
            </a-menu>
          </a-dropdown>
        </span>

      </e-table>
    </div>

    <busi-im-om-log-modal ref="modalForm" @ok="modalFormOk"></busi-im-om-log-modal>

    <a-modal :visible="showH" title="出库" ok-text="确认" cancel-text="取消" @ok="handelModal" @cancel="cancelModal">
      <a-form-model-item :label="$t('是否只出分装物料')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="isFz">
        <j-dict-select-tag type="radio" v-model="isFz" dictCode="is_select" :placeholder="$t('请选择')" />
      </a-form-model-item>
    </a-modal>
  </a-card>
</template>

<script>

import '@/assets/less/TableExpand.less'
import { mixinDevice } from '@/utils/mixin'
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import BusiImOmLogModal from './modules/BusiImOmLogModal'
import { getAction, postAction, getOperateList } from '@/api/manage'
import OperateGuidance from '@/components/OperateGuidance'
import { loadGuidanceConfig } from '@/config/operateGuidance'
import { filterMultiDictText } from '@/components/dict/JDictSelectUtil'

export default {
  name: 'BusiImOmLogList',
  mixins: [JeecgListMixin, mixinDevice],
  components: {
    
      OperateGuidance,
  },
  data() {
    return {
      // Operation guidance config (initially empty, loaded from backend)
      guidanceConfig: {},
      imgUrl: '',
      description: 'busi_im_om_log管理页面',
      // 表头
      labelCol: {
        xs: { span: 24 },
        sm: { span: 7 }
      },
      wrapperCol: {
        xs: { span: 24 },
        sm: { span: 16 }
      },
      columns: [
        {
          title: '#',
          dataIndex: '',
          key: 'rowIndex',
          width: 60,
          align: "center",
          customRender: function (t, r, index) {
            return parseInt(index) + 1;
          }
        },
        {
          title: '出入库类型',
          align: "center",
          dataIndex: 'stype_dictText'
        },
        // {
        //   title:'单据类型',
        //   align:"center",
        //   dataIndex: 'orderType_dictText'
        // },
        {
          title: '单据编号',
          align: "center",
          dataIndex: 'orderNo'
        },
        {
          title: '供应商代码',
          align: "center",
          dataIndex: 'suplyCode'
        },
        {
          title: '供应商名称',
          align: "center",
          dataIndex: 'suplyName'
        },
        // {
        //   title:'客户编号',
        //   align:"center",
        //   dataIndex: 'cusNo'
        // },
        {
          title: '记录时间',
          align: "center",
          dataIndex: 'dateTime'
        },
        // {
        //   title:'车牌号',
        //   align:"center",
        //   dataIndex: 'carNo'
        // // },
        // {
        //   title:'货物来源',
        //   align:"center",
        //   dataIndex: 'shPlace_dictText'
        // },
        {
          title: '需求部门',
          align: "center",
          dataIndex: 'needDept_dictText'
        },
        {
          title: '出库类型',
          align: "center",
          dataIndex: 'outmType_dictText'
        },
        {
          title: '仓库代码',
          align: "center",
          dataIndex: 'whno_dictText'
        },
        {
          title: '物料件号',
          align: "center",
          dataIndex: 'goodsNo'
        },
        {
          title: '物料名称',
          align: "center",
          dataIndex: 'goodsName'
        },
        {
          title: '计划数量',
          align: "center",
          dataIndex: 'planNum'
        },
        {
          title: '存储类型代码',
          align: "center",
          dataIndex: 'storTypeNo'
        },
        {
          title: '库位编码',
          align: "center",
          dataIndex: 'binNo'
        },
        {
          title: '盛具码',
          align: "center",
          dataIndex: 'stackNo'
        },
        {
          title: '备注',
          align: "center",
          dataIndex: 'remark'
        },
        {
          title: '操作',
          dataIndex: 'action',
          align: "center",
          fixed: "right",

          scopedSlots: { customRender: 'action' }
        }
      ],
      url: {
        list: "/busi/busiImOmLog/list",
        delete: "/busi/busiImOmLog/delete",
        deleteBatch: "/busi/busiImOmLog/deleteBatch",
        exportXlsUrl: "/busi/busiImOmLog/exportXls",
        importExcelUrl: "busi/busiImOmLog/importExcel",

      },
      dictOptions: {},
      superFieldList: [],
      showH: false,
      isFz: '0'
    }
  }  },
  async mounted() {
    // Dynamically load operation guidance config
    this.guidanceConfig = await loadGuidanceConfig('WMS_IM_OM_LOG')
    
    // Keep original image loading logic
    getOperateList('wms/busi/BusiImOmLogList.vue').then((res) => {
      this.imgUrl = res
    })
  },
  created() {
    this.getSuperFieldList();
  },
  computed: {
    importExcelUrl: function () {
      return `${window._CONFIG['domianURL']}/${this.url.importExcelUrl}`;
    },
  },
  methods: {
    initDictConfig() {
    },
    handleAdd1() {
      this.showH = true
    },
    handelModal() {
      getAction('/busi/busiImOmLog/jpck', {
        isFz: this.isFz
      }).then(res => {
        if (res.success) {
          this.cancelModal()
          this.$message.success(res.message)
        } else {
          this.$message.warning(res.message)
        }
      })
    },
    cancelModal() {
      this.isFz = 0
      this.showH = false
    },
    getSuperFieldList() {
      let fieldList = [];
      fieldList.push({ type: 'string', value: 'stype', text: '出入库类型', dictCode: 'stype' })
      fieldList.push({ type: 'string', value: 'orderType', text: '单据类型', dictCode: 'order_type_all' })
      fieldList.push({ type: 'string', value: 'orderNo', text: '单据编号', dictCode: '' })
      fieldList.push({ type: 'popup', value: 'suplyCode', text: '供应商代码', popup: { code: 'base_supply_by_code', field: 'supply_no', orgFields: 'supply_no', destFields: 'suplyCode' } })
      fieldList.push({ type: 'string', value: 'suplyName', text: '供应商名称', dictCode: '' })
      fieldList.push({ type: 'string', value: 'cusNo', text: '客户号', dictCode: '' })
      fieldList.push({ type: 'datetime', value: 'dateTime', text: '记录时间' })
      fieldList.push({ type: 'string', value: 'carNo', text: '车牌号', dictCode: '' })
      fieldList.push({ type: 'string', value: 'shPlace', text: '货物来源', dictCode: 'sh_place' })
      fieldList.push({ type: 'string', value: 'needDept', text: '需求部门', dictCode: 'need_dept' })
      fieldList.push({ type: 'string', value: 'outmType', text: '出库类型', dictCode: 'out_type' })
      fieldList.push({ type: 'string', value: 'whno', text: '仓库代码', dictCode: 'conf_wh,wh_name,wh_no' })
      fieldList.push({ type: 'popup', value: 'goodsNo', text: '物料件号', popup: { code: 'base_goods_join_supply', field: 'goods_no', orgFields: 'goods_no', destFields: 'goodsNo' } })
      fieldList.push({ type: 'string', value: 'goodsName', text: '物料名称', dictCode: '' })
      fieldList.push({ type: 'BigDecimal', value: 'planNum', text: '计划数量', dictCode: '' })
      fieldList.push({ type: 'string', value: 'storTypeNo', text: '存储类型代码', dictCode: '' })
      fieldList.push({ type: 'popup', value: 'binNo', text: '仓位编码', popup: { code: 'base_bin_by_store_type_pop', field: 'bin_no', orgFields: 'bin_no', destFields: 'binNo' } })
      fieldList.push({ type: 'string', value: 'stackNo', text: '盛具编码', dictCode: '' })
      fieldList.push({ type: 'string', value: 'remark', text: '备注', dictCode: '' })
      this.superFieldList = fieldList
    }
  }
}
</script>

<style scoped>
@import '~@assets/less/common.less';
</style>