<template>
  <a-card :bordered="false">
    <a-spin :spinning="loading">
      <a-form layout="inline">
        <a-form-item :label="$t('单号')">
          <a-input
            :placeholder="$t('请输扫描单号')"
            @keyup.enter.native="searchQuery('1')"
            v-model="orderNumber"
            ref="aInput1"></a-input>
        </a-form-item>
        <a-form-item :label="$t('物料')">
          <a-input
            :placeholder="$t('请输扫描物料')"
            @keyup.enter.native="searchQuery('2')"
            v-model="goodsNumber"
            ref="aInput2"></a-input>
        </a-form-item>
        <a-form-item>
          <a-button @click="save">{{ $t('完成分拣') }}</a-button>
        </a-form-item>
      </a-form>
      <!-- 表格 -->
      <a-table
        headingCode=""
        ref="table"
        size="middle"
        :scroll="{ x: true }"
        bordered
        rowKey="index"
        :columns="columns"
        :dataSource="dataSource"
        :pagination="ipagination"
        :loading="loading"
        :rowSelection="{ selectedRowKeys: selectedRowKeys, onChange: onSelectChange, type: 'radio' }"
        class="j-table-force-nowrap"
        @change="handleTableChange" />
      <!-- 分拣详情 -->
      <a-tabs defaultActiveKey="1">
        <a-tab-pane :tab="$t('分拣详情')" key="1">
          <a-row :gutter="24">
            <a-col
              :xl="6"
              :lg="7"
              :md="8"
              :sm="24"
              v-for="(item, index) in dataLIST"
              :key="index"
              class="colbott">
              <a-card :title="item.staCode + '/' + item.expressNo" style="width: 350px;min-height:250px;overflow: auto;">
                <p
                  v-for="(v, i) in item.list"
                  :key="i"
                  :style="{ color: v.num2 == v.num ? 'red' : v.num2 == 0 ? '' : '#1890FF' }">
                  {{ v.partName }}:
                  <span style="margin-left: 20px;font-size:17px;font-weight: 600;">{{ v.num }}{{ v.meaUnit }}</span>
                  <span style="margin-left: 20px;">{{ $t('已扫') }}：<span style="font-size:22px;font-weight: 600;">{{ v.num2 || 0 }}</span></span>
                </p>
              </a-card>
            </a-col>
          </a-row>
        </a-tab-pane>
      </a-tabs>
    </a-spin>
    <goodsNumberScan ref="goodsNumberScan" @goodsNumberCallBack="goodsNumberCallBack" />
  </a-card>
