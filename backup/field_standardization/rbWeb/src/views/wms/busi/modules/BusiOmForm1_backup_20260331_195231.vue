<template>
  <div>
    <a-card style="margin-bottom: 10px" class="orderDetails">
      <div>
        <h2>{{ $t('订单信息') }}</h2>
        <h1>{{ $t('交易订单') }}：{{dataList.orderCode}}</h1>
        <div>{{ $t('备注') }}：{{dataList.remark}}</div>
        <div>{{ $t('物流订单') }}：{{dataList.billCode}}</div>
        <div>{{ $t('仓储订单') }}：{{dataList.warehouseCode}}</div>
        <div>{{ $t('配送订单') }}：{{dataList.transferCode}}</div>
        <div>{{ $t('供应商代码') }}：{{dataList.supCusCode}}</div>
      </div>
      <a-divider />
      <div>
        <h2>{{ $t('物流信息') }}</h2>
        <a-row>
          <a-col :span="12"> {{ $t('发货仓') }}： {{dataList.sendSite}}</a-col>
          <a-col :span="12"> {{ $t('物流订单创建时间') }}： {{dataList.registerDate}}</a-col>
        </a-row>
      </div>
      <a-divider />
      <div>
        <h2>{{ $t('交易订单信息') }}</h2>
        <a-row>
          <a-col :span="12"> {{ $t('销售渠道') }}：{{dataList.platformName}} </a-col>
          <a-col :span="12"> {{ $t('收货人') }}：{{dataList.acceptMan}} </a-col>
          <a-col :span="12"> {{ $t('店铺名称') }}：{{dataList.shopsName}} </a-col>
          <a-col :span="12"> {{ $t('手机') }}：{{dataList.acceptManPhone}} </a-col>
          <a-col :span="12"> {{ $t('订单金额') }}：{{dataList.payFee}} </a-col>
          <a-col :span="12"> {{ $t('收货地址') }}：{{dataList.imAddr}} </a-col>
          <a-col :span="12"> {{ $t('邮政编码') }}：{{dataList.acceptZipCode}} </a-col>
          <a-col :span="12"> {{ $t('交易单创建时间') }}：{{dataList.registerDate}} </a-col>
        </a-row>
      </div>
    </a-card>
    <a-card>
      <h2>{{ $t('物料货品信息') }}</h2>
      <a-table :columns="columns" :data-source="datas"> </a-table>
    </a-card>
  </div>
</template>

<script>
export default {
  name: 'BusiOmForm1',
  components: {},
  data() {
    return {
      // Operation guidance config (initially empty, loaded from backend)
      guidanceConfig: {},
      imgUrl: '',
      columns: [
        {
          title: this.$t('序号'),
          width: 90,
          align: 'center',
          customRender: (text, record, index) => `${index + 1}`,
        },
        {
          title: this.$t('物料ID'),
          dataIndex: 'outGoodsId',
          align: 'center',
          ellipsis: true,
        },
        {
          title: this.$t('货品名称'),
          dataIndex: 'goodsName',
          align: 'center',
          ellipsis: true,
        },
        {
          title: this.$t('货品ID'),
          dataIndex: 'goodsId',
          align: 'center',
          ellipsis: true,
        },
        {
          title: this.$t('货品金额'),
          dataIndex: 'goodsPrice',
          align: 'center',
          ellipsis: true,
        },
        {
          title: this.$t('计划出库数量'),
          align: 'center',
          dataIndex: 'goodsNumber',
          ellipsis: true,
        },
        // {
        //   title: '最小失效日期',
        //   align: 'center',
        //   dataIndex: 'address',
        //   ellipsis: true,
        // },
        // {
        //   title: '最大失效日期',
        //   align: 'center',
        //   dataIndex: 'address',
        //   ellipsis: true,
        // },
        // {
        //   title: 'SN',
        //   align: 'center',
        //   dataIndex: 'address',
        //   key: 'address7',
        //   ellipsis: true,
        // },
      ],
      datas: [
        {
          key: '1',
          name: 'John Brown',
          age: 32,
          address: 'New York No. 1',
          tags: ['nice', 'developer'],
        },
        {
          key: '2',
          name: 'Jim Green',
          age: 42,
          address: 'London No. 2',
          tags: ['loser'],
        },
        {
          key: '3',
          name: 'Joe Black',
          age: 32,
          address: 'Sidney No.',
          tags: ['cool', 'teacher'],
        },
      ],
      dataList:{}
    }
  },
  props: {
    //表单禁用
    disabled: {
      type: Boolean,
      default: false,
      required: false,
    },
    flag: 0,
  },

  watch: {},
  computed: {}  },
  async mounted() {
    // Dynamically load operation guidance config
    this.guidanceConfig = await loadGuidanceConfig('SRC_VIEWS_WMS_BUSI_MODULES_BUSIOMFORM1')
    
    // Keep original image loading logic
    getOperateList('src\views\wms\busi\modules\BusiOmForm1.vue').then((res) => {
      this.imgUrl = res
    })
  },
  created() {},
  mounted() {},
  methods: {
    detail(e) {
      this.dataList = e
      this.datas = e.orderGoodsTocs
      console.log(e, '=-=-=')
    },
  },
}
</script>

<style scoped>
h2 {
  font-weight: 700;
}
</style>