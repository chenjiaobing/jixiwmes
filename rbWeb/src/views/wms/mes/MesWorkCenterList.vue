<template>
  <div class="work-center-container">
    <a-card :bordered="false" class="center-card">
      <!-- 查询区域 -->
      <div class="table-page-search-wrapper">
        <a-form layout="inline">
          <a-row :gutter="48">
            <a-col :md="8" :sm="24">
              <a-form-item label="工作中心编码">
                <a-input v-model="queryParam.workCenterCode" placeholder="请输入工作中心编码"/>
              </a-form-item>
            </a-col>
            <a-col :md="8" :sm="24">
              <a-form-item label="工作中心名称">
                <a-input v-model="queryParam.workCenterName" placeholder="请输入工作中心名称"/>
              </a-form-item>
            </a-col>
            <a-col :md="8" :sm="24">
              <a-form-item label="类型">
                <a-select v-model="queryParam.type" placeholder="请选择类型" allow-clear>
                  <a-select-option value="1">加工中心</a-select-option>
                  <a-select-option value="2">装配线</a-select-option>
                  <a-select-option value="3">检验站</a-select-option>
                  <a-select-option value="4">仓库</a-select-option>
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
        <a-button type="primary" icon="plus" @click="handleAdd">新建工作中心</a-button>
        <a-button @click="handleViewLoad" icon="bar-chart">产能负荷</a-button>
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
          <template slot="type" slot-scope="text">
            <a-tag :color="getTypeColor(text)">{{ getTypeText(text) }}</a-tag>
          </template>
          <template slot="status" slot-scope="text">
            <a-badge :status="text === '1' ? 'success' : 'default'" :text="text === '1' ? '启用' : '停用'"/>
          </template>
          <template slot="action" slot-scope="record">
            <a-space size="small">
              <a @click="handleEdit(record)">编辑</a>
              <a-divider type="vertical"/>
              <a @click="handleViewLoadDetail(record)">产能分析</a>
              <a-divider type="vertical"/>
              <a @click="handleSchedule(record)">排班</a>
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
      <a-form :model="formData" layout="vertical">
        <a-row :gutter="24">
          <a-col span="12">
            <a-form-item label="工作中心编码" required>
              <a-input
                v-model="formData.workCenterCode"
                placeholder="请输入工作中心编码"
                :disabled="!!formData.id"
              />
            </a-form-item>
          </a-col>
          <a-col span="12">
            <a-form-item label="工作中心名称" required>
              <a-input v-model="formData.workCenterName" placeholder="请输入工作中心名称"/>
            </a-form-item>
          </a-col>
        </a-row>

        <a-row :gutter="24">
          <a-col span="12">
            <a-form-item label="工作中心类型" required>
              <a-select v-model="formData.type" placeholder="请选择类型">
                <a-select-option value="1">加工中心</a-select-option>
                <a-select-option value="2">装配线</a-select-option>
                <a-select-option value="3">检验站</a-select-option>
                <a-select-option value="4">仓库</a-select-option>
              </a-select>
            </a-form-item>
          </a-col>
          <a-col span="12">
            <a-form-item label="所属车间">
              <a-input v-model="formData.workshopCode" placeholder="请输入车间编码"/>
            </a-form-item>
          </a-col>
        </a-row>

        <a-row :gutter="24">
          <a-col span="8">
            <a-form-item label="日产能">
              <a-input-number v-model="formData.dailyCapacity" :min="0" :precision="2" style="width: 100%"/>
            </a-form-item>
          </a-col>
          <a-col span="8">
            <a-form-item label="产能单位">
              <a-input v-model="formData.capacityUnit" placeholder="如：PCS/天"/>
            </a-form-item>
          </a-col>
          <a-col span="8">
            <a-form-item label="标准人数">
              <a-input-number v-model="formData.standardHeadcount" :min="0" style="width: 100%"/>
            </a-form-item>
          </a-col>
        </a-row>

        <a-row :gutter="24">
          <a-col span="8">
            <a-form-item label="设备数量">
              <a-input-number v-model="formData.equipmentQty" :min="0" style="width: 100%"/>
            </a-form-item>
          </a-col>
          <a-col span="8">
            <a-form-item label="负责人">
              <a-input v-model="formData.manager" placeholder="请输入负责人"/>
            </a-form-item>
          </a-col>
          <a-col span="8">
            <a-form-item label="联系电话">
              <a-input v-model="formData.contactPhone" placeholder="请输入联系电话"/>
            </a-form-item>
          </a-col>
        </a-row>

        <a-row :gutter="24">
          <a-col span="24">
            <a-form-item label="备注">
              <a-textarea v-model="formData.remark" :rows="3" placeholder="请输入备注"/>
            </a-form-item>
          </a-col>
        </a-row>
      </a-form>
    </j-modal>

    <!-- 产能负荷查看弹窗 -->
    <j-modal
      title="产能负荷分析"
      :width="700"
      :visible="loadVisible"
      cancelText="关闭"
      :footer="null"
    >
      <a-descriptions bordered :column="2">
        <a-descriptions-item label="工作中心编码">{{ loadFormData.workCenterCode }}</a-descriptions-item>
        <a-descriptions-item label="工作中心名称">{{ loadFormData.workCenterName }}</a-descriptions-item>
        <a-descriptions-item label="理论产能">{{ loadFormData.theoreticalCapacity }} {{ loadFormData.capacityUnit }}</a-descriptions-item>
        <a-descriptions-item label="实际负荷">{{ loadFormData.actualLoad }} {{ loadFormData.capacityUnit }}</a-descriptions-item>
        <a-descriptions-item label="负荷率">
          <a-progress 
            :percent="loadFormData.loadRate" 
            :status="loadFormData.loadRate > 90 ? 'exception' : 'normal'"
          />
        </a-descriptions-item>
        <a-descriptions-item label="状态">
          <a-badge :status="loadFormData.loadRate > 90 ? 'error' : 'success'" 
                   :text="loadFormData.loadRate > 90 ? '高负荷' : '正常'"/>
        </a-descriptions-item>
      </a-descriptions>
      
      <a-divider/>
      
      <a-alert 
        message="提示"
        description="该功能需要后端实现完整的产能计算逻辑，当前显示示例数据。"
        type="info"
        show-icon
      />
    </j-modal>
  </div>
