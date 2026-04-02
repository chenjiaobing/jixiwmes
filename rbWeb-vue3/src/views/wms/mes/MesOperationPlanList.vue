<template>
  <div class="operation-plan-container">
    <a-card :bordered="false" class="operation-card">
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
              <a-form-item label="工序编码">
                <a-input v-model="queryParam.operationCode" placeholder="请输入工序编码"/>
              </a-form-item>
            </a-col>
            <a-col :md="8" :sm="24">
              <a-form-item label="状态">
                <a-select v-model="queryParam.status" placeholder="请选择状态" allow-clear>
                  <a-select-option value="0">待生产</a-select-option>
                  <a-select-option value="1">生产中</a-select-option>
                  <a-select-option value="2">已完成</a-select-option>
                  <a-select-option value="3">已暂停</a-select-option>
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
        <a-button type="primary" icon="plus" @click="handleAdd">新建工序</a-button>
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
          <template slot="operationSeq" slot-scope="text">
            <a-tag color="blue">{{ text }}</a-tag>
          </template>
          <template slot="progress" slot-scope="text, record">
            <a-progress 
              :percent="calculateProgress(record)" 
              :status="record.status === '2' ? 'success' : 'active'"
            />
          </template>
          <template slot="timeRate" slot-scope="text, record">
            <span v-if="record.standardTime && record.actualTime">
              {{ (record.actualTime / record.standardTime * 100).toFixed(1) }}%
            </span>
            <span v-else>-</span>
          </template>
          <template slot="action" slot-scope="text, record">
            <a-space size="small">
              <a @click="handleEdit(record)">编辑</a>
              <a-divider type="vertical"/>
              <a @click="handleStart(record)" v-if="record.status === '0'">开工</a>
              <a-divider type="vertical"/>
              <a @click="handlePause(record)" v-if="record.status === '1'">暂停</a>
              <a @click="handleResume(record)" v-if="record.status === '3'">恢复</a>
              <a-divider type="vertical"/>
              <a @click="handleComplete(record)" v-if="record.status !== '2'">完成</a>
              <a-divider type="vertical"/>
              <a @click="handleReportWork(record)">报工</a>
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
            <a-form-item label="工序编码" v-bind="formLayout">
              <a-input
                v-decorator="['operationCode', {rules: [{required: true, message: '请输入工序编码'}]}]"
                placeholder="请输入工序编码"
              />
            </a-form-item>
          </a-col>
        </a-row>

        <a-row :gutter="24">
          <a-col span="12">
            <a-form-item label="工序名称" v-bind="formLayout">
              <a-input
                v-decorator="['operationName', {rules: [{required: true, message: '请输入工序名称'}]}]"
                placeholder="请输入工序名称"
              />
            </a-form-item>
          </a-col>
          <a-col span="12">
            <a-form-item label="工序顺序" v-bind="formLayout">
              <a-input-number
                v-decorator="['operationSeq', {rules: [{required: true, message: '请输入工序顺序'}]}]"
                :min="1"
                style="width: 100%"
              />
            </a-form-item>
          </a-col>
        </a-row>

        <a-row :gutter="24">
          <a-col span="12">
            <a-form-item label="工作中心编码" v-bind="formLayout">
              <a-input v-decorator="['workCenterCode']" placeholder="请输入工作中心编码"/>
            </a-form-item>
          </a-col>
          <a-col span="12">
            <a-form-item label="工作中心名称" v-bind="formLayout">
              <a-input v-decorator="['workCenterName']" placeholder="请输入工作中心名称"/>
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
            <a-form-item label="标准工时 (分钟)" v-bind="formLayout">
              <a-input-number
                v-decorator="['standardTime', {rules: [{required: true, message: '请输入标准工时'}]}]"
                :min="0"
                :precision="2"
                style="width: 100%"
              />
            </a-form-item>
          </a-col>
          <a-col span="8">
            <a-form-item label="备注" v-bind="formLayout">
              <a-input v-decorator="['remark']" placeholder="请输入备注"/>
            </a-form-item>
          </a-col>
        </a-row>
      </a-form>
    </j-modal>

    <!-- 完工汇报弹窗 -->
    <j-modal
      title="工序完工汇报"
      :width="600"
      :visible="completeVisible"
      @ok="handleCompleteSubmit"
      @cancel="completeVisible = false"
      cancelText="取消"
      okText="确定"
    >
      <a-form :form="completeForm" layout="vertical">
        <a-alert 
          message="请确保数量之和等于计划数量" 
          type="info" 
          show-icon 
          style="margin-bottom: 16px;"
        />
        
        <a-form-item label="合格数量">
          <a-input-number
            v-decorator="['passQty', {rules: [{required: true, message: '请输入合格数量'}]}]"
            :min="0"
            style="width: 100%"
            @change="validateTotalQty"
          />
        </a-form-item>
        
        <a-form-item label="不合格数量">
          <a-input-number
            v-decorator="['rejectQty', {rules: [{required: true, message: '请输入不合格数量'}]}]"
            :min="0"
            style="width: 100%"
            @change="validateTotalQty"
          />
        </a-form-item>
        
        <a-form-item label="报废数量">
          <a-input-number
            v-decorator="['scrapQty', {rules: [{required: true, message: '请输入报废数量'}]}]"
            :min="0"
            style="width: 100%"
            @change="validateTotalQty"
          />
        </a-form-item>
        
        <a-divider/>
        
        <a-alert 
          :message="`合计：${totalQty} / 计划：${currentPlanQty}`"
          :type="totalQty === currentPlanQty ? 'success' : 'warning'"
          show-icon
        />
      </a-form>
    </j-modal>

    <!-- 报工弹窗 -->
    <j-modal
      title="工序报工"
      :width="500"
      :visible="reportWorkVisible"
      @ok="handleReportWorkSubmit"
      @cancel="reportWorkVisible = false"
      cancelText="取消"
      okText="确定"
    >
      <a-form :form="reportWorkForm" layout="vertical">
        <a-form-item label="实际工时 (分钟)">
          <a-input-number
            v-decorator="['actualTime', {rules: [{required: true, message: '请输入实际工时'}]}]"
            :min="0"
            :precision="2"
            style="width: 100%"
          />
        </a-form-item>
        
        <a-form-item label="操作工编码">
          <a-input v-decorator="['operatorCode']" placeholder="请输入操作工编码"/>
        </a-form-item>
      </a-form>
    </j-modal>

    <!-- 进度查看弹窗 -->
    <j-modal
      title="工序进度"
      :width="700"
      :visible="progressVisible"
      @cancel="progressVisible = false"
      cancelText="关闭"
      :footer="null"
    >
      <a-descriptions bordered :column="2">
        <a-descriptions-item label="工序编码">{{ progressData.operationCode }}</a-descriptions-item>
        <a-descriptions-item label="工序名称">{{ progressData.operationName }}</a-descriptions-item>
        <a-descriptions-item label="工序顺序">{{ progressData.operationSeq }}</a-descriptions-item>
        <a-descriptions-item label="工作中心">{{ progressData.workCenterName }}</a-descriptions-item>
        <a-descriptions-item label="计划数量">{{ progressData.planQty }}</a-descriptions-item>
        <a-descriptions-item label="合格数量">{{ progressData.passQty || 0 }}</a-descriptions-item>
        <a-descriptions-item label="不合格数量">{{ progressData.rejectQty || 0 }}</a-descriptions-item>
        <a-descriptions-item label="报废数量">{{ progressData.scrapQty || 0 }}</a-descriptions-item>
        <a-descriptions-item label="标准工时">{{ progressData.standardTime }}分钟</a-descriptions-item>
        <a-descriptions-item label="实际工时">{{ progressData.actualTime || 0 }}分钟</a-descriptions-item>
        <a-descriptions-item label="完成率">{{ progressData.completionRate }}</a-descriptions-item>
        <a-descriptions-item label="合格率">{{ progressData.passRate }}</a-descriptions-item>
        <a-descriptions-item label="工时达成率">{{ progressData.timeRate }}</a-descriptions-item>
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

