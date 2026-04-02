<template>
  <a-card :bordered="false">
    <!-- 查询区域 -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter.native="searchQuery">
        <a-row :gutter="24">
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('仓库代码')">
              <!-- <j-search-select-tag :placeholder="$t('请选择仓库代码')" v-model="queryParam.whNo" dict="conf_wh,wh_name,warehouseCode"/> -->
              <a-input v-model="queryParam.whNo" :placeholder="$t('请输入仓库代码')"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('操作')">
              <a-input :placeholder="$t('请输入操作')" v-model="queryParam.taskOp"></a-input>
            </a-form-item>
          </a-col>

          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('库存类型')">
              <a-input :placeholder="$t('请输入库存类型')" v-model="queryParam.stockType"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('优先级')">
              <a-input :placeholder="$t('请输入优先级')" v-model="queryParam.priority"></a-input>
            </a-form-item>
          </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('作业流程编号')">
                <a-input v-model="queryParam.matStorTypeNo"
                :placeholder="$t('请输入作业流程编号')"
                style="width:178px"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('关联(出/入库)订单类型')">
                <a-input v-model="queryParam.orderType"
                :placeholder="$t('请关联(出/入库)订单类型')"
                style="width:178px"></a-input>
              </a-form-item>
            </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('存储区域编码')">
              <a-input v-model="queryParam.storType1"
                       :placeholder="$t('请输入存储区域编码')"
                       style="width:178px"></a-input>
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
      <a-button type="primary" icon="download" @click="handleExportXls($t('配置表-策略-仓库策略'))">{{$t('导出')}}</a-button>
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

      <e-table headingCode="ConfStrategyWhList"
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

    <conf-strategy-wh-modal ref="modalForm" @ok="modalFormOk"></conf-strategy-wh-modal>
  </a-card>
</template>

<script>
import '@/assets/less/TableExpand.less'
import { mixinDevice } from '@/utils/mixin'
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import ConfStrategyWhModal from './modules/ConfStrategyWhModal'
import { filterMultiDictText } from '@/components/dict/JDictSelectUtil'

