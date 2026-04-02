<template>
  <div class="process-route-container">
    <a-card :bordered="false" class="route-card">
      <!-- 查询区域 -->
      <div class="table-page-search-wrapper">
        <a-form layout="inline">
          <a-row :gutter="48">
            <a-col :md="8" :sm="24">
              <a-form-item label="工艺路线编码">
                <a-input v-model="queryParam.routeCode" placeholder="请输入工艺路线编码"/>
              </a-form-item>
            </a-col>
            <a-col :md="8" :sm="24">
              <a-form-item label="工艺路线名称">
                <a-input v-model="queryParam.routeName" placeholder="请输入工艺路线名称"/>
              </a-form-item>
            </a-col>
            <a-col :md="8" :sm="24">
              <a-form-item label="状态">
                <a-select v-model="queryParam.status" placeholder="请选择状态" allow-clear>
                  <a-select-option value="0">草稿</a-select-option>
                  <a-select-option value="1">生效</a-select-option>
                  <a-select-option value="2">停用</a-select-option>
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
        <a-button type="primary" icon="plus" @click="handleAdd">新建工艺路线</a-button>
        <a-button @click="handleCopy" icon="copy">复制工艺路线</a-button>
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
          <template slot="action" slot-scope="record">
            <a-space size="small">
              <a @click="handleEdit(record)">编辑</a>
              <a-divider type="vertical"/>
              <a @click="handlePublish(record)" v-if="record.status === '0'">发布</a>
              <a @click="handleDisable(record)" v-if="record.status === '1'">停用</a>
              <a-divider type="vertical"/>
              <a @click="handleCopyRoute(record)">复制</a>
              <a-divider type="vertical"/>
              <a @click="handleViewOperations(record)">工序明细</a>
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
            <a-form-item label="工艺路线编码" required>
              <a-input
                v-model="formData.routeCode"
                placeholder="请输入工艺路线编码"
                :disabled="!!formData.id"
              />
            </a-form-item>
          </a-col>
          <a-col span="12">
            <a-form-item label="工艺路线名称" required>
              <a-input v-model="formData.routeName" placeholder="请输入工艺路线名称"/>
            </a-form-item>
          </a-col>
        </a-row>

        <a-row :gutter="24">
          <a-col span="12">
            <a-form-item label="产品编码" required>
              <a-input v-model="formData.productCode" placeholder="请输入产品编码"/>
            </a-form-item>
          </a-col>
          <a-col span="12">
            <a-form-item label="产品名称">
              <a-input v-model="formData.productName" placeholder="请输入产品名称"/>
            </a-form-item>
          </a-col>
        </a-row>

        <a-row :gutter="24">
          <a-col span="8">
            <a-form-item label="版本" required>
              <a-input v-model="formData.version" placeholder="如：V1.0"/>
            </a-form-item>
          </a-col>
          <a-col span="8">
            <a-form-item label="总工序数">
              <a-input-number v-model="formData.totalOperationQty" :min="0" style="width: 100%"/>
            </a-form-item>
          </a-col>
          <a-col span="8">
            <a-form-item label="总标准工时 (分钟)">
              <a-input-number v-model="formData.totalStandardTime" :min="0" :precision="2" style="width: 100%"/>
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

    <!-- 复制工艺路线弹窗 -->
    <j-modal
      title="复制工艺路线"
      :width="500"
      :visible="copyVisible"
      @ok="handleCopySubmit"
      @cancel="copyVisible = false"
      cancelText="取消"
      okText="确定"
    >
      <a-form :model="copyFormData" layout="vertical">
        <a-form-item label="源工艺路线编码">
          <a-input v-model="copyFormData.sourceRouteCode" disabled/>
        </a-form-item>
        <a-form-item label="新工艺路线编码" required>
          <a-input v-model="copyFormData.newRouteCode" placeholder="请输入新的工艺路线编码"/>
        </a-form-item>
      </a-form>
    </j-modal>
  </div>
</template>

<script>
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import { postAction } from '@/api/manage'

