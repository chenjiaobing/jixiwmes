<template>
  <a-card :bordered="false">
    <!-- 查询区域 -->
    <!-- <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter.native="searchQuery">
        <a-row :gutter="24">
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('关联单号')">
              <a-input :placeholder="$t('请输入关联单号')" v-model="queryParam.linkNo"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <span style="float: left;overflow: hidden;" class="table-page-search-submitButtons">
              <a-button type="primary" @click="searchQuery" icon="search">{{ $t('查询') }}</a-button>
              <a-button type="primary" @click="searchReset" icon="reload" style="margin-left: 8px">{{ $t('重置') }}</a-button>
            </span>
          </a-col>
        </a-row>
      </a-form>
    </div> -->
    <!-- table区域-begin -->
    <div>
      <a-table ref="table" size="middle" bordered rowKey="id" :columns="columns" :dataSource="dataSource"
        :pagination="false" :loading="loading" class="j-table-force-nowrap">
      </a-table>
    </div>
  </a-card>
</template>

<script>
import { getAction } from '@/api/manage'
import { JeecgListMixin } from '@/mixins/JeecgListMixin'

export default {
  name: 'BusiTaskImList1',
  components: {},
  mixins:[JeecgListMixin],
  data() {
    return {
      description: '任务-越库任务',
      // 表头
      columns: [],
    }
  },
  created() {
    this.loading = true
    this.loadData()
    this.gettableList()
  },
  computed: {
    importExcelUrl: function () {
      return `${window._CONFIG['domianURL']}/${this.url.importExcelUrl}`
    }
  },
  methods: {
    loadData(arg) {
      getAction("/busi/busiOm/getTableListInfo").then((res) => {
        if (res.success) {
          console.log(res,'loadData');
          this.dataSource = res.result
        }
        this.loading = false
      })
    },

    gettableList(){
      getAction("/busi/busiOm/getTableList").then((res) => {
        if (res.success) {
          console.log(res.result,"gettableList");
          let arr = []
          res.result.map((item,index)=>{
            arr.push({
              title: this.$t(item.titel),
              align: "center",
              dataIndex:  item.key
            })
          })
          this.columns = arr
        }
      })
    }

  }
}
</script>
<style scoped lang="less">
@import '~@assets/less/common.less';

.ant-table-row-cell-break-word {
  text-align: center;
}
</style>
