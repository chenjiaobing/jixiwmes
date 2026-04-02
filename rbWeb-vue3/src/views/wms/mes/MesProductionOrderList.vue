<template>
  <div class="mes-order-container">
    <a-card :bordered="false" class="order-card">
      <!-- 查询区域 -->
      <div class="table-page-search-wrapper">
        <a-form layout="inline">
          <a-row :gutter="48">
            <a-col :md="8" :sm="24">
              <a-form-item label="工单编号">
                <a-input v-model="queryParam.orderNo" placeholder="请输入工单编号"/>
              </a-form-item>
            </a-col>
            <a-col :md="8" :sm="24">
              <a-form-item label="产品编码">
                <a-input v-model="queryParam.productCode" placeholder="请输入产品编码"/>
              </a-form-item>
            </a-col>
            <a-col :md="8" :sm="24">
              <a-form-item label="状态">
                <a-select v-model="queryParam.status" placeholder="请选择状态" allow-clear>
                  <a-select-option value="0">待下达</a-select-option>
                  <a-select-option value="1">已下达</a-select-option>
                  <a-select-option value="2">生产中</a-select-option>
                  <a-select-option value="3">已完工</a-select-option>
                  <a-select-option value="4">已关闭</a-select-option>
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
        <a-button type="primary" icon="plus" @click="handleAdd">新建工单</a-button>
        <a-button @click="handleBatchRelease" :disabled="!selectedRowKeys.length">批量下达</a-button>
        <a-button @click="exportExcel" icon="download">导出 Excel</a-button>
      </div>

      <!-- 表格 -->
      <div ref="table" class="table-class">
        <a-table
          :columns="columns"
          :dataSource="dataSource"
          :rowKey="'id'"
          :pagination="ipagination"
          :loading="loading"
          :rowSelection="{selectedRowKeys, onChange: onSelectChange}"
          @change="handleTableChange"
        >
          <template slot="status" slot-scope="text">
            <a-badge :status="getStatusBadge(text)" :text="getStatusText(text)"/>
          </template>
          <template slot="priority" slot-scope="text">
            <a-tag :color="getPriorityColor(text)">{{ getPriorityText(text) }}</a-tag>
          </template>
          <template slot="progress" slot-scope="text, record">
            <a-progress 
              :percent="calculateProgress(record)" 
              :status="record.status === '3' ? 'success' : 'active'"
            />
          </template>
          <template slot="action" slot-scope="text, record">
            <a-space size="small">
              <a @click="handleEdit(record)">编辑</a>
              <a-divider type="vertical"/>
              <a @click="handleRelease(record)" v-if="record.status === '0'">下达</a>
              <a-divider type="vertical"/>
              <a @click="handleStart(record)" v-if="record.status === '1'">开工</a>
              <a-divider type="vertical"/>
              <a @click="handleFinish(record)" v-if="record.status === '2'">完工</a>
              <a-divider type="vertical"/>
              <a @click="handleClose(record)" v-if="record.status === '3'">关闭</a>
              <a-divider type="vertical"/>
              <a @click="handleProgress(record)">进度</a>
            </a-space>
          </template>
        </a-table>
      </div>
    </a-card>

    <!-- 新增/编辑弹窗 -->
    <j-modal
      :title="title"
      :width="900"
      :visible="visible"
      @ok="handleSubmit"
      @cancel="handleCancel"
      cancelText="取消"
      okText="确定"
    >
      <a-form :form="form" layout="vertical">
        <a-row :gutter="24">
          <a-col span="12">
            <a-form-item label="工单编号" v-bind="formLayout">
              <a-input
                v-decorator="['orderNo', {rules: [{required: true, message: '请输入工单编号'}]}]"
                placeholder="请输入工单编号"
                :disabled="!!model.id"
              />
            </a-form-item>
          </a-col>
          <a-col span="12">
            <a-form-item label="产品编码" v-bind="formLayout">
              <a-input
                v-decorator="['productCode', {rules: [{required: true, message: '请输入产品编码'}]}]"
                placeholder="请输入产品编码"
              />
            </a-form-item>
          </a-col>
        </a-row>

        <a-row :gutter="24">
          <a-col span="12">
            <a-form-item label="产品名称" v-bind="formLayout">
              <a-input v-decorator="['productName']" placeholder="请输入产品名称"/>
            </a-form-item>
          </a-col>
          <a-col span="12">
            <a-form-item label="规格型号" v-bind="formLayout">
              <a-input v-decorator="['productSpec']" placeholder="请输入规格型号"/>
            </a-form-item>
          </a-col>
        </a-row>

        <a-row :gutter="24">
          <a-col span="8">
            <a-form-item label="计划数量" v-bind="formLayout">
              <a-input-number
                v-decorator="['planQty', {rules: [{required: true, message: '请输入计划数量'}]}]"
                :min="1"
                style="width: 100%"
              />
            </a-form-item>
          </a-col>
          <a-col span="8">
            <a-form-item label="单位" v-bind="formLayout">
              <a-input v-decorator="['unit']" placeholder="PCS/个/件"/>
            </a-form-item>
          </a-col>
          <a-col span="8">
            <a-form-item label="优先级" v-bind="formLayout">
              <a-select v-decorator="['priority', {initialValue: 3}]">
                <a-select-option :value="1">紧急</a-select-option>
                <a-select-option :value="2">优先</a-select-option>
                <a-select-option :value="3">普通</a-select-option>
                <a-select-option :value="4">低</a-select-option>
              </a-select>
            </a-form-item>
          </a-col>
        </a-row>

        <a-row :gutter="24">
          <a-col span="12">
            <a-form-item label="计划开始日期" v-bind="formLayout">
              <a-date-picker
                v-decorator="['planStartDate', {rules: [{required: true, message: '请选择计划开始日期'}]}]"
                style="width: 100%"
                format="YYYY-MM-DD HH:mm:ss"
                show-time
              />
            </a-form-item>
          </a-col>
          <a-col span="12">
            <a-form-item label="计划结束日期" v-bind="formLayout">
              <a-date-picker
                v-decorator="['planEndDate', {rules: [{required: true, message: '请选择计划结束日期'}]}]"
                style="width: 100%"
                format="YYYY-MM-DD HH:mm:ss"
                show-time
              />
            </a-form-item>
          </a-col>
        </a-row>

        <a-row :gutter="24">
          <a-col span="12">
            <a-form-item label="车间编码" v-bind="formLayout">
              <a-input v-decorator="['workshopCode']" placeholder="请输入车间编码"/>
            </a-form-item>
          </a-col>
          <a-col span="12">
            <a-form-item label="生产线编码" v-bind="formLayout">
              <a-input v-decorator="['productionLineCode']" placeholder="请输入生产线编码"/>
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

    <!-- 完工汇报弹窗 -->
    <j-modal
      title="完工汇报"
      :width="500"
      :visible="finishVisible"
      @ok="handleFinishSubmit"
      @cancel="finishVisible = false"
      cancelText="取消"
      okText="确定"
    >
      <a-form :form="finishForm" layout="vertical">
        <a-form-item label="完成数量">
          <a-input-number
            v-decorator="['completedQty', {rules: [{required: true, message: '请输入完成数量'}]}]"
            :min="0"
            style="width: 100%"
          />
        </a-form-item>
        <a-form-item label="不合格数量">
          <a-input-number
            v-decorator="['rejectQty', {rules: [{required: true, message: '请输入不合格数量'}]}]"
            :min="0"
            style="width: 100%"
          />
        </a-form-item>
      </a-form>
    </j-modal>

    <!-- 进度查看弹窗 -->
    <j-modal
      title="工单进度"
      :width="600"
      :visible="progressVisible"
      @cancel="progressVisible = false"
      cancelText="关闭"
      :footer="null"
    >
      <a-descriptions bordered :column="1">
        <a-descriptions-item label="工单编号">{{ progressData.orderNo }}</a-descriptions-item>
        <a-descriptions-item label="产品名称">{{ progressData.productName }}</a-descriptions-item>
        <a-descriptions-item label="计划数量">{{ progressData.planQty }}</a-descriptions-item>
        <a-descriptions-item label="完成数量">{{ progressData.completedQty }}</a-descriptions-item>
        <a-descriptions-item label="不合格数量">{{ progressData.rejectQty }}</a-descriptions-item>
        <a-descriptions-item label="完成率">{{ progressData.completionRate }}</a-descriptions-item>
        <a-descriptions-item label="合格率">{{ progressData.passRate }}</a-descriptions-item>
        <a-descriptions-item label="状态">
          <a-badge :status="getStatusBadge(progressData.status)" :text="getStatusText(progressData.status)"/>
        </a-descriptions-item>
      </a-descriptions>
    </j-modal>
  </div>
