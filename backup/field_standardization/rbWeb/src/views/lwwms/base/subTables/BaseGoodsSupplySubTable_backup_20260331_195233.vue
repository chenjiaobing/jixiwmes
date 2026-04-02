<template>
  <e-table
    rowKey="id"
        headingCode="BaseGoodsSupplySubTable"
    size="middle"
    bordered
    :loading="loading"
    :columns="columns"
    :dataSource="dataSource"
    :pagination="false"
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

  </e-table>
</template>

<script>
  import { getAction } from '@api/manage'
  import { JeecgListMixin } from '@/mixins/JeecgListMixin'

  export default {
    name: 'BaseGoodsSupplySubTable',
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
        description: '供应商物料信息(子)内嵌列表',
        disableMixinCreated: true,
        loading: false,
        dataSource: [],
        columns: [
          // {
          //   title: this.$t('物料名称'),
          //   align: 'center',
          //   dataIndex: 'goodsName',
          // },
          // {
          //   title: this.$t('物料件号'),
          //   align: 'center',
          //   dataIndex: 'goodsNo',
          // },
          {
            title: this.$t('供应商代码'),
            align: 'center',
            dataIndex: 'supplyNo',
          },
          {
            title: this.$t('供应商名称'),
            align: 'center',
            dataIndex: 'supplyName',
          },
          {
            title: this.$t('检验类型'),
            align: 'center',
            dataIndex: 'mianjianType_dictText',
          },
           {
            title: this.$t('是否送检'),
            align: 'center',
            dataIndex: 'isSongjian_dictText',
          },
          {
            title: this.$t('是否带板'),
            align: 'center',
            dataIndex: 'isStack_dictText',
          },
          {
            title: this.$t('检验数量'),
            align: 'center',
            dataIndex: 'songjianNum',
          },
          {
            title: this.$t('库存上限'),
            align: 'center',
            dataIndex: 'maxStock',
          },
          {
            title: this.$t('库存下限'),
            align: 'center',
            dataIndex: 'minStock',
          },
          {
            title: this.$t('检验比例'),
            align: 'center',
            dataIndex: 'songjianBl',
          },
          {
            title: this.$t('供应商物料编码'),
            align: 'center',
            dataIndex: 'supplyGoodsNo',
          },
          {
            title: this.$t('堆码层数'),
            align: 'center',
            dataIndex: 'dmNum',
          },
          {
            title: this.$t('每层箱数'),
            align: 'center',
            dataIndex: 'dmBoxNum',
          },
          {
            title: this.$t('每箱数量'),
            align: 'center',
            dataIndex: 'eachDBoxNum',
          },
          // {
          //   title: this.$t('物料分类'),
          //   align: 'center',
          //   dataIndex: 'goodsType',
          // },
          {
            title: this.$t('有效开始时间'),
            align: 'center',
            dataIndex: 'actStartDate',
          },
          {
            title: this.$t('有效结束时间'),
            align: 'center',
            dataIndex: 'actEndDate',
          },
          {
            title: this.$t('物料供应商附件'),
            align: 'center',
            dataIndex: 'goodsSupplyFileId',
            scopedSlots: { customRender: 'fileSlot' },
          },
        ],
        url: {
          listByMainId: '/base/baseGoods/queryBaseGoodsSupplyByMainId',
        },
      }
    },
    watch: {
      record: {
        immediate: true,
        handler() {
          if (this.record != null) {
            this.loadData(this.record)
          }
        }
      }
    },
    methods: {

      loadData(record) {
        this.loading = true
        this.dataSource = []
        getAction(this.url.listByMainId, {
          id: record.goodsNo
        }).then((res) => {
          if (res.success) {
            this.dataSource = res.result.records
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
