<template>
  <a-card :bordered='false'>
    <OperateGuidance :wfUrl='imgUrl'></OperateGuidance>
    <!-- 查询区域 -->
    <div class='table-page-search-wrapper'>
      <a-form layout='inline' @keyup.enter.native='searchQuery'>
        <a-row :gutter='24'>
          <a-col :xl='6' :lg='7' :md='8' :sm='24'>
            <a-form-item :label="$t('柜号')">
              <a-input :placeholder="$t('请输入')" v-model='queryParam.query01'></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl='6' :lg='7' :md='8' :sm='24'>
            <a-form-item :label="$t('仓库')">
              <a-input :placeholder="$t('请输入')" v-model='queryParam.query18'></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl='6' :lg='7' :md='8' :sm='24'>
            <a-form-item :label="$t('库位属性')">
              <a-input :placeholder="$t('请输入')" v-model='queryParam.query02'></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl='6' :lg='7' :md='8' :sm='24'>
            <a-form-item :label="$t('车牌')">
              <a-input :placeholder="$t('请输入')" v-model='queryParam.query07'></a-input>
            </a-form-item>
          </a-col>
          <template v-if='toggleSearchStatus'>
            <a-col :xl='6' :lg='7' :md='8' :sm='24'>
              <a-form-item :label="$t('装车日期')">
                <a-input :placeholder="$t('请输入')" v-model='queryParam.query08'></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl='6' :lg='7' :md='8' :sm='24'>
              <a-form-item :label="$t('装车时间')">
                <a-input :placeholder="$t('请输入')" v-model='queryParam.query09'></a-input>
              </a-form-item>
            </a-col>
          </template>
          <a-col :xl='6' :lg='7' :md='8' :sm='24'>
            <span style='float: left; overflow: hidden' class='table-page-search-submitButtons'>
              <a-button type='primary' @click='searchQuery' icon='search'>{{ $t('查询') }}</a-button>
              <a-button type='primary' @click='searchReset' icon='reload' style='margin-left: 8px'>{{
                  $t('重置')
                }}</a-button>
              <a @click='handleToggleSearch' style='margin-left: 8px'>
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
    <div class='table-operator'>
     <a-button type='primary' icon='download' @click="handleExportXls('出荷状态')">{{ $t('导出') }}</a-button>
<!--      <a-button type='primary' icon='download' @click='exportOmExcel'>{{ $t('导出补货') }}</a-button>-->
<!--      <a-upload-->
<!--        name='file'-->
<!--        :showUploadList='false'-->
<!--        :multiple='false'-->
<!--        :headers='tokenHeader'-->
<!--        :action='importExcelUrl'-->
<!--        @change='handleImportExcel'-->
<!--      >-->
<!--        <a-button type='primary' v-has="'admin:sskcdr'" icon='import'>{{ $t('导入实时库存') }}</a-button>-->
<!--      </a-upload>-->
      <a-button v-has="'admin:pldybq'" @click="handlePrint('rk')">{{ $t('批量打印标签') }}</a-button>
