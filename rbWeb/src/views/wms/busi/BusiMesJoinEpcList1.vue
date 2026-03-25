<template>
  <a-card :bordered="false">
    <!-- 查询区域 -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter.native="searchQuery">
        <a-row :gutter="24">
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item label="VIN">
              <a-input placeholder="请输入VIN" v-model="queryParam.vin"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item label="mes计划号">
              <a-input placeholder="请输入mes计划号" v-model="queryParam.mesNo"></a-input>
            </a-form-item>
          </a-col>
          <template v-if="toggleSearchStatus">
          </template>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <span style="float: left;overflow: hidden;" class="table-page-search-submitButtons">
              <a-button type="primary" @click="searchQuery" icon="search">查询</a-button>
              <a-button type="primary" @click="searchReset" icon="reload" style="margin-left: 8px">重置</a-button>
              <a @click="handleToggleSearch" style="margin-left: 8px">
                {{ toggleSearchStatus ? '收起' : '展开' }}
                <a-icon :type="toggleSearchStatus ? 'up' : 'down'"/>
              </a>
            </span>
          </a-col>
        </a-row>
      </a-form>
    </div>
    <!-- 查询区域-END -->

    <!-- 操作按钮区域 -->
    <div class="table-operator">
      <a-button @click="handleAdd" type="primary" icon="plus">新增</a-button>
      <a-button type="primary" icon="download" @click="handleExportXls('VIN排序')">导出</a-button>
      <a-upload
        name="file"
        :showUploadList="false"
        :multiple="false"
        :headers="tokenHeader"
        :action="importExcelUrl"
        @change="handleImportExcel">
        <a-button type="primary" icon="import">导入</a-button>
      </a-upload>
      <!-- <a-dropdown v-if="selectedRowKeys.length > 0">
        <a-menu slot="overlay">
          <a-menu-item key="1" @click="batchDel"><a-icon type="delete"/>删除</a-menu-item>
        </a-menu>
        <a-button style="margin-left: 8px"> 批量操作 <a-icon type="down" /></a-button>
      </a-dropdown> -->
    </div>

    <!-- table区域-begin -->
    <div>
      <div class="ant-alert ant-alert-info" style="margin-bottom: 16px;">
        <i class="anticon anticon-info-circle ant-alert-icon"></i> 已选择 <a style="font-weight: 600">{{ selectedRowKeys.length }}</a>项
        <a style="margin-left: 24px" @click="onClearSelected">清空</a>
      </div>

      <e-table
        headingCode="BusiMesJoinEpcList"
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
        @change="handleTableChange">

        <template slot="htmlSlot" slot-scope="text">
          <div v-html="text"></div>
        </template>
        <template slot="imgSlot" slot-scope="text">
          <span v-if="!text" style="font-size: 12px;font-style: italic;">无图片</span>
          <img v-else :src="getImgView(text)" height="25px" alt="" style="max-width:80px;font-size: 12px;font-style: italic;"/>
        </template>
        <template slot="fileSlot" slot-scope="text">
          <span v-if="!text" style="font-size: 12px;font-style: italic;">无文件</span>
          <a-button
            v-else
            :ghost="true"
            type="primary"
            icon="download"
            size="small"
            @click="downloadFile(text)">
            下载
          </a-button>
        </template>

        <span slot="action" slot-scope="text, record">
          <a @click="handleEdit(record)">调序</a>
          <a-divider type="vertical" />

          <a-popconfirm v-if="record.attr5 == 'wsc'" title="确定停止吗?" @confirm="() => handleStop(record,'1')">
            <a>停止</a>
          </a-popconfirm>
          <a-popconfirm v-if="record.attr5 == 'stop'" title="确定开始吗?" @confirm="() => handleStop(record,'2')">
            <a>开始</a>
          </a-popconfirm>
          <a-divider type="vertical" v-if="record.attr5 == 'wsc' || record.attr5 == 'stop'" />
          <a-dropdown>
            <a class="ant-dropdown-link">更多 <a-icon type="down" /></a>
            <a-menu slot="overlay">
              <a-menu-item>
                <a @click="handleDetail(record)">详情</a>
              </a-menu-item>
              <a-menu-item>
                <a-popconfirm title="确定删除吗?" @confirm="() => handleDelete(record.id)">
                  <a>删除</a>
                </a-popconfirm>
              </a-menu-item>
            </a-menu>
          </a-dropdown>
        </span>

      </e-table>
    </div>

    <busi-mes-join-epc-modal ref="modalForm" @ok="modalFormOk"></busi-mes-join-epc-modal>
  </a-card>
</template>

