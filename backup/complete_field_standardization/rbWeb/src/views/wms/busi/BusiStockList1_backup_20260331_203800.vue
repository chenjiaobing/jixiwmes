<template>
  <a-card :bordered="false">
    <OperateGuidance :wfUrl="imgUrl"></OperateGuidance>
    <!-- 查询区域 -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter.native="searchQuery">
        <a-row :gutter="24">
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('载具码')">
              <a-input :placeholder="$t('请输入载具码')" v-model="queryParam.stackNo"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('物料编码')">
              <a-input :placeholder="$t('请输入物料件号')" v-model="queryParam.materialCode"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('物料名称')">
              <a-input :placeholder="$t('请输入物料名称')" v-model="queryParam.materialName"></a-input>
            </a-form-item>
          </a-col>
          <template v-if="toggleSearchStatus">
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('供应商代码')">
                <a-input :placeholder="$t('请输入供应商代码')" v-model="queryParam.supplierCode"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('供应商名称')">
                <a-input :placeholder="$t('请输入供应商名称')" v-model="queryParam.supplierName"></a-input>
              </a-form-item>
            </a-col>
            <!--  <a-col :xl='6' :lg='7' :md='8' :sm='24'>
              <a-form-item :label="$t('存储区名称')">
                <j-dict-select-tag
                  type='list'
                  v-model='queryParam.storageType'
                  dictCode='stack_type'
                  :placeholder="$t('请选择')"
                />
                <j-multi-select-tag
                  v-model='queryParam.storTypeNo'
                  dictCode='storTypeName'
                  :placeholder="$t('请选择')"
                >
                </j-multi-select-tag>
              </a-form-item>
            </a-col>-->
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('库存类型')">
                <!-- <j-dict-select-tag
                  type='list'
                  v-model='queryParam.storageType'
                  dictCode='stack_type'
                  :placeholder="$t('请选择')"
                /> -->
                <j-multi-select-tag
                  v-model="queryParam.storageType"
                  dictCode="stack_type"
                  :placeholder="$t('请选择库存类型')"
                >
                </j-multi-select-tag>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('冻结状态')">
                <j-dict-select-tag
                  type="list"
                  v-model="queryParam.freezeStatus"
                  dictCode="freeze_status"
                  :placeholder="$t('请选择冻结状态')"
                />
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('库位编码')">
                <a-input :placeholder="$t('请输入库位编码')" v-model="queryParam.storageCode"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-model-item :label="$t('仓库代码')" :labelCol="labelCol" :wrapperCol="wrapperCol">
                <j-search-select-tag v-model="queryParam.whNo" dict="conf_wh,wh_name,warehouseCode" :placeholder="$t('请选择仓库代码')" />
              </a-form-model-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('生产批次')">
                <a-input :placeholder="$t('请输入生产批次')" v-model="queryParam.produceBatchNo"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('不展示在途库存')">
                <a-checkbox @change="onChange"></a-checkbox>
              </a-form-item>
            </a-col>
          </template>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <span style="float: left; overflow: hidden" class="table-page-search-submitButtons">
              <a-button type="primary" @click="searchQuery" icon="search">{{ $t('查询') }}</a-button>
              <a-button type="primary" @click="searchReset" icon="reload" style="margin-left: 8px">{{
                  $t('重置')
                }}</a-button>
              <a @click="handleToggleSearch" style="margin-left: 8px">
                {{ toggleSearchStatus ? $t('收起') : $t('展开') }}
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
      <a-button type="primary" icon="download" @click="handleExportXls('实时库存表')">{{ $t('导出') }}</a-button>
      <!--      <a-button type='primary' icon='download' @click='exportOmExcel'>{{ $t('导出补货') }}</a-button>-->
      <a-upload
        name="file"
        :showUploadList="false"
        :multiple="false"
        :headers="tokenHeader"
        :action="importExcelUrl"
        @change="handleImportExcel"
      >
        <a-button type="primary" v-has="'admin:sskcdr'" icon="import">{{ $t('导入实时库存') }}</a-button>
      </a-upload>
      <!--      <a-button v-has="'admin:pldybq'" @click="handlePrint('rk')">批量打印标签</a-button>-->
      <a-button v-has="'admin:hl'" @click="printBusiStock()">{{ $t('打印盘点清单') }}</a-button>
    </div>

    <!-- table区域-begin -->
    <div>
      <div class="ant-alert ant-alert-info" style="margin-bottom: 16px">
        <i class="anticon anticon-info-circle ant-alert-icon"></i> {{ $t('已选择') }}
        <a style="font-weight: 600">{{ selectedRowKeys.length }}</a
        >{{ $t('项') }}
        <a style="margin-left: 24px" @click="onClearSelected">{{ $t('清空') }}</a>
      </div>

      <e-table
        headingCode="BusiStockList1"
        ref="table"
        size="middle"
        bordered
        rowKey="index"
        :columns="columns"
        :dataSource="dataSource"
        :pagination="false"
        :loading="loading"
        class="j-table-force-nowrap"
        @change="handleTableChange"
        :rowSelection="{ fixed: true, selectedRowKeys, onChange: onSelectChange }"
        @setChange="handleSetChange"
      >
        <template slot="htmlSlot" slot-scope="text">
          <div v-html="text"></div>
        </template>
        <template slot="imgSlot" slot-scope="text">
          <span v-if="!text" style="font-size: 12px; font-style: italic">{{ $t('无图片') }}</span>
          <img
            v-else
            :src="getImgView(text)"
            height="25px"
            alt=""
            style="max-width: 80px; font-size: 12px; font-style: italic"
          />
        </template>
        <template slot="fileSlot" slot-scope="text">
          <span v-if="!text" style="font-size: 12px; font-style: italic">{{ $t('无文件') }}</span>
          <a-button
            v-else
            :ghost="true"
            type="primary"
            icon="download"
            size="small"
            @click="downloadFile(text)"
            v-has="'admin:sskcDwLoad'"
          >
            {{ $t('下载') }}
          </a-button>
        </template>

        <span slot="action" slot-scope="text, record" v-show="record.id != '合计'">
          <a @click="handleEdit(record, '调账')" v-has="'admin:sskcTz'">{{ $t('调账') }}</a>
          <a-divider type="vertical" v-has="'admin:sskcTz'" />
          <a @click="handleEdit(record, '库存修改')" v-has="'admin:sskcXg'">{{ $t('库存修改') }}</a>
          <a-divider type="vertical" v-has="'admin:sskcXg'" />

          <a @click="SXBusiStockSNClick(record)" v-has="'admin:sxxlhkc'">{{ $t('序列号') }}</a>
          <a-divider type="vertical" v-has="'admin:sxxlhkc'" />
          <!--

          <a-divider type="vertical" v-has="'admin:sskcTz'"/> -->
          <!-- <a-dropdown>
            <a class="ant-dropdown-link">更多 <a-icon type="down" /></a>
            <a-menu slot="overlay">
              <a-menu-item>
                <a @click="handleDetail(record)">{{$t('详情')}}</a>
              </a-menu-item>
              <a-menu-item>
                <a-popconfirm :title="$t('确定删除吗?')" @confirm="() => handleDelete(record.id)">
                  <a>{{$t('删除')}}</a>
                </a-popconfirm>
              </a-menu-item>
            </a-menu>
          </a-dropdown> -->
          <a @click="handleDetail(record)">{{ $t('详情') }}</a>
          <!-- <a-divider type="vertical" />
            <a-popconfirm :title="$t('确定删除吗?')" @confirm="() => handleDelete(record.id)">
             <a>{{$t('删除')}}</a>
          </a-popconfirm> -->
        </span>
      </e-table>
      <Pagination
        v-model="ipagination.current"
        :total="ipagination.total"
        show-size-changer
        :page-size="ipagination.pageSize"
        @onShowSizeChange="onShowSizeChange"
        :pageSizeOptions="ipagination.pageSizeOptions"
      ></Pagination>
    </div>
    <ShippingMark ref="ShippingMark" />
    <busi-stock-modal ref="modalForm" @ok="modalFormOk"></busi-stock-modal>
    <print-busi-stock-list ref="printModal" />
    <SXBusiStockSN ref="SXBusiStockSN" />
  </a-card>
