<template>
  <AnalysisBase
    page-title="库存健康度评分"
    chart-title="库存健康度分布"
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
import { message, Tag } from 'ant-design-vue';
import request from '@/utils/request';
import wmsAnalysisApi from '@/api/wmsAnalysis';
import AnalysisBase from './AnalysisBase.vue';

export default {
  name: 'StockHealthScoreAnalysis',
  components: {
    AnalysisBase,
  },
  setup() {
    // 表格列配置
    const columns = [
      {
        title: '物料编码',
        dataIndex: 'materialCode',
        key: 'materialCode',
        width: 150,
      },
      {
        title: '物料名称',
        dataIndex: 'materialName',
        key: 'materialName',
        width: 200,
      },
      {
        title: '仓库编码',
        dataIndex: 'warehouseCode',
        key: 'warehouseCode',
        width: 120,
      },
      {
        title: '库存数量',
        dataIndex: 'stockQuantity',
        key: 'stockQuantity',
        width: 100,
        align: 'right',
      },
      {
        title: '健康度评分',
        dataIndex: 'healthScore',
        key: 'healthScore',
        width: 100,
        align: 'right',
        customRender: ({ text }) => {
          let color = '#52c41a';
          if (text < 60) color = '#ff4d4f';
          else if (text < 80) color = '#faad14';
          return h('span', { style: { color } }, text);
        }
      },
      {
        title: '评分等级',
        dataIndex: 'healthGrade',
        key: 'healthGrade',
        width: 100,
        align: 'center',
        customRender: ({ text }) => {
          const gradeMap = {
            'EXCELLENT': { text: '优秀', color: '#52c41a' },
            'GOOD': { text: '良好', color: '#faad14' },
            'AVERAGE': { text: '一般', color: '#faad14' },
            'POOR': { text: '较差', color: '#ff4d4f' },
            'CRITICAL': { text: '危险', color: '#ff4d4f' }
          };
          const grade = gradeMap[text] || { text, color: '#8c8c8c' };
          return h(Tag, { color: grade.color }, grade.text);
        }
      },
      {
        title: '周转率',
        dataIndex: 'turnoverRate',
        key: 'turnoverRate',
        width: 100,
        align: 'right',
      },
      {
        title: '缺货率',
        dataIndex: 'stockoutRate',
        key: 'stockoutRate',
        width: 100,
        align: 'right',
        customRender: (text) => `${text}%`,
      },
      {
        title: '滞销率',
        dataIndex: 'overstockRate',
        key: 'overstockRate',
        width: 100,
        align: 'right',
        customRender: (text) => `${text}%`,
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
          url: wmsAnalysisApi.stockHealth.list,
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
          url: wmsAnalysisApi.stockHealth.execute,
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
          url: wmsAnalysisApi.stockHealth.export,
          method: 'get',
          params,
          responseType: 'blob',
        });
        // 处理文件下载
        const blob = new Blob([result], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' });
        const url = URL.createObjectURL(blob);
        const link = document.createElement('a');
        link.href = url;
        link.download = `库存健康度评分_${new Date().getTime()}.xlsx`;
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

    // 处理查看详细评分
    const handleViewDetails = async (record) => {
      try {
        const result = await request({
          url: `${wmsAnalysisApi.stockHealth.getByMaterial}${record.materialCode}`,
          method: 'get',
          params: {
            warehouseCode: record.warehouseCode,
          },
        });
        console.log('详细评分数据:', result);
        message.info('查看详细评分功能待实现');
      } catch (error) {
        message.error('获取详细评分失败：' + (error.msg || error.message));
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