<script>

  import '@/assets/less/TableExpand.less'
  import { mixinDevice } from '@/utils/mixin'
  import { getAction } from '@/api/manage'

  import { JeecgListMixin } from '@/mixins/JeecgListMixin'
  import BusiMesJoinEpcModal from './modules/BusiMesJoinEpcModal1'

  export default {
    name: 'BusiMesJoinEpcList',
    mixins: [JeecgListMixin, mixinDevice],
    components: {
      BusiMesJoinEpcModal
    },
    data () {
      return {
        description: 'busi_mes_join_epc1管理页面',
        // 表头
        columns: [
        {
            title: '操作',
            dataIndex: 'action',
            align: 'center',
            fixed: 'left',
            scopedSlots: { customRender: 'action' }
          },
          {
            title: 'mes计划号',
            align: 'center',
            dataIndex: 'mesNo'
          },
          {
            title: 'VSN',
            align: 'center',
            dataIndex: 'attr1'
          },
          {
            title: '描述',
            align: 'center',
            dataIndex: 'attr4'
          },
          {
            title: '生产日期',
            align: 'center',
            dataIndex: 'attr2'
          },
          {
            title: '排序',
            align: 'center',
            dataIndex: 'seq'
          },
          {
            title: 'VIN',
            align: 'center',
            dataIndex: 'vin'
          },
          {
            title: '状态',
            align: 'center',
            dataIndex: 'attr5',
            customRender: function (text) {
              let a = text
              if (text == 'wsc') {
                a = '未进站'
              }
              if (text == 'ysc') {
                a = '内一进站'
              }
              if (text == 'ywc') {
                a = '内二进站'
              }
              return a
            }
          }
        ],
        isorter: {
          column: 'attr2,seq',
          order: 'desc,desc'
        },
        url: {
          list: '/busi/busiMesJoinEpc/list',
          delete: '/busi/busiMesJoinEpc/delete',
          deleteBatch: '/busi/busiMesJoinEpc/deleteBatch',
          exportXlsUrl: '/busi/busiMesJoinEpc/exportXls',
          importExcelUrl: 'busi/busiMesJoinEpc/importExcel1'

        },
        dictOptions: {},
        superFieldList: [],
        disableMixinCreated: true,
        mainId: '',
        printButton: false,
        tempNo: 'rfidPrint'
      }
    },
    created() {
    this.getSuperFieldList()
    },
    computed: {
      importExcelUrl: function() {
        return `${window._CONFIG.domianURL}/${this.url.importExcelUrl}`
      }
    },
    methods: {
      initDictConfig() {
      },
      printBatch() {
        this.printButton = true
        if (this.selectedRowKeys.length == 0) {
          getAction('/busi/busiMesJoinEpc/printAll', {
            mesNo: this.mainId,
            tempNo: this.tempNo

          }).then(res => {
            if (res.success) {
              this.$message.success('打印完成')
            } else {
              this.$message.error(res.message)
            }
            this.printButton = false
          })
        } else {
          getAction('/base/print/getPrintData', {
            dataId: this.selectedRowKeys.join(','),
            printType: 'commPrint',
            tempNo: this.tempNo

          }).then(res => {
            if (res.success) {
              getAction('/busi/busiMesJoinEpc/updatePrintNum', {
                dataId: this.selectedRowKeys.join(',')
              }).then(res => {
                if (res.success) {
                  this.$message.success('打印完成')
                } else {
                  this.$message.error(res.message)
                }
                this.printButton = false
              })
            } else {
              this.$message.error(res.message)
            }
            this.printButton = false
          })
        }
      },
      handleStop(item, type) {
        getAction('/busi/busiMesJoinEpc/planStop', {
                id: item.id,
                type
              }).then(res => {
                if (res.success) {
                  this.$message.success(res.message)
                } else {
                  this.$message.error(res.message)
                }
                this.loadData()
              })
      },
      handleEdit: function (record) {
        this.$refs.modalForm.title = this.$t('编辑')
        this.$refs.modalForm.disableSubmit = false
        this.$refs.modalForm.edit(record)
      },
      handleAdd: function () {
        this.$refs.modalForm.title = this.$t('新增')
        this.$refs.modalForm.disableSubmit = false
        this.$refs.modalForm.add()
      },
      loadData(arg) {
        if (!this.url.list) {
          this.$message.error('请设置url.list属性!')
          return
        }
        // 加载数据 若传入参数1则加载第一页的内容
        if (arg === 1) {
          this.ipagination.current = 1
        }
        const params = this.getQueryParams()// 查询条件
        this.loading = true
        getAction(this.url.list, params).then((res) => {
          if (res.success) {
            // update-begin---author:zhangyafei    Date:20201118  for：适配不分页的数据列表------------
            this.dataSource = res.result.records || res.result
            if (res.result.total) {
              this.ipagination.total = res.result.total
            }
            // update-end---author:zhangyafei    Date:20201118  for：适配不分页的数据列表------------
          }
          if (res.code === 510) {
            this.$message.warning(res.message)
          }
          this.loading = false
        })
      },
      getSuperFieldList() {
        const fieldList = []
        fieldList.push({ type: 'int', value: 'isDel', text: '逻辑删除', dictCode: '' })
        fieldList.push({ type: 'string', value: 'attr1', text: '备用1', dictCode: '' })
        fieldList.push({ type: 'string', value: 'attr2', text: '备用2', dictCode: '' })
        fieldList.push({ type: 'string', value: 'attr3', text: '备用3', dictCode: '' })
        fieldList.push({ type: 'string', value: 'attr4', text: '备用4', dictCode: '' })
        fieldList.push({ type: 'string', value: 'attr5', text: '备用5', dictCode: '' })
        fieldList.push({ type: 'string', value: 'tenantId', text: '租户字段', dictCode: '' })
        fieldList.push({ type: 'string', value: 'epc', text: 'EPC', dictCode: '' })
        fieldList.push({ type: 'string', value: 'mesNo', text: 'MES号', dictCode: '' })
        fieldList.push({ type: 'string', value: 'vin', text: 'VIN', dictCode: '' })
        this.superFieldList = fieldList
      }
    }
  }
</script>
<style scoped>
  @import '~@assets/less/common.less';
</style>