export default {
  name: 'ConfStrategyWhList',
  mixins: [JeecgListMixin, mixinDevice],
  components: {
    ConfStrategy
      OperateGuidance,
  },
  data() {
    return {
      // Operation guidance config (initially empty, loaded from backend)
      guidanceConfig: {},
      imgUrl: '',
      description: '配置表-策略-仓库策略管理页面',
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
        // {
        //   title: this.$t('仓库代码'),
        //   align: 'center',
        //   dataIndex: 'whNo'
        // },
        // {
        //   title: this.$t('仓库'),
        //   align: 'center',
        //   dataIndex: 'whNo_dictText'
        // },
        {
          title: this.$t('操作编号'),
          align: 'center',
          dataIndex: 'taskOp'
        },
        {
          title: '作业任务类型',
          align: 'center',
          dataIndex: 'taskOp_dictText'
        },
        {
          title: this.$t('作业流程编号'),
          align: 'center',
          dataIndex: 'matStorTypeNo_dictText'
        },
        {
          title: this.$t('库存类型'),
          align: 'center',
          dataIndex: 'stockType'
        },
        {
          title: this.$t('优先级'),
          align: 'center',
          dataIndex: 'priority_dictText'
        },
        {
          title: '存储区域代码',
          align: 'center',
          dataIndex: 'storType1'
        },
        // {
        //   title: '2',
        //   align: 'center',
        //   dataIndex: 'storType2'
        // },
        // {
        //   title: '3',
        //   align: 'center',
        //   dataIndex: 'storType3'
        // },
        // {
        //   title: '4',
        //   align: 'center',
        //   dataIndex: 'storType4'
        // },
        // {
        //   title: '5',
        //   align: 'center',
        //   dataIndex: 'storType5'
        // },
        // {
        //   title: '6',
        //   align: 'center',
        //   dataIndex: 'storType6'
        // },
        // {
        //   title: '7',
        //   align: 'center',
        //   dataIndex: 'storType7'
        // },
        // {
        //   title: '8',
        //   align: 'center',
        //   dataIndex: 'storType8'
        // },
        // {
        //   title: '9',
        //   align: 'center',
        //   dataIndex: 'storType9'
        // },
        // {
        //   title: '10',
        //   align: 'center',
        //   dataIndex: 'storType10'
        // },
        {
          title: this.$t('关联(出/入库)订单类型'),
          align: 'center',
          dataIndex: 'orderType_dictText'
        },

      ],
      url: {
        list: '/wmsConfig/confStrategyWh/list',
        delete: '/wmsConfig/confStrategyWh/delete',
        deleteBatch: '/wmsConfig/confStrategyWh/deleteBatch',
        exportXlsUrl: '/wmsConfig/confStrategyWh/exportXls',
        importExcelUrl: 'wmsConfig/confStrategyWh/importExcel'
      },
      dictOptions: {},
      superFieldList: [],
      isAddPoint:false
    }
  }  },
  async mounted() {
    // Dynamically load operation guidance config
    this.guidanceConfig = await loadGuidanceConfig('SRC_VIEWS_WMS_CONFIG_CONFSTRATEGYWHLIST')
    
    // Keep original image loading logic
    getOperateList('src\views\wms\config\ConfStrategyWhList.vue').then((res) => {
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
      fieldList.push({ type: 'int', value: 'isDel', text: '逻辑删除', dictCode: '' })
      fieldList.push({ type: 'string', value: 'attr1', text: '备用1', dictCode: '' })
      fieldList.push({ type: 'string', value: 'attr2', text: '备用2', dictCode: '' })
      fieldList.push({ type: 'string', value: 'attr3', text: '备用3', dictCode: '' })
      fieldList.push({ type: 'string', value: 'attr4', text: '备用4', dictCode: '' })
      fieldList.push({ type: 'string', value: 'attr5', text: '备用5', dictCode: '' })
      fieldList.push({ type: 'string', value: 'tenantId', text: '租户字段', dictCode: '' })
      fieldList.push({
        type: 'sel_search',
        value: 'whNo',
        text: '仓库代码',
        dictTable: 'conf_wh',
        dictText: 'wh_name',
        dictCode: 'warehouseCode'
      })
      fieldList.push({ type: 'string', value: 'taskOp', text: '操作', dictCode: '' })
      fieldList.push({
        type: 'sel_search',
        value: 'matStorTypeNo',
        text: '作业流程编号',
        dictTable: 'conf_mat_stor_type_marked',
        dictText: 'mat_stor_type_desc',
        dictCode: 'mat_stor_type_no'
      })
      fieldList.push({ type: 'string', value: 'stockType', text: '库存类型', dictCode: '' })
      fieldList.push({
        type: 'sel_search',
        value: 'binUnitTypeNo',
        text: '存储单元标识编号',
        dictTable: 'conf_mat_stor_unit_marked',
        dictText: 'bin_unit_type_desc',
        dictCode: 'bin_unit_type_no'
      })
      fieldList.push({ type: 'string', value: 'storType1', text: '存储区域编码', dictCode: '' })
      fieldList.push({ type: 'string', value: 'storType2', text: '2', dictCode: '' })
      fieldList.push({ type: 'string', value: 'storType3', text: '3', dictCode: '' })
      fieldList.push({ type: 'string', value: 'storType4', text: '4', dictCode: '' })
      fieldList.push({ type: 'string', value: 'storType5', text: '5', dictCode: '' })
      fieldList.push({ type: 'string', value: 'storType6', text: '6', dictCode: '' })
      fieldList.push({ type: 'string', value: 'storType7', text: '7', dictCode: '' })
      fieldList.push({ type: 'string', value: 'storType8', text: '8', dictCode: '' })
      fieldList.push({ type: 'string', value: 'storType9', text: '9', dictCode: '' })
      fieldList.push({ type: 'string', value: 'storType10', text: '10', dictCode: '' })
      this.superFieldList = fieldList
    }
  }
}
</script>
<style scoped>
@import '~@assets/less/common.less';
</style>