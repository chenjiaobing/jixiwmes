<template>
  <j-modal
    :maskClosable="false"
    :title="title"
    :width="width"
    :visible="visible"
    switchFullscreen
    @ok="handleOk"
    @cancel="handleCancel"
    cancelText="关闭"
  >
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter.native="searchQuery">
        <a-row :gutter="24">
          <!-- <a-col :xl="8" :lg="7" :md="8" :sm="24">
                        <a-form-item :label="$t('平台类型')">
                            <j-dict-select-tag v-model="queryParam.omsPlatformType" :placeholder="$t('请选择')"
                                dictCode="shopping_website" />
                        </a-form-item>
                    </a-col> -->
          <a-col :xl="8" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('账号')">
              <a-input :placeholder="$t('请输入')" v-model="queryParam.omsEcommerceCode"></a-input>
            </a-form-item>
          </a-col>
          <!-- <a-col :xl="8" :lg="7" :md="8" :sm="24">
                        <a-form-item :label="$t('账号类型')">
                            <a-input :placeholder="$t('请输入')" v-model="queryParam.omsEcommerceType"></a-input>
                        </a-form-item>
                    </a-col> -->
          <a-col :xl="8" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('责任人')">
              <a-input :placeholder="$t('请输入')" v-model="queryParam.omsDuty"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="8" :lg="7" :md="8" :sm="24">
            <span style="float: left; overflow: hidden" class="table-page-search-submitButtons">
              <a-button type="primary" @click="searchQuery" icon="search">{{ $t('查询') }}</a-button>
              <a-button type="primary" @click="searchReset" icon="reload" style="margin-left: 8px">{{
                $t('重置')
              }}</a-button>
            </span>
          </a-col>
        </a-row>
      </a-form>
    </div>

    <a-table
      ref="table"
      size="middle"
      :scroll="{ x: true }"
      bordered
      rowKey="id"
      :columns="columns"
      :dataSource="dataSource"
      :pagination="ipagination"
      :loading="loading"
      :rowSelection="{ selectedRowKeys: selectedRowKeys, onChange: onSelectChange, type: 'radio' }"
      class="j-table-force-nowrap"
      @change="handleTableChange"
    >
    </a-table>
  </j-modal>
</template>
  
<script>
import { httpAction, getAction } from '@/api/manage'
export default {
  name: 'EcommerceMpdal',
  components: {},
  data() {
    return {
      title: '',
      width: 1000,
      visible: false,
      dataSource: [],
      loading: false,
      queryParam: {
        pageSize: 10,
        pageNo: 1,
      },
      ipagination: {
        current: 1,
        pageSize: 10,
        pageSizeOptions: ['10', '30', '50', '100'],
        showTotal: (total, range) => {
          return range[0] + '-' + range[1] + this.$t(' 共 ') + total + this.$t(' 条')
        },
        showQuickJumper: true,
        showSizeChanger: true,
        total: 0,
      },
      columns: [
        {
          title: '#',
          dataIndex: '',
          key: 'rowIndex',
          width: 60,
          align: 'center',
          customRender: function (t, r, index) {
            return parseInt(index) + 1
          },
        },
        {
          title: this.$t('平台类型'),
          align: 'center',
          dataIndex: 'omsPlatformType',
        },
        {
          title: this.$t('账号'),
          align: 'center',
          dataIndex: 'omsEcommerceCode',
        },
      ],
      /* table选中keys*/
      selectedRowKeys: [],
      /* table选中records*/
      selectionRows: [],
      url: {
        list: 'jeeoms/omsEcommerceAccount/list', // 查询电商账号
        ebay: '/jeeoms/omsThirdOrders/ebayAddrConfirm', // ebay地址确认
        ebay2: '/jeeoms/omsThirdOrders/ebayOrderPull', // ebay订单拉取
        walmart: '/jeeoms/omsThirdOrders/walmartOrdersPull', //  walmart单据拉取
        amazon: '/jeeoms/omsThirdOrders/amazonOrdersPull', // amazon单据拉取
        newegg: '/jeeoms/omsThirdOrders/neweggOrdersPull', // newegg单据拉取
      },
    }
  },
  methods: {
    searchQuery() {
      this.loadData(1)
    },
    searchReset() {
      this.queryParam = { omsPlatformType: this.queryParam.omsPlatformType }
      this.loadData(1)
    },
    onSelectChange(selectedRowKeys, selectionRows) {
      this.selectedRowKeys = selectedRowKeys
      this.selectionRows = selectionRows
    },
    open(e) {
      this.title = e
      this.visible = true
      this.queryParam.omsPlatformType = e
      this.loadData()
    },
    loadData(e) {
      this.queryParam.pageNo = this.ipagination.current
      this.queryParam.pageSize = this.ipagination.pageSize
      if (e == 1) {
        this.queryParam.pageNo = 1
      }
      getAction(this.url.list, this.queryParam).then((res) => {
        if (res.success) {
          this.dataSource = res.result.records || res.result
          if (res.result.total) {
            this.ipagination.total = res.result.total
          }
        }
        if (res.code === 510) {
          this.$message.warning(res.message)
        }
        this.loading = false
      })
    },
    handleTableChange(pagination, filters, sorter) {
      //分页、排序、筛选变化时触发
      //TODO 筛选
      if (Object.keys(sorter).length > 0) {
        this.isorter.column = sorter.field
        this.isorter.order = 'ascend' == sorter.order ? 'asc' : 'desc'
      }
      this.ipagination = pagination
      this.loadData()
    },
    handleOk() {
      if (!this.selectionRows[0]) return this.$message.warning('请选择账号')
      let type = ''
      switch (this.selectionRows[0].omsPlatformType) {
        case 'eBay':
          type = 'ebay'
          break
        case 'amazon':
          type = 'amazon'
          break
        case 'walmart':
          type = 'walmart'
          break
        case 'newegg':
          type = 'newegg'
          break
        case 'magento':
          type = 'Magento'
          break
      }
      getAction(`/jeeoms/${type}/getAuthUrl`, { account: this.selectionRows[0].omsEcommerceCode }).then((res) => {
        if (res.success) {
          console.log(res.result, typeof res.result)
          if (typeof res.result == 'string') {
            window.localStorage.setItem('setEbayAccountInformation', JSON.stringify(this.selectionRows[0]))
            window.open(res.result, '_self')
          }
          this.handleCancel()
          this.$message.success(res.message)
        } else {
          this.$message.warning(res.message)
        }
      })
    },
    handleCancel() {
      this.selectedRowKeys = []
      this.selectionRows = []
      this.dataSource = []
      this.loading = false
      this.ipagination = {
        current: 1,
        pageSize: 10,
        pageSizeOptions: ['10', '30', '50', '100'],
        showTotal: (total, range) => {
          return range[0] + '-' + range[1] + this.$t(' 共 ') + total + this.$t(' 条')
        },
        showQuickJumper: true,
        showSizeChanger: true,
        total: 0,
      }
      this.visible = false
    },
  },
}
</script>