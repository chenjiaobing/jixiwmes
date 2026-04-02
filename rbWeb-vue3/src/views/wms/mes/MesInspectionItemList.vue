<template>
  <div class="inspection-item-container">
    <a-card :bordered="false" class="item-card">
      <!-- 查询区域 -->
      <div class="table-page-search-wrapper">
        <a-form layout="inline">
          <a-row :gutter="48">
            <a-col :md="8" :sm="24">
              <a-form-item label="检验项目编码">
                <a-input v-model="queryParam.itemCode" placeholder="请输入检验项目编码"/>
              </a-form-item>
            </a-col>
            <a-col :md="8" :sm="24">
              <a-form-item label="检验项目名称">
                <a-input v-model="queryParam.itemName" placeholder="请输入检验项目名称"/>
              </a-form-item>
            </a-col>
            <a-col :md="8" :sm="24">
              <a-form-item label="检验类型">
                <a-select v-model="queryParam.inspectionType" placeholder="请选择检验类型" allow-clear>
                  <a-select-option :value="1">尺寸</a-select-option>
                  <a-select-option :value="2">外观</a-select-option>
                  <a-select-option :value="3">性能</a-select-option>
                  <a-select-option :value="4">材质</a-select-option>
                  <a-select-option :value="5">功能</a-select-option>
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
        <a-button type="primary" icon="plus" @click="handleAdd">新建检验项目</a-button>
        <a-button @click="handleTestJudge" icon="experiment">质量判定测试</a-button>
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
          <template #inspectionType="{ text }">
            <a-tag :color="getTypeColor(text)">{{ getTypeText(text) }}</a-tag>
          </template>
          <template #status="{ text }">
            <a-badge :status="text === '1' ? 'success' : 'default'" :text="text === '1' ? '启用' : '停用'"/>
          </template>
          <template #action="{ record }">
            <a-space size="small">
              <a @click="handleEdit(record)">编辑</a>
              <a-divider type="vertical"/>
              <a @click="handleViewStandard(record)">检验标准</a>
              <a-divider type="vertical"/>
              <a @click="handleTestJudgeItem(record)">判定测试</a>
            </a-space>
          </template>
        </a-table>
      </div>
    </a-card>

    <!-- 新增/编辑弹窗 -->
    <a-modal
      :title="title"
      :width="900"
      v-model:visible="visible"
      @ok="handleSubmit"
      @cancel="handleCancel"
      cancelText="取消"
      okText="确定"
    >
      <a-form :model="formData" layout="vertical">
        <a-row :gutter="24">
          <a-col span="12">
            <a-form-item label="检验项目编码" required>
              <a-input
                v-model:value="formData.itemCode"
                placeholder="请输入检验项目编码"
                :disabled="!!formData.id"
              />
            </a-form-item>
          </a-col>
          <a-col span="12">
            <a-form-item label="检验项目名称" required>
              <a-input v-model:value="formData.itemName" placeholder="请输入检验项目名称"/>
            </a-form-item>
          </a-col>
        </a-row>

        <a-row :gutter="24">
          <a-col span="12">
            <a-form-item label="检验类型" required>
              <a-select v-model:value="formData.inspectionType" placeholder="请选择检验类型">
                <a-select-option :value="1">尺寸</a-select-option>
                <a-select-option :value="2">外观</a-select-option>
                <a-select-option :value="3">性能</a-select-option>
                <a-select-option :value="4">材质</a-select-option>
                <a-select-option :value="5">功能</a-select-option>
              </a-select>
            </a-form-item>
          </a-col>
          <a-col span="12">
            <a-form-item label="检验方法">
              <a-select v-model:value="formData.inspectionMethod" placeholder="请选择检验方法">
                <a-select-option :value="1">目视</a-select-option>
                <a-select-option :value="2">量具</a-select-option>
                <a-select-option :value="3">仪器</a-select-option>
                <a-select-option :value="4">试验</a-select-option>
              </a-select>
            </a-form-item>
          </a-col>
        </a-row>

        <a-row :gutter="24">
          <a-col span="8">
            <a-form-item label="标准值">
              <a-input v-model:value="formData.standardValue" placeholder="如：10.0"/>
            </a-form-item>
          </a-col>
          <a-col span="8">
            <a-form-item label="上限值">
              <a-input v-model:value="formData.upperLimit" placeholder="如：10.5"/>
            </a-form-item>
          </a-col>
          <a-col span="8">
            <a-form-item label="下限值">
              <a-input v-model:value="formData.lowerLimit" placeholder="如：9.5"/>
            </a-form-item>
          </a-col>
        </a-row>

        <a-row :gutter="24">
          <a-col span="8">
            <a-form-item label="单位">
              <a-input v-model:value="formData.unit" placeholder="如：mm"/>
            </a-form-item>
          </a-col>
          <a-col span="8">
            <a-form-item label="AQL 值">
              <a-input v-model:value="formData.aqlValue" placeholder="如：0.65"/>
            </a-form-item>
          </a-col>
          <a-col span="8">
            <a-form-item label="检验等级">
              <a-input v-model:value="formData.inspectionLevel" placeholder="如：II"/>
            </a-form-item>
          </a-col>
        </a-row>

        <a-row :gutter="24">
          <a-col span="24">
            <a-form-item label="备注">
              <a-textarea v-model:value="formData.remark" :rows="3" placeholder="请输入备注"/>
            </a-form-item>
          </a-col>
        </a-row>
      </a-form>
    </a-modal>

    <!-- 检验标准查看弹窗 -->
    <a-modal
      title="检验标准详情"
      :width="600"
      v-model:visible="standardVisible"
      cancelText="关闭"
      :footer="null"
    >
      <a-descriptions bordered :column="1">
        <a-descriptions-item label="检验项目编码">{{ standardFormData.itemCode }}</a-descriptions-item>
        <a-descriptions-item label="检验项目名称">{{ standardFormData.itemName }}</a-descriptions-item>
        <a-descriptions-item label="标准值">{{ standardFormData.standardValue }} {{ standardFormData.unit }}</a-descriptions-item>
        <a-descriptions-item label="上限值">{{ standardFormData.upperLimit || '-' }} {{ standardFormData.unit }}</a-descriptions-item>
        <a-descriptions-item label="下限值">{{ standardFormData.lowerLimit || '-' }} {{ standardFormData.unit }}</a-descriptions-item>
        <a-descriptions-item label="AQL 值">{{ standardFormData.aqlValue || '-' }}</a-descriptions-item>
        <a-descriptions-item label="检验等级">{{ standardFormData.inspectionLevel || '-' }}</a-descriptions-item>
      </a-descriptions>
    </a-modal>

    <!-- 质量判定测试弹窗 -->
    <a-modal
      title="质量判定测试"
      :width="500"
      v-model:visible="judgeVisible"
      @ok="handleJudgeSubmit"
      @cancel="judgeVisible = false"
      cancelText="取消"
      okText="判定"
    >
      <a-form :model="judgeFormData" layout="vertical">
        <a-form-item label="检验项目">
          <a-input v-model:value="judgeFormData.itemCode" disabled/>
        </a-form-item>
        <a-form-item label="实际值" required>
          <a-input-number 
            v-model:value="judgeFormData.actualValue" 
            :precision="2"
            :min="0"
            style="width: 100%"
            placeholder="请输入实测值"
          />
        </a-form-item>
        
        <a-divider/>
        
        <a-alert 
          v-if="judgeResult !== null"
          :message="`判定结果：${judgeResult ? '合格 ✓' : '不合格 ✗'}`"
          :type="judgeResult ? 'success' : 'error'"
          show-icon
        />
      </a-form>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { message, Modal } from 'ant-design-vue'
