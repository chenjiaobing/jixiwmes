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
    name: 'BusiQitaoItem2SubTable',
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
        description: '齐套详情内嵌列表',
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
            dataIndex: 'materialCode',
          },
          {
            title: this.$t('物料名称'),
            align: 'center',
            dataIndex: 'materialName',
          },
          {
            title: this.$t('存储类型编码'),
            align: 'center',
            dataIndex: 'storTypeNo',
          },
          {
            title: this.$t('存储类型描述'),
            align: 'center',
            dataIndex: 'storTypeName',
          },
          {
            title: this.$t('库存类型'),
            align: 'center',
            dataIndex: 'storageType',
          },
          {
            title: this.$t('储位'),
            align: 'center',
            dataIndex: 'storageCode',
          },
          {
            title: this.$t('托盘号'),
            align: 'center',
            dataIndex: 'stackNo',
          },
          {
            title: this.$t('供应商'),
            align: 'center',
            dataIndex: 'supplierCode',
          },
          {
            title: this.$t('供应商名称'),
            align: 'center',
            dataIndex: 'supplierName',
          },
          {
            title: this.$t('仓库代码'),
            align: 'center',
            dataIndex: 'whNo',
          },
          {
            title: this.$t('库存数量'),
            align: 'center',
            dataIndex: 'stockNum',
          },
          {
            title: this.$t('可用数量'),
            align: 'center',
            dataIndex: 'useableNum',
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
            title: this.$t('齐套数量'),
            align: 'center',
            dataIndex: 'qtNum',
          },
          {
            title: this.$t('单位'),
            align: 'center',
            dataIndex: 'unit',
          },
          {
            title: this.$t('需求编号'),
            align: 'center',
            dataIndex: 'xuqiuId',
          },
        ],
        url: {
          listByMainId: '/aps/busiQitaoMain/queryBusiQitaoItem2ByMainId',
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
