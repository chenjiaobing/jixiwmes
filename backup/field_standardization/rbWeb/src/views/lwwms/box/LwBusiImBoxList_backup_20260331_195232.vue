<template>
  <a-card class="j-inner-table-wrapper" :bordered="false">
    <OperateGuidance :wfUrl="imgUrl"></OperateGuidance>
    <!-- 查询区域 begin -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline">
        <a-row :gutter="24">
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('箱码')">
              <a-input v-model="queryParam.boxNo" :placeholder="$t('请输入箱码')" />
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('关联箱码')">
              <a-input v-model="queryParam.assboxno" :placeholder="$t('请输入关联箱码')" />
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('物料件号')">
              <a-input v-model="queryParam.goodsNo" :placeholder="$t('请输入物料件号')" />
            </a-form-item>
          </a-col>
          <template v-if="toggleSearchStatus">
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('物料名称')">
                <a-input v-model="queryParam.goodsName" :placeholder="$t('请输入物料名称')" />
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('关联单号')">
                <a-input v-model="queryParam.linkNo" :placeholder="$t('请输入关联单号')" />
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('生产订单号')">
                <a-input v-model="queryParam.procode" :placeholder="$t('请输入生产订单号')" />
              </a-form-item>
            </a-col>
            <!--          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('入库日期')">
              <a-input v-model="queryParam.rkrq" :placeholder="$t('请输入入库日期')" />
            </a-form-item>
          </a-col>-->
            <a-col :xl="9" :lg="14" :md="12" :sm="24">
              <a-form-item :label="$t('创建时间')">
                <j-date :placeholder="$t('请选择开始时间')" class="query-group-cust" dateFormat="YYYY-MM-DD HH:mm:ss"
                  v-model="queryParam.createTime_begin"></j-date>
                <span class="query-group-split-cust"></span>
                <j-date :placeholder="$t('请选择结束时间')" class="query-group-cust" dateFormat="YYYY-MM-DD HH:mm:ss"
                  v-model="queryParam.createTime_end"></j-date>
              </a-form-item>
            </a-col>
            <a-col :xl="3" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('创建人')">
                <a-input v-model="queryParam.createBy" :placeholder="$t('请输入')" />
              </a-form-item>
            </a-col>

            <a-col :xl="9" :lg="14" :md="12" :sm="24">
              <a-form-item :label="$t('入库日期')">
                <j-date :placeholder="$t('请选择开始日期')" class="query-group-cust" dateFormat="YYYY-MM-DD HH:mm:ss"
                  v-model="queryParam.rkrq_begin"></j-date>
                <span class="query-group-split-cust"></span>
                <j-date :placeholder="$t('请选择结束日期')" class="query-group-cust" dateFormat="YYYY-MM-DD HH:mm:ss"
                  v-model="queryParam.rkrq_end"></j-date>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('导入标识')">
                <a-input v-model="queryParam.drbs" :placeholder="$t('请输入导入标识')" />
              </a-form-item>
            </a-col>
            <a-col :xl="3" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('工厂')">
                <a-input v-model="queryParam.werks" :placeholder="$t('请输入工厂')" />
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('库存地点')">
                <a-input v-model="queryParam.lgort" :placeholder="$t('请输入库存地点')" />
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('类型')">
                <a-input v-model="queryParam.type" :placeholder="$t('请输入类型')" />
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('供应商代码')">
                <a-input v-model="queryParam.suplyCode" :placeholder="$t('请输入供应商代码')" />
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('供应商名称')">
                <a-input v-model="queryParam.suplyName" :placeholder="$t('请输入供应商名称')" />
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('批次')">
                <a-input v-model="queryParam.charg" :placeholder="$t('请输入批次')" />
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('bin值')">
                <a-input v-model="queryParam.binv" :placeholder="$t('请输入bin值')" />
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('预留号')">
                <a-input v-model="queryParam.rsnum" :placeholder="$t('请输入预留号')" />
              </a-form-item>
            </a-col>
          </template>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <span class="table-page-search-submitButtons table-operator">
              <a-button type="primary" icon="search" @click="searchQuery">{{ $t('查询') }}</a-button>
              <a-button type="primary" icon="reload" @click="searchReset">{{ $t('重置') }}</a-button>
              <a @click="handleToggleSearch" style="margin-left: 8px">
                <span>{{ toggleSearchStatus ? $t('收起') : $t('展开') }}</span>
                <a-icon :type="toggleSearchStatus ? 'up' : 'down'" />
              </a>
            </span>
          </a-col>
        </a-row>
      </a-form>
    </div>
    <!-- 查询区域 end -->

    <!-- 操作按钮区域 begin -->
    <div class="table-operator">
      <a-button type="primary" icon="download" @click="handleExportXls('箱码')">{{ $t('导出') }}</a-button>
      <!-- <a-upload
        name="file"
        :showUploadList="false"
        :multiple="false"
        :headers="tokenHeader"
        :action="importExcelUrl"
        @change="handleImportExcel"
      >
        <a-button type="primary" v-has="'admin:busiboximport'" icon="import">{{ $t('导入') }}</a-button>
      </a-upload> -->
      <!-- <a-button @click="handlePrint('rk')">批量打印标签</a-button> -->
      <a-button @click="handlePrint('box')">批量打印标签</a-button>




      <a-dropdown v-if="selectedRowKeys.length > 0">
        <a-menu slot="overlay">
          <a-menu-item key="1" v-has="'admin:busiimboxbatchdel'" @click="batchDel">
            <a-icon type="delete" />
            <span>{{ $t('删除') }}</span>
          </a-menu-item>
        </a-menu>
        <a-button>
          <span>{{ $t('批量操作') }}</span>
          <a-icon type="down" />
        </a-button>
      </a-dropdown>
    </div>
    <!-- 操作按钮区域 end -->

    <!-- table区域 begin -->
    <div>
      <a-alert type="info" showIcon style="margin-bottom: 16px">

        <template slot="message">
          <span>{{ $t('已选择') }}</span>
          <a style="font-weight: 600; padding: 0 4px">{{ selectedRowKeys.length }}</a>
          <span>{{ $t('项') }}</span>
          <a style="margin-left: 24px" @click="onClearSelected">{{ $t('清空') }}</a>
        </template>
      </a-alert>

      <e-table ref="table" size="middle" bordered headingCode="LwBusiImBoxList" rowKey="id" class="j-table-force-nowrap"
        :loading="loading" :columns="columns" :dataSource="dataSource" :pagination="ipagination"
        :expandedRowKeys="expandedRowKeys" :rowSelection="{ selectedRowKeys, onChange: onSelectChange }"
        @expand="handleExpand" @change="handleTableChange">

        <template slot="htmlSlot" slot-scope="text">
          <div v-html="text"></div>
        </template>

        <template slot="imgSlot" slot-scope="text">
          <div style="font-size: 12px; font-style: italic">
            <span v-if="!text">{{ $t('无图片') }}</span>
            <img v-else :src="getImgView(text)" alt style="max-width: 80px; height: 25px" />
          </div>
        </template>

        <template slot="fileSlot" slot-scope="text">
          <span v-if="!text" style="font-size: 12px; font-style: italic">{{ $t('无文件') }}</span>
          <a-button v-else ghost type="primary" icon="download" size="small" @click="downloadFile(text)">
            <span>{{ $t('下载') }}</span>
          </a-button>
        </template>

        <template slot="action" slot-scope="text, record">
          <!-- <a @click="handleEdit(record)">{{ $t('编辑') }}</a>
          <a-divider type="vertical" /> -->
          <!-- <a-dropdown>
            <a class="ant-dropdown-link">
              <span>更多 <a-icon type="down"/></span>
            </a>
            <a-menu slot="overlay">
              <a-menu-item>
                <a-popconfirm :title="$t('确定删除吗?')" @confirm="handleDelete(record.id)">
                  <a>{{$t('删除')}}</a>
                </a-popconfirm>
              </a-menu-item>
            </a-menu>
          </a-dropdown>-->
          <!-- <a @click="handleDetail(record)">{{ $t('详情') }}</a>
          <a-divider type="vertical" /> -->
          <a-popconfirm :title="$t('确定删除吗?')" v-has="'admin:busiimboxdelete'" @confirm="() => handleDelete(record.id)">
            <a>{{ $t('删除') }}</a>
          </a-popconfirm>
        </template>
      </e-table>
    </div>
    <!-- table区域 end -->

    <!-- 表单区域 -->
    <!-- <base-goods-modal ref="modalForm" @ok="modalFormOk" /> -->
    <ShippingMark ref="ShippingMark" />
  </a-card>
