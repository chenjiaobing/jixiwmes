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
            <a-form-item :label="$t('存储类型代码')">
              <!-- <j-search-select-tag :placeholder="$t('请选择存储类型代码')" v-model="queryParam.storTypeNo" dict="conf_stor_type,stor_type_no,stor_type_no"/> -->
              <a-input v-model="queryParam.storTypeNo" :placeholder="$t('请输入存储类型代码')"></a-input>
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
      <a-button @click="showModalHqhz" type="primary" v-has="'admin:hl'" icon="branches">{{ $t('获取库区信息') }}</a-button>
      <a-button type="primary" icon="download" @click="handleExportXls('配置表-组织定义-存储类型')">{{$t('导出')}}</a-button>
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

    <!-- 库区信息 -->
    <div class="hqhz">
      <a-modal :form="formhqhz" :visible="visiblehqhz" @ok="handleOkhqhz" @cancel="handleCancelhqhz">
        <p>库区信息</p>
        <a-form :form="formhqhz" :label-col="labelCol" :wrapper-col="wrapperCol">
          <a-form-item label="仓库代码">
            <a-input v-model="formhqhz.WHSE_ID" id="WHSE_ID" placeholder="请输入仓库代码" />
          </a-form-item>
        </a-form>
      </a-modal>
    </div>

    <!-- table区域-begin -->
    <div>
      <div class="ant-alert ant-alert-info" style="margin-bottom: 16px;">
        <i class="anticon anticon-info-circle ant-alert-icon"></i> {{$t('已选择')}}
        <a style="font-weight: 600">{{ selectedRowKeys.length }}</a>{{$t('项')}}
        <a style="margin-left: 24px" @click="onClearSelected">{{$t('清空')}}</a>
      </div>

      <e-table headingCode="ConfStorTypeList"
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

    <conf-stor-type-modal ref="modalForm" @ok="modalFormOk"></conf-stor-type-modal>
  </a-card>
</template>

<script>
import '@/assets/less/TableExpand.less'
import { mixinDevice } from '@/utils/mixin'
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import ConfStorTypeModal from './modules/ConfStorTypeModal'
import { filterMultiDictText } from '@/components/dict/JDictSelectUtil'
import { getAction, postAction, getOperateList } from '@/api/manage'
import OperateGuidance from '@/components/OperateGuidance'
import { loadGuidanceConfig } from '@/config/operateGuidance'

