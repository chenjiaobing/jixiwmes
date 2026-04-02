<template>
  <a-card :bordered="false">
    <!-- 搜索栏 -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline" v-if="showSearch">
        <a-row :gutter="48">
          <a-col :md="8" :sm="24">
            <a-form-item label="销售计划号">
              <a-input v-model="queryParam.salesPlanNo" placeholder="请输入销售计划号"/>
            </a-form-item>
          </a-col>
          <a-col :md="8" :sm="24">
            <a-form-item label="排程类型">
              <a-select v-model="queryParam.scheduleType" placeholder="请选择排程类型" allowClear>
                <a-select-option value="DAILY">日排程</a-select-option>
                <a-select-option value="WEEKLY">周排程</a-select-option>
                <a-select-option value="MONTHLY">月排程</a-select-option>
              </a-select>
            </a-form-item>
          </a-col>
          <a-col :md="8" :sm="24">
            <a-form-item label="MRP 状态">
              <a-select v-model="queryParam.mrpStatus" placeholder="请选择 MRP 状态" allowClear>
                <a-select-option value="0">未运算</a-select-option>
                <a-select-option value="1">已运算</a-select-option>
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
      <a-button type="primary" icon="bulb" @click="handleExecuteMRP" :disabled="!selectedRowKeys.length">
        执行 MRP 运算
      </a-button>
      <a-button type="primary" icon="check" @click="handleReleaseSchedule" :disabled="!selectedRowKeys.length">
        下达排程
      </a-button>
      <a-dropdown v-if="selectedRowKeys.length > 0">
        <a-menu slot="overlay">
          <a-menu-item key="1" @click="batchDelete">
            <a-icon type="delete"/>
            删除选中
          </a-menu-item>
        </a-menu>
      </a-dropdown>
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
      <!-- 排程类型列 -->
      <span slot="scheduleTypeSlotKey" slot-scope="text">
        <a-tag :color="getScheduleTypeColor(text)">
          {{ getScheduleTypeText(text) }}
        </a-tag>
      </span>

      <!-- MRP 状态列 -->
      <span slot="mrpStatusSlotKey" slot-scope="text">
        <a-badge :status="text === 1 ? 'success' : 'default'" :text="text === 1 ? '已运算' : '未运算'"/>
      </span>

      <!-- 缺料标志列 -->
      <span slot="shortageFlagSlotKey" slot-scope="text">
        <a-badge :status="text === 1 ? 'error' : 'success'" :text="text === 1 ? '缺料' : '不缺料'"/>
      </span>

      <!-- 操作列 -->
      <span slot="action" slot-scope="text, record">
        <a @click="handleViewMRPResult(record)">查看 MRP 结果</a>
        <a-divider type="vertical"/>
        <a @click="handleReleaseSingle(record)">下达</a>
        <a-divider type="vertical"/>
        <a-popconfirm title="确定删除吗？" @confirm="handleDelete(record.id)">
          <a>删除</a>
        </a-popconfirm>
      </span>
    </a-table>

    <!-- MRP 结果弹窗 -->
    <a-modal
      title="MRP 运算结果"
      :visible="mrpResultVisible"
      width="800px"
      @cancel="handleCloseMRPResult"
      :footer="null"
    >
      <a-descriptions bordered :column="2">
        <a-descriptions-item label="排程号">{{ currentSchedule.scheduleNo || currentSchedule.id }}</a-descriptions-item>
        <a-descriptions-item label="运算时间">{{ mrpResult.calculateTime }}</a-descriptions-item>
        <a-descriptions-item label="缺料总数" :span="2">
          <a-badge :count="mrpResult.shortageTotal" :numberStyle="{backgroundColor: mrpResult.shortageTotal > 0 ? '#f5222d' : '#52c41a'}"/>
        </a-descriptions-item>
      </a-descriptions>

      <a-divider/>

      <a-table
        :columns="mrpColumns"
        :dataSource="mrpResult.shortages"
        :pagination="false"
        size="small"
        v-if="mrpResult.shortages && mrpResult.shortages.length > 0"
      >
        <span slot="typeSlotKey" slot-scope="text">
          <a-tag :color="text === 'RAW' ? 'blue' : 'purple'">
            {{ text === 'RAW' ? '原材料' : '半成品' }}
          </a-tag>
        </span>
        <span slot="strategySlotKey" slot-scope="text">
          <a-tag :color="text === 'PURCHASE' ? 'green' : 'orange'">
            {{ text === 'PURCHASE' ? '采购' : '生产' }}
          </a-tag>
        </span>
      </a-table>

      <div v-else style="text-align: center; padding: 20px;">
        <a-empty description="暂无缺料信息"/>
      </div>

      <div style="margin-top: 16px; text-align: right;" v-if="mrpResult.shortages && mrpResult.shortages.length > 0">
        <a-button type="primary" @click="handleGeneratePurchaseReq">生成采购申请</a-button>
      </div>
    </a-modal>
  </a-card>
