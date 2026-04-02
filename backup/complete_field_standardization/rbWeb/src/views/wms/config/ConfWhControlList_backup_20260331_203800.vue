<template>
  <a-card :bordered="false">
    <!-- 查询区域 -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter.native="searchQuery">
        <a-row :gutter="24">
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('仓库代码')">
              <!-- <j-search-select-tag placeholder="请选择仓库代码" v-model="queryParam.whNo" dict="conf_wh,wh_name,warehouseCode"/> -->
              <a-input v-model="queryParam.whNo" :placeholder="$t('请输入仓库代码')"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <span style="float: left;overflow: hidden;" class="table-page-search-submitButtons">
              <a-button type="primary" @click="searchQuery" icon="search">{{$t('查询')}}</a-button>
              <a-button
                type="primary"
                @click="searchReset"
                icon="reload"
                style="margin-left: 8px"
              >{{$t('重置')}}</a-button>
              <!-- <a @click="handleToggleSearch" style="margin-left: 8px">
                {{ toggleSearchStatus ? this.$t('收起') : this.$t('展开' )}}
                <a-icon :type="toggleSearchStatus ? 'up' : 'down'"/>
              </a>-->
            </span>
          </a-col>
        </a-row>
      </a-form>
    </div>
    <!-- 查询区域-END -->

    <!-- 操作按钮区域 -->
    <div class="table-operator">
      <a-button @click="handleAdd" type="primary" icon="plus">{{$t('新增')}}</a-button>
      <a-button type="primary" icon="download" @click="handleExportXls('配置表-组织定义-仓库控制参数')">{{$t('导出')}}</a-button>
      <a-upload
        name="file"
        :showUploadList="false"
        :multiple="false"
        :headers="tokenHeader"
        :action="importExcelUrl"
        @change="handleImportExcel"
      >
        <a-button type="primary" icon="import">{{$t('导入')}}</a-button>
      </a-upload>
      <!-- 高级查询区域 -->
      <!-- <j-super-query :fieldList="superFieldList" ref="superQueryModal" @handleSuperQuery="handleSuperQuery"></j-super-query> -->
      <a-dropdown v-if="selectedRowKeys.length > 0">
        <a-menu slot="overlay">
          <a-menu-item key="1" @click="batchDel">
            <a-icon type="delete" />{{$t('删除')}}
          </a-menu-item>
        </a-menu>
        <a-button style="margin-left: 8px">
          {{$t('批量操作')}}
          <a-icon type="down" />
        </a-button>
      </a-dropdown>
    </div>

    <!-- table区域-begin -->
    <div>
      <div class="ant-alert ant-alert-info" style="margin-bottom: 16px;">
        <i class="anticon anticon-info-circle ant-alert-icon"></i> {{$t('已选择')}}
        <a style="font-weight: 600">{{ selectedRowKeys.length }}</a>{{$t('项')}}
        <a style="margin-left: 24px" @click="onClearSelected">{{$t('清空')}}</a>
      </div>

      <e-table headingCode="ConfWhControlList"
        ref="table"
        size="middle"

        bordered
        rowKey="id"
        :columns="columns"
        :dataSource="dataSource"
        :pagination="ipagination"
        :loading="loading"
        :rowSelection="{selectedRowKeys: selectedRowKeys, onChange: onSelectChange}"
        class="j-table-force-nowrap"
        @change="handleTableChange"
      >
        <template slot="htmlSlot" slot-scope="text">
          <div v-html="text"></div>
        </template>
        <template slot="imgSlot" slot-scope="text">
          <span v-if="!text" style="font-size: 12px;font-style: italic;">{{$t('无图片')}}</span>
          <img
            v-else
            :src="getImgView(text)"
            height="25px"
            alt
            style="max-width:80px;font-size: 12px;font-style: italic;"
          />
        </template>
        <template slot="fileSlot" slot-scope="text">
          <span v-if="!text" style="font-size: 12px;font-style: italic;">{{$t('无文件')}}</span>
          <a-button
            v-else
            :ghost="true"
            type="primary"
            icon="download"
            size="small"
            @click="downloadFile(text)"
          >{{$t('下载')}}</a-button>
        </template>

        <span slot="action" slot-scope="text, record">
          <a @click="handleEdit(record)">{{$t('编辑')}}</a>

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
          <a @click="handleDetail(record)">{{$t('详情')}}</a>
          <a-divider type="vertical" />
          <a-popconfirm :title="$t('确定删除吗?')" @confirm="() => handleDelete(record.id)">
            <a>{{$t('删除')}}</a>
          </a-popconfirm>
        </span>
      </e-table>
    </div>

    <conf-wh-control-modal ref="modalForm" @ok="modalFormOk"></conf-wh-control-modal>
  </a-card>
</template>

<script>
import '@/assets/less/TableExpand.less'
import { mixinDevice } from '@/utils/mixin'
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import ConfWhControlModal from './modules/ConfWhControlModal'
import { filterMultiDictText } from '@/components/dict/JDictSelectUtil'

