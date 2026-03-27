<template>
  <div class="warehouse-modeling">
    <a-card title="仓库建模" :bordered="false">
      <!-- 仓库类型选择 -->
      <a-form layout="vertical">
        <a-form-item label="编码前缀">
          <a-input v-model:value="formState.prefix" placeholder="请输入编码前缀" />
        </a-form-item>

        <a-form-item label="仓库类型">
          <a-radio-group v-model:value="formState.warehouseType" @change="handleWarehouseTypeChange">
            <a-radio value="G">高架库</a-radio>
            <a-radio value="A">平库</a-radio>
          </a-radio-group>
        </a-form-item>

        <!-- 高架库配置 -->
        <div v-if="formState.warehouseType === 'G'">
          <a-form-item label="通道组别">
            <a-input-number v-model:value="formState.channelGroup" :min="1" style="width: 100%" />
          </a-form-item>
          <a-form-item label="货位层数">
            <a-input-number v-model:value="formState.level" :min="1" style="width: 100%" />
          </a-form-item>
          <a-form-item label="货位编号">
            <a-input-number v-model:value="formState.binNumber" :min="1" style="width: 100%" />
          </a-form-item>
        </div>

        <!-- 平库配置 -->
        <div v-else-if="formState.warehouseType === 'A'">
          <a-form-item label="库位组别">
            <a-input-number v-model:value="formState.binGroup" :min="1" style="width: 100%" />
          </a-form-item>
          <a-form-item label="库位序列">
            <a-input-number v-model:value="formState.binSequence" :min="1" style="width: 100%" />
          </a-form-item>
          <a-form-item label="左右标识">
            <a-radio-group v-model:value="formState.side">
              <a-radio value="L">左侧</a-radio>
              <a-radio value="R">右侧</a-radio>
            </a-radio-group>
          </a-form-item>
        </div>

        <!-- 批量生成配置 -->
        <a-form-item label="批量生成">
          <a-switch v-model:checked="formState.batchGenerate" />
        </a-form-item>

        <div v-if="formState.batchGenerate">
          <a-form-item label="起始值">
            <a-input-number v-model:value="formState.startValue" :min="1" style="width: 100%" />
          </a-form-item>
          <a-form-item label="结束值">
            <a-input-number v-model:value="formState.endValue" :min="formState.startValue" style="width: 100%" />
          </a-form-item>
        </div>

        <!-- 操作按钮 -->
        <a-form-item>
          <a-button type="primary" @click="generateBinCode">生成编码</a-button>
          <a-button @click="resetForm">重置</a-button>
        </a-form-item>
      </a-form>

      <!-- 生成结果 -->
      <a-card title="生成结果" v-if="binCodeResult.length > 0" style="margin-top: 20px">
        <a-list
          v-for="(code, index) in binCodeResult"
          :key="index"
          :data-source="[code]"
          bordered
          style="margin-bottom: 10px"
        >
          <a-list-item>{{ code }}</a-list-item>
        </a-list>
      </a-card>

      <!-- 可视化展示 -->
      <a-card title="可视化展示" style="margin-top: 20px">
        <div class="visualization-container">
          <div class="bin-grid">
            <div
              v-for="(code, index) in binCodeResult"
              :key="index"
              class="bin-item"
              :class="{ 'high-rack': formState.warehouseType === 'G', 'flat': formState.warehouseType === 'A' }"
            >
              {{ code }}
            </div>
          </div>
        </div>
      </a-card>
    </a-card>
  </div>
</template>

<script>
import { ref, reactive } from 'vue';
import { message } from 'ant-design-vue';
import { useRequest } from 'umi';

