<template>
  <e-table
    rowKey="id"
        headingCode="BaseGoodsTransportStorSubTable"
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
    name: 'BaseGoodsTransportStorSubTable',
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
        description: '物料运输仓位信息(子)内嵌列表',
        disableMixinCreated: true,
        loading: false,
        dataSource: [],
        columns: [
          {
            title: this.$t('存储类型'),
            align: 'center',
            dataIndex: 'storTypeNo',
          },
          {
            title: this.$t('存储类型名称'),
            align: 'center',
            dataIndex: 'storTypeName',
          },
          {
            title: this.$t('SNP'),
            align: 'center',
            dataIndex: 'transportNum1',
          },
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
            title: this.$t('供应商物料编码'),
            align: 'center',
            dataIndex: 'supplyGoodsNo',
          },
          // {
          //   title: this.$t('装运设备数量1'),
          //   align: 'center',
          //   dataIndex: 'transportNum1',
          // },
          {
            title: this.$t('单位'),
            align: 'center',
            dataIndex: 'transportUnit1_dictText'
          },
          {
            title: this.$t('盛具类型'),
            align: 'center',
            dataIndex: 'transportName1'
          },
          {
            title: this.$t('存放区域'),
            align: 'center',
            dataIndex: 'fixedBin'
          },
          // {
          //   title: this.$t('设备名称1'),
          //   align: 'center',
          //   dataIndex: 'transportName1',
          // },
          // {
          //   title: this.$t('装运设备数量2'),
          //   align: 'center',
          //   dataIndex: 'transportNum2',
          // },
          // {
          //   title: this.$t('单位2'),
          //   align: 'center',
          //   dataIndex: 'transportUnit2_dictText'
          // },
          // {
          //   title: this.$t('设备名称2'),
          //   align: 'center',
          //   dataIndex: 'transportName2',
          // },
          // {
          //   title: this.$t('装运设备数量3'),
          //   align: 'center',
          //   dataIndex: 'transportNum3',
          // },
          // {
          //   title: this.$t('单位3'),
          //   align: 'center',
          //   dataIndex: 'transportUnit3_dictText'
          // },
          // {
          //   title: this.$t('设备名称3'),
          //   align: 'center',
          //   dataIndex: 'transportName3',
          // },
          // {
          //   title: this.$t('固定仓位'),
          //   align: 'center',
          //   dataIndex: 'fixedBin_dictText'
          // },
          {
            title: this.$t('仓位上限'),
            align: 'center',
            dataIndex: 'maxBin',
          },
          {
            title: this.$t('仓位下限'),
            align: 'center',
            dataIndex: 'minBin',
          },
          {
            title: this.$t('控制数量'),
            align: 'center',
            dataIndex: 'controlNum',
          },
          {
            title: this.$t('补充数量'),
            align: 'center',
            dataIndex: 'repNum',
          },
          {
            title: this.$t('取整数量'),
            align: 'center',
            dataIndex: 'intNum',
          },
          {
            title: this.$t('仓储附件'),
            align: 'center',
            dataIndex: 'goodsFileId',
            scopedSlots: { customRender: 'fileSlot' },
          },
          {
            title: this.$t('是否需要打印条码'),
            align: 'center',
            dataIndex: 'barCode_dictText'
          },
        ],
        url: {
          listByMainId: '/base/baseGoods/queryBaseGoodsTransportStorByMainId',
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
