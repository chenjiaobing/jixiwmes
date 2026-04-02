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
            <a-form-item label="部门编码">
              <a-input v-model="queryParam.deptCode" placeholder="请输入部门编码" allowClear />
            </a-form-item>
          </a-col>
          <a-col :md="8" :sm="24">
            <a-form-item label="预算年份">
              <a-input-number v-model="queryParam.year" :min="2020" :max="2030" placeholder="请输入年份" style="width: 100%" />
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
      <a-button type="primary" icon="plus" @click="handleAdd">编制预算</a-button>
      <a-button icon="sync" @click="handleRefresh">刷新数据</a-button>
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
        <!-- 金额格式化 -->
        <span slot="amountFormat" slot-scope="text">
          ¥ {{ text ? Number(text).toLocaleString('zh-CN', { minimumFractionDigits: 2 }) : '0.00' }}
        </span>

        <!-- 执行率进度条 -->
        <span slot="executionRateFormat" slot-scope="text, record">
          <a-progress 
            :percent="(text * 100).toFixed(2)" 
            :status="text > 1 ? 'exception' : (text > 0.8 ? 'active' : 'normal')"
            :format="percent => (percent).toFixed(2) + '%'"
          />
        </span>

        <!-- 状态格式化 -->
        <span slot="statusFormat" slot-scope="text">
          <a-badge 
            :status="text === 'ACTIVE' ? 'success' : 'default'" 
            :text="text === 'ACTIVE' ? '生效' : '停用'"
          />
        </span>

        <!-- 操作列 -->
        <span slot="actionSlot" slot-scope="text, record">
          <a @click="handleQuery(record)">查询</a>
          <a-divider type="vertical" />
          <a @click="handleAdjust(record)">调整</a>
          <a-divider type="vertical" />
          <a-popconfirm title="确定删除吗？" ok-text="确定" cancel-text="取消" @confirm="handleDelete(record)">
            <a href="#">删除</a>
          </a-popconfirm>
        </span>
      </a-table>
    </a-card>
  </div>
</template>

<script>
import { list, queryBudget, adjustBudget } from '@/api/wms/bms/bmsBudget'
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import OperateGuidance from '@/components/OperateGuidance'
import { loadGuidanceConfig } from '@/config/operateGuidance'

export default {
  name: 'BmsBudgetList',
  mixins: [JeecgListMixin],
  components: {
    OperateGuidance
  },
  data () {
    return {
      // 操作指引配置（初始为空，从后端加载）
      guidanceConfig: {},
      columns: [
        { title: '预算 ID', dataIndex: 'budgetId', width: 150 },
        { title: '预算编号', dataIndex: 'budgetNo', width: 180 },
        { title: '部门编码', dataIndex: 'deptCode', width: 100 },
        { title: '预算类型', dataIndex: 'budgetType', width: 80 },
        { title: '预算年度', dataIndex: 'budgetYear', width: 80, align: 'center' },
        { title: '预算月份', dataIndex: 'budgetMonth', width: 80, align: 'center' },
        { 
          title: '预算金额', 
          dataIndex: 'budgetAmount', 
          width: 120, 
          align: 'right',
          scopedSlots: { customRender: 'amountFormat' }
        },
        { 
          title: '实际金额', 
          dataIndex: 'actualAmount', 
          width: 120, 
          align: 'right',
          scopedSlots: { customRender: 'amountFormat' }
        },
        { 
          title: '执行率', 
          dataIndex: 'executionRate', 
          width: 150, 
          align: 'center',
          scopedSlots: { customRender: 'executionRateFormat' }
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
          width: 180,
          align: 'center',
          fixed: 'right',
          scopedSlots: { customRender: 'actionSlot' }
        }
      ]
    }
  },
  methods: {
    getDataSource () {
      return list(this.queryParam).then(res => {
        if (res.code === 200) return res.data
        throw new Error(res.msg || '查询失败')
      })
    },

    handleAdd () {
      this.$message.info('编制预算功能待实现')
    },

    handleQuery (record) {
      queryBudget(record.deptCode, record.budgetYear, record.budgetMonth)
        .then(res => {
          if (res.code === 200) {
            this.$info({
              title: '预算执行详情',
              content: (
                <div>
                  <p>预算金额：¥{Number(res.data.budget.budgetAmount).toLocaleString()}</p>
                  <p>实际金额：¥{Number(res.data.budget.actualAmount).toLocaleString()}</p>
                  <p>执行率：{res.data.executionRate}</p>
                  <p>剩余金额：¥{Number(res.data.remainingAmount).toLocaleString()}</p>
                </div>
              )
            })
          }
        })
    },

    handleAdjust (record) {
      this.$prompt('请输入调整后金额', '预算调整', {
        inputValue: record.budgetAmount,
        confirmButtonText: '确定',
        cancelButtonText: '取消'
      }).then(({ value }) => {
        adjustBudget(record.budgetId, parseFloat(value), '手动调整')
          .then(res => {
            if (res.code === 200) {
              this.$message.success('调整成功')
              this.loadData()
            }
          })
      }).catch(() => {})
    },

    handleDelete (record) {
      this.$message.info('删除功能待实现')
    },

    handleRefresh () {
      this.loadData()
    },

    // 展开/收起变化
    handleExpandChange (expanded) {
      console.log('操作指引展开状态:', expanded)
    }
  },
  async mounted() {
    // 动态加载操作指引配置
    this.guidanceConfig = await loadGuidanceConfig('BMS_BUDGET')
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
</style>