import { getAction, postAction } from '@/api/manage'

// 定义列
const columns = [
  {
    title: '序号',
    dataIndex: '',
    key: 'rowIndex',
    width: 60,
    align: 'center',
    customRender: ({ index }) => parseInt(index) + 1
  },
  {
    title: '检验项目编码',
    dataIndex: 'itemCode',
    align: 'center',
    width: 150
  },
  {
    title: '检验项目名称',
    dataIndex: 'itemName',
    align: 'center',
    width: 150
  },
  {
    title: '检验类型',
    dataIndex: 'inspectionType',
    align: 'center',
    width: 100,
    slots: { customRender: 'inspectionType' }
  },
  {
    title: '检验方法',
    dataIndex: 'inspectionMethod',
    align: 'center',
    width: 80
  },
  {
    title: '标准值',
    dataIndex: 'standardValue',
    align: 'center',
    width: 100
  },
  {
    title: '上限值',
    dataIndex: 'upperLimit',
    align: 'center',
    width: 100
  },
  {
    title: '下限值',
    dataIndex: 'lowerLimit',
    align: 'center',
    width: 100
  },
  {
    title: '状态',
    dataIndex: 'status',
    align: 'center',
    width: 80,
    slots: { customRender: 'status' }
  },
  {
    title: '操作',
    dataIndex: 'action',
    align: 'center',
    width: 200,
    fixed: 'right',
    slots: { customRender: 'action' }
  }
]

// 查询参数
const queryParam = reactive({
  itemCode: '',
  itemName: '',
  inspectionType: undefined as any
})

// 表单数据
const formData = reactive({
  id: '',
  itemCode: '',
  itemName: '',
  inspectionType: 1,
  inspectionMethod: 1,
  standardValue: '',
  upperLimit: '',
  lowerLimit: '',
  unit: '',
  samplingPlan: '',
  aqlValue: '',
  inspectionLevel: '',
  status: '1',
  remark: ''
})

// 检验标准数据
const standardFormData = reactive({
  itemCode: '',
  itemName: '',
  standardValue: '',
  upperLimit: '',
  lowerLimit: '',
  unit: '',
  aqlValue: '',
  inspectionLevel: ''
})

