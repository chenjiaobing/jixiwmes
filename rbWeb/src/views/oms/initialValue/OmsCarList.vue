<template>
  <a-card :bordered="false">
    <!-- 查询区域 -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter.native="searchQuery">
        <a-row :gutter="24">
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('车牌号')">
              <a-input :placeholder="$t('请输入车牌号')" v-model="queryParam.carNo"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('供应商代码')">
              <!-- <j-search-select-tag :placeholder="$t('请选择供应商代码')" v-model="queryParam.supplyNo" dict="base_supply,supply_no,supply_no"/> -->
              <a-input :placeholder="$t('请输入供应商代码')" v-model="queryParam.supplyNo"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('供应商名称')">
              <a-input :placeholder="$t('请输入供应商名称')" v-model="queryParam.supplierName"></a-input>
            </a-form-item>
          </a-col>
          <template v-if="toggleSearchStatus">
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('司机姓名')">
                <a-input :placeholder="$t('请输入司机姓名')" v-model="queryParam.driver"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('司机电话')">
                <a-input :placeholder="$t('请输入司机电话')" v-model="queryParam.driverTel"></a-input>
              </a-form-item>
            </a-col>
          </template>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <span style="float: left;overflow: hidden;" class="table-page-search-submitButtons">
              <a-button type="primary" @click="searchQuery" icon="search">{{$t('查询')}}</a-button>
              <a-button
                type="primary"
                @click="searchReset"
                icon="reload"
                style="margin-left: 8px"
              >{{$t('重置')}}</a-button>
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
      <a-button @click="handleAdd" type="primary" icon="plus">{{$t('新增')}}</a-button>
      <a-button type="primary" icon="download" @click="handleExportXls('车辆管理')">{{$t('导出')}}</a-button>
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
      <j-super-query
        :fieldList="superFieldList"
        ref="superQueryModal"
        @handleSuperQuery="handleSuperQuery"
      ></j-super-query>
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

      <a-table
        ref="table"
        size="middle"
        :scroll="{x:true}"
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
          <a v-else  @click="downloadFile(text)" >{{$t('下载')}}</a>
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
      </a-table>
    </div>

    <oms-car-modal ref="modalForm" @ok="modalFormOk"></oms-car-modal>
  </a-card>
</template>

<script>
import '@/assets/less/TableExpand.less'
import { mixinDevice } from '@/utils/mixin'
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import OmsCarModal from './modules/OmsCarModal'
import { filterMultiDictText } from '@/components/dict/JDictSelectUtil'
import { squareSqlKey} from '@/utils/util'

export default {
  name: 'OmsCarList',
  mixins: [JeecgListMixin, mixinDevice],
  components: {
    OmsCarModal
  },
  data() {
    return {
      description: '车辆管理管理页面',
      suply_no: squareSqlKey(this.$store.getters.authSql.supplyAuthSql,'(',')').replace(/\'/g, ''),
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
          fixed: 'left',
          width: 147,
          scopedSlots: { customRender: 'action' }
        },
        {
          title: this.$t('车牌号'),
          align: 'center',
          dataIndex: 'carNo'
        },
        {
          title: this.$t('供应商代码'),
          align: 'center',
          // dataIndex: 'supplyNo_dictText',
          dataIndex: 'supplyNo'
        },
        {
          title: this.$t('供应商名称'),
          align: 'center',
          dataIndex: 'supplierName'
        },
        {
          title: this.$t('司机姓名'),
          align: 'center',
          dataIndex: 'driver'
        },
        {
          title: this.$t('司机电话'),
          align: 'center',
          dataIndex: 'driverTel'
        },
        {
          title: this.$t('车型'),
          align: 'center',
          dataIndex: 'carType'
        },
        {
          title: this.$t('体积(m³)'),
          align: 'center',
          dataIndex: 'volume'
        },
        {
          title: this.$t('容积(m³)'),
          align: 'center',
          dataIndex: 'capacity'
        },
        {
          title: this.$t('长(m)'),
          align: 'center',
          dataIndex: 'longs'
        },
        {
          title: this.$t('宽(m)'),
          align: 'center',
          dataIndex: 'widths'
        },
        {
          title: this.$t('高(m)'),
          align: 'center',
          dataIndex: 'heighs'
        },
        {
          title: this.$t('备注'),
          align: 'center',
          dataIndex: 'remark',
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
          ),
        },
        {
          title: this.$t('附件'),
          align: 'center',
          dataIndex: 'carFileId',
          scopedSlots: { customRender: 'fileSlot' }
        },
      ],
      url: {
        list: '/base/baseCar/list',
        delete: '/base/baseCar/delete',
        deleteBatch: '/base/baseCar/deleteBatch',
        exportXlsUrl: '/base/baseCar/exportXls',
        importExcelUrl: 'base/baseCar/importExcel'
      },
      dictOptions: {},
      superFieldList: [],
      queryParam:{
        supplyNo: squareSqlKey(this.$store.getters.authSql.supplyAuthSql,'(',')').replace(/\'/g, '')
       }
    }
  },
  created() {
    this.getSuperFieldList()
    console.log(this.suply_no,'8888888888888');

  },
  computed: {
    importExcelUrl: function() {
      return `${window._CONFIG['domianURL']}/${this.url.importExcelUrl}`
    }
  },
  methods: {
    searchReset() {
      this.queryParam = {supplyNo:this.suply_no}
      this.loadData(1);
    },
    initDictConfig() {},
    getSuperFieldList() {
      let fieldList = []
      fieldList.push({ type: 'string', value: 'carNo', text: '车牌号', dictCode: '' })
      fieldList.push({
        type: 'sel_search',
        value: 'supplyNo',
        text: '供应商代码',
        dictTable: 'base_supply',
        dictText: 'supply_no',
        dictCode: 'supply_no'
      })
      fieldList.push({ type: 'string', value: 'supplierName', text: '供应商名称', dictCode: '' })
      fieldList.push({ type: 'string', value: 'driver', text: '司机姓名', dictCode: '' })
      fieldList.push({ type: 'string', value: 'driverTel', text: '司机电话', dictCode: '' })
      fieldList.push({ type: 'string', value: 'remark', text: '备注', dictCode: '' })
      this.superFieldList = fieldList
    }
  }
}
</script>
<style scoped>
@import '~@assets/less/common.less';
</style>