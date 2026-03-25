<template>
  <a-card :bordered="false" >
    <a-spin :spinning="loading">
      <a-row :gutter="24">
        <a-col :xl="12" :lg="7" :md="8" :sm="24">
          <a-card :bordered="false">
            <a-form layout="inline">
              <a-form-item :label="$t('扫码')">
                <a-input
                  :placeholder="$t('请输扫描')"
                  v-model="value"
                  ref="aInput"
                  @keyup.enter.native="searchQuery(scanFlag)"
                ></a-input>
              </a-form-item>
              <a-form-item>
                <a-radio-group v-model="radioValue" name="radioGroup">
                  <a-radio value="1">{{ $t('出库') }}</a-radio>
                  <a-radio value="2">{{ $t('预包') }}</a-radio>
                </a-radio-group>
              </a-form-item>
              <a-form-item>
                <a-button @click="Reset">{{ $t('重置') }}</a-button>
                <a-button @click="save(1)" style="margin-left: 8px;">{{ $t('手动保存') }}</a-button>
              </a-form-item>
            </a-form>
            <a-table
              headingCode=""
              ref="table"
              size="middle"
              :scroll="{ x: true }"
              bordered
              rowKey="expressNo"
              :columns="columns"
              :dataSource="dataSource"
              :pagination="ipagination"
              :loading="loading"
              :rowSelection="{ selectedRowKeys: selectedRowKeys, onChange: onSelectChange, type: 'radio' }"
              class="j-table-force-nowrap"
              @change="handleTableChange"
            />
          </a-card>
          <a-card :bordered="false" :title="$t('已扫包材')">
            <a-table
              headingCode=""
              ref="table2"
              size="middle"
              :scroll="{ x: true }"
              bordered
              rowKey="id"
              :columns="columns3"
              :dataSource="baocai"
              :loading="loading"
              :pagination="false"
              class="table2"
              :rowClassName="rowClassName2"
            >
              <span slot="action" slot-scope="text, record,index">
                <a @click="baocaiDel(record,index)" style="color:#f00">{{ $t('删除') }}</a>
              </span>
            </a-table>
          </a-card>
        </a-col>
        <a-col :xl="12" :lg="7" :md="8" :sm="24">
          <a-card :bordered="false" :title="$t('物料')">
            <a-table
              headingCode=""
              ref="table2"
              size="middle"
              :scroll="{ x: true }"
              bordered
              rowKey="goodsNo"
              :pagination="false"
              :columns="columns1"
              :dataSource="dataSource1"
              :loading="loading"
              class="table2"
              :rowClassName="rowClassName"
            />
          </a-card>
          <a-card :bordered="false" :title="$t('推荐包材')">
            <a-table
              headingCode=""
              ref="table2"
              size="middle"
              :scroll="{ x: true }"
              :pagination="false"
              bordered
              rowKey="id"
              :columns="columns2"
              :dataSource="dataSource2"
              :loading="loading"
              class="table2"
            />
          </a-card>
        </a-col>
      </a-row>
      <a-row>
        <a-col :xl="24" :lg="7" :md="8" :sm="24">
          <a-card :bordered="false" :title="$t('操作指引')">
            <a-steps :current="steps">
              <a-step :title="$t('开始打包(预包扫描订单号、其他出库扫描面单号)')" />
              <a-step :title="$t('扫描包材或物料')"/>
              <a-step :title="$t('扫描面单结束打包')"/>
            </a-steps>
          </a-card>
        </a-col>
      </a-row>
    </a-spin>
    <goodsNumberScan ref="goodsNumberScan" @goodsNumberCallBack="goodsNumberCallBack"/>
  </a-card>