</template>
<script>
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import '@/assets/less/TableExpand.less'
import { mixinDevice } from '@/utils/mixin'
import goodsNumberScan from './modules/goodsNumberScan'
import { getAction, postAction } from '@/api/manage'
export default {
  name: 'BusiSortOut',
  components: { goodsNumberScan },
  mixins: [JeecgListMixin, mixinDevice],
  data() {
    return {
      loading: false,
      type: '1',
      orderNumber: '',
      goodsNumber: '',
      dataSource: [],
      dataLIST: [],
      dataLIST2: [],
      /* 分页参数 */
      ipagination: {
        current: 1,
        pageSize: 10,
        pageSizeOptions: ['10', '30', '50', '100'],
        showTotal: (total, range) => {
          return range[0] + '-' + range[1] + this.$t(' 共 ') + total + this.$t(' 条')
        },
        showQuickJumper: true,
        showSizeChanger: true,
        total: 0
      },
      columns: [
        {
          title: this.$t('出库单号'),
          align: 'center',
          dataIndex: 'linkNo'
        },
        {
          title: this.$t('SKU'),
          align: 'center',
          dataIndex: 'barCode'
        },
        {
          title: this.$t('物料条码'),
          align: 'center',
          dataIndex: 'goodsNo'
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
        }
      ]
    }
  },
  mounted() {
    this.focus(1)
    this.getOrder()
  },
  methods: {
    // 分页、排序、筛选变化时触发
    handleTableChange(pagination, filters, sorter) {
      if (Object.keys(sorter).length > 0) {
        this.isorter.column = sorter.field
        this.isorter.order = sorter.order == 'ascend' ? 'asc' : 'desc'
      }
      this.ipagination = pagination
      this.getOrder()
    },
    // 扫描单号
    searchQuery(e) {
      if (e == 1) {
        this.getOrder()
        if (this.orderNumber) {
          this.focus(2)
        }
        this.getGoods(1)
      } else if (e == 2) {
        if (this.goodsNumber) {
          this.goodsNumberScan()
        }
      }
    },
    goodsNumberCallBack(e) {
      this.goodsNumber = e
      this.getGoods(2)
    },
    goodsNumberScan() {
      getAction('/base/baseGoods/list', { omo: this.orderMumber, goodsNo: this.goodsNumber, pageNo: 1, pageSize: 10 }).then((res) => {
        if (res.success && res.result.records.length > 0) {
          if (res.result.records.length == 1) {
            this.goodsNumber = res.result.records[0].goodsNo
            this.getGoods(2)
          } else {
            this.$refs.goodsNumberScan.open(res.result.records)
          }
        } else {
          this.music.error()
          this.focus(2)
          this.$message.error('未查询到此物料')
        }
      })
    },
    save() {
      const data = {
        listType: 'ecfj',
        query19: this.orderNumber,
        busiDayPlan: this.dataLIST2
      }
      this.loading = true
      postAction('/base/pdaPapi/postdata2', data).then((res) => {
        this.loading = false
        if (res.success) {
          this.Reset()
          this.$message.success(res.message)
        } else {
          this.$message.error(res.message)
        }
      })
    },
    Reset() {
      this.focus(2)
      this.getOrder()
      this.dataLIST = []
      this.onSelectChange([], [])
    },
    focus(flag) {
      if (flag == 1) {
        this.orderNumber = ''
      } else {
        this.goodsNumber = ''
      }
      this.$nextTick(() => {
        this.$refs[`aInput${flag}`].focus()
      })
    },
    getOrder() {
      const param = {
        linkNo: this.orderNumber,
        goodsNo: this.goodsNumber,
        taskType: 'ecfj'
      }
      this.loading = true
      getAction('/busi/busiOm/getTaskListecfj', param).then((res) => {
        this.loading = false
        res.result.map((item, index) => {
          item.index = index
        })
        this.dataSource = res.result
        if (res.success && res.result.length == 1 && this.orderNumber && this.goodsNumber) {
          this.onSelectChange([this.dataSource[0].index], [this.dataSource[0]])
          this.focus(2) // 重置物料扫描框
        }
      })
    },
    getGoods(e) {
      if (e == 1) {
        if (!this.orderNumber) return
        const param = {
          linkNo: this.orderNumber,
          goodsNo: this.goodsNumber,
          taskType: 'ecfj'
        }
        this.loading = true
        getAction('/busi/busiOm/getTaskListecfjxq', param).then((res) => {
          this.loading = false
          if (res.success) {
            this.music.success()
            const arr = []
            // 原始数据
            this.dataLIST2 = res.result
            // 处理数据
            res.result.map((item, index) => {
              item.num2 = 0
              let j = -1
              arr.map((v, i) => {
                if (item.expressNo == v.expressNo) {
                  j = i
                  v.list.push(item)
                }
              })
              if (j == -1) {
                arr.push({ ...item, list: [item] })
              }
            })
            // 界面展示的数据
            this.dataLIST = arr
          } else {
            this.music.error()
          }
        })
      } else if (e == 2) {
        let bre = false
        for (let index = 0; index < this.dataLIST.length; index++) {
          for (let i = 0; i < this.dataLIST[index].list.length; i++) {
            if (this.goodsNumber == this.dataLIST[index].list[i].partCode && this.dataLIST[index].list[i].num > this.dataLIST[index].list[i].num2) {
              this.dataLIST[index].list[i].num2 = this.dataLIST[index].list[i].num2 + 1
              bre = true
              this.music.sortingMint(this.dataLIST[index].staCode)
              this.$message.success(`请放入${this.dataLIST[index].staCode},面单号：${this.dataLIST[index].expressNo}`)
              break
            }
          }
          if (bre) {
            break
          }
          if (index == (this.dataLIST.length - 1)) {
            for (let i = 0; i < this.dataLIST[index].list.length; i++) {
              if (this.goodsNumber == this.dataLIST[index].list[i].partCode && this.dataLIST[index].list[i].num == this.dataLIST[index].list[i].num2) {
                this.$message.error('该物料已扫完，请确认数量')
                this.music.error()
                break
              }
            }
          }
        }

        let complete = -1
        for (let index = 0; index < this.dataLIST.length; index++) {
          for (let i = 0; i < this.dataLIST[index].list.length; i++) {
            if (this.dataLIST[index].list[i].num != this.dataLIST[index].list[i].num2) {
              complete = 1
            }
          }
        }
        if (complete == -1) {
          this.save()
        }
        this.focus(2)
      }
    },
    openNotification(title, text) {
      this.$notification.open({
        message: title,
        description: text
      })
    }
  }
}
</script>
<style scoped lang="less">
@import '~@assets/less/common.less';
.colbott {
  margin-top: 10px;

}
.SortOutSpan {
  float: right;
  color: #f00;
}
</style>
