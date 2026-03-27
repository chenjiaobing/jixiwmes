<template>
  <AnalysisBase
    page-title="运输路线优化"
    chart-title="路线优化效果对比"
    :columns="columns"
    @search="handleSearch"
    @execute="handleExecute"
    @export="handleExport"
    @view="handleView"
  >
    <template #action="{ record }">
      <a-space>
        <a-button size="small" type="primary" @click="handleOptimizeRoute(record)">
          优化路线
        </a-button>
        <a-button size="small" @click="handleViewRoute(record)">
          查看路线
        </a-button>
      </a-space>
    </template>
  </AnalysisBase>
</template>

<script>
import { ref, reactive, h } from 'vue';
import { message, Tag } from 'ant-design-vue';
import request from '@/utils/request';
import wmsAnalysisApi from '@/api/wmsAnalysis';
import AnalysisBase from './AnalysisBase.vue';

export default {
  name: 'TransportRouteOptimization',
  components: {
    AnalysisBase,
  },
  setup() {
    // 表格列配置
    const columns = [
      {
        title: '订单编号',
        dataIndex: 'orderNo',
        key: 'orderNo',
        width: 180,
      },
      {
        title: '出发地',
        dataIndex: 'origin',
        key: 'origin',
        width: 150,
      },
      {
        title: '目的地',
        dataIndex: 'destination',
        key: 'destination',
        width: 150,
      },
      {
        title: '原始距离',
        dataIndex: 'originalDistance',
        key: 'originalDistance',
        width: 120,
        align: 'right',
        customRender: (text) => `${text} km`,
      },
      {
        title: '优化后距离',
        dataIndex: 'optimizedDistance',
        key: 'optimizedDistance',
        width: 120,
        align: 'right',
        customRender: (text) => `${text} km`,
      },
      {
        title: '优化率',
        dataIndex: 'optimizationRate',
        key: 'optimizationRate',
        width: 120,
        align: 'right',
        customRender: ({ text }) => {
          const rate = parseFloat(text) || 0;
          const color = rate > 0 ? '#52c41a' : '#8c8c8c';
          return h('span', { style: { color } }, `${rate.toFixed(1)}%`);
        },
      },
      {
        title: '原始时间',
        dataIndex: 'originalTime',
        key: 'originalTime',
        width: 120,
        align: 'right',
        customRender: (text) => `${text} h`,
      },
      {
        title: '优化后时间',
        dataIndex: 'optimizedTime',
        key: 'optimizedTime',
        width: 120,
        align: 'right',
        customRender: (text) => `${text} h`,
      },
      {
        title: '运输成本',
        dataIndex: 'transportCost',
        key: 'transportCost',
        width: 120,
        align: 'right',
        customRender: (text) => `¥ ${text}`,
      },
      {
        title: '状态',
        dataIndex: 'status',
        key: 'status',
        width: 100,
        align: 'center',
        customRender: ({ text }) => {
          const statusMap = {
            'UNOPTIMIZED': { text: '未优化', color: '#8c8c8c' },
            'OPTIMIZED': { text: '已优化', color: '#52c41a' },
            'EXECUTING': { text: '执行中', color: '#1890ff' },
            'FINISHED': { text: '已完成', color: '#52c41a' },
          };
          const status = statusMap[text] || { text, color: '#8c8c8c' };
          return h(Tag, { color: status.color }, status.text);
        },
      },
      {
        title: '优化时间',
        dataIndex: 'optimizationTime',
        key: 'optimizationTime',
        width: 180,
      },
      {
        title: '操作',
        key: 'action',
        width: 180,
        fixed: 'right',
      },
    ];

    // 处理查询
    const handleSearch = async (params) => {
      try {
        const result = await request({
          url: wmsAnalysisApi.transportRoute.list,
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
          url: wmsAnalysisApi.transportRoute.optimize,
          method: 'post',
          params,
        });
        message.success(`路线优化成功，共优化 ${result.data} 条路线`);
        handleSearch({});
      } catch (error) {
        message.error('路线优化失败：' + (error.msg || error.message));
      }
    };

    // 处理导出
    const handleExport = async (params) => {
      try {
        const result = await request({
          url: wmsAnalysisApi.transportRoute.export,
          method: 'get',
          params,
          responseType: 'blob',
        });
        // 处理文件下载
        const blob = new Blob([result], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' });
        const url = URL.createObjectURL(blob);
        const link = document.createElement('a');
        link.href = url;
        link.download = `运输路线优化_${new Date().getTime()}.xlsx`;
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

    // 处理优化路线
    const handleOptimizeRoute = async (record) => {
      try {
        const result = await request({
          url: wmsAnalysisApi.transportRoute.optimize,
          method: 'post',
          params: {
            orderNo: record.orderNo,
          },
        });
        message.success('路线优化成功');
        handleSearch({});
      } catch (error) {
        message.error('路线优化失败：' + (error.msg || error.message));
      }
    };

    // 处理查看路线
    const handleViewRoute = async (record) => {
      try {
        const result = await request({
          url: `${wmsAnalysisApi.transportRoute.getByOrder}${record.orderNo}`,
          method: 'get',
        });
        console.log('路线详情:', result);
        message.info('查看路线详情功能待实现');
      } catch (error) {
        message.error('获取路线详情失败：' + (error.msg || error.message));
      }
    };

    return {
      columns,
      handleSearch,
      handleExecute,
      handleExport,
      handleView,
      handleOptimizeRoute,
      handleViewRoute,
    };
  },
};
</script>

<style scoped>
/* 可以添加页面特定样式 */
</style>