export default {
  name: 'MesOperationPlanList',
  mixins: [JeecgListMixin],
  data() {
    return {
      description: 'MES 工序计划管理',
      url: {
        list: '/wms/mes/operationPlan/list',
        delete: '/wms/mes/operationPlan/delete',
        deleteBatch: '/wms/mes/operationPlan/deleteBatch',
        start: '/wms/mes/operationPlan/start',
        pause: '/wms/mes/operationPlan/pause',
        resume: '/wms/mes/operationPlan/resume',
        complete: '/wms/mes/operationPlan/complete',
        reportWork: '/wms/mes/operationPlan/reportWork',
        progress: '/wms/mes/operationPlan/progress',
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
          title: '工序顺序',
          dataIndex: 'operationSeq',
          align: 'center',
          width: 80,
          scopedSlots: { customRender: 'operationSeq' }
        },
        {
          title: '工序编码',
          dataIndex: 'operationCode',
          align: 'center',
          width: 120
        },
        {
          title: '工序名称',
          dataIndex: 'operationName',
          align: 'center',
          width: 120
        },
        {
          title: '工作中心',
          dataIndex: 'workCenterName',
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
          title: '合格数量',
          dataIndex: 'passQty',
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
          title: '工时达成率',
          dataIndex: 'timeRate',
          align: 'center',
          width: 100,
          scopedSlots: { customRender: 'timeRate' }
        },
        {
          title: '标准工时',
          dataIndex: 'standardTime',
          align: 'center',
          width: 100
        },
        {
          title: '实际工时',
          dataIndex: 'actualTime',
          align: 'center',
          width: 100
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
          width: 250,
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
      completeVisible: false,
      currentOperation: null,
      totalQty: 0,
      currentPlanQty: 0,
      reportWorkVisible: false,
      progressVisible: false,
      progressData: {}
    }
  },
  methods: {
    getStatusBadge(status) {
      const badgeMap = {
        '0': 'default',
        '1': 'processing',
        '2': 'success',
        '3': 'warning'
      }
      return badgeMap[status] || 'default'
    },
    getStatusText(status) {
      const textMap = {
        '0': '待生产',
        '1': '生产中',
        '2': '已完成',
        '3': '已暂停'
      }
      return textMap[status] || status
    },
    calculateProgress(record) {
      if (!record.planQty || record.planQty === 0) return 0
      const actualQty = (record.passQty || 0) + (record.rejectQty || 0) + (record.scrapQty || 0)
      return Math.round((actualQty / record.planQty) * 100)
    },
    validateTotalQty() {
      this.$nextTick(() => {
        const passQty = this.completeForm.getFieldValue('passQty') || 0
        const rejectQty = this.completeForm.getFieldValue('rejectQty') || 0
        const scrapQty = this.completeForm.getFieldValue('scrapQty') || 0
        this.totalQty = passQty + rejectQty + scrapQty
      })
    },
    handleStart(record) {
      this.$confirm({
        title: '确认开工',
        content: `确定要开始工序 ${record.operationName} 吗？`,
        onOk: () => {
          postAction(this.url.start, { id: record.id }).then((res) => {
            if (res.success) {
              this.$message.success('工序开始成功')
              this.loadData()
            } else {
              this.$message.error(res.message || '开始失败')
            }
          }).catch((e) => {
            this.$message.error('开始失败：' + e.message)
          })
        }
      })
    },
    handlePause(record) {
      this.$confirm({
        title: '确认暂停',
        content: `确定要暂停工序 ${record.operationName} 吗？`,
        onOk: () => {
          postAction(this.url.pause, { id: record.id }).then((res) => {
            if (res.success) {
              this.$message.success('工序暂停成功')
              this.loadData()
            } else {
              this.$message.error(res.message || '暂停失败')
            }
          }).catch((e) => {
            this.$message.error('暂停失败：' + e.message)
          })
        }
      })
    },
    handleResume(record) {
      this.$confirm({
        title: '确认恢复',
        content: `确定要恢复工序 ${record.operationName} 吗？`,
        onOk: () => {
          postAction(this.url.resume, { id: record.id }).then((res) => {
            if (res.success) {
              this.$message.success('工序恢复成功')
              this.loadData()
            } else {
              this.$message.error(res.message || '恢复失败')
            }
          }).catch((e) => {
            this.$message.error('恢复失败：' + e.message)
          })
        }
      })
    },
    handleComplete(record) {
      this.currentOperation = record
      this.currentPlanQty = record.planQty
      this.totalQty = 0
      this.completeVisible = true
      this.$nextTick(() => {
        this.completeForm.resetFields()
      })
    },
    handleCompleteSubmit() {
      this.completeForm.validateFields((err, values) => {
        if (!err) {
          // 验证数量
          if (this.totalQty !== this.currentPlanQty) {
            this.$message.error(`数量不匹配！计划:${this.currentPlanQty}, 合计:${this.totalQty}`)
            return
          }
          
          postAction(this.url.complete, {
            id: this.currentOperation.id,
            passQty: values.passQty,
            rejectQty: values.rejectQty,
            scrapQty: values.scrapQty
          }).then((res) => {
            if (res.success) {
              this.$message.success('工序完成成功')
              this.completeVisible = false
              this.loadData()
            } else {
              this.$message.error(res.message || '完成失败')
            }
          }).catch((e) => {
            this.$message.error('完成失败：' + e.message)
          })
        }
      })
    },
    handleReportWork(record) {
      this.currentOperation = record
      this.reportWorkVisible = true
      this.$nextTick(() => {
        this.reportWorkForm.resetFields()
      })
    },
    handleReportWorkSubmit() {
      this.reportWorkForm.validateFields((err, values) => {
        if (!err) {
          postAction(this.url.reportWork, {
            id: this.currentOperation.id,
            actualTime: values.actualTime,
            operatorCode: values.operatorCode
          }).then((res) => {
            if (res.success) {
              this.$message.success('报工成功')
              this.reportWorkVisible = false
              this.loadData()
            } else {
              this.$message.error(res.message || '报工失败')
            }
          }).catch((e) => {
            this.$message.error('报工失败：' + e.message)
          })
        }
      })
    },
    handleProgress(record) {
      this.progressVisible = true
      postAction(this.url.progress, { id: record.id }).then((res) => {
        if (res.success && res.result) {
          this.progressData = {
            ...res.result.operation,
            completionRate: res.result.completionRate,
            passRate: res.result.passRate,
            timeRate: res.result.timeRate
          }
        }
      }).catch((e) => {
        this.$message.error('加载进度失败：' + e.message)
      })
    },
    handleBatchCreate() {
      this.$message.info('批量创建功能开发中...')
    }
  }
}
</script>

<style scoped lang="less">
.operation-plan-container {
  padding: 24px;
}

.operation-card {
  min-height: calc(100vh - 100px);
}
</style>