</template>

<script>
import '@/assets/less/TableExpand.less'
import { mixinDevice } from '@/utils/mixin'
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import BusiStockModal from './modules/BusiStockModal'
import { getAction, postAction, getOperateList, downFile } from '@/api/manage'
import OperateGuidance from '@/components/OperateGuidance'
import { loadGuidanceConfig } from '@/config/operateGuidance'
import OperateGuidance from '@/views/wms/lc/OperateGuidance'
import ShippingMark from '@/views/lwwms/box/modules/ShippingMark'
import PrintBusiStockList from '@views/wms/busi/modules/PrintBusiStockList.vue'
import SXBusiStockSN from '@views/wms/busi/modules/SXBusiStockSN.vue'
import Pagination from '@/components/page/Pagination.vue'

export default {
  name: 'BusiStockList1',
  mixins: [JeecgListMixin, mixinDevice],
  components: {
    ShippingMark,
    
      OperateGuidance,
    OperateGuidance,
    PrintBusiStockList,
    SXBusiStockSN,
    Pagination,
  },
  data() {
    return {
      // Operation guidance config (initially empty, loaded from backend)
      guidanceConfig: {},
      imgUrl: '',
      /* 分页参数 */
      ipagination: {
        current: 1,
        pageSize: 10,
        pageSizeOptions: ['10', '30', '50', '100'],
        showTotal: (total, range) => {
          return range[0] + '-' + range[1] + this.$t(' 共 ') + total + this.$t(' 条')
        },
        showQuickJumper: true,
        showSizeChanger: true,
        total: 0,
      },
      initPageSize: 10,
      disableMixinCreated: true,
      description: '实时库存',
      isAddPoint: false,
      imgUrl: '',
      /* 排序参数 */
      isorter: {
        column: 'imBatchNo',
        order: 'asc',
      },
      // 表头
      columns: [
        // {
        //   title: '#',
        //   dataIndex: 'rowIndex',
        //   key:'rowIndex',
        //   width:60,
        //   align:"center",
        //   customRender:function (t,r,index) {
        //     return t?t:parseInt(index)+1;
        //   }
        // },
        {
          title: this.$t('操作'),
          dataIndex: 'action',
          align: 'center',
          fixed: 'left',
          scopedSlots: { customRender: 'action' },
        },
        {
          title: this.$t('仓库'),
          align: 'center',
          dataIndex: 'whNo',
        },
        {
          title: this.$t('供应商代码'),
          align: 'center',
          dataIndex: 'supplierCode',
        },
        {
          title: this.$t('供应商名称'),
          align: 'center',
          dataIndex: 'supplierName',
        },
        {
          title: this.$t('物料编码'),
          align: 'center',
          dataIndex: 'materialCode',
        },
        // {
        //   title: this.$t('物料条码'),
        //   align: 'center',
        //   dataIndex: 'barCode'
        // },
        {
          title: this.$t('物料名称'),
          align: 'center',
          dataIndex: 'materialName',
        },
        {
          title: this.$t('库存数量'),
          align: 'center',
          dataIndex: 'stockNum',
        },
        {
          title: this.$t('库位编码'),
          align: 'center',
          dataIndex: 'storageCode',
        },
        {
          title: '当前占用区域',
          align: 'center',
          dataIndex: 'storTypeName',
        },
        {
          title: this.$t('库存类型'),
          align: 'center',
          dataIndex: 'useType_dictText',
        },
        // {
        //   title: this.$t('binv'),
        //   align: 'center',
        //   dataIndex: 'binv'
        // },
        {
          title: this.$t('生产日期'),
          align: 'center',
          dataIndex: 'imBatchNo',
        },
        {
          title: this.$t('入库日期'),
          align: 'center',
          dataIndex: 'imDate',
        },
        {
          title: this.$t('生产批次'),
          align: 'center',
          dataIndex: 'produceBatchNo',
        },
        {
          title: this.$t('载具码'),
          align: 'center',
          dataIndex: 'stackNo',
        },
        // {
        //   title: this.$t('可用数量'),
        //   align: 'center',
        //   dataIndex: 'useableNum'
        // },
        // {
        //   title: this.$t('单位'),
        //   align: 'center',
        //   dataIndex: 'unit'
        // },
        // {
        //   title: '可用类型',
        //   align: "center",
        //   dataIndex: 'im_goods_type'
        // },
        {
          title: '可用类型',
          align: "center",
          dataIndex: 'storageType_dictText'
        },
        {
          title: this.$t('冻结状态'),
          align: 'center',
          dataIndex: 'freezeStatus_dictText',
        },
        // {
        //     title: this.$t('存储类型'),
        //     align: 'center',
        //     dataIndex: 'storTypeNo'
        // },
        // {
        //   title: this.$t('收货单号'),
        //   align: 'center',
        //   dataIndex: 'imNo'
        // },
        {
          title: this.$t('库存唯一编号'),
          align: 'center',
          dataIndex: 'uniqueNo',
        },

      ],
      url: {
        list: '/busi/busiStock/getStockWvListPage',
        delete: '/busi/busiStock/delete',
        deleteBatch: '/busi/busiStock/deleteBatch',
        exportXlsUrl: '/busi/busiStock/exportXls1',
        exportOmExcel: '/busi/busiStock/exportOmExcel',
        importExcelUrl: 'busi/busiStock/importExcel',
      },
      dictOptions: {},
      superFieldList: [],
    }
  }  },
  async mounted() {
    // Dynamically load operation guidance config
    this.guidanceConfig = await loadGuidanceConfig('WMS_STOCK_LIST_1')
    
    // Keep original image loading logic
    getOperateList('wms/busi/BusiStockList1.vue').then((res) => {
      this.imgUrl = res
    })
  },
  created() {
    this.getSuperFieldList()
    getOperateList('wms/busi/BusiStockList').then((res) => {
      console.log(res, 'aoaoaoaoao')
      this.imgUrl = res
    })
  },
  computed: {
    importExcelUrl: function () {
      return `${window._CONFIG['domianURL']}/${this.url.importExcelUrl}`
    },
  },
  methods: {
    exportOmExcel: function () {
      var params = this.getQueryParams() //查询条件
      downFile(this.url.exportOmExcel, params).then((data) => {
        if (!data) {
          this.$message.warning(this.$t('文件下载失败'))
          return
        }
        if (typeof window.navigator.msSaveBlob !== 'undefined') {
          window.navigator.msSaveBlob(new Blob([data], { type: 'application/vnd.ms-excel' }), fileName + '.xls')
        } else {
          let url = window.URL.createObjectURL(new Blob([data], { type: 'application/vnd.ms-excel' }))
          let link = document.createElement('a')
          link.style.display = 'none'
          link.href = url
          link.setAttribute('download', '补货' + '.xls')
          document.body.appendChild(link)
          link.click()
          document.body.removeChild(link) //下载完成移除元素
          window.URL.revokeObjectURL(url) //释放掉blob对象
        }
      })
    },
    // 分页改变时调用组件里的方法
    onShowSizeChange(current, pageSize) {
      this.ipagination.current = current
      this.ipagination.pageSize = pageSize
      //调整每页请求数值
      this.initPageSize = this.ipagination.pageSize
      this.loadData()
    },
    dataHandling() {
      //动态新增每页条数
      this.ipagination.pageSize = this.initPageSize + 1
      let stockNum = 0
      this.dataSource.map((item, index) => {
        stockNum = Number(stockNum) + Number(item.stockNum)
      })
      let obj = { stockNum, id: '合计' }
      this.dataSource.push(obj)
    },
    loadData(arg) {
      if (!this.url.list) {
        this.$message.error(this.$t('请设置url.list属性!'))
        return
      }
      //设置请求的条数为初始值
      this.ipagination.pageSize = this.initPageSize
      //加载数据 若传入参数1则加载第一页的内容
      if (arg === 1) {
        this.ipagination.current = 1
      }
      var params = this.getQueryParams() //查询条件
      this.loading = true
      getAction(this.url.list, params).then((res) => {
        if (res.success) {
          //update-begin---author:FUAO    Date:20230318  for：适配不分页的数据列表------------
          this.dataSource = res.result.records || res.result
          this.dataHandling()
          if (res.result.total) {
            this.ipagination.total = res.result.total
          }
          //update-end---author:FUAO    Date:20230318  for：适配不分页的数据列表------------
        }
        if (res.code === 510) {
          this.$message.warning(res.message)
        }
        this.loading = false
      })
    },
    SXBusiStockSNClick(e) {
      this.$refs.SXBusiStockSN.show(e)
    },
    printBusiStock() {
      var params = this.getQueryParams() //查询条件
      getAction(this.url.list, params).then((res) => {
        if (res.success) {
          let datas = res.result.records || res.result
          console.log('盘点库存清单：' + datas)
          this.$refs.printModal.show(datas)
        }
      })
    },
    onChange(e) {
      this.queryParam.isNoZt = e.target.checked ? '1' : '0'
    },
    initDictConfig() {},
    getSuperFieldList() {
      let fieldList = []
      fieldList.push({ type: 'string', value: 'materialCode', text: '物料编码', dictCode: '' })
      fieldList.push({ type: 'string', value: 'materialName', text: '物料名称', dictCode: '' })
      // fieldList.push({ type: 'int', value: 'isXuni', text: '是否虚拟件', dictCode: '' })
      fieldList.push({ type: 'string', value: 'storageType', text: '库存类型', dictCode: '' })
      fieldList.push({ type: 'string', value: 'storageCode', text: '库位编码', dictCode: '' })
      fieldList.push({ type: 'BigDecimal', value: 'stockNum', text: '库存数量', dictCode: '' })
      // fieldList.push({ type: 'BigDecimal', value: 'useableNum', text: '可用数量', dictCode: '' })
      fieldList.push({ type: 'string', value: 'unit', text: '单位', dictCode: '' })
      fieldList.push({ type: 'string', value: 'freezeStatus', text: '冻结状态', dictCode: '' })
      fieldList.push({ type: 'string', value: 'useType', text: '可用类型', dictCode: '' })
      fieldList.push({ type: 'string', value: 'produceBatchNo', text: '生产批次', dictCode: '' })
      fieldList.push({ type: 'string', value: 'stackNo', text: '载具码', dictCode: '' })
      this.superFieldList = fieldList
    },
    handlePrint(e) {
      if (this.selectedRowKeys.length < 1) {
        this.$message.warning(this.$t('请选择一条记录!'))
        return
      }
      // let ids = this.selectedRows.join(',')
      // this.selectionRows.map((item, index) => {
      //   // item.goodsId = item.goodsCode
      //   item.eachBox = item.baseGoodscount
      //   item.goodsCode = item.goodsId
      //   item.proData = item.createTime
      // })
      let stackNolist = []
      this.selectionRows.forEach((item) => {
        stackNolist.push(item.stackNo)
      })

      // let rows;
      // for (let i = 0; i < this.selectionRows.length; i++) {
      //     rows.push(this.selectionRows[i].stackNo)
      // }
      let data = {
        list: this.selectionRows,
        param: {
          id: stackNolist.join(','),
          type: e,
          pageType: 'KCBQ',
        },
      }
      this.$refs.ShippingMark.onShow(data)
      // this.$refs.BaseBinListMark.onShow(data)
    },
    handleEdit: function (record, type) {
      record.freezeStatus = null
      this.$refs.modalForm.edit(record)
      this.$refs.modalForm.title = this.$t(type)
      this.$refs.modalForm.disableSubmit1 = false
      if (type == '调账') {
        this.$refs.modalForm.disableSubmit = true
        this.$refs.modalForm.status = 1
      } else {
        this.$refs.modalForm.disableSubmit = false
        this.$refs.modalForm.status = 3
      }
    },
    handleDetail: function (record) {
      record.freezeStatus = null
      this.$refs.modalForm.edit(record)
      this.$refs.modalForm.title = this.$t('详情')
      this.$refs.modalForm.disableSubmit = true
      this.$refs.modalForm.disableSubmit1 = true
      this.$refs.modalForm.status = 2
    },
  },
}
</script>
<style scoped>
@import '@assets/less/common.less';
</style>
