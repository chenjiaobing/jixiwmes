import '@/assets/less/TableExpand.less'
import { mixinDevice } from '@/utils/mixin'
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import BaseBinModal from './modules/BaseBinModal'
import BaseBinListMark from '@/views/wms/base/modules/BaseBinListMark'
import { filterMultiDictText } from '@/components/dict/JDictSelectUtil'
import { getOperateList } from '@/api/manage'
import OperateGuidance from '@/components/OperateGuidance'
import { loadGuidanceConfig } from '@/config/operateGuidance'

export default {
  name: 'BaseBinList',
  mixins: [JeecgListMixin, mixinDevice],
  components: {
    BaseBinModal,
    BaseBinListMark,
    OperateGuidance,
  },
  data() {
    return {
      // 操作指引配置（初始为空，从后端加载）
      guidanceConfig: {},
      description: '仓位定义管理页面',
      // 表头
      columns: [
        // {
        //   title: '#',
        //   dataIndex: '',
        //   key:'rowIndex',
        //   width:60,
        //   align:"center",
        //   customRender:function (t,r,index) {
        //     return parseInt(index)+1;
        //   }
        // },
        {
          title: this.$t('仓库代码'),
          align: 'center',
          dataIndex: 'whNo_dictText',
        },
        {
          title: this.$t('仓库名称'),
          align: 'center',
          dataIndex: 'whName',
        },
        {
          title: this.$t('存储类型名称'),
          align: 'center',
          dataIndex: 'goodsStorTypeNo_dictText',
        },
        {
          title: this.$t('库位编码'),
          align: 'center',
          dataIndex: 'binNo',
        },
        {
          title: this.$t('库位条码'),
          align: 'center',
          dataIndex: 'binBarCode',
        },

        {
          title: this.$t('最大重量'),
          align: 'center',
          dataIndex: 'maxWeight',
        },
        {
          title: this.$t('最大托盘数'),
          align: 'center',
          dataIndex: 'maxTray',
        },
        {
          title: this.$t('长(cm)'),
          align: 'center',
          dataIndex: 'longs',
        },
        {
          title: this.$t('宽(cm)'),
          align: 'center',
          dataIndex: 'widths',
        },
        {
          title: this.$t('高(cm)'),
          align: 'center',
          dataIndex: 'heighs',
        },
        {
          title: this.$t('最大体积'),
          align: 'center',
          dataIndex: 'maxVolume',
        },
        {
          title: this.$t('停用'),
          align: 'center',
          dataIndex: 'stopUsing',
        },
        {
          title: this.$t('动线'),
          align: 'center',
          dataIndex: 'moveLine',
        },
        {
          title: this.$t('电子标签ID'),
          align: 'center',
          dataIndex: 'rfid',
        },
        {
          title: this.$t('最小批量'),
          align: 'center',
          dataIndex: 'minBatch',
        },
        {
          title: this.$t('最大批量'),
          align: 'center',
          dataIndex: 'maxBatch',
        },
        {
          title: this.$t('入库口'),
          align: 'center',
          dataIndex: 'grEntrance',
        },
        {
          title: this.$t('出库口'),
          align: 'center',
          dataIndex: 'giExit',
        },
        {
          title: this.$t('仓位组别'),
          align: 'center',
          dataIndex: 'binGroup',
        },
        {
          title: this.$t('X坐标'),
          align: 'center',
          dataIndex: 'axisX',
        },
        {
          title: this.$t('Y坐标'),
          align: 'center',
          dataIndex: 'axisY',
        },
        {
          title: this.$t('Z坐标'),
          align: 'center',
          dataIndex: 'axisZ',
        },
        // {
        //   title: this.$t('定位id'),
        //   align: 'center',
        //   dataIndex: 'gpsId',
        // },
        // {
        //   title: this.$t('X0坐标'),
        //   align: 'center',
        //   dataIndex: 'axisX0',
        // },
        // {
        //   title: this.$t('Y0坐标'),
        //   align: 'center',
        //   dataIndex: 'axisY0',
        // },
        // {
        //   title: this.$t('Z0坐标'),
        //   align: 'center',
        //   dataIndex: 'axisZ0',
        // },
        // {
        //   title: this.$t('X1坐标'),
        //   align: 'center',
        //   dataIndex: 'axisX1',
        // },
        // {
        //   title: this.$t('Y1坐标'),
        //   align: 'center',
        //   dataIndex: 'axisY1',
        // },
        // {
        //   title: this.$t('Z1坐标'),
        //   align: 'center',
        //   dataIndex: 'axisZ1',
        // },
        {
          title: this.$t('操作'),
          dataIndex: 'action',
          align: 'center',
          fixed: 'right',
          scopedSlots: { customRender: 'action' },
        },
      ],
      url: {
        list: '/base/baseBin/list',
        delete: '/base/baseBin/delete',
        deleteBatch: '/base/baseBin/deleteBatch',
        exportXlsUrl: '/base/baseBin/exportXls',
        importExcelUrl: 'base/baseBin/importExcel',
      },
      dictOptions: {},
      superFieldList: [],
    }
  },
  async mounted() {
    // 动态加载操作指引配置
    this.guidanceConfig = await loadGuidanceConfig('BASE')
  },
  created() {
    this.getSuperFieldList()
  },
  computed: {
    importExcelUrl: function () {
      return `${window._CONFIG['domianURL']}/${this.url.importExcelUrl}`
    },
  },
  methods: {
    handlePrint(e) {
      if (this.selectedRowKeys.length < 1) {
        this.$message.warning(this.$t('请选择一条记录!'))
        return
      }
      let ids = this.selectedRowKeys.join(',')
      this.selectionRows.map((item, index) => {
        // item.goodsId = item.goodsCode
        item.eachBox = item.baseGoodscount
        item.goodsCode = item.goodsId
        item.proData = item.createTime
      })
      let data = {
        list: this.selectionRows,
        type: e,
        // param: {
        //   id: ids,
        //   type: e,
        //   pageType: 'SHDJ',
        // },
      }
      this.$refs.BaseBinListMark.onShow(data)
    },
    initDictConfig() {},
    getSuperFieldList() {
      let fieldList = []
      fieldList.push({
        type: 'sel_search',
        value: 'whNo',
        text: '仓库代码',
        dictTable: 'conf_wh',
        dictText: 'warehouseCode',
        dictCode: 'warehouseCode',
      })
      fieldList.push({
        type: 'sel_search',
        value: 'goodsStorTypeNo',
        text: '存储类型代码',
        dictTable: 'conf_stor_type',
        dictText: 'stor_type_no',
        dictCode: 'stor_type_no',
      })
      fieldList.push({ type: 'string', value: 'binNo', text: '库位编码', dictCode: '' })
      fieldList.push({ type: 'string', value: 'binBarCode', text: '库位条码', dictCode: '' })
      fieldList.push({ type: 'string', value: 'binType', text: '库位类型', dictCode: '' })
      fieldList.push({ type: 'string', value: 'binAttr', text: '库位属性', dictCode: '' })
      fieldList.push({ type: 'string', value: 'prodAttr', text: '产品属性', dictCode: '' })
      fieldList.push({ type: 'string', value: 'maxWeight', text: '最大重量', dictCode: '' })
      fieldList.push({ type: 'string', value: 'maxTray', text: '最大托盘数', dictCode: '' })
      fieldList.push({ type: 'BigDecimal', value: 'longs', text: '长(cm)', dictCode: '' })
      fieldList.push({ type: 'BigDecimal', value: 'widths', text: '宽(cm)', dictCode: '' })
      fieldList.push({ type: 'BigDecimal', value: 'heighs', text: '高(cm)', dictCode: '' })
      fieldList.push({ type: 'string', value: 'maxVolume', text: '最大体积', dictCode: '' })
      fieldList.push({ type: 'int', value: 'stopUsing', text: '停用', dictCode: '' })
      fieldList.push({ type: 'string', value: 'moveLine', text: '动线', dictCode: '' })
      fieldList.push({ type: 'string', value: 'rfid', text: '电子标签ID', dictCode: '' })
      fieldList.push({ type: 'string', value: 'minBatch', text: '最小批量', dictCode: '' })
      fieldList.push({ type: 'string', value: 'maxBatch', text: '最大批量', dictCode: '' })
      fieldList.push({ type: 'string', value: 'grEntrance', text: '入库口', dictCode: '' })
      fieldList.push({ type: 'string', value: 'giExit', text: '出库口', dictCode: '' })
      fieldList.push({ type: 'string', value: 'binGroup', text: '仓位组别', dictCode: '' })
      fieldList.push({ type: 'string', value: 'axisX', text: 'X坐标', dictCode: '' })
      fieldList.push({ type: 'string', value: 'axisY', text: 'Y坐标', dictCode: '' })
      fieldList.push({ type: 'string', value: 'axisZ', text: 'Z坐标', dictCode: '' })
      // fieldList.push({ type: 'string', value: 'gpsId', text: '定位id', dictCode: '' })
      // fieldList.push({ type: 'string', value: 'axisX0', text: 'X0坐标', dictCode: '' })
      // fieldList.push({ type: 'string', value: 'axisY0', text: 'Y0 坐标', dictCode: '' })
      // fieldList.push({ type: 'string', value: 'axisZ0', text: 'Z0 坐标', dictCode: '' })
      // fieldList.push({ type: 'string', value: 'axisX1', text: 'X1 坐标', dictCode: '' })
      // fieldList.push({ type: 'string', value: 'axisY1', text: 'Y1 坐标', dictCode: '' })
      // fieldList.push({ type: 'string', value: 'axisZ1', text: 'Z1 坐标', dictCode: '' })
      this.superFieldList = fieldList
    }
  },
  async mounted() {
    // 动态加载操作指引配置
    this.guidanceConfig = await loadGuidanceConfig('BASE')
  }
}
</script>
<style scoped>
@import '~@assets/less/common.less';
</style>