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
                  <a-select-option value="1">尺寸</a-select-option>
                  <a-select-option value="2">外观</a-select-option>
                  <a-select-option value="3">性能</a-select-option>
                  <a-select-option value="4">材质</a-select-option>
                  <a-select-option value="5">功能</a-select-option>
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
          <template slot="inspectionType" slot-scope="text">
            <a-tag :color="getTypeColor(text)">{{ getTypeText(text) }}</a-tag>
          </template>
          <template slot="status" slot-scope="text">
            <a-badge :status="text === '1' ? 'success' : 'default'" :text="text === '1' ? '启用' : '停用'"/>
          </template>
          <template slot="action" slot-scope="record">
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
            <a-form-item label="检验项目编码" required>
              <a-input
                v-model="formData.itemCode"
                placeholder="请输入检验项目编码"
                :disabled="!!formData.id"
              />
            </a-form-item>
          </a-col>
          <a-col span="12">
            <a-form-item label="检验项目名称" required>
              <a-input v-model="formData.itemName" placeholder="请输入检验项目名称"/>
            </a-form-item>
          </a-col>
        </a-row>

        <a-row :gutter="24">
          <a-col span="12">
            <a-form-item label="检验类型" required>
              <a-select v-model="formData.inspectionType" placeholder="请选择检验类型">
                <a-select-option value="1">尺寸</a-select-option>
                <a-select-option value="2">外观</a-select-option>
                <a-select-option value="3">性能</a-select-option>
                <a-select-option value="4">材质</a-select-option>
                <a-select-option value="5">功能</a-select-option>
              </a-select>
            </a-form-item>
          </a-col>
          <a-col span="12">
            <a-form-item label="检验方法">
              <a-select v-model="formData.inspectionMethod" placeholder="请选择检验方法">
                <a-select-option value="1">目视</a-select-option>
                <a-select-option value="2">量具</a-select-option>
                <a-select-option value="3">仪器</a-select-option>
                <a-select-option value="4">试验</a-select-option>
              </a-select>
            </a-form-item>
          </a-col>
        </a-row>

        <a-row :gutter="24">
          <a-col span="8">
            <a-form-item label="标准值">
              <a-input v-model="formData.standardValue" placeholder="如：10.0"/>
            </a-form-item>
          </a-col>
          <a-col span="8">
            <a-form-item label="上限值">
              <a-input v-model="formData.upperLimit" placeholder="如：10.5"/>
            </a-form-item>
          </a-col>
          <a-col span="8">
            <a-form-item label="下限值">
              <a-input v-model="formData.lowerLimit" placeholder="如：9.5"/>
            </a-form-item>
          </a-col>
        </a-row>

        <a-row :gutter="24">
          <a-col span="8">
            <a-form-item label="单位">
              <a-input v-model="formData.unit" placeholder="如：mm"/>
            </a-form-item>
          </a-col>
          <a-col span="8">
            <a-form-item label="AQL 值">
              <a-input v-model="formData.aqlValue" placeholder="如：0.65"/>
            </a-form-item>
          </a-col>
          <a-col span="8">
            <a-form-item label="检验等级">
              <a-input v-model="formData.inspectionLevel" placeholder="如：II"/>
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

    <!-- 检验标准查看弹窗 -->
    <j-modal
      title="检验标准详情"
      :width="600"
      :visible="standardVisible"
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
    </j-modal>

    <!-- 质量判定测试弹窗 -->
    <j-modal
      title="质量判定测试"
      :width="500"
      :visible="judgeVisible"
      @ok="handleJudgeSubmit"
      @cancel="judgeVisible = false"
      cancelText="取消"
      okText="判定"
    >
      <a-form :model="judgeFormData" layout="vertical">
        <a-form-item label="检验项目">
          <a-input v-model="judgeFormData.itemCode" disabled/>
        </a-form-item>
        <a-form-item label="实际值" required>
          <a-input-number 
            v-model="judgeFormData.actualValue" 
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
    </j-modal>
  </div>
</template>

<script>
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import { postAction } from '@/api/manage'

export default {
  name: 'MesInspectionItemList',
  mixins: [JeecgListMixin],
  data() {
    return {
      description: 'MES 检验项目管理',
      url: {
        list: '/wms/mes/inspectionItem/list',
        delete: '/wms/mes/inspectionItem/delete',
        deleteBatch: '/wms/mes/inspectionItem/deleteBatch',
        judge: '/wms/mes/inspectionItem/judge',
        standard: '/wms/mes/inspectionItem/standard',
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
          scopedSlots: { customRender: 'inspectionType' }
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
      standardVisible: false,
      standardFormData: {},
      judgeVisible: false,
      judgeFormData: {},
      judgeResult: null
    }
  },
  methods: {
    getTypeColor(type) {
      const colorMap = {
        '1': 'blue',
        '2': 'green',
        '3': 'orange',
        '4': 'purple',
        '5': 'cyan'
      }
      return colorMap[type] || 'default'
    },
    getTypeText(type) {
      const textMap = {
        '1': '尺寸',
        '2': '外观',
        '3': '性能',
        '4': '材质',
        '5': '功能'
      }
      return textMap[type] || '未知'
    },
    handleAdd() {
      this.title = '新建检验项目'
      this.formData = {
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
      }
      this.visible = true
    },
    handleEdit(record) {
      this.title = '编辑检验项目'
      this.formData = Object.assign({}, record)
      this.visible = true
    },
    handleSubmit() {
      if (!this.formData.itemCode || !this.formData.itemName) {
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
    handleViewStandard(record) {
      this.standardFormData = {
        itemCode: record.itemCode,
        itemName: record.itemName,
        standardValue: record.standardValue,
        upperLimit: record.upperLimit,
        lowerLimit: record.lowerLimit,
        unit: record.unit,
        aqlValue: record.aqlValue,
        inspectionLevel: record.inspectionLevel
      }
      this.standardVisible = true
    },
    handleTestJudge() {
      this.$message.info('请先选择要测试的检验项目')
    },
    handleTestJudgeItem(record) {
      this.judgeFormData = {
        itemCode: record.itemCode,
        actualValue: undefined
      }
      this.judgeResult = null
      this.judgeVisible = true
    },
    handleJudgeSubmit() {
      if (!this.judgeFormData.actualValue) {
        this.$message.error('请输入实际值')
        return
      }

      postAction(this.url.judge, {
        itemCode: this.judgeFormData.itemCode,
        actualValue: this.judgeFormData.actualValue.toString()
      }).then((res) => {
        if (res.success) {
          this.judgeResult = res.result
          if (res.result) {
            this.$message.success('判定合格 ✓')
          } else {
            this.$message.warning('判定不合格 ✗')
          }
        } else {
          this.$message.error('判定失败：' + res.message)
        }
      }).catch((e) => {
        this.$message.error('判定失败：' + e.message)
      })
    }
  }
}
</script>

<style scoped lang="less">
.inspection-item-container {
  padding: 24px;
}

.item-card {
  min-height: calc(100vh - 100px);
}
</style>
