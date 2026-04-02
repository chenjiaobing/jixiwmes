<template>
  <AnalysisBase
    page-title="包装优化分析"
    chart-title="包装方案对比"
    :columns="columns"
    @search="handleSearch"
    @execute="handleExecute"
    @export="handleExport"
    @view="handleView"
  >
    <template #action="{ record }">
      <a-space>
        <a-button size="small" type="primary" @click="handleOptimizePackage(record)">
          优化包装
        </a-button>
        <a-button size="small" @click="handleCompareSchemes(record)">
          对比方案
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
  name: 'PackageOptimization',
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
        title: '原始包装方案',
        dataIndex: 'originalScheme',
        key: 'originalScheme',
        width: 180,
      },
      {
        title: '优化后包装方案',
        dataIndex: 'optimizedScheme',
        key: 'optimizedScheme',
        width: 180,
      },
      {
        title: '原始包装数量',
        dataIndex: 'originalPackageQty',
        key: 'originalPackageQty',
        width: 120,
        align: 'right',
      },
      {
        title: '优化后包装数量',
        dataIndex: 'optimizedPackageQty',
        key: 'optimizedPackageQty',
        width: 120,
        align: 'right',
      },
      {
        title: '包装节约率',
        dataIndex: 'packageSavingRate',
        key: 'packageSavingRate',
        width: 120,
        align: 'right',
        customRender: ({ text }) => {
          const rate = parseFloat(text) || 0;
          const color = rate > 0 ? '#52c41a' : '#8c8c8c';
          return h('span', { style: { color } }, `${rate.toFixed(1)}%`);
        },
      },
      {
        title: '原始体积',
        dataIndex: 'originalVolume',
        key: 'originalVolume',
        width: 120,
        align: 'right',
        customRender: (text) => `${text} m³`,
      },
      {
        title: '优化后体积',
        dataIndex: 'optimizedVolume',
        key: 'optimizedVolume',
        width: 120,
        align: 'right',
        customRender: (text) => `${text} m³`,
      },
      {
        title: '原始重量',
        dataIndex: 'originalWeight',
        key: 'originalWeight',
        width: 120,
        align: 'right',
        customRender: (text) => `${text} kg`,
      },
      {
        title: '优化后重量',
        dataIndex: 'optimizedWeight',
        key: 'optimizedWeight',
        width: 120,
        align: 'right',
        customRender: (text) => `${text} kg`,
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
            'IMPLEMENTED': { text: '已实施', color: '#1890ff' },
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
          url: wmsAnalysisApi.packageOptimization.list,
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
          url: wmsAnalysisApi.packageOptimization.optimize,
          method: 'post',
          params,
        });
        message.success(`包装优化成功，共优化 ${result.data} 个物料`);
        handleSearch({});
      } catch (error) {
        message.error('包装优化失败：' + (error.msg || error.message));
      }
    };

    // 处理导出
    const handleExport = async (params) => {
      try {
        const result = await request({
          url: wmsAnalysisApi.packageOptimization.export,
          method: 'get',
          params,
          responseType: 'blob',
        });
        // 处理文件下载
        const blob = new Blob([result], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' });
        const url = URL.createObjectURL(blob);
        const link = document.createElement('a');
        link.href = url;
        link.download = `包装优化分析_${new Date().getTime()}.xlsx`;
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

    // 处理优化包装
    const handleOptimizePackage = async (record) => {
      try {
        const result = await request({
          url: wmsAnalysisApi.packageOptimization.optimize,
          method: 'post',
          params: {
            materialCode: record.materialCode,
          },
        });
        message.success('包装优化成功');
        handleSearch({});
      } catch (error) {
        message.error('包装优化失败：' + (error.msg || error.message));
      }
    };

    // 处理对比方案
    const handleCompareSchemes = async (record) => {
      try {
        const result = await request({
          url: `${wmsAnalysisApi.packageOptimization.compareSchemes}`,
          method: 'post',
          params: {
            materialCode: record.materialCode,
          },
        });
        console.log('方案对比结果:', result);
        message.info('方案对比功能待实现');
      } catch (error) {
        message.error('方案对比失败：' + (error.msg || error.message));
      }
    };

    return {
      columns,
      handleSearch,
      handleExecute,
      handleExport,
      handleView,
      handleOptimizePackage,
      handleCompareSchemes,
    };
  },
};
</script>

<style scoped>
/* 可以添加页面特定样式 */
</style>

