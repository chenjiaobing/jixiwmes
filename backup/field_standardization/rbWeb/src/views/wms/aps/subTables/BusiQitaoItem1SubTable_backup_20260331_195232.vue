<template>
  <a-table
    rowKey="id"
    size="middle"
    bordered
    :loading="loading"
    :columns="columns"
    :dataSource="dataSource"
    :pagination="ipagination"
    @change="handleTableChange"
  >

    <template slot="htmlSlot" slot-scope="text">
      <div v-html="text"></div>
    </template>

    <template slot="imgSlot" slot-scope="text">
      <div style="font-size: 12px;font-style: italic;">
        <span v-if="!text">{{$t('无图片')}}</span>
        <img v-else :src="getImgView(text)" alt="" style="max-width:80px;height:25px;"/>
      </div>
    </template>

    <template slot="fileSlot" slot-scope="text">
      <span v-if="!text" style="font-size: 12px;font-style: italic;">{{$t('无文件')}}</span>
      <a-button
              v-else
              ghost
              type="primary"
              icon="download"
              size="small"
              @click="downloadFile(text)"
      >
        <span>{{$t('下载')}}</span>
      </a-button>
    </template>

  </a-table>
</template>

<script>
  import { getAction } from '@api/manage'
  import { JeecgListMixin } from '@/mixins/JeecgListMixin'

  export default {
    name: 'BusiQitaoItem1SubTable',
    mixins: [JeecgListMixin],
    props: {
      record: {
        type: Object,
        default: null,
      }
    },
    data() {
      return {
      // Operation guidance config (initially empty, loaded from backend)
      guidanceConfig: {},
      imgUrl: '',
        description: '需求详情内嵌列表',
        disableMixinCreated: true,
        loading: false,
        dataSource: [],
        columns: [
          {
            title: this.$t('齐套编号'),
            align: 'center',
            dataIndex: 'qtmNo',
          },
          {
            title: this.$t('齐套状态'),
            align: 'center',
            dataIndex: 'qtStatus'
          },
          {
            title: this.$t('物料件号'),
            align: 'center',
            dataIndex: 'goodsNo',
          },
          {
            title: this.$t('物料名称'),
            align: 'center',
            dataIndex: 'goodsName',
          },
          {
            title: this.$t('供应商'),
            align: 'center',
            dataIndex: 'suplyCode',
          },
          {
            title: this.$t('供应商名称'),
            align: 'center',
            dataIndex: 'suplyName',
          },
          {
            title: this.$t('单个需求量'),
            align: 'center',
            dataIndex: 'unitNum',
          },
          {
            title: this.$t('总需求量'),
            align: 'center',
            dataIndex: 'totalNum',
          },


          {
            title: this.$t('占用数量'),
            align: 'center',
            dataIndex: 'zyNum',
          },
          {
            title: this.$t('套数'),
            align: 'center',
            dataIndex: 'qtNum',
          },
          {
            title: this.$t('单位'),
            align: 'center',
            dataIndex: 'unit',
          },
          {
            title: this.$t('仓位需求'),
            align: 'center',
            dataIndex: 'cwNum',
          },
          {
            title: this.$t('盛具需求'),
            align: 'center',
            dataIndex: 'sjNum',
          },
          {
            title: this.$t('工时需求'),
            align: 'center',
            dataIndex: 'gsNum',
          },
          {
            title: this.$t('需求编号'),
            align: 'center',
            dataIndex: 'xuqiuId',
          },
        ],
        url: {
          listByMainId: '/aps/busiQitaoMain/queryBusiQitaoItem1ByMainId',
        },
      }
    },
    watch: {
      record: {
        immediate: true,
        handler() {
          if (this.record != null) {
            this.mainId = this.record.id
            this.loadData(1)
          }
        }
      }
    },
    methods: {

    loadData(arg,record) {
      if(!this.url.listByMainId){
        this.$message.error("请设置url.list属性!")
        return
      }
      //加载数据 若传入参数1则加载第一页的内容
      if (arg === 1) {
        this.ipagination.current = 1;
      }
      var params = this.getQueryParams();//查询条件
      params.id = this.mainId
      this.loading = true;
      getAction(this.url.listByMainId, params).then((res) => {
        if (res.success) {
          //update-begin---author:zhangyafei    Date:20201118  for：适配不分页的数据列表------------
          this.dataSource = res.result.records || res.result;
          if(res.result.total)
          {
            this.ipagination.total = res.result.total;
          }
          //update-end---author:zhangyafei    Date:20201118  for：适配不分页的数据列表------------
        }
        if(res.code===510){
          this.$message.warning(res.message)
        }
        this.loading = false;
      })
    },

    },
  }
</script>

<style scoped>

</style>