<!--      <a-button v-has="'admin:hl'" @click='printBusiStock()'>{{ $t('打印盘点清单') }}</a-button>-->
    </div>

    <!-- table区域-begin -->
    <div>
      <div class='ant-alert ant-alert-info' style='margin-bottom: 16px'>
        <i class='anticon anticon-info-circle ant-alert-icon'></i> {{ $t('已选择') }}
        <a style='font-weight: 600'>{{ selectedRowKeys.length }}</a
        >{{ $t('项') }}
        <a style='margin-left: 24px' @click='onClearSelected'>{{ $t('清空') }}</a>
      </div>

      <e-table
        headingCode='SXCBBusiStockList'
        ref='table'
        size='middle'
        bordered
        rowKey='index'
        :columns='columns'
        :dataSource='dataSource'
        :pagination='false'
        :loading='loading'
        class='j-table-force-nowrap'
        @change='handleTableChange'
        :rowClassName='rowClassName'
        :rowSelection="{ fixed: true, selectedRowKeys, onChange: onSelectChange,getCheckboxProps:(record)=>({props:{disabled:record.id == '合计'}})}"
        @setChange='handleSetChange'
      >
        <template slot='htmlSlot' slot-scope='text'>
          <div v-html='text'></div>
        </template>
        <template slot='imgSlot' slot-scope='text'>
          <span v-if='!text' style='font-size: 12px; font-style: italic'>{{ $t('无图片') }}</span>
          <img
            v-else
            :src='getImgView(text)'
            height='25px'
            alt=''
            style='max-width: 80px; font-size: 12px; font-style: italic'
          />
        </template>
        <template slot='fileSlot' slot-scope='text'>
          <span v-if='!text' style='font-size: 12px; font-style: italic'>{{ $t('无文件') }}</span>
          <a-button
            v-else
            :ghost='true'
            type='primary'
            icon='download'
            size='small'
            @click='downloadFile(text)'
            v-has="'admin:sskcDwLoad'"
          >
            {{ $t('下载') }}
          </a-button>
        </template>

<!--        <span slot='action' slot-scope='text, record' v-show="record.id != '合计'">-->
<!--          <a @click="handleEdit(record, '调账')" v-has="'admin:sskcTz'">{{ $t('调账') }}</a>-->
<!--          <a-divider type='vertical' v-has="'admin:sskcTz'" />-->
<!--          <a @click="handleEdit(record, '库存修改')" v-has="'admin:sskcXg'">{{ $t('库存修改') }}</a>-->
<!--          <a-divider type='vertical' v-has="'admin:sskcXg'" />-->

<!--          <a @click='SXBusiStockSNClick(record)' v-has="'admin:sxxlhkc'">{{ $t('序列号') }}</a>-->
<!--          <a-divider type='vertical' v-has="'admin:sxxlhkc'" />-->
<!--          &lt;!&ndash;-->

<!--          <a-divider type="vertical" v-has="'admin:sskcTz'"/> &ndash;&gt;-->
<!--          &lt;!&ndash; <a-dropdown>-->
<!--            <a class="ant-dropdown-link">更多 <a-icon type="down" /></a>-->
<!--            <a-menu slot="overlay">-->
<!--              <a-menu-item>-->
<!--                <a @click="handleDetail(record)">{{$t('详情')}}</a>-->
<!--              </a-menu-item>-->
<!--              <a-menu-item>-->
<!--                <a-popconfirm :title="$t('确定删除吗?')" @confirm="() => handleDelete(record.id)">-->
<!--                  <a>{{$t('删除')}}</a>-->
<!--                </a-popconfirm>-->
<!--              </a-menu-item>-->
<!--            </a-menu>-->
<!--          </a-dropdown> &ndash;&gt;-->
<!--          <a @click='handleDetail(record)'>{{ $t('详情') }}</a>-->
<!--          &lt;!&ndash; <a-divider type="vertical" />-->
<!--            <a-popconfirm :title="$t('确定删除吗?')" @confirm="() => handleDelete(record.id)">-->
<!--             <a>{{$t('删除')}}</a>-->
<!--          </a-popconfirm> &ndash;&gt;-->
<!--        </span>-->
      </e-table>
      <Pagination
        v-model='ipagination.current'
        :total='ipagination.total'
        show-size-changer
        :page-size='ipagination.pageSize'
        @onShowSizeChange='onShowSizeChange'
        :pageSizeOptions='ipagination.pageSizeOptions'
      ></Pagination>
    </div>
    <ShippingMark ref='ShippingMark' />
    <busi-stock-modal ref='modalForm' @ok='modalFormOk'></busi-stock-modal>
    <print-busi-stock-list ref='printModal' />
    <SXBusiStockSN ref='SXBusiStockSN' />
  </a-card>
</template>