</template>

<script>
import BaseGoodsModal from './modules/BaseGoodsModal'
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import { filterMultiDictText } from '@/components/dict/JDictSelectUtil'
import '@/assets/less/TableExpand.less'
import { getAction, postAction, getOperateList, deleteAction } from '@/api/manage'
import OperateGuidance from '@/components/OperateGuidance'
import { loadGuidanceConfig } from '@/config/operateGuidance'
import ShippingMark from '@/views/lwwms/box/modules/ShippingMark'
import OperateGuidance from '@/views/wms/lc/OperateGuidance'
import BusiImBoxModal from './modules/BusiImBoxModal'

export default {
  name: 'LwBusiImBoxList',
  mixins: [JeecgListMixin],
  components: {
    ShippingMark, BaseGoodsModal, BusiImB
      OperateGuidance, OperateGuidance
  },
  data() {
    return {
      // Operation guidance config (initially empty, loaded from backend)
      guidanceConfig: {},
      imgUrl: '',
      disableMixinCreated: true,
      isAddPoint: false,
      description: '箱号列表管理页面',
      imgUrl: '',
      routerLinkNo: this.$route.query.linkNo,
      // 表头
      columns: [
        /*        {
                  title: '#',
                  key: 'rowIndex',
                  width: 60,
                  align: 'center',
                  customRender: (t, r, index) => parseInt(index) + 1
                },*/
        {
          title: this.$t('箱码'),
          align: 'center',
          // dataIndex: 'goodsGroupOut_dictText'
          dataIndex: 'boxNo',
        },
        {
          title: this.$t('关联箱码'),
          align: 'center',
          dataIndex: 'assboxno',
        },
        {
          title: this.$t('物料件号'),
          align: 'center',
          dataIndex: 'goodsNo',
        },
        {
          title: this.$t('物料名称'),
          align: 'center',
          dataIndex: 'goodsName',
        },
        {
          title: this.$t('数量'),
          align: 'center',
          dataIndex: 'boxNum',
        },
        {
          title: this.$t('关联单号'),
          align: 'center',
          dataIndex: 'linkNo',
        },
        {
          title: this.$t('单位'),
          align: 'center',
          dataIndex: 'unit',
        },
        {
          title: this.$t('状态'),
          align: 'center',
          dataIndex: 'statusitem',
        },
        {
          title: this.$t('生产批次号'),
          align: 'center',
          dataIndex: 'procharg',
        },
        {
          title: this.$t('批次号'),
          align: 'center',
          dataIndex: 'charg',
        },
        {
          title: this.$t('生产订单号'),
          align: 'center',
          dataIndex: 'procode',
        },
        {
          title: this.$t('类型'),
          align: 'center',
          dataIndex: 'type',
        },
        {
          title: this.$t('工厂'),
          align: 'center',
          dataIndex: 'werks',
        },
        {
          title: this.$t('库存地点'),
          align: 'center',
          dataIndex: 'lgort',
        },
        {
          title: this.$t('bin值'),
          align: 'center',
          dataIndex: 'binv',
        },
        {
          title: this.$t('储位'),
          align: 'center',
          dataIndex: 'binNo',
        },
        {
          title: this.$t('盘点数量'),
          align: 'center',
          dataIndex: 'pdNum',
        },
        {
          title: this.$t('托盘号'),
          align: 'center',
          dataIndex: 'stackNo',
        },
        {
          title: this.$t('库存标识'),
          align: 'center',
          dataIndex: 'attr3',
        },
        {
          title: this.$t('供应商代码'),
          align: 'center',
          dataIndex: 'suplyCode',
        },
        {
          title: this.$t('供应商名称'),
          align: 'center',
          dataIndex: 'suplyName',
        },
        {
          title: this.$t('箱号'),
          align: 'center',
          dataIndex: 'attr1',
        },
        {
          title: this.$t('入库日期'),
          align: 'center',
          dataIndex: 'rkrq'
        },
        {
          title: this.$t('导入标识'),
          align: 'center',
          dataIndex: 'drbs'
        },
        {
          title: this.$t('完成状态'),
          align: 'center',
          dataIndex: 'attr2',
        },
        {
          title: this.$t('创建日期'),
          align: 'center',
          dataIndex: 'createTime'
        },
        {
          title: this.$t('创建人'),
          align: 'center',
          dataIndex: 'createBy_dictText'
        },
        // {
        //   title: this.$t('是否启用批次'),
        //   align: 'center',
        //   dataIndex: 'isBatch_dictText'
        // },
        // {
        //   title: this.$t('是否启用原厂批次'),
        //   align: 'center',
        //   dataIndex: 'isSourceBatch_dictText'
        // },
        {
          title: this.$t('客户编码'),
          align: 'center',
          dataIndex: 'omsCusCode',
        },
        {
          title: this.$t('预留号'),
          align: 'center',
          dataIndex: 'rsnum',
        },
        {
          title: this.$t('序列号'),
          align: 'center',
          dataIndex: 'qrCode',
        },
        {
          title: this.$t('来源仓库或系统'),
          align: 'center',
          dataIndex: 'source',
        },
        {
          title: this.$t('操作'),
          dataIndex: 'action',
          align: 'center',
          fixed: "right",
          // width: 147,
          scopedSlots: { customRender: 'action' },
        },
      ],
      // 字典选项
      dictOptions: {},
      // 展开的行test
      expandedRowKeys: [],
      url: {
        list: '/busi/busiIm/queryBusiImBoxList',
        delete: '/busi/busiIm/deleteBatchBox',
        deleteBatch: '/busi/busiIm/deleteBatchBox',
        exportXlsUrl: '/busi/busiIm/exportXlsbox',
        importExcelUrl: '/busi/busiIm/importExcelbox',
        importExcelMain: '/base/baseGoods/importExcelMain',
        importExcelSup: '/base/baseGoods/importExcelSup',
        importExcelTrans: '/base/baseGoods/importExcelTrans',
      },
      superFieldList: [],
    }
  },
  watch: {
    routerLinkNo: {
      immediate: true,
      deep: true,
      handler(val) {
        if (val) {
          this.queryParam.linkNo = this.$route.query.linkNo
          this.loadData()
        }
      }
    }
  },
  mounted() {
    // if (this.$route.query.linkNo) {
    //   this.queryParam.linkNo = this.$route.query.linkNo
    // }
    // this.loadData()
  }  },
  async mounted() {
    // Dynamically load operation guidance config
    this.guidanceConfig = await loadGuidanceConfig('SRC_VIEWS_LWWMS_BOX_LWBUSIIMBOXLIST')
    
    // Keep original image loading logic
    getOperateList('src\views\lwwms\box\LwBusiImBoxList.vue').then((res) => {
      this.imgUrl = res
    })
  },
  created() {
    this.queryParam.attr5 = 'ybzck'
    this.getSuperFieldList()
    getOperateList('wms/base/BaseGoodsList').then((res) => {
      this.imgUrl = res
    })
  },
  computed: {
    importExcelUrl() {
      return window._CONFIG['domianURL'] + this.url.importExcelUrl
    },
    importExcelMainUrl() {
      return window._CONFIG['domianURL'] + this.url.importExcelMain
    },
    importExcelSupUrl() {
      return window._CONFIG['domianURL'] + this.url.importExcelSup
    },
    importExcelTransUrl() {
      return window._CONFIG['domianURL'] + this.url.importExcelTrans
    },
  },
  methods: {
    handleDelete: function (id) {
      if (!this.url.delete) {
        this.$message.error(this.$t('请设置url.delete属性!'))
        return
      }
      var that = this;
      deleteAction(that.url.delete, { ids: id }).then((res) => {
        if (res.success) {
          that.$message.success(res.message);
          that.loadData();
        } else {
          that.$message.warning(res.message);
        }
      });
    },
    handlePrint(e) {
      if (this.selectedRowKeys.length < 1) {
        this.$message.warning(this.$t('请选择一条记录!'))
        return
      }
      let ids = this.selectedRowKeys.join(',')
      // this.selectionRows.map((item, index) => {
      //   // item.goodsId = item.goodsCode
      //   item.eachBox = item.baseGoodscount
      //   item.goodsCode = item.goodsId
      //   item.proData = item.createTime
      // })
      let data = {
        list: this.selectionRows,
        param: {
          id: ids,
          type: e,
          pageType: 'SHDJ',
        },
      }
      this.$refs.ShippingMark.onShow(data)
    },
    handleExportXls1(type) {
      if (type == '物料资料(主)') {
        this.url.exportXlsUrl = '/base/baseGoods/exportXls'
        this.handleExportXls(type)
      } else if (type == '物料运输数据') {
        this.url.exportXlsUrl = '/base/baseGoods/exportXls1'
        this.handleExportXls(type)
      } else if (type == '全部数据') {
        this.url.exportXlsUrl = '/base/baseGoods/exportXls2'
        this.handleExportXls(type)
      }
    },
    initDictConfig() { },
    handleExpand(expanded, record) {
      this.expandedRowKeys = []
      if (expanded === true) {
        this.expandedRowKeys.push(record.id)
      }
    },
    getSuperFieldList() {
      let fieldList = []
      fieldList.push({ type: 'string', value: 'attr3', text: '备用3', dictCode: '' })
      fieldList.push({ type: 'string', value: 'goodsName', text: '物料名称', dictCode: '' })
      fieldList.push({ type: 'string', value: 'goodsNo', text: '物料件号', dictCode: '' })
      fieldList.push({ type: 'string', value: 'goodsNoOut', text: '物料件号外部', dictCode: '' })
      fieldList.push({ type: 'string', value: 'goodsFold', text: '物料层次', dictCode: '' })
      fieldList.push({ type: 'string', value: 'basicUnit', text: '基本单位', dictCode: '' })
      fieldList.push({ type: 'string', value: 'actDay', text: '有效期（天）', dictCode: '' })
      fieldList.push({ type: 'string', value: 'goodsType', text: '物料分类', dictCode: '' })
      fieldList.push({ type: 'string', value: 'goodsGroup', text: '物料用途', dictCode: '' })
      fieldList.push({ type: 'int', value: 'isActDay', text: '是否启用效期管理', dictCode: 'is_select' })
      fieldList.push({ type: 'int', value: 'isBatch', text: '是否启用批次', dictCode: 'is_select' })
      fieldList.push({ type: 'int', value: 'isSourceBatch', text: '是否启用原厂批次', dictCode: 'is_select' })
      fieldList.push({ type: 'string', value: 'goodsGroupOut', text: '适用车型', dictCode: '' })
      fieldList.push({ type: 'string', value: 'maxStock', text: '库存上限', dictCode: '' })
      fieldList.push({ type: 'string', value: 'minStock', text: '库存下限', dictCode: '' })
      fieldList.push({ type: 'string', value: 'remark', text: '备注', dictCode: '' })
      this.superFieldList = fieldList
    },
  },
}
</script>

<style lang="less" scoped>
@import '~@assets/less/common.less';
</style>