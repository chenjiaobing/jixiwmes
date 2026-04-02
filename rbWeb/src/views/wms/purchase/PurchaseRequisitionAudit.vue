<template>
  <a-card :bordered="false">
    <!-- 搜索栏 -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline" v-if="showSearch">
        <a-row :gutter="48">
          <a-col :md="8" :sm="24">
            <a-form-item label="采购申请号">
              <a-input v-model="queryParam.poNo" placeholder="请输入采购申请号"/>
            </a-form-item>
          </a-col>
          <a-col :md="8" :sm="24">
            <a-form-item label="销售计划号">
              <a-input v-model="queryParam.salesPlanNo" placeholder="请输入销售计划号"/>
            </a-form-item>
          </a-col>
          <a-col :md="8" :sm="24">
            <a-form-item label="审核状态">
              <a-select v-model="queryParam.status" placeholder="请选择审核状态" allowClear>
                <a-select-option value="0">待审核</a-select-option>
                <a-select-option value="1">已通过</a-select-option>
                <a-select-option value="2">已拒绝</a-select-option>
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

    <!-- 操作按钮栏 -->
    <div class="table-operator">
      <a-button type="primary" icon="check" @click="handleAudit('PASS')" :disabled="!selectedRowKeys.length">
        审核通过
      </a-button>
      <a-button type="danger" icon="close" @click="handleAuditReject" :disabled="!selectedRowKeys.length">
        审核拒绝
      </a-button>
      <a-button type="primary" icon="swap" @click="handleConvertToPO" :disabled="!selectedRowKeys.length">
        转采购订单
      </a-button>
    </div>

    <!-- 表格 -->
    <a-table
      ref="table"
      size="middle"
      :scroll="{x:true}"
      :columns="columns"
      :dataSource="dataSource"
      :pagination="ipagination"
      :loading="loading"
      :rowSelection="{selectedRowKeys, onChange: onSelectChange}"
      @change="handleTableChange"
    >
      <!-- 采购类型列 -->
      <span slot="poTypeSlotKey" slot-scope="text">
        <a-tag :color="text === 'PR' ? 'blue' : 'green'">
          {{ text === 'PR' ? '采购申请' : '采购订单' }}
        </a-tag>
      </span>

      <!-- 状态列 -->
      <span slot="statusSlotKey" slot-scope="text">
        <a-badge :status="getStatusBadge(text)" :text="getStatusText(text)"/>
      </span>

      <!-- 紧急标志列 -->
      <span slot="urgentFlagSlotKey" slot-scope="text">
        <a-tag :color="text === '1' ? 'red' : 'default'">
          {{ text === '1' ? '紧急' : '普通' }}
        </a-tag>
      </span>

      <!-- 操作列 -->
      <span slot="action" slot-scope="text, record">
        <a @click="handleViewDetail(record)">查看详情</a>
        <a-divider type="vertical"/>
        <a @click="handleAuditSingle(record, 'PASS')" v-if="record.status === '0'">通过</a>
        <a-divider type="vertical" v-if="record.status === '0'"/>
        <a @click="handleAuditSingle(record, 'REJECT')" v-if="record.status === '0'" style="color: #f5222d">拒绝</a>
        <a-divider type="vertical" v-if="record.status === '0'"/>
        <a @click="handleConvertSingle(record)" v-if="record.status === '1'">转订单</a>
      </span>
    </a-table>

    <!-- 审核弹窗 -->
    <a-modal
      title="采购申请审核"
      :visible="auditVisible"
      width="600px"
      @cancel="handleCloseAudit"
      @ok="handleConfirmAudit"
    >
      <a-form-model
        ref="auditForm"
        :model="auditForm"
        :label-col="{ span: 6 }"
        :wrapper-col="{ span: 16 }"
      >
        <a-form-model-item label="审核结果" required>
          <a-radio-group v-model="auditForm.auditResult">
            <a-radio value="PASS">通过</a-radio>
            <a-radio value="REJECT">拒绝</a-radio>
          </a-radio-group>
        </a-form-model-item>
        <a-form-model-item label="审核备注">
          <a-textarea
            v-model="auditForm.auditRemark"
            placeholder="请输入审核意见"
            :rows="4"
          />
        </a-form-model-item>
      </a-form-model>
    </a-modal>

    <!-- 详情弹窗 -->
    <a-modal
      title="采购申请详情"
      :visible="detailVisible"
      width="900px"
      @cancel="detailVisible = false"
      :footer="null"
    >
      <a-descriptions bordered :column="2">
        <a-descriptions-item label="采购申请号">{{ currentDetail.poNo }}</a-descriptions-item>
        <a-descriptions-item label="采购类型">{{ currentDetail.poType === 'PR' ? '采购申请' : '采购订单' }}</a-descriptions-item>
        <a-descriptions-item label="销售计划号" :span="2">{{ currentDetail.salesPlanNo || '-' }}</a-descriptions-item>
        <a-descriptions-item label="供应商编码">{{ currentDetail.supplyNo || '-' }}</a-descriptions-item>
        <a-descriptions-item label="供应商名称">{{ currentDetail.supplierName || '-' }}</a-descriptions-item>
        <a-descriptions-item label="状态" :span="2">
          <a-badge :status="getStatusBadge(currentDetail.status)" :text="getStatusText(currentDetail.status)"/>
        </a-descriptions-item>
        <a-descriptions-item label="备注" :span="2">{{ currentDetail.remark || '-' }}</a-descriptions-item>
      </a-descriptions>

      <a-divider/>

      <h3>物料明细</h3>
      <a-table
        :columns="detailColumns"
        :dataSource="currentDetail.items || []"
        :pagination="false"
        size="small"
      >
        <template slot-scope="text" slot="qty">
          <span style="font-weight: bold; color: #1890ff;">{{ text }}</span>
        </template>
      </a-table>
    </a-modal>
  </a-card>
