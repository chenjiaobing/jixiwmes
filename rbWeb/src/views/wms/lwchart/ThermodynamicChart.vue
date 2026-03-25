<template>
  <a-card :bordered="false">
    <!-- 查询区域 -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter.native="searchQuery">
        <a-row :gutter="24">
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('仓库编号')">
              <a-input :placeholder="$t('请输入仓库编号')" v-model="queryParam.query02"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item :label="$t('日期范围')">
              <a-range-picker
                v-model="queryParam.query20"
                format="YYYY-MM-DD"
                @change="
                  (e, mode) => {
                    pickerChange(e, mode)
                  }
                "
              />
            </a-form-item>
          </a-col>

          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <span style="float: left; overflow: hidden" class="table-page-search-submitButtons">
              <a-button type="primary" @click="getList" icon="search">{{ $t('查询') }}</a-button>
              <a-button type="primary" @click="searchReset" icon="reload" style="margin-left: 8px">{{ $t('重置') }}</a-button>
              <a-button type="primary" @click="ISreli = !ISreli" style="margin-left: 8px">{{ $t('切换') }}</a-button>
            </span>
          </a-col>
        </a-row>
      </a-form>
    </div>
    <div class="ChartBo" >
      <a-spin :spinning="confirmLoading">
        <a-card style="width:100%;padding: 0;" v-if="dataList.length != 0">
          <div class="ChartBoT">
            <div v-for="(item,index) in dataList" :key="index" :style="{background: `rgb(255, 0, 0,${item.query04/1000})`}">
              {{ ISreli?item.query02:Number(item.query04) }}
            </div>
          </div>
        </a-card>
        <a-card style="width:100%;height:300px;padding-top: 100px;" v-else>
          <a-empty />
        </a-card>
      </a-spin>
    </div>
  </a-card>
</template>

<script>
import '@/assets/less/TableExpand.less'
import { getAction } from '@/api/manage'

export default {
  name: 'ThermodynamicChart',
  components: {},
  data() {
    return {
      description: '热力图',
      dataList: [],
      confirmLoading: false,
      queryParam: {},
      ISreli: false
    }
  },
  created() {
  },
  computed: {
    importExcelUrl: function() {
      return `${window._CONFIG.domianURL}/${this.url.importExcelUrl}`
    }
  },
  methods: {
    searchReset() {
      this.queryParam = { query02: this.queryParam.query02 }
      this.getList()
    },
    pickerChange(e, mode, key) {
      console.log(mode)
      this.queryParam.query04 = mode[0] ? mode[0] : null
      this.queryParam.query05 = mode[1] ? mode[1] : null
    },
    getList() {
      if (!this.queryParam.query02) return this.$message.error('仓库不能为空')
      this.confirmLoading = true
      this.queryParam.listType = 'RE_LI_TU_LIST'
      getAction('/base/lwpdaGapi/getList', this.queryParam).then((res) => {
        this.dataList = res.result.records
        this.confirmLoading = false
      })
    }
  }
}
</script>
<style scoped>
@import '~@assets/less/common.less';
.ChartBo{
  width: 100%;
}
.ChartBoT{
  width: 100%;
  display: flex;
  flex-wrap: wrap;
}
.ChartBoT div{
  width: 100px;
  height: 30px;
  margin: 2px;
  text-align: center;
  line-height: 30px;
  background: rgb(255, 0, 0,1);
}
.ChartBo /deep/ .ant-card-body{
  padding: 0;
}
</style>
