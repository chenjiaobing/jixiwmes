<template>
  <a-card :bordered="false">
    <!-- 查询区域 -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter="searchQuery">
        <a-row :gutter="24">
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('仓库代码')">
              <!-- <j-search-select-tag :placeholder="$t('请选择仓库代码')" v-model="queryParam.warehouseCode" dict="conf_wh,warehouse_code,warehouse_code"/> -->
              <!-- <a-input v-model="queryParam.warehouseCode" :placeholder="$t('请输入仓库代码')"></a-input> -->
              <j-search-select-tag
                v-model="queryParam.warehouseCode"
                dict="conf_wh,wh_name,warehouse_code"
                :placeholder="$t('请选择仓库代码')"
              >
              </j-search-select-tag>
            </a-form-item>
          </a-col>
          <a-col :xl='6' :lg='7' :md='8' :sm='24'>
            <a-form-item :label="$t('存储类型名称')">
              <a-input v-model='queryParam.goodsStorTypeNo' :placeholder="$t('请输入存储类型名称')"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('库位编码')">
              <a-input :placeholder="$t('请输入库位编码')" v-model="queryParam.binNo"></a-input>
            </a-form-item>
          </a-col>
          <!-- <a-col :xl='6' :lg='7' :md='8' :sm='24'>
            <a-form-item :label="$t('库位是否停用')">
              <j-multi-select-tag
                v-model='queryParam.stopUsing'
                dictCode='is_select'
                :placeholder="$t('请选择')"
              >
              </j-multi-select-tag>
            </a-form-item>
          </a-col> -->
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('库位条码')">
              <a-input :placeholder="$t('请输入库位条码')" v-model="queryParam.binBarCode"></a-input>
            </a-form-item>
          </a-col>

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
      <a-button @click="handleAdd" type="primary" icon="plus">{{ $t('新增') }}</a-button>
      <a-button @click="handlePrint('1')">{{ $t('库位码打印') }}</a-button>
      <a-button @click="handlePrint('2')">{{ $t('打印') }}</a-button>
      <a-button type="primary" icon="download" @click="handleExportXls('仓位定义')">{{ $t('导出') }}</a-button>
      <a-upload
        name="file"
        :showUploadList="false"
        :multiple="false"
        :headers="tokenHeader"
        :action="importExcelUrl"
        @change="handleImportExcel"
      >
        <a-button type="primary" icon="import">{{ $t('导入') }}</a-button>
      </a-upload>
      <!-- 高级查询区域 -->
      <j-super-query
        :fieldList="superFieldList"
        ref="superQueryModal"
        @handleSuperQuery="handleSuperQuery"
      ></j-super-query>
      <a-dropdown v-if="selectedRowKeys.length > 0">
        <template v-slot:overlay>
<a-menu >
          <a-menu-item key="1" @click="batchDel">
            <a-icon type="delete" />
            {{ $t('删除') }}
          </a-menu-item>
        </a-menu>
</template>
        <a-button style="margin-left: 8px">
          {{ $t('批量操作') }}
          <a-icon type="down" />
        </a-button>
      </a-dropdown>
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
        headingCode="BaseBinList"
        ref="table"
        size="middle"
        bordered
        rowKey="id"
        :columns="columns"
        :dataSource="dataSource"
        :pagination="ipagination"
        :loading="loading"
        :rowSelection="{ selectedRowKeys: selectedRowKeys, onChange: onSelectChange }"
        class="j-table-force-nowrap"
        @change="handleTableChange"
      >
        <template v-slot:htmlSlot="text" >
          <div v-html="text"></div>
        </template>
        <template v-slot:imgSlot="text" >
          <span v-if="!text" style="font-size: 12px; font-style: italic">{{ $t('无图片') }}</span>
          <img
            v-else
            :src="getImgView(text)"
            height="25px"
            alt
            style="max-width: 80px; font-size: 12px; font-style: italic"
          />
        </template>
        <template v-slot:fileSlot="text" >
          <span v-if="!text" style="font-size: 12px; font-style: italic">{{ $t('无文件') }}</span>
          <a-button v-else
:ghost="true"
type="primary"
icon="download"
size="small"
@click="downloadFile(text)"
            >{{ $t('下载') }}
          </a-button>
        </template>

        <template v-slot:action="text, record">
<span  >
          <a @click="handleEdit(record)">{{ $t('编辑') }}</a>

          <a-divider type="vertical" />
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
          </a-dropdown>-->
          <a @click="handleDetail(record)">{{ $t('详情') }}</a>
          <a-divider type="vertical" />
          <a-popconfirm :title="$t('确定删除吗?')" @confirm="() => handleDelete(record.id)">
            <a>{{ $t('删除') }}</a>
          </a-popconfirm>
        </span>
