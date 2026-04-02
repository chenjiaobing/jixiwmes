<template>
  <a-card :bordered="false">
    <!-- 查询区域 -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter.native="searchQuery">
        <a-row :gutter="24">
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('物料名称')">
              <a-input :placeholder="$t('请输入')" v-model="queryParam.omsGoodsName"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('物料编码')">
              <a-input :placeholder="$t('请输入')" v-model="queryParam.omsGoodsCode"></a-input>
            </a-form-item>
          </a-col>
          <template v-if="toggleSearchStatus">
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('客户编码')">
                <a-input :placeholder="$t('请输入')" v-model="queryParam.omsCusCode"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('供应商名称')">
                <a-input :placeholder="$t('请输入')" v-model="queryParam.omsCusName"></a-input>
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
                {{ toggleSearchStatus ? this.$t('收起') : this.$t('展开') }}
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
      <a-button type="primary" icon="download" @click="handleExportXls('oms_goods')">{{ $t('导出') }}</a-button>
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
        <a-menu slot="overlay">
          <a-menu-item key="1" @click="batchDel"><a-icon type="delete" />{{ $t('删除') }}</a-menu-item>
        </a-menu>
        <a-button style="margin-left: 8px"> {{ $t('批量操作') }} <a-icon type="down" /></a-button>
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

      <a-table
        ref="table"
        size="middle"
        bordered
        rowKey="id"
        class="j-table-force-nowrap"
        :scroll="{ x: true }"
        :columns="columns"
        :dataSource="dataSource"
        :pagination="ipagination"
        :loading="loading"
        :rowSelection="{ selectedRowKeys: selectedRowKeys, onChange: onSelectChange }"
        @change="handleTableChange"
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
          <a-button v-else :ghost="true" type="primary" icon="download" size="small" @click="downloadFile(text)">
            {{ $t('下载') }}
          </a-button>
        </template>

        <span slot="action" slot-scope="text, record">
          <a @click="handleEdit(record)">{{ $t('编辑') }}</a>

          <a-divider type="vertical" />
          <a-dropdown>
            <a class="ant-dropdown-link">{{ $t('更多') }} <a-icon type="down" /></a>
            <a-menu slot="overlay">
              <a-menu-item>
                <a @click="handleDetail(record)">{{ $t('详情') }}</a>
              </a-menu-item>
              <a-menu-item>
                <a-popconfirm :title="$t('确定删除吗?')" @confirm="() => handleDelete(record.id)">
                  <a>{{ $t('删除') }}</a>
                </a-popconfirm>
              </a-menu-item>
            </a-menu>
          </a-dropdown>
        </span>
      </a-table>
    </div>

    <oms-goods-modal ref="modalForm" @ok="modalFormOk" />
  </a-card>
</template>

