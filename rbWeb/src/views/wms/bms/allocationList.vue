<template>
  <div class="app-container">
    <!-- 操作指引 -->
    <OperateGuidance
      :wfUrl="guidanceConfig.wfUrl"
      :stepTips="guidanceConfig.stepTips"
      :title="guidanceConfig.title"
      :tag="guidanceConfig.tag"
      :helpText="guidanceConfig.helpText"
      :helpDescription="guidanceConfig.helpDescription"
      :defaultExpanded="false"
      @expand-change="handleExpandChange"
    />

    <!-- 搜索表单 -->
    <a-card :bordered="false" class="search-card">
      <a-form layout="inline">
        <a-row :gutter="24">
          <a-col :md="8" :sm="24">
            <a-form-item label="规则 ID">
              <a-input
                v-model="queryParam.ruleId"
                placeholder="请输入规则 ID"
                allowClear
              />
            </a-form-item>
          </a-col>
          <a-col :md="8" :sm="24">
            <a-form-item label="分摊日期">
              <a-date-picker
                v-model="queryParam.allocDate"
                format="YYYY-MM-DD"
                placeholder="请选择分摊日期"
                style="width: 100%"
              />
            </a-form-item>
          </a-col>
          <a-col :md="8" :sm="24">
            <span class="table-page-search-submitButtons">
              <a-button type="primary" @click="handleSearch">查询</a-button>
              <a-button style="margin-left: 8px" @click="handleReset">重置</a-button>
            </span>
          </a-col>
        </a-row>
      </a-form>
    </a-card>

    <!-- 操作按钮 -->
    <a-card :bordered="false" class="action-card">
      <a-button type="primary" icon="plus" @click="handleExecute">执行费用分摊</a-button>
      <a-button icon="download" @click="handleExport">导出 Excel</a-button>
    </a-card>

    <!-- 数据表格 -->
    <a-card :bordered="false">
      <a-table
        ref="table"
        size="middle"
        :columns="columns"
        :dataSource="dataList"
        :loading="loading"
        :pagination="ipagination"
        @change="handleTableChange"
      >
        <!-- 序号列 -->
        <span slot="serialSlot" slot-scope="text, record, index">
          {{ (ipagination.current - 1) * ipagination.pageSize + index + 1 }}
        </span>

        <!-- 金额格式化 -->
        <span slot="amountFormat" slot-scope="text">
          ¥ {{ text ? Number(text).toLocaleString('zh-CN', { minimumFractionDigits: 2, maximumFractionDigits: 2 }) : '0.00' }}
        </span>

        <!-- 比例格式化 -->
        <span slot="ratioFormat" slot-scope="text">
          {{ text ? (text * 100).toFixed(2) + '%' : '0.00%' }}
        </span>

        <!-- 状态格式化 -->
        <span slot="statusFormat" slot-scope="text">
          <a-badge 
            :status="text === 'POSTED' ? 'success' : 'processing'" 
            :text="text === 'POSTED' ? '已过账' : '待过账'"
          />
        </span>

        <!-- 操作列 -->
        <span slot="actionSlot" slot-scope="text, record">
          <a @click="handleDetail(record)">详情</a>
          <a-divider type="vertical" />
          <a-popconfirm
            title="确定删除该记录吗？"
            ok-text="确定"
            cancel-text="取消"
            @confirm="handleDelete(record)"
          >
            <a href="#">删除</a>
          </a-popconfirm>
        </span>
      </a-table>
    </a-card>

    <!-- 执行费用分摊弹窗 -->
    <j-modal
      v-model="executeModal.visible"
      :title="'执行费用分摊'"
      width="600px"
      @ok="handleExecuteOk"
    >
      <a-form :form="executeForm" layout="vertical">
        <a-form-item label="分摊规则">
          <a-select
            v-decorator="['ruleId', { rules: [{ required: true, message: '请选择分摊规则' }] }]"
            placeholder="请选择分摊规则"
          >
            <a-select-option value="1">规则 1 - 按工时分摊</a-select-option>
            <a-select-option value="2">规则 2 - 按机器工时分摊</a-select-option>
            <a-select-option value="3">规则 3 - 按数量分摊</a-select-option>
          </a-select>
        </a-form-item>

        <a-form-item label="分摊日期">
          <a-date-picker
            v-decorator="['allocDate', { rules: [{ required: true, message: '请选择分摊日期' }] }]"
            format="YYYY-MM-DD"
            style="width: 100%"
          />
        </a-form-item>

        <a-form-item label="待分摊总额">
          <a-input-number
            v-decorator="['totalAmount', { rules: [{ required: true, message: '请输入待分摊总额' }] }]"
            style="width: 100%"
            :min="0"
            :precision="2"
            placeholder="请输入金额"
          />
        </a-form-item>
      </a-form>
    </j-modal>

    <!-- 详情弹窗 -->
    <j-modal
      v-model="detailModal.visible"
      :title="'分摊明细详情'"
      width="800px"
      :footer="null"
    >
      <a-descriptions bordered :column="2">
        <a-descriptions-item label="分摊 ID">{{ detailData.allocationId }}</a-descriptions-item>
        <a-descriptions-item label="规则 ID">{{ detailData.ruleId }}</a-descriptions-item>
        <a-descriptions-item label="成本对象">{{ detailData.costObjNo }}</a-descriptions-item>
        <a-descriptions-item label="分配基数">{{ detailData.allocBaseQty }}</a-descriptions-item>
        <a-descriptions-item label="分配比例">
          {{ (detailData.allocationRatio * 100).toFixed(2) }}%
        </a-descriptions-item>
        <a-descriptions-item label="分配金额">
          ¥ {{ Number(detailData.allocatedAmount).toLocaleString('zh-CN', { minimumFractionDigits: 2 }) }}
        </a-descriptions-item>
        <a-descriptions-item label="状态">
          <a-badge 
            :status="detailData.status === 'POSTED' ? 'success' : 'processing'" 
            :text="detailData.status === 'POSTED' ? '已过账' : '待过账'"
          />
        </a-descriptions-item>
        <a-descriptions-item label="备注">{{ detailData.remark }}</a-descriptions-item>
      </a-descriptions>
    </j-modal>
  </div>