</template>

<script>
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import { postAction } from '@/api/manage'
import moment from 'moment'

export default {
  name: 'MesProductionOrderList',
  mixins: [JeecgListMixin],
  data() {
    return {
      description: 'MES 生产工单管理',
      url: {
        list: '/wms/mes/productionOrder/list',
        delete: '/wms/mes/productionOrder/delete',
        deleteBatch: '/wms/mes/productionOrder/deleteBatch',
        release: '/wms/mes/productionOrder/release',
        start: '/wms/mes/productionOrder/start',
        finishReport: '/wms/mes/productionOrder/finishReport',
        close: '/wms/mes/productionOrder/close',
        progress: '/wms/mes/productionOrder/progress',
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
          title: '工单编号',
          dataIndex: 'orderNo',
          align: 'center',
          width: 150
        },
        {
          title: '产品名称',
          dataIndex: 'productName',
          align: 'center',
          width: 150
        },
        {
          title: '规格型号',
          dataIndex: 'productSpec',
          align: 'center',
          width: 120
        },
        {
          title: '计划数量',
          dataIndex: 'planQty',
          align: 'center',
          width: 100
        },
        {
          title: '完成数量',
          dataIndex: 'completedQty',
          align: 'center',
          width: 100
        },
        {
          title: '进度',
          dataIndex: 'progress',
          align: 'center',
          width: 150,
          scopedSlots: { customRender: 'progress' }
        },
        {
          title: '优先级',
          dataIndex: 'priority',
          align: 'center',
          width: 80,
          scopedSlots: { customRender: 'priority' }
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
          width: 200,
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
      selectedRowKeys: [],
      selectedRows: [],
      finishVisible: false,
      currentOrder: null,
      progressVisible: false,
      progressData: {}
    }
  },
  methods: {
    getStatusBadge(status) {
      const badgeMap = {
        '0': 'default',
        '1': 'processing',
        '2': 'processing',
        '3': 'success',
        '4': 'default'
      }
      return badgeMap[status] || 'default'
    },
    getStatusText(status) {
      const textMap = {
        '0': '待下达',
        '1': '已下达',
        '2': '生产中',
        '3': '已完工',
        '4': '已关闭'
      }
      return textMap[status] || status
    },
    getPriorityColor(priority) {
      const colorMap = {
        1: 'red',
        2: 'orange',
        3: 'blue',
        4: 'gray'
      }
      return colorMap[priority] || 'default'
    },
    getPriorityText(priority) {
      const textMap = {
        1: '紧急',
        2: '优先',
        3: '普通',
        4: '低'
      }
      return textMap[priority] || '普通'
    },
    calculateProgress(record) {
      if (!record.planQty || record.planQty === 0) return 0
      return Math.round((record.completedQty / record.planQty) * 100)
    },
    handleRelease(record) {
      this.$confirm({
        title: '确认下达',
        content: `确定要下达工单 ${record.orderNo} 吗？`,
        onOk: () => {
          postAction(this.url.release, { orderNo: record.orderNo }).then((res) => {
            if (res.success) {
              this.$message.success('工单下达成功')
              this.loadData()
            } else {
              this.$message.error(res.message || '下达失败')
            }
          }).catch((e) => {
            this.$message.error('下达失败：' + e.message)
          })
        }
      })
    },
    handleStart(record) {
      this.$confirm({
        title: '确认开工',
        content: `确定要开始生产工单 ${record.orderNo} 吗？`,
        onOk: () => {
          postAction(this.url.start, { orderNo: record.orderNo }).then((res) => {
            if (res.success) {
              this.$message.success('开始生产成功')
              this.loadData()
            } else {
              this.$message.error(res.message || '开工失败')
            }
          }).catch((e) => {
            this.$message.error('开工失败：' + e.message)
          })
        }
      })
    },
    handleFinish(record) {
      this.currentOrder = record
      this.finishVisible = true
      this.$nextTick(() => {
        this.finishForm.resetFields()
      })
    },
    handleFinishSubmit() {
      this.finishForm.validateFields((err, values) => {
        if (!err) {
          postAction(this.url.finishReport, {
            orderNo: this.currentOrder.orderNo,
            completedQty: values.completedQty,
            rejectQty: values.rejectQty
          }).then((res) => {
            if (res.success) {
              this.$message.success('完工汇报成功')
              this.finishVisible = false
              this.loadData()
            } else {
              this.$message.error(res.message || '汇报失败')
            }
          }).catch((e) => {
            this.$message.error('汇报失败：' + e.message)
          })
        }
      })
    },
    handleClose(record) {
      this.$confirm({
        title: '确认关闭',
        content: `确定要关闭工单 ${record.orderNo} 吗？`,
        onOk: () => {
          postAction(this.url.close, { orderNo: record.orderNo }).then((res) => {
            if (res.success) {
              this.$message.success('工单关闭成功')
              this.loadData()
            } else {
              this.$message.error(res.message || '关闭失败')
            }
          }).catch((e) => {
            this.$message.error('关闭失败：' + e.message)
          })
        }
      })
    },
    handleProgress(record) {
      this.progressVisible = true
      postAction(this.url.progress, { orderNo: record.orderNo }).then((res) => {
        if (res.success && res.result) {
          this.progressData = {
            ...res.result.order,
            completionRate: res.result.completionRate,
            passRate: res.result.passRate
          }
        }
      }).catch((e) => {
        this.$message.error('加载进度失败：' + e.message)
      })
    },
    handleBatchRelease() {
      if (this.selectedRows.length === 0) {
        this.$message.warning('请先选择要下达的工单')
        return
      }
      
      // 检查是否都是待下达状态
      const hasNotDraft = this.selectedRows.some(row => row.status !== '0')
      if (hasNotDraft) {
        this.$message.warning('选中的工单中存在非待下达状态的工单')
        return
      }
      
      this.$confirm({
        title: '批量下达',
        content: `确定要批量下达 ${this.selectedRows.length} 个工单吗？`,
        onOk: () => {
          const promises = this.selectedRows.map(row => 
            postAction(this.url.release, { orderNo: row.orderNo })
          )
          
          Promise.all(promises).then(() => {
            this.$message.success('批量下达成功')
            this.loadData()
            this.onClearSelected()
          }).catch(() => {
            this.$message.error('批量下达失败')
          })
        }
      })
    },
    onSelectChange(selectedRowKeys, selectedRows) {
      this.selectedRowKeys = selectedRowKeys
      this.selectedRows = selectedRows
    },
    onClearSelected() {
      this.selectedRowKeys = []
      this.selectedRows = []
    }
  }
}
</script>

<style scoped lang="less">
.mes-order-container {
  padding: 24px;
}

.order-card {
  min-height: calc(100vh - 100px);
}
</style>