<script>
import '@/assets/less/TableExpand.less'
import { mixinDevice } from '@/utils/mixin'
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import BusiStockModal from './modules/BusiStockModal'
import { getAction, postAction, getOperateList, downFile } from '@/api/manage'
import OperateGuidance from '@/views/wms/lc/OperateGuidance'
import ShippingMark from '@/views/lwwms/box/modules/SXCBBQ'
import PrintBusiStockList from '@views/wms/busi/modules/PrintBusiStockList.vue'
import SXBusiStockSN from '@views/wms/busi/modules/SXBusiStockSN.vue'
import Pagination from '@/components/page/Pagination.vue'

export default {
  name: 'SXBusiWhNoztList',
  mixins: [JeecgListMixin, mixinDevice],
  components: {
    ShippingMark,
    BusiStockModal,
    OperateGuidance,
    PrintBusiStockList,
    SXBusiStockSN,
    Pagination
  },
  data() {
    return {
      /* 分页参数 */
      ipagination: {
        current: 1,
        pageSize: 10,
        pageSizeOptions: ['10', '30', '50', '100'],
        showTotal: (total, range) => {
          return range[0] + '-' + range[1] + this.$t(' 共 ') + total + this.$t(' 条')
        },
        showQuickJumper: true,
        showSizeChanger: true,
        total: 0
      },
      initPageSize: 10,
      disableMixinCreated: true,
      description: 'SX叉板实时库存',
      isAddPoint: true,
      imgUrl: '',
      /* 排序参数 */
      isorter: {
        column: 'query01',
        order: 'asc'
      },
      // 表头
      columns: [
        // {
        //   title: '#',
        //   dataIndex: 'rowIndex',
        //   key:'rowIndex',
        //   width:60,
        //   align:"center",
        //   customRender:function (t,r,index) {
        //     return t?t:parseInt(index)+1;
        //   }
        // },
        // {
        //   title: this.$t('操作'),
        //   dataIndex: 'action',
        //   align: 'center',
        //   scopedSlots: { customRender: 'action' }
        // },
        {
          title: this.$t('柜号'),
          align: 'center',
          dataIndex: 'query01'
        },
        {
          title: this.$t('总台数'),
          align: 'center',
          dataIndex: 'query14'
        },
        {
          title: this.$t('库位属性'),
          align: 'center',
          dataIndex: 'query02'
        },
        {
          title: this.$t('已下架数量'),
          align: 'center',
          dataIndex: 'query03'
        },
        {
          title: this.$t('未下架数量'),
          align: 'center',
          dataIndex: 'query04'
        },
        {
          title: this.$t('已捆包数量'),
          align: 'center',
          dataIndex: 'query15'
        },
        {
          title: this.$t('未捆包数量'),
          align: 'center',
          dataIndex: 'query16'
        },
        {
          title: this.$t('已装板'),
          align: 'center',
          dataIndex: 'query10'
        },
        {
          title: this.$t('未装板'),
          align: 'center',
          dataIndex: 'query11'
        },
        {
          title: this.$t('已装箱'),
          align: 'center',
          dataIndex: 'query12'
        },
        {
          title: this.$t('未装箱'),
          align: 'center',
          dataIndex: 'query13'
        },
         {
          title: this.$t('已装车数量'),
          align: 'center',
          dataIndex: 'query05'
        },
        {
          title: this.$t('未装车数量'),
          align: 'center',
          dataIndex: 'query06'
        },
        {
          title: this.$t('车牌'),
          align: 'center',
          dataIndex: 'query07'
        },
        {
          title: this.$t('装车日期'),
          align: 'center',
          dataIndex: 'query08'
        },
        {
          title: this.$t('装车时间'),
          align: 'center',
          dataIndex: 'query09'
        },
      ],
      url: {
        list: '/busi/SxPmzChzt/list',
        exportXlsUrl:'/busi/SxPmzChzt/exportXls',
      },
      dictOptions: {},
      superFieldList: []
    }
  },
  created() {
    this.getSuperFieldList()
    getOperateList('wms/busi/BusiStockList').then((res) => {
      console.log(res, 'aoaoaoaoao')
      this.imgUrl = res
    })
  },
  computed: {
  },
  methods: {
    rowClassName(record, index) {
      let query10 = Number(record.query10)
      let query13 = Number(record.query13)
      let query11 = Number(record.query11)
      let query12 = Number(record.query12)
      let query06 = Number(record.query06)
      // if(query10 == 0 && query13 == 0 && query11 == 0 && query12 == 0){
      //   return 'green'
      // }
      if(!query06 == 0){
        return 'green'
      }
    },
    handlePrint(e) {
      if (this.selectionRows.length < 1) {
        this.$message.warning(this.$t('请选择一条记录!'))
        return
      }
      this.$refs.ShippingMark.onShow(this.selectionRows)
    },
    // 分页改变时调用组件里的方法
    onShowSizeChange(current, pageSize) {
      this.ipagination.current = current
      this.ipagination.pageSize = pageSize
      //调整每页请求数值
      this.initPageSize = this.ipagination.pageSize
      this.loadData()
    },
    dataHandling() {
      //动态新增每页条数
      this.ipagination.pageSize = this.initPageSize + 1
      let stockNum = 0
      this.dataSource.map((item, index) => {
        stockNum = Number(stockNum) + Number(item.stockNum)
      })
      let obj = { stockNum, id: '合计' }
      this.dataSource.push(obj)
    },
    loadData(arg) {
      if (!this.url.list) {
        this.$message.error(this.$t('请设置url.list属性!'))
        return
      }
      //设置请求的条数为初始值
      this.ipagination.pageSize = this.initPageSize
      //加载数据 若传入参数1则加载第一页的内容
      if (arg === 1) {
        this.ipagination.current = 1
      }
      var params = this.getQueryParams()//查询条件
      this.loading = true
      getAction(this.url.list, params).then((res) => {
        if (res.success) {
          //update-begin---author:FUAO    Date:20230318  for：适配不分页的数据列表------------
          this.dataSource = res.result.records || res.result
          this.dataHandling()
          if (res.result.total) {
            this.ipagination.total = res.result.total
          }
          //update-end---author:FUAO    Date:20230318  for：适配不分页的数据列表------------
        }
        if (res.code === 510) {
          this.$message.warning(res.message)
        }
        this.loading = false
      })
    },
    onChange(e) {
      this.queryParam.isNoZt = e.target.checked ? '1' : '0'
    },
    initDictConfig() {
    },
    getSuperFieldList() {
      let fieldList = []
      fieldList.push({ type: 'string', value: 'query01', text: '柜号', dictCode: '' })
      fieldList.push({ type: 'string', value: 'query02', text: '库位属性', dictCode: '' })
      fieldList.push({ type: 'string', value: 'query03', text: '已下架数量', dictCode: '' })
      fieldList.push({ type: 'string', value: 'query04', text: '未下架数量', dictCode: '' })
      fieldList.push({ type: 'string', value: 'query05', text: '已装车数量', dictCode: '' })
      fieldList.push({ type: 'string', value: 'query06', text: '未装车数量', dictCode: '' })
      fieldList.push({ type: 'string', value: 'query07', text: '车牌号', dictCode: '' })
      fieldList.push({ type: 'string', value: 'query08', text: '装车日期', dictCode: '' })
      fieldList.push({ type: 'string', value: 'query09', text: '装车时间', dictCode: '' })
      fieldList.push({ type: 'string', value: 'query10', text: '已装板', dictCode: '' })
      fieldList.push({ type: 'string', value: 'query11', text: '未装板', dictCode: '' })
      fieldList.push({ type: 'string', value: 'query12', text: '装车时间', dictCode: '' })
      fieldList.push({ type: 'string', value: 'query13', text: '装车时间', dictCode: '' })
      this.superFieldList = fieldList
    },
  }
}
</script>
<style scoped>
@import '~@assets/less/common.less';

/deep/ .rowClass {
  color: red;
}

/deep/ .ant-table-tbody .red {
  background-color: #dc5656 !important;
}

/deep/ .ant-table-tbody .green {
  background-color: green !important;
}
</style>
