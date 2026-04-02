<template>
  <div class="sup-container">
    <!-- 供应商列表 -->
    <a-card :bordered="false" class="sup-list-card">
      <div class="table-page-search-wrapper">
        <a-form layout="inline">
          <a-row :gutter="48">
            <a-col :md="8" :sm="24">
              <a-form-item label="供应商编码">
                <a-input v-model="queryParam.supplierCode" placeholder="请输入供应商编码"/>
              </a-form-item>
            </a-col>
            <a-col :md="8" :sm="24">
              <a-form-item label="供应商名称">
                <a-input v-model="queryParam.supplierName" placeholder="请输入供应商名称"/>
              </a-form-item>
            </a-col>
            <a-col :md="8" :sm="24">
              <a-form-item label="信用等级">
                <a-select v-model="queryParam.creditLevel" placeholder="请选择信用等级" allow-clear>
                  <a-select-option value="AAA">AAA</a-select-option>
                  <a-select-option value="AA">AA</a-select-option>
                  <a-select-option value="A">A</a-select-option>
                  <a-select-option value="BBB">BBB</a-select-option>
                  <a-select-option value="BB">BB</a-select-option>
                  <a-select-option value="B">B</a-select-option>
                  <a-select-option value="CCC">CCC</a-select-option>
                  <a-select-option value="CC">CC</a-select-option>
                  <a-select-option value="C">C</a-select-option>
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

      <div class="table-operator">
        <a-button type="primary" icon="plus" @click="handleAdd">新增供应商</a-button>
        <a-button type="danger" icon="delete" @click="batchDelete" :disabled="!selectedRowKeys.length">批量删除</a-button>
        <a-button @click="exportExcel" icon="download">导出 Excel</a-button>
      </div>

      <div class="ant-alert ant-alert-info" style="margin-bottom: 16px;" v-if="selectedRowKeys.length > 0">
        <i class="anticon anticon-info-circle ant-alert-icon"></i>
        已选择 <a>{{ selectedRowKeys.length }}</a> 项
        <a class="ant-alert-close-icon" style="float: right;cursor: pointer;" @click="onClearSelected">
          <i class="anticon anticon-close"></i>
        </a>
      </div>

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
          <template slot="creditLevel" slot-scope="text">
            <a-tag :color="getCreditLevelColor(text)">{{ text }}</a-tag>
          </template>
          <template slot="status" slot-scope="text">
            <a-badge :status="text === 'ACTIVE' ? 'success' : 'default'" :text="getStatusText(text)"/>
          </template>
          <template slot="action" slot-scope="text, record">
            <a-space size="small">
              <a @click="handleEdit(record)">编辑</a>
              <a-divider type="vertical"/>
              <a @click="handleCreditAssess(record)">信用评估</a>
              <a-divider type="vertical"/>
              <a-dropdown>
                <a class="ant-dropdown-link">
                  更多 <a-icon type="down"/>
                </a>
                <a-menu slot="overlay">
                  <a-menu-item>
                    <a @click="handleDeliverySchedule(record)">交货计划</a>
                  </a-menu-item>
                  <a-menu-item>
                    <a @click="handleReconciliation(record)">对账单</a>
                  </a-menu-item>
                  <a-menu-item>
                    <a @click="handleDetail(record)">详情</a>
                  </a-menu-item>
                </a-menu>
              </a-dropdown>
            </a-space>
          </template>
        </a-table>
      </div>
    </a-card>

    <!-- 新增/编辑弹窗 -->
    <j-modal
      :title="title"
      :width="800"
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
              />
            </a-form-item>
          </a-col>
          <a-col span="12">
            <a-form-item label="供应商名称" v-bind="formLayout">
              <a-input
                v-decorator="['supplierName', {rules: [{required: true, message: '请输入供应商名称'}]}]"
                placeholder="请输入供应商名称"
              />
            </a-form-item>
          </a-col>
        </a-row>

        <a-row :gutter="24">
          <a-col span="12">
            <a-form-item label="联系人" v-bind="formLayout">
              <a-input v-decorator="['contactPerson']" placeholder="请输入联系人"/>
            </a-form-item>
          </a-col>
          <a-col span="12">
            <a-form-item label="联系电话" v-bind="formLayout">
              <a-input v-decorator="['contactPhone']" placeholder="请输入联系电话"/>
            </a-form-item>
          </a-col>
        </a-row>

        <a-row :gutter="24">
          <a-col span="12">
            <a-form-item label="邮箱" v-bind="formLayout">
              <a-input v-decorator="['email']" placeholder="请输入邮箱"/>
            </a-form-item>
          </a-col>
          <a-col span="12">
            <a-form-item label="地址" v-bind="formLayout">
              <a-input v-decorator="['address']" placeholder="请输入地址"/>
            </a-form-item>
          </a-col>
        </a-row>

        <a-row :gutter="24">
          <a-col span="12">
            <a-form-item label="状态" v-bind="formLayout">
              <a-select v-decorator="['status', {initialValue: 'ACTIVE'}]">
                <a-select-option value="ACTIVE">启用</a-select-option>
                <a-select-option value="INACTIVE">停用</a-select-option>
              </a-select>
            </a-form-item>
          </a-col>
          <a-col span="12">
            <a-form-item label="备注" v-bind="formLayout">
              <a-textarea v-decorator="['remark']" :rows="2" placeholder="请输入备注"/>
            </a-form-item>
          </a-col>
        </a-row>
      </a-form>
    </j-modal>

    <!-- 信用评估结果弹窗 -->
    <j-modal
      title="信用评估结果"
      :width="600"
      :visible="creditVisible"
      @cancel="creditVisible = false"
      cancelText="关闭"
      :footer="null"
    >
      <a-descriptions bordered :column="1">
        <a-descriptions-item label="供应商编码">{{ currentSupplier.supplierCode }}</a-descriptions-item>
        <a-descriptions-item label="供应商名称">{{ currentSupplier.supplierName }}</a-descriptions-item>
        <a-descriptions-item label="原信用等级">
          <a-tag :color="getCreditLevelColor(currentSupplier.creditLevel)">{{ currentSupplier.creditLevel }}</a-tag>
        </a-descriptions-item>
        <a-descriptions-item label="新信用等级">
          <a-tag :color="getCreditLevelColor(creditResult.newCreditLevel)">{{ creditResult.newCreditLevel }}</a-tag>
        </a-descriptions-item>
        <a-descriptions-item label="信用分数">{{ creditResult.creditScore }}</a-descriptions-item>
        <a-descriptions-item label="评估时间">{{ creditResult.assessTime }}</a-descriptions-item>
      </a-descriptions>
    </j-modal>
  </div>
