<template>
  <a-card :bordered="false">
    <!-- 查询区域 -->
    <!--    <div class="table-page-search-wrapper">-->
    <!--      <a-form layout="inline" @keyup.enter.native="searchQuery">-->
    <!--        <a-row :gutter="24">-->
    <!--        </a-row>-->
    <!--      </a-form>-->
    <!--    </div>-->
    <!-- 查询区域-END -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter.native="searchQuery">
        <a-row :gutter="24">
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('仓库代码')">
              <a-input :placeholder="$t('请输入仓库代码')" v-model="queryParam.whNo"></a-input>
            </a-form-item>
          </a-col>
          <template>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item :label="$t('存储类型代码')">
                <a-input :placeholder="$t('请输入存储类型代码')" v-model="queryParam.storTypeNo"></a-input>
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
              <!-- <a @click="handleToggleSearch" style="margin-left: 8px">
                {{ toggleSearchStatus ? this.$t('收起') : this.$t('展开' )}}
                <a-icon :type="toggleSearchStatus ? 'up' : 'down'"/>
              </a>-->
            </span>
          </a-col>
        </a-row>
      </a-form>
    </div>
    <!-- 操作按钮区域 -->
    <div class="table-operator">
      <a-button @click="handleAdd" type="primary" icon="plus">{{$t('新增')}}</a-button>
      <a-button type="primary" icon="download" @click="handleExportXls($t('配置表-盘点-定义盘点缺省值'))">{{$t('导出')}}</a-button>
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

      <e-table headingCode="ConfChkUnitList"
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

    <conf-chk-unit-modal ref="modalForm" @ok="modalFormOk"></conf-chk-unit-modal>
  </a-card>
</template>

<script>
import '@/assets/less/TableExpand.less'
import { mixinDevice } from '@/utils/mixin'
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import ConfChkUnitModal from './modules/ConfChkUnitModal'

export default {
  name: 'ConfChkUnitList',
  mixins: [JeecgListMixin, mixinDevice],
  components: {
    ConfChkUn
      OperateGuidance,
  },
  data() {
    return {
      // Operation guidance config (initially empty, loaded from backend)
      guidanceConfig: {},
      imgUrl: '',
      description: '配置表-盘点-定义盘点缺省值管理页面',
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
          title: this.$t('存储类型代码'),
          align: 'center',
          dataIndex: 'storTypeNo'
        },
        // {
        //   title: this.$t('是否显示物料数量'),
        //   align: 'center',
        //   dataIndex: 'matCount_dictText'
        // },
        // {
        //   title: this.$t('是否无仓位'),
        //   align: 'center',
        //   dataIndex: 'noBin_dictText'
        // },
        // {
        //   title: this.$t('是否显示物料号'),
        //   align: 'center',
        //   dataIndex: 'matNo_dictText'
        // },
        {
          title: this.$t('盘点类型'),
          align: 'center',
          dataIndex: 'chkType_dictText'
        },
        {
          title: this.$t('盘点周期(天)'),
          align: 'center',
          dataIndex: 'chkCycle'
        },
        // {
        //   title: this.$t('是否动碰盘'),
        //   align: 'center',
        //   dataIndex: 'isMovePlate_dictText'
        // },
        {
          title: this.$t('物料用途'),
          align: 'center',
          dataIndex: 'goodsGroup_dictText'
        },
        {
          title: this.$t('盘点组'),
          align: 'center',
          dataIndex: 'chkUser_dictText'
        }
        ,
        {
          title: this.$t('本次执行结果'),
          align: 'center',
          dataIndex: 'curExecResult',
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
        }
        ,
        {
          title: this.$t('下次执行时间'),
          align: 'center',
          dataIndex: 'nextExecTime'
        }
      ],
      url: {
        list: '/wmsConfig/confChkUnit/list',
        delete: '/wmsConfig/confChkUnit/delete',
        deleteBatch: '/wmsConfig/confChkUnit/deleteBatch',
        exportXlsUrl: '/wmsConfig/confChkUnit/exportXls',
        importExcelUrl: 'wmsConfig/confChkUnit/importExcel'
      },
      dictOptions: {},
      superFieldList: []
    }
  }  },
  async mounted() {
    // Dynamically load operation guidance config
    this.guidanceConfig = await loadGuidanceConfig('SRC_VIEWS_WMS_CONFIG_CONFCHKUNITLIST')
    
    // Keep original image loading logic
    getOperateList('src\views\wms\config\ConfChkUnitList.vue').then((res) => {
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
      fieldList.push({ type: 'string', value: 'whNo', text: '仓库代码', dictCode: '' })
      fieldList.push({ type: 'string', value: 'storTypeNo', text: '存储类型代码', dictCode: '' })
      fieldList.push({ type: 'int', value: 'matCount', text: '物料数量', dictCode: '' })
      fieldList.push({ type: 'int', value: 'noBin', text: '无仓位', dictCode: '' })
      fieldList.push({ type: 'int', value: 'matNo', text: '物料号', dictCode: '' })
      this.superFieldList = fieldList
    }
  }
}
</script>
<style scoped>
@import '~@assets/less/common.less';
</style>