export default {
  name: 'ConfStorTypeList',
  mixins: [JeecgListMixin, mixinDevice],
  components: {
    ConfStorTy
      OperateGuidance,
  },
  data() {
    return {
      // Operation guidance config (initially empty, loaded from backend)
      guidanceConfig: {},
      imgUrl: '',
      description: '配置表-组织定义-存储类型管理页面',
      formhqhz: {},
      visiblehqhz: false,
      visiblehqhz: false,
      visiblehqhz: false,
      visiblehqhz: false,
      labelCol: {
        xs: { span: 28 },
        sm: { span: 5 },
      },
      wrapperCol: {
        xs: { span: 28 },
        sm: { span: 12 },
      },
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
          title: this.$t('存储类型代码'),
          align: 'center',
          dataIndex: 'storTypeNo'
        },
        {
          title: this.$t('存储类型名称'),
          align: 'center',
          dataIndex: 'storTypeName'
        },
        // {
        //   title: this.$t('是否启用容器管理'),
        //   align: 'center',
        //   dataIndex: 'conManIs'
        // },
        // {
        //   title: this.$t('存储类型是标识点'),
        //   align: 'center',
        //   dataIndex: 'logicStorTypeIs'
        // },
        {
          title: this.$t('入库策略'),
          align: 'center',
          dataIndex: 'dfType'
        },
        // {
        //   title: this.$t('是否需要入库确认'),
        //   align: 'center',
        //   dataIndex: 'chkGr'
        // },
        // {
        //   title: this.$t('确认时检测目标仓位'),
        //   align: 'center',
        //   dataIndex: 'chkGrBin'
        // },
        {
          title: this.$t('混储'),
          align: 'center',
          dataIndex: 'mixedStor'
        },
        {
          title: this.$t('增加库存'),
          align: 'center',
          dataIndex: 'addStock'
        },
        // {
        //   title: this.$t('保留过量交货'),
        //   align: 'center',
        //   dataIndex: 'ovAllow'
        // },
        {
          title: this.$t('能力检测方法'),
          align: 'center',
          dataIndex: 'chkOlType'
        },
        // {
        //   title: this.$t('作业能力'),
        //   align: 'center',
        //   dataIndex: 'opAbility'
        // },
        // {
        //   title: this.$t('容器检测激活'),
        //   align: 'center',
        //   dataIndex: 'conChk'
        // },
        // {
        //   title: this.$t('存储区检测激活'),
        //   align: 'center',
        //   dataIndex: 'stoAreaChk'
        // },
        {
          title: this.$t('入库冻结'),
          align: 'center',
          dataIndex: 'grFrozenType'
        },
        {
          title: this.$t('分配标识点存储类型'),
          align: 'center',
          dataIndex: 'logicStorType_dictText'
        },
        {
          title: this.$t('入库触发事件类型'),
          align: 'center',
          dataIndex: 'grTrgEvent'
        },
        {
          title: this.$t('出库策略'),
          align: 'center',
          dataIndex: 'movingType'
        },
        // {
        //   title: this.$t('需要出库确认'),
        //   align: 'center',
        //   dataIndex: 'giConfirm'
        // },
        // {
        //   title: this.$t('允许负库存'),
        //   align: 'center',
        //   dataIndex: 'lossStock'
        // },
        // {
        //   title: this.$t('全出库激活'),
        //   align: 'center',
        //   dataIndex: 'qckAct'
        // },
        // {
        //   title: this.$t('返回库存到相同仓位'),
        //   align: 'center',
        //   dataIndex: 'returnSameBin'
        // },
        // {
        //   title: this.$t('执行零库存检查'),
        //   align: 'center',
        //   dataIndex: 'zeroStockChk'
        // },
        // {
        //   title: this.$t('整个存储单元数量'),
        //   align: 'center',
        //   dataIndex: 'allGi'
        // },
        // {
        //   title: this.$t('存储单元整数转移'),
        //   align: 'center',
        //   dataIndex: 'allGiMove'
        // },
        {
          title: this.$t('出库冻结'),
          align: 'center',
          dataIndex: 'giFrozen'
        },
        {
          title: this.$t('分配捡配点存储类型'),
          align: 'center',
          dataIndex: 'pickStorType_dictText'
        },
        {
          title: this.$t('退回存储类型'),
          align: 'center',
          dataIndex: 'returnStorType_dictText'
        },
        {
          title: this.$t('出库触发事件类型'),
          align: 'center',
          dataIndex: 'giTrgEvent'
        },
        // {
        //   title: this.$t('长'),
        //   align: 'center',
        //   dataIndex: 'attr1'
        // },
        // {
        //   title: this.$t('宽'),
        //   align: 'center',
        //   dataIndex: 'attr2'
        // },
        // {
        //   title: this.$t('X'),
        //   align: 'center',
        //   dataIndex: 'attr3'
        // },
        // {
        //   title: this.$t('Y'),
        //   align: 'center',
        //   dataIndex: 'attr4'
        // }
      ],
      url: {
        list: '/wmsConfig/confStorType/list',
        delete: '/wmsConfig/confStorType/delete',
        deleteBatch: '/wmsConfig/confStorType/deleteBatch',
        exportXlsUrl: '/wmsConfig/confStorType/exportXls',
        importExcelUrl: 'wmsConfig/confStorType/importExcel'
      },
      dictOptions: {},
      superFieldList: []
    }
  }  },
  async mounted() {
    // Dynamically load operation guidance config
    this.guidanceConfig = await loadGuidanceConfig('SRC_VIEWS_WMS_CONFIG_CONFSTORTYPELIST')
    
    // Keep original image loading logic
    getOperateList('src\views\wms\config\ConfStorTypeList.vue').then((res) => {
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
    showModalHqhz() {
      this.visiblehqhz = true
    },
    handleOkhqhz() {
      // 处理确定按钮点击事件
      var that = this
      let params = this.formhqhz
      postAction(`/cqwz/receive/getArea`, params).then((res) => {
        if (res.success) {
           that.$message.success(res.message)
          that.visiblehqhz = false
        } else {
          that.$message.error(res.message)
        }
      })
    },
    handleCancelhqhz() {
      // 处理取消按钮点击事件
      this.visiblehqhz = false
    },
    handleAdd: function() {
      this.$refs.modalForm.add()
      this.$refs.modalForm.title = this.$t('存储类型')
      this.$refs.modalForm.disableSubmit = false
    },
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
      fieldList.push({ type: 'string', value: 'storTypeNo', text: '存储类型代码', dictCode: '' })
      fieldList.push({ type: 'string', value: 'storTypeName', text: '存储类型名称', dictCode: '' })
      fieldList.push({ type: 'int', value: 'conManIs', text: '是否启用容器管理', dictCode: '' })
      fieldList.push({ type: 'int', value: 'logicStorTypeIs', text: '存储类型是标识点', dictCode: '' })
      fieldList.push({ type: 'string', value: 'dfType', text: '堆放策略', dictCode: 'stor_df_type' })
      fieldList.push({ type: 'int', value: 'chkGr', text: '是否需要入库确认', dictCode: '' })
      fieldList.push({ type: 'string', value: 'chkGrBin', text: '确认时检测目标仓位', dictCode: 'stor_chk_gr_bin' })
      fieldList.push({ type: 'string', value: 'mixedStor', text: '混储', dictCode: 'stor_mixed_type' })
      fieldList.push({ type: 'string', value: 'addStock', text: '增加库存', dictCode: 'stor_add_type' })
      fieldList.push({ type: 'int', value: 'ovAllow', text: '保留过量交货', dictCode: '' })
      fieldList.push({ type: 'string', value: 'chkOlType', text: '能力检测方法', dictCode: 'stor_chk_ol_type' })
      fieldList.push({ type: 'int', value: 'opAbility', text: '作业能力', dictCode: '' })
      fieldList.push({ type: 'int', value: 'conChk', text: '容器检测激活', dictCode: '' })
      fieldList.push({ type: 'int', value: 'stoAreaChk', text: '存储区检测激活', dictCode: '' })
      fieldList.push({ type: 'string', value: 'grFrozenType', text: '入库冻结', dictCode: 'stor_gr_gi_frozen' })
      fieldList.push({
        type: 'string',
        value: 'logicStorType',
        text: '分配标识点存储类型',
        dictCode: 'conf_stor_type,stor_type_name,stor_type_no'
      })
      fieldList.push({ type: 'string', value: 'grTrgEvent', text: '入库触发事件类型', dictCode: 'stor_gr_trg_event' })
      fieldList.push({ type: 'string', value: 'movingType', text: '移动策略', dictCode: 'stor_moving_type' })
      fieldList.push({ type: 'int', value: 'giConfirm', text: '需要出库确认', dictCode: '' })
      fieldList.push({ type: 'int', value: 'lossStock', text: '允许负库存', dictCode: '' })
      fieldList.push({ type: 'int', value: 'qckAct', text: '全出库激活', dictCode: '' })
      fieldList.push({ type: 'int', value: 'returnSameBin', text: '返回库存到相同仓位', dictCode: '' })
      fieldList.push({ type: 'int', value: 'zeroStockChk', text: '执行零库存检查', dictCode: '' })
      fieldList.push({ type: 'int', value: 'allGi', text: '整个存储单元数量', dictCode: '' })
      fieldList.push({ type: 'int', value: 'allGiMove', text: '存储单元整数转移', dictCode: '' })
      fieldList.push({ type: 'string', value: 'giFrozen', text: '出库冻结', dictCode: 'stor_gr_gi_frozen' })
      fieldList.push({
        type: 'sel_search',
        value: 'pickStorType',
        text: '分配捡配点存储类型',
        dictTable: 'conf_stor_type',
        dictText: 'stor_type_name',
        dictCode: 'stor_type_no'
      })
      fieldList.push({
        type: 'sel_search',
        value: 'returnStorType',
        text: '退回存储类型',
        dictTable: 'conf_stor_type',
        dictText: 'stor_type_name',
        dictCode: 'stor_type_no'
      })
      fieldList.push({ type: 'string', value: 'giTrgEvent', text: '出库触发事件类型', dictCode: 'stor_gr_trg_event' })
      this.superFieldList = fieldList
    }
  }
}
</script>
<style scoped>
@import '~@assets/less/common.less';
</style>