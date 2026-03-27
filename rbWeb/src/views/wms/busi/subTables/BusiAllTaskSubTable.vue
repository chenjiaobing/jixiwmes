<template>
  <a-table
    bordered
    :loading="loading"
    :columns="columns"
    size="middle"
    :data-source="dataSource"
    :pagination="false"
    childrenColumnName="sonTrees"
    :show-header="false"
    rowKey="query02"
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
    name: 'BusiAllTaskSubTable',
    mixins: [JeecgListMixin],
    props: {
      record: {
        type: Object,
        default: null,
      }
    },
    data() {
      return {
        description: '全部在线任务内嵌树形列表',
        disableMixinCreated: true,
        loading: false,
        dataSource: [],
        columns: [      
          {
            title: 'Query02',
            dataIndex: 'query02',
            key: 'query02',
          }
        ],
        url: {
          treeTaskImMenu: '/busi/busiTaskIm/treeTaskImMenu',
        }
      }
    },
    created() {
      this.loadData()
    },
    
    methods: {
      loadData() {
        this.loading = true
        getAction(this.url.treeTaskImMenu).then((res) => {
          if (res.success) {
            this.dataSource = res.result
            // console.log(166, this.dataSource,'--------------')
          }
        }).finally(() => {
          this.loading = false
        })
      },
    },
  }
  
</script>

<style scoped>

</style>