</template>
      </e-table>
    </div>

    <base-bin-modal ref="modalForm" @ok="modalFormOk"></base-bin-modal>
    <BaseBinListMark ref="BaseBinListMark" />
  </a-card>
</template>

<script>
import '@/assets/less/TableExpand.less'
import { mixinDevice } from '@/utils/mixin'
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import BaseBinModal from './modules/BaseBinModal'
import BaseBinListMark from '@/views/wms/base/modules/BaseBinListMark'
import { filterMultiDictText } from '@/components/dict/JDictSelectUtil'

export default {
  name: 'BaseBinList',
  mixins: [JeecgListMixin, mixinDevice],
  components: {
    BaseBinModal,
    BaseBinListMark,
  },
  data() {
    return {
      description: '仓位定义管理页面',
      // 表头
      columns: [
        // {
        //   title: '#',
        //   dataIndex: '',
        //   key:'rowIndex',
        //   width:60,
        //   align:"center",
        //   customRender:function (t,r,index) {
        //     return parseInt(index)+1;
        //   }
        // },
        {
          title: this.$t('仓库代码'),
          align: 'center',
          dataIndex: 'warehouseCode_dictText',
        },
        {
          title: this.$t('仓库名称'),
          align: 'center',
          dataIndex: 'whName',
        },
        {
          title: this.$t('存储类型名称'),
          align: 'center',
          dataIndex: 'goodsStorTypeNo_dictText',
        },
        {
          title: this.$t('库位编码'),
          align: 'center',
          dataIndex: 'binNo',
        },
        {
          title: this.$t('库位条码'),
          align: 'center',
          dataIndex: 'binBarCode',
        },

        {
          title: this.$t('最大重量'),
          align: 'center',
          dataIndex: 'maxWeight',
        },
        {
          title: this.$t('最大托盘数'),
          align: 'center',
          dataIndex: 'maxTray',
        },
        {
          title: this.$t('长(cm)'),
          align: 'center',
          dataIndex: 'longs',
        },
        {
          title: this.$t('宽(cm)'),
          align: 'center',
          dataIndex: 'widths',
        },
        {
          title: this.$t('高(cm)'),
          align: 'center',
          dataIndex: 'heighs',
        },
        {
          title: this.$t('最大体积'),
          align: 'center',
          dataIndex: 'maxVolume',
        },
        {
          title: this.$t('停用'),
          align: 'center',
          dataIndex: 'stopUsing',
        },
        {
          title: this.$t('动线'),
          align: 'center',
          dataIndex: 'moveLine',
        },
        {
          title: this.$t('电子标签ID'),
          align: 'center',
          dataIndex: 'rfid',
        },
        {
          title: this.$t('最小批量'),
          align: 'center',
          dataIndex: 'minBatch',
        },
        {
          title: this.$t('最大批量'),
          align: 'center',
          dataIndex: 'maxBatch',
        },
        {
          title: this.$t('入库口'),
          align: 'center',
          dataIndex: 'grEntrance',
        },
        {
          title: this.$t('出库口'),
          align: 'center',
          dataIndex: 'giExit',
        },
        {
          title: this.$t('仓位组别'),
          align: 'center',
          dataIndex: 'binGroup',
        },
        {
          title: this.$t('X坐标'),
          align: 'center',
          dataIndex: 'axisX',
        },
        {
          title: this.$t('Y坐标'),
          align: 'center',
          dataIndex: 'axisY',
        },
        {
          title: this.$t('Z坐标'),
          align: 'center',
          dataIndex: 'axisZ',
        },
        // {
        //   title: this.$t('定位id'),
        //   align: 'center',
        //   dataIndex: 'gpsId',
        // },
        // {
        //   title: this.$t('X0坐标'),
        //   align: 'center',
        //   dataIndex: 'axisX0',
        // },
        // {
        //   title: this.$t('Y0坐标'),
        //   align: 'center',
        //   dataIndex: 'axisY0',
        // },
        // {
        //   title: this.$t('Z0坐标'),
        //   align: 'center',
        //   dataIndex: 'axisZ0',
        // },
        // {
        //   title: this.$t('X1坐标'),
        //   align: 'center',
        //   dataIndex: 'axisX1',
        // },
        // {
        //   title: this.$t('Y1坐标'),
        //   align: 'center',
        //   dataIndex: 'axisY1',
        // },
        // {
        //   title: this.$t('Z1坐标'),
        //   align: 'center',
        //   dataIndex: 'axisZ1',
        // },
        {
          title: this.$t('操作'),
          dataIndex: 'action',
          align: 'center',
          fixed: 'right',
          scopedSlots: { customRender: 'action' },
        },
      ],
      url: {
        list: '/base/baseBin/list',
        delete: '/base/baseBin/delete',
        deleteBatch: '/base/baseBin/deleteBatch',
        exportXlsUrl: '/base/baseBin/exportXls',
        importExcelUrl: 'base/baseBin/importExcel',
      },
      dictOptions: {},
      superFieldList: [],
    }
  },
  created() {
    this.getSuperFieldList()
  },
  computed: {
    importExcelUrl: function () {
      return `${window._CONFIG['domianURL']}/${this.url.importExcelUrl}`
    },
  },
  methods: {
    handlePrint(e) {
      if (this.selectedRowKeys.length < 1) {
        this.$message.warning(this.$t('请选择一条记录!'))
        return
      }
      let ids = this.selectedRowKeys.join(',')
      this.selectionRows.map((item, index) => {
        // item.goodsId = item.goodsCode
        item.eachBox = item.baseGoodscount
        item.goodsCode = item.goodsId
        item.proData = item.createTime
      })
      let data = {
        list: this.selectionRows,
        type: e,
        // param: {
        //   id: ids,
        //   type: e,
        //   pageType: 'SHDJ',
        // },
      }
      this.$refs.BaseBinListMark.onShow(data)
    },
    initDictConfig() {},
    getSuperFieldList() {
      let fieldList = []
      fieldList.push({
        type: 'sel_search',
        value: 'warehouseCode',
        text: '仓库代码',
        dictTable: 'conf_wh',
        dictText: 'warehouse_code',
        dictCode: 'warehouse_code',
      })
      fieldList.push({
        type: 'sel_search',
        value: 'goodsStorTypeNo',
        text: '存储类型代码',
        dictTable: 'conf_stor_type',
        dictText: 'stor_type_no',
        dictCode: 'stor_type_no',
      })
      fieldList.push({ type: 'string', value: 'binNo', text: '库位编码', dictCode: '' })
      fieldList.push({ type: 'string', value: 'binBarCode', text: '库位条码', dictCode: '' })
      fieldList.push({ type: 'string', value: 'binType', text: '库位类型', dictCode: '' })
      fieldList.push({ type: 'string', value: 'binAttr', text: '库位属性', dictCode: '' })
      fieldList.push({ type: 'string', value: 'prodAttr', text: '产品属性', dictCode: '' })
      fieldList.push({ type: 'string', value: 'maxWeight', text: '最大重量', dictCode: '' })
      fieldList.push({ type: 'string', value: 'maxTray', text: '最大托盘数', dictCode: '' })
      fieldList.push({ type: 'BigDecimal', value: 'longs', text: '长(cm)', dictCode: '' })
      fieldList.push({ type: 'BigDecimal', value: 'widths', text: '宽(cm)', dictCode: '' })
      fieldList.push({ type: 'BigDecimal', value: 'heighs', text: '高(cm)', dictCode: '' })
      fieldList.push({ type: 'string', value: 'maxVolume', text: '最大体积', dictCode: '' })
      fieldList.push({ type: 'int', value: 'stopUsing', text: '停用', dictCode: '' })
      fieldList.push({ type: 'string', value: 'moveLine', text: '动线', dictCode: '' })
      fieldList.push({ type: 'string', value: 'rfid', text: '电子标签ID', dictCode: '' })
      fieldList.push({ type: 'string', value: 'minBatch', text: '最小批量', dictCode: '' })
      fieldList.push({ type: 'string', value: 'maxBatch', text: '最大批量', dictCode: '' })
      fieldList.push({ type: 'string', value: 'grEntrance', text: '入库口', dictCode: '' })
      fieldList.push({ type: 'string', value: 'giExit', text: '出库口', dictCode: '' })
      fieldList.push({ type: 'string', value: 'binGroup', text: '仓位组别', dictCode: '' })
      fieldList.push({ type: 'string', value: 'axisX', text: 'X坐标', dictCode: '' })
      fieldList.push({ type: 'string', value: 'axisY', text: 'Y坐标', dictCode: '' })
      fieldList.push({ type: 'string', value: 'axisZ', text: 'Z坐标', dictCode: '' })
      // fieldList.push({ type: 'string', value: 'gpsId', text: '定位id', dictCode: '' })
      // fieldList.push({ type: 'string', value: 'axisX0', text: 'X0坐标', dictCode: '' })
      // fieldList.push({ type: 'string', value: 'axisY0', text: 'Y0坐标', dictCode: '' })
      // fieldList.push({ type: 'string', value: 'axisZ0', text: 'Z0坐标', dictCode: '' })
      // fieldList.push({ type: 'string', value: 'axisX1', text: 'X1坐标', dictCode: '' })
      // fieldList.push({ type: 'string', value: 'axisY1', text: 'Y1坐标', dictCode: '' })
      // fieldList.push({ type: 'string', value: 'axisZ1', text: 'Z1坐标', dictCode: '' })
      this.superFieldList = fieldList
    },
  },
}
</script>
<style scoped>
@import '~@assets/less/common.less';
</style>
