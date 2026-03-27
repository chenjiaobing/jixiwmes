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
            <a-form-item :label="$t('交货单')">
              <a-input :placeholder="$t('请输入')" v-model='queryParam.query02'></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl='6' :lg='7' :md='8' :sm='24'>
            <a-form-item :label="$t('机种')">
              <a-input :placeholder="$t('请输入')" v-model='queryParam.query03'></a-input>
            </a-form-item>
          </a-col>
          <template v-if='toggleSearchStatus'>
            <a-col :xl='6' :lg='7' :md='8' :sm='24'>
              <a-form-item :label="$t('在库库位')">
                <a-input :placeholder="$t('请输入')" v-model='queryParam.query05'></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl='6' :lg='7' :md='8' :sm='24'>
              <a-form-item :label="$t('发货库位')">
                <a-input :placeholder="$t('请输入')" v-model='queryParam.query10'></a-input>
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
      <a-button type='primary' icon='download' @click="handleExportXls('差货报表')">{{ $t('导出') }}</a-button>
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
      <!--      <a-button v-has="'admin:pldybq'" @click="handlePrint('rk')">{{ $t('批量打印标签') }}</a-button>-->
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

      <!--      <e-table-->
      <!--        headingCode='SXOnlineThreeList'-->
      <!--        ref='table'-->
      <!--        size='middle'-->

      <!--        bordered-->
      <!--        rowKey='id'-->
      <!--        :columns='columns'-->
      <!--        :dataSource='dataSource'-->
      <!--        :pagination='ipagination'-->
      <!--        :loading='loading'-->
      <!--        :rowSelection='{selectedRowKeys: selectedRowKeys, onChange: onSelectChange}'-->
      <!--        class='j-table-force-nowrap'-->
      <!--        @change='handleTableChange'-->
      <!--        @setChange='handleSetChange'-->
      <!--      >-->

      <e-table headingCode='SXOnlineThreeList'
               ref='table'
               size='middle'
               bordered
               rowKey='id'
               :columns='columns'
               :dataSource='dataSource'
               :pagination='ipagination'
               :loading='loading'
               :rowSelection='{selectedRowKeys: selectedRowKeys, onChange: onSelectChange}'
               class='j-table-force-nowrap'
               @change='handleTableChange'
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

      </e-table>
      <!--      <Pagination-->
      <!--        v-model='ipagination.current'-->
      <!--        :total='ipagination.total'-->
      <!--        show-size-changer-->
      <!--        :page-size='ipagination.pageSize'-->
      <!--        @onShowSizeChange='onShowSizeChange'-->
      <!--        :pageSizeOptions='ipagination.pageSizeOptions'-->
      <!--      ></Pagination>-->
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
  name: 'SXOnlineThree',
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
      description: 'SXOnlineThree',
      isAddPoint: false,
      imgUrl: '',
      loading: false,
      /* 排序参数 */
      isorter: {
        column: 'query01',
        order: 'desc'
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
          title: this.$t('交货单'),
          align: 'center',
          dataIndex: 'query02'
        },
        {
          title: this.$t('机种'),
          align: 'center',
          dataIndex: 'query03'
        },
        {
          title: this.$t('在库数量'),
          align: 'center',
          dataIndex: 'query04'
        },
        {
          title: this.$t('在库库位'),
          align: 'center',
          dataIndex: 'query05'
        },
        {
          title: this.$t('任务计划数量'),
          align: 'center',
          dataIndex: 'query06'
        },
        {
          title: this.$t('下架数量'),
          align: 'center',
          dataIndex: 'query07'
        },
        {
          title: this.$t('下架时间'),
          align: 'center',
          dataIndex: 'query08'
        },
        {
          title: this.$t('交货时间'),
          align: 'center',
          dataIndex: 'query09'
        },
        {
          title: this.$t('发货库位'),
          align: 'center',
          dataIndex: 'query10'
        },
        {
          title: this.$t('差货数量'),
          align: 'center',
          dataIndex: 'query11'
        },
        {
          title: this.$t('剩余库存数量'),
          align: 'center',
          dataIndex: 'query12'
        },
        {
          title: this.$t('冻结数量'),
          align: 'center',
          dataIndex: 'query13'
        }

      ],
      url: {
        list: '/busi/sxBusiStock/queryOnlineThreePageList',
        exportXlsUrl: '/busi/sxBusiStock/exportXlsOnlineThree'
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
  computed: {},
  methods: {
    handleExportXls: function() {
      var params = this.getQueryParams()//查询条件
      downFile(this.url.exportXlsUrl, params).then((data) => {
        if (!data) {
          this.$message.warning(this.$t('文件下载失败'))
          return
        }
        if (typeof window.navigator.msSaveBlob !== 'undefined') {
          window.navigator.msSaveBlob(new Blob([data], { type: 'application/vnd.ms-excel' }), fileName + '.xls')
        } else {
          let url = window.URL.createObjectURL(new Blob([data], { type: 'application/vnd.ms-excel' }))
          let link = document.createElement('a')
          link.style.display = 'none'
          link.href = url
          link.setAttribute('download', '差货' + '.xls')
          document.body.appendChild(link)
          link.click()
          document.body.removeChild(link) //下载完成移除元素
          window.URL.revokeObjectURL(url) //释放掉blob对象
        }
      })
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
    // dataHandling() {
    //   //动态新增每页条数
    //   this.ipagination.pageSize = this.initPageSize + 1
    //   let stockNum = 0
    //   this.dataSource.map((item, index) => {
    //     stockNum = Number(query13) + Number(item.query13)
    //   })
    //   let obj = { stockNum, id: '合计' }
    //   this.dataSource.push(obj)
    // },
    loadData(arg) {
      if (!this.url.list) {
        this.$message.error(this.$t('请设置url.list属性!'))
        return
      }
      //设置请求的条数为初始值
      // this.ipagination.pageSize = this.initPageSize
      //加载数据 若传入参数1则加载第一页的内容
      if (arg === 1) {
        this.ipagination.current = 1
      }
      var params = this.getQueryParams()//查询条件
      this.loading = true
      getAction(this.url.list, params).then((res) => {
        this.loading = false
        if (res.success) {
          //update-begin---author:FUAO    Date:20230318  for：适配不分页的数据列表------------
          this.dataSource = res.result.records || res.result
          if (res.result.total) {
            this.ipagination.total = res.result.total
          }
          //update-end---author:FUAO    Date:20230318  for：适配不分页的数据列表------------
        }
        if (res.code === 510) {
          this.$message.warning(res.message)
        }
      })
    },
    initDictConfig() {
    },
    getSuperFieldList() {
      let fieldList = []
      fieldList.push({ type: 'string', value: 'query01', text: '柜号', dictCode: '' })
      fieldList.push({ type: 'string', value: 'query02', text: '交货单', dictCode: '' })
      fieldList.push({ type: 'string', value: 'query03', text: '机种', dictCode: '' })
      fieldList.push({ type: 'string', value: 'query04', text: '在库数量', dictCode: '' })
      fieldList.push({ type: 'string', value: 'query05', text: '在库库位', dictCode: '' })
      fieldList.push({ type: 'string', value: 'query06', text: '任务计划数量', dictCode: '' })
      fieldList.push({ type: 'string', value: 'query07', text: '下架数量', dictCode: '' })
      fieldList.push({ type: 'string', value: 'query08', text: '下架时间', dictCode: '' })
      fieldList.push({ type: 'string', value: 'query09', text: '交货时间', dictCode: '' })
      fieldList.push({ type: 'string', value: 'query10', text: '发货库位', dictCode: '' })
      fieldList.push({ type: 'string', value: 'query11', text: '差货数量', dictCode: '' })
      fieldList.push({ type: 'string', value: 'query12', text: '剩余库存数量', dictCode: '' })
      fieldList.push({ type: 'string', value: 'query13', text: '冻结数量', dictCode: '' })
      this.superFieldList = fieldList
    }
  }
}
</script>
<style scoped>
@import '~@assets/less/common.less';
</style>