<script>
import { changeUnit } from '@/utils/util'
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import OmsGoodsModal from './modules/OmsGoodsModal'
import '@/assets/less/TableExpand.less'
export default {
  name: 'OmsGoodsList',
  mixins: [JeecgListMixin],
  components: {
    OmsGoo
      OperateGuidance,
  },
  data() {
    return {
      // Operation guidance config (initially empty, loaded from backend)
      guidanceConfig: {},
      imgUrl: '',
      description: 'oms_goods管理页面',
      // 表头
      columns: [
        {
          title: '#',
          dataIndex: '',
          key: 'rowIndex',
          width: 60,
          align: 'center',
          customRender: function (t, r, index) {
            return parseInt(index) + 1
          }
        },
        {
          title: this.$t('操作'),
          dataIndex: 'action',
          align: 'center',
          fixed: "left",
          width: 147,
          scopedSlots: { customRender: 'action' }
        },
        // {
        //   title: this.$t('仓库'),
        //   align:"center",
        //   dataIndex: 'whNo'
        // },
        {
          title: this.$t('物料名称'),
          align: 'center',
          dataIndex: 'omsGoodsName',
          checked: true,
          customCell: () => {
            return {
              style: {
                width: '100px',
                overflow: 'hidden',
                whiteSpace: 'nowrap',
                textOverflow: 'ellipsis',
                cursor: 'pointer',
              },
            }
          },
          customRender: (text, record) => (
            <a-tooltip placement="topLeft" title={text}>
              {text ? (text.length > 20 ? text.substring(0, 20) + '...' : text) : ''}
            </a-tooltip>
          ),
        },
        {
          title: this.$t('物料编码'),
          align: 'center',
          dataIndex: 'omsGoodsCode'
        },
        // {
        //   title: this.$t('物料型号'),
        //   align:"center",
        //   dataIndex: 'omsGoodsType'
        // },
        // {
        //   title: this.$t('物料规格'),
        //   align:"center",
        //   dataIndex: 'omsGoodsSize'
        // },
        // {
        //   title: this.$t('物料颜色'),
        //   align:"center",
        //   dataIndex: 'omsGoodsColour'
        // },
        // {
        //   title: this.$t('物料品牌'),
        //   align:"center",
        //   dataIndex: 'omsGoodsBrand'
        // },
        {
          title: this.$t('基本单位'),
          align: 'center',
          dataIndex: 'omsGoodsUnit'
        },
        {
          title: this.$t('物料分类'),
          align: 'center',
          dataIndex: 'omsGoodsType'
        },
        {
          title: this.$t('物料分类描述'),
          align: 'center',
          dataIndex: 'omsGoodsDetail'
        },
        // {
        //   title: this.$t('供应商名称'),
        //   align:"center",
        //   dataIndex: 'omsSupName'
        // },
        // {
        //   title: this.$t('客户编码'),
        //   align:"center",
        //   dataIndex: 'omsCusCode'
        // },
        // {
        //   title: this.$t('供应商名称'),
        //   align:"center",
        //   dataIndex: 'omsCusName'
        // },
        {
          title: this.$t('长') + '('+ this.$store.state.app.lengthUnit+')',
          align: 'center',
          dataIndex: 'omsLongs',
          customRender: (t, r, index) => {
            return changeUnit(t, 'CM', this.$store.state.app.lengthUnit)
          }
        },
        {
          title: this.$t('宽') + '('+ this.$store.state.app.lengthUnit+')',
          align: 'center',
          dataIndex: 'omsWidths',
          customRender: (t, r, index) => {
            return changeUnit(t, 'CM', this.$store.state.app.lengthUnit)
          }
        },
        {
          title: this.$t('高') + '('+ this.$store.state.app.lengthUnit+')',
          align: 'center',
          dataIndex: 'omsHeighs',
          customRender: (t, r, index) => {
            return changeUnit(t, 'CM', this.$store.state.app.lengthUnit)
          }
        },
        {
          title: this.$t('净重') + '('+ this.$store.state.app.weightUnit+')',
          align: 'center',
          dataIndex: 'omsSuttle',
          customRender: (t, r, index) => {
            return changeUnit(t, 'KG', this.$store.state.app.weightUnit)
          }
        },
        {
          title: this.$t('毛重') + '('+ this.$store.state.app.weightUnit+')',
          align: 'center',
          dataIndex: 'omsRoughWeight',
          customRender: (t, r, index) => {
            return changeUnit(t, 'KG', this.$store.state.app.weightUnit)
          }
        }
      ],
      url: {
        list: '/jeeoms/omsGoods/list',
        delete: '/jeeoms/omsGoods/delete',
        deleteBatch: '/jeeoms/omsGoods/deleteBatch',
        exportXlsUrl: '/jeeoms/omsGoods/exportXls',
        importExcelUrl: 'jeeoms/omsGoods/importExcel'
      },
      dictOptions: {},
      superFieldList: []
    }
  }  },
  async mounted() {
    // Dynamically load operation guidance config
    this.guidanceConfig = await loadGuidanceConfig('SRC_VIEWS_OMS_INITIALVALUE_OMSGOODSLIST')
    
    // Keep original image loading logic
    getOperateList('src\views\oms\initialValue\OmsGoodsList.vue').then((res) => {
      this.imgUrl = res
    })
  },
  created() {
    this.getSuperFieldList()
  },
  computed: {
    importExcelUrl: function () {
      return `${window._CONFIG['domianURL']}/${this.url.importExcelUrl}`
    }
  },
  methods: {
    initDictConfig() {},
    getSuperFieldList() {
      let fieldList = []
      fieldList.push({ type: 'string', value: 'omsGoodsName', text: '物料名称', dictCode: '' })
      fieldList.push({ type: 'string', value: 'omsGoodsCode', text: '物料编码', dictCode: '' })
      fieldList.push({ type: 'string', value: 'omsGoodsType', text: '物料型号', dictCode: '' })
      fieldList.push({ type: 'string', value: 'omsGoodsSize', text: '物料规格', dictCode: '' })
      fieldList.push({ type: 'string', value: 'omsGoodsColour', text: '物料颜色', dictCode: '' })
      fieldList.push({ type: 'string', value: 'omsGoodsBrand', text: '物料品牌', dictCode: '' })
      fieldList.push({ type: 'string', value: 'omsGoodsUnit', text: '单位', dictCode: '' })
      fieldList.push({ type: 'string', value: 'omsGoodsDetail', text: '物料描述', dictCode: '' })
      fieldList.push({ type: 'string', value: 'omsSupCode', text: '供应商代码', dictCode: '' })
      fieldList.push({ type: 'string', value: 'omsSupName', text: '供应商名称', dictCode: '' })
      fieldList.push({ type: 'string', value: 'omsCusCode', text: '客户编码', dictCode: '' })
      fieldList.push({ type: 'string', value: 'omsCusName', text: '供应商名称', dictCode: '' })
      fieldList.push({ type: 'string', value: 'omsLongs', text: '长', dictCode: '' })
      fieldList.push({ type: 'string', value: 'omsWidths', text: '宽', dictCode: '' })
      fieldList.push({ type: 'string', value: 'omsHeighs', text: '高', dictCode: '' })
      fieldList.push({ type: 'string', value: 'omsSuttle', text: '净重', dictCode: '' })
      fieldList.push({ type: 'string', value: 'omsRoughWeight', text: '毛重', dictCode: '' })
      this.superFieldList = fieldList
    }
  }
}
</script>
<style scoped>
@import '~@assets/less/common.less';
</style>
