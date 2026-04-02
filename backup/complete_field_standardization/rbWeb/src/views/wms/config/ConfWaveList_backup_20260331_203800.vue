<template>
  <a-card :bordered="false">
    <!-- 查询区域 -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter.native="searchQuery">
        <a-row :gutter="24">
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('仓库代码')">
              <!-- <j-dict-select-tag
                :placeholder="$t('请选择仓库代码')"
                v-model="queryParam.whNo"
                dictCode="conf_wh,wh_name,warehouseCode"
              /> -->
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
      <a-button type="primary" icon="download" @click="handleExportXls($t('波次配置'))">{{$t('导出')}}</a-button>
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

      <e-table headingCode="ConfWaveList"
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

    <conf-wave-modal ref="modalForm" @ok="modalFormOk"></conf-wave-modal>
  </a-card>
</template>

<script>
import '@/assets/less/TableExpand.less'
import { mixinDevice } from '@/utils/mixin'
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import ConfWaveModal from './modules/ConfWaveModal'
import { filterMultiDictText } from '@/components/dict/JDictSelectUtil'

export default {
  name: 'ConfWaveList',
  mixins: [JeecgListMixin, mixinDevice],
  components: {
    ConfWa
      OperateGuidance,
  },
  data() {
    return {
      // Operation guidance config (initially empty, loaded from backend)
      guidanceConfig: {},
      imgUrl: '',
      description: '波次配置管理页面',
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
          title: this.$t('波次名称'),
          align: 'center',
          dataIndex: 'bcName'
        },
        {
          title: this.$t('波次编号'),
          align: 'center',
          dataIndex: 'bcNo'
        },
        // {
        //   title: this.$t('相同的载具'),
        //   align: 'center',
        //   dataIndex: 'sameZaiju_dictText'
        // },
        // {
        //   title: this.$t('相同的序列'),
        //   align: 'center',
        //   dataIndex: 'sameXulie_dictText'
        // },
        // {
        //   title: this.$t('相同班次'),
        //   align: 'center',
        //   dataIndex: 'sameBanci_dictText'
        // },
        // {
        //   title: this.$t('相同的物流'),
        //   align: 'center',
        //   dataIndex: 'sameWuliu_dictText'
        // },
        // {
        //   title: this.$t('相同的店铺/工位'),
        //   align: 'center',
        //   dataIndex: 'sameShop_dictText'
        // },
        // {
        //   title: this.$t('区分一单一品/一单多品'),
        //   align: 'center',
        //   dataIndex: 'orderOne_dictText'
        // },
        // {
        //   title: this.$t('相同标记'),
        //   align: 'center',
        //   dataIndex: 'sameBiaoji_dictText'
        // },
        // {
        //   title: this.$t('相同通道'),
        //   align: 'center',
        //   dataIndex: 'sameTongdao_dictText'
        // },
        // {
        //   title: this.$t('相同物料用途'),
        //   align: 'center',
        //   // dataIndex: 'goodsGroupo_dictText'
        //   dataIndex: 'sameGoodsGroup_dictText'
        // },
        // {
        //   title: this.$t('无物流单号'),
        //   align: 'center',
        //   dataIndex: 'paichuWwldh_dictText'
        // },
        // {
        //   title: this.$t('无计划单号'),
        //   align: 'center',
        //   dataIndex: 'paichuWjhdh_dictText'
        // },
        {
          title: this.$t('相同货品的订单数小于等于'),
          align: 'center',
          dataIndex: 'paichuXthpdds'
        },
        {
          title: this.$t('货品种类超过'),
          align: 'center',
          dataIndex: 'paichuHpzl'
        },
        {
          title: this.$t('货品总数超过'),
          align: 'center',
          dataIndex: 'paichuHpzs'
        },
        {
          title: this.$t('物料分类'),
          align: 'center',
          dataIndex: 'paichuSpfl_dictText'
        },
        {
          title: this.$t('盛具类型'),
          align: 'center',
          dataIndex: 'paichuSjlx_dictText'
        },
        {
          title: this.$t('一单一品订单数'),
          align: 'center',
          dataIndex: 'rongliangDanpin'
        },
        {
          title: this.$t('一单多品订单数'),
          align: 'center',
          dataIndex: 'rongliangDuopin'
        },
        {
          title: this.$t('备注1'),
          align: 'center',
          dataIndex: 'remark1'
        }
      ],
      url: {
        list: '/wmsConfig/confWave/list',
        delete: '/wmsConfig/confWave/delete',
        deleteBatch: '/wmsConfig/confWave/deleteBatch',
        exportXlsUrl: '/wmsConfig/confWave/exportXls',
        importExcelUrl: 'wmsConfig/confWave/importExcel'
      },
      dictOptions: {},
      superFieldList: []
    }
  }  },
  async mounted() {
    // Dynamically load operation guidance config
    this.guidanceConfig = await loadGuidanceConfig('SRC_VIEWS_WMS_CONFIG_CONFWAVELIST')
    
    // Keep original image loading logic
    getOperateList('src\views\wms\config\ConfWaveList.vue').then((res) => {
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
      fieldList.push({ type: 'string', value: 'whNo', text: '仓库代码', dictCode: 'conf_wh,wh_name,warehouseCode' })
      fieldList.push({ type: 'string', value: 'sameCangku', text: '相同仓库', dictCode: 'wave_is_check' })
      fieldList.push({ type: 'string', value: 'sameYouxianji', text: '相同的优先级', dictCode: 'wave_is_check' })
      fieldList.push({ type: 'string', value: 'sameZaiju', text: '相同的载具', dictCode: 'wave_is_check' })
      fieldList.push({ type: 'string', value: 'sameXulie', text: '相同的序列', dictCode: 'wave_is_check' })
      fieldList.push({ type: 'string', value: 'sameBanci', text: '相同班次', dictCode: 'wave_is_check' })
      fieldList.push({ type: 'string', value: 'sameWuliu', text: '相同的物流', dictCode: 'wave_is_check' })
      fieldList.push({ type: 'string', value: 'sameShop', text: '相同的店铺/工位', dictCode: 'wave_is_check' })
      fieldList.push({ type: 'string', value: 'orderOne', text: '区分一单一品/一单多品', dictCode: 'wave_is_check' })
      fieldList.push({ type: 'string', value: 'sameBiaoji', text: '相同标记', dictCode: 'wave_is_check' })
      fieldList.push({ type: 'string', value: 'sameTongdao', text: '相同通道', dictCode: 'wave_is_check' })
      fieldList.push({ type: 'string', value: 'goodsGroup', text: '相同物料用途', dictCode: 'wave_is_check' })
      fieldList.push({ type: 'string', value: 'paichuWwldh', text: '无物流单号', dictCode: 'wave_is_check' })
      fieldList.push({ type: 'string', value: 'paichuWjhdh', text: '无计划单号', dictCode: 'wave_is_check' })
      fieldList.push({ type: 'int', value: 'paichuHpzl', text: '货品种类超过', dictCode: '' })
      fieldList.push({ type: 'int', value: 'paichuHpzs', text: '货品总数超过', dictCode: '' })
      fieldList.push({ type: 'int', value: 'paichuXthpdds', text: '相同货品的订单数小于等于', dictCode: '' })
      fieldList.push({
        type: 'Text',
        value: 'paichuSpfl',
        text: '物料分类',
        dictCode: 'conf_mat_stor_type_marked,mat_stor_type_desc,mat_stor_type_no'
      })
      fieldList.push({
        type: 'Text',
        value: 'paichuSjlx',
        text: '盛具类型',
        dictCode: 'base_container,container_Type,container_Type'
      })
      fieldList.push({ type: 'int', value: 'rongliangDanpin', text: '一单一品订单数', dictCode: '' })
      fieldList.push({ type: 'int', value: 'rongliangDuopin', text: '一单多品订单数', dictCode: '' })
      fieldList.push({ type: 'Text', value: 'remark1', text: '备注1', dictCode: '' })
      this.superFieldList = fieldList
    }
  }
}
</script>
<style scoped>
@import '~@assets/less/common.less';
</style>