// 判定测试数据
const judgeFormData = reactive({
  itemCode: '',
  actualValue: undefined as any
})

// 状态管理
const visible = ref(false)
const standardVisible = ref(false)
const judgeVisible = ref(false)
const title = ref('')
const dataSource = ref([])
const loading = ref(false)
const judgeResult = ref(null as boolean | null)
const ipagination = reactive({
  current: 1,
  pageSize: 10,
  total: 0
})

// 获取类型颜色
const getTypeColor = (type: number) => {
  const colorMap: Record<number, string> = {
    1: 'blue',
    2: 'green',
    3: 'orange',
    4: 'purple',
    5: 'cyan'
  }
  return colorMap[type] || 'default'
}

// 获取类型文本
const getTypeText = (type: number) => {
  const textMap: Record<number, string> = {
    1: '尺寸',
    2: '外观',
    3: '性能',
    4: '材质',
    5: '功能'
  }
  return textMap[type] || '未知'
}

// 加载数据
const loadData = () => {
  loading.value = true
  getAction('/wms/mes/inspectionItem/list', {
    ...queryParam,
    pageNo: ipagination.current,
    pageSize: ipagination.pageSize
  }).then((res: any) => {
    if (res.success) {
      dataSource.value = res.result?.records || []
      ipagination.total = res.result?.total || 0
    }
  }).catch((e: any) => {
    message.error('加载失败：' + e.message)
  }).finally(() => {
    loading.value = false
  })
}

// 搜索查询
const searchQuery = () => {
  ipagination.current = 1
  loadData()
}

// 重置查询
const resetQuery = () => {
  queryParam.itemCode = ''
  queryParam.itemName = ''
  queryParam.inspectionType = undefined
  searchQuery()
}

// 处理添加
const handleAdd = () => {
  title.value = '新建检验项目'
  Object.assign(formData, {
    id: '',
    itemCode: '',
    itemName: '',
    inspectionType: 1,
    inspectionMethod: 1,
    standardValue: '',
    upperLimit: '',
    lowerLimit: '',
    unit: '',
    samplingPlan: '',
    aqlValue: '',
    inspectionLevel: '',
    status: '1',
    remark: ''
  })
  visible.value = true
}

// 处理编辑
const handleEdit = (record: any) => {
  title.value = '编辑检验项目'
  Object.assign(formData, record)
  visible.value = true
}

// 提交表单
const handleSubmit = () => {
  if (!formData.itemCode || !formData.itemName) {
    message.error('请填写必填项')
    return
  }

  const url = formData.id ? '/wms/mes/inspectionItem/edit' : '/wms/mes/inspectionItem/add'
  postAction(url, formData).then((res: any) => {
    if (res.success) {
      message.success(formData.id ? '编辑成功' : '添加成功')
      visible.value = false
      loadData()
    } else {
      message.error(res.message || '操作失败')
    }
  }).catch((e: any) => {
    message.error('操作失败：' + e.message)
  })
}

// 取消操作
const handleCancel = () => {
  visible.value = false
}

// 查看检验标准
const handleViewStandard = (record: any) => {
  Object.assign(standardFormData, {
    itemCode: record.itemCode,
    itemName: record.itemName,
    standardValue: record.standardValue,
    upperLimit: record.upperLimit,
    lowerLimit: record.lowerLimit,
    unit: record.unit,
    aqlValue: record.aqlValue,
    inspectionLevel: record.inspectionLevel
  })
  standardVisible.value = true
}

// 质量判定测试
const handleTestJudge = () => {
  message.info('请先选择要测试的检验项目')
}

const handleTestJudgeItem = (record: any) => {
  Object.assign(judgeFormData, {
    itemCode: record.itemCode,
    actualValue: undefined
  })
  judgeResult.value = null
  judgeVisible.value = true
}

// 提交判定
const handleJudgeSubmit = () => {
  if (!judgeFormData.actualValue) {
    message.error('请输入实际值')
    return
  }

  postAction('/wms/mes/inspectionItem/judge', {
    itemCode: judgeFormData.itemCode,
    actualValue: judgeFormData.actualValue.toString()
  }).then((res: any) => {
    if (res.success) {
      judgeResult.value = res.result
      if (res.result) {
        message.success('判定合格 ✓')
      } else {
        message.warning('判定不合格 ✗')
      }
    } else {
      message.error('判定失败：' + res.message)
    }
  }).catch((e: any) => {
    message.error('判定失败：' + e.message)
  })
}

// 表格分页变化
const handleTableChange = (pagination: any) => {
  ipagination.current = pagination.current
  ipagination.pageSize = pagination.pageSize
  loadData()
}

// 组件挂载时加载数据
onMounted(() => {
  loadData()
})
</script>

<style scoped lang="less">
.inspection-item-container {
  padding: 24px;
}

.item-card {
  min-height: calc(100vh - 100px);
}
</style>