export default {
  name: 'MesProcessRouteList',
  mixins: [JeecgListMixin],
  data() {
    return {
      description: 'MES 工艺路线管理',
      url: {
        list: '/wms/mes/processRoute/list',
        delete: '/wms/mes/processRoute/delete',
        deleteBatch: '/wms/mes/processRoute/deleteBatch',
        publish: '/wms/mes/processRoute/publish',
        disable: '/wms/mes/processRoute/disable',
        copy: '/wms/mes/processRoute/copy',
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
          title: '工艺路线编码',
          dataIndex: 'routeCode',
          align: 'center',
          width: 150
        },
        {
          title: '工艺路线名称',
          dataIndex: 'routeName',
          align: 'center',
          width: 150
        },
        {
          title: '产品编码',
          dataIndex: 'productCode',
          align: 'center',
          width: 120
        },
        {
          title: '产品名称',
          dataIndex: 'productName',
          align: 'center',
          width: 150
        },
        {
          title: '版本',
          dataIndex: 'version',
          align: 'center',
          width: 80
        },
        {
          title: '总工序数',
          dataIndex: 'totalOperationQty',
          align: 'center',
          width: 100
        },
        {
          title: '总标准工时',
          dataIndex: 'totalStandardTime',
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
          width: 250,
          fixed: 'right',
          scopedSlots: { customRender: 'action' }
        }
      ],
      visible: false,
      title: '操作',
      formData: {},
      copyVisible: false,
      copyFormData: {}
    }
  },
  methods: {
    getStatusBadge(status) {
      const badgeMap = {
        '0': 'default',
        '1': 'processing',
        '2': 'error'
      }
      return badgeMap[status] || 'default'
    },
    getStatusText(status) {
      const textMap = {
        '0': '草稿',
        '1': '生效',
        '2': '停用'
      }
      return textMap[status] || status
    },
    handleAdd() {
      this.title = '新建工艺路线'
      this.formData = {
        id: '',
        routeCode: '',
        routeName: '',
        productCode: '',
        productName: '',
        version: 'V1.0',
        totalOperationQty: 0,
        totalStandardTime: 0,
        remark: ''
      }
      this.visible = true
    },
    handleEdit(record) {
      this.title = '编辑工艺路线'
      this.formData = Object.assign({}, record)
      this.visible = true
    },
    handleSubmit() {
      if (!this.formData.routeCode || !this.formData.routeName || !this.formData.productCode) {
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
    handlePublish(record) {
      this.$confirm({
        title: '确认发布',
        content: `确定要发布工艺路线 ${record.routeName} 吗？`,
        onOk: () => {
          postAction(this.url.publish, { routeCode: record.routeCode }).then((res) => {
            if (res.success) {
              this.$message.success('发布成功')
              this.loadData()
            } else {
              this.$message.error(res.message || '发布失败')
            }
          }).catch((e) => {
            this.$message.error('发布失败：' + e.message)
          })
        }
      })
    },
    handleDisable(record) {
      this.$confirm({
        title: '确认停用',
        content: `确定要停用工艺路线 ${record.routeName} 吗？`,
        onOk: () => {
          postAction(this.url.disable, { routeCode: record.routeCode }).then((res) => {
            if (res.success) {
              this.$message.success('停用成功')
              this.loadData()
            } else {
              this.$message.error(res.message || '停用失败')
            }
          }).catch((e) => {
            this.$message.error('停用失败：' + e.message)
          })
        }
      })
    },
    handleCopy() {
      this.$message.info('请先选择要复制的工艺路线')
    },
    handleCopyRoute(record) {
      this.copyFormData = {
        sourceRouteCode: record.routeCode,
        newRouteCode: ''
      }
      this.copyVisible = true
    },
    handleCopySubmit() {
      if (!this.copyFormData.newRouteCode) {
        this.$message.error('请输入新工艺路线编码')
        return
      }

      postAction(this.url.copy, this.copyFormData).then((res) => {
        if (res.success) {
          this.$message.success('复制成功')
          this.copyVisible = false
          this.loadData()
        } else {
          this.$message.error(res.message || '复制失败')
        }
      }).catch((e) => {
        this.$message.error('复制失败：' + e.message)
      })
    },
    handleViewOperations(record) {
      this.$message.info('查看工序明细功能开发中...')
    }
  }
}
</script>

<style scoped lang="less">
.process-route-container {
  padding: 24px;
}

.route-card {
  min-height: calc(100vh - 100px);
}
</style>
