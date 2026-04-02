<template>
  <div class="app-container">
    <!-- 搜索表单 -->
    <el-card class="search-card">
      <el-form :inline="true" :model="queryParam">
        <el-form-item label="规则 ID">
          <el-input v-model="queryParam.ruleId" placeholder="请输入规则 ID" clearable />
        </el-form-item>
        <el-form-item label="分摊日期">
          <el-date-picker
            v-model="queryParam.allocDate"
            type="date"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
            placeholder="请选择日期"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 操作按钮 -->
    <el-card class="action-card">
      <el-button type="primary" icon="plus" @click="handleExecute">执行费用分摊</el-button>
      <el-button icon="download" @click="handleExport">导出 Excel</el-button>
    </el-card>

    <!-- 数据表格 -->
    <el-card>
      <el-table
        v-loading="loading"
        :data="dataList"
        border
        stripe
        style="width: 100%"
      >
        <el-table-column type="index" label="序号" width="60" align="center" />
        <el-table-column prop="allocationId" label="分摊 ID" width="180" />
        <el-table-column prop="ruleId" label="规则 ID" width="150" />
        <el-table-column prop="costObjNo" label="成本对象" width="120" />
        <el-table-column prop="allocBaseQty" label="分配基数" width="100" align="right" />
        <el-table-column prop="allocationRatio" label="分配比例" width="100" align="right">
          <template #default="{ row }">
            {{ (row.allocationRatio * 100).toFixed(2) }}%
          </template>
        </el-table-column>
        <el-table-column prop="allocatedAmount" label="分配金额" width="120" align="right">
          <template #default="{ row }">
            ¥{{ Number(row.allocatedAmount || 0).toLocaleString('zh-CN', { minimumFractionDigits: 2 }) }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 'POSTED' ? 'success' : 'info'">
              {{ row.status === 'POSTED' ? '已过账' : '待过账' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" align="center" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleDetail(row)">详情</el-button>
            <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <el-pagination
        v-model:current-page="pagination.current"
        v-model:page-size="pagination.size"
        :total="pagination.total"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="loadData"
        @current-change="loadData"
      />
    </el-card>

    <!-- 执行弹窗 -->
    <el-dialog v-model="executeModal.visible" title="执行费用分摊" width="600px">
      <el-form :model="executeForm" label-width="100px">
        <el-form-item label="分摊规则" required>
          <el-select v-model="executeForm.ruleId" placeholder="请选择" style="width: 100%">
            <el-option label="规则 1 - 按工时分摊" value="1" />
            <el-option label="规则 2 - 按机器工时分摊" value="2" />
            <el-option label="规则 3 - 按数量分摊" value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="分摊日期" required>
          <el-date-picker
            v-model="executeForm.allocDate"
            type="date"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="待分摊总额" required>
          <el-input-number v-model="executeForm.totalAmount" :min="0" :precision="2" style="width: 100%" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="executeModal.visible = false">取消</el-button>
        <el-button type="primary" @click="handleExecuteOk">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { list as getAllocationList, executeAllocation } from '@/api/wms/bms/bmsAllocation'

// 查询参数
const queryParam = reactive({
  ruleId: '',
  allocDate: '',
  current: 1,
  size: 10
})

// 表格数据
const dataList = ref([])
const loading = ref(false)
const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

// 执行弹窗
const executeModal = reactive({
  visible: false
})

const executeForm = reactive({
  ruleId: '',
  allocDate: '',
  totalAmount: 0
})

// 加载数据
const loadData = async () => {
  loading.value = true
  try {
    const res = await getAllocationList(queryParam)
    if (res.code === 200) {
      dataList.value = res.data.records || []
      pagination.total = res.data.total || 0
    }
  } catch (error) {
    ElMessage.error('查询失败')
  } finally {
    loading.value = false
  }
}

// 搜索
const handleSearch = () => {
  pagination.current = 1
  loadData()
}

// 重置
const handleReset = () => {
  queryParam.ruleId = ''
  queryParam.allocDate = ''
  handleSearch()
}

// 执行
const handleExecute = () => {
  executeModal.visible = true
}

// 执行确认
const handleExecuteOk = async () => {
  try {
    const res = await executeAllocation(executeForm)
    if (res.code === 200) {
      ElMessage.success('执行成功')
      executeModal.visible = false
      loadData()
    }
  } catch (error) {
    ElMessage.error('执行失败')
  }
}

// 详情
const handleDetail = (row: any) => {
  ElMessageBox.alert(JSON.stringify(row), '详情', {
    confirmButtonText: '关闭'
  })
}

// 删除
const handleDelete = (row: any) => {
  ElMessage.info('删除功能待实现')
}

// 导出
const handleExport = () => {
  ElMessage.info('导出功能待实现')
}

onMounted(() => {
  loadData()
})
</script>

<style scoped lang="less">
.search-card {
  margin-bottom: 16px;
}

.action-card {
  margin-bottom: 16px;
}
</style>
