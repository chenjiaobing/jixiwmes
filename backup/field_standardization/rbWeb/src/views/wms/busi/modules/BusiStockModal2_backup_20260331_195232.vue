<template>
  <j-modal
    :maskClosable="false"
    :title="title"
    :width="width"
    :visible="visible"
    switchFullscreen
    @ok="handleOk"
    @cancel="close"
    :cancelText="$t('关闭')"
  >
    <e-table ref="table" size="middle" :scroll="{ x: true }" bordered rowKey="omsOrderid" :columns="columns"
        :dataSource="dataSource" :pagination="ipagination" :loading="loading" @change="handleTableChange">
        <template slot="htmlSlot" slot-scope="text">
          <div v-html="text"></div>
        </template>
        <template slot="imgSlot" slot-scope="text">
          <span v-if="!text" style="font-size: 12px;font-style: italic;">{{ $t('无图片') }}</span>
          <img v-else :src="getImgView(text)" height="25px" alt
            style="max-width:80px;font-size: 12px;font-style: italic;" />
        </template>
        <template slot="fileSlot" slot-scope="text">
          <span v-if="!text" style="font-size: 12px;font-style: italic;">{{ $t('无文件') }}</span>
          <a-button v-else :ghost="true" type="primary" icon="download" size="small" @click="downloadFile(text)"
            v-has="'admin:kcxxDwLoad'">{{ $t('下载') }}</a-button>
        </template>
        <span  slot="OccupiedNum" slot-scope="text, record" >
          <a @click="handleDetail3(record)">{{text}}</a>
        </span>
        <span slot="action" slot-scope="text, record">
          <a @click="handleDetail2(record)">{{ $t('详情') }}</a>
        </span>
      </e-table>
  </j-modal>
</template>

<script>
import { getAction } from '@/api/manage'
import OperateGuidance from '@/components/OperateGuidance'
import { loadGuidanceConfig } from '@/config/operateGuidance'
export default {
  name: 'BusiStockModal',
  data() {
    return {
      // Operation guidance config (initially empty, loaded from backend)
      guidanceConfig: {},
      imgUrl: '',
      title: '库存流水',
      width: 1200,
      visible: false,
      loading:false,
      columns:[
        {
          title:this.$t('SKU'),
          align:"center",
          dataIndex: 'goodsNo'
        },
        {
          title:this.$t('原数'),
          align:"center",
          dataIndex: 'completeNum'
        },
        {
          title:this.$t('类型'),
          align:"center",
          dataIndex: 'linkType'
        },
        {
          title:this.$t('变化'),
          align:"center",
          dataIndex: 'taskNum'
        },
        {
          title:this.$t('剩余数'),
          align:"center",
          dataIndex: 'confirmNum'
        },
        {
          title:this.$t('关联单号'),
          align:"center",
          dataIndex: 'omsOrderid'
        },
        {
          title:this.$t('操作时间'),
          align:"center",
          dataIndex: 'createTime'
        },
      ],
      dataSource:[],
      queryParam:{},
      url:{
        list:'/busi/busiStockHis/getStockHisNum'
      },
      /* 分页参数 */
      ipagination:{
        current: 1,
        pageSize: 10,
        pageSizeOptions: ['10', '30', '50', '100'],
        showTotal: (total, range) => {
          return range[0] + "-" + range[1] + this.$t(' 共 ') + total + this.$t(' 条')
        },
        showQuickJumper: true,
        showSizeChanger: true,
        total: 0
      },
    }
  },
  methods: {
    handleTableChange(pagination, filters, sorter) {
      //分页、排序、筛选变化时触发
      //TODO 筛选
      if (Object.keys(sorter).length > 0) {
        this.isorter.column = sorter.field;
        this.isorter.order = "ascend" == sorter.order ? "asc" : "desc"
      }
      this.ipagination = pagination;
      this.loadData();
    },
    open(e) {
      console.log(e);
      this.title = '库存流水-' + e.barCode + '-' + e.suplyCode
      this.visible = true
      this.queryParam.goodsNo = e.goodsNo
      this.loadData();
    },
    close() {
      this.$emit('close')
      this.visible = false
    },
    handleOk() {
      this.close()
    },
    loadData(arg) {
      if(!this.url.list){
        this.$message.error("请设置url.list属性!")
        return
      }
      //加载数据 若传入参数1则加载第一页的内容
      if (arg === 1) {
        this.ipagination.current = 1;
      }
      var params = this.queryParam;//查询条件
      params.pageNo = this.ipagination.current
      params.pageSize = this.ipagination.pageSize
      this.loading = true;
      getAction(this.url.list, params).then((res) => {
        if (res.success) {
          this.dataSource = res.result.records || res.result;
          if(res.result.total)
          {
            this.ipagination.total = res.result.total;
          }
        }
        if(res.code===510){
          this.$message.warning(res.message)
        }
        this.loading = false;
      })
    },
  }
}
</script>