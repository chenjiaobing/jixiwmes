<template>
  <a-card>
    <e-table
      rowKey="id"
      size="middle"
      headingCode="BusiOmInfoSubTable"
      bordered
      :loading="loading"
      :columns="columns"
      :dataSource="dataSource"
      :pagination="false"
    >
      <template slot="action" slot-scope="text, record">
        <a-popconfirm title="确定取消出库吗?" @confirm="() => cancelPlan(record)">
          <a>取消出库</a>
        </a-popconfirm>
      </template>
      <template slot="htmlSlot" slot-scope="text">
        <div v-html="text"></div>
      </template>

      <template slot="imgSlot" slot-scope="text">
        <div style="font-size: 12px; font-style: italic">
          <span v-if="!text">{{ $t('无图片') }}</span>
          <img v-else :src="getImgView(text)" alt="" style="max-width: 80px; height: 25px" />
        </div>
      </template>

      <template slot="fileSlot" slot-scope="text">
        <span v-if="!text" style="font-size: 12px; font-style: italic">{{ $t('无文件') }}</span>
        <a-button v-else ghost type="primary" icon="download" size="small" @click="downloadFile(text)">
          <span>{{ $t('下载') }}</span>
        </a-button>
      </template>
    </e-table>

    <a-modal
      :visible="visible1"
      :title="$t('取消计划')"
      @ok="handelModal"
      @cancel="cancelModal"
      :confirmLoading="confirmLoading"
    >
      <a-row>
        <a-col :span="12">
          <a-form-model-item :label="$t('计划数量')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="planNum">
            <a-input-number v-model="planNum" :placeholder="$t('请输入取消数量')" disabled></a-input-number>
          </a-form-model-item>
        </a-col>
        <a-col :span="12">
          <a-form-model-item :label="$t('取消数量')" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="cancelNum">
            <a-input-number v-model="cancelNum" :placeholder="$t('请输入取消数量')"></a-input-number>
          </a-form-model-item>
        </a-col>
      </a-row>
    </a-modal>
  </a-card>
</template>

<script>
import { getAction } from '@api/manage'
import { JeecgListMixin } from '@/mixins/JeecgListMixin'

export default {
  name: 'BusiOmInfoSubTable',
  mixins: [JeecgListMixin],
  props: {
    record: {
      type: Object,
      default: null,
    },
    initPrams: {
      type: Object,
      default: {},
    },
  },
  data() {
    return {
      // Operation guidance config (initially empty, loaded from backend)
      guidanceConfig: {},
      imgUrl: '',
      description: '出库明细表内嵌列表',
      disableMixinCreated: true,
      loading: false,
      dataSource: [],
      columns: [
        {
          title: this.$t('操作'),
          dataIndex: 'action',
          align: 'center',
          fixed: 'left',
          scopedSlots: { customRender: 'action' },
        },
        {
          title: this.$t('出库单号'),
          align: 'center',
          dataIndex: 'omNo',
        },
        {
          title: this.$t('是否已生成发料'),
          align: 'center',
          dataIndex: 'isGenerate_dictText',
        },
        {
          title: this.$t('供应商代码'),
          align: 'center',
          dataIndex: 'suplyCode',
        },
        {
          title: this.$t('供应商名称'),
          align: 'center',
          dataIndex: 'suplyName',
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
          title: this.$t('计划数量'),
          align: 'center',
          dataIndex: 'planNum',
        },
        {
          title: this.$t('生产批次'),
          align: 'center',
          dataIndex: 'batchNo',
        },
        // {
        //   title: this.$t('单位'),
        //   align: 'center',
        //   dataIndex: 'unit',
        // },
        {
          title: this.$t('完成数量'),
          align: 'center',
          dataIndex: 'completeNum',
        },
        {
          title: this.$t('状态'),
          align: 'center',
          dataIndex: 'status',
        },
        {
          title: this.$t('行项目号'),
          align: 'center',
          dataIndex: 'lineItemNo',
        },
        {
          title: this.$t('库存唯一编号'),
          align: 'center',
          dataIndex: 'uniqueNo',
        },
        {
          title: this.$t('关联单号'),
          align: 'center',
          dataIndex: 'linkNo',
        },
        {
          title: this.$t('物料类型'),
          align: 'center',
          dataIndex: 'imGoodsType_dictText',
        },
        {
          title: this.$t('备注'),
          align: 'center',
          dataIndex: 'remark',
        },
      ],
      visible1: false,
      cancelNum: 0,
      planNum: 0,
      omInfoId: '',
      omNo: '',
      confirmLoading: false,
      url: {
        listByMainId: '/busi/busiOm/queryBusiOmInfoByMainId',
        cancelOm: '/busi/busiOm/cancelOm',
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
      },
    },
  },
  methods: {
    cancelPlan(rowItem) {
      this.visible1 = true
      this.omInfoId = rowItem.id
      this.planNum = rowItem.planNum
      this.omNo = rowItem.omNo
    },
    cancelModal() {
      this.visible1 = false
      this.cancelNum = ''
      this.omInfoId = ''
    },
    handelModal() {
      this.confirmLoading = true
      if (this.cancelNum > 0) {
      } else {
        this.confirmLoading = false
        return
      }
      getAction(this.url.cancelOm, {
        id: this.omInfoId,
        cancelNum: this.cancelNum,
      }).then((res) => {
        if (res.success) {
          this.cancelModal()
          this.$emit('onQuery')
          this.$message.success(res.message)
        } else {
          this.$message.warning(res.message)
        }
        this.confirmLoading = false
      })
    },
    loadData(record) {
      this.loading = true
      this.dataSource = []
      getAction(this.url.listByMainId, {
        id: record.omNo,
      })
        .then((res) => {
          if (res.success) {
            let newResults = res.result.records.filter((item) => item.planNum !== 0)
            if (!!this.initPrams.attr1) {
              newResults = newResults.filter((ite) => ite.goodsNo === this.initPrams.attr1)
            }
            this.dataSource = newResults
          }
        })
        .finally(() => {
          this.loading = false
        })
    },
  },
}
</script>

<style scoped></style>