export default {
  name: 'ConfWhControlList',
  mixins: [JeecgListMixin, mixinDevice],
  components: {
    ConfWhContr
      OperateGuidance,
  },
  data() {
    return {
      // Operation guidance config (initially empty, loaded from backend)
      guidanceConfig: {},
      imgUrl: '',
      description: '配置表-组织定义-仓库控制参数管理页面',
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
          title: this.$t('操作'),
          dataIndex: 'action',
          align: 'center',
          fixed: "left",
          scopedSlots: { customRender: 'action' }
        },
        {
          title: this.$t('仓库代码'),
          align: 'center',
          dataIndex: 'whNo'
        },
        {
          title: this.$t('仓库'),
          align: 'center',
          dataIndex: 'whNo_dictText'
        },
        {
          title: this.$t('重量单位'),
          align: 'center',
          dataIndex: 'weightUnit_dictText'
        },
        {
          title: this.$t('体积单位'),
          align: 'center',
          dataIndex: 'volumeUnit_dictText'
        },
        {
          title: this.$t('第一缺省单位'),
          align: 'center',
          dataIndex: 'defalutUnit_dictText'
        },
        {
          title: this.$t('第二缺省单位'),
          align: 'center',
          dataIndex: 'secondUnit_dictText',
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
              {text ? (text.length > 8 ? text.substring(0, 8) + '...' : text) : ''}
            </a-tooltip>
          )
        },
        {
          title: this.$t('时间单位/绩效数据'),
          align: 'center',
          dataIndex: 'timeUnit_dictText'
        },
        {
          title: this.$t('冻结方式'),
          align: 'center',
          dataIndex: 'frozenType_dictText',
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
              {text ? (text.length > 10 ? text.substring(0, 10) + '...' : text) : ''}
            </a-tooltip>
          )
        },
        {
          title: this.$t('容量检查'),
          align: 'center',
          dataIndex: 'capMsgType_dictText'
        },
        {
          title: this.$t('批量数据（RT）'),
          align: 'center',
          dataIndex: 'batchMsgType_dictText'
        },
        {
          title: this.$t('作业数据'),
          align: 'center',
          dataIndex: 'opMsgType_dictText'
        },
        {
          title: this.$t('部分分拣'),
          align: 'center',
          dataIndex: 'pickType_dictText',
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
              {text ? (text.length > 10 ? text.substring(0, 10) + '...' : text) : ''}
            </a-tooltip>
          )
        }
      ],
      url: {
        list: '/wmsConfig/confWhControl/list',
        delete: '/wmsConfig/confWhControl/delete',
        deleteBatch: '/wmsConfig/confWhControl/deleteBatch',
        exportXlsUrl: '/wmsConfig/confWhControl/exportXls',
        importExcelUrl: 'wmsConfig/confWhControl/importExcel'
      },
      dictOptions: {},
      superFieldList: []
    }
  }  },
  async mounted() {
    // Dynamically load operation guidance config
    this.guidanceConfig = await loadGuidanceConfig('SRC_VIEWS_WMS_CONFIG_CONFWHCONTROLLIST')
    
    // Keep original image loading logic
    getOperateList('src\views\wms\config\ConfWhControlList.vue').then((res) => {
      this.imgUrl = res
    })
  },
  created() {
    this.getSuperFieldList()
  },
  computed: {
    importExcelUrl: function() {
      return `${window._CONFIG['domianURL']}/${this.url.importExcelUrl}`
    }
  },
  methods: {
    initDictConfig() {},
    getSuperFieldList() {
      let fieldList = []
      fieldList.push({
        type: 'sel_search',
        value: 'whNo',
        text: '仓库代码',
        dictTable: 'conf_wh',
        dictText: 'wh_name',
        dictCode: 'warehouseCode'
      })
      fieldList.push({
        type: 'sel_search',
        value: 'weightUnit',
        text: '重量单位',
        dictTable: 'base_unit',
        dictText: 'unit_text',
        dictCode: 'unit'
      })
      fieldList.push({
        type: 'sel_search',
        value: 'volumeUnit',
        text: '体积单位',
        dictTable: 'base_unit',
        dictText: 'unit_text',
        dictCode: 'unit'
      })
      fieldList.push({ type: 'string', value: 'defalutUnit', text: '第一缺省单位', dictCode: 'wh_defalut_unit' })
      fieldList.push({ type: 'string', value: 'secondUnit', text: '第二缺省单位', dictCode: 'wh_defalut_unit' })
      fieldList.push({
        type: 'sel_search',
        value: 'timeUnit',
        text: '时间单位/绩效数据',
        dictTable: 'base_unit',
        dictText: 'unit_text',
        dictCode: 'unit'
      })
      fieldList.push({ type: 'string', value: 'frozenType', text: '冻结方式', dictCode: 'wh_frozen_type' })
      fieldList.push({ type: 'string', value: 'capMsgType', text: '容量检查', dictCode: 'wh_msg' })
      fieldList.push({ type: 'string', value: 'batchMsgType', text: '批量数据（RT）', dictCode: 'wh_msg' })
      fieldList.push({ type: 'string', value: 'opMsgType', text: '作业数据', dictCode: 'wh_msg' })
      fieldList.push({ type: 'int', value: 'pickType', text: '部分分拣', dictCode: 'wh_pick' })
      this.superFieldList = fieldList
    }
  }
}
</script>
<style scoped>
@import '~@assets/less/common.less';
</style>