</template>

<script>
  import { JeecgListMixin } from '@/mixins/mixinJeecgList'
  import { getAction, postAction } from '@/api/manage'

  export default {
    name: 'ScheduleList',
    mixins:[JeecgListMixin],
    data () {
      return {
        description: '生产排程查看页面',
        columns: [
          {
            title:'排程编号',
            align:"center",
            dataIndex: 'id',
            width: 200
          },
          {
            title:'销售计划号',
            align:"center",
            dataIndex: 'salesPlanNo'
          },
          {
            title:'产品编码',
            align:"center",
            dataIndex: 'partCode'
          },
          {
            title:'产品名称',
            align:"center",
            dataIndex: 'partName'
          },
          {
            title:'排程类型',
            align:"center",
            dataIndex: 'scheduleType',
            scopedSlots: { customRender: 'scheduleTypeSlotKey' }
          },
          {
            title:'计划日期',
            align:"center",
            dataIndex: 'proDate'
          },
          {
            title:'计划数量',
            align:"center",
            dataIndex: 'num'
          },
          {
            title:'MRP 状态',
            align:"center",
            dataIndex: 'mrpStatus',
            scopedSlots: { customRender: 'mrpStatusSlotKey' }
          },
          {
            title:'缺料标志',
            align:"center",
            dataIndex: 'shortageFlag',
            scopedSlots: { customRender: 'shortageFlagSlotKey' }
          },
          {
            title:'操作',
            dataIndex:'action',
            align:"center",
            fixed:"right",
            width:250,
            scopedSlots: { customRender: 'action' }
          }
        ],
        // MRP 结果表格列
        mrpColumns: [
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
            title: '规格型号',
            dataIndex: 'specification',
            width: 120
          },
          {
            title: '单位',
            dataIndex: 'unit',
            width: 60
          },
          {
            title: '需求数量',
            dataIndex: 'requiredQty',
            width: 90,
            align: 'right'
          },
          {
            title: '可用数量',
            dataIndex: 'availableQty',
            width: 90,
            align: 'right'
          },
          {
            title: '缺料数量',
            dataIndex: 'shortageQty',
            width: 90,
            align: 'right',
            customRender: (text) => {
              return text > 0 ? 
                `<span style="color: #f5222d; font-weight: bold;">${text}</span>` : text
            }
          },
          {
            title: '类型',
            dataIndex: 'type',
            width: 80,
            scopedSlots: { customRender: 'typeSlotKey' }
          },
          {
            title: '建议处理方式',
            dataIndex: 'suggestStrategy',
            width: 100,
            scopedSlots: { customRender: 'strategySlotKey' }
          }
        ],
        url: {
          list: "/busi/busiDayPlan/list",
          delete: "/busi/busiDayPlan/delete",
          deleteBatch: "/busi/busiDayPlan/deleteBatch"
        },
        // MRP 结果相关
        mrpResultVisible: false,
        currentSchedule: {},
        mrpResult: {
          shortages: [],
          shortageTotal: 0,
          calculateTime: ''
        }
      }
    },
    methods: {
      // 获取排程类型颜色
      getScheduleTypeColor(text) {
        const colorMap = {
          'DAILY': 'blue',
          'WEEKLY': 'green',
          'MONTHLY': 'purple'
        }
        return colorMap[text] || 'default'
      },

      // 获取排程类型文本
      getScheduleTypeText(text) {
        const textMap = {
          'DAILY': '日排程',
          'WEEKLY': '周排程',
          'MONTHLY': '月排程'
        }
        return textMap[text] || text
      },

      // 执行 MRP 运算
      handleExecuteMRP() {
        if (this.selectedRowKeys.length === 0) {
          this.$message.warning('请至少选择一个排程')
          return
        }

        const dayPlanId = this.selectedRowKeys[0]
        this.loading = true

        postAction('/busi/busiDayPlan/executeMRP', { dayPlanId })
          .then(res => {
            if (res.success) {
              this.$message.success('MRP 运算成功！')
              this.load()
              // 显示 MRP 结果
              this.currentSchedule = this.dataSource.find(item => item.id === dayPlanId) || {}
              this.mrpResult = res.data || {}
              this.mrpResultVisible = true
            } else {
              this.$message.error(res.message || 'MRP 运算失败')
            }
          })
          .catch(e => {
            this.$message.error('MRP 运算失败：' + e.message)
          })
          .finally(() => {
            this.loading = false
          })
      },

      // 查看单个 MRP 结果
      handleViewMRPResult(record) {
        this.loading = true
        getAction('/busi/busiDayPlan/executeMRP', { dayPlanId: record.id })
          .then(res => {
            if (res.success) {
              this.currentSchedule = record
              this.mrpResult = res.data || {}
              this.mrpResultVisible = true
            }
          })
          .catch(e => {
            this.$message.error('获取 MRP 结果失败：' + e.message)
          })
          .finally(() => {
            this.loading = false
          })
      },

      // 关闭 MRP 结果弹窗
      handleCloseMRPResult() {
        this.mrpResultVisible = false
        this.mrpResult = { shortages: [], shortageTotal: 0, calculateTime: '' }
      },

      // 生成采购申请
      handleGeneratePurchaseReq() {
        if (!this.mrpResult.shortages || this.mrpResult.shortages.length === 0) {
          this.$message.warning('没有缺料信息')
          return
        }

        const salesPlanNo = this.currentSchedule.salesPlanNo
        if (!salesPlanNo) {
          this.$message.warning('无法获取销售计划号')
          return
        }

        this.loading = true
        postAction('/busi/busiPoH/generatePurchaseRequisition', {
          shortages: JSON.stringify(this.mrpResult.shortages),
          salesPlanNo: salesPlanNo
        })
          .then(res => {
            if (res.success) {
              this.$message.success('采购申请生成成功！')
              this.handleCloseMRPResult()
            } else {
              this.$message.error(res.message || '采购申请生成失败')
            }
          })
          .catch(e => {
            this.$message.error('采购申请生成失败：' + e.message)
          })
          .finally(() => {
            this.loading = false
          })
      },

      // 下达排程 (批量)
      handleReleaseSchedule() {
        if (this.selectedRowKeys.length === 0) {
          this.$message.warning('请至少选择一个排程')
          return
        }

        this.$confirm({
          title: '确认操作',
          content: `确定要下达选中的 ${this.selectedRowKeys.length} 个排程吗？`,
          onOk: () => {
            this.loading = true
            // 逐个下达
            const promises = this.selectedRowKeys.map(id => 
              postAction('/busi/busiDayPlan/releaseSchedule', { dayPlanId: id })
            )

            Promise.all(promises)
              .then(results => {
                const successCount = results.filter(r => r.success).length
                this.$message.success(`成功下达 ${successCount} 个排程`)
                this.load()
              })
              .catch(e => {
                this.$message.error('部分排程下达失败：' + e.message)
              })
              .finally(() => {
                this.loading = false
              })
          }
        })
      },

      // 下达单个排程
      handleReleaseSingle(record) {
        this.loading = true
        postAction('/busi/busiDayPlan/releaseSchedule', { dayPlanId: record.id })
          .then(res => {
            if (res.success) {
              this.$message.success('排程下达成功')
              this.load()
            } else {
              this.$message.error(res.message || '排程下达失败')
            }
          })
          .catch(e => {
            this.$message.error('排程下达失败：' + e.message)
          })
          .finally(() => {
            this.loading = false
          })
      }
    },
    created() {
      // 如果从销售计划页面跳转过来，带上销售计划号参数
      const salesPlanNo = this.$route.query.salesPlanNo
      if (salesPlanNo) {
        this.queryParam.salesPlanNo = salesPlanNo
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