</template>

<script>
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import { postAction } from '@/api/manage'

export default {
  name: 'MesWorkCenterList',
  mixins: [JeecgListMixin],
  data() {
    return {
      description: 'MES 工作中心管理',
      url: {
        list: '/wms/mes/workCenter/list',
        delete: '/wms/mes/workCenter/delete',
        deleteBatch: '/wms/mes/workCenter/deleteBatch',
        load: '/wms/mes/workCenter/load',
        schedule: '/wms/mes/workCenter/schedule',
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
          title: '工作中心编码',
          dataIndex: 'workCenterCode',
          align: 'center',
          width: 150
        },
        {
          title: '工作中心名称',
          dataIndex: 'workCenterName',
          align: 'center',
          width: 150
        },
        {
          title: '类型',
          dataIndex: 'type',
          align: 'center',
          width: 100,
          scopedSlots: { customRender: 'type' }
        },
        {
          title: '所属车间',
          dataIndex: 'workshopName',
          align: 'center',
          width: 120
        },
        {
          title: '日产能',
          dataIndex: 'dailyCapacity',
          align: 'center',
          width: 100
        },
        {
          title: '标准人数',
          dataIndex: 'standardHeadcount',
          align: 'center',
          width: 80
        },
        {
          title: '设备数量',
          dataIndex: 'equipmentQty',
          align: 'center',
          width: 80
        },
        {
          title: '状态',
          dataIndex: 'status',
          align: 'center',
          width: 80,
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
      formData: {},
      loadVisible: false,
      loadFormData: {}
    }
  },
  methods: {
    getTypeColor(type) {
      const colorMap = {
        '1': 'blue',
        '2': 'green',
        '3': 'orange',
        '4': 'purple'
      }
      return colorMap[type] || 'default'
    },
    getTypeText(type) {
      const textMap = {
        '1': '加工中心',
        '2': '装配线',
        '3': '检验站',
        '4': '仓库'
      }
      return textMap[type] || '未知'
    },
    handleAdd() {
      this.title = '新建工作中心'
      this.formData = {
        id: '',
        workCenterCode: '',
        workCenterName: '',
        type: 1,
        workshopCode: '',
        workshopName: '',
        capacityUnit: 'PCS/天',
        dailyCapacity: 0,
        standardHeadcount: 0,
        equipmentQty: 0,
        status: '1',
        manager: '',
        contactPhone: '',
        remark: ''
      }
      this.visible = true
    },
    handleEdit(record) {
      this.title = '编辑工作中心'
      this.formData = Object.assign({}, record)
      this.visible = true
    },
    handleSubmit() {
      if (!this.formData.workCenterCode || !this.formData.workCenterName) {
        this.$message.error('请填写必填项')
        return
      }

      const url = this.formData.id ? this.url.edit : this.url.add
      postAction(url, this.formData).then((res) => {
        if (res.success) {
          this.$message.success(this.formData.id ? '编辑成功' : '添加成功')
          this.visible = false
          this.loadData()
        } else {
          this.$message.error(res.message || '操作失败')
        }
      }).catch((e) => {
        this.$message.error('操作失败：' + e.message)
      })
    },
    handleCancel() {
      this.visible = false
    },
    handleViewLoad() {
      this.$message.info('请先选择要查看的工作中心')
    },
    handleViewLoadDetail(record) {
      // 模拟数据
      this.loadFormData = {
        workCenterCode: record.workCenterCode,
        workCenterName: record.workCenterName,
        theoreticalCapacity: record.dailyCapacity || 1000,
        actualLoad: 850,
        loadRate: 85.0,
        capacityUnit: record.capacityUnit || 'PCS/天'
      }
      this.loadVisible = true
    },
    handleSchedule(record) {
      this.$message.info('排班管理功能开发中...')
    }
  }
}
</script>

<style scoped lang="less">
.work-center-container {
  padding: 24px;
}

.center-card {
  min-height: calc(100vh - 100px);
}
</style>
