<template>
  <a-card :bordered='false'>
    <OperateGuidance :wfUrl='imgUrl'></OperateGuidance>
    <!-- 查询区域 -->
    <!-- 查询区域-END -->
    <!-- 操作按钮区域 -->
    <div class='table-operator'>
<!--      <a-button type='primary' icon='download' @click="handleExportXls('盘点报表')">{{ $t('导出') }}</a-button>-->
      <!--     <a-button type='primary' icon='download' @click="handleExportXls('叉板在库库存')">{{ $t('导出') }}</a-button>-->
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
      <a-progress :percent="percent" />
      <a-spin :spinning="loading">
        <table border='1' class='tableOperator'>
          <tr>
            <th style='width: 100px'>贩卖计划</th>
            <th colspan='2' class="diagonal-line" style='width:100px'>
              <span class='spz'>产品组</span>
              <span class='rq'>日期</span>
            </th>
            <th v-for='item in totalDaysInMonth' class='tableOperator_td'>{{item}}</th>
          </tr>

          <tr v-if='dataList.length != 0' v-for='(item,index) in dataList' :key='index'>
            <td style='width:100px'></td>
            <td style='width:50px' v-if="shouldMerge(index)" :rowspan="getRowspan(index)">{{item.SPZ}}</td>
            <td style='width:50px'>{{item.type}}</td>
            <td v-for='v in totalDaysInMonth' class='tableOperator_td'>{{Number(item['query' + v]) }}</td>
          </tr>
        </table>
      </a-spin>
    </div>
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
  name: 'SXOnlineFive',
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
      percent:0,
      totalDaysInMonth:0,
      dataList:[],
      // /* 分页参数 */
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
      disableMixinCreated: false,
      description: 'SXOnlineFive',
      isAddPoint: false,
      imgUrl: '',
      loading:false,
      /* 排序参数 */
      isorter: {
        column: 'query01',
        order: 'asc'
      },
      // 表头
      columns: [],
      url: {
        list: '/busi/sxBusiStock/queryOnlineFiveList',
      },
      dictOptions: {},
      superFieldList: []
    }
  },
  created() {
    var currentDate = new Date();
    var currentYear = currentDate.getFullYear();
    var currentMonth = currentDate.getMonth() + 1; // 月份从0开始，所以要加1
    var nextMonthDate = new Date(currentYear, currentMonth, 0);
    var totalDaysInMonth = nextMonthDate.getDate();
    this.totalDaysInMonth = totalDaysInMonth
  },
  computed: {},
  methods: {
    shouldMerge(index) {
      if (index === 0) return true; // 总是合并第一行
      return this.dataList[index].SPZ !== this.dataList[index - 1].SPZ;
    },
    getRowspan(index) {
      let count = 1;
      while (index + count < this.dataList.length && this.dataList[index].SPZ === this.dataList[index + count].SPZ) {
        count++;
      }
      return count;
    },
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
          link.setAttribute('download', '盘点库存表' + '.xls')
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
    loadData(arg) {

      let percent = 0
      var randomNumber = Math.floor(Math.random() * (97 - 77 + 1)) + 77;
      let tame = setInterval(()=> {
        this.percent = percent++
        console.log(this.percent)
        if(percent == randomNumber) {
          clearInterval(tame)
        }
      }, 200);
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
          console.log(res,'----------------aaaa')
          let arr = []
          res.result.map((item,index)=>{
            item.data.map(v=>{
              arr.push(v)
            })
          })
          this.dataList = arr
          this.percent = 100
        }
        if (res.code === 510) {
          this.$message.warning(res.message)
        }
        clearInterval(tame)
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
/deep/.ant-table-tbody .red {
    background-color: #dc5656 !important;
}

/deep/.ant-table-tbody .huangshe {
    background-color: rgba(246, 246, 42, 0.2) !important;
}
.tableOperator{
  width: 100%;
}
td{
  text-align: center;
  height: 30px;
  line-height:14px ;
  font-size: 12px;
}
th{
  text-align: center;
  line-height:45px ;
}
.tableOperator_td{
  width: 45px;
  white-space: normal;
  overflow-wrap: break-word;
  word-break: break-word;
}
.diagonal-line {
  position: relative;
}
.spz{
  position: absolute;
  line-height: 10px;
  bottom: 5px;
  left: 5px;
}

.rq{
  position: absolute;
  right: 5px;
  line-height: 10px;
  top: 5px;
}
.diagonal-line::before {
  content: "";
  position: absolute;
  top: 22px;
  left: 0;
  width: 100%;
  height:1px;
  border-top: 1px solid black; /* 设置线条样式 */
  transform: rotate(20deg); /* 将线条旋转成对角线 */
}
</style>