</template>
<script>
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import '@/assets/less/TableExpand.less'
import goodsNumberScan from './modules/goodsNumberScan'
import { mixinDevice } from '@/utils/mixin'
import { getAction, postAction } from '@/api/manage'
const DEFAULTVALUE = {
  1: '计划出库',
  bcck: '波次出库',
  ybjh: '预包计划'
}
export default {
  name: 'BusiPack',
  components: { goodsNumberScan },
  mixins: [JeecgListMixin, mixinDevice],
  data() {
    return {
      radioValue: '1',
      loading: false,
      /* 分页参数 */
      ipagination: {
        current: 1,
        pageSize: 5,
        pageSizeOptions: ['10', '30', '50', '100'],
        showTotal: (total, range) => {
          return range[0] + '-' + range[1] + this.$t(' 共 ') + total + this.$t(' 条')
        },
        showQuickJumper: true,
        showSizeChanger: true,
        total: 0
      },

      value: '',
      scanFlag: 'md_start',
      baocai: [],
      startOrder: '',
      LINKNO: '',
      dataSource: [],
      dataSource1: [],
      dataSource2: [],
      columns: [
        {
          title: this.$t('出库单号'),
          align: 'center',
          dataIndex: 'linkNo'
        },
        {
          title: this.$t('仓储单号'),
          align: 'center',
          dataIndex: 'warehouseCode'
        },
        {
          title: this.$t('配送单号'),
          align: 'center',
          dataIndex: 'expressNo'
        },
        {
          title: this.$t('物料数量'),
          align: 'center',
          dataIndex: 'taskNum'
        },
        {
          title: this.$t('预估体积'),
          align: 'center',
          dataIndex: 'sumvolume'
        },
        {
          title: this.$t('预估重量'),
          align: 'center',
          dataIndex: 'sumztnw'
        },
        // {
        //   title: this.$t('oms订单号'),
        //   align: 'center',
        //   dataIndex: 'omsOrderid',
        // },
        {
          title: this.$t('类型'),
          align: 'center',
          dataIndex: 'fxFlag',
          customRender: function (text) {
            return DEFAULTVALUE[text]
          }
        },
        {
          title: this.$t('订单类型'),
          align: 'center',
          dataIndex: 'typeoforder',
          customRender: function (text) {
            return text == 1 ? '2B' : '2C'
          }
        }
      ],
      columns1: [
        {
          title: this.$t('物料编码'),
          align: 'center',
          dataIndex: 'goodsNo'
        },
        {
          title: this.$t('物料条码'),
          align: 'center',
          dataIndex: 'barCode'
        },
        {
          title: this.$t('物料名称'),
          align: 'center',
          dataIndex: 'goodsName'
        },
        {
          title: this.$t('数量'),
          align: 'center',
          dataIndex: 'taskNum'
        },
        {
          title: this.$t('已扫数量'),
          align: 'center',
          dataIndex: 'taskNum2'
        }
      ],
      columns2: [
        {
          title: this.$t('包材名称'),
          align: 'center',
          dataIndex: 'containerType'
        },
        {
          title: this.$t('最大体积'),
          align: 'center',
          dataIndex: 'volume'
        },
        {
          title: this.$t('自重'),
          align: 'center',
          dataIndex: 'ownWeight'
        }
      ],
      columns3: [
        {
          title: this.$t('包材编码'),
          align: 'center',
          dataIndex: 'containerNo'
        },
        {
          title: this.$t('名称'),
          align: 'center',
          dataIndex: 'containerType'
        },
        {
          title: this.$t('备注'),
          align: 'center',
          dataIndex: 'remark'
        },
        {
          title: this.$t('操作'),
          dataIndex: 'action',
          align: 'center',
          fixed: 'right',
          scopedSlots: { customRender: 'action' }
        }
      ],
      url: {
        orderList: '/busi/busiOm/getTaskImexpressno',
        goodsList: '/busi/busiOm/getTaskImexpressnoxq',
        packing: '/busi/busiOm/getexpressno',
        baocai: '/base/baseContainer/listBaseContainerTypeByMainId'
      }
    }
  },
  computed: {
    steps() {
      if (this.scanFlag == 'md_start') {
        return 0
      } else if (this.scanFlag == 'wl') {
        return 1
      } else if (this.scanFlag == 'md_end') {
        return 2
      }
    }
  },
  mounted() {
    this.loadData('orderList')
    this.focus()
  },
  methods: {
    Reset() {
      this.scanFlag = 'md_start'
      this.startOrder = ''
      this.baocai = []
      this.dataSource1 = []
      this.dataSource2 = []
      this.onSelectChange([], [])
      this.focus()
      this.loadData('orderList')
    },
    focus() {
      this.value = ''
      this.$nextTick(() => {
        this.$refs.aInput.focus()
      })
    },
    baocaiDel(e, i) {
      this.baocai.splice(i, 1)
    },
    handleTableChange(pagination, filters, sorter) {
      this.ipagination = pagination
      console.log(this.ipagination)
      this.loadData('orderList')
    },
    onSelectChange(selectedRowKeys, selectionRows) {
      this.selectedRowKeys = selectedRowKeys
      this.selectionRows = selectionRows
      console.log(selectedRowKeys)
      if (selectedRowKeys.length != 0) {
        this.scanFlag = 'wl'
        this.loadData('goodsList')
        this.loadData('packing')
      }
    },
    async getBaocai() {
      if (!this.value) return
      await getAction(this.url.baocai, { containerNo: this.value }).then((res) => {
        if (res.result.records.length != 0) {
          let i = ''
          this.baocai.map(item => {
            if (item.containerNo == res.result.records[0].containerNo) {
              i = item.containerNo
            }
          })
          if (i) {
             this.music.error()
            this.$message.error(this.$t('此包材编码') + i + this.$t('已扫过'))
          } else {
            this.music.success()
            this.baocai.push(res.result.records[0])
          }
        } else {
           this.music.error()
          this.$message.error(this.$t('物料或包材未找到，请确认是否扫描错误！'))
        }
      })
    },
    goodsNumberScan() {
      getAction('/base/baseGoods/list', { barCode: this.value, pageNo: 1, pageSize: 10 }).then((res) => {
        if (res.success && res.result.records.length > 0) {
          if (res.result.records.length == 1) {
            this.goodsNumberCallBack(res.result.records[0].goodsNo)
          } else {
            this.$refs.goodsNumberScan.open(res.result.records)
          }
        } else {
          this.goodsNumberCallBack(this.value)
        }
      })
    },
    goodsNumberCallBack(e) {
        this.value = e
      // 物料
        let itemIn = -1
        this.dataSource1.map((item, index) => {
          if (item.goodsNo == this.value) {
            itemIn = index
          }
        })
        if (itemIn != -1) {
          const item = this.dataSource1[itemIn]
          if (Number(item.taskNum) > Number(item.taskNum2)) {
            this.music.success()
            this.$set(this.dataSource1[itemIn], 'taskNum2', Number(item.taskNum2) + 1)
          } else {
            this.music.error()
            this.$message.error(this.$t('面单中此物料数量已够'))
          }
        } else {
          if (this.value == this.startOrder) {
            this.save()
            return
          }
          this.getBaocai()
        }
        // 结束面单
        this.focus()
    },
    searchQuery(flag) {
      console.log(flag)
      if (flag == 'md_start') {
        // 开始面单
        this.loadData('orderList')
      } else if (flag == 'wl') {
        this.goodsNumberScan()
      } else if (flag == 'md_end') {
        // 结束面单
        if (this.value == this.startOrder) {
          this.save()
        } else {
          this.$message.error(this.$t('结束面单与初始面单不匹配，请确认'))
        }
      }
    },
    rowClassName(record, index) {
      return record.taskNum == record.taskNum2 ? 'changeBg' : ''
    },
    rowClassName2(record, index) {
      return 'changeBg'
    },
    save(e) {
      if (!this.startOrder) return this.$message.error(this.$t('请扫描面单'))
      if (this.baocai.length == 0) return this.$message.error(this.$t('请扫描包材'))
      let ind = -1
      this.dataSource.map(itme => {
        if (itme.expressNo == this.startOrder || itme.linkNo == this.startOrder) {
          if (itme.typeoforder == '0') {
            ind = 1
          }
          if (itme.fxFlag == 'msck' || itme.fxFlag == 'ybjh') {
            ind = -1
          }
        }
      })

      if (e == 1) {
        if (ind == 1) {
          return this.$message.error(this.$t('2C订单不允许手动保存'))
        }
      } else {
        let i = -1
         this.dataSource1.map((item, index) => {
          if (item.taskNum != item.taskNum2) {
            i = 1
          }
        })
        if (i == 1) {
            return this.$message.error(this.$t('物料还未扫完，请确认'))
        }
      }

      const baocaiStrArr = []
      this.baocai.map(item => {
        baocaiStrArr.push(item.containerNo)
      })

      const data = {
        listType: 'dabao',
        query20: this.startOrder,
        query28: this.LINKNO,
        query19: baocaiStrArr.join(','),
        query27: this.radioValue == '2' ? '预包' : null
      }
      this.loading = true
      postAction('/base/pdaPapi/postdata2', data).then(res => {
        this.loading = false
        if (res.success) {
          this.music.success()
          this.Reset()
          this.$message.success(res.message)
        } else {
          this.music.error()
          this.$message.error(res.message)
        }
      })
    },
    loadData(flag) {
      this.loading = true
      if (flag == 'orderList') {
        if (this.value) {
          this.ipagination.current = 1
        }
        // 获取任务
        this.queryParam = {
          pageNo: this.ipagination.current,
          pageSize: this.ipagination.pageSize,
          taskType: 'fanbao'
        }
        if (this.radioValue == '1') {
          this.queryParam.expressNo = this.value
        } else if (this.radioValue == '2') {
          this.queryParam.linkNo = this.value ? this.value : (this.LINKNO ? this.LINKNO : '')
        }
        getAction(this.url.orderList, this.queryParam).then((res) => {
          this.loading = false
          this.dataSource = res.result.records || res.result
          if (res.result.total) {
            this.ipagination.total = res.result.total
          }
          if (this.value) {
            this.LINKNO = this.dataSource[0].linkNo
            if (this.radioValue == '2' && this.dataSource.length > 0) {
              this.startOrder = this.dataSource[0].expressNo
              this.onSelectChange([this.dataSource[0].expressNo], [this.dataSource[0]])
            } else if (this.dataSource.length == 1) {
              this.startOrder = this.value
              this.onSelectChange([this.dataSource[0].expressNo], [this.dataSource[0]])
            }
          }
          this.focus()
        })
      } else if (flag == 'goodsList') {
        // 任务详情
        getAction(this.url.goodsList, { expressNo: this.startOrder, taskType: 'fanbao', linkNo: this.LINKNO }).then((res) => {
          this.loading = false
          res.result.map((item) => {
            item.taskNum2 = '0'
          })
          res.result.map(item => {
            item.goodsNo = item.goodsNo.trim()
          })
          this.dataSource1 = res.result
        })
      } else if (flag == 'packing') {
        // 包材
        getAction(this.url.packing, { expressNo: this.startOrder }).then((res) => {
          this.dataSource2 = res.result
          this.loading = false
        })
      } else {
          this.loading = false
      }
    }
  }
}
</script>
<style scoped lang="less">
@import '~@assets/less/common.less';
.colbott {
  width: 100%;
  height: 1px;
  background: #e3e3e3;
}
.SortOutSpan {
  float: right;
  color: #f00;
}

::v-deep.changeBg {
  color: #fff;
  background-color: #3da8ff !important;
  *{
    background-color:transparent;
  }
}
</style>