</template>

<script>
import { list, executeAllocation, exportExcel } from '@/api/wms/bms/bmsAllocation'
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import { Form as AForm, Input as AInput, Select as ASelect, DatePicker as ADatePicker, InputNumber as AInputNumber } from 'ant-design-vue'
import OperateGuidance from '@/components/OperateGuidance'

export default {
  name: 'BmsAllocationList',
  mixins: [JeecgListMixin, mixinDevice],
  components: {
    AForm,
    AInput,
    ASelect,
    ADatePicker,
    AInputNumber,
    OperateGuidance
  },
  data () {
    return {
      // 操作指引配置
      guidanceConfig: {
        title: '💡 成本分摊操作指引',
        tag: { text: '新手必看', color: 'red' },
        wfUrl: '', // 可配置指引图片 URL
        stepTips: [
          { 
            text: '选择分摊规则', 
            description: '点击「执行费用分摊」按钮，在弹窗中选择合适的分摊规则（如按工时分摊、按机器工时分摊等）',
            img: ''
          },
          { 
            text: '填写分摊信息', 
            description: '输入分摊日期和待分摊总额，系统会根据选择的分配基数自动计算各成本对象的分配比例',
            img: ''
          },
          { 
            text: '确认并执行', 
            description: '确认信息无误后点击确定，系统将自动生成成本分摊记录并保存',
            img: ''
          },
          { 
            text: '查看分摊明细', 
            description: '在列表中查看已生成的分摊记录，支持按规则 ID、分摊日期等条件筛选',
            img: ''
          }
        ],
        helpText: '温馨提示：成本分摊是将总费用按照一定规则分配到不同的成本对象（如部门、仓库、供应商等）。',
        helpDescription: '分配基数包括工时、机器工时、数量、金额等维度，请根据实际业务选择合适的分摊规则。'
      },
      // 表格列配置
      columns: [
        {
          title: '序号',
          scopedSlots: { customRender: 'serialSlot' },
          width: 60,
          align: 'center'
        },
        {
          title: '分摊 ID',
          dataIndex: 'allocationId',
          width: 180
        },
        {
          title: '规则 ID',
          dataIndex: 'ruleId',
          width: 150
        },
        {
          title: '成本对象',
          dataIndex: 'costObjNo',
          width: 120
        },
        {
          title: '分配基数',
          dataIndex: 'allocBaseQty',
          width: 100,
          align: 'right'
        },
        {
          title: '分配比例',
          dataIndex: 'allocationRatio',
          width: 100,
          align: 'right',
          scopedSlots: { customRender: 'ratioFormat' }
        },
        {
          title: '分配金额',
          dataIndex: 'allocatedAmount',
          width: 120,
          align: 'right',
          scopedSlots: { customRender: 'amountFormat' }
        },
        {
          title: '状态',
          dataIndex: 'status',
          width: 80,
          align: 'center',
          scopedSlots: { customRender: 'statusFormat' }
        },
        {
          title: '操作',
          dataIndex: 'action',
          width: 150,
          align: 'center',
          fixed: 'right',
          scopedSlots: { customRender: 'actionSlot' }
        }
      ],
      // 执行弹窗
      executeModal: {
        visible: false
      },
      executeForm: this.$form.createForm(this),
      // 详情弹窗
      detailModal: {
        visible: false
      },
      detailData: {}
    }
  },
  methods: {
    // 获取数据源
    getDataSource () {
      return list(this.queryParam).then(res => {
        if (res.code === 200) {
          return res.data
        }
        throw new Error(res.msg || '查询失败')
      })
    },

    // 执行费用分摊
    handleExecute () {
      this.executeModal.visible = true
    },

    // 执行确认
    handleExecuteOk () {
      this.executeForm.validateFields((err, values) => {
        if (!err) {
          this.confirmLoading = true
          executeAllocation(values)
            .then(res => {
              if (res.code === 200) {
                this.$message.success('执行成功')
                this.executeModal.visible = false
                this.loadData()
              } else {
                this.$message.error(res.msg || '执行失败')
              }
            })
            .finally(() => {
              this.confirmLoading = false
            })
        }
      })
    },

    // 查看详情
    handleDetail (record) {
      this.detailData = { ...record }
      this.detailModal.visible = true
    },

    // 删除
    handleDelete (record) {
      this.$message.info('删除功能待实现')
    },

    // 导出 Excel
    handleExport () {
      exportExcel(this.queryParam).then(blob => {
        const url = window.URL.createObjectURL(blob)
        const link = document.createElement('a')
        link.href = url
        link.download = `成本分摊明细_${new Date().getTime()}.xlsx`
        link.click()
        window.URL.revokeObjectURL(url)
      }).catch(() => {
        this.$message.error('导出失败')
      })
    },

    // 展开/收起变化
    handleExpandChange (expanded) {
      console.log('操作指引展开状态:', expanded)
    }
  }
}
</script>

<style lang="less" scoped>
.search-card {
  margin-bottom: 16px;
}

.action-card {
  margin-bottom: 16px;
}

.table-page-search-submitButtons {
  float: right;
  white-space: nowrap;
}
</style>
