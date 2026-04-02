<template>
  <a-card :bordered="false">
    <!-- 选择排程执行 MRP -->
    <div style="margin-bottom: 24px;">
      <a-form layout="inline">
        <a-form-item label="选择排程">
          <a-select
            v-model="selectedScheduleId"
            placeholder="请选择要执行 MRP 的排程"
            style="width: 300px"
            @change="handleScheduleChange"
          >
            <a-select-option v-for="item in scheduleOptions" :key="item.id" :value="item.id">
              {{ item.scheduleNo || item.id }} - {{ item.partName }} ({{ item.num }})
            </a-select-option>
          </a-select>
        </a-form-item>
        <a-form-item>
          <a-button type="primary" icon="bulb" @click="handleExecuteMRP" :loading="executingMRP">
            执行 MRP 运算
          </a-button>
        </a-form-item>
      </a-form>
    </div>

    <!-- MRP 运算结果 -->
    <div v-if="mrpResultVisible">
      <a-card title="MRP 运算结果" style="margin-bottom: 16px;">
        <a-descriptions bordered :column="3">
          <a-descriptions-item label="排程号">
            {{ currentSchedule.scheduleNo || currentSchedule.id }}
          </a-descriptions-item>
          <a-descriptions-item label="销售计划号">
            {{ currentSchedule.salesPlanNo || '-' }}
          </a-descriptions-item>
          <a-descriptions-item label="产品编码">
            {{ currentSchedule.partCode }}
          </a-descriptions-item>
          <a-descriptions-item label="产品名称">
            {{ currentSchedule.partName }}
          </a-descriptions-item>
          <a-descriptions-item label="计划数量">
            {{ currentSchedule.num }}
          </a-descriptions-item>
          <a-descriptions-item label="运算时间">
            {{ mrpResult.calculateTime }}
          </a-descriptions-item>
          <a-descriptions-item label="缺料总数" :span="3">
            <a-badge
              :count="mrpResult.shortageTotal"
              :numberStyle="{backgroundColor: mrpResult.shortageTotal > 0 ? '#f5222d' : '#52c41a'}"
            />
          </a-descriptions-item>
        </a-descriptions>
      </a-card>

      <!-- 缺料明细表格 -->
      <a-card title="缺料明细">
        <a-table
          :columns="columns"
          :dataSource="mrpResult.shortages"
          :pagination="false"
          :scroll="{x: 1200}"
          size="middle"
          :rowClassName="getRowClass"
        >
          <!-- 类型列 -->
          <template slot-scope="text" slot="type">
            <a-tag :color="text === 'RAW' ? 'blue' : 'purple'">
              {{ text === 'RAW' ? '原材料' : '半成品' }}
            </a-tag>
          </template>

          <!-- 建议处理方式列 -->
          <template slot-scope="text" slot="suggestStrategy">
            <a-tag :color="text === 'PURCHASE' ? 'green' : 'orange'">
              {{ text === 'PURCHASE' ? '采购' : '生产' }}
            </a-tag>
          </template>

          <!-- 短缺数量列 -->
          <template slot-scope="text" slot="shortageQty">
            <span style="color: #f5222d; font-weight: bold; font-size: 14px;">
              {{ text > 0 ? text : '-' }}
            </span>
          </template>

          <!-- 操作列 -->
          <template slot-scope="text, record" slot="action">
            <a-popover
              title="库存详情"
              trigger="hover"
            >
              <a slot="overlay">查看库存</a>
              <div slot="content" style="width: 200px;">
                <p>需求数量：{{ record.requiredQty }}</p>
                <p>可用数量：{{ record.availableQty }}</p>
                <p>在途数量：{{ record.inTransitQty || 0 }}</p>
                <p>已分配数量：{{ record.allocatedQty || 0 }}</p>
              </div>
            </a-popover>
          </template>
        </a-table>

        <!-- 批量操作按钮 -->
        <div style="margin-top: 16px; text-align: right;" v-if="mrpResult.shortages && mrpResult.shortages.length > 0">
          <a-button 
            type="primary" 
            icon="shopping" 
            @click="handleGeneratePurchaseReq"
            :loading="generating"
          >
            生成采购申请
          </a-button>
          <a-divider type="vertical"/>
          <a-button icon="download" @click="handleExportMRP">
            导出 Excel
          </a-button>
        </div>
      </a-card>

      <!-- 统计信息 -->
      <a-card title="统计信息" style="margin-top: 16px;">
        <a-row :gutter="16">
          <a-col :span="8">
            <a-statistic title="原材料缺料数" :value="rawMaterialShortageCount" suffix="种"/>
          </a-col>
          <a-col :span="8">
            <a-statistic title="半成品缺料数" :value="semiProductShortageCount" suffix="种"/>
          </a-col>
          <a-col :span="8">
            <a-statistic title="建议采购数" :value="purchaseSuggestCount" suffix="种"/>
          </a-col>
        </a-row>
      </a-card>
    </div>

    <!-- 空状态 -->
    <a-empty
      v-else
      description="请选择排程并执行 MRP 运算"
      :image="simpleImage"
    >
      <template slot="extra">
        <a-button type="primary" @click="showScheduleModal = true">选择排程</a-button>
      </template>
    </a-empty>
  </a-card>
</template>

