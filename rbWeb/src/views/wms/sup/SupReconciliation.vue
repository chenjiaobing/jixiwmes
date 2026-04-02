<template>
  <div class="reconciliation-container">
    <a-card :bordered="false" class="reconciliation-card">
      <!-- 查询区域 -->
      <div class="table-page-search-wrapper">
        <a-form layout="inline">
          <a-row :gutter="48">
            <a-col :md="8" :sm="24">
              <a-form-item label="供应商编码">
                <a-input v-model="queryParam.supplierCode" placeholder="请输入供应商编码"/>
              </a-form-item>
            </a-col>
            <a-col :md="8" :sm="24">
              <a-form-item label="对账单号">
                <a-input v-model="queryParam.reconciliationNo" placeholder="请输入对账单号"/>
              </a-form-item>
            </a-col>
            <a-col :md="8" :sm="24">
              <a-form-item label="状态">
                <a-select v-model="queryParam.status" placeholder="请选择状态" allow-clear>
                  <a-select-option value="PENDING">待确认</a-select-option>
                  <a-select-option value="CONFIRMED">已确认</a-select-option>
                  <a-select-option value="CANCELLED">已取消</a-select-option>
                </a-select>
              </a-form-item>
            </a-col>
            <a-col :md="8" :sm="24">
              <span class="table-page-search-submitButtons">
                <a-button type="primary" @click="searchQuery" icon="search">查询</a-button>
                <a-button style="margin-left: 8px" @click="resetQuery" icon="reload">重置</a-button>
              </span>
            </a-col>
          </a-row>
        </a-form>
      </div>

      <!-- 操作按钮 -->
      <div class="table-operator">
        <a-button type="primary" icon="plus" @click="handleAdd">创建对账单</a-button>
        <a-button @click="handleBatchGenerate" icon="appstore">批量生成</a-button>
        <a-button @click="handleExportReport" icon="download">导出报表</a-button>
      </div>

      <!-- 表格 -->
      <div ref="table" class="table-class">
        <a-table
          :columns="columns"
          :dataSource="dataSource"
          :rowKey="'id'"
          :pagination="ipagination"
          :loading="loading"
          @change="handleTableChange"
        >
          <template slot="status" slot-scope="text">
            <a-badge :status="getStatusBadge(text)" :text="getStatusText(text)"/>
          </template>
          <template slot="totalAmount" slot-scope="text">
            ¥ {{ parseFloat(text || 0).toFixed(2) }}
          </template>
          <template slot="action" slot-scope="text, record">
            <a-space size="small">
              <a @click="handleConfirm(record)" v-if="record.status === 'PENDING'">确认</a>
              <a-divider type="vertical"/>
              <a @click="handleDetail(record)">详情</a>
              <a-divider type="vertical"/>
              <a @click="handleCancel(record)" v-if="record.status !== 'CONFIRMED' && record.status !== 'CANCELLED'">取消</a>
            </a-space>
          </template>
        </a-table>
      </div>
    </a-card>

    <!-- 新增/编辑弹窗 -->
    <j-modal
      :title="title"
      :width="700"
      :visible="visible"
      @ok="handleSubmit"
      @cancel="handleCancel"
      cancelText="取消"
      okText="确定"
    >
      <a-form :form="form" layout="vertical">
        <a-row :gutter="24">
          <a-col span="12">
            <a-form-item label="供应商编码" v-bind="formLayout">
              <a-input
                v-decorator="['supplierCode', {rules: [{required: true, message: '请输入供应商编码'}]}]"
                placeholder="请输入供应商编码"
                :disabled="!!model.id"
              />
            </a-form-item>
          </a-col>
          <a-col span="12">
            <a-form-item label="对账单号" v-bind="formLayout">
              <a-input
                v-decorator="['reconciliationNo', {rules: [{required: true, message: '请输入对账单号'}]}]"
                placeholder="请输入对账单号"
                :disabled="!!model.id"
              />
            </a-form-item>
          </a-col>
        </a-row>

        <a-row :gutter="24">
          <a-col span="12">
            <a-form-item label="开始日期" v-bind="formLayout">
              <a-date-picker
                v-decorator="['startDate', {rules: [{required: true, message: '请选择开始日期'}]}]"
                style="width: 100%"
                format="YYYY-MM-DD"
              />
            </a-form-item>
          </a-col>
          <a-col span="12">
            <a-form-item label="结束日期" v-bind="formLayout">
              <a-date-picker
                v-decorator="['endDate', {rules: [{required: true, message: '请选择结束日期'}]}]"
                style="width: 100%"
                format="YYYY-MM-DD"
              />
            </a-form-item>
          </a-col>
        </a-row>

        <a-row :gutter="24">
          <a-col span="12">
            <a-form-item label="总金额" v-bind="formLayout">
              <a-input-number
                v-decorator="['totalAmount', {rules: [{required: true, message: '请输入总金额'}]}]"
                :min="0"
                :precision="2"
                style="width: 100%"
                prefix="¥"
              />
            </a-form-item>
          </a-col>
        </a-row>

        <a-row :gutter="24">
          <a-col span="24">
            <a-form-item label="备注" v-bind="formLayout">
              <a-textarea v-decorator="['remark']" :rows="3" placeholder="请输入备注"/>
            </a-form-item>
          </a-col>
        </a-row>
      </a-form>
    </j-modal>

    <!-- 对账单详情弹窗 -->
    <j-modal
      title="对账单详情"
      :width="800"
      :visible="detailVisible"
      @cancel="detailVisible = false"
      cancelText="关闭"
      :footer="null"
    >
      <a-descriptions bordered :column="2">
        <a-descriptions-item label="对账单号">{{ currentRecord.reconciliationNo }}</a-descriptions-item>
        <a-descriptions-item label="供应商编码">{{ currentRecord.supplierCode }}</a-descriptions-item>
        <a-descriptions-item label="开始日期">{{ formatDate(currentRecord.startDate) }}</a-descriptions-item>
        <a-descriptions-item label="结束日期">{{ formatDate(currentRecord.endDate) }}</a-descriptions-item>
        <a-descriptions-item label="总金额">¥ {{ parseFloat(currentRecord.totalAmount || 0).toFixed(2) }}</a-descriptions-item>
        <a-descriptions-item label="状态">
          <a-badge :status="getStatusBadge(currentRecord.status)" :text="getStatusText(currentRecord.status)"/>
        </a-descriptions-item>
        <a-descriptions-item label="确认人" v-if="currentRecord.confirmBy">{{ currentRecord.confirmBy }}</a-descriptions-item>
        <a-descriptions-item label="确认日期" v-if="currentRecord.confirmDate">{{ formatDate(currentRecord.confirmDate) }}</a-descriptions-item>
      </a-descriptions>

      <a-divider/>

      <h3>明细列表</h3>
      <a-table
        :columns="detailColumns"
        :dataSource="detailData"
        :rowKey="'id'"
        :pagination="false"
        size="middle"
        style="margin-top: 16px;"
      >
        <template slot="amount" slot-scope="text">
          ¥ {{ parseFloat(text || 0).toFixed(2) }}
        </template>
      </a-table>
    </j-modal>
  </div>
