<template>
  <div class="delivery-schedule-container">
    <a-card :bordered="false" class="schedule-card">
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
              <a-form-item label="交货单号">
                <a-input v-model="queryParam.deliveryNo" placeholder="请输入交货单号"/>
              </a-form-item>
            </a-col>
            <a-col :md="8" :sm="24">
              <a-form-item label="状态">
                <a-select v-model="queryParam.status" placeholder="请选择状态" allow-clear>
                  <a-select-option value="PLANNED">计划</a-select-option>
                  <a-select-option value="SCHEDULED">已排程</a-select-option>
                  <a-select-option value="IN_PROGRESS">进行中</a-select-option>
                  <a-select-option value="COMPLETED">已完成</a-select-option>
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
        <a-button type="primary" icon="plus" @click="handleAdd">新增交货计划</a-button>
        <a-button @click="handleBatchCreate" icon="appstore">批量创建</a-button>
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
          <template slot="planDeliveryDate" slot-scope="text, record">
            {{ formatDate(record.planDeliveryDate) }}
          </template>
          <template slot="actualDeliveryDate" slot-scope="text, record">
            {{ record.actualDeliveryDate ? formatDate(record.actualDeliveryDate) : '-' }}
          </template>
          <template slot="action" slot-scope="text, record">
            <a-space size="small">
              <a @click="handleEdit(record)">编辑</a>
              <a-divider type="vertical"/>
              <a @click="handleConfirm(record)" v-if="record.status === 'PLANNED' || record.status === 'SCHEDULED'">确认交货</a>
              <a-divider type="vertical"/>
              <a @click="handleCancel(record)" v-if="record.status !== 'COMPLETED' && record.status !== 'CANCELLED'">取消</a>
              <a-divider type="vertical"/>
              <a @click="handleDetail(record)">详情</a>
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
            <a-form-item label="交货单号" v-bind="formLayout">
              <a-input
                v-decorator="['deliveryNo', {rules: [{required: true, message: '请输入交货单号'}]}]"
                placeholder="请输入交货单号"
                :disabled="!!model.id"
              />
            </a-form-item>
          </a-col>
        </a-row>

        <a-row :gutter="24">
          <a-col span="12">
            <a-form-item label="计划交货日期" v-bind="formLayout">
              <a-date-picker
                v-decorator="['planDeliveryDate', {rules: [{required: true, message: '请选择计划交货日期'}]}]"
                style="width: 100%"
                format="YYYY-MM-DD"
              />
            </a-form-item>
          </a-col>
          <a-col span="12">
            <a-form-item label="仓库编码" v-bind="formLayout">
              <a-input v-decorator="['warehouseCode']" placeholder="请输入仓库编码"/>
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

    <!-- 确认交货弹窗 -->
    <j-modal
      title="确认交货"
      :width="500"
      :visible="confirmVisible"
      @ok="handleConfirmSubmit"
      @cancel="confirmVisible = false"
      cancelText="取消"
      okText="确定"
    >
      <a-form :form="confirmForm" layout="vertical">
        <a-form-item label="实际收货数量">
          <a-input-number
            v-decorator="['actualQty', {rules: [{required: true, message: '请输入实际收货数量'}]}]"
            :min="0"
            style="width: 100%"
          />
        </a-form-item>
        <a-form-item label="合格数量">
          <a-input-number
            v-decorator="['passQty', {rules: [{required: true, message: '请输入合格数量'}]}]"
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
  </div>
</template>

<script>
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import { getAction, postAction } from '@/api/manage'
import moment from 'moment'

export default {
  name: 'SupDeliverySchedule',
  mixins: [JeecgListMixin],
  data() {
    return {
      description: '交货计划管理',
      url: {
        list: '/wms/sup/deliverySchedule/list',
        delete: '/wms/sup/deliverySchedule/delete',
        create: '/wms/sup/deliverySchedule/create',
        update: '/wms/sup/deliverySchedule/update',
        confirm: '/wms/sup/deliverySchedule/confirm',
        cancel: '/wms/sup/deliverySchedule/cancel',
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
          title: '供应商编码',
          dataIndex: 'supplierCode',
          align: 'center',
          width: 150
        },
        {
          title: '交货单号',
          dataIndex: 'deliveryNo',
          align: 'center',
          width: 180
        },
        {
          title: '计划交货日期',
          dataIndex: 'planDeliveryDate',
          align: 'center',
          width: 120,
          scopedSlots: { customRender: 'planDeliveryDate' }
        },
        {
          title: '实际交货日期',
          dataIndex: 'actualDeliveryDate',
          align: 'center',
          width: 120,
          scopedSlots: { customRender: 'actualDeliveryDate' }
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
      confirmVisible: false,
      currentRecord: null
    }
  },
  methods: {
    formatDate(value) {
      if (!value) return '-'
      return moment(value).format('YYYY-MM-DD')
    },
    getStatusBadge(status) {
      const badgeMap = {
        'PLANNED': 'default',
        'SCHEDULED': 'processing',
        'IN_PROGRESS': 'processing',
        'COMPLETED': 'success',
        'CANCELLED': 'default'
      }
      return badgeMap[status] || 'default'
    },
    getStatusText(status) {
      const textMap = {
        'PLANNED': '计划',
        'SCHEDULED': '已排程',
        'IN_PROGRESS': '进行中',
        'COMPLETED': '已完成',
        'CANCELLED': '已取消'
      }
      return textMap[status] || status
    },
    handleConfirm(record) {
      this.currentRecord = record
      this.confirmVisible = true
      this.$nextTick(() => {
        this.confirmForm.resetFields()
      })
    },
    handleConfirmSubmit() {
      this.confirmForm.validateFields((err, values) => {
        if (!err) {
          postAction(this.url.confirm, {
            deliveryNo: this.currentRecord.deliveryNo,
            actualQty: values.actualQty,
            passQty: values.passQty,
            rejectQty: values.rejectQty
          }).then((res) => {
            if (res.success) {
              this.$message.success('交货确认成功')
              this.confirmVisible = false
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
        content: `确定要取消交货计划 ${record.deliveryNo} 吗？`,
        onOk: () => {
          postAction(this.url.cancel, {
            scheduleId: record.id,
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
    handleBatchCreate() {
      this.$message.info('批量创建功能开发中...')
    }
  }
}
</script>

<style scoped lang="less">
.delivery-schedule-container {
  padding: 24px;
}

.schedule-card {
  min-height: calc(100vh - 100px);
}
</style>
