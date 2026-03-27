<template>
  <AnalysisBase
    page-title="设备利用率分析"
    chart-title="设备利用率趋势图"
    :columns="columns"
    @search="handleSearch"
    @execute="handleExecute"
    @export="handleExport"
    @view="handleView"
  >
    <template #action="{ record }">
      <a-button size="small" @click="handleViewDetails(record)">
        查看详情
      </a-button>
    </template>
  </AnalysisBase>
</template>

<script>
import { ref, reactive, h } from 'vue';
import { message, Tag, Progress } from 'ant-design-vue';
import request from '@/utils/request';
import wmsAnalysisApi from '@/api/wmsAnalysis';
import AnalysisBase from './AnalysisBase.vue';

export default {
  name: 'DeviceUtilizationAnalysis',
  components: {
    AnalysisBase,
  },
  setup() {
    // 表格列配置
    const columns = [
      {
        title: '设备编码',
        dataIndex: 'deviceCode',
        key: 'deviceCode',
        width: 150,
      },
      {
        title: '设备名称',
        dataIndex: 'deviceName',
        key: 'deviceName',
        width: 200,
      },
      {
        title: '设备类型',
        dataIndex: 'deviceType',
        key: 'deviceType',
        width: 120,
      },
      {
        title: '仓库编码',
        dataIndex: 'warehouseCode',
        key: 'warehouseCode',
        width: 120,
      },
      {
        title: '利用率',
        dataIndex: 'utilizationRate',
        key: 'utilizationRate',
        width: 150,
        align: 'center',
        customRender: ({ text }) => {
          const rate = parseFloat(text) || 0;
          return h('div', [
            h('div', { style: { marginBottom: '4px' } }, `${rate.toFixed(1)}%`),
            h(Progress, { 
              percent: rate, 
              size: 'small',
              strokeColor: {
                '0%': '#108ee9',
                '100%': '#87d068',
              },
            })
          ]);
        }
      },
      {
        title: '运行时间',
        dataIndex: 'runningHours',
        key: 'runningHours',
        width: 120,
        align: 'right',
        customRender: (text) => `${text} 小时`,
      },
      {
        title: '空闲时间',
        dataIndex: 'idleHours',
        key: 'idleHours',
        width: 120,
        align: 'right',
        customRender: (text) => `${text} 小时`,
      },
      {
        title: '维护时间',
        dataIndex: 'maintenanceHours',
        key: 'maintenanceHours',
        width: 120,
        align: 'right',
        customRender: (text) => `${text} 小时`,
      },
      {
        title: '故障时间',
        dataIndex: 'failureHours',
        key: 'failureHours',
        width: 120,
        align: 'right',
        customRender: (text) => `${text} 小时`,
      },
      {
        title: '当前状态',
        dataIndex: 'currentStatus',
        key: 'currentStatus',
        width: 120,
        align: 'center',
        customRender: ({ text }) => {
          const statusMap = {
            'RUNNING': { text: '运行中', color: '#52c41a' },
            'IDLE': { text: '空闲', color: '#1890ff' },
            'MAINTENANCE': { text: '维护中', color: '#faad14' },
            'FAILURE': { text: '故障', color: '#ff4d4f' },
            'OFFLINE': { text: '离线', color: '#8c8c8c' }
          };
          const status = statusMap[text] || { text, color: '#8c8c8c' };
          return h(Tag, { color: status.color }, status.text);
        }
      },
      {
        title: '分析日期',
        dataIndex: 'analysisDate',
        key: 'analysisDate',
        width: 150,
      },
      {
        title: '操作',
        key: 'action',
        width: 120,
        fixed: 'right',
      },
    ];

    // 处理查询
    const handleSearch = async (params) => {
      try {
        const result = await request({
          url: wmsAnalysisApi.deviceUtilization.list,
          method: 'get',
          params,
        });
        message.success('查询成功');
      } catch (error) {
        message.error('查询失败：' + (error.msg || error.message));
      }
    };

    // 处理执行分析
    const handleExecute = async (params) => {
      try {
        const result = await request({
          url: wmsAnalysisApi.deviceUtilization.execute,
          method: 'post',
          params,
        });
        message.success(`分析执行成功，共分析 ${result.data} 条记录`);
        handleSearch({});
      } catch (error) {
        message.error('分析执行失败：' + (error.msg || error.message));
      }
    };

    // 处理导出
    const handleExport = async (params) => {
      try {
        const result = await request({
          url: wmsAnalysisApi.deviceUtilization.export,
          method: 'get',
          params,
          responseType: 'blob',
        });
        // 处理文件下载
        const blob = new Blob([result], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' });
        const url = URL.createObjectURL(blob);
        const link = document.createElement('a');
        link.href = url;
        link.download = `设备利用率分析_${new Date().getTime()}.xlsx`;
        link.click();
        URL.revokeObjectURL(url);
        message.success('导出成功');
      } catch (error) {
        message.error('导出失败：' + (error.msg || error.message));
      }
    };

    // 处理查看详情
    const handleView = (record) => {
      console.log('查看记录:', record);
      message.info('查看详情功能待实现');
    };

    // 处理查看详细分析
    const handleViewDetails = async (record) => {
      try {
        const result = await request({
          url: `${wmsAnalysisApi.deviceUtilization.getByDevice}${record.deviceCode}`,
          method: 'get',
          params: {
            warehouseCode: record.warehouseCode,
          },
        });
        console.log('详细分析数据:', result);
        message.info('查看详细分析功能待实现');
      } catch (error) {
        message.error('获取详细分析失败：' + (error.msg || error.message));
      }
    };

    return {
      columns,
      handleSearch,
      handleExecute,
      handleExport,
      handleView,
      handleViewDetails,
    };
  },
};
</script>

<style scoped>
/* 可以添加页面特定样式 */
</style>