export default {
  name: 'WarehouseModeling',
  setup() {
    const formState = reactive({
      prefix: 'G',
      warehouseType: 'G',
      channelGroup: 1,
      level: 1,
      binNumber: 1,
      binGroup: 1,
      binSequence: 1,
      side: 'L',
      batchGenerate: false,
      startValue: 1,
      endValue: 1,
    });

    const binCodeResult = ref([]);

    // 处理仓库类型变化
    const handleWarehouseTypeChange = () => {
      binCodeResult.value = [];
    };

    // 生成编码
    const generateBinCode = async () => {
      try {
        if (formState.warehouseType === 'G') {
          if (formState.batchGenerate) {
            // 批量生成高架库编码
            const response = await fetch(`/base/binCodeGenerator/batchGenerateBinCodes?prefix=${formState.prefix}&warehouseType=G`, {
              method: 'POST',
              headers: {
                'Content-Type': 'application/json',
              },
              body: JSON.stringify({
                startChannelGroup: formState.startValue,
                endChannelGroup: formState.endValue,
                startLevel: 1,
                endLevel: 1,
                startBinNumber: 1,
                endBinNumber: 1,
              }),
            });
            const result = await response.json();
            if (result.success) {
              binCodeResult.value = result.result;
              message.success('编码生成成功');
            } else {
              message.error(result.message || '生成失败');
            }
          } else {
            // 单个生成高架库编码
            const response = await fetch(`/base/binCodeGenerator/generateHighRackBinCode?prefix=${formState.prefix}&channelGroup=${formState.channelGroup}&level=${formState.level}&binNumber=${formState.binNumber}`);
            const result = await response.json();
            if (result.success) {
              binCodeResult.value = [result.result];
              message.success('编码生成成功');
            } else {
              message.error(result.message || '生成失败');
            }
          }
        } else if (formState.warehouseType === 'A') {
          if (formState.batchGenerate) {
            // 批量生成平库编码
            const response = await fetch(`/base/binCodeGenerator/batchGenerateBinCodes?prefix=${formState.prefix}&warehouseType=A`, {
              method: 'POST',
              headers: {
                'Content-Type': 'application/json',
              },
              body: JSON.stringify({
                startBinGroup: formState.startValue,
                endBinGroup: formState.endValue,
                startBinSequence: 1,
                endBinSequence: 1,
                sides: ['L', 'R'],
              }),
            });
            const result = await response.json();
            if (result.success) {
              binCodeResult.value = result.result;
              message.success('编码生成成功');
            } else {
              message.error(result.message || '生成失败');
            }
          } else {
            // 单个生成平库编码
            const response = await fetch(`/base/binCodeGenerator/generateFlatWarehouseBinCode?prefix=${formState.prefix}&binGroup=${formState.binGroup}&binSequence=${formState.binSequence}&side=${formState.side}`);
            const result = await response.json();
            if (result.success) {
              binCodeResult.value = [result.result];
              message.success('编码生成成功');
            } else {
              message.error(result.message || '生成失败');
            }
          }
        }
      } catch (error) {
        message.error('生成失败: ' + error.message);
      }
    };

    // 重置表单
    const resetForm = () => {
      formState.prefix = 'G';
      formState.channelGroup = 1;
      formState.level = 1;
      formState.binNumber = 1;
      formState.binGroup = 1;
      formState.binSequence = 1;
      formState.side = 'L';
      formState.batchGenerate = false;
      formState.startValue = 1;
      formState.endValue = 1;
      binCodeResult.value = [];
    };

    return {
      formState,
      binCodeResult,
      handleWarehouseTypeChange,
      generateBinCode,
      resetForm,
    };
  },
};
</script>

<style scoped>
.warehouse-modeling {
  padding: 20px;
}

.visualization-container {
  margin-top: 20px;
}

.bin-grid {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.bin-item {
  width: 120px;
  height: 80px;
  display: flex;
  align-items: center;
  justify-content: center;
  border: 1px solid #d9d9d9;
  border-radius: 4px;
  font-size: 14px;
  font-weight: 500;
}

.bin-item.high-rack {
  background-color: #e6f7ff;
  border-color: #91d5ff;
}

.bin-item.flat {
  background-color: #f6ffed;
  border-color: #b7eb8f;
}
</style>