</template>

<script>
  import { JeecgListMixin } from '@/mixins/mixinJeecgList'
  import { postAction } from '@/api/manage'

  export default {
    name: 'PurchaseRequisitionAudit',
    mixins:[JeecgListMixin],
    data () {
      return {
        description: '采购申请审核页面',
        columns: [
          {
            title:'采购单号',
            align:"center",
            dataIndex: 'poNo',
            width: 180
          },
          {
            title:'采购类型',
            align:"center",
            dataIndex: 'poType',
            scopedSlots: { customRender: 'poTypeSlotKey' }
          },
          {
            title:'销售计划号',
            align:"center",
            dataIndex: 'salesPlanNo'
          },
          {
            title:'供应商编码',
            align:"center",
            dataIndex: 'supplyNo'
          },
          {
            title:'供应商名称',
            align:"center",
            dataIndex: 'supplierName'
          },
          {
            title:'状态',
            align:"center",
            dataIndex: 'status',
            scopedSlots: { customRender: 'statusSlotKey' }
          },
          {
            title:'紧急标志',
            align:"center",
            dataIndex: 'urgentFlag',
            scopedSlots: { customRender: 'urgentFlagSlotKey' }
          },
          {
            title:'创建时间',
            align:"center",
            dataIndex: 'createTime',
            width: 160
          },
          {
            title:'操作',
            dataIndex:'action',
            align:"center",
            fixed:"right",
            width:200,
            scopedSlots: { customRender: 'action' }
          }
        ],
        // 详情表格列
        detailColumns: [
          {
            title: '序号',
            dataIndex: 'index',
            width: 60,
            customRender: (text, record, index) => index + 1
          },
          {
            title: '物料编码',
            dataIndex: 'materialCode',
            width: 120
          },
          {
            title: '物料名称',
            dataIndex: 'materialName',
            width: 150
          },
          {
            title: '数量',
            dataIndex: 'poNum',
            width: 100,
            align: 'right',
            scopedSlots: { customRender: 'qty' }
          },
          {
            title: '单位',
            dataIndex: 'unit',
            width: 60
          },
          {
            title: '备注',
            dataIndex: 'remark',
            width: 200
          }
        ],
        url: {
          list: "/busi/busiPoH/list",
          delete: "/busi/busiPoH/delete",
          deleteBatch: "/busi/busiPoH/deleteBatch"
        },
        // 审核相关
        auditVisible: false,
        auditForm: {
          auditResult: 'PASS',
          auditRemark: ''
        },
        // 详情相关
        detailVisible: false,
        currentDetail: {
          items: []
        }
      }
    },
    methods: {
      // 获取状态文本
      getStatusText(text) {
        const textMap = {
          '0': '待审核',
          '1': '已通过',
          '2': '已拒绝'
        }
        return textMap[text] || text
      },

      // 获取状态徽章颜色
      getStatusBadge(text) {
        const badgeMap = {
          '0': 'processing',
          '1': 'success',
          '2': 'error'
        }
        return badgeMap[text] || 'default'
      },

      // 批量审核
      handleAudit(result) {
        if (this.selectedRowKeys.length === 0) {
          this.$message.warning('请至少选择一个采购申请')
          return
        }

        this.auditForm.auditResult = result
        this.auditVisible = true
      },

      // 审核拒绝（弹出确认）
      handleAuditReject() {
        if (this.selectedRowKeys.length === 0) {
          this.$message.warning('请至少选择一个采购申请')
          return
        }

        this.$confirm({
          title: '确认拒绝',
          content: `确定要拒绝选中的 ${this.selectedRowKeys.length} 个采购申请吗？`,
          onOk: () => {
            this.handleAudit('REJECT')
          }
        })
      },

      // 确认审核
      handleConfirmAudit() {
        this.loading = true
        const promises = this.selectedRowKeys.map(purchaseReqNo =>
          postAction('/busi/busiPoH/auditPurchaseRequisition', {
            purchaseReqNo: purchaseReqNo,
            auditResult: this.auditForm.auditResult,
            auditRemark: this.auditForm.auditRemark
          })
        )

        Promise.all(promises)
          .then(results => {
            const successCount = results.filter(r => r.success).length
            this.$message.success(`成功审核 ${successCount} 个采购申请`)
            this.load()
            this.handleCloseAudit()
          })
          .catch(e => {
            this.$message.error('审核失败：' + e.message)
          })
          .finally(() => {
            this.loading = false
          })
      },

      // 关闭审核弹窗
      handleCloseAudit() {
        this.auditVisible = false
        this.auditForm = {
          auditResult: 'PASS',
          auditRemark: ''
        }
      },

      // 单个审核
      handleAuditSingle(record, result) {
        this.selectedRowKeys = [record.poNo]
        
        if (result === 'REJECT') {
          this.$confirm({
            title: '确认拒绝',
            content: '确定要拒绝这个采购申请吗？',
            onOk: () => {
              this.handleAudit('REJECT')
            }
          })
        } else {
          this.auditForm.auditResult = result
          this.auditVisible = true
        }
      },

      // 转为采购订单
      handleConvertToPO() {
        if (this.selectedRowKeys.length === 0) {
          this.$message.warning('请至少选择一个采购申请')
          return
        }

        // 检查是否都已审核通过
        const selectedRecords = this.dataSource.filter(item => 
          this.selectedRowKeys.includes(item.poNo)
        )
        const notApproved = selectedRecords.find(item => item.status !== '1')
        if (notApproved) {
          this.$message.error('只能将审核通过的采购申请转为采购订单')
          return
        }

        this.$confirm({
          title: '确认操作',
          content: `确定要将选中的 ${this.selectedRowKeys.length} 个采购申请转为采购订单吗？`,
          onOk: () => {
            this.loading = true
            const promises = this.selectedRowKeys.map(purchaseReqNo =>
              postAction('/busi/busiPoH/convertToPurchaseOrder', {
                purchaseReqNo: purchaseReqNo
              })
            )

            Promise.all(promises)
              .then(results => {
                const successCount = results.filter(r => r.success).length
                this.$message.success(`成功转换 ${successCount} 个采购订单`)
                this.load()
              })
              .catch(e => {
                this.$message.error('转换失败：' + e.message)
              })
              .finally(() => {
                this.loading = false
              })
          }
        })
      },

      // 单个转换
      handleConvertSingle(record) {
        this.selectedRowKeys = [record.poNo]
        this.handleConvertToPO()
      },

      // 查看详情
      handleViewDetail(record) {
        this.currentDetail = { ...record }
        // TODO: 加载子表数据
        this.detailVisible = true
      }
    }
  }
</script>

<style scoped>
  .ant-avatar-lg {
    width: 48px;
    height: 48px;
    line-height: 48px;
  }

  .table-page-search-wrapper .ant-form-inline {
    display: flex;
    flex-wrap: wrap;
  }

  .table-page-search-wrapper .ant-form-item {
    display: flex;
    margin-right: 0;
    margin-bottom: 24px;
  }

  .table-page-search-wrapper .ant-form-item-control-wrapper {
    flex: 1;
    display: inline-block;
    vertical-align: middle;
  }

  .table-page-search-wrapper .ant-form-item-label {
    line-height: 32px;
    padding-right: 8px;
    width: auto;
  }

  .table-operator {
    margin-bottom: 18px;
  }
</style>