</template>

<script>
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import { getAction, postAction } from '@/api/manage'

export default {
  name: 'SupSupplierList',
  mixins: [JeecgListMixin],
  data() {
    return {
      description: '供应商信息管理',
      url: {
        list: '/wms/sup/supplierInfo/list',
        delete: '/wms/sup/supplierInfo/delete',
        deleteBatch: '/wms/sup/supplierInfo/deleteBatch',
        exportXlsUrl: '/wms/sup/supplierInfo/exportXls',
        importExcelUrl: '/wms/sup/supplierInfo/importExcel',
        assessCredit: '/wms/sup/credit/assess',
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
          title: '供应商名称',
          dataIndex: 'supplierName',
          align: 'center',
          width: 200
        },
        {
          title: '联系人',
          dataIndex: 'contactPerson',
          align: 'center',
          width: 100
        },
        {
          title: '联系电话',
          dataIndex: 'contactPhone',
          align: 'center',
          width: 120
        },
        {
          title: '信用等级',
          dataIndex: 'creditLevel',
          align: 'center',
          width: 100,
          scopedSlots: { customRender: 'creditLevel' }
        },
        {
          title: '信用分数',
          dataIndex: 'creditScore',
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
      formLayout: {
        labelCol: { span: 24 },
        wrapperCol: { span: 24 }
      },
      selectedRowKeys: [],
      selectedRows: [],
      creditVisible: false,
      currentSupplier: {},
      creditResult: {}
    }
  },
  methods: {
    getStatusText(status) {
      const statusMap = {
        'ACTIVE': '启用',
        'INACTIVE': '停用'
      }
      return statusMap[status] || status
    },
    getCreditLevelColor(level) {
      const colorMap = {
        'AAA': 'green',
        'AA': 'lime',
        'A': 'blue',
        'BBB': 'cyan',
        'BB': 'purple',
        'B': 'orange',
        'CCC': 'volcano',
        'CC': 'red',
        'C': 'magenta'
      }
      return colorMap[level] || 'default'
    },
    handleEdit(record) {
      this.visible = true
      this.title = '编辑'
      this.$nextTick(() => {
        this.form.setFieldsValue({
          supplierCode: record.supplierCode,
          supplierName: record.supplierName,
          contactPerson: record.contactPerson,
          contactPhone: record.contactPhone,
          email: record.email,
          address: record.address,
          status: record.status,
          remark: record.remark
        })
      })
    },
    handleCreditAssess(record) {
      this.$confirm({
        title: '确认评估',
        content: `确定要对供应商 ${record.supplierName} 进行信用评估吗？`,
        onOk: () => {
          getAction(this.url.assessCredit, { supplierCode: record.supplierCode }).then((res) => {
            if (res.success) {
              this.$message.success('评估成功')
              // 显示评估结果
              this.currentSupplier = record
              this.creditResult = {
                newCreditLevel: res.result.creditLevel,
                creditScore: res.result.creditScore,
                assessTime: new Date().toLocaleString()
              }
              this.creditVisible = true
              this.loadData()
            } else {
              this.$message.error(res.message || '评估失败')
            }
          }).catch((e) => {
            this.$message.error('评估失败：' + e.message)
          })
        }
      })
    },
    handleDeliverySchedule(record) {
      this.$router.push(`/wms/sup/deliverySchedule?supplierCode=${record.supplierCode}`)
    },
    handleReconciliation(record) {
      this.$router.push(`/wms/sup/reconciliation?supplierCode=${record.supplierCode}`)
    },
    handleDetail(record) {
      this.$router.push(`/wms/sup/supplierDetail?id=${record.id}`)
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
.sup-container {
  padding: 24px;
}

.table-page-search-wrapper {
  margin-bottom: 24px;
}

.table-operator {
  margin-bottom: 18px;
}

.ant-alert {
  margin-bottom: 16px;
}
</style>