<script>
  import { getAction, postAction, downloadFile } from '@/api/manage'
  import EMBED_IMAGE_EMPTY_SIMPLE from '@/assets/no_data.svg'

  export default {
    name: 'MRPResultView',
    data () {
      return {
        simpleImage: EMBED_IMAGE_EMPTY_SIMPLE,
        // 排程选择
        selectedScheduleId: '',
        scheduleOptions: [],
        showScheduleModal: false,
        
        // MRP 执行状态
        executingMRP: false,
        generating: false,
        
        // MRP 结果
        mrpResultVisible: false,
        currentSchedule: {},
        mrpResult: {
          shortages: [],
          shortageTotal: 0,
          calculateTime: ''
        },

        // 表格列配置
        columns: [
          {
            title: '物料编码',
            dataIndex: 'materialCode',
            fixed: 'left',
            width: 120,
            ellipsis: true
          },
          {
            title: '物料名称',
            dataIndex: 'materialName',
            width: 150,
            ellipsis: true
          },
          {
            title: '规格型号',
            dataIndex: 'specification',
            width: 120,
            ellipsis: true
          },
          {
            title: '单位',
            dataIndex: 'unit',
            width: 60,
            align: 'center'
          },
          {
            title: '需求数量',
            dataIndex: 'requiredQty',
            width: 100,
            align: 'right',
            customRender: (text) => {
              return text ? Number(text).toFixed(2) : '0.00'
            }
          },
          {
            title: '可用数量',
            dataIndex: 'availableQty',
            width: 100,
            align: 'right',
            customRender: (text) => {
              return text ? Number(text).toFixed(2) : '0.00'
            }
          },
          {
            title: '短缺数量',
            dataIndex: 'shortageQty',
            width: 100,
            align: 'right',
            scopedSlots: { customRender: 'shortageQty' },
            sorter: (a, b) => a.shortageQty - b.shortageQty
          },
          {
            title: '类型',
            dataIndex: 'type',
            width: 90,
            align: 'center',
            scopedSlots: { customRender: 'type' },
            filters: [
              { text: '原材料', value: 'RAW' },
              { text: '半成品', value: 'SEMI' }
            ],
            onFilter: (value, record) => record.type === value
          },
          {
            title: '建议处理方式',
            dataIndex: 'suggestStrategy',
            width: 110,
            align: 'center',
            scopedSlots: { customRender: 'suggestStrategy' },
            filters: [
              { text: '采购', value: 'PURCHASE' },
              { text: '生产', value: 'PRODUCED' }
            ],
            onFilter: (value, record) => record.suggestStrategy === value
          },
          {
            title: '操作',
            key: 'action',
            width: 100,
            align: 'center',
            fixed: 'right',
            scopedSlots: { customRender: 'action' }
          }
        ]
      }
    },
    computed: {
      // 原材料缺料数
      rawMaterialShortageCount() {
        return this.mrpResult.shortages.filter(item => item.type === 'RAW').length
      },
      // 半成品缺料数
      semiProductShortageCount() {
        return this.mrpResult.shortages.filter(item => item.type === 'SEMI').length
      },
      // 建议采购数
      purchaseSuggestCount() {
        return this.mrpResult.shortages.filter(item => item.suggestStrategy === 'PURCHASE').length
      }
    },
    methods: {
      // 加载可执行 MRP 的排程列表
      loadScheduleOptions() {
        getAction('/busi/busiDayPlan/list', {
          status: '1',
          mrpStatus: '0'
        }).then(res => {
          if (res.success) {
            this.scheduleOptions = res.data.records || []
          }
        }).catch(e => {
          this.$message.error('加载排程列表失败：' + e.message)
        })
      },

      // 选择排程
      handleScheduleChange(value) {
        this.currentSchedule = this.scheduleOptions.find(item => item.id === value) || {}
      },

      // 执行 MRP 运算
      handleExecuteMRP() {
        if (!this.selectedScheduleId) {
          this.$message.warning('请先选择排程')
          return
        }

        this.executingMRP = true
        
        postAction('/busi/busiDayPlan/executeMRP', {
          dayPlanId: this.selectedScheduleId
        })
        .then(res => {
          if (res.success) {
            this.mrpResult = res.data
            this.mrpResultVisible = true
            
            this.$message.success({
              content: `MRP 运算完成！共发现 ${this.mrpResult.shortageTotal} 项缺料`,
              duration: 3
            })
          } else {
            this.$message.error(res.message || 'MRP 运算失败')
          }
        })
        .catch(e => {
          this.$message.error('MRP 运算失败：' + e.message)
        })
        .finally(() => {
          this.executingMRP = false
        })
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

        this.generating = true
        
        postAction('/busi/busiPoH/generatePurchaseRequisition', {
          shortages: JSON.stringify(this.mrpResult.shortages),
          salesPlanNo: salesPlanNo
        })
        .then(res => {
          if (res.success) {
            this.$message.success('采购申请生成成功！')
            // 刷新排程列表
            this.loadScheduleOptions()
          } else {
            this.$message.error(res.message || '采购申请生成失败')
          }
        })
        .catch(e => {
          this.$message.error('采购申请生成失败：' + e.message)
        })
        .finally(() => {
          this.generating = false
        })
      },

      // 导出 Excel
      handleExportMRP() {
        if (!this.mrpResult.shortages || this.mrpResult.shortages.length === 0) {
          this.$message.warning('没有数据可导出')
          return
        }

        // TODO: 实现 Excel 导出
        this.$message.info('Excel 导出功能开发中...')
      },

      // 获取行样式
      getRowClass(record) {
        if (record.shortageQty > 100) {
          return 'high-shortage-row'
        }
        return ''
      }
    },
    mounted() {
      this.loadScheduleOptions()
    }
  }
</script>

<style scoped>
  .ant-statistic {
    margin-bottom: 16px;
  }

  .high-shortage-row {
    background-color: #fff1f0;
  }

  .ant-card {
    margin-bottom: 16px;
  }
</style>
