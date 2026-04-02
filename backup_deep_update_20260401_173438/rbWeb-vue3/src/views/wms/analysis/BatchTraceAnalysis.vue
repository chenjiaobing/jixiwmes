<template>
  <AnalysisBase
    page-title="批次追溯分析"
    chart-title="批次流转图"
    :columns="columns"
    @search="handleSearch"
    @execute="handleExecute"
    @export="handleExport"
    @view="handleView"
  >
    <template #action="{ record }">
      <a-space>
        <a-button size="small" @click="handleForwardTrace(record)">
          正向追溯
        </a-button>
        <a-button size="small" @click="handleReverseTrace(record)">
          反向追溯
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
  name: 'BatchTraceAnalysis',
  components: {
    AnalysisBase,
  },
  setup() {
    // 表格列配置
    const columns = [
      {
        title: '批次号',
        dataIndex: 'batchNo',
        key: 'batchNo',
        width: 180,
      },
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
        title: '当前位置',
        dataIndex: 'currentLocation',
        key: 'currentLocation',
        width: 150,
      },
      {
        title: '当前状态',
        dataIndex: 'currentStatus',
        key: 'currentStatus',
        width: 120,
        align: 'center',
        customRender: ({ text }) => {
          const statusMap = {
            'IN_STOCK': { text: '在库', color: '#52c41a' },
            'OUT_STOCK': { text: '出库', color: '#faad14' },
            'IN_TRANSIT': { text: '在途', color: '#1890ff' },
            'QUALITY_CHECK': { text: '质检中', color: '#fa8c16' },
            'REJECTED': { text: '已拒收', color: '#ff4d4f' }
          };
          const status = statusMap[text] || { text, color: '#8c8c8c' };
          return h(Tag, { color: status.color }, status.text);
        }
      },
      {
        title: '入库时间',
        dataIndex: 'inboundTime',
        key: 'inboundTime',
        width: 180,
      },
      {
        title: '出库时间',
        dataIndex: 'outboundTime',
        key: 'outboundTime',
        width: 180,
      },
      {
        title: '供应商',
        dataIndex: 'supplierName',
        key: 'supplierName',
        width: 150,
      },
      {
        title: '生产批次',
        dataIndex: 'productionBatch',
        key: 'productionBatch',
        width: 150,
      },
      {
        title: '操作',
        key: 'action',
        width: 160,
        fixed: 'right',
      },
    ];

    // 处理查询
    const handleSearch = async (params) => {
      try {
        const result = await request({
          url: wmsAnalysisApi.batchTrace.list,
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
          url: wmsAnalysisApi.batchTrace.execute,
          method: 'post',
          params,
        });
        message.success(`分析执行成功，共处理 ${result.data} 条记录`);
        handleSearch({});
      } catch (error) {
        message.error('分析执行失败：' + (error.msg || error.message));
      }
    };

    // 处理导出
    const handleExport = async (params) => {
      try {
        const result = await request({
          url: wmsAnalysisApi.batchTrace.export,
          method: 'get',
          params,
          responseType: 'blob',
        });
        // 处理文件下载
        const blob = new Blob([result], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' });
        const url = URL.createObjectURL(blob);
        const link = document.createElement('a');
        link.href = url;
        link.download = `批次追溯分析_${new Date().getTime()}.xlsx`;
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

    // 处理正向追溯
    const handleForwardTrace = async (record) => {
      try {
        const result = await request({
          url: `${wmsAnalysisApi.batchTrace.forwardTrace}${record.batchNo}`,
          method: 'get',
          params: {
            materialCode: record.materialCode,
            warehouseCode: record.warehouseCode,
          },
        });
        console.log('正向追溯结果:', result);
        message.success('正向追溯成功');
      } catch (error) {
        message.error('正向追溯失败：' + (error.msg || error.message));
      }
    };

    // 处理反向追溯
    const handleReverseTrace = async (record) => {
      try {
        const result = await request({
          url: `${wmsAnalysisApi.batchTrace.reverseTrace}${record.batchNo}`,
          method: 'get',
          params: {
            materialCode: record.materialCode,
            warehouseCode: record.warehouseCode,
          },
        });
        console.log('反向追溯结果:', result);
        message.success('反向追溯成功');
      } catch (error) {
        message.error('反向追溯失败：' + (error.msg || error.message));
      }
    };

    return {
      columns,
      handleSearch,
      handleExecute,
      handleExport,
      handleView,
      handleForwardTrace,
      handleReverseTrace,
    };
  },
};
</script>

<style scoped>
/* 可以添加页面特定样式 */
</style>