</template>

<script>
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import { getAction, postAction } from '@/api/manage'
import moment from 'moment'

export default {
  name: 'SupReconciliation',
  mixins: [JeecgListMixin],
  data() {
    return {
      description: '对账单管理',
      url: {
        list: '/wms/sup/reconciliation/list',
        delete: '/wms/sup/reconciliation/delete',
        create: '/wms/sup/reconciliation/create',
        confirm: '/wms/sup/reconciliation/confirm',
        cancel: '/wms/sup/reconciliation/cancel',
        exportReport: '/wms/sup/reconciliation/exportReport',
      },
      columns: [
        {
          title: '序号',
          dataIndex: '',
          key: 'rowIndex',
          width: 60,
          align: 'center',
          customRender: function (t, r, index) {
            return parseInt(index) + 1
          }
        },
        {
          title: '对账单号',
          dataIndex: 'reconciliationNo',
          align: 'center',
          width: 180
        },
        {
          title: '供应商编码',
          dataIndex: 'supplierCode',
          align: 'center',
          width: 150
        },
        {
          title: '开始日期',
          dataIndex: 'startDate',
          align: 'center',
          width: 120
        },
        {
          title: '结束日期',
          dataIndex: 'endDate',
          align: 'center',
          width: 120
        },
        {
          title: '总金额',
          dataIndex: 'totalAmount',
          align: 'center',
          width: 120,
          scopedSlots: { customRender: 'totalAmount' }
        },
        {
          title: '状态',
          dataIndex: 'status',
          align: 'center',
          width: 100,
          scopedSlots: { customRender: 'status' }
        },
        {
          title: '操作',
          dataIndex: 'action',
          align: 'center',
          width: 180,
          fixed: 'right',
          scopedSlots: { customRender: 'action' }
        }
      ],
      visible: false,
      title: '操作',
      formLayout: {
        labelCol: { span: 24 },
        wrapperCol: { span: 24 }
      },
      detailVisible: false,
      currentRecord: {},
      detailColumns: [
        {
          title: '序号',
          dataIndex: '',
          key: 'rowIndex',
          width: 60,
          align: 'center',
          customRender: function (t, r, index) {
            return parseInt(index) + 1
          }
        },
        {
          title: '单据类型',
          dataIndex: 'billType',
          align: 'center',
          width: 120
        },
        {
          title: '单据编号',
          dataIndex: 'billNo',
          align: 'center',
          width: 180
        },
        {
          title: '业务日期',
          dataIndex: 'bizDate',
          align: 'center',
          width: 120
        },
        {
          title: '金额',
          dataIndex: 'amount',
          align: 'center',
          width: 120,
          scopedSlots: { customRender: 'amount' }
        },
        {
          title: '备注',
          dataIndex: 'remark',
          align: 'center',
          width: 200
        }
      ],
      detailData: []
    }
  },
  methods: {
    formatDate(value) {
      if (!value) return '-'
      return moment(value).format('YYYY-MM-DD')
    },
    getStatusBadge(status) {
      const badgeMap = {
        'PENDING': 'processing',
        'CONFIRMED': 'success',
        'CANCELLED': 'default'
      }
      return badgeMap[status] || 'default'
    },
    getStatusText(status) {
      const textMap = {
        'PENDING': '待确认',
        'CONFIRMED': '已确认',
        'CANCELLED': '已取消'
      }
      return textMap[status] || status
    },
    handleConfirm(record) {
      this.$confirm({
        title: '确认对账',
        content: `确定要确认对账单 ${record.reconciliationNo} 吗？`,
        onOk: () => {
          postAction(this.url.confirm, {
            reconciliationId: record.id,
            confirmBy: this.userInfo.username || 'admin',
            confirmDate: moment().format('YYYY-MM-DD')
          }).then((res) => {
            if (res.success) {
              this.$message.success('确认成功')
              this.loadData()
            } else {
              this.$message.error(res.message || '确认失败')
            }
          }).catch((e) => {
            this.$message.error('确认失败：' + e.message)
          })
        }
      })
    },
    handleCancel(record) {
      this.$confirm({
        title: '确认取消',
        content: `确定要取消对账单 ${record.reconciliationNo} 吗？`,
        onOk: () => {
          postAction(this.url.cancel, {
            reconciliationId: record.id,
            cancelReason: '用户主动取消'
          }).then((res) => {
            if (res.success) {
              this.$message.success('取消成功')
              this.loadData()
            } else {
              this.$message.error(res.message || '取消失败')
            }
          }).catch((e) => {
            this.$message.error('取消失败：' + e.message)
          })
        }
      })
    },
    handleDetail(record) {
      this.currentRecord = record
      this.detailVisible = true
      
      // TODO: 加载对账单明细数据
      this.detailData = [
        {
          id: '1',
          billType: '采购入库单',
          billNo: 'IM202604001',
          bizDate: '2026-04-01',
          amount: 50000.00,
          remark: '原材料采购'
        },
        {
          id: '2',
          billType: '采购退货单',
          billNo: 'RT202604001',
          bizDate: '2026-04-05',
          amount: -5000.00,
          remark: '不合格品退货'
        }
      ]
    },
    handleBatchGenerate() {
      this.$prompt('请输入年月 (格式：2026-04)', '批量生成对账单', {
        inputValue: moment().format('YYYY-MM'),
        inputPattern: /^\d{4}-\d{2}$/,
        inputErrorMessage: '格式不正确'
      }).then(({ value }) => {
        postAction(this.url.batchGenerate, {
          yearMonth: value
        }).then((res) => {
          if (res.success) {
            this.$message.success('批量生成成功')
            this.loadData()
          } else {
            this.$message.error(res.message || '生成失败')
          }
        }).catch((e) => {
          this.$message.error('生成失败：' + e.message)
        })
      }).catch(() => {})
    },
    handleExportReport() {
      const supplierCode = this.queryParam.supplierCode
      if (!supplierCode) {
        this.$message.warning('请先选择供应商')
        return
      }
      
      const yearMonth = moment().format('YYYY-MM')
      window.open(`${this.url.exportReport}?supplierCode=${supplierCode}&yearMonth=${yearMonth}`)
    }
  }
}
</script>

<style scoped lang="less">
.reconciliation-container {
  padding: 24px;
}

.reconciliation-card {
  min-height: calc(100vh - 100px);
}
